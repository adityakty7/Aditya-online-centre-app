package com.example

import androidx.compose.ui.test.assertTextContains
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CenterContactConfig
import com.example.data.model.DefaultCatalogueSeed
import com.example.data.model.DefaultCategorySeed
import com.example.data.model.DocumentLibraryCatalog
import com.example.data.model.ServiceCategory
import com.example.data.model.ServiceCategoryItem
import com.example.data.model.ServiceItem
import com.example.data.model.ServiceOrder
import com.example.data.model.UserProfile
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminDashboardTab
import com.example.ui.screens.HomeCatalogueScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.ProfileAndHelpScreen
import com.example.ui.theme.AdityaOnlineTheme
import com.example.viewmodel.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-mdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun verifyAppIdentityAndCatalogueOnNarrow320dpScreen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Aditya Online", context.getString(R.string.app_name))

        var selectedService: ServiceItem? = null
        var supportOpened = false
        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                    HomeCatalogueScreen(
                        servicesState = UiState.Success(DefaultCatalogueSeed.services),
                        searchQuery = "",
                        selectedCategory = ServiceCategory.ALL,
                        isHindi = false,
                        isAdmin = false,
                        onSearchQueryChange = {},
                        onSelectCategory = {},
                        onSelectService = { selectedService = it },
                        onSeedCatalogueAsAdmin = {},
                        onSaveServiceAsAdmin = {},
                        onOpenSupportSection = { supportOpened = true }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("home_catalogue_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("search_services_input").assertIsDisplayed()
        composeTestRule.onNodeWithText("Popular services").assertIsDisplayed()
        composeTestRule.onNodeWithTag("explore_all_services_button").assertIsDisplayed()

        // Verify the four popular service links
        composeTestRule.onNodeWithTag("quick_access_services_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_access_aadhaar_services").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_access_pan_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_access_voter_id").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_access_passport").assertIsDisplayed()

        // The header action opens the category grid
        composeTestRule.onNodeWithTag("explore_all_services_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("all_services_grid_section"))
        composeTestRule.onNodeWithTag("all_services_grid_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("view_all_services_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_categories_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cat_grid_aadhaar_services").assertDoesNotExist()
        composeTestRule.onNodeWithTag("cat_grid_pan_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("cat_grid_voter_id").assertDoesNotExist()
        composeTestRule.onNodeWithTag("cat_grid_passport").assertDoesNotExist()

        // Verify Special Support Card below All Services grid
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("special_support_card"))
        composeTestRule.onNodeWithTag("special_support_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Special Support").assertIsDisplayed()
        composeTestRule.onNodeWithText("Form Filling • Document Help • Guidance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("special_support_card").performClick()
        assertTrue(supportOpened)

        // Scroll to Featured Services and click a service
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("featured_services_row"))
        composeTestRule.onNodeWithTag("featured_services_row").assertIsDisplayed()

        val firstService = DefaultCatalogueSeed.services.first()
        composeTestRule.onNodeWithTag("featured_card_${firstService.id}").performClick()
        assertNotNull(selectedService)
        assertEquals(firstService.id, selectedService?.id)
    }

    @Test
    fun verifyReferenceHomeScreenOn360dpAnd393dpPhonesAndHelpfulEmptyCategoryState() {
        var supportOpened = false
        var selectedKey by androidx.compose.runtime.mutableStateOf("all")
        val customCategories = DefaultCategorySeed.categories + listOf(
            ServiceCategoryItem(
                id = "csc_banking",
                key = "csc_banking",
                labelEn = "CSC Banking",
                labelHi = "सीएससी बैंकिंग",
                iconKey = "account_balance",
                sortOrder = 25L,
                active = true
            )
        )
        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    HomeCatalogueScreen(
                        servicesState = UiState.Success(DefaultCatalogueSeed.services),
                        searchQuery = "",
                        selectedCategory = ServiceCategory.fromKey(selectedKey),
                        selectedCategoryKey = selectedKey,
                        categories = customCategories,
                        isHindi = false,
                        isAdmin = false,
                        onSearchQueryChange = {},
                        onSelectCategory = { selectedKey = it.key },
                        onSelectCategoryKey = { selectedKey = it },
                        onSelectService = {},
                        onSeedCatalogueAsAdmin = {},
                        onSaveServiceAsAdmin = {},
                        onOpenSupportSection = { supportOpened = true }
                    )
                }
            }
        }

        // Verify all 12 reference category cards + extra dynamic Firestore category in the 4-column grid
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("service_categories_grid"))
        val expectedGridTags = listOf(
            "quick_access_aadhaar_services",
            "quick_access_pan_card",
            "quick_access_voter_id",
            "quick_access_passport",
            "cat_grid_gov_schemes",
            "cat_grid_railway_ticket",
            "cat_grid_flight_ticket",
            "cat_grid_bus_ticket",
            "cat_grid_education_services",
            "cat_grid_online_form_filling",
            "cat_grid_doc_print_scan",
            "cat_grid_other_services",
            "cat_grid_csc_banking"
        )
        expectedGridTags.forEach { tag ->
            composeTestRule.onNodeWithTag("home_catalogue_list").performScrollToNode(hasTestTag(tag))
            composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("cat_grid_csc_banking").performClick()
        composeTestRule.runOnIdle { assertEquals("csc_banking", selectedKey) }

        // Click PAN Card category and verify real PAN service filtering
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("quick_access_pan_card"))
        composeTestRule.onNodeWithTag("quick_access_pan_card").performClick()
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("active_shortcut_filter_banner"))
        composeTestRule.onNodeWithTag("active_shortcut_filter_banner").assertIsDisplayed()

        // Scroll back to grid and click Flight Ticket category (assisted booking) to verify helpful empty state
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("cat_grid_flight_ticket"))
        composeTestRule.onNodeWithTag("cat_grid_flight_ticket").performClick()
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("empty_category_helpful_card"))
        composeTestRule.onNodeWithTag("empty_category_helpful_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("empty_category_contact_support_btn")
            .performScrollTo()
            .performClick()
        assertTrue(supportOpened)

        // Click View All to reset filter back to all active services
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("view_all_services_button"))
        composeTestRule.onNodeWithTag("view_all_services_button").performClick()
    }

    @Test
    fun verifyAdminToolsAndHindiLanguageSwitch() {
        var openedAdminDashboard = false
        var seededCatalogue = false
        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                HomeCatalogueScreen(
                    servicesState = UiState.Success(DefaultCatalogueSeed.services),
                    searchQuery = "",
                    selectedCategory = ServiceCategory.ALL,
                    isHindi = true,
                    isAdmin = true,
                    onSearchQueryChange = {},
                    onSelectCategory = {},
                    onSelectService = {},
                    onSeedCatalogueAsAdmin = { seededCatalogue = true },
                    onSaveServiceAsAdmin = {},
                    onOpenAdminDashboard = { openedAdminDashboard = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("admin_tools_toggle_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_admin_dashboard_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_admin_dashboard_button").performClick()
        assertTrue(openedAdminDashboard)

        composeTestRule.onNodeWithTag("admin_sync_catalogue_button").performClick()
        assertTrue(seededCatalogue)
    }

    @Test
    fun verifyAdvancedAdminDashboard_addServiceDocumentLibraryReorderAndContactManager() {
        // Verify 25 standard document types in DocumentLibraryCatalog
        assertEquals(25, DocumentLibraryCatalog.defaultDocuments.size)

        var publishedService: ServiceItem? = null
        var archivedPair: Pair<ServiceItem, Boolean>? = null
        var reorderedList: List<ServiceItem>? = null
        var savedCategory: ServiceCategoryItem? = null
        var savedContact: CenterContactConfig? = null

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                AdminDashboardScreen(
                    services = DefaultCatalogueSeed.services,
                    categories = DefaultCategorySeed.categories,
                    orders = emptyList(),
                    contactConfig = CenterContactConfig(),
                    isHindi = false,
                    isAdmin = true,
                    initialTab = AdminDashboardTab.OVERVIEW,
                    onBackToHome = {},
                    onSaveService = { publishedService = it },
                    onArchiveOrRestoreService = { svc, archive -> archivedPair = svc to archive },
                    onPermanentlyDeleteService = {},
                    onPublishServiceOrder = { reorderedList = it },
                    onSaveCategory = { savedCategory = it },
                    onReorderCategories = {},
                    onDeleteCategoryWithReassignment = { _, _ -> },
                    onSaveContactConfig = { savedContact = it },
                    onSeedDefaultCatalogue = {},
                    onOpenOrderDetail = {},
                    onAdminQuickUpdateOrder = { _, _, _, _, _ -> }
                )
            }
        }

        // 1. Overview Tab is displayed
        composeTestRule.onNodeWithTag("admin_dashboard_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_overview_list").performScrollToNode(hasTestTag("overview_add_service_btn"))
        composeTestRule.onNodeWithTag("overview_add_service_btn").performClick()

        // 2. Advanced Add Service Tab with 25-item Document Library
        composeTestRule.onNodeWithTag("adv_service_title_input").performTextInput("Ayushman Golden Card Express")
        composeTestRule.onNodeWithTag("adv_service_full_desc_input").performTextInput("PMJAY Ayushman Bharat Health Card e-KYC and PVC print.")
        composeTestRule.onNodeWithTag("adv_service_price_input").performTextReplacement("70")

        // Configure Promotional Badge and Feature Chips in Admin Add/Edit Service tab
        composeTestRule.onNodeWithTag("admin_advanced_add_edit_list")
            .performScrollToNode(hasTestTag("adv_promo_badge_recommended"))
        composeTestRule.onNodeWithTag("adv_promo_badge_recommended").performClick()

        composeTestRule.onNodeWithTag("admin_advanced_add_edit_list")
            .performScrollToNode(hasTestTag("adv_service_feature_chips_input"))
        composeTestRule.onNodeWithTag("adv_service_feature_chips_input")
            .performTextReplacement("Fast Processing, Personalised")

        // Scroll to Document Library and add a custom document
        composeTestRule.onNodeWithTag("admin_advanced_add_edit_list")
            .performScrollToNode(hasTestTag("admin_add_custom_doc_input"))
        composeTestRule.onNodeWithTag("admin_add_custom_doc_input").performTextInput("Family Samagra ID")
        composeTestRule.onNodeWithTag("admin_add_custom_doc_btn").performClick()

        // Scroll to Publish button and submit
        composeTestRule.onNodeWithTag("admin_advanced_add_edit_list")
            .performScrollToNode(hasTestTag("adv_publish_service_btn"))
        composeTestRule.onNodeWithTag("adv_publish_service_btn").performClick()

        assertNotNull(publishedService)
        assertEquals("Ayushman Golden Card Express", publishedService?.title)
        assertEquals(70L, publishedService?.price)
        assertEquals("Recommended", publishedService?.effectivePromoBadge())
        assertEquals(listOf("Fast Processing", "Personalised"), publishedService?.effectiveFeatureChips())
        assertTrue(publishedService!!.requirements.any { it.contains("Family Samagra ID") })
        // Verify sensitive documents (like Aadhaar Card) were NOT auto-selected without admin checkbox selection
        assertTrue(publishedService!!.requirements.none { it.contains("Aadhaar Card") })

        // 3. After publishing, screen switches to Manage Services Tab — test Soft-Delete (Archive)
        val firstSvc = DefaultCatalogueSeed.services.first()
        composeTestRule.onNodeWithTag("admin_archive_btn_${firstSvc.id}").performClick()
        composeTestRule.onNodeWithTag("confirm_archive_service_btn").performClick()
        assertNotNull(archivedPair)
        assertEquals(firstSvc.id, archivedPair?.first?.id)
        assertEquals(true, archivedPair?.second)

        // 4. Switch to Display Order Tab and publish service order
        composeTestRule.onNodeWithTag("admin_sections_menu").performClick()
        composeTestRule.onNodeWithTag("admin_tab_display_order").performClick()
        composeTestRule.onNodeWithTag("admin_publish_order_btn").performClick()
        assertNotNull(reorderedList)
        assertEquals(DefaultCatalogueSeed.services.size, reorderedList?.size)

        // 5. Switch to Categories Tab and create a new category
        composeTestRule.onNodeWithTag("admin_sections_menu").performClick()
        composeTestRule.onNodeWithTag("admin_tab_categories").performClick()
        composeTestRule.onNodeWithTag("cat_manager_name_en_input").performTextInput("Rail & Travel Booking")
        composeTestRule.onNodeWithTag("cat_manager_save_btn").performClick()
        assertNotNull(savedCategory)
        assertEquals("rail_travel_booking", savedCategory?.key)

        // 6. Switch to Contact & Social Tab and publish updated WhatsApp & business settings
        composeTestRule.onNodeWithTag("admin_sections_menu").performClick()
        composeTestRule.onNodeWithTag("admin_tab_contact_social")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("admin_contact_whatsapp_input").performTextReplacement("9988776655")
        composeTestRule.onNodeWithTag("admin_contact_social_list")
            .performScrollToNode(hasTestTag("admin_publish_contact_settings_btn"))
        composeTestRule.onNodeWithTag("admin_publish_contact_settings_btn").performClick()
        assertNotNull(savedContact)
        assertEquals("9988776655", savedContact?.whatsappNumber)
    }

    @Test
    fun verifyMyOrdersScreen() {
        val sampleOrder = ServiceOrder(
            id = "ord_test_1",
            orderNumber = "AOC-2026-9001",
            userId = "cust_1",
            customerUid = "cust_1",
            customerName = "Aditya Kumar",
            customerPhone = "9876543210",
            customerEmail = "adityakty77@gmail.com",
            sourceChannel = "android",
            serviceId = "svc_resume_pro",
            serviceTitleSnapshot = "Professional Resume & CV Design",
            priceSnapshot = 100L,
            applicantDetailsSummary = "B.Sc Computer Science",
            paymentStatus = "pending_verification",
            status = "processing"
        )

        var clickedOrder: ServiceOrder? = null

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                MyOrdersScreen(
                    ordersState = UiState.Success(listOf(sampleOrder)),
                    selectedStatusFilter = "all",
                    isHindi = false,
                    onSelectStatusFilter = {},
                    onSelectOrder = { clickedOrder = it },
                    onBrowseServices = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("order_card_ord_test_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_card_ord_test_1").assertTextContains("Processing")
        composeTestRule.onNodeWithTag("order_card_ord_test_1").performClick()
        assertEquals("AOC-2026-9001", clickedOrder?.orderNumber)
    }

    @Test
    fun verifyProfileAndHelpScreen() {
        var savedName: String? = null
        var savedPhone: String? = null
        var savedAddress: String? = null
        var updatedContact: CenterContactConfig? = null
        var languageToggled = false
        var themeToggled = false
        var currentWidthDp by androidx.compose.runtime.mutableStateOf(393.dp)

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier.width(currentWidthDp)
                ) {
                    ProfileAndHelpScreen(
                        userProfile = UserProfile(
                            id = "cust_1",
                            userId = "cust_1",
                            name = "Aditya Kumar",
                            email = "adityakty77@gmail.com",
                            phone = "9876543210",
                            address = "Kateya, Gopalganj, Bihar"
                        ),
                        userEmail = "adityakty77@gmail.com",
                        userDisplayName = "Aditya Kumar",
                        isHindi = false,
                        isDarkTheme = true,
                        isAdmin = true,
                        onToggleLanguage = { languageToggled = true },
                        onToggleTheme = { themeToggled = true },
                        onSaveProfile = { name, phone, address, _ ->
                            savedName = name
                            savedPhone = phone
                            savedAddress = address
                        },
                        onSignOut = {},
                        contactConfig = CenterContactConfig(),
                        onUpdateContactConfig = { updatedContact = it }
                    )
                }
            }
        }

        // 1. Verify Profile & Help heading, Business Contact Card, and Social Media & Official Profiles Card
        composeTestRule.onNodeWithTag("profile_help_heading_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_with_me_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_whatsapp_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_call_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_email_button").assertIsDisplayed()

        // 2. Verify Admin Contact & Social Link editing
        composeTestRule.onNodeWithTag("edit_connect_details_button").performClick()
        composeTestRule.onNodeWithTag("edit_whatsapp_number_input")
            .performScrollTo()
            .performTextReplacement("9123456789")
        composeTestRule.onNodeWithTag("save_connect_links_button")
            .performScrollTo()
            .performClick()
        assertNotNull(updatedContact)
        assertEquals("9123456789", updatedContact?.whatsappNumber)

        // 3. Verify dedicated Social Media & Official Profiles card and platform tiles
        composeTestRule.onNodeWithTag("social_media_profiles_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("social_link_instagram").assertIsDisplayed()
        composeTestRule.onNodeWithTag("social_link_facebook").assertIsDisplayed()
        composeTestRule.onNodeWithTag("social_link_youtube").assertIsDisplayed()
        composeTestRule.onNodeWithTag("social_link_telegram").assertIsDisplayed()

        // 4. Verify Customer Account Card, Verified badge, editing, reset, and saving
        composeTestRule.onNodeWithTag("customer_account_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_verified_badge").assertIsDisplayed()

        composeTestRule.onNodeWithTag("profile_name_input")
            .performScrollTo()
            .performTextReplacement("Aditya Kumar Verma")
        composeTestRule.onNodeWithTag("cancel_profile_edits_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.onNodeWithTag("profile_name_input")
            .performScrollTo()
            .performTextReplacement("Aditya Kumar Official")
        composeTestRule.onNodeWithTag("profile_phone_input")
            .performScrollTo()
            .performTextReplacement("9988776655")
        composeTestRule.onNodeWithTag("save_profile_button")
            .performScrollTo()
            .performClick()

        assertEquals("Aditya Kumar Official", savedName)
        assertEquals("9988776655", savedPhone)
        assertEquals("Kateya, Gopalganj, Bihar", savedAddress)

        // 5. Verify Preferences Card: Language toggle, Theme switch, Privacy dialog, and Help & Support dialog
        composeTestRule.onNodeWithTag("preferences_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_language_toggle_button")
            .performScrollTo()
            .performClick()
        assertTrue(languageToggled)

        composeTestRule.onNodeWithTag("theme_mode_switch")
            .performScrollTo()
            .performClick()
        assertTrue(themeToggled)

        composeTestRule.onNodeWithTag("privacy_policy_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("privacy_data_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_dialog_close_button").performClick()

        composeTestRule.onNodeWithTag("help_support_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("help_support_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("help_dialog_close_button").performClick()

        // 6. Verify responsive rendering across 320 dp, 360 dp, 393 dp, and 430 dp widths
        listOf(320.dp, 360.dp, 393.dp, 430.dp).forEach { targetWidth ->
            currentWidthDp = targetWidth
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("connect_with_me_card")
                .performScrollTo()
                .assertIsDisplayed()
            composeTestRule.onNodeWithTag("connect_whatsapp_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("connect_call_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("connect_email_button").assertIsDisplayed()
        }
    }

    @Test
    fun verifyConnectWithMeAtBottomAndWhatsAppOrderHelper() {
        val firstService = DefaultCatalogueSeed.services.first()
        val contactConfig = CenterContactConfig()
        val waUrl = com.example.data.model.WhatsAppOrderHelper.buildServiceOrderWhatsAppUrl(
            contactConfig = contactConfig,
            service = firstService,
            customerName = "Aditya Kumar",
            customerPhone = "9876543210",
            address = "Kateya, Gopalganj, Bihar",
            serviceDetails = "Need urgent resume in PDF format",
            orderNumber = "AOC-2026-1001",
            isHindi = false
        )
        assertTrue(waUrl.startsWith("https://wa.me/919876543210?text="))
        assertTrue(waUrl.contains("AOC-2026-1001"))

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                HomeCatalogueScreen(
                    servicesState = UiState.Success(DefaultCatalogueSeed.services),
                    searchQuery = "",
                    selectedCategory = ServiceCategory.ALL,
                    isHindi = false,
                    isAdmin = false,
                    onSearchQueryChange = {},
                    onSelectCategory = {},
                    onSelectService = {},
                    onSeedCatalogueAsAdmin = {},
                    onSaveServiceAsAdmin = {}
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(1000)
        composeTestRule.waitForIdle()

        // Verify Live Shop Open/Closed & Notice Ticker
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("live_shop_notice_ticker_card"))
        composeTestRule.onNodeWithTag("live_shop_notice_ticker_card").assertIsDisplayed()

        // Scroll to Sarkari Job/Admit Card/Result Board
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("sarkari_job_admit_result_board"))
        composeTestRule.onNodeWithTag("sarkari_job_admit_result_board").assertIsDisplayed()

        // Scroll to Smart Cyber Tools & Gov Status Hub
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("cyber_tools_and_status_hub_card"))
        composeTestRule.onNodeWithTag("cyber_tools_and_status_hub_card").assertIsDisplayed()

        // Scroll to the bottom of the Home screen where ConnectWithMeCard resides
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("connect_with_me_card"))

        composeTestRule.onNodeWithTag("connect_with_me_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_whatsapp_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_call_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connect_email_button").assertIsDisplayed()

        // Verify PromoCouponHelper and OfficialReceiptPdfGenerator
        val (discount, label) = com.example.ui.components.PromoCouponHelper.evaluateDiscount("STUDENT20", 100L)
        assertEquals(20L, discount)
        assertNotNull(label)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val order = ServiceOrder(id = "ord_dummy_pdf", orderNumber = "AOC-2026-9901",
            customerName = "Test Customer", serviceTitleSnapshot = "Test Service", priceSnapshot = 80L,
            paymentStatus = "verified", status = "completed")
        val generator = com.example.data.repository.ReceiptPdfGenerator
        val payment = generator.buildPaymentRecordFromOrder(order)
        assertEquals(order.id, payment.orderId)
        assertEquals("Paid Receipt", payment.documentTitle())
        context.contentResolver.acquireContentProviderClient("${context.packageName}.fileprovider")?.close()
        assertTrue(generator.generateReceiptPdf(context, payment, saveToPublicDownloads = false).getOrThrow().pdfFile.exists())
    }

    @Test
    fun authenticationRequiresFirebaseCredentials() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.auth.AuthSessionStore.clearSession(context)

        var customerAuthenticated = false
        var adminPanelAutoOpened = false

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                com.example.ui.screens.AuthScreen(
                    isHindi = false,
                    onToggleLanguage = {},
                    onAuthSuccess = { customerAuthenticated = true },
                    onAdminAuthSuccess = { adminPanelAutoOpened = true }
                )
            }
        }

        // Verify clean Login with Google and Mobile Number options are active
        composeTestRule.onNodeWithTag("auth_tab_google").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_tab_mobile").assertIsDisplayed()
        composeTestRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()

        var verificationError: String? = null
        com.example.auth.verifyMobileNumberOtp(
            context = context,
            phoneNumber10Digits = "9876543210",
            customerName = "Dummy customer",
            verificationId = null,
            enteredOtp = "123456",
            scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
            onSuccess = { customerAuthenticated = true },
            onError = { verificationError = it }
        )
        assertNotNull(verificationError)
        assertFalse(customerAuthenticated)
        assertFalse(adminPanelAutoOpened)
    }

    @Test
    fun verifyPremiumNeonServiceCardRedesignAndWhatsAppInquiry() {
        val resumeService = DefaultCatalogueSeed.services.first { it.id == "svc_resume_modern" }
            .copy(isFeatured = false)
        val panServiceNoBadge = DefaultCatalogueSeed.services.first { it.id == "svc_pan_assistance" }
            .copy(isFeatured = true, promoBadge = "none")
        val contactConfig = CenterContactConfig(whatsappNumber = "9123456789")

        // 1. Verify WhatsApp Inquiry URL contains business WhatsApp number + actual service name, and zero private data
        val inquiryUrl = com.example.data.model.WhatsAppOrderHelper.buildServiceInquiryWhatsAppUrl(
            contactConfig = contactConfig,
            service = resumeService,
            isHindi = false
        )
        assertTrue(inquiryUrl.startsWith("https://wa.me/919123456789?text="))
        val decodedText = java.net.URLDecoder.decode(inquiryUrl.substringAfter("text="), "UTF-8")
        assertTrue(decodedText.contains(resumeService.title))
        assertTrue(!decodedText.contains("adityakty77@gmail.com"))
        assertTrue(!decodedText.contains("Aadhaar"))

        // 2. Verify dynamic required documents count is calculated from requirements list
        assertEquals(resumeService.requirements.size, resumeService.requiredDocumentsCount())
        assertEquals(4, resumeService.requiredDocumentsCount())

        var selectedServiceFromCard: ServiceItem? = null
        var triggeredInquiryService: ServiceItem? = null
        var triggeredInquiryUrl: String? = null

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                HomeCatalogueScreen(
                    servicesState = UiState.Success(listOf(resumeService, panServiceNoBadge)),
                    contactConfig = contactConfig,
                    searchQuery = "",
                    selectedCategory = ServiceCategory.ALL,
                    isHindi = false,
                    isAdmin = false,
                    onSearchQueryChange = {},
                    onSelectCategory = {},
                    onSelectService = { selectedServiceFromCard = it },
                    onSeedCatalogueAsAdmin = {},
                    onSaveServiceAsAdmin = {},
                    onWhatsAppInquiryTriggered = { svc, url ->
                        triggeredInquiryService = svc
                        triggeredInquiryUrl = url
                    }
                )
            }
        }

        composeTestRule.waitForIdle()

        // Scroll past and back to service_card_svc_resume_modern so the entire card is aligned at top of the 851dp viewport
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("sarkari_job_admit_result_board"))
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("service_card_svc_resume_modern"))

        composeTestRule.onNodeWithTag("service_card_svc_resume_modern").assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_promo_badge_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_category_chip_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_title_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_desc_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_price_badge_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_detail_chevron_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()

        // Verify Feature Chips (up to 3)
        composeTestRule.onNodeWithTag("service_feature_chips_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("ATS Friendly", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Professional Design", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Editable PDF", useUnmergedTree = true).assertIsDisplayed()

        // Verify Two Balanced Information Panels (Delivery Time & Documents Required)
        composeTestRule.onNodeWithTag("service_info_row_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_delivery_panel_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_docs_panel_svc_resume_modern", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("4 Docs", useUnmergedTree = true).assertIsDisplayed()

        // Verify WhatsApp Inquiry button triggers prefilled inquiry URL for the service
        composeTestRule.onNodeWithTag("whatsapp_order_button_svc_resume_modern", useUnmergedTree = true)
            .performClick()
        assertEquals("svc_resume_modern", triggeredInquiryService?.id)
        assertTrue(triggeredInquiryUrl!!.contains("wa.me/919123456789"))

        // Verify Apply Now button opens the application flow for that service
        composeTestRule.onNodeWithTag("view_service_button_svc_resume_modern", useUnmergedTree = true)
            .performClick()
        assertEquals("svc_resume_modern", selectedServiceFromCard?.id)

        // Verify Chevron button also opens the service detail screen
        selectedServiceFromCard = null
        composeTestRule.onNodeWithTag("service_detail_chevron_svc_resume_modern", useUnmergedTree = true)
            .performClick()
        assertEquals("svc_resume_modern", selectedServiceFromCard?.id)

        // Verify service WITHOUT configured promoBadge does NOT render the promotional badge overlay
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("service_card_svc_pan_assistance"))
        composeTestRule.onNodeWithTag("service_card_svc_pan_assistance").assertIsDisplayed()
        assertTrue(
            composeTestRule.onAllNodesWithTag("service_promo_badge_svc_pan_assistance", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isEmpty()
        )
    }

    @Test
    fun verifyCustomerNotificationInboxPreferencesAndDeepLinks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // 1. Verify NotificationChannelHelper creates channels cleanly
        com.example.push.NotificationChannelHelper.ensureChannelsCreated(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        assertNotNull(nm.getNotificationChannel(com.example.push.NotificationChannelHelper.CHANNEL_ANNOUNCEMENTS_ID))
        assertNotNull(nm.getNotificationChannel(com.example.push.NotificationChannelHelper.CHANNEL_ORDERS_ID))

        // 2. Verify CustomerNotificationInboxDialog displays notifications, unread status, mark as read, mark all read, and deep link CTA
        val seedCampaigns = com.example.data.model.DefaultNotificationSeed.initialAnnouncements()
        var markedReadId: String? = null
        var markedAllRead = false
        var openedTargetCampaign: com.example.data.model.PushNotificationCampaign? = null
        var openedPrefs = false

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                com.example.ui.screens.CustomerNotificationInboxDialog(
                    isHindi = false,
                    notifications = seedCampaigns,
                    readNotificationIds = emptySet(),
                    onMarkAsRead = { markedReadId = it },
                    onMarkAllAsRead = { markedAllRead = true },
                    onOpenDeepLink = { openedTargetCampaign = it },
                    onOpenPreferences = { openedPrefs = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("customer_notification_inbox_dialog").assertIsDisplayed()
        val firstNotif = seedCampaigns.first()
        composeTestRule.onNodeWithTag("inbox_notification_card_${firstNotif.id}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("inbox_mark_read_${firstNotif.id}").performClick()
        assertEquals(firstNotif.id, markedReadId)

        composeTestRule.onNodeWithTag("inbox_open_deeplink_${firstNotif.id}").performClick()
        assertEquals(firstNotif.id, openedTargetCampaign?.id)
        assertEquals("service:svc_bihar_scholarship", openedTargetCampaign?.deepLinkRoute)

        composeTestRule.onNodeWithText("Order updates").performScrollTo().performClick()
        composeTestRule.onNodeWithText("No order updates yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unread (${seedCampaigns.size})").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("inbox_notification_card_${firstNotif.id}").assertIsDisplayed()

        composeTestRule.onNodeWithTag("inbox_mark_all_read_button").performClick()
        assertTrue(markedAllRead)

        composeTestRule.onNodeWithTag("inbox_open_preferences_button").performClick()
        assertTrue(openedPrefs)
    }

    @Test
    fun verifyAdminNotificationCenterComposePreviewConfirmSendAndHistory() {
        val seedCampaigns = com.example.data.model.DefaultNotificationSeed.initialAnnouncements()
        val sampleDevice = com.example.data.model.FcmDeviceRegistration(
            id = "dev_test_1",
            deviceId = "dev_test_1",
            userId = "cust_1",
            userEmail = "adityakty77@gmail.com",
            userName = "Aditya Kumar",
            fcmToken = "fcm_token_sample_123456789012345",
            notificationsEnabled = true,
            systemPermissionGranted = true,
            isTestDevice = true
        )

        var sentTitle: String? = null
        var sentMessage: String? = null
        var sentCategory: String? = null
        var sentAudience: String? = null
        var sentRoute: String? = null
        var sentServiceId: String? = null

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                AdminDashboardScreen(
                    services = DefaultCatalogueSeed.services,
                    categories = DefaultCategorySeed.categories,
                    orders = emptyList(),
                    contactConfig = CenterContactConfig(),
                    isHindi = false,
                    isAdmin = true,
                    initialTab = AdminDashboardTab.NOTIFICATION_CENTER,
                    notificationHistory = seedCampaigns,
                    registeredDevices = listOf(sampleDevice),
                    onBackToHome = {},
                    onSaveService = {},
                    onArchiveOrRestoreService = { _, _ -> },
                    onPermanentlyDeleteService = {},
                    onPublishServiceOrder = {},
                    onSaveCategory = {},
                    onReorderCategories = {},
                    onDeleteCategoryWithReassignment = { _, _ -> },
                    onSaveContactConfig = {},
                    onSeedDefaultCatalogue = {},
                    onOpenOrderDetail = {},
                    onAdminQuickUpdateOrder = { _, _, _, _, _ -> },
                    onSendPushNotification = { title, message, _, category, audienceType, _, _, _, _, deepLinkRoute, targetServiceId, _, _, _ ->
                        sentTitle = title
                        sentMessage = message
                        sentCategory = category
                        sentAudience = audienceType
                        sentRoute = deepLinkRoute
                        sentServiceId = targetServiceId
                    }
                )
            }
        }

        // Verify Notification Center tab is displayed
        composeTestRule.onNodeWithTag("admin_notification_center_tab").assertIsDisplayed()

        // Scroll the vertical column down to the action label input so category, audience, and deep-link chips are in the viewport
        composeTestRule.onNodeWithTag("admin_notif_action_label_input").performScrollTo()

        // Select "Scholarships" category and "Specific Service" deep link
        composeTestRule.onNodeWithTag("admin_notif_category_scholarships").performClick()
        composeTestRule.onNodeWithTag("admin_notif_deeplink_service").performClick()

        // Fill in Title and Message
        composeTestRule.onNodeWithTag("admin_notif_title_input")
            .performScrollTo()
            .performTextReplacement("Bihar Post-Matric Scholarship Last Date Extended")

        composeTestRule.onNodeWithTag("admin_notif_message_input")
            .performScrollTo()
            .performTextReplacement("Submit your income, caste & residence certificates at Aditya Online Center Kateya before Friday.")

        // Click Send Now -> opens confirmation dialog -> confirm send
        composeTestRule.onNodeWithTag("admin_notif_send_button")
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithTag("admin_notif_confirm_send_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_notif_confirm_send_button").performClick()

        assertEquals("Bihar Post-Matric Scholarship Last Date Extended", sentTitle)
        assertEquals("scholarships", sentCategory)
        assertEquals("all", sentAudience)
        assertTrue("Expected service: route but got $sentRoute", sentRoute!!.startsWith("service:"))
        assertTrue(sentServiceId!!.isNotBlank())

        // Scroll to Notification History and verify history cards
        val firstHistory = seedCampaigns.first()
        composeTestRule.onNodeWithTag("admin_notif_history_item_${firstHistory.id}")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun applicationRequestShowsUploadActionAndReviewStatusOnTheOrder() {
        val request = com.example.data.model.OrderDocumentRequest("request_test", "Upload the income certificate PDF.")
        var order by androidx.compose.runtime.mutableStateOf(
            ServiceOrder(
                id = "ord_application", orderNumber = "AOC-APPLICATION", userId = "customer_test",
                serviceTitleSnapshot = "Income Certificate", status = "processing",
                applicationTracking = com.example.data.model.ApplicationTracking("ACK-123", "2026-02-01", "2026-02-05"),
                documentRequest = request
            )
        )
        var openedUpload = false
        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                com.example.ui.screens.OrderDetailScreen(
                    order = order, currentUserId = "customer_test", isHindi = false, isAdmin = false,
                    onBack = {}, onSubmitUpiReference = { _, _ -> }, onCancelOrder = {},
                    onAdminUpdateOrder = { _, _, _, _, _, _ -> },
                    onUploadRequestedDocument = { openedUpload = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Acknowledgement number · ACK-123").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Upload the income certificate PDF.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("application_upload_requested_document").performScrollTo().performClick()
        assertTrue(openedUpload)
        composeTestRule.runOnIdle {
            order = order.copy(documentRequest = request.copy(responseDocumentId = "file_123"))
        }
        composeTestRule.onNodeWithText("File submitted · Awaiting admin review").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("application_upload_requested_document").assertDoesNotExist()
    }

    @Test
    fun verifyOrderDetailAdminAllStatusesAndAutoNotificationPreviewAndHistory() {
        val sampleOrder = com.example.data.model.ServiceOrder(
            id = "ord_test_901",
            orderNumber = "AOC-20261031-9001",
            userId = "cust_alice_1",
            customerUid = "cust_alice_1",
            customerName = "Rohan Kumar",
            customerPhone = "9876543210",
            customerEmail = "rohan@example.com",
            serviceId = "svc_pan_card",
            serviceTitleSnapshot = "New PAN Card Application",
            priceSnapshot = 150L,
            applicantDetailsSummary = "Name: Rohan Kumar | Kateya, Gopalganj",
            status = "order_received",
            paymentStatus = "verified",
            adminNotes = "Received application at Kateya desk.",
            rejectionOrCancelReason = "",
            statusHistorySpec = listOf(
                "order_received|1700000000000|Received application at Kateya desk.||ord_notif_1|IN_APP_DELIVERED"
            ),
            lastNotifiedStatus = "order_received",
            lastNotificationEventId = "ord_notif_ord_test_901_order_received_1",
            lastNotificationSendStatus = "IN_APP_DELIVERED",
            lastNotificationSummary = "Automatic notification delivered to customer Notification Inbox."
        )

        var updatedOrderId: String? = null
        var updatedStatus: String? = null
        var updatedNotes: String? = null
        var updatedReason: String? = null

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                com.example.ui.screens.OrderDetailScreen(
                    order = sampleOrder,
                    isHindi = false,
                    isAdmin = true,
                    onBack = {},
                    onSubmitUpiReference = { _, _ -> },
                    onCancelOrder = {},
                    onAdminUpdateOrder = { orderId, status, _, notes, _, reason ->
                        updatedOrderId = orderId
                        updatedStatus = status
                        updatedNotes = notes
                        updatedReason = reason
                    }
                )
            }
        }

        // Verify Order ID, Status History section, and Notification Delivery Status Card
        composeTestRule.onNodeWithTag("order_detail_order_number").assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_status_history_section")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_notification_status_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_history_entry_0")
            .performScrollTo()
            .assertIsDisplayed()

        // Scroll to Admin Order Fulfillment Tools
        composeTestRule.onNodeWithTag("admin_auto_notif_preview_banner").performScrollTo()
        composeTestRule.onNodeWithTag("admin_auto_notif_preview_banner").assertIsDisplayed()

        // Scroll the horizontal chip row to "Rejected" status chip, click it, enter custom note and rejection reason, and save
        composeTestRule.onNodeWithTag("admin_order_status_chip_rejected")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("admin_order_notes_input")
            .performScrollTo()
            .performTextReplacement("Please upload a clear Aadhaar scan.")
        composeTestRule.onNodeWithTag("admin_order_reason_input")
            .performScrollTo()
            .performTextReplacement("Uploaded Aadhaar PDF is password-protected and unreadable.")

        composeTestRule.onNodeWithTag("admin_save_order_update_button")
            .performScrollTo()
            .performClick()

        assertEquals("ord_test_901", updatedOrderId)
        assertEquals("rejected", updatedStatus)
        assertEquals("Please upload a clear Aadhaar scan.", updatedNotes)
        assertEquals("Uploaded Aadhaar PDF is password-protected and unreadable.", updatedReason)
    }

    @Test
    fun verifyTenScreenDocumentUploadSystemAndOrderVaultChecklist() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dummyFile = java.io.File(context.cacheDir, "dummy-document.png")
        dummyFile.outputStream().use {
            android.graphics.Bitmap.createBitmap(32, 32, android.graphics.Bitmap.Config.ARGB_8888)
                .compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        val picker = object : androidx.activity.result.ActivityResultRegistryOwner {
            override val activityResultRegistry = object : androidx.activity.result.ActivityResultRegistry() {
                override fun <I, O> onLaunch(
                    requestCode: Int,
                    contract: androidx.activity.result.contract.ActivityResultContract<I, O>,
                    input: I,
                    options: androidx.core.app.ActivityOptionsCompat?
                ) {
                    dispatchResult(requestCode, android.app.Activity.RESULT_OK,
                        android.content.Intent().setData(android.net.Uri.fromFile(dummyFile)))
                }
            }
        }
        val seedDocs = com.example.data.model.DefaultCustomerDocumentSeed.getSampleDocumentsForPreview("cust_test_1").toMutableList()
        var savedDocTypeKey: String? = null
        var savedDocName: String? = null

        composeTestRule.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.activity.compose.LocalActivityResultRegistryOwner provides picker
            ) {
                AdityaOnlineTheme(darkTheme = true) {
                com.example.ui.screens.DocumentUploadSystemRootScreen(
                    isHindi = false,
                    isAdmin = true,
                    currentUserId = "cust_test_1",
                    documents = seedDocs,
                    onSaveOrReplaceDocument = { existingId, docName, typeKey, catKey, catLabel, fileName, fileFormat, mimeType, sizeBytes, storagePath, localPath, expiry, future, orderId, orderNum, onSaved ->
                        savedDocTypeKey = typeKey
                        savedDocName = docName
                        val newDoc = com.example.data.model.CustomerDocument(
                            id = existingId.ifBlank { "doc_test_new_1" },
                            userId = "cust_test_1",
                            documentTypeKey = typeKey,
                            documentName = docName,
                            categoryKey = catKey,
                            categoryLabel = catLabel,
                            fileName = fileName,
                            fileFormat = fileFormat,
                            mimeType = mimeType,
                            fileSizeBytes = sizeBytes,
                            storagePath = storagePath,
                            localFilePath = localPath,
                            expiryDate = expiry,
                            saveForFutureOrders = future,
                            verificationStatus = "pending",
                            attachedOrderIds = if (orderId.isNotBlank()) listOf(orderId) else emptyList(),
                            attachedOrderNumbers = if (orderNum.isNotBlank()) listOf(orderNum) else emptyList()
                        )
                        seedDocs.removeAll { it.id == newDoc.id }
                        seedDocs.add(0, newDoc)
                        onSaved(newDoc)
                    },
                    onDeleteDocument = { _, _, onDeleted ->
                        onDeleted()
                    },
                    onAdminVerifyOrReject = { _, _, _ -> },
                    onStatusMessage = {}
                )
                }
            }
        }

        // Screen 1: My Documents Home Grid
        composeTestRule.onNodeWithTag("doc_screen_1_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_grid_card_aadhaar_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_grid_card_pan_card").assertIsDisplayed()

        // Navigate to Screen 9 (My Documents List View) and back to Screen 1
        composeTestRule.onNodeWithTag("doc_toggle_list_view_button").performClick()
        composeTestRule.onNodeWithTag("doc_screen_9_list_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_list_row_aadhaar_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_toggle_grid_view_button").performClick()
        composeTestRule.onNodeWithTag("doc_screen_1_home").assertIsDisplayed()

        // Click "+ Upload New Document" -> Screen 2: Select Document Type
        composeTestRule.onNodeWithTag("doc_upload_new_card")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("doc_screen_2_select_type").assertIsDisplayed()

        // Select Aadhaar Card -> Screen 3: Choose File / Capture
        composeTestRule.onNodeWithTag("doc_type_row_aadhaar_card").performClick()
        composeTestRule.onNodeWithTag("doc_screen_3_choose_file").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_choose_file_box").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_camera_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_gallery_button").assertIsDisplayed()

        // Select a dummy image through the file picker.
        composeTestRule.onNodeWithTag("doc_pdf_picker_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("doc_screen_4_preview_edit").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_preview_container").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_rotate_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_crop_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_enhance_button").assertIsDisplayed()

        // Click Next -> Screen 5: Document Details
        composeTestRule.onNodeWithTag("doc_preview_next_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("doc_screen_5_details_form").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_name_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_category_selector").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_expiry_date_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_future_orders_switch").assertIsDisplayed()

        // Click Next -> Screen 6: Review & Upload
        composeTestRule.onNodeWithTag("doc_details_next_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("doc_screen_6_review_upload").assertIsDisplayed()

        // Local save completes while the backend upload remains unavailable.
        composeTestRule.onNodeWithTag("doc_confirm_upload_button")
            .performScrollTo()
            .performClick()

        // Advance until the local-save status is visible.
        composeTestRule.mainClock.advanceTimeBy(500L)
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.mainClock.advanceTimeBy(100L)
            composeTestRule.onAllNodesWithTag("doc_screen_8_upload_success").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("doc_screen_8_upload_success").assertIsDisplayed()
        composeTestRule.onNodeWithText("Saved on this phone, not sent.").assertIsDisplayed()
        assertEquals("aadhaar_card", savedDocTypeKey)
        assertEquals("Aadhaar Card", savedDocName)

        // Click View Document -> Screen 10: Document Details & Options
        composeTestRule.onNodeWithTag("doc_success_view_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("doc_screen_10_document_options").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_download").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_replace").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_share").assertIsDisplayed()
        composeTestRule.onNodeWithTag("doc_action_delete").assertIsDisplayed()
    }

    @Test
    fun verifyTenScreenOnlinePaymentAndDigitalReceiptFlowAndPdfGenerator() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scholarshipService = DefaultCatalogueSeed.services.first()
        val businessSettings = CenterContactConfig()
        val paymentSettings = com.example.data.model.PaymentSettingsConfig(
            upiId = "adityaonlinecenter@okaxis",
            payeeDisplayName = "Aditya Online Center"
        )

        var currentPaymentRecord = com.example.data.model.DefaultPaymentSeed
            .initialPaymentsForUser("cust_1")
            .first()
            .copy(
                serviceId = scholarshipService.id,
                serviceTitle = "Bihar Scholarship Form",
                serviceCharge = 150,
                finalPayableAmount = 150,
                paymentStatus = com.example.data.model.PaymentStatusType.INITIATED.key
            )

        val document = com.example.data.model.CustomerDocument(
            id = "doc_a", documentId = "doc_a", userId = "cust_1", documentName = "Address proof",
            fileName = "proof.pdf", fileSizeBytes = 128, storagePath = "private_customer_documents/cust_1/doc_a/proof.pdf"
        )
        // 1. Verify Real PDF Receipt Generation & CSV Export
        val pdfResult = com.example.data.repository.ReceiptPdfGenerator.generateReceiptPdf(
            context = context,
            payment = currentPaymentRecord.copy(paymentStatus = "paid"),
            businessSettings = businessSettings,
            paymentSettings = paymentSettings,
            saveToPublicDownloads = false
        )
        assertTrue("PDF Receipt generation should succeed", pdfResult.isSuccess)
        val generatedPdf = pdfResult.getOrThrow()
        assertTrue("Generated PDF file must exist on disk", generatedPdf.pdfFile.exists())
        assertTrue("Generated PDF file must be non-empty", generatedPdf.pdfFile.length() > 100L)

        assertEquals("content", generatedPdf.shareUri.scheme)
        val provider = context.packageManager.resolveContentProvider("${context.packageName}.fileprovider", 0)
        assertNotNull(provider)
        assertFalse(provider!!.exported)
        assertTrue(provider.grantUriPermissions)
        assertEquals("Payment Summary", currentPaymentRecord.documentTitle())
        assertEquals("Paid Receipt", currentPaymentRecord.copy(paymentStatus = "paid").documentTitle())
        context.contentResolver.openInputStream(generatedPdf.shareUri)!!.use { input ->
            assertEquals("%PDF-", String(ByteArray(5).also { assertEquals(5, input.read(it)) }))
        }

        val csvResult = com.example.data.repository.ReceiptPdfGenerator.exportPaymentsCsvReport(
            context = context,
            payments = listOf(currentPaymentRecord)
        )
        assertTrue("CSV export should succeed", csvResult.isSuccess)
        assertTrue(csvResult.getOrThrow().exists())

        // 2. Verify all 10 screens of OnlinePaymentAndReceiptFlowScreen
        var attempts = 0
        var activePaymentState by androidx.compose.runtime.mutableStateOf(currentPaymentRecord)

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                com.example.ui.screens.OnlinePaymentAndReceiptFlowScreen(
                    service = scholarshipService.copy(title = "Bihar Scholarship Form", price = 150L),
                    activeOrder = null,
                    activePayment = activePaymentState,
                    customerDocuments = listOf(document, document.copy(id = "doc_local", storagePath = "")),
                    businessSettings = businessSettings,
                    paymentSettings = paymentSettings,
                    language = com.example.data.model.AppLanguage.ENGLISH,
                    defaultCustomerName = "Rohan Kumar",
                    defaultCustomerPhone = "9876543210",
                    defaultCustomerEmail = "rohan@adityaonline.in",
                    isAdminUser = true,
                    initialStepNumber = 1,
                    onInitiateOrderAndPayment = submit@{ name, phone, email, _, links, discount, coupon, method, onCreated ->
                        assertEquals(listOf(document.toOrderAttachmentReference()), links)
                        if (++attempts == 1) return@submit
                        val createdOrder = ServiceOrder(
                            id = "ord_test_pay_1",
                            orderNumber = "AOC202610311234",
                            customerName = name,
                            customerPhone = phone,
                            customerEmail = email,
                            serviceId = scholarshipService.id,
                            serviceTitleSnapshot = "Bihar Scholarship Form",
                            priceSnapshot = 150L,
                            paymentStatus = "initiated",
                            status = "order_received"
                        )
                        val updatedPay = activePaymentState.copy(
                            customerName = name,
                            customerPhone = phone,
                            customerEmail = email,
                            discountAmount = discount,
                            couponCode = coupon,
                            orderId = createdOrder.id,
                            orderNumber = createdOrder.orderNumber,
                            paymentMethod = method.key,
                            updatedAt = com.google.firebase.Timestamp.now(),
                            paymentStatus = "initiated"
                        )
                        activePaymentState = updatedPay
                        onCreated(createdOrder, updatedPay)
                    },
                    onSubmitManualPaymentClaim = { _, _, utr, timeTxt, _, method, onSubmitted ->
                        // Security constraint: Customer UTR submission marks payment as pending_verification
                        val pendingPay = activePaymentState.copy(
                            transactionReference = utr,
                            paymentTimestampText = timeTxt,
                            paymentMethod = method.key,
                            updatedAt = com.google.firebase.Timestamp.now(),
                            paymentStatus = com.example.data.model.PaymentStatusType.PENDING_VERIFICATION.key
                        )
                        activePaymentState = pendingPay
                        onSubmitted(pendingPay)
                    },
                    onAdminVerifyPayment = { _, newStatus, note ->
                        activePaymentState = activePaymentState.copy(
                            paymentStatus = newStatus.key,
                            verificationNote = note
                        )
                    },
                    onBackToHome = {}
                )
            }
        }

        // Screen 1: Service Details
        composeTestRule.onNodeWithTag("payment_screen_1_service_details").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_1_service_details")
            .performScrollToNode(hasTestTag("payment_screen1_proceed_button"))
        composeTestRule.onNodeWithTag("payment_screen1_proceed_button").performClick()
        composeTestRule.waitForIdle()

        // Screen 2: Order Summary
        composeTestRule.onNodeWithTag("payment_screen_2_order_summary").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_2_order_summary")
            .performScrollToNode(androidx.compose.ui.test.hasText("Address proof · proof.pdf"))
        composeTestRule.onNodeWithText("Address proof · proof.pdf").performClick()
        composeTestRule.onNodeWithTag("payment_screen_2_order_summary")
            .performScrollToNode(hasTestTag("payment_screen2_continue_button"))
        composeTestRule.onNodeWithTag("payment_screen2_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Screen 3: Payment Method
        composeTestRule.onNodeWithTag("payment_screen_3_payment_method").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_method_option_upi_qr").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_3_payment_method")
            .performScrollToNode(hasTestTag("payment_screen3_pay_button"))
        composeTestRule.onNodeWithTag("payment_screen3_pay_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_screen_4_upi_payment").assertDoesNotExist()
        composeTestRule.onNodeWithTag("payment_screen_7_order_confirmation").assertDoesNotExist()
        composeTestRule.onNodeWithTag("payment_screen3_pay_button").performClick()
        composeTestRule.waitForIdle()

        // Screen 4: UPI Payment (Dynamic QR + Copy UPI ID + PhonePe/GPay/Paytm/BHIM)
        composeTestRule.onNodeWithTag("payment_screen_4_upi_payment").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen4_qr_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen4_copy_upi_button").performClick()
        composeTestRule.onNodeWithTag("payment_screen_4_upi_payment")
            .performScrollToNode(hasTestTag("payment_screen4_made_payment_button"))
        composeTestRule.onNodeWithTag("payment_screen4_made_payment_button").performClick()
        composeTestRule.waitForIdle()

        // Screen 5: Verifying Payment (Submit UTR -> transitions to Screen 7 with Pending Verification)
        composeTestRule.onNodeWithTag("payment_screen_5_verifying_payment").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_5_verifying_payment")
            .performScrollToNode(hasTestTag("payment_screen5_utr_input"))
        composeTestRule.onNodeWithTag("payment_screen5_utr_input")
            .performTextReplacement("T261031094125")
        composeTestRule.onNodeWithTag("payment_screen_5_verifying_payment")
            .performScrollToNode(hasTestTag("payment_screen5_submit_verification_button"))
        composeTestRule.onNodeWithTag("payment_screen5_submit_verification_button").performClick()
        composeTestRule.waitForIdle()

        // Verify security rule: submitting UTR keeps paymentStatus as pending_verification
        assertEquals("pending_verification", activePaymentState.paymentStatus)

        // Screen 7: Order Confirmation (shows Pending Verification until Admin marks Paid)
        composeTestRule.onNodeWithTag("payment_screen_7_order_confirmation").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_7_order_confirmation")
            .performScrollToNode(hasTestTag("payment_screen7_order_status_badge"))
        composeTestRule.onNodeWithTag("payment_screen7_order_status_badge").assertIsDisplayed()

        // Opening receipt options before verification must retain the pending state.
        composeTestRule.onNodeWithTag("payment_phase_2").performClick()
        composeTestRule.onNodeWithTag("payment_step_chip_10").performClick()
        composeTestRule.onNodeWithText("Pending Verification ·", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("PAID", ignoreCase = true).assertDoesNotExist()

        // The paid screen stays unavailable until an authorized server update arrives.
        composeTestRule.onNodeWithTag("payment_phase_2").performClick()
        composeTestRule.onNodeWithTag("payment_step_chip_6").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_screen_6_payment_success").assertDoesNotExist()
        assertEquals("ord_test_pay_1", activePaymentState.orderId)
        composeTestRule.runOnIdle {
            activePaymentState = activePaymentState.copy(
                paymentStatus = "paid",
                verifiedByUid = "dummy_admin",
                updatedAt = com.google.firebase.Timestamp.now()
            )
        }
        composeTestRule.onNodeWithTag("payment_screen_6_payment_success").assertIsDisplayed()

        // Navigate to Screen 8: Digital Receipt
        composeTestRule.onNodeWithTag("payment_phase_2").performClick()
        composeTestRule.onNodeWithTag("payment_step_chip_8")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_screen_8_digital_receipt").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen8_white_receipt_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_8_digital_receipt")
            .performScrollToNode(hasTestTag("payment_screen8_download_pdf_button"))
        composeTestRule.onNodeWithTag("payment_screen8_download_pdf_button").performClick()

        // Navigate to Screen 9: Order Tracking
        composeTestRule.onNodeWithTag("payment_phase_2").performClick()
        composeTestRule.onNodeWithTag("payment_step_chip_9")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_screen_9_order_tracking").assertIsDisplayed()

        // Navigate to Screen 10: Receipt Options
        composeTestRule.onNodeWithTag("payment_phase_2").performClick()
        composeTestRule.onNodeWithTag("payment_step_chip_10")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("payment_screen_10_receipt_options").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen10_view_receipt_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen10_download_pdf_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen10_share_receipt_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen10_order_details_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_10_receipt_options")
            .performScrollToNode(hasTestTag("payment_screen10_need_help_card"))
        composeTestRule.onNodeWithTag("payment_screen10_need_help_card").assertIsDisplayed()
    }

    @Test
    fun paymentVerificationFormAndStatusSupportLargeText() {
        composeTestRule.setContent {
            val density = androidx.compose.ui.platform.LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides
                    androidx.compose.ui.unit.Density(density.density, fontScale = 2f)
            ) {
                AdityaOnlineTheme(darkTheme = true) {
                    com.example.ui.screens.PaymentScreen5VerifyingPayment(
                        payment = com.example.data.model.PaymentRecord(
                            orderId = "ord_dummy_large_text",
                            paymentStatus = "pending_verification"
                        ),
                        isHindi = false,
                        isAdminUser = false,
                        onBack = {},
                        onSubmitManualVerification = { _, _, _ -> },
                        onAdminApproveNow = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Verification pending").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_5_verifying_payment")
            .performScrollToNode(hasTestTag("payment_screen5_utr_input"))
        composeTestRule.onNodeWithTag("payment_screen5_utr_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("payment_screen_5_verifying_payment")
            .performScrollToNode(hasTestTag("payment_screen5_submit_verification_button"))
        composeTestRule.onNodeWithTag("payment_screen5_submit_verification_button").assertIsDisplayed()
    }

    @Test
    fun verifyAllTwelveServiceCategoryCardsClickNavigationViewAllBackAndEmptyState() {
        var openedService: ServiceItem? = null
        var activeCategoryKey by androidx.compose.runtime.mutableStateOf("all")
        var activeCategoryEnum by androidx.compose.runtime.mutableStateOf(ServiceCategory.ALL)

        // Include active services + 1 inactive service + 1 archived service to verify customer visibility filtering
        val testServices = DefaultCatalogueSeed.services + listOf(
            ServiceItem(
                id = "svc_inactive_pan_hidden",
                title = "Hidden Inactive PAN Service",
                category = "pan_card",
                price = 99L,
                active = false,
                isArchived = false
            ),
            ServiceItem(
                id = "svc_archived_aadhaar_hidden",
                title = "Archived Aadhaar Service",
                category = "aadhaar_services",
                price = 99L,
                active = true,
                isArchived = true
            )
        )

        composeTestRule.setContent {
            AdityaOnlineTheme(darkTheme = true) {
                Box(modifier = Modifier.width(393.dp).fillMaxHeight()) {
                    HomeCatalogueScreen(
                        servicesState = UiState.Success(testServices),
                        searchQuery = "",
                        selectedCategory = activeCategoryEnum,
                        selectedCategoryKey = activeCategoryKey,
                        categories = DefaultCategorySeed.categories,
                        isHindi = false,
                        isAdmin = false,
                        onSearchQueryChange = {},
                        onSelectCategory = { activeCategoryEnum = it },
                        onSelectCategoryKey = { activeCategoryKey = it },
                        onSelectService = { openedService = it },
                        onSeedCatalogueAsAdmin = {},
                        onSaveServiceAsAdmin = {}
                    )
                }
            }
        }

        val twelveCategories = listOf(
            "quick_access_aadhaar_services" to "Aadhaar Services",
            "quick_access_pan_card" to "PAN Card",
            "quick_access_voter_id" to "Voter ID",
            "quick_access_passport" to "Passport",
            "cat_grid_gov_schemes" to "Government Schemes",
            "cat_grid_railway_ticket" to "Railway Ticket",
            "cat_grid_flight_ticket" to "Flight Ticket",
            "cat_grid_bus_ticket" to "Bus Ticket",
            "cat_grid_education_services" to "Education Services",
            "cat_grid_online_form_filling" to "Online Form Filling",
            "cat_grid_doc_print_scan" to "Document Print & Scan",
            "cat_grid_other_services" to "Other Services"
        )

        // Test clicking every single one of the 12 category cards individually
        twelveCategories.forEach { (cardTag, expectedTitle) ->
            composeTestRule.onNodeWithTag("home_catalogue_list")
                .performScrollToNode(hasTestTag(cardTag))
            composeTestRule.onNodeWithTag(cardTag).assertIsDisplayed()
            composeTestRule.onNodeWithTag(cardTag).performClick()
            // Perform rapid second tap to verify repeated-tap protection (must stay selected, never unselect)
            composeTestRule.onNodeWithTag(cardTag).performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("home_catalogue_list")
                .performScrollToNode(hasTestTag("category_services_top_header"))
            composeTestRule.onNodeWithTag("category_services_top_header").assertIsDisplayed()
            composeTestRule.onNodeWithTag("category_services_back_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("active_shortcut_filter_banner").assertIsDisplayed()
            composeTestRule.onNodeWithText("Showing: $expectedTitle", substring = true).assertIsDisplayed()

            // Verify inactive and archived services are never displayed to customers
            assertEquals(0, composeTestRule.onAllNodesWithTag("service_card_svc_inactive_pan_hidden").fetchSemanticsNodes().size)
            assertEquals(0, composeTestRule.onAllNodesWithTag("service_card_svc_archived_aadhaar_hidden").fetchSemanticsNodes().size)
        }

        // Verify empty category state for Flight Ticket (0 active services in seed)
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("cat_grid_flight_ticket"))
        composeTestRule.onNodeWithTag("cat_grid_flight_ticket").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("empty_category_helpful_card"))
        composeTestRule.onNodeWithTag("empty_category_helpful_card").assertIsDisplayed()

        // Verify PAN Card category shows PAN service and allows opening service details
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("quick_access_pan_card"))
        composeTestRule.onNodeWithTag("quick_access_pan_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("service_card_svc_pan_assistance"))
        composeTestRule.onNodeWithTag("service_card_svc_pan_assistance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("service_card_svc_pan_assistance").performClick()
        assertNotNull(openedService)
        assertEquals("svc_pan_assistance", openedService?.id)

        // Verify View All button opens complete Services view with "All Services" heading
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("view_all_services_button"))
        composeTestRule.onNodeWithTag("view_all_services_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_catalogue_list")
            .performScrollToNode(hasTestTag("category_services_top_header"))
        composeTestRule.onNodeWithTag("category_services_top_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("category_services_back_button").assertIsDisplayed()

        // Verify Back button resets category navigation mode and returns to Home
        composeTestRule.onNodeWithTag("category_services_back_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("category_services_top_header").fetchSemanticsNodes().size)
    }
}





