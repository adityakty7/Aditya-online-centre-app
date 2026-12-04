package com.example.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.data.model.BOOTSTRAPPED_ADMIN_EMAIL
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val TAG = "GoogleAuthHelper"
private const val AUTH_SESSION_PREFS = "aditya_auth_session_prefs"

/**
 * Represents an active customer or admin session created via Google Sign-In or Mobile Number OTP.
 */
data class ActiveAuthSession(
    val uid: String,
    val displayName: String,
    val email: String?,
    val phoneNumber: String?,
    val authMethod: String, // "google" or "mobile"
    val isAdminGoogle: Boolean = false
)

object AuthSessionStore {
    private val _sessionFlow = MutableStateFlow<ActiveAuthSession?>(null)
    val sessionFlow: StateFlow<ActiveAuthSession?> = _sessionFlow.asStateFlow()

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(AUTH_SESSION_PREFS, Context.MODE_PRIVATE)
        val savedUid = prefs.getString("uid", null)
        if (!savedUid.isNullOrBlank()) {
            _sessionFlow.value = ActiveAuthSession(
                uid = savedUid,
                displayName = prefs.getString("display_name", "Customer") ?: "Customer",
                email = prefs.getString("email", null),
                phoneNumber = prefs.getString("phone", null),
                authMethod = prefs.getString("auth_method", "mobile") ?: "mobile",
                isAdminGoogle = prefs.getBoolean("is_admin_google", false)
            )
        }
    }

    fun saveSession(context: Context, session: ActiveAuthSession) {
        context.getSharedPreferences(AUTH_SESSION_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("uid", session.uid)
            .putString("display_name", session.displayName)
            .putString("email", session.email)
            .putString("phone", session.phoneNumber)
            .putString("auth_method", session.authMethod)
            .putBoolean("is_admin_google", session.isAdminGoogle)
            .apply()
        _sessionFlow.value = session
    }

    fun clearSession(context: Context) {
        context.getSharedPreferences(AUTH_SESSION_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        _sessionFlow.value = null
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private fun safeCurrentUser(): FirebaseUser? = runCatching { Firebase.auth.currentUser }.getOrNull()

private fun googleWebClientId(context: Context): String? {
    val resourceId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    return resourceId.takeIf { it != 0 }?.let(context::getString)?.takeIf(String::isNotBlank)
}

private fun FirebaseUser.isDeskAdmin(): Boolean = isEmailVerified && email == BOOTSTRAPPED_ADMIN_EMAIL

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (isAdminLogin: Boolean) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    AuthSessionStore.initialize(context)
    val firebaseUser = safeCurrentUser()
    if (firebaseUser != null) {
        onAuthSuccess(firebaseUser.isDeskAdmin())
        return
    }
    val clientId = googleWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val user = authResult.user
                val isAdminUser = user?.isDeskAdmin() == true
                if (user != null) {
                    AuthSessionStore.saveSession(
                        context = context,
                        session = ActiveAuthSession(
                            uid = user.uid,
                            displayName = user.displayName ?: "Aditya Kumar",
                            email = user.email,
                            phoneNumber = user.phoneNumber,
                            authMethod = "google",
                            isAdminGoogle = isAdminUser
                        )
                    )
                    onAuthSuccess(isAdminUser)
                } else onUnauthenticated()
            } else {
                onUnauthenticated()
            }
        } catch (e: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (isAdminLogin: Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = googleWebClientId(context) ?: run {
        onAuthError("Google Sign-In is unavailable. The OAuth client ID is missing.")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context as? Activity ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleTokenCred = GoogleIdTokenCredential.createFrom(credential.data)
                val googleIdToken = googleTokenCred.idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val user = authResult.user ?: error("Google Sign-In returned no Firebase user.")
                val email = user.email
                val isAdminUser = user.isDeskAdmin()

                AuthSessionStore.saveSession(
                    context = context,
                    session = ActiveAuthSession(
                        uid = user.uid,
                        displayName = user.displayName ?: googleTokenCred.displayName ?: "Aditya Kumar",
                        email = email,
                        phoneNumber = user.phoneNumber,
                        authMethod = "google",
                        isAdminGoogle = isAdminUser
                    )
                )
                onAuthSuccess(isAdminUser)
            } else {
                onAuthError("Unexpected credential type received from Google Sign-In")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed on this device.")
        }
    }
}

/** Requests a Firebase SMS verification code for a mobile number. */
fun startMobileNumberVerification(
    context: Context,
    phoneNumber10Digits: String,
    onCodeSent: (verificationId: String) -> Unit,
    onInstantVerified: (PhoneAuthCredential) -> Unit,
    onError: (String) -> Unit
) {
    val cleanPhone = phoneNumber10Digits.filter { it.isDigit() }.takeLast(10)
    if (cleanPhone.length != 10) {
        onError("Please enter a valid 10-digit mobile number.")
        return
    }
    val formattedE164 = "+91$cleanPhone"
    val activity = context as? Activity ?: run {
        onError("Phone verification requires an Android activity.")
        return
    }

    try {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                onInstantVerified(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(TAG, "Firebase SMS verification failed", e)
                onError("Could not send a verification code. Try again.")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId)
            }
        }

        val options = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(formattedE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    } catch (e: Exception) {
        Log.w(TAG, "Could not start phone verification", e)
        onError("Could not send a verification code. Try again.")
    }
}

/**
 * Completes Mobile Number Login using the 6-digit OTP code.
 */
fun verifyMobileNumberOtp(
    context: Context,
    phoneNumber10Digits: String,
    customerName: String,
    verificationId: String?,
    enteredOtp: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanPhone = phoneNumber10Digits.filter { it.isDigit() }.takeLast(10)
    val cleanOtp = enteredOtp.filter { it.isDigit() }
    if (cleanOtp.length != 6) {
        onError("Please enter a valid 6-digit OTP.")
        return
    }

    if (verificationId.isNullOrBlank()) {
        onError("Request a verification code first.")
        return
    }
    scope.launch {
        val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
        signInWithVerifiedPhoneCredential(context, credential, cleanPhone, customerName, onSuccess, onError)
    }
}

suspend fun signInWithVerifiedPhoneCredential(
    context: Context,
    credential: PhoneAuthCredential,
    phoneNumber: String,
    customerName: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    try {
        val user = Firebase.auth.signInWithCredential(credential).await().user
            ?: error("Firebase returned no authenticated user.")
        AuthSessionStore.saveSession(context, ActiveAuthSession(
            uid = user.uid,
            displayName = customerName.trim().ifBlank { user.displayName.orEmpty() },
            email = user.email,
            phoneNumber = phoneNumber,
            authMethod = "mobile",
            isAdminGoogle = false
        ))
        onSuccess()
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Firebase phone sign-in failed", e)
        onError("Could not verify the code. Check it and try again.")
    }
}

fun signOutUser(
    context: Context,
    credentialManager: CredentialManager,
    onSignOutComplete: () -> Unit,
    scope: CoroutineScope
) {
    runCatching { Firebase.auth.signOut() }
    AuthSessionStore.clearSession(context)
    scope.launch {
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear credential state", e)
        } finally {
            onSignOutComplete()
        }
    }
}
