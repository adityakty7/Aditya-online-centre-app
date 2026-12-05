package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-mdpi", application = Application::class)
class MainActivitySmokeTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun fullAppLauncherShowsGuestHomeAndProtectsCustomerOrders() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val launcher = checkNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
        assertEquals(MainActivity::class.java.name, launcher.component?.className)

        val fixture = FirebaseOptions.Builder()
            .setApplicationId("1:1234567890:android:1234567890abcdef")
            .setApiKey("fake-api-key-for-emulator")
            .setProjectId("demo-no-project")
            .build()
        val firebase = FirebaseApp.initializeApp(context, fixture)
        FirebaseAuth.getInstance(firebase).useEmulator("127.0.0.1", 9099)
        val databaseId = context.getString(R.string.firestore_database_id).trim()
        val firestore = FirebaseFirestore.getInstance(firebase, databaseId)
        firestore.useEmulator("127.0.0.1", 8180)

        try {
            ActivityScenario.launch<MainActivity>(Intent(launcher)).use {
                compose.onNodeWithTag("home_catalogue_list").assertIsDisplayed()
                compose.onNodeWithTag("nav_tab_admin").assertIsDisplayed()
                compose.onNodeWithTag("nav_tab_documents").assertIsDisplayed()
                compose.onNodeWithTag("nav_tab_profile").assertIsDisplayed()
                compose.onNodeWithTag("nav_tab_orders").performClick()
                compose.onNodeWithText("Sign in to continue.").assertIsDisplayed()
            }
        } finally {
            firestore.terminate()
            firebase.delete()
        }
    }
}
