package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.LaunchedEffect
import com.example.auth.AuthSessionStore
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.model.AppLanguage
import com.example.data.model.CustomerNotificationPreferencesState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import com.example.data.model.PaymentRecord
import com.example.data.model.ServiceItem
import com.example.data.model.ServiceOrder
import com.example.data.repository.AdityaRepository
import com.example.data.repository.NotificationPreferencesRepository
import com.example.push.AdityaFirebaseMessagingService
import com.example.push.NotificationChannelHelper
import com.example.ui.components.AdityaBrandEmblem
import com.example.ui.components.AmbientCyberGlassBackground
import com.example.ui.components.QuickMenuDialogSection
import com.example.ui.components.QuickWhatsAppOrderDialog
import com.example.ui.components.TopBarQuickMenuModalDialog
import com.example.ui.components.WhatsAppBrandGreen
import com.example.ui.components.bounceClick
import com.example.ui.components.glassCardContainerColor
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminDashboardTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CustomerNotificationInboxDialog
import com.example.ui.screens.DocumentUploadSystemRootScreen
import com.example.ui.screens.FirstLaunchNotificationRationaleDialog
import com.example.ui.screens.HomeCatalogueScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OnlinePaymentAndReceiptFlowScreen
import com.example.ui.screens.OrderApplicationScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.ProfileAndHelpScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.theme.AdityaOnlineTheme
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonOrange
import com.example.viewmodel.AdityaViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

data class NotificationDeepLinkRequest(
    val notificationId: String,
    val deepLinkRoute: String,
    val targetServiceId: String
)

class MainActivity : ComponentActivity() {
    private val pendingDeepLinkState = mutableStateOf<NotificationDeepLinkRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { com.google.firebase.FirebaseApp.initializeApp(this) }
        NotificationChannelHelper.ensureChannelsCreated(this)
        extractDeepLinkFromIntent(intent)?.let { pendingDeepLinkState.value = it }
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(true) }
            var isHindi by rememberSaveable { mutableStateOf(false) }

            AdityaOnlineTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    isHindi = isHindi,
                    isDarkTheme = isDarkTheme,
                    onToggleLanguage = { isHindi = !isHindi },
                    onToggleTheme = { isDarkTheme = !isDarkTheme },
                    pendingDeepLink = pendingDeepLinkState.value,
                    onConsumeDeepLink = { pendingDeepLinkState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLinkFromIntent(intent)?.let { pendingDeepLinkState.value = it }
    }

    private fun extractDeepLinkFromIntent(intent: Intent?): NotificationDeepLinkRequest? {
        if (intent == null) return null
        val route = intent.getStringExtra(NotificationChannelHelper.EXTRA_DEEP_LINK_ROUTE)
            ?: intent.getStringExtra("deepLinkRoute")
            ?: ""
        val serviceId = intent.getStringExtra(NotificationChannelHelper.EXTRA_TARGET_SERVICE_ID)
            ?: intent.getStringExtra("targetServiceId")
            ?: ""
        val notifId = intent.getStringExtra(NotificationChannelHelper.EXTRA_NOTIFICATION_ID)
            ?: intent.getStringExtra("notificationId")
            ?: ""
        if (route.isBlank() && serviceId.isBlank() && notifId.isBlank()) return null
        return NotificationDeepLinkRequest(
            notificationId = notifId,
            deepLinkRoute = route.ifBlank { if (serviceId.isNotBlank()) "service:$serviceId" else "home" },
            targetServiceId = serviceId
        )
    }
}

private sealed interface ScreenDestination {
    val navRank: Int

    data object Home : ScreenDestination {
        override val navRank: Int = 10
    }
    data class ServiceDetail(val service: ServiceItem) : ScreenDestination {
        override val navRank: Int = 11
    }
    data class OrderForm(val service: ServiceItem) : ScreenDestination {
        override val navRank: Int = 12
    }
    data class OrderConfirmation(val order: ServiceOrder) : ScreenDestination {
        override val navRank: Int = 13
    }
    data class OnlinePaymentFlow(
        val service: ServiceItem,
        val initialStep: Int = 1,
        val order: ServiceOrder? = null,
        val payment: PaymentRecord? = null,
        val sessionKey: String = java.util.UUID.randomUUID().toString(),
        val restoredOrderId: String = ""
    ) : ScreenDestination {
        override val navRank: Int = 14
    }
    data object MyOrders : ScreenDestination {
        override val navRank: Int = 20
    }
    data class OrderDetail(val orderId: String, val initialOrder: ServiceOrder) : ScreenDestination {
        override val navRank: Int = 21
    }
    data class Documents(
        val initialReplacingDocId: String = "",
        val initialPreselectedTypeKey: String = "",
        val attachToOrderId: String = "",
        val attachToOrderNumber: String = "",
        val documentRequestId: String = "",
        val returnToCheckout: OnlinePaymentFlow? = null,
        val returnToServiceOrderForm: ServiceItem? = null,
        val returnToOrderDetail: ServiceOrder? = null
    ) : ScreenDestination {
        override val navRank: Int = 25
    }
    data object Profile : ScreenDestination {
        override val navRank: Int = 30
    }
    data class AdminDashboard(
        val initialTab: AdminDashboardTab = AdminDashboardTab.OVERVIEW,
        val initialEditingService: ServiceItem? = null
    ) : ScreenDestination {
        override val navRank: Int = 40
    }
}

