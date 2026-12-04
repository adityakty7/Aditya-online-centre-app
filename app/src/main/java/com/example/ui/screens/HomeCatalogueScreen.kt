package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CenterContactConfig
import com.example.data.model.DefaultCatalogueSeed
import com.example.data.model.ServiceCategory
import com.example.data.model.ServiceCategoryItem
import com.example.data.model.ServiceItem
import com.example.data.model.WhatsAppOrderHelper
import com.example.ui.components.ConnectWithMeCard
import com.example.ui.components.CustomerDocumentLockerDialog
import com.example.ui.components.CyberToolsAndStatusHubCard
import com.example.ui.components.FuturisticGradientButton
import com.example.ui.components.Glowing3DIconBadge
import com.example.ui.components.LiveShopNoticeTickerCard
import com.example.ui.components.PhotoSignatureResizerDialog
import com.example.ui.components.PulsingDotIndicator
import com.example.ui.components.QuickWhatsAppOrderDialog
import com.example.ui.components.SarkariJobAdmitResultBoardCard
import com.example.ui.components.WhatsAppBrandGreen
import com.example.ui.components.bounceClick
import com.example.ui.components.glassCardContainerColor
import com.example.ui.components.glassSpecularBorderBrush
import com.example.ui.components.glassSurfaceOverlayBrush
import com.example.ui.components.launchExternalUriSafely
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.StatusVerifiedGreen
import com.example.ui.theme.VividViolet
import com.example.viewmodel.UiState
import kotlinx.coroutines.launch

fun ServiceCategory.iconAndAccent(): Pair<ImageVector, Color> = when (this) {
    ServiceCategory.ALL -> Icons.Default.AutoAwesome to ElectricCyan
    ServiceCategory.RESUME -> Icons.Default.Badge to ElectricCyan
    ServiceCategory.GOV_FORM -> Icons.Default.AccountBalance to ElectricBlueBright
    ServiceCategory.SCHOLARSHIP -> Icons.Default.School to LuminousPurple
    ServiceCategory.PDF_DOC -> Icons.Default.PictureAsPdf to Color(0xFF38BDF8)
    ServiceCategory.CERTIFICATE -> Icons.Default.VerifiedUser to StatusVerifiedGreen
}

/**
 * Represents a shortcut or category tile in the Reference Home Screen ("Quick-Access" & "All Services" 4-column grid).
 */
private data class HomeServiceShortcutSpec(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val icon: ImageVector,
    val accentColor: Color,
    val targetCategoryKey: String,
    val matchKeywords: List<String> = emptyList(),
    val drawableResId: Int,
    val sortOrder: Long = 100L
) {
    fun localizedLabel(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
}

@Composable
fun HomeCatalogueScreen(
    servicesState: UiState<List<ServiceItem>>,
    searchQuery: String,
    selectedCategory: ServiceCategory,
    isHindi: Boolean,
    isAdmin: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (ServiceCategory) -> Unit,
    onSelectService: (ServiceItem) -> Unit,
    onSeedCatalogueAsAdmin: () -> Unit,
    onSaveServiceAsAdmin: (ServiceItem) -> Unit,
    contactConfig: CenterContactConfig = CenterContactConfig(),
    defaultCustomerName: String = "",
    defaultCustomerPhone: String = "",
    defaultCustomerAddress: String = "Kateya, Gopalganj, Bihar",
    canPlaceOrder: Boolean = true,
    onSignInRequired: () -> Unit = {},
    onQuickWhatsAppOrder: (
        service: ServiceItem,
        customerName: String,
        customerPhone: String,
        detailsSummary: String
    ) -> Unit = { _, _, _, _ -> },
    onOpenConnectProfile: (() -> Unit)? = null,
    openAddServiceTrigger: Boolean = false,
    onConsumeAddServiceTrigger: () -> Unit = {},
    categories: List<ServiceCategoryItem> = emptyList(),
    onOpenAdminDashboard: (initialServiceToEdit: ServiceItem?) -> Unit = {},
    selectedCategoryKey: String = selectedCategory.key,
    onSelectCategoryKey: (String) -> Unit = { key ->
        onSelectCategory(ServiceCategory.fromKey(key))
    },
    onOpenSupportSection: (() -> Unit)? = null,
    headerSearchFocusTrigger: Int = 0,
    onWhatsAppInquiryTriggered: (service: ServiceItem, inquiryUrl: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var editingService by remember { mutableStateOf<ServiceItem?>(null) }
    var pendingStatusToggleService by remember { mutableStateOf<ServiceItem?>(null) }
    var quickWhatsAppService by remember { mutableStateOf<ServiceItem?>(null) }
    var showPhotoResizerDialog by remember { mutableStateOf(false) }
    var showDocumentLockerDialog by remember { mutableStateOf(false) }
    var isAdminToolsExpanded by remember { mutableStateOf(false) }
    var activeShortcutSpec by remember { mutableStateOf<HomeServiceShortcutSpec?>(null) }
    var isAllServicesCatalogueMode by remember { mutableStateOf(false) }
    var lastCategoryNavTimestampMs by remember { mutableStateOf(0L) }
    var lastCategoryNavTargetId by remember { mutableStateOf("") }

    val handleWhatsAppServiceInquiry: (ServiceItem) -> Unit = { svc ->
        val inquiryUrl = WhatsAppOrderHelper.buildServiceInquiryWhatsAppUrl(
            contactConfig = contactConfig,
            service = svc,
            isHindi = isHindi
        )
        onWhatsAppInquiryTriggered(svc, inquiryUrl)
        launchExternalUriSafely(context, inquiryUrl)
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(headerSearchFocusTrigger) {
        if (headerSearchFocusTrigger > 0) {
            listState.animateScrollToItem(0)
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val dynamicCategories = remember(categories) {
        val allChip = ServiceCategoryItem(
            id = "all",
            key = "all",
            labelEn = "All Services",
            labelHi = "सभी सेवाएं",
            iconKey = "auto_awesome",
            sortOrder = 0L,
            active = true
        )
        val baseCats = if (categories.isNotEmpty()) {
            categories.filter { it.active && !it.key.equals("all", ignoreCase = true) }.sortedBy { it.sortOrder }
        } else {
            com.example.data.model.DefaultCategorySeed.categories.sortedBy { it.sortOrder }
        }
        listOf(allChip) + baseCats
    }

    val quickAccessShortcuts = remember {
        listOf(
            HomeServiceShortcutSpec(
                id = "aadhaar",
                labelEn = "Aadhaar",
                labelHi = "आधार",
                icon = Icons.Default.Fingerprint,
                accentColor = Color(0xFFF97316),
                targetCategoryKey = "certificate",
                matchKeywords = listOf("aadhaar", "आधार", "rtps", "certificate", "uidai"),
                drawableResId = R.drawable.cover_aadhaar,
                sortOrder = 1L
            ),
            HomeServiceShortcutSpec(
                id = "pan",
                labelEn = "PAN",
                labelHi = "पैन कार्ड",
                icon = Icons.Default.CreditCard,
                accentColor = ElectricBlueBright,
                targetCategoryKey = "certificate",
                matchKeywords = listOf("pan", "पैन", "nsdl", "uti"),
                drawableResId = R.drawable.cover_pan,
                sortOrder = 2L
            ),
            HomeServiceShortcutSpec(
                id = "voter_id",
                labelEn = "Voter ID",
                labelHi = "वोटर आईडी",
                icon = Icons.Default.HowToVote,
                accentColor = LuminousPurple,
                targetCategoryKey = "gov_form",
                matchKeywords = listOf("voter", "वोटर", "epic", "election"),
                drawableResId = R.drawable.cover_voter,
                sortOrder = 3L
            ),
            HomeServiceShortcutSpec(
                id = "passport",
                labelEn = "Passport",
                labelHi = "पासपोर्ट",
                icon = Icons.Default.Public,
                accentColor = Color(0xFF10B981),
                targetCategoryKey = "gov_form",
                matchKeywords = listOf("passport", "पासपोर्ट", "visa", "police verification"),
                drawableResId = R.drawable.cover_passport,
                sortOrder = 4L
            )
        )
    }

    val referenceGridCategories = remember(categories) {
        val standardTwelve = listOf(
            HomeServiceShortcutSpec(
                id = "aadhaar_services",
                labelEn = "Aadhaar Services",
                labelHi = "आधार सेवाएं",
                icon = Icons.Default.Fingerprint,
                accentColor = Color(0xFFF97316),
                targetCategoryKey = "certificate",
                matchKeywords = listOf("aadhaar", "आधार", "rtps", "certificate", "uidai"),
                drawableResId = R.drawable.cover_aadhaar,
                sortOrder = 1L
            ),

            HomeServiceShortcutSpec(
                id = "pan_card",
                labelEn = "PAN Card",
                labelHi = "पैन कार्ड",
                icon = Icons.Default.CreditCard,
                accentColor = Color(0xFF3B82F6),
                targetCategoryKey = "certificate",
                matchKeywords = listOf("pan", "पैन", "nsdl", "uti"),
                drawableResId = R.drawable.cover_pan,
                sortOrder = 2L
            ),

            HomeServiceShortcutSpec(
                id = "voter_id",
                labelEn = "Voter ID",
                labelHi = "वोटर आईडी",
                icon = Icons.Default.HowToVote,
                accentColor = Color(0xFFA855F7),
                targetCategoryKey = "gov_form",
                matchKeywords = listOf("voter", "वोटर", "epic", "election"),
                drawableResId = R.drawable.cover_voter,
                sortOrder = 3L
            ),

            HomeServiceShortcutSpec(
                id = "passport",
                labelEn = "Passport",
                labelHi = "पासपोर्ट",
                icon = Icons.Default.Public,
                accentColor = Color(0xFF10B981),
                targetCategoryKey = "gov_form",
                matchKeywords = listOf("passport", "पासपोर्ट", "visa"),
                drawableResId = R.drawable.cover_passport,
                sortOrder = 4L
            ),

            HomeServiceShortcutSpec(
                id = "gov_schemes",
                labelEn = "Government Schemes",
                labelHi = "सरकारी योजनाएं",
                icon = Icons.Default.AccountBalance,
                accentColor = Color(0xFFFBBF24),
                targetCategoryKey = "gov_form",
                matchKeywords = listOf("scheme", "rtps", "caste", "income", "residence", "kisan", "जाति", "आय", "निवास"),
                drawableResId = R.drawable.cover_certificate,
                sortOrder = 5L
            ),

            HomeServiceShortcutSpec(
                id = "railway_ticket",
                labelEn = "Railway Ticket",
                labelHi = "रेलवे टिकट",
                icon = Icons.Default.Train,
                accentColor = Color(0xFFEF4444),
                targetCategoryKey = "railway_ticket",
                matchKeywords = listOf("rail", "train", "irctc", "ticket", "रेलवे"),
                drawableResId = R.drawable.cover_train,
                sortOrder = 6L
            ),

            HomeServiceShortcutSpec(
                id = "flight_ticket",
                labelEn = "Flight Ticket",
                labelHi = "फ्लाइट टिकट",
                icon = Icons.Default.Flight,
                accentColor = Color(0xFF38BDF8),
                targetCategoryKey = "flight_ticket",
                matchKeywords = listOf("flight", "air", "फ्लाइट", "airline"),
                drawableResId = R.drawable.cover_flight,
                sortOrder = 7L
            ),

            HomeServiceShortcutSpec(
                id = "bus_ticket",
                labelEn = "Bus Ticket",
                labelHi = "बस टिकट",
                icon = Icons.Default.DirectionsBus,
                accentColor = Color(0xFF10B981),
                targetCategoryKey = "bus_ticket",
                matchKeywords = listOf("bus", "travel", "बस"),
                drawableResId = R.drawable.cover_bus,
                sortOrder = 8L
            ),

            HomeServiceShortcutSpec(
                id = "education_services",
                labelEn = "Education Services",
                labelHi = "शिक्षा व छात्रवृत्ति",
                icon = Icons.Default.School,
                accentColor = Color(0xFF8B5CF6),
                targetCategoryKey = "scholarship",
                matchKeywords = listOf("scholarship", "छात्रवृत्ति", "admission", "nsp", "pms", "board", "university"),
                drawableResId = R.drawable.cover_scholarship,
                sortOrder = 9L
            ),

            HomeServiceShortcutSpec(
                id = "online_form_filling",
                labelEn = "Online Form Filling",
                labelHi = "ऑनलाइन फॉर्म",
                icon = Icons.Default.Description,
                accentColor = ElectricCyan,
                targetCategoryKey = "gov_form",
                matchKeywords = listOf("form", "exam", "job", "ssc", "bpsc", "police", "फॉर्म", "नौकरी"),
                drawableResId = R.drawable.cover_application,
                sortOrder = 10L
            ),

            HomeServiceShortcutSpec(
                id = "doc_print_scan",
                labelEn = "Document Print & Scan",
                labelHi = "प्रिंट और स्कैन",
                icon = Icons.Default.Print,
                accentColor = Color(0xFFEF4444),
                targetCategoryKey = "pdf_doc",
                matchKeywords = listOf("pdf", "print", "scan", "typing", "compress", "merge", "पीडीएफ", "टाइपिंग"),
                drawableResId = R.drawable.cover_scan,
                sortOrder = 11L
            ),

            HomeServiceShortcutSpec(
                id = "other_services",
                labelEn = "Other Services",
                labelHi = "अन्य सेवाएं",
                icon = Icons.Default.GridView,
                accentColor = Color(0xFF14B8A6),
                targetCategoryKey = "resume",
                matchKeywords = listOf("resume", "biodata", "cv", "रिज्यूमे", "बायोडाटा"),
                drawableResId = R.drawable.cover_folder,
                sortOrder = 12L
            )
        )

        val categoryByKey = categories.associateBy { it.key.lowercase() }
        val mergedStandard = standardTwelve.mapNotNull { spec ->
            val overrideCat = categoryByKey[spec.id.lowercase()]
            if (overrideCat != null) {
                if (!overrideCat.active) {
                    null
                } else {
                    spec.copy(
                        labelEn = overrideCat.labelEn.ifBlank { spec.labelEn },
                        labelHi = overrideCat.labelHi.ifBlank { spec.labelHi },
                        sortOrder = overrideCat.sortOrder
                    )
                }
            } else {
                spec
            }
        }.sortedBy { it.sortOrder }

        val standardAndBaseKeys = setOf(
            "all", "resume", "gov_form", "scholarship", "pdf_doc", "certificate",
            "aadhaar_services", "pan_card", "voter_id", "passport",
            "gov_schemes", "railway_ticket", "flight_ticket", "bus_ticket",
            "education_services", "online_form_filling", "doc_print_scan", "other_services"
        )
        val extraCustomCategories = categories
            .filter { it.active && it.key.lowercase() !in standardAndBaseKeys }
            .sortedBy { it.sortOrder }
            .map { customCat ->
                val (iconVec, accent) = resolveAdminServiceIcon(customCat.iconKey, customCat.key)
                HomeServiceShortcutSpec(
                    id = customCat.key,
                    labelEn = customCat.labelEn,
                    labelHi = customCat.labelHi.ifBlank { customCat.labelEn },
                    icon = iconVec,
                    accentColor = accent,
                    targetCategoryKey = customCat.key,
                    matchKeywords = listOf(customCat.key.lowercase(), customCat.labelEn.lowercase()),
                    drawableResId = R.drawable.cover_folder,
                    sortOrder = customCat.sortOrder
                )
            }

        mergedStandard + extraCustomCategories
    }

    LaunchedEffect(openAddServiceTrigger) {
        if (openAddServiceTrigger) {
            editingService = ServiceItem(
                id = "",
                title = "",
                titleHi = "",
                category = "resume",
                description = "",
                descriptionHi = "",
                price = 100L,
                turnaroundTime = "2 Hours",
                requirements = emptyList(),
                imageUrl = "",
                active = true
            )
            onConsumeAddServiceTrigger()
        }
    }

    val displayedServices = remember(
        servicesState,
        searchQuery,
        selectedCategoryKey,
        activeShortcutSpec,
        isHindi,
        isAdmin
    ) {
        val rawList = when (servicesState) {
            is UiState.Success -> {
                servicesState.data.ifEmpty { DefaultCatalogueSeed.services }
            }
            else -> emptyList()
        }
        rawList
            .filter { item ->
                val notArchived = !item.isArchived
                val visibleToCustomer = isAdmin || item.active
                val shortcut = activeShortcutSpec

                val matchesShortcutOrCategory = if (shortcut != null) {
                    val primaryServiceText = buildString {
                        append(item.title.lowercase())
                        append(" ")
                        append(item.titleHi.lowercase())
                        append(" ")
                        append(item.shortDescription.lowercase())
                        append(" ")
                        append(item.shortDescriptionHi.lowercase())
                        append(" ")
                        append(item.description.lowercase())
                        append(" ")
                        append(item.descriptionHi.lowercase())
                        append(" ")
                        append(item.category.lowercase())
                    }
                    val directCategoryIdMatch = item.category.equals(shortcut.id, ignoreCase = true)
                    val keywordHit = shortcut.matchKeywords.any { kw ->
                        primaryServiceText.contains(kw.lowercase())
                    }
                    val exactCustomCategoryHit = item.category.equals(shortcut.targetCategoryKey, ignoreCase = true) &&
                        shortcut.targetCategoryKey !in listOf("gov_form", "certificate", "scholarship", "pdf_doc", "resume")
                    directCategoryIdMatch || keywordHit || exactCustomCategoryHit
                } else {
                    selectedCategoryKey.equals("all", ignoreCase = true) ||
                        item.category.equals(selectedCategoryKey, ignoreCase = true)
                }

                val q = searchQuery.trim().lowercase().replace(Regex("\\s+"), " ")
                val matchesQuery = q.isEmpty() || matchesIncomeCertificateAlias(q, item.title, item.titleHi) ||
                    item.title.lowercase().contains(q) ||
                    item.titleHi.lowercase().contains(q) ||
                    item.shortDescription.lowercase().contains(q) ||
                    item.description.lowercase().contains(q) ||
                    item.category.lowercase().contains(q)
                notArchived && visibleToCustomer && matchesShortcutOrCategory && matchesQuery
            }
            .sortedBy { it.sortOrder }
    }

    val featuredServices = remember(displayedServices, selectedCategoryKey, searchQuery, activeShortcutSpec) {
        if (selectedCategoryKey.equals("all", ignoreCase = true) && searchQuery.isBlank() && activeShortcutSpec == null) {
            val activeOnly = displayedServices.filter { it.active && !it.isArchived }
            val explicitlyFeatured = activeOnly.filter { it.isFeatured }.sortedBy { it.featuredOrder }
            explicitlyFeatured.ifEmpty { activeOnly.take(3) }
        } else {
            emptyList()
        }
    }

    val cloudDocCount = (servicesState as? UiState.Success)?.data?.size ?: 0

    val handleBackFromCategoryServices: () -> Unit = {
        activeShortcutSpec = null
        isAllServicesCatalogueMode = false
        onSearchQueryChange("")
        onSelectCategoryKey("all")
        onSelectCategory(ServiceCategory.ALL)
        coroutineScope.launch {
            runCatching { listState.animateScrollToItem(0) }
        }
    }

    val isCategoryOrViewAllNavigationActive = activeShortcutSpec != null ||
        isAllServicesCatalogueMode ||
        !selectedCategoryKey.equals("all", ignoreCase = true)

    BackHandler(enabled = isCategoryOrViewAllNavigationActive) {
        handleBackFromCategoryServices()
    }

    val handleSelectShortcut: (HomeServiceShortcutSpec) -> Unit = { spec ->
        val now = SystemClock.uptimeMillis()
        val isDuplicateRapidTap = lastCategoryNavTargetId == spec.id && (now - lastCategoryNavTimestampMs) < 350L
        lastCategoryNavTimestampMs = now
        lastCategoryNavTargetId = spec.id

        isAllServicesCatalogueMode = false
        activeShortcutSpec = spec
        onSelectCategoryKey(spec.targetCategoryKey)
        onSelectCategory(ServiceCategory.fromKey(spec.targetCategoryKey))

        if (!isDuplicateRapidTap) {
            coroutineScope.launch {
                val gridIdx = if (isAdmin) 4 else 3
                runCatching { listState.animateScrollToItem(gridIdx) }
            }
        }
    }

    val handleExploreAllServices: () -> Unit = {
        activeShortcutSpec = null
        isAllServicesCatalogueMode = false
        onSearchQueryChange("")
        onSelectCategoryKey("all")
        onSelectCategory(ServiceCategory.ALL)
        coroutineScope.launch {
            val targetIdx = if (isAdmin) 4 else 3
            runCatching { listState.animateScrollToItem(targetIdx) }
        }
    }

    val handleViewAllServices: () -> Unit = {
        val now = SystemClock.uptimeMillis()
        val isDuplicateRapidTap = lastCategoryNavTargetId == "view_all_services" && (now - lastCategoryNavTimestampMs) < 350L
        lastCategoryNavTimestampMs = now
        lastCategoryNavTargetId = "view_all_services"

        activeShortcutSpec = null
        isAllServicesCatalogueMode = true
        onSearchQueryChange("")
        onSelectCategoryKey("all")
        onSelectCategory(ServiceCategory.ALL)
        if (!isDuplicateRapidTap) {
            coroutineScope.launch {
                val targetIdx = if (isAdmin) 4 else 3
                runCatching { listState.animateScrollToItem(targetIdx) }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val isTwoColumnGrid = screenWidth >= 600.dp
        val isCompactNarrow = screenWidth < 360.dp
        val featuredCardWidth = (screenWidth - 40.dp).coerceIn(248.dp, 284.dp)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_catalogue_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "compact_search_bar") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, CharcoalCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { query ->
                            if (query.isNotEmpty()) activeShortcutSpec = null
                            onSearchQueryChange(query)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
                            .testTag("search_services_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CrispWhite,
                            unfocusedTextColor = CrispWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = if (isHindi) "खोज साफ़ करें" else "Clear search",
                                        tint = Color(0xFF94A3B8)
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = if (isHindi) "सेवाएँ खोजें"
                                else "Search services",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            // 2. Discreet Admin Toolbar (Only visible to authorized admins; kept compact so it never dominates the customer Home screen)
            if (isAdmin) {
                item(key = "admin_toolbar") {
                    DiscreetAdminToolbar(
                        isHindi = isHindi,
                        isExpanded = isAdminToolsExpanded,
                        cloudDocCount = cloudDocCount,
                        isCompactNarrow = isCompactNarrow,
                        onToggleExpand = { isAdminToolsExpanded = !isAdminToolsExpanded },
                        onSeedCatalogue = onSeedCatalogueAsAdmin,
                        onOpenFullAdminDashboard = { onOpenAdminDashboard(null) },
                        onAddService = {
                            editingService = ServiceItem(
                                id = "",
                                title = "",
                                titleHi = "",
                                category = "resume",
                                description = "",
                                descriptionHi = "",
                                price = 100L,
                                turnaroundTime = "2 Hours",
                                requirements = listOf("Aadhaar Card", "Applicant Photo"),
                                imageUrl = "",
                                active = true
                            )
                        }
                    )
                }
            }

            item(key = "promotional_banner") {
                PopularServicesHeader(
                    isHindi = isHindi,
                    onExploreAllServicesClick = handleExploreAllServices
                )
            }

            item(key = "quick_access_circular_row") {
                PopularServiceLinks(
                    shortcuts = quickAccessShortcuts,
                    selectedShortcutId = activeShortcutSpec?.id,
                    isHindi = isHindi,
                    onSelectShortcut = handleSelectShortcut
                )
            }

            // 5. ALL SERVICES SECTION ("All Services" + "View All" + Responsive 4-Column Category Grid)
            item(key = "all_services_four_column_grid") {
                AllServicesFourColumnGridSection(
                    categories = referenceGridCategories,
                    selectedShortcutId = activeShortcutSpec?.id,
                    selectedCategoryKey = selectedCategoryKey,
                    isHindi = isHindi,
                    screenWidth = screenWidth,
                    onSelectShortcut = handleSelectShortcut,
                    onViewAllClick = handleViewAllServices
                )
            }

            item(key = "special_support_card_section") {
                SpecialSupportHighlightCard(
                    isHindi = isHindi,
                    onClick = {
                        if (onOpenSupportSection != null) {
                            onOpenSupportSection()
                        } else if (onOpenConnectProfile != null) {
                            onOpenConnectProfile()
                        }
                    }
                )
            }

            if (servicesState is UiState.Success && featuredServices.isNotEmpty()) {
                item(key = "featured_carousel_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Glowing3DIconBadge(
                                    icon = Icons.Default.Star,
                                    accentColor = LuminousPurple,
                                    size = 28.dp,
                                    iconSize = 15.dp,
                                    cornerRadius = 8.dp,
                                    animateGlow = true
                                )
                                Text(
                                    text = if (isHindi) "प्रमुख डिजिटल सेवाएं" else "Featured Services",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = ElectricCyan.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.50f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "त्वरित सेवा" else "Express",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricCyan,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 4.dp),
                            modifier = Modifier.testTag("featured_services_row")
                        ) {
                            itemsIndexed(
                                items = featuredServices,
                                key = { _, svc -> "featured_${svc.id}" },
                                contentType = { _, _ -> "featured_service_card" }
                            ) { _, service ->
                                FeaturedServiceHighlightCard(
                                    service = service,
                                    isHindi = isHindi,
                                    cardWidth = featuredCardWidth,
                                    onClick = { onSelectService(service) },
                                    onWhatsAppOrderClick = { handleWhatsAppServiceInquiry(service) }
                                )
                            }
                        }
                    }
                }
            }

            // 8. Category Navigation Header (with Back button & Category Heading), Scrollable Category Filter Chips & Active Filter Indicator
            item(key = "category_chips_row") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isCategoryOrViewAllNavigationActive) {
                        val activeCatItem = dynamicCategories.firstOrNull {
                            it.key.equals(selectedCategoryKey, ignoreCase = true)
                        }
                        val headerTitle = when {
                            activeShortcutSpec != null -> activeShortcutSpec!!.localizedLabel(isHindi)
                            selectedCategoryKey.equals("all", ignoreCase = true) -> {
                                if (isHindi) "सभी सेवाएं (All Services)" else "All Services"
                            }
                            else -> activeCatItem?.localizedLabel(isHindi) ?: selectedCategory.label(isHindi)
                        }
                        val headerAccentColor = activeShortcutSpec?.accentColor ?: ElectricCyan
                        val headerIconVec = activeShortcutSpec?.icon ?: Icons.Default.GridView

                        Surface(
                            color = Color(0xFF091530).copy(alpha = 0.96f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = 1.4.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(headerAccentColor, ElectricCyan, LuminousPurple)
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("category_services_top_header")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = handleBackFromCategoryServices,
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF0E2148),
                                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .bounceClick(scaleDown = 0.94f)
                                            .semantics {
                                                contentDescription = if (isHindi) {
                                                    "होम और सभी श्रेणियों पर वापस जाएं"
                                                } else {
                                                    "Back to All Categories"
                                                }
                                                role = Role.Button
                                            }
                                            .testTag("category_services_back_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = null,
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isHindi) "वापस" else "Back",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricCyan
                                            )
                                        }
                                    }

                                    Glowing3DIconBadge(
                                        icon = headerIconVec,
                                        accentColor = headerAccentColor,
                                        size = 28.dp,
                                        iconSize = 15.dp,
                                        cornerRadius = 8.dp,
                                        animateGlow = true
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = headerTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("category_services_header_title")
                                        )
                                        Text(
                                            text = if (isHindi) {
                                                "${displayedServices.size} सक्रिय सेवाएं उपलब्ध"
                                            } else {
                                                "${displayedServices.size} active services available"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (activeShortcutSpec != null) {
                                    TextButton(
                                        onClick = handleViewAllServices,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("category_header_view_all_btn")
                                    ) {
                                        Text(
                                            text = if (isHindi) "सभी देखें" else "View All",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ElectricCyan
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dynamicCategories.forEach { categoryItem ->
                            val selected = activeShortcutSpec == null &&
                                categoryItem.key.equals(selectedCategoryKey, ignoreCase = true)
                            val fallbackEnum = ServiceCategory.fromKey(categoryItem.key)
                            val (catIcon, catAccent) = if (categoryItem.key.equals("all", ignoreCase = true)) {
                                ServiceCategory.ALL.iconAndAccent()
                            } else {
                                resolveAdminServiceIcon(categoryItem.iconKey, categoryItem.key)
                            }

                            Surface(
                                onClick = {
                                    activeShortcutSpec = null
                                    if (categoryItem.key.equals("all", ignoreCase = true)) {
                                        isAllServicesCatalogueMode = true
                                        onSelectCategoryKey("all")
                                        onSelectCategory(ServiceCategory.ALL)
                                    } else {
                                        isAllServicesCatalogueMode = false
                                        onSelectCategoryKey(categoryItem.key)
                                        onSelectCategory(fallbackEnum)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    VividViolet.copy(alpha = 0.34f)
                                } else {
                                    Color(0xFF0B132B).copy(alpha = 0.82f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    brush = if (selected) {
                                        Brush.linearGradient(
                                            listOf(ElectricCyan, ElectricBlueBright, LuminousPurple)
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            listOf(
                                                ElectricBlueBright.copy(alpha = 0.30f),
                                                catAccent.copy(alpha = 0.35f)
                                            )
                                        )
                                    }
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .bounceClick(scaleDown = 0.95f)
                                    .testTag("category_chip_${categoryItem.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Glowing3DIconBadge(
                                        icon = catIcon,
                                        accentColor = catAccent,
                                        size = 24.dp,
                                        iconSize = 13.dp,
                                        cornerRadius = 7.dp,
                                        animateGlow = selected
                                    )
                                    Text(
                                        text = categoryItem.localizedLabel(isHindi),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    if (activeShortcutSpec != null) {
                        val currentSpec = activeShortcutSpec!!
                        Surface(
                            color = currentSpec.accentColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, currentSpec.accentColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("active_shortcut_filter_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Glowing3DIconBadge(
                                        icon = currentSpec.icon,
                                        accentColor = currentSpec.accentColor,
                                        size = 26.dp,
                                        iconSize = 14.dp,
                                        cornerRadius = 8.dp
                                    )
                                    Text(
                                        text = if (isHindi) {
                                            "फ़िल्टर: ${currentSpec.localizedLabel(true)} (${displayedServices.size} सेवाएं)"
                                        } else {
                                            "Showing: ${currentSpec.labelEn} (${displayedServices.size} services)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = handleViewAllServices,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isHindi) "सभी देखें" else "Show All",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 9. Section Header for Available Digital Services
            if (servicesState is UiState.Success && displayedServices.isNotEmpty()) {
                item(key = "all_services_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val activeCatItem = dynamicCategories.firstOrNull {
                                it.key.equals(selectedCategoryKey, ignoreCase = true)
                            }
                            val (headerIcon, headerAccent) = if (activeShortcutSpec != null) {
                                activeShortcutSpec!!.icon to activeShortcutSpec!!.accentColor
                            } else if (selectedCategoryKey.equals("all", ignoreCase = true)) {
                                ServiceCategory.ALL.iconAndAccent()
                            } else {
                                resolveAdminServiceIcon(activeCatItem?.iconKey ?: "", selectedCategoryKey)
                            }
                            Glowing3DIconBadge(
                                icon = headerIcon,
                                accentColor = headerAccent,
                                size = 28.dp,
                                iconSize = 15.dp,
                                cornerRadius = 8.dp
                            )
                            Text(
                                text = when {
                                    activeShortcutSpec != null -> activeShortcutSpec!!.localizedLabel(isHindi)
                                    selectedCategoryKey.equals("all", ignoreCase = true) -> {
                                        if (isHindi) "ऑनलाइन सेवाएं (Online Catalogue)" else "Available Online Services"
                                    }
                                    else -> activeCatItem?.localizedLabel(isHindi) ?: selectedCategory.label(isHindi)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = Color(0xFF0B132B).copy(alpha = 0.88f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (isHindi) "${displayedServices.size} सेवाएं" else "${displayedServices.size} services",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ElectricCyan,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 10. Loading, Error, Helpful Empty Category State, or Responsive Service Catalogue Cards
            when (servicesState) {
                is UiState.Loading -> {
                    item(key = "loading_state") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = glassCardContainerColor()),
                            border = BorderStroke(1.dp, glassSpecularBorderBrush())
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = ElectricCyan)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isHindi) "सेवा कैटलॉग लोड हो रहा है…" else "Loading service catalogue…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "error_state") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Glowing3DIconBadge(
                                        icon = Icons.Default.ErrorOutline,
                                        accentColor = MaterialTheme.colorScheme.error,
                                        size = 32.dp,
                                        iconSize = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isHindi) "कैटलॉग लोड करने में समस्या" else "Unable to load services",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = servicesState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    if (displayedServices.isEmpty()) {
                        item(key = "empty_state") {
                            val selectedName = activeShortcutSpec?.localizedLabel(isHindi)
                                ?: selectedCategory.label(isHindi)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("empty_category_helpful_card"),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = glassCardContainerColor()),
                                border = BorderStroke(1.dp, glassSpecularBorderBrush())
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Glowing3DIconBadge(
                                        icon = activeShortcutSpec?.icon ?: Icons.Default.Search,
                                        accentColor = activeShortcutSpec?.accentColor ?: ElectricCyan,
                                        size = 46.dp,
                                        iconSize = 22.dp,
                                        cornerRadius = 14.dp,
                                        animateGlow = true
                                    )
                                    Text(
                                        text = if (activeShortcutSpec != null) {
                                            if (isHindi) "$selectedName — सीधा सहायता से उपलब्ध"
                                            else "$selectedName — Assisted Desk Service"
                                        } else {
                                            if (isHindi) "कोई मिलान सेवा नहीं मिली" else "No matching services found"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (activeShortcutSpec != null) {
                                            if (isHindi) {
                                                "इस श्रेणी में अभी कोई ऑनलाइन कार्ड सूचीबद्ध नहीं है। आप स्पेशल सपोर्ट या व्हाट्सएप के माध्यम से '$selectedName' की बुकिंग तुरंत करवा सकते हैं।"
                                            } else {
                                                "No direct self-service card is listed under '$selectedName' right now. You can request assisted booking via Special Support or view all available services."
                                            }
                                        } else {
                                            if (isHindi) {
                                                "कृपया दूसरी श्रेणी चुनें या खोज शब्द हटाएं।"
                                            } else {
                                                "Try selecting 'All Services' or clearing your search filter."
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = handleViewAllServices,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .bounceClick()
                                                .testTag("empty_category_view_all_btn")
                                        ) {
                                            Text(
                                                text = if (isHindi) "सभी सेवाएं दिखाएं" else "View All Services",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (onOpenSupportSection != null) {
                                            Button(
                                                onClick = onOpenSupportSection,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = VividViolet,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .bounceClick()
                                                    .testTag("empty_category_contact_support_btn")
                                            ) {
                                                Text(
                                                    text = if (isHindi) "सहायता से पूछें" else "Special Support",
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (isTwoColumnGrid) {
                        val rows = displayedServices.chunked(2)
                        itemsIndexed(
                            items = rows,
                            key = { _, row -> row.joinToString("_") { it.id } },
                            contentType = { _, _ -> "service_row_two_col" }
                        ) { _, rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { service ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        ServiceCatalogueCard(
                                            service = service,
                                            isHindi = isHindi,
                                            isAdmin = isAdmin,
                                            isCompactNarrow = false,
                                            onClick = { onSelectService(service) },
                                            onWhatsAppOrderClick = { handleWhatsAppServiceInquiry(service) },
                                            onEditAsAdmin = { editingService = service },
                                            onToggleActiveAsAdmin = { pendingStatusToggleService = service }
                                        )
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = displayedServices,
                            key = { _, it -> it.id },
                            contentType = { _, _ -> "service_card_single" }
                        ) { _, service ->
                            ServiceCatalogueCard(
                                service = service,
                                isHindi = isHindi,
                                isAdmin = isAdmin,
                                isCompactNarrow = isCompactNarrow,
                                onClick = { onSelectService(service) },
                                onWhatsAppOrderClick = { handleWhatsAppServiceInquiry(service) },
                                onEditAsAdmin = { editingService = service },
                                onToggleActiveAsAdmin = { pendingStatusToggleService = service }
                            )
                        }
                    }
                }
            }

            // 11. Live Shop Open/Closed & Scrolling Notice Ticker
            item(key = "live_shop_notice_ticker") {
                LiveShopNoticeTickerCard(
                    isHindi = isHindi,
                    isAdmin = isAdmin
                )
            }

            // 12. Sarkari Job, Admit Card & Result Live Alert Board
            item(key = "sarkari_job_admit_result_board") {
                SarkariJobAdmitResultBoardCard(
                    isHindi = isHindi,
                    services = displayedServices,
                    onOrderAlertViaWhatsApp = { alertService ->
                        if (canPlaceOrder) quickWhatsAppService = alertService else onSignInRequired()
                    },
                    onApplyService = { alertService ->
                        onSelectService(alertService)
                    }
                )
            }

            // 13. Smart Cyber Tools (Photo/Sign Resizer + Document Locker), Quick Gov Status Hub & Promo Coupons
            item(key = "cyber_tools_and_status_hub") {
                CyberToolsAndStatusHubCard(
                    isHindi = isHindi,
                    onOpenPhotoResizer = { showPhotoResizerDialog = true },
                    onOpenDocumentLocker = { showDocumentLockerDialog = true }
                )
            }

            // 14. Bottom Footer: Connect With Me (WhatsApp, Phone, Email) & Social Media Profile Links
            item(key = "connect_with_me_card") {
                ConnectWithMeCard(
                    contactConfig = contactConfig,
                    isHindi = isHindi,
                    showSocialLinks = true,
                    onEditContactsClick = if (isAdmin) onOpenConnectProfile else null
                )
            }
        }
    }

    if (showPhotoResizerDialog) {
        PhotoSignatureResizerDialog(
            isHindi = isHindi,
            defaultApplicantName = defaultCustomerName.ifBlank { "ADITYA KUMAR" },
            onDismiss = { showPhotoResizerDialog = false }
        )
    }

    if (showDocumentLockerDialog) {
        CustomerDocumentLockerDialog(
            isHindi = isHindi,
            onDismiss = { showDocumentLockerDialog = false }
        )
    }

    if (quickWhatsAppService != null) {
        val selectedSvc = quickWhatsAppService!!
        QuickWhatsAppOrderDialog(
            service = selectedSvc,
            contactConfig = contactConfig,
            defaultName = defaultCustomerName,
            defaultPhone = defaultCustomerPhone,
            defaultAddress = defaultCustomerAddress,
            isHindi = isHindi,
            onDismiss = { quickWhatsAppService = null },
            onOrderCreatedThroughWhatsApp = { customerName, customerPhone, detailsSummary ->
                onQuickWhatsAppOrder(selectedSvc, customerName, customerPhone, detailsSummary)
                quickWhatsAppService = null
            }
        )
    }

    if (editingService != null) {
        AdminServiceEditorDialog(
            initialService = editingService!!,
            isHindi = isHindi,
            onDismiss = { editingService = null },
            onSave = { updated ->
                onSaveServiceAsAdmin(updated)
                editingService = null
            }
        )
    }

    if (pendingStatusToggleService != null) {
        val targetService = pendingStatusToggleService!!
        val nextActive = !targetService.active
        AlertDialog(
            onDismissRequest = { pendingStatusToggleService = null },
            title = {
                Text(
                    if (nextActive) {
                        if (isHindi) "सेवा सक्रिय करें?" else "Activate Service?"
                    } else {
                        if (isHindi) "सेवा निष्क्रिय करें?" else "Deactivate Service?"
                    }
                )
            },
            text = {
                Text(
                    if (nextActive) {
                        if (isHindi) {
                            "क्या आप '${targetService.localizedTitle(true)}' को ग्राहकों के नए ऑर्डर के लिए उपलब्ध करना चाहते हैं?"
                        } else {
                            "Make '${targetService.title}' available for new customer orders on the website and Android app?"
                        }
                    } else {
                        if (isHindi) {
                            "क्या आप '${targetService.localizedTitle(true)}' को अस्थायी रूप से बंद करना चाहते हैं? ग्राहक नए ऑर्डर नहीं कर पाएंगे।"
                        } else {
                            "Temporarily close '${targetService.title}'? Customers will not be able to place new orders until reactivated."
                        }
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveServiceAsAdmin(targetService.copy(active = nextActive))
                        pendingStatusToggleService = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (nextActive) StatusVerifiedGreen else StatusErrorRed,
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        if (nextActive) {
                            if (isHindi) "सक्रिय करें" else "Activate"
                        } else {
                            if (isHindi) "बंद करें" else "Deactivate"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatusToggleService = null }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun PopularServicesHeader(isHindi: Boolean, onExploreAllServicesClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().testTag("popular_services_header"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isHindi) "लोकप्रिय सेवाएँ" else "Popular services",
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onExploreAllServicesClick, modifier = Modifier.testTag("explore_all_services_button")) {
            Text(if (isHindi) "श्रेणियाँ देखें" else "Categories", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun PopularServiceLinks(
    shortcuts: List<HomeServiceShortcutSpec>,
    selectedShortcutId: String?,
    isHindi: Boolean,
    onSelectShortcut: (HomeServiceShortcutSpec) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag("quick_access_services_row"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        shortcuts.forEach { item ->
            val isSelected = selectedShortcutId == item.id
            Surface(
                onClick = { onSelectShortcut(item) },
                modifier = Modifier.fillMaxWidth().testTag("quick_access_${item.id}")
                    .semantics { selected = isSelected },
                color = CharcoalSurface,
                border = BorderStroke(1.dp, if (isSelected) ElectricCyan else CharcoalCardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painterResource(item.drawableResId), contentDescription = null,
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Text(item.localizedLabel(isHindi), Modifier.weight(1f), color = CrispWhite,
                        style = MaterialTheme.typography.titleSmall)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ElectricCyan)
                }
            }
        }
    }
}

@Composable
private fun AllServicesFourColumnGridSection(
    categories: List<HomeServiceShortcutSpec>,
    selectedShortcutId: String?,
    selectedCategoryKey: String,
    isHindi: Boolean,
    screenWidth: Dp,
    onSelectShortcut: (HomeServiceShortcutSpec) -> Unit,
    onViewAllClick: () -> Unit
) {
    val fontScale = LocalDensity.current.fontScale
    val columnCount = when {
        fontScale > 1.35f && screenWidth < 360.dp -> 2
        fontScale > 1.35f -> 3
        else -> 4
    }
    val isUltraNarrow = screenWidth < 350.dp
    val gridSpacing = if (isUltraNarrow) 6.dp else 8.dp
    val iconBadgeSize = if (isUltraNarrow) 36.dp else 42.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("all_services_grid_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = ElectricCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.65f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (isHindi) "सभी सेवाएँ" else "All Services",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .bounceClick(scaleDown = 0.95f)
                    .clickable(onClick = onViewAllClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .semantics {
                        contentDescription = if (isHindi) {
                            "सभी ऑनलाइन सेवाएं देखें (View All Services)"
                        } else {
                            "View All Services"
                        }
                        role = Role.Button
                    }
                    .testTag("view_all_services_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isHindi) "सभी देखें" else "View All",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        val rows = categories.chunked(columnCount)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("service_categories_grid"),
            verticalArrangement = Arrangement.spacedBy(gridSpacing)
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                ) {
                    rowItems.forEach { catSpec ->
                        val isSelected = selectedShortcutId == catSpec.id ||
                            (selectedShortcutId == null && selectedCategoryKey.equals(catSpec.id, ignoreCase = true))
                        Surface(
                            onClick = { onSelectShortcut(catSpec) },
                            modifier = Modifier.weight(1f).testTag("cat_grid_${catSpec.id}")
                                .semantics { selected = isSelected },
                            shape = RoundedCornerShape(12.dp),
                            color = CharcoalSurface,
                            border = BorderStroke(1.dp, if (isSelected) ElectricCyan else CharcoalCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painterResource(catSpec.drawableResId), contentDescription = null,
                                    modifier = Modifier.size(iconBadgeSize).clip(RoundedCornerShape(8.dp))
                                )
                                Text(
                                    catSpec.localizedLabel(isHindi),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrispWhite,
                                    minLines = 2,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    repeat(columnCount - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ============================================================================
// REFERENCE HOME SECTION 4: WIDE SPECIAL SUPPORT CARD
// (Golden Headset Icon • Title: "Special Support" • Subtitle: "Form Filling • Document Help • Guidance" • Cyan Circle Right Arrow • Gold-to-Teal Border)
// ============================================================================
@Composable
private fun SpecialSupportHighlightCard(
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .bounceClick(scaleDown = 0.97f)
            .clickable(onClick = onClick)
            .testTag("special_support_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CharcoalCardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painterResource(R.drawable.ic_special_support_headset),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isHindi) "विशेष सहायता (Special Support)" else "Special Support",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isHindi) {
                            "फॉर्म भरना • दस्तावेज़ सहायता • मार्गदर्शन"
                        } else {
                            "Form Filling • Document Help • Guidance"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = ElectricCyan.copy(alpha = 0.22f),
                border = BorderStroke(1.4.dp, ElectricCyan)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = if (isHindi) "सहायता खोलें" else "Open Special Support",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscreetAdminToolbar(
    isHindi: Boolean,
    isExpanded: Boolean,
    cloudDocCount: Int,
    isCompactNarrow: Boolean,
    onToggleExpand: () -> Unit,
    onSeedCatalogue: () -> Unit,
    onOpenFullAdminDashboard: () -> Unit = {},
    onAddService: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(250)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = glassCardContainerColor(alpha = 0.84f)),
        border = BorderStroke(
            width = 1.2.dp,
            brush = glassSpecularBorderBrush(ElectricCyan, LuminousPurple)
        )
    ) {
        Column(
            modifier = Modifier
                .background(glassSurfaceOverlayBrush(accentTint = VividViolet, accentAlpha = 0.08f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .testTag("admin_tools_toggle_bar"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Glowing3DIconBadge(
                        icon = Icons.Default.AdminPanelSettings,
                        accentColor = ElectricCyan,
                        size = 32.dp,
                        iconSize = 17.dp,
                        cornerRadius = 9.dp
                    )
                    Column {
                        Text(
                            text = if (isHindi) "एडमिन टूल्स (Admin Tools)" else "Admin Tools",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (cloudDocCount > 0) {
                                if (isHindi) "$cloudDocCount लाइव सेवाएं सिंक हैं" else "$cloudDocCount live cloud services"
                            } else {
                                if (isHindi) "साझा कैटलॉग प्रबंधन" else "Shared catalogue management"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse Admin Tools" else "Expand Admin Tools",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Always keep the primary Admin actions accessible and responsive without awkward line breaks
            FuturisticGradientButton(
                onClick = onOpenFullAdminDashboard,
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_admin_dashboard_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "पूर्ण एडमिन डैशबोर्ड खोलें" else "Open Full Admin Dashboard",
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSeedCatalogue,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .bounceClick()
                        .testTag("admin_sync_catalogue_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isHindi) "डिफ़ॉल्ट सिंक" else "Sync Defaults",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onAddService,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .bounceClick()
                        .testTag("admin_add_service_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isHindi) "नई सेवा जोड़ें" else "Add Service",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeaturedServiceHighlightCard(
    service: ServiceItem,
    isHindi: Boolean,
    cardWidth: Dp,
    onClick: () -> Unit,
    onWhatsAppOrderClick: () -> Unit
) {
    val categoryEnum = ServiceCategory.fromKey(service.category)
    val (_, catAccent) = resolveAdminServiceIcon(service.baseIconKey(), service.category)
    val promoBadgeText = remember(service.id, service.promoBadge, service.iconKey, service.isFeatured, isHindi) {
        service.localizedPromoBadge(isHindi)
    }
    val featureChips = remember(service.id, service.shortDescription, service.featureChips) {
        service.effectiveFeatureChips().take(2)
    }
    val docCount = service.requiredDocumentsCount()

    Card(
        modifier = Modifier
            .width(cardWidth)
            .bounceClick(scaleDown = 0.96f)
            .clickable(onClick = onClick)
            .testTag("featured_card_${service.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CharcoalCardBorder)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Square Service Image with Promo Badge + Category Chip, Price Badge & Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    ServiceCoverImagePreview(
                        service = service,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (promoBadgeText.isNotBlank()) {
                        Surface(
                            color = Color(0xFF0B1530).copy(alpha = 0.92f),
                            shape = RoundedCornerShape(bottomEnd = 8.dp, topStart = 12.dp),
                            border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.80f)),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Text(
                                text = promoBadgeText,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ElectricCyan,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = catAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.9.dp, catAccent.copy(alpha = 0.55f)),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = categoryEnum.label(isHindi),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            color = VividViolet.copy(alpha = 0.26f),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.linearGradient(listOf(ElectricCyan, LuminousPurple))
                            )
                        ) {
                            Text(
                                text = "₹${service.price}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = ElectricCyan,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = service.localizedTitle(isHindi),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (featureChips.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    featureChips.forEach { chip ->
                        Surface(
                            color = Color(0xFF0A1936),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = chip,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFBAE6FD),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Compact Info Strip: Delivery Time & Docs Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = service.turnaroundTime,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = LuminousPurple,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isHindi) "$docCount दस्तावेज़" else "$docCount Docs",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .minimumInteractiveComponentSize()
                        .clickable(enabled = service.active, onClick = onWhatsAppOrderClick),
                    color = Color(0xFF093129),
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(listOf(WhatsAppBrandGreen, Color(0xFF14B8A6)))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = WhatsAppBrandGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isHindi) "व्हाट्सएप" else "WhatsApp",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                FuturisticGradientButton(
                    onClick = onClick,
                    enabled = service.active,
                    cornerRadius = 11.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isHindi) "आवेदन करें" else "Apply Now",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * ADITYA ONLINE CENTER: PREMIUM NEON SERVICE CARD REDESIGN
 *
 * Recreates the exact reference visual hierarchy:
 * 1. Top Section:
 *    - Square/near-square service image on the left with an optional promotional badge (Popular, Recommended, Fast Service) only when configured.
 *    - Service category chip with icon.
 *    - Price badge at the top-right + Chevron details action (`>`) opening the service detail screen.
 *    - Service title (up to 2 lines, never overlapped by the price badge) + controlled 2-line blue-gray description.
 * 2. Feature Chips:
 *    - Up to 3 compact admin-configurable feature chips (e.g., ATS Friendly, Professional Design, Editable PDF) wrapping naturally.
 * 3. Information Row:
 *    - Two balanced panels: Delivery Time (clock icon + actual processing time) and Documents Required (document icon + actual count calculated from service.requirements).
 * 4. Action Buttons:
 *    - Two prominent, equally balanced buttons:
 *      1) WhatsApp Inquiry (green/teal premium style, opens configured business WhatsApp with prefilled service name and zero private data).
 *      2) Apply Now (blue-to-purple gradient with document icon, opens existing application/order flow).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceCatalogueCard(
    service: ServiceItem,
    isHindi: Boolean,
    isAdmin: Boolean,
    isCompactNarrow: Boolean,
    onClick: () -> Unit,
    onWhatsAppOrderClick: () -> Unit,
    onEditAsAdmin: () -> Unit,
    onToggleActiveAsAdmin: () -> Unit
) {
    val categoryEnum = ServiceCategory.fromKey(service.category)
    val (_, catAccent) = resolveAdminServiceIcon(service.baseIconKey(), service.category)
    val promoBadgeText = remember(service.id, service.promoBadge, service.iconKey, service.isFeatured, isHindi) {
        service.localizedPromoBadge(isHindi)
    }
    val featureChips = remember(service.id, service.shortDescription, service.featureChips) {
        service.effectiveFeatureChips().take(3)
    }
    val requiredDocsCount = service.requiredDocumentsCount()
    val tealNeon = Color(0xFF14B8A6)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(scaleDown = 0.97f)
            .clickable(onClick = onClick)
            .testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, if (service.active) CharcoalCardBorder else StatusErrorRed)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactNarrow) 12.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // =========================================================================
            // 1. TOP SECTION: Left Square Image (+ Optional Promo Badge) & Right Details
            // =========================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isCompactNarrow) 10.dp else 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left Square/Near-Square Service Image with Optional Promotional Badge Overlay
                Box(
                    modifier = Modifier
                        .size(if (isCompactNarrow) 74.dp else 88.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    ServiceCoverImagePreview(
                        service = service,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("service_image_${service.id}")
                    )

                    if (promoBadgeText.isNotBlank()) {
                        val badgeColor = when (service.effectivePromoBadge().lowercase()) {
                            "recommended" -> LuminousPurple
                            "fast service" -> ElectricCyan
                            else -> NeonOrange
                        }
                        Surface(
                            color = Color(0xFF081126).copy(alpha = 0.92f),
                            shape = RoundedCornerShape(bottomEnd = 10.dp, topStart = 14.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(listOf(badgeColor, ElectricCyan))
                            ),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .testTag("service_promo_badge_${service.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(9.dp)
                                )
                                Text(
                                    text = promoBadgeText,
                                    fontSize = if (isCompactNarrow) 8.sp else 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Right Column: Category Chip + Price Badge + Chevron Action -> 2-Line Title -> 2-Line Description
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Top Sub-Row: Category Chip on Left | Price Badge + Chevron Details Action on Right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Service Category Chip with Icon
                        Surface(
                            color = catAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, catAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("service_category_chip_${service.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = categoryEnum.label(isHindi),
                                    fontSize = if (isCompactNarrow) 9.5.sp else 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Top-Right Price Badge + Chevron Details Action
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                color = Color(0xFF10244E),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = 1.2.dp,
                                    brush = Brush.linearGradient(
                                        listOf(ElectricCyan, LuminousPurple)
                                    )
                                ),
                                modifier = Modifier.testTag("service_price_badge_${service.id}")
                            ) {
                                Text(
                                    text = "₹${service.price}",
                                    style = if (isCompactNarrow) {
                                        MaterialTheme.typography.titleSmall
                                    } else {
                                        MaterialTheme.typography.titleMedium
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }

                            Surface(
                                onClick = onClick,
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("service_detail_chevron_${service.id}")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = if (isHindi) "सेवा विवरण खोलें" else "Open Service Details",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Service Title (Up to 2 lines, bold white, never overlapped by price badge)
                    Text(
                        text = service.localizedTitle(isHindi),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("service_title_${service.id}")
                    )

                    // Short Description (Controlled 2-line length, soft blue-gray)
                    Text(
                        text = service.localizedShortDescription(isHindi),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("service_desc_${service.id}")
                    )
                }
            }

            // =========================================================================
            // 2. FEATURE CHIPS ROW: Up to 3 compact admin-configured feature chips
            // =========================================================================
            if (featureChips.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_feature_chips_${service.id}"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    featureChips.forEachIndexed { idx, chipLabel ->
                        val chipAccent = when (idx % 3) {
                            0 -> ElectricCyan
                            1 -> LuminousPurple
                            else -> ElectricBlueBright
                        }
                        Surface(
                            color = Color(0xFF0B1938).copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        chipAccent.copy(alpha = 0.70f),
                                        ElectricBlueBright.copy(alpha = 0.45f)
                                    )
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = chipAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = chipLabel,
                                    fontSize = if (isCompactNarrow) 10.sp else 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 3. INFORMATION ROW: Two Balanced Information Panels (Delivery Time + Documents Required)
            // =========================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("service_info_row_${service.id}"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Panel 1: Delivery Time
                Surface(
                    color = Color(0xFF060E23),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("service_delivery_panel_${service.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (isCompactNarrow) 8.dp else 10.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Glowing3DIconBadge(
                            icon = Icons.Default.Schedule,
                            accentColor = ElectricCyan,
                            size = 26.dp,
                            iconSize = 13.dp,
                            cornerRadius = 8.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "डिलीवरी समय" else "Delivery Time",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = service.turnaroundTime,
                                fontSize = if (isCompactNarrow) 11.sp else 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Panel 2: Documents Required (Calculated dynamically from service.requirements)
                Surface(
                    color = Color(0xFF060E23),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, LuminousPurple.copy(alpha = 0.36f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("service_docs_panel_${service.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (isCompactNarrow) 8.dp else 10.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Glowing3DIconBadge(
                            icon = Icons.Default.Description,
                            accentColor = LuminousPurple,
                            size = 26.dp,
                            iconSize = 13.dp,
                            cornerRadius = 8.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "आवश्यक दस्तावेज़" else "Documents Required",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isHindi) {
                                    "$requiredDocsCount दस्तावेज़"
                                } else {
                                    "$requiredDocsCount Docs"
                                },
                                fontSize = if (isCompactNarrow) 11.sp else 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // 4. ACTION BUTTONS ROW: Two Prominent, Equally Balanced Buttons
            //    1) WhatsApp Inquiry (Green/Teal premium style)
            //    2) Apply Now (Blue-to-Purple gradient with document icon)
            // =========================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onWhatsAppOrderClick,
                    enabled = service.active,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = 1.3.dp,
                        brush = Brush.horizontalGradient(
                            listOf(WhatsAppBrandGreen, tealNeon)
                        )
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF082E26),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(
                        horizontal = if (isCompactNarrow) 8.dp else 10.dp,
                        vertical = 8.dp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .bounceClick()
                        .testTag("whatsapp_order_button_${service.id}")
                ) {
                    Glowing3DIconBadge(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        accentColor = WhatsAppBrandGreen,
                        size = 22.dp,
                        iconSize = 12.dp,
                        cornerRadius = 7.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "व्हाट्सएप पूछताछ" else "WhatsApp Inquiry",
                        style = if (isCompactNarrow) {
                            MaterialTheme.typography.labelMedium
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FuturisticGradientButton(
                    onClick = onClick,
                    enabled = service.active,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(
                        horizontal = if (isCompactNarrow) 8.dp else 12.dp,
                        vertical = 8.dp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_service_button_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (service.active) {
                            if (isHindi) "अभी आवेदन करें" else "Apply Now"
                        } else {
                            if (isHindi) "बंद है" else "Closed"
                        },
                        style = if (isCompactNarrow) {
                            MaterialTheme.typography.labelMedium
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // =========================================================================
            // 5. ADMIN-ONLY CONTROLS FOOTER (Separated from customer-facing card content)
            // =========================================================================
            if (isAdmin) {
                HorizontalDivider(color = ElectricBlueBright.copy(alpha = 0.16f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PulsingDotIndicator(
                            color = if (service.active) StatusVerifiedGreen else StatusErrorRed,
                            dotSize = 6.dp
                        )
                        Text(
                            text = if (service.active) {
                                if (isHindi) "एडमिन: सक्रिय" else "Admin: Active"
                            } else {
                                if (isHindi) "एडमिन: निष्क्रिय" else "Admin: Inactive"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (service.active) StatusVerifiedGreen else StatusErrorRed
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onToggleActiveAsAdmin,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_active_service_${service.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = if (service.active) "Deactivate Service" else "Activate Service",
                                tint = if (service.active) StatusVerifiedGreen else StatusErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onEditAsAdmin,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_service_${service.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Service",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminServiceEditorDialog(
    initialService: ServiceItem,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (ServiceItem) -> Unit
) {
    var title by remember { mutableStateOf(initialService.title) }
    var titleHi by remember { mutableStateOf(initialService.titleHi) }
    var priceText by remember { mutableStateOf(initialService.price.toString()) }
    var description by remember { mutableStateOf(initialService.description) }
    var turnaround by remember { mutableStateOf(initialService.turnaroundTime) }
    var imageUrl by remember { mutableStateOf(initialService.imageUrl) }
    var active by remember { mutableStateOf(initialService.active) }
    var isFeatured by remember { mutableStateOf(initialService.isFeatured) }
    var promoBadge by remember { mutableStateOf(initialService.effectivePromoBadge()) }
    var featureChipsText by remember {
        mutableStateOf(initialService.effectiveFeatureChips().joinToString(", "))
    }
    var sortOrderText by remember { mutableStateOf(initialService.sortOrder.toString()) }
    var category by remember { mutableStateOf(initialService.category) }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialService.id.isBlank()) {
                    if (isHindi) "नई सेवा जोड़ें" else "Add New Shared Service"
                } else {
                    if (isHindi) "सेवा संपादित करें" else "Edit Shared Service"
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (isHindi) "श्रेणी चुनें (Category)" else "Service Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ServiceCategory.entries.filter { it != ServiceCategory.ALL }.forEach { cat ->
                        FilterChip(
                            selected = category == cat.key,
                            onClick = { category = cat.key },
                            label = {
                                Text(
                                    text = cat.label(isHindi),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationMessage = null
                    },
                    label = { Text("Service Title (English) *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_service_title_input")
                )
                OutlinedTextField(
                    value = titleHi,
                    onValueChange = { titleHi = it },
                    label = { Text("Service Title (Hindi / हिंदी)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            priceText = it.filter { ch -> ch.isDigit() }
                            validationMessage = null
                        },
                        label = { Text("Fee (₹ INR) *") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_service_price_input")
                    )
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Display Order") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_service_sort_order_input")
                    )
                }
                OutlinedTextField(
                    value = turnaround,
                    onValueChange = { turnaround = it },
                    label = { Text("Processing Time (e.g., 1 - 2 Hours)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        validationMessage = null
                    },
                    label = { Text("Service Description *") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_service_desc_input")
                )

                // Promotional Badge Selector (None, Popular, Recommended, Fast Service)
                Text(
                    text = if (isHindi) "प्रमोशनल बैज (Promotional Badge)" else "Promotional Badge (Over Image)",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultCatalogueSeed.presetPromoBadgeOptions.forEach { option ->
                        val label = option.ifBlank { "None" }
                        FilterChip(
                            selected = promoBadge.equals(option, ignoreCase = true),
                            onClick = { promoBadge = option },
                            label = { Text(label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("dialog_promo_badge_${label.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // Feature Chips Input (Up to 3 chips)
                OutlinedTextField(
                    value = featureChipsText,
                    onValueChange = { featureChipsText = it },
                    label = { Text("Feature Chips (comma-separated, up to 3)") },
                    placeholder = { Text("ATS Friendly, Professional Design, Editable PDF") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_service_feature_chips_input")
                )

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Service Image HTTPS URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "ग्राहकों के लिए उपलब्ध (Active)" else "Active for Customer Orders",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = active,
                        onCheckedChange = { active = it }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "होम पर प्रमुख (Featured)" else "Featured on Home Carousel",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it }
                    )
                }

                if (validationMessage != null) {
                    Text(
                        text = validationMessage!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedPrice = priceText.toLongOrNull() ?: 0L
                    val parsedSortOrder = sortOrderText.toLongOrNull() ?: initialService.sortOrder
                    val parsedChips = featureChipsText.split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .take(3)
                    when {
                        title.trim().length < 2 -> {
                            validationMessage = if (isHindi) "कृपया सेवा का नाम दर्ज करें।" else "Please enter a valid service title."
                        }
                        parsedPrice <= 0L -> {
                            validationMessage = if (isHindi) "कृपया वैध शुल्क (₹1 से अधिक) दर्ज करें।" else "Please enter a valid price greater than ₹0."
                        }
                        description.trim().length < 5 -> {
                            validationMessage = if (isHindi) "कृपया कम से कम 5 अक्षरों का विवरण लिखें।" else "Please enter a description (min 5 chars)."
                        }
                        else -> {
                            onSave(
                                initialService.copy(
                                    title = title.trim(),
                                    titleHi = titleHi.trim().ifBlank { title.trim() },
                                    category = category,
                                    price = parsedPrice,
                                    turnaroundTime = turnaround.trim().ifBlank { "2 Hours" },
                                    description = description.trim(),
                                    descriptionHi = initialService.descriptionHi.ifBlank { description.trim() },
                                    imageUrl = imageUrl.trim(),
                                    active = active,
                                    isFeatured = isFeatured,
                                    sortOrder = parsedSortOrder,
                                    promoBadge = promoBadge.trim().ifBlank { "none" },
                                    featureChips = parsedChips.ifEmpty { listOf("none") }
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("admin_save_service_dialog_button")
            ) {
                Text(if (isHindi) "सेव करें" else "Save to Cloud")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        }
    )
}

private val incomeCertificateAliases = setOf("आय", "aay", "income certificate")
private val incomeCertificateTitle = Regex("\\bincome\\b.*\\bcertificates?\\b", RegexOption.IGNORE_CASE)
private val hindiTitleSeparators = Regex("[\\s,()/]+")

internal fun matchesIncomeCertificateAlias(query: String, title: String, titleHi: String): Boolean =
    query in incomeCertificateAliases &&
        (incomeCertificateTitle.containsMatchIn(title) ||
            (titleHi.split(hindiTitleSeparators).contains("आय") && titleHi.contains("प्रमाण")))