@Composable
fun AppNavigation(
    isHindi: Boolean,
    isDarkTheme: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    pendingDeepLink: NotificationDeepLinkRequest? = null,
    onConsumeDeepLink: () -> Unit = {},
    auth: FirebaseAuth = Firebase.auth
) {
    val context = LocalContext.current
    LaunchedEffect(context) {
        AuthSessionStore.initialize(context)
    }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    // Temporarily disable startup login gate so app opens directly to Home screen
    var bypassLoginGate by rememberSaveable { mutableStateOf(true) }
    var hasSeenOnboarding by rememberSaveable { mutableStateOf(true) }
    var autoOpenAdminPanelOnEnter by rememberSaveable { mutableStateOf(false) }

    val user = currentUser
    val isAuthenticated = user != null || bypassLoginGate

    val rootStage = when {
        isAuthenticated -> 2
        !hasSeenOnboarding -> 0
        else -> 1
    }

    AnimatedContent(
        targetState = rootStage,
        transitionSpec = {
            val forward = targetState >= initialState
            (slideInHorizontally(
                animationSpec = tween(320, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> if (forward) fullWidth / 4 else -fullWidth / 4 }
            ) + fadeIn(animationSpec = tween(280)) + scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(320, easing = FastOutSlowInEasing)
            )).togetherWith(
                slideOutHorizontally(
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    targetOffsetX = { fullWidth -> if (forward) -fullWidth / 5 else fullWidth / 5 }
                ) + fadeOut(animationSpec = tween(220))
            )
        },
        label = "root_portal_transition"
    ) { stage ->
        when (stage) {
            0 -> OnboardingScreen(
                isHindi = isHindi,
                onToggleLanguage = onToggleLanguage,
                onFinishOnboarding = {
                    hasSeenOnboarding = true
                }
            )
            1 -> AuthScreen(
                isHindi = isHindi,
                onToggleLanguage = onToggleLanguage,
                onAuthSuccess = {
                    bypassLoginGate = true
                },
                onAdminAuthSuccess = {
                    autoOpenAdminPanelOnEnter = true
                    bypassLoginGate = true
                }
            )
            else -> {
                val resolvedUid = user?.uid ?: "customer_session"
                val resolvedEmail = user?.email
                val resolvedName = user?.displayName.orEmpty()
                val resolvedPhone = user?.phoneNumber

                androidx.compose.runtime.key(resolvedUid) {
                    AuthenticatedPortalScreen(
                        currentUserId = resolvedUid,
                        currentUserEmail = resolvedEmail,
                        currentUserDisplayName = resolvedName,
                        currentUserPhone = resolvedPhone,
                        autoOpenAdminPanel = autoOpenAdminPanelOnEnter,
                        onConsumeAutoOpenAdminPanel = {
                            autoOpenAdminPanelOnEnter = false
                        },
                        isHindi = isHindi,
                        isDarkTheme = isDarkTheme,
                        onToggleLanguage = onToggleLanguage,
                        onToggleTheme = onToggleTheme,
                        pendingDeepLink = pendingDeepLink,
                        onConsumeDeepLink = onConsumeDeepLink,
                        onShowSignInScreen = {
                            AuthSessionStore.clearSession(context)
                            bypassLoginGate = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedPortalScreen(
    currentUserId: String,
    currentUserEmail: String?,
    currentUserDisplayName: String?,
    currentUserPhone: String? = null,
    autoOpenAdminPanel: Boolean = false,
    onConsumeAutoOpenAdminPanel: () -> Unit = {},
    isHindi: Boolean,
    isDarkTheme: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    pendingDeepLink: NotificationDeepLinkRequest? = null,
    onConsumeDeepLink: () -> Unit = {},
    onShowSignInScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val notificationPrefsRepo = remember(context) { NotificationPreferencesRepository(context.applicationContext) }

    val viewModel: AdityaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id).trim()
                val db = runCatching {
                    if (databaseId.isNotEmpty() && databaseId != "(default)") {
                        FirebaseFirestore.getInstance(databaseId)
                    } else {
                        FirebaseFirestore.getInstance()
                    }
                }.getOrElse { FirebaseFirestore.getInstance() }
                AdityaViewModel(
                    repository = AdityaRepository(db, Firebase.auth),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    currentUserDisplayName = currentUserDisplayName,
                    currentUserPhone = currentUserPhone,
                    cataloguePreferences = app.getSharedPreferences("catalogue_last_checked", Context.MODE_PRIVATE),
                    noBackupDirectory = app.noBackupFilesDir
                )
            }
        }
    )

    val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfileState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedCategoryKey by viewModel.selectedCategoryKey.collectAsStateWithLifecycle()
    val selectedOrderStatusFilter by viewModel.selectedOrderStatusFilter.collectAsStateWithLifecycle()
    val isSubmittingOrder by viewModel.isSubmittingOrder.collectAsStateWithLifecycle()
    val canRetry by viewModel.canRetry.collectAsStateWithLifecycle()
    val statusBannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val contactConfig by viewModel.centerContactConfig.collectAsStateWithLifecycle()

    // Push Notification & Inbox state streams
    val customerNotifications by viewModel.customerNotificationsState.collectAsStateWithLifecycle()
    val readNotificationIds by viewModel.readNotificationIdsState.collectAsStateWithLifecycle()
    val unreadNotificationCount by viewModel.unreadNotificationCountState.collectAsStateWithLifecycle()
    val isSendingNotification by viewModel.isSendingNotification.collectAsStateWithLifecycle()

    val notificationPrefsState by notificationPrefsRepo.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = CustomerNotificationPreferencesState(
            systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context)
        )
    )
    val localReadIds by notificationPrefsRepo.localReadNotificationIdsFlow.collectAsStateWithLifecycle(
        initialValue = emptySet()
    )
    val cachedFcmNotifications by notificationPrefsRepo.cachedNotificationsFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val checkoutState = rememberSaveableStateHolder()
    val destinationSaver = listSaver<ScreenDestination, String>(
        save = { dest ->
            val checkout = when (dest) {
                is ScreenDestination.OnlinePaymentFlow -> dest
                is ScreenDestination.Documents -> dest.returnToCheckout
                else -> null
            }
            if (checkout == null) emptyList() else listOf(currentUserId, checkout.service.id,
                checkout.service.title, checkout.service.price.toString(), checkout.service.category,
                checkout.initialStep.toString(), checkout.order?.id ?: checkout.restoredOrderId, checkout.sessionKey)
        },
        restore = { saved ->
            if (saved.size != 8 || saved[0] != currentUserId) ScreenDestination.Home
            else ScreenDestination.OnlinePaymentFlow(
                ServiceItem(id = saved[1], title = saved[2], price = saved[3].toLong(), category = saved[4]),
                initialStep = saved[5].toInt(), restoredOrderId = saved[6], sessionKey = saved[7])
        }
    )
    var currentDestination by rememberSaveable(currentUserId, stateSaver = destinationSaver) {
        mutableStateOf<ScreenDestination>(
            if (autoOpenAdminPanel) ScreenDestination.AdminDashboard(AdminDashboardTab.OVERVIEW)
            else ScreenDestination.Home
        )
    }
    LaunchedEffect(currentDestination, isAdmin) {
        viewModel.setAdminScreenOpen(isAdmin && (currentDestination is ScreenDestination.AdminDashboard ||
            currentDestination is ScreenDestination.OrderDetail || currentDestination is ScreenDestination.Documents ||
            (currentDestination as? ScreenDestination.OnlinePaymentFlow)?.let { it.order != null || it.restoredOrderId.isNotBlank() } == true))
    }
    val checkoutKey = when (val dest = currentDestination) {
        is ScreenDestination.OnlinePaymentFlow -> dest.sessionKey
        is ScreenDestination.Documents -> dest.returnToCheckout?.sessionKey
        else -> null
    }
    androidx.compose.runtime.DisposableEffect(checkoutKey) {
        onDispose { checkoutKey?.let(checkoutState::removeState) }
    }
    var isTopMoreMenuExpanded by remember { mutableStateOf(false) }
    var activeQuickMenuSection by remember { mutableStateOf<QuickMenuDialogSection?>(null) }
    var quickWhatsAppServiceFromMenu by remember { mutableStateOf<ServiceItem?>(null) }
    var openAddServiceTrigger by remember { mutableStateOf(false) }
    var headerSearchFocusTrigger by remember { mutableIntStateOf(0) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showFirstLaunchNotifRationale by rememberSaveable { mutableStateOf(false) }

    // Android 13+ POST_NOTIFICATIONS runtime permission launcher
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        coroutineScope.launch {
            notificationPrefsRepo.markFirstLaunchPromptSeen()
            val token = notificationPrefsRepo.fetchOrGetFcmToken()
            val instId = notificationPrefsRepo.ensureInstallationId()
            val scopedDeviceId = notificationPrefsRepo.buildUserScopedDeviceId(instId, currentUserId)
            notificationPrefsRepo.syncFcmTopicSubscriptions()
            viewModel.syncFcmDeviceRegistration(
                deviceId = scopedDeviceId,
                fcmToken = token,
                notificationsEnabled = notificationPrefsState.masterNotificationsEnabled,
                systemPermissionGranted = granted || NotificationChannelHelper.isSystemNotificationPermissionGranted(context),
                promotionalOptIn = notificationPrefsState.promotionalOptIn,
                subscribedTopics = notificationPrefsState.subscribedTopics,
                isTestDevice = notificationPrefsState.isRegisteredTestDevice,
                announceResult = true
            )
        }
    }

    val requestOrOpenSystemNotificationSettings: () -> Unit = {
        val currentlyGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context)
        if (!currentlyGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            runCatching {
                val settingsIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
            }
        }
    }

    // Merge local cached notifications & read IDs into ViewModel
    LaunchedEffect(cachedFcmNotifications, localReadIds) {
        viewModel.mergeCachedNotifications(cachedFcmNotifications, localReadIds)
    }

    // Listen for live foreground FCM messages from AdityaFirebaseMessagingService
    LaunchedEffect(Unit) {
        AdityaFirebaseMessagingService.incomingNotifications.collect { incomingCampaign ->
            viewModel.mergeCachedNotifications(listOf(incomingCampaign), localReadIds)
        }
    }

    // Initialize installation ID, FCM token, topic subscriptions, and Firestore /fcm_devices sync
    LaunchedEffect(currentUserId, notificationPrefsState.masterNotificationsEnabled, notificationPrefsState.subscribedTopics) {
        val instId = notificationPrefsRepo.ensureInstallationId()
        val token = notificationPrefsRepo.fetchOrGetFcmToken()
        notificationPrefsRepo.syncFcmTopicSubscriptions()
        val scopedDeviceId = notificationPrefsRepo.buildUserScopedDeviceId(instId, currentUserId)
        val osGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context)
        viewModel.syncFcmDeviceRegistration(
            deviceId = scopedDeviceId,
            fcmToken = token,
            notificationsEnabled = notificationPrefsState.masterNotificationsEnabled,
            systemPermissionGranted = osGranted,
            promotionalOptIn = notificationPrefsState.promotionalOptIn,
            subscribedTopics = notificationPrefsState.subscribedTopics,
            isTestDevice = notificationPrefsState.isRegisteredTestDevice,
            announceResult = false
        )

        if (!osGranted && !notificationPrefsState.hasSeenFirstLaunchPrompt && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            showFirstLaunchNotifRationale = true
        }
    }

    val triggerGoogleAdminSignInAndOpenPanel: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { isAdminLogin ->
                if (isAdminLogin) {
                    if (isAdmin) currentDestination = ScreenDestination.AdminDashboard(AdminDashboardTab.OVERVIEW)
                }
            },
            onAuthError = {},
            scope = coroutineScope,
            onAuthCancelled = {}
        )
    }

    LaunchedEffect(autoOpenAdminPanel, isAdmin) {
        if (autoOpenAdminPanel && isAdmin) {
            currentDestination = ScreenDestination.AdminDashboard(AdminDashboardTab.OVERVIEW)
            onConsumeAutoOpenAdminPanel()
        }
    }

    val availableServices = remember(servicesState) {
        (servicesState as? UiState.Success)?.data.orEmpty()
    }
    val availableOrders = remember(ordersState) {
        (ordersState as? UiState.Success)?.data ?: emptyList()
    }
    val cloudDocCount = (servicesState as? UiState.Success)?.data?.size ?: 0

    // Safe Deep-Link Navigation Handler (handles specific orders, active services, screens, and archived/deleted services)
    val navigateToDeepLinkSafely: (String, String, String) -> Unit = { notifId, route, targetServiceId ->
        if (notifId.isNotBlank()) {
            coroutineScope.launch { notificationPrefsRepo.markNotificationReadLocally(notifId) }
            viewModel.markNotificationRead(notifId)
        }
        val cleanRoute = route.trim()
        val resolvedOrderId = if (cleanRoute.startsWith("order:", ignoreCase = true)) {
            cleanRoute.substringAfter(":").trim()
        } else {
            ""
        }
        val resolvedServiceId = targetServiceId.trim().ifBlank {
            if (cleanRoute.startsWith("service:", ignoreCase = true)) {
                cleanRoute.substringAfter(":").trim()
            } else {
                ""
            }
        }

        when {
            resolvedOrderId.isNotBlank() -> {
                val matchedOrder = availableOrders.find {
                    it.id == resolvedOrderId || it.orderNumber.equals(resolvedOrderId, ignoreCase = true)
                }
                // Enforce strict customer isolation: only the order's owner or an authorized admin can open it
                if (matchedOrder != null && (matchedOrder.userId == currentUserId || isAdmin)) {
                    currentDestination = ScreenDestination.OrderDetail(
                        orderId = matchedOrder.id,
                        initialOrder = matchedOrder
                    )
                } else if (resolvedOrderId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
                    coroutineScope.launch {
                        val order = viewModel.findOrderForNotification(resolvedOrderId)
                        currentDestination = if (order != null) ScreenDestination.OrderDetail(order.id, order)
                        else ScreenDestination.MyOrders
                    }
                } else {
                    currentDestination = ScreenDestination.MyOrders
                }
            }
            resolvedServiceId.isNotBlank() -> {
                val matchedService = availableServices.find { it.id == resolvedServiceId }
                if (matchedService != null && matchedService.active && !matchedService.isArchived) {
                    currentDestination = ScreenDestination.ServiceDetail(matchedService)
                } else {
                    // Graceful fallback when targeted service is disabled, archived, or deleted
                    currentDestination = ScreenDestination.Home
                }
            }
            cleanRoute.equals("my_orders", ignoreCase = true) -> {
                currentDestination = ScreenDestination.MyOrders
            }
            cleanRoute.equals("documents", ignoreCase = true) ||
                cleanRoute.startsWith("document:", ignoreCase = true) -> {
                currentDestination = ScreenDestination.Documents()
            }
            cleanRoute.equals("profile", ignoreCase = true) -> {
                currentDestination = ScreenDestination.Profile
            }
            cleanRoute.equals("admin", ignoreCase = true) && isAdmin -> {
                currentDestination = ScreenDestination.AdminDashboard(AdminDashboardTab.NOTIFICATION_CENTER)
            }
            else -> {
                currentDestination = ScreenDestination.Home
            }
        }
    }

    LaunchedEffect(pendingDeepLink, availableServices, availableOrders) {
        val req = pendingDeepLink ?: return@LaunchedEffect
        if (currentUserId == "customer_session" && req.deepLinkRoute.startsWith("order:", ignoreCase = true)) {
            onShowSignInScreen()
            return@LaunchedEffect
        }
        navigateToDeepLinkSafely(req.notificationId, req.deepLinkRoute, req.targetServiceId)
        onConsumeDeepLink()
    }

    val hasUnreadNotifications = unreadNotificationCount > 0

    LaunchedEffect(currentDestination) {
        val destination = currentDestination
        val service = when (destination) {
            is ScreenDestination.OrderForm -> destination.service
            is ScreenDestination.OnlinePaymentFlow -> destination.service.takeIf { destination.order == null }
            else -> null
        } ?: return@LaunchedEffect
        viewModel.offerOrderDraftRetry(
            service = service,
            onlinePayment = destination is ScreenDestination.OnlinePaymentFlow,
            onOrderConfirmed = { currentDestination = ScreenDestination.OrderConfirmation(it) },
            onPaymentReady = { order, payment ->
                currentDestination = ScreenDestination.OnlinePaymentFlow(
                    service = service, initialStep = 4, order = order, payment = payment
                )
            }
        )
    }

    val activeTab = when (currentDestination) {
        is ScreenDestination.Home,
        is ScreenDestination.ServiceDetail,
        is ScreenDestination.OrderForm,
        is ScreenDestination.OrderConfirmation,
        is ScreenDestination.OnlinePaymentFlow -> 0
        is ScreenDestination.AdminDashboard -> 1
        is ScreenDestination.MyOrders,
        is ScreenDestination.OrderDetail -> 2
        is ScreenDestination.Documents -> 3
        is ScreenDestination.Profile -> 4
    }

    if (currentDestination !is ScreenDestination.Home) {
        BackHandler {
            currentDestination = when (val dest = currentDestination) {
                is ScreenDestination.OrderForm -> ScreenDestination.ServiceDetail(dest.service)
                is ScreenDestination.OnlinePaymentFlow -> {
                    if (dest.order != null) {
                        ScreenDestination.OrderDetail(dest.order.id, dest.order)
                    } else {
                        ScreenDestination.ServiceDetail(dest.service)
                    }
                }
                is ScreenDestination.OrderDetail -> ScreenDestination.MyOrders
                is ScreenDestination.Documents -> {
                    when {
                        dest.returnToOrderDetail != null -> ScreenDestination.OrderDetail(
                            orderId = dest.returnToOrderDetail.id,
                            initialOrder = dest.returnToOrderDetail
                        )
                        dest.returnToCheckout != null -> dest.returnToCheckout
                        dest.returnToServiceOrderForm != null -> ScreenDestination.OrderForm(dest.returnToServiceOrderForm)
                        else -> ScreenDestination.Home
                    }
                }
                else -> ScreenDestination.Home
            }
        }
    }

    AmbientCyberGlassBackground(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 640.dp
            val isCompactHeader = maxWidth < 360.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = Color.Transparent,
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                val headerLocationText = remember(contactConfig.location, isHindi) {
                                    val cleanLoc = contactConfig.location.substringBefore("-").trim()
                                    if (isHindi) "कटेया, गोपालगंज, बिहार" else cleanLoc.ifBlank { "Kateya, Gopalganj, Bihar" }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isCompactHeader) 8.dp else 10.dp)
                                ) {
                                    AdityaBrandEmblem(
                                        size = if (isCompactHeader) 38.dp else 44.dp,
                                        cornerRadius = 11.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f, fill = false),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) {
                                                "आदित्य ऑनलाइन सेंटर"
                                            } else {
                                                contactConfig.centerName.ifBlank { "Aditya Online Center" }
                                            },
                                            style = if (isCompactHeader) {
                                                MaterialTheme.typography.titleSmall
                                            } else {
                                                MaterialTheme.typography.titleMedium
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = headerLocationText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            },
                            actions = {
                                val actionBtnSize = if (isCompactHeader) 34.dp else 36.dp
                                // 1. Circular Search Icon Button
                                Surface(
                                    onClick = {
                                        if (currentDestination !is ScreenDestination.Home) {
                                            currentDestination = ScreenDestination.Home
                                        }
                                        headerSearchFocusTrigger += 1
                                    },
                                    shape = CircleShape,
                                    color = Color(0xFF0A1428),
                                    border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.38f)),
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(actionBtnSize)
                                        .minimumInteractiveComponentSize()
                                        .bounceClick()
                                        .testTag("top_bar_search_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = if (isHindi) "सेवाएं खोजें" else "Search Services",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // 2. Circular Notification Bell Button with unread badge count
                                Surface(
                                    onClick = {
                                        showNotificationsDialog = true
                                    },
                                    shape = CircleShape,
                                    color = Color(0xFF0A1428),
                                    border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.38f)),
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(actionBtnSize)
                                        .minimumInteractiveComponentSize()
                                        .bounceClick()
                                        .testTag("top_bar_notifications_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        BadgedBox(
                                            badge = {
                                                if (hasUnreadNotifications) {
                                                    Badge(
                                                        containerColor = Color(0xFFFF3B5C),
                                                        contentColor = Color.White,
                                                        modifier = Modifier.testTag("top_bar_notification_badge")
                                                    ) {
                                                        Text(
                                                            text = unreadNotificationCount.coerceAtMost(99).toString(),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (hasUnreadNotifications) {
                                                    Icons.Filled.Notifications
                                                } else {
                                                    Icons.Outlined.Notifications
                                                },
                                                contentDescription = if (isHindi) "सूचनाएं" else "Notifications",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // 3. Language Switch Pill with Globe Icon ("🌐 हिंदी ▾" / "🌐 EN ▾")
                                Surface(
                                    onClick = onToggleLanguage,
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF0A1428),
                                    border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.38f)),
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(actionBtnSize)
                                        .minimumInteractiveComponentSize()
                                        .bounceClick()
                                        .testTag("top_bar_language_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = if (isCompactHeader) 7.dp else 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (!isCompactHeader) {
                                            Icon(
                                                imageVector = Icons.Default.Language,
                                                contentDescription = null,
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isHindi) "EN" else "हिंदी",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }

                                // 4. Top-Right Hamburger Menu Button (Contact Me, Social Media, Order Services, Admin Panel)
                                Box(modifier = Modifier.padding(start = 3.dp, end = 4.dp)) {
                                    Surface(
                                        onClick = { isTopMoreMenuExpanded = true },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF0A1428),
                                        border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.38f)),
                                        modifier = Modifier
                                            .size(actionBtnSize)
                                            .minimumInteractiveComponentSize()
                                            .bounceClick()
                                            .testTag("top_bar_more_menu_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Menu,
                                                contentDescription = "Quick Menu",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = isTopMoreMenuExpanded,
                                        onDismissRequest = { isTopMoreMenuExpanded = false },
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                        )
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isHindi) "मुझसे संपर्क करें (Contact Me)" else "Contact Me",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                                    contentDescription = null,
                                                    tint = WhatsAppBrandGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            onClick = {
                                                isTopMoreMenuExpanded = false
                                                activeQuickMenuSection = QuickMenuDialogSection.CONTACT_ME
                                            },
                                            modifier = Modifier.testTag("menu_item_contact_me")
                                        )

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isHindi) "सोशल मीडिया (Social Media)" else "Social Media",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.PhotoCamera,
                                                    contentDescription = null,
                                                    tint = Color(0xFFE1306C),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            onClick = {
                                                isTopMoreMenuExpanded = false
                                                activeQuickMenuSection = QuickMenuDialogSection.SOCIAL_MEDIA
                                            },
                                            modifier = Modifier.testTag("menu_item_social_media")
                                        )

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isHindi) "सेवा ऑर्डर करें (Order Services)" else "Order Services",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.ShoppingBag,
                                                    contentDescription = null,
                                                    tint = NeonOrange,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            onClick = {
                                                isTopMoreMenuExpanded = false
                                                activeQuickMenuSection = QuickMenuDialogSection.ORDER_SERVICES
                                            },
                                            modifier = Modifier.testTag("menu_item_order_services")
                                        )

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isHindi) "भाषा बदलें (Switch to English)" else "Switch Language (हिंदी)",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Language,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            onClick = {
                                                isTopMoreMenuExpanded = false
                                                onToggleLanguage()
                                            }
                                        )

                                        if (isAdmin) {
                                            HorizontalDivider(
                                                color = Color.White.copy(alpha = 0.14f),
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )

                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isHindi) "एडमिन पैनल (Admin Panel)" else "Admin Panel",
                                                        fontWeight = FontWeight.Bold,
                                                        color = ElectricCyan
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.AdminPanelSettings,
                                                        contentDescription = null,
                                                        tint = ElectricCyan,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                },
                                                onClick = {
                                                    isTopMoreMenuExpanded = false
                                                    activeQuickMenuSection = QuickMenuDialogSection.ADMIN_PANEL
                                                },
                                                modifier = Modifier.testTag("menu_item_admin_panel")
                                            )
                                        }
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen) {
                        Column {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = ElectricCyan.copy(alpha = 0.28f)
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.background,
                                tonalElevation = 0.dp,
                                windowInsets = NavigationBarDefaults.windowInsets
                            ) {
                                val isHomeSelected = activeTab == 0
                                val isAdminSelected = activeTab == 1
                                val isOrdersSelected = activeTab == 2
                                val isDocumentsSelected = activeTab == 3
                                val isProfileSelected = activeTab == 4
                                NavigationBarItem(
                                    selected = isHomeSelected,
                                    onClick = {
                                        activeQuickMenuSection = null
                                        currentDestination = ScreenDestination.Home
                                    },
                                    alwaysShowLabel = true,
                                    icon = {
                                        Box(
                                            modifier = if (isHomeSelected) {
                                                Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                            } else {
                                                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isHomeSelected) Icons.Filled.Home else Icons.Outlined.Home,
                                                contentDescription = "Home",
                                                tint = if (isHomeSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (isHindi) "होम" else "Home",
                                            fontWeight = if (isHomeSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_home")
                                )
                                NavigationBarItem(
                                    selected = isAdminSelected,
                                    onClick = {
                                        activeQuickMenuSection = null
                                        if (isAdmin) {
                                            currentDestination = ScreenDestination.AdminDashboard(AdminDashboardTab.OVERVIEW)
                                        } else triggerGoogleAdminSignInAndOpenPanel()
                                    },
                                    alwaysShowLabel = true,
                                    icon = {
                                        Box(
                                            modifier = if (isAdminSelected) {
                                                Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                            } else {
                                                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AdminPanelSettings,
                                                contentDescription = "Admin",
                                                tint = if (isAdminSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (isHindi) "एडमिन" else "Admin",
                                            fontWeight = if (isAdminSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_admin")
                                )
                                NavigationBarItem(
                                    selected = isOrdersSelected,
                                    onClick = {
                                        activeQuickMenuSection = null
                                        currentDestination = ScreenDestination.MyOrders
                                    },
                                    alwaysShowLabel = true,
                                    icon = {
                                        Box(
                                            modifier = if (isOrdersSelected) {
                                                Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                            } else {
                                                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isOrdersSelected) Icons.AutoMirrored.Filled.ReceiptLong else Icons.AutoMirrored.Outlined.ReceiptLong,
                                                contentDescription = "My Orders",
                                                tint = if (isOrdersSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (isHindi) "ऑर्डर" else "Orders",
                                            fontWeight = if (isOrdersSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_orders")
                                )
                                NavigationBarItem(
                                    selected = isDocumentsSelected,
                                    onClick = {
                                        activeQuickMenuSection = null
                                        currentDestination = ScreenDestination.Documents()
                                    },
                                    alwaysShowLabel = true,
                                    icon = {
                                        Box(
                                            modifier = if (isDocumentsSelected) {
                                                Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                            } else {
                                                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isDocumentsSelected) Icons.Filled.Description else Icons.Outlined.Description,
                                                contentDescription = "Documents",
                                                tint = if (isDocumentsSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (isHindi) "दस्तावेज़" else "Documents",
                                            fontWeight = if (isDocumentsSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_documents")
                                )
                                NavigationBarItem(
                                    selected = isProfileSelected,
                                    onClick = {
                                        activeQuickMenuSection = null
                                        currentDestination = ScreenDestination.Profile
                                    },
                                    alwaysShowLabel = true,
                                    icon = {
                                        Box(
                                            modifier = if (isProfileSelected) {
                                                Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                            } else {
                                                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isProfileSelected) Icons.Filled.Person else Icons.Outlined.Person,
                                                contentDescription = "Profile",
                                                tint = if (isProfileSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (isHindi) "प्रोफ़ाइल" else "Profile",
                                            fontWeight = if (isProfileSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_profile")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = Color(0xFF060A17).copy(alpha = 0.94f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NavigationRailItem(
                                selected = activeTab == 0,
                                onClick = { currentDestination = ScreenDestination.Home },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                                        contentDescription = "Home"
                                    )
                                },
                                label = { Text(if (isHindi) "होम" else "Home") }
                            )
                            NavigationRailItem(
                                selected = activeTab == 1,
                                onClick = {
                                    if (isAdmin) {
                                            currentDestination = ScreenDestination.AdminDashboard(AdminDashboardTab.OVERVIEW)
                                        } else triggerGoogleAdminSignInAndOpenPanel()
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Admin"
                                    )
                                },
                                label = { Text(if (isHindi) "एडमिन" else "Admin") }
                            )
                            NavigationRailItem(
                                selected = activeTab == 2,
                                onClick = { currentDestination = ScreenDestination.MyOrders },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == 2) Icons.AutoMirrored.Filled.ReceiptLong else Icons.AutoMirrored.Outlined.ReceiptLong,
                                        contentDescription = "My Orders"
                                    )
                                },
                                label = { Text(if (isHindi) "मेरे ऑर्डर" else "My Orders") }
                            )
                            NavigationRailItem(
                                selected = activeTab == 3,
                                onClick = { currentDestination = ScreenDestination.Documents() },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == 3) Icons.Filled.Description else Icons.Outlined.Description,
                                        contentDescription = "Documents"
                                    )
                                },
                                label = { Text(if (isHindi) "दस्तावेज़" else "Documents") }
                            )
                            NavigationRailItem(
                                selected = activeTab == 4,
                                onClick = { currentDestination = ScreenDestination.Profile },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == 4) Icons.Filled.Person else Icons.Outlined.Person,
                                        contentDescription = "Profile"
                                    )
                                },
                                label = { Text(if (isHindi) "प्रोफ़ाइल" else "Profile") }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent)
                    ) {
                        AnimatedVisibility(
                            visible = statusBannerMessage != null,
                            enter = expandVertically(animationSpec = tween(250)) + fadeIn(tween(250)),
                            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(tween(200))
                        ) {
                            Surface(
                                color = glassCardContainerColor(alpha = 0.85f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, NeonOrange.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = statusBannerMessage ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }
                                    )
                                    if (canRetry) {
                                        TextButton(onClick = viewModel::retryCustomerAction) {
                                            Text(if (isHindi) "फिर कोशिश करें" else "Retry")
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.clearBannerMessage() },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss notification",
                                            tint = NeonOrange
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = currentDestination,
                            transitionSpec = {
                                val isForward = targetState.navRank >= initialState.navRank
                                val enterSlide = slideInHorizontally(
                                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                                    initialOffsetX = { fullWidth -> if (isForward) fullWidth / 3 else -fullWidth / 3 }
                                ) + fadeIn(
                                    animationSpec = tween(durationMillis = 280)
                                ) + scaleIn(
                                    initialScale = if (isForward) 0.94f else 1.03f,
                                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                                )

                                val exitSlide = slideOutHorizontally(
                                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                                    targetOffsetX = { fullWidth -> if (isForward) -fullWidth / 4 else fullWidth / 4 }
                                ) + fadeOut(
                                    animationSpec = tween(durationMillis = 200)
                                ) + scaleOut(
                                    targetScale = if (isForward) 0.96f else 0.94f,
                                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                )

                                enterSlide.togetherWith(exitSlide).using(SizeTransform(clip = false))
                            },
                            modifier = Modifier.fillMaxSize(),
                            label = "screen_open_close_transition"
                        ) { destination ->
                            if (destination is ScreenDestination.AdminDashboard && !isAdmin) return@AnimatedContent
                            if (currentUserId == "customer_session" &&
                                destination !is ScreenDestination.Home && destination !is ScreenDestination.ServiceDetail) {
                                Column(Modifier.padding(20.dp)) {
                                    Text(if (isHindi) "जारी रखने के लिए साइन इन करें।" else "Sign in to continue.")
                                    TextButton(onClick = onShowSignInScreen) {
                                        Text(if (isHindi) "साइन इन" else "Sign in")
                                    }
                                }
                                return@AnimatedContent
                            }
                            val customerDocuments = when (destination) {
                                is ScreenDestination.Documents, is ScreenDestination.OrderDetail,
                                is ScreenDestination.OrderForm, is ScreenDestination.OnlinePaymentFlow ->
                                    viewModel.customerDocumentsState.collectAsStateWithLifecycle().value
                                else -> emptyList()
                            }
                            val payments = when (destination) {
                                is ScreenDestination.AdminDashboard, is ScreenDestination.OnlinePaymentFlow,
                                is ScreenDestination.OrderDetail, is ScreenDestination.OrderConfirmation ->
                                    viewModel.paymentsState.collectAsStateWithLifecycle().value
                                else -> emptyList()
                            }
                            when (destination) {
                                is ScreenDestination.Home -> {
                                    HomeCatalogueScreen(
                                        servicesState = servicesState,
                                        searchQuery = searchQuery,
                                        selectedCategory = selectedCategory,
                                        isHindi = isHindi,
                                        isAdmin = isAdmin,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onSelectService = { service ->
                                            currentDestination = ScreenDestination.ServiceDetail(service)
                                        },
                                        onRetryCatalogue = viewModel::retryCatalogue,
                                        onSeedCatalogueAsAdmin = viewModel::seedDefaultServicesAsAdmin,
                                        onSaveServiceAsAdmin = { svc ->
                                            viewModel.saveServiceAsAdmin(svc)
                                        },
                                        contactConfig = contactConfig,
                                        defaultCustomerName = userProfile?.name?.ifBlank { currentUserDisplayName ?: "" }
                                            ?: (currentUserDisplayName ?: ""),
                                        defaultCustomerPhone = userProfile?.phone?.ifBlank { currentUserPhone ?: "" }
                                            ?: (currentUserPhone ?: ""),
                                        defaultCustomerAddress = userProfile?.address ?: "Kateya, Gopalganj, Bihar",
                                        canPlaceOrder = currentUserId != "customer_session",
                                        onSignInRequired = onShowSignInScreen,
                                        onQuickWhatsAppOrder = { service, customerName, customerPhone, detailsSummary ->
                                            viewModel.submitOrder(
                                                serviceId = service.id,
                                                customerName = customerName,
                                                customerPhone = customerPhone,
                                                applicantDetailsSummary = detailsSummary,
                                                documentLinks = emptyList(),
                                                upiReference = "",
                                                onOrderConfirmed = { confirmedOrder ->
                                                    currentDestination = ScreenDestination.OrderConfirmation(confirmedOrder)
                                                }
                                            )
                                        },
                                        onOpenConnectProfile = {
                                            currentDestination = ScreenDestination.Profile
                                        },
                                        openAddServiceTrigger = openAddServiceTrigger,
                                        onConsumeAddServiceTrigger = {
                                            openAddServiceTrigger = false
                                        },
                                        categories = categoriesState,
                                        selectedCategoryKey = selectedCategoryKey,
                                        onSelectCategoryKey = viewModel::selectCategoryByKey,
                                        onOpenAdminDashboard = { svcToEdit ->
                                            currentDestination = ScreenDestination.AdminDashboard(
                                                initialTab = if (svcToEdit != null) AdminDashboardTab.ADD_EDIT else AdminDashboardTab.OVERVIEW,
                                                initialEditingService = svcToEdit
                                            )
                                        },
                                        onOpenSupportSection = {
                                            activeQuickMenuSection = QuickMenuDialogSection.CONTACT_ME
                                        },
                                        headerSearchFocusTrigger = headerSearchFocusTrigger
                                    )
                                }

                                is ScreenDestination.ServiceDetail -> {
                                    val latestService = (servicesState as? UiState.Success)
                                        ?.data
                                        ?.find { it.id == destination.service.id }
                                        ?: destination.service

                                    ServiceDetailScreen(
                                        service = latestService,
                                        isHindi = isHindi,
                                        onBack = { currentDestination = ScreenDestination.Home },
                                        onStartOrder = { svc ->
                                            currentDestination = ScreenDestination.OrderForm(svc)
                                        },
                                        contactConfig = contactConfig,
                                        defaultCustomerName = userProfile?.name?.ifBlank { currentUserDisplayName ?: "" }
                                            ?: (currentUserDisplayName ?: ""),
                                        defaultCustomerPhone = userProfile?.phone?.ifBlank { currentUserPhone ?: "" }
                                            ?: (currentUserPhone ?: ""),
                                        defaultCustomerAddress = userProfile?.address ?: "Kateya, Gopalganj, Bihar",
                                        canPlaceOrder = currentUserId != "customer_session",
                                        onSignInRequired = onShowSignInScreen,
                                        onQuickWhatsAppOrder = { customerName, customerPhone, detailsSummary ->
                                            viewModel.submitOrder(
                                                serviceId = latestService.id,
                                                customerName = customerName,
                                                customerPhone = customerPhone,
                                                applicantDetailsSummary = detailsSummary,
                                                documentLinks = emptyList(),
                                                upiReference = "",
                                                onOrderConfirmed = { confirmedOrder ->
                                                    currentDestination = ScreenDestination.OrderConfirmation(confirmedOrder)
                                                }
                                            )
                                        },
                                        onStartOnlinePaymentFlow = { svc ->
                                            currentDestination = ScreenDestination.OnlinePaymentFlow(
                                                service = svc,
                                                initialStep = 1
                                            )
                                        }
                                    )
                                }

                                is ScreenDestination.OrderForm -> {
                                    val latestService = (servicesState as? UiState.Success)
                                        ?.data
                                        ?.find { it.id == destination.service.id }
                                        ?: destination.service

                                    OrderApplicationScreen(
                                        service = latestService,
                                        defaultName = userProfile?.name?.ifBlank { currentUserDisplayName ?: "" }
                                            ?: (currentUserDisplayName ?: ""),
                                        defaultPhone = userProfile?.phone?.ifBlank { currentUserPhone ?: "" }
                                            ?: (currentUserPhone ?: ""),
                                        defaultAddress = userProfile?.address ?: "Kateya, Gopalganj, Bihar",
                                        isHindi = isHindi,
                                        isSubmitting = isSubmittingOrder,
                                        onBack = {
                                            currentDestination = ScreenDestination.ServiceDetail(latestService)
                                        },
                                        onSubmitOrder = { name, phone, summary, docLinks, upiRef ->
                                            viewModel.submitOrder(
                                                serviceId = latestService.id,
                                                customerName = name,
                                                customerPhone = phone,
                                                applicantDetailsSummary = summary,
                                                documentLinks = docLinks,
                                                upiReference = upiRef,
                                                onOrderConfirmed = { confirmedOrder ->
                                                    currentDestination = ScreenDestination.OrderConfirmation(confirmedOrder)
                                                }
                                            )
                                        },
                                        contactConfig = contactConfig,
                                        customerDocuments = customerDocuments.filter { it.userId == currentUserId },
                                        onOpenDocumentUploadVault = { preselectedTypeKey ->
                                            currentDestination = ScreenDestination.Documents(
                                                initialPreselectedTypeKey = preselectedTypeKey,
                                                returnToServiceOrderForm = latestService
                                            )
                                        }
                                    )
                                }

                                is ScreenDestination.OrderConfirmation -> {
                                    OrderConfirmationScreen(
                                        paymentRecord = payments.firstOrNull { it.orderId == destination.order.id },
                                        order = destination.order,
                                        isHindi = isHindi,
                                        onTrackOrder = { confirmedOrder ->
                                            currentDestination = ScreenDestination.OrderDetail(
                                                orderId = confirmedOrder.id,
                                                initialOrder = confirmedOrder
                                            )
                                        },
                                        onBackToHome = {
                                            currentDestination = ScreenDestination.Home
                                        },
                                        contactConfig = contactConfig,
                                        onOpenDigitalReceiptFlow = { confirmedOrder, step ->
                                            val matchedSvc = availableServices.firstOrNull { it.id == confirmedOrder.serviceId }
                                                ?: ServiceItem(id = confirmedOrder.serviceId, title = confirmedOrder.serviceTitleSnapshot, price = confirmedOrder.priceSnapshot)
                                            val matchedPay = viewModel.findOrBuildPaymentForOrder(confirmedOrder)
                                            viewModel.setActivePaymentRecord(matchedPay)
                                            currentDestination = ScreenDestination.OnlinePaymentFlow(
                                                service = matchedSvc,
                                                initialStep = step,
                                                order = confirmedOrder,
                                                payment = matchedPay
                                            )
                                        }
                                    )
                                }

                                is ScreenDestination.OnlinePaymentFlow -> {
                                    checkoutState.SaveableStateProvider(destination.sessionKey) {
                                        var boundOrderId by rememberSaveable {
                                            mutableStateOf(destination.order?.id ?: destination.restoredOrderId)
                                        }
                                        var justCreated by remember { mutableStateOf<ServiceOrder?>(null) }
                                        val boundOrder = availableOrders.firstOrNull { it.id == boundOrderId } ?: justCreated ?: destination.order
                                        LaunchedEffect(boundOrderId) {
                                            if (boundOrderId.isNotBlank()) viewModel.offerUtrDraftRetry(boundOrderId)
                                        }
                                        val resolvedPayment = payments.firstOrNull { it.orderId == boundOrderId }
                                        val localPayment = viewModel.latestActivePayment.collectAsStateWithLifecycle().value?.takeIf { it.orderId == boundOrderId } ?: destination.payment
                                        val payment = listOfNotNull(localPayment, resolvedPayment).maxByOrNull { it.updatedAt ?: com.google.firebase.Timestamp(0, 0) }
                                        if (boundOrderId.isNotBlank() && (payment == null || boundOrder == null)) {
                                            Column(Modifier.padding(16.dp)) {
                                                Text(if (isHindi) "सेव किया गया ऑर्डर लोड हो रहा है…" else "Loading saved order…")
                                                TextButton(onClick = { currentDestination = ScreenDestination.MyOrders }) {
                                                    Text(if (isHindi) "मेरे ऑर्डर" else "My orders")
                                                }
                                            }
                                            return@SaveableStateProvider
                                        }
                                        OnlinePaymentAndReceiptFlowScreen(
                                            service = availableServices.firstOrNull { it.id == destination.service.id } ?: destination.service,
                                            activeOrder = boundOrder,
                                            activePayment = payment,
                                            customerDocuments = customerDocuments.filter { it.userId == currentUserId },
                                            businessSettings = contactConfig,
                                            paymentSettings = viewModel.paymentSettingsState.collectAsStateWithLifecycle().value,
                                            language = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
                                            defaultCustomerName = userProfile?.name?.ifBlank { currentUserDisplayName ?: "" }
                                                ?: (currentUserDisplayName ?: ""),
                                            defaultCustomerPhone = userProfile?.phone?.ifBlank { currentUserPhone ?: "" }
                                                ?: (currentUserPhone ?: ""),
                                            defaultCustomerEmail = userProfile?.email?.ifBlank { currentUserEmail ?: "" }
                                                ?: (currentUserEmail ?: ""),
                                            isAdminUser = isAdmin,
                                            initialStepNumber = destination.initialStep,
                                            onInitiateOrderAndPayment = { name, phone, email, summary, docLinks, discount, coupon, method, onCreated ->
                                                viewModel.initiateOrderAndPayment(
                                                    service = destination.service,
                                                    customerName = name,
                                                    customerPhone = phone,
                                                    customerEmail = email,
                                                    applicantDetailsSummary = summary,
                                                    documentLinks = docLinks,
                                                    discountAmount = discount,
                                                    couponCode = coupon,
                                                    paymentMethod = method,
                                                    onCreated = { order, savedPayment ->
                                                        justCreated = order
                                                        boundOrderId = order.id
                                                        onCreated(order, savedPayment)
                                                    }
                                                )
                                            },
                                            onSubmitManualPaymentClaim = { payId, ordId, utr, timeTxt, screenshotPath, method, onSubmitted ->
                                                viewModel.submitManualPaymentVerification(
                                                    paymentId = payId,
                                                    orderId = ordId,
                                                    transactionReference = utr,
                                                    paymentTimestampText = timeTxt,
                                                    screenshotPath = screenshotPath,
                                                    paymentMethod = method,
                                                    onSubmitted = onSubmitted
                                                )
                                            },
                                            onAdminVerifyPayment = { payId, newStatus, note ->
                                                viewModel.adminVerifyRejectOrRefundPayment(
                                                    paymentId = payId,
                                                    newStatus = newStatus,
                                                    verificationNote = note
                                                )
                                            },
                                            onOpenclassicOrderForm = {
                                                currentDestination = ScreenDestination.OrderForm(destination.service)
                                            },
                                            onOpenDocumentVault = {
                                                currentDestination = ScreenDestination.Documents(
                                                    returnToCheckout = destination
                                                )
                                            },
                                            onBackToHome = {
                                                if (destination.order != null) {
                                                    currentDestination = ScreenDestination.OrderDetail(
                                                        orderId = destination.order.id,
                                                        initialOrder = destination.order
                                                    )
                                                } else {
                                                    currentDestination = ScreenDestination.Home
                                                }
                                            },
                                            onStatusMessage = { msg ->
                                                if (msg.isNotBlank()) {
                                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    }
                                }

                                is ScreenDestination.MyOrders -> {
                                    MyOrdersScreen(
                                        ordersState = ordersState,
                                        selectedStatusFilter = selectedOrderStatusFilter,
                                        isHindi = isHindi,
                                        onSelectStatusFilter = viewModel::selectOrderStatusFilter,
                                        onSelectOrder = { order ->
                                            currentDestination = ScreenDestination.OrderDetail(
                                                orderId = order.id,
                                                initialOrder = order
                                            )
                                        },
                                        onBrowseServices = {
                                            currentDestination = ScreenDestination.Home
                                        }
                                    )
                                }

                                is ScreenDestination.OrderDetail -> {
                                    val observedOrder by remember(destination.orderId, viewModel) {
                                        viewModel.observeOrder(destination.orderId)
                                    }.collectAsStateWithLifecycle(initialValue = null)
                                    val liveOrder = observedOrder ?: (ordersState as? UiState.Success)
                                        ?.data?.find { it.id == destination.orderId } ?: destination.initialOrder
                                    if (liveOrder.userId != currentUserId && !isAdmin) return@AnimatedContent

                                    val confirmedPaymentConfig by viewModel.confirmedPaymentSettings.collectAsStateWithLifecycle()
                                    LaunchedEffect(destination.orderId) {
                                        viewModel.refreshPaymentSettings()
                                        viewModel.offerUtrDraftRetry(destination.orderId)
                                    }
                                    OrderDetailScreen(
                                        order = liveOrder,
                                        paymentRecord = payments.firstOrNull { it.orderId == liveOrder.id },
                                        documents = customerDocuments.filter { it.userId == liveOrder.userId },
                                        currentUserId = currentUserId,
                                        paymentConfig = confirmedPaymentConfig,
                                        isHindi = isHindi,
                                        isAdmin = isAdmin,
                                        onBack = { currentDestination = ScreenDestination.MyOrders },
                                        onSubmitUpiReference = viewModel::submitUpiReference,
                                        onCancelOrder = viewModel::cancelOrder,
                                        onAdminUpdateOrder = { orderId, status, paymentStatus, adminNotes, deliveryFileUrl, rejectionReason ->
                                            viewModel.adminUpdateOrder(
                                                orderId = orderId,
                                                status = status,
                                                paymentStatus = paymentStatus,
                                                adminNotes = adminNotes,
                                                deliveryFileUrl = deliveryFileUrl,
                                                rejectionOrCancelReason = rejectionReason,
                                                onAutoNotificationDispatched = { autoCampaign ->
                                                    if (autoCampaign != null) {
                                                        coroutineScope.launch {
                                                            notificationPrefsRepo.cacheIncomingNotification(autoCampaign)
                                                        }
                                                        if (autoCampaign.targetUserId == currentUserId &&
                                                            notificationPrefsState.masterNotificationsEnabled
                                                        ) {
                                                            NotificationChannelHelper.showSystemNotification(
                                                                context = context,
                                                                notificationId = autoCampaign.id,
                                                                title = autoCampaign.title,
                                                                message = autoCampaign.message,
                                                                category = autoCampaign.category,
                                                                deepLinkRoute = autoCampaign.deepLinkRoute,
                                                                targetServiceId = autoCampaign.targetServiceId,
                                                                channelId = NotificationChannelHelper.CHANNEL_ORDERS_ID
                                                            )
                                                        }
                                                    }
                                                }
                                            )
                                        },
                                        contactConfig = contactConfig,
                                        onOpenDocumentUploadForOrder = { ordId, ordNum ->
                                            currentDestination = ScreenDestination.Documents(
                                                attachToOrderId = ordId,
                                                attachToOrderNumber = ordNum,
                                                returnToOrderDetail = liveOrder
                                            )
                                        },
                                        onUploadRequestedDocument = {
                                            liveOrder.pendingDocumentRequest()?.let { request ->
                                                val spec = com.example.data.model.DocumentUploadCatalog.matchServiceRequirementToType(request.instructions)
                                                currentDestination = ScreenDestination.Documents(
                                                    initialPreselectedTypeKey = spec?.typeKey ?: "other",
                                                    attachToOrderId = liveOrder.id,
                                                    attachToOrderNumber = liveOrder.orderNumber,
                                                    documentRequestId = request.id,
                                                    returnToOrderDetail = liveOrder
                                                )
                                            }
                                        },
                                        onUseRequestedUpload = { document ->
                                            liveOrder.pendingDocumentRequest()?.let { request ->
                                                viewModel.attachDocumentsToExistingOrder(liveOrder.id, liveOrder.orderNumber,
                                                    listOf(document.id), listOf(document.toOrderAttachmentReference()), request.id)
                                            }
                                        },
                                        onSaveApplicationTracking = { viewModel.saveApplicationTracking(liveOrder.id, it) },
                                        onRequestApplicationDocument = { viewModel.requestOrderDocument(liveOrder.id, it) },
                                        onCloseApplicationDocumentRequest = { id, reviewed ->
                                            viewModel.closeOrderDocumentRequest(liveOrder.id, id, reviewed)
                                        },
                                        onUploadApplicationDelivery = { viewModel.uploadOrderDelivery(context, it, liveOrder) },
                                        isSavingApplication = isSubmittingOrder,
                                        onOpenDigitalReceiptFlow = { ord, step ->
                                            val matchedSvc = availableServices.firstOrNull { it.id == ord.serviceId }
                                                ?: ServiceItem(id = ord.serviceId, title = ord.serviceTitleSnapshot, price = ord.priceSnapshot)
                                            val matchedPay = viewModel.findOrBuildPaymentForOrder(ord)
                                            viewModel.setActivePaymentRecord(matchedPay)
                                            currentDestination = ScreenDestination.OnlinePaymentFlow(
                                                service = matchedSvc,
                                                initialStep = step,
                                                order = ord,
                                                payment = matchedPay
                                            )
                                        }
                                    )
                                }

                                is ScreenDestination.Documents -> {
                                    DocumentUploadSystemRootScreen(
                                        isHindi = isHindi,
                                        isAdmin = isAdmin,
                                        currentUserId = currentUserId,
                                        documents = customerDocuments,
                                        initialReplacingDocumentId = destination.initialReplacingDocId,
                                        initialPreselectedTypeKey = destination.initialPreselectedTypeKey,
                                        attachToOrderId = destination.attachToOrderId,
                                        attachToOrderNumber = destination.attachToOrderNumber,
                                        onOpenNotifications = { showNotificationsDialog = true },
                                        onSaveOrReplaceDocument = { id, name, type, category, categoryLabel, fileName, format, mime,
                                            size, path, localPath, expiry, reuse, orderId, orderNumber, onSaved ->
                                            viewModel.saveOrReplaceDocument(id, name, type, category, categoryLabel, fileName, format, mime,
                                                size, path, localPath, expiry, reuse, orderId, orderNumber, destination.documentRequestId, onSaved)
                                        },
                                        onDeleteDocument = viewModel::deleteCustomerDocument,
                                        onAdminVerifyOrReject = viewModel::adminVerifyOrRejectDocument,
                                        onStatusMessage = { msg ->
                                            // Trigger banner feedback via ViewModel or toast
                                            if (msg.isNotBlank()) {
                                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onReturnToOrderIfAttached = {
                                            when {
                                                destination.returnToOrderDetail != null -> {
                                                    currentDestination = ScreenDestination.OrderDetail(
                                                        orderId = destination.returnToOrderDetail.id,
                                                    initialOrder = destination.returnToOrderDetail
                                                    )
                                                }
                                                destination.returnToCheckout != null -> currentDestination = destination.returnToCheckout
                                                destination.returnToServiceOrderForm != null -> {
                                                    currentDestination = ScreenDestination.OrderForm(destination.returnToServiceOrderForm)
                                                }
                                                else -> {
                                                    currentDestination = ScreenDestination.MyOrders
                                                }
                                            }
                                        }
                                    )
                                }

                                is ScreenDestination.Profile -> {
                                    val authoritativePrefs = notificationPrefsState.copy(
                                        systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context)
                                    )
                                    ProfileAndHelpScreen(
                                        userProfile = userProfile,
                                        userEmail = currentUserEmail ?: currentUserPhone?.let { "+91 $it" },
                                        userDisplayName = currentUserDisplayName,
                                        isHindi = isHindi,
                                        isDarkTheme = isDarkTheme,
                                        isAdmin = isAdmin,
                                        onToggleLanguage = onToggleLanguage,
                                        onToggleTheme = onToggleTheme,
                                        onSaveProfile = viewModel::saveUserProfile,
                                        onSignOut = {
                                            signOutUser(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onSignOutComplete = {
                                                    onShowSignInScreen()
                                                },
                                                scope = coroutineScope
                                            )
                                        },
                                        contactConfig = contactConfig,
                                        onUpdateContactConfig = viewModel::updateCenterContactConfig,
                                        onOpenAuthOptions = onShowSignInScreen,
                                        onGoogleAdminLoginAndOpenPanel = triggerGoogleAdminSignInAndOpenPanel,
                                        onOpenAdminDashboard = {
                                            currentDestination = ScreenDestination.AdminDashboard(AdminDashboardTab.OVERVIEW)
                                        },
                                        notificationPreferencesState = authoritativePrefs,
                                        onRequestOrOpenSystemNotificationPermission = requestOrOpenSystemNotificationSettings,
                                        onMasterNotificationsToggle = { enabled ->
                                            coroutineScope.launch {
                                                notificationPrefsRepo.setMasterNotificationsEnabled(enabled)
                                                val instId = notificationPrefsRepo.ensureInstallationId()
                                                val token = notificationPrefsRepo.fetchOrGetFcmToken()
                                                viewModel.syncFcmDeviceRegistration(
                                                    deviceId = notificationPrefsRepo.buildUserScopedDeviceId(instId, currentUserId),
                                                    fcmToken = token,
                                                    notificationsEnabled = enabled,
                                                    systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context),
                                                    promotionalOptIn = notificationPrefsState.promotionalOptIn,
                                                    subscribedTopics = notificationPrefsState.subscribedTopics,
                                                    isTestDevice = notificationPrefsState.isRegisteredTestDevice,
                                                    announceResult = true
                                                )
                                            }
                                        },
                                        onPromotionalNotificationsToggle = { enabled ->
                                            coroutineScope.launch {
                                                notificationPrefsRepo.setPromotionalOptIn(enabled)
                                                val instId = notificationPrefsRepo.ensureInstallationId()
                                                val token = notificationPrefsRepo.fetchOrGetFcmToken()
                                                viewModel.syncFcmDeviceRegistration(
                                                    deviceId = notificationPrefsRepo.buildUserScopedDeviceId(instId, currentUserId),
                                                    fcmToken = token,
                                                    notificationsEnabled = notificationPrefsState.masterNotificationsEnabled,
                                                    systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context),
                                                    promotionalOptIn = enabled,
                                                    subscribedTopics = notificationPrefsState.subscribedTopics,
                                                    isTestDevice = notificationPrefsState.isRegisteredTestDevice,
                                                    announceResult = true
                                                )
                                            }
                                        },
                                        onTopicSubscriptionToggle = { topicKey, subscribed ->
                                            coroutineScope.launch {
                                                notificationPrefsRepo.toggleTopicSubscription(topicKey, subscribed)
                                                val instId = notificationPrefsRepo.ensureInstallationId()
                                                val token = notificationPrefsRepo.fetchOrGetFcmToken()
                                                val updatedTopics = if (subscribed) {
                                                    notificationPrefsState.subscribedTopics + topicKey
                                                } else {
                                                    notificationPrefsState.subscribedTopics - topicKey
                                                }
                                                viewModel.syncFcmDeviceRegistration(
                                                    deviceId = notificationPrefsRepo.buildUserScopedDeviceId(instId, currentUserId),
                                                    fcmToken = token,
                                                    notificationsEnabled = notificationPrefsState.masterNotificationsEnabled,
                                                    systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context),
                                                    promotionalOptIn = notificationPrefsState.promotionalOptIn,
                                                    subscribedTopics = updatedTopics,
                                                    isTestDevice = notificationPrefsState.isRegisteredTestDevice,
                                                    announceResult = false
                                                )
                                            }
                                        }
                                    )
                                }

                                is ScreenDestination.AdminDashboard -> {
                                    AdminDashboardScreen(
                                        onFindOrder = viewModel::searchAdminOrders,
                                        recordLimit = viewModel.adminWindow.collectAsStateWithLifecycle().value,
                                        onLoadOlderRecords = viewModel::loadOlderRecords,
                                        services = availableServices,
                                        categories = categoriesState,
                                        orders = availableOrders,
                                        contactConfig = contactConfig,
                                        isHindi = isHindi,
                                        isAdmin = isAdmin,
                                        initialTab = destination.initialTab,
                                        initialEditingService = destination.initialEditingService,
                                        onBackToHome = {
                                            currentDestination = ScreenDestination.Home
                                        },
                                        onSaveService = viewModel::saveServiceAsAdmin,
                                        onArchiveOrRestoreService = viewModel::archiveOrRestoreServiceAsAdmin,
                                        onPermanentlyDeleteService = viewModel::permanentlyDeleteServiceAsAdmin,
                                        onPublishServiceOrder = viewModel::reorderServicesAsAdmin,
                                        onSaveCategory = viewModel::saveCategoryAsAdmin,
                                        onReorderCategories = viewModel::reorderCategoriesAsAdmin,
                                        onDeleteCategoryWithReassignment = { cat, targetKey ->
                                            viewModel.deleteCategoryWithReassignmentAsAdmin(cat.key, targetKey)
                                        },
                                        onSaveContactConfig = viewModel::updateCenterContactConfig,
                                        onSeedDefaultCatalogue = viewModel::seedDefaultServicesAsAdmin,
                                        onOpenOrderDetail = { order ->
                                            currentDestination = ScreenDestination.OrderDetail(
                                                orderId = order.id,
                                                initialOrder = order
                                            )
                                        },
                                        onAdminQuickUpdateOrder = { orderId, status, paymentStatus, adminNotes, deliveryFileUrl ->
                                            viewModel.adminUpdateOrder(
                                                orderId = orderId,
                                                status = status,
                                                paymentStatus = paymentStatus,
                                                adminNotes = adminNotes,
                                                deliveryFileUrl = deliveryFileUrl,
                                                onAutoNotificationDispatched = { autoCampaign ->
                                                    if (autoCampaign != null) {
                                                        coroutineScope.launch {
                                                            notificationPrefsRepo.cacheIncomingNotification(autoCampaign)
                                                        }
                                                        if (autoCampaign.targetUserId == currentUserId &&
                                                            notificationPrefsState.masterNotificationsEnabled
                                                        ) {
                                                            NotificationChannelHelper.showSystemNotification(
                                                                context = context,
                                                                notificationId = autoCampaign.id,
                                                                title = autoCampaign.title,
                                                                message = autoCampaign.message,
                                                                category = autoCampaign.category,
                                                                deepLinkRoute = autoCampaign.deepLinkRoute,
                                                                targetServiceId = autoCampaign.targetServiceId,
                                                                channelId = NotificationChannelHelper.CHANNEL_ORDERS_ID
                                                            )
                                                        }
                                                    }
                                                }
                                            )
                                        },
                                        notificationHistory = viewModel.adminNotificationHistoryState.collectAsStateWithLifecycle().value,
                                        registeredDevices = viewModel.adminRegisteredDevicesState.collectAsStateWithLifecycle().value,
                                        isSendingNotification = isSendingNotification,
                                        isCurrentDeviceTestDevice = notificationPrefsState.isRegisteredTestDevice,
                                        onRegisterCurrentDeviceAsTestDevice = {
                                            coroutineScope.launch {
                                                val nextTestState = !notificationPrefsState.isRegisteredTestDevice
                                                notificationPrefsRepo.setRegisteredTestDevice(nextTestState)
                                                val instId = notificationPrefsRepo.ensureInstallationId()
                                                val token = notificationPrefsRepo.fetchOrGetFcmToken()
                                                viewModel.syncFcmDeviceRegistration(
                                                    deviceId = notificationPrefsRepo.buildUserScopedDeviceId(instId, currentUserId),
                                                    fcmToken = token,
                                                    notificationsEnabled = notificationPrefsState.masterNotificationsEnabled,
                                                    systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context),
                                                    promotionalOptIn = notificationPrefsState.promotionalOptIn,
                                                    subscribedTopics = notificationPrefsState.subscribedTopics,
                                                    isTestDevice = nextTestState,
                                                    announceResult = true
                                                )
                                            }
                                        },
                                        onSendPushNotification = { title, message, imageUrl, category, audienceType, targetTopic, targetUserId, targetUserEmail, targetDeviceId, deepLinkRoute, targetServiceId, actionLabel, idempotencyKey, expiresInDays ->
                                            viewModel.sendPushNotificationAsAdmin(
                                                title = title,
                                                message = message,
                                                imageUrl = imageUrl,
                                                category = category,
                                                audienceType = audienceType,
                                                targetTopic = targetTopic,
                                                targetUserId = targetUserId,
                                                targetUserEmail = targetUserEmail,
                                                targetDeviceId = targetDeviceId,
                                                deepLinkRoute = deepLinkRoute,
                                                targetServiceId = targetServiceId,
                                                actionLabel = actionLabel,
                                                idempotencyKey = idempotencyKey,
                                                expiresInDays = expiresInDays,
                                                onSentSuccess = { campaign ->
                                                    // Also post a local system notification if this device matches the audience & OS permission is granted
                                                    NotificationChannelHelper.showSystemNotification(
                                                        context = context,
                                                        notificationId = campaign.id,
                                                        title = campaign.title,
                                                        message = campaign.message,
                                                        category = campaign.category,
                                                        deepLinkRoute = campaign.deepLinkRoute,
                                                        targetServiceId = campaign.targetServiceId
                                                    )
                                                }
                                            )
                                        },
                                        payments = payments,
                                        paymentSettings = viewModel.paymentSettingsState.collectAsStateWithLifecycle().value,
                                        onVerifyOrUpdatePayment = viewModel::adminVerifyRejectOrRefundPayment,
                                        onSavePaymentSettings = viewModel::savePaymentSettingsAsAdmin
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showFirstLaunchNotifRationale) {
                FirstLaunchNotificationRationaleDialog(
                    isHindi = isHindi,
                    onAllowClicked = {
                        showFirstLaunchNotifRationale = false
                        coroutineScope.launch { notificationPrefsRepo.markFirstLaunchPromptSeen() }
                        requestOrOpenSystemNotificationSettings()
                    },
                    onDismissClicked = {
                        showFirstLaunchNotifRationale = false
                        coroutineScope.launch { notificationPrefsRepo.markFirstLaunchPromptSeen() }
                    }
                )
            }

            if (showNotificationsDialog) {
                CustomerNotificationInboxDialog(
                    isHindi = isHindi,
                    notifications = customerNotifications,
                    readNotificationIds = readNotificationIds,
                    onMarkAsRead = { notifId ->
                        coroutineScope.launch { notificationPrefsRepo.markNotificationReadLocally(notifId) }
                        viewModel.markNotificationRead(notifId)
                    },
                    onMarkAllAsRead = {
                        val allIds = customerNotifications.map { it.id }
                        coroutineScope.launch { notificationPrefsRepo.markAllNotificationsReadLocally(allIds) }
                        viewModel.markAllNotificationsRead()
                    },
                    onOpenDeepLink = { campaign ->
                        showNotificationsDialog = false
                        navigateToDeepLinkSafely(
                            campaign.id,
                            campaign.deepLinkRoute,
                            campaign.targetServiceId
                        )
                    },
                    onOpenPreferences = {
                        showNotificationsDialog = false
                        currentDestination = ScreenDestination.Profile
                    },
                    onDismiss = { showNotificationsDialog = false }
                )
            }

            if (activeQuickMenuSection != null) {
                TopBarQuickMenuModalDialog(
                    section = activeQuickMenuSection!!,
                    contactConfig = contactConfig,
                    services = availableServices,
                    isHindi = isHindi,
                    isAdmin = isAdmin,
                    cloudDocCount = cloudDocCount,
                    onDismiss = { activeQuickMenuSection = null },
                    onEditContactsInProfile = {
                        currentDestination = ScreenDestination.Profile
                    },
                    onSelectServiceForApply = { svc ->
                        currentDestination = ScreenDestination.ServiceDetail(svc)
                    },
                    onSelectServiceForWhatsApp = { svc ->
                        if (currentUserId == "customer_session") onShowSignInScreen()
                        else quickWhatsAppServiceFromMenu = svc
                    },
                    onAddNewServiceAsAdmin = {
                        currentDestination = ScreenDestination.Home
                        openAddServiceTrigger = true
                    },
                    onSyncDefaultCatalogueAsAdmin = {
                        viewModel.seedDefaultServicesAsAdmin()
                    },
                    onOpenOrdersManagement = {
                        currentDestination = ScreenDestination.MyOrders
                    },
                    onOpenAdminDashboard = {
                        if (isAdmin) currentDestination = ScreenDestination.AdminDashboard()
                    },
                    onAdminGoogleLoginAndOpenDashboard = triggerGoogleAdminSignInAndOpenPanel
                )
            }

            if (quickWhatsAppServiceFromMenu != null) {
                val targetSvc = quickWhatsAppServiceFromMenu!!
                QuickWhatsAppOrderDialog(
                    service = targetSvc,
                    contactConfig = contactConfig,
                    defaultName = userProfile?.name?.ifBlank { currentUserDisplayName ?: "" }
                        ?: (currentUserDisplayName ?: ""),
                    defaultPhone = userProfile?.phone?.ifBlank { currentUserPhone ?: "" }
                        ?: (currentUserPhone ?: ""),
                    defaultAddress = userProfile?.address ?: "Kateya, Gopalganj, Bihar",
                    isHindi = isHindi,
                    onDismiss = { quickWhatsAppServiceFromMenu = null },
                    onOrderCreatedThroughWhatsApp = { customerName, customerPhone, detailsSummary ->
                        viewModel.submitOrder(
                            serviceId = targetSvc.id,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            applicantDetailsSummary = detailsSummary,
                            documentLinks = emptyList(),
                            upiReference = "",
                            onOrderConfirmed = { confirmedOrder ->
                                currentDestination = ScreenDestination.OrderConfirmation(confirmedOrder)
                            }
                        )
                        quickWhatsAppServiceFromMenu = null
                    }
                )
            }
        }
    }
}


