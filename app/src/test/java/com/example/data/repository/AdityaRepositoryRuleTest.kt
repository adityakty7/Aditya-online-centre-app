package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.CenterContactConfig
import com.example.data.model.DefaultCatalogueSeed
import com.example.data.model.ServiceCategoryItem
import com.example.data.model.ServiceItem
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdityaRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun customerCannotCreateServiceOrCategoryOrSettings_failsWithPermissionDenied() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val repository = AdityaRepository(firestore, auth)

        val svcId = "svc_unauth_${UUID.randomUUID().toString().take(8)}"
        val svcResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveServiceAsAdmin(
                ServiceItem(
                    id = svcId,
                    title = "Unauthorized Service",
                    titleHi = "अवैध सेवा",
                    category = "resume",
                    description = "Should fail because Alice is not an admin.",
                    descriptionHi = "यह असफल होना चाहिए।",
                    price = 50L
                )
            )
        }
        assertTrue("Expected failure for non-admin creating service", svcResult.isFailure)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            svcResult.exceptionOrNull()?.unwrapFirestoreException()?.code
        )

        val catResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveCategoryAsAdmin(
                ServiceCategoryItem(
                    id = "unauth_cat",
                    key = "unauth_cat",
                    labelEn = "Unauthorized Category",
                    labelHi = "अवैध श्रेणी"
                )
            )
        }
        assertTrue("Expected failure for non-admin creating category", catResult.isFailure)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            catResult.exceptionOrNull()?.unwrapFirestoreException()?.code
        )

        val settingsResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveBusinessSettingsAsAdmin(
                CenterContactConfig(centerName = "Hacked Center")
            )
        }
        assertTrue("Expected failure for non-admin updating business settings", settingsResult.isFailure)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            settingsResult.exceptionOrNull()?.unwrapFirestoreException()?.code
        )
    }

    @Test
    fun adminCanManageExtendedServicesCategoriesAndBusinessSettings() = runBlocking {
        signInTestUser(ADMIN_EMAIL)
        val repository = AdityaRepository(firestore, auth)

        // 1. Admin creates a new category
        val catResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveCategoryAsAdmin(
                ServiceCategoryItem(
                    id = "banking_kyc",
                    key = "banking_kyc",
                    labelEn = "Banking & e-KYC",
                    labelHi = "बैंकिंग और ई-केवाईसी",
                    iconKey = "account_balance",
                    sortOrder = 5L,
                    active = true
                )
            )
        }
        assertTrue("Admin category creation should succeed: ${catResult.exceptionOrNull()}", catResult.isSuccess)

        val observedCategories = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeCategories().first { list -> list.any { it.key == "banking_kyc" } }
        }
        assertTrue(observedCategories.any { it.key == "banking_kyc" })

        // 2. Admin creates an extended service with custom category, featured priority, and document checklist
        val svcId = "svc_admin_${UUID.randomUUID().toString().take(8)}"
        val saveSvcResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveServiceAsAdmin(
                ServiceItem(
                    id = svcId,
                    title = "PM Kisan e-KYC & NPCI Link",
                    titleHi = "पीएम किसान ई-केवाईसी",
                    category = "banking_kyc",
                    shortDescription = "Instant biometric e-KYC and Aadhaar bank seeding check.",
                    shortDescriptionHi = "त्वरित बायोमेट्रिक ई-केवाईसी।",
                    description = "Complete PM Kisan Samman Nidhi e-KYC and land seeding verification.",
                    descriptionHi = "पीएम किसान सम्मान निधि ई-केवाईसी और भूमि सत्यापन।",
                    price = 60L,
                    turnaroundTime = "1 Hour",
                    requirements = listOf(
                        "Aadhaar Card [Required] - Clear front & back scan",
                        "Mobile Number [Required] - Aadhaar-linked active mobile",
                        "Bank Passbook [Optional] - First page with IFSC"
                    ),
                    imageUrl = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEASABIAAD/",
                    iconKey = "fingerprint",
                    active = true,
                    isFeatured = true,
                    featuredOrder = 1L,
                    sortOrder = 1L,
                    isArchived = false
                )
            )
        }
        assertTrue("Admin extended service save should succeed: ${saveSvcResult.exceptionOrNull()}", saveSvcResult.isSuccess)

        // 3. Soft-delete (archive) and restore service
        val createdSvc = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeServices().first { list -> list.any { it.id == svcId } }
        }.first { it.id == svcId }
        assertTrue(createdSvc.isFeatured)
        assertFalse(createdSvc.isArchived)

        val archiveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.archiveOrRestoreServiceAsAdmin(createdSvc, archive = true)
        }
        assertTrue("Admin archive should succeed: ${archiveResult.exceptionOrNull()}", archiveResult.isSuccess)

        val archivedSvc = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeServices().first { list -> list.any { it.id == svcId && it.isArchived } }
        }.first { it.id == svcId }
        assertTrue(archivedSvc.isArchived)
        assertFalse(archivedSvc.active)

        val restoreResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.archiveOrRestoreServiceAsAdmin(archivedSvc, archive = false)
        }
        assertTrue("Admin restore should succeed: ${restoreResult.exceptionOrNull()}", restoreResult.isSuccess)

        // 4. Admin updates shared Business Profile & Contact Settings
        val settingsSaveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveBusinessSettingsAsAdmin(
                CenterContactConfig(
                    centerName = "Aditya Online Center Kateya",
                    ownerName = "Aditya Kumar",
                    whatsappNumber = "9123456789",
                    phoneNumber = "9123456789",
                    email = ADMIN_EMAIL,
                    location = "Main Road, Kateya, Gopalganj, Bihar",
                    workingHours = "Mon - Sat: 8:00 AM - 8:30 PM",
                    contactInstructions = "Send documents on WhatsApp for 1-hour express processing."
                )
            )
        }
        assertTrue("Admin business settings save should succeed: ${settingsSaveResult.exceptionOrNull()}", settingsSaveResult.isSuccess)

        val observedSettings = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeBusinessSettings().first { it?.whatsappNumber == "9123456789" }
        }
        assertNotNull(observedSettings)
        assertEquals("Aditya Online Center Kateya", observedSettings?.centerName)
    }

    @Test
    fun saveAndObserveUserProfile_ownerSucceeds_crossUserFails() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val repository = AdityaRepository(firestore, auth)

        val saveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveUserProfile(
                userId = aliceUid,
                name = "Aarti Kumari",
                email = ALICE_EMAIL,
                phone = "9876543210",
                address = "Kateya Bazar, Gopalganj",
                preferredLanguage = "hi"
            )
        }
        assertTrue("Owner profile save should succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

        val emittedProfile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUserProfile(aliceUid).first { it != null }
        }
        assertNotNull(emittedProfile)
        assertEquals("Aarti Kumari", emittedProfile?.name)

        // Sign in as Bob and verify Bob cannot read Alice's profile
        signInTestUser(BOB_EMAIL)
        val bobRepo = AdityaRepository(firestore, auth)
        var caughtEx: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeUserProfile(aliceUid).first()
            }
        } catch (e: Throwable) {
            caughtEx = e
        }
        assertNotNull("Expected exception when Bob observes Alice's profile", caughtEx)
        val fsEx = caughtEx?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx?.code)
    }

    @Test
    fun observeCustomerOrders_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = AdityaRepository(firestore, auth)

        var caughtEx: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeCustomerOrders("some_uid").first()
            }
        } catch (e: Throwable) {
            caughtEx = e
        }
        assertNotNull("Expected exception for unauthenticated order listener", caughtEx)
        val fsEx = caughtEx?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx?.code)
    }

    @Test
    fun pushNotificationsAndFcmDevices_enforceAdminAndCustomerPrivacyRules() = runBlocking {
        // 1. Alice signs in and registers her FCM device token
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = AdityaRepository(firestore, auth)
        val aliceDeviceId = "dev_alice_${UUID.randomUUID().toString().take(8)}"

        val aliceRegResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.upsertFcmDeviceRegistration(
                deviceId = aliceDeviceId,
                userId = aliceUid,
                userEmail = ALICE_EMAIL,
                userName = "Alice Customer",
                fcmToken = "fcm_token_alice_valid_123456789012345",
                appVersion = "1.0.0",
                notificationsEnabled = true,
                systemPermissionGranted = true,
                promotionalOptIn = true,
                subscribedTopics = listOf("general_announcements", "scholarships"),
                isTestDevice = false
            )
        }
        assertTrue(
            "Alice device token registration should succeed: ${aliceRegResult.exceptionOrNull()}",
            aliceRegResult.isSuccess
        )

        // 2. Bob signs in and attempts to list all FCM devices or send an admin push notification -> both rejected
        val bobUid = signInTestUser(BOB_EMAIL)
        val bobRepo = AdityaRepository(firestore, auth)

        var bobDeviceListEx: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeAllFcmDevicesForAdmin().first()
            }
        } catch (e: Throwable) {
            bobDeviceListEx = e
        }
        assertNotNull("Bob must not be allowed to list all FCM devices", bobDeviceListEx)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            bobDeviceListEx?.unwrapFirestoreException()?.code
        )

        val bobSendAttempt = withTimeout(DEFAULT_TIMEOUT_MS) {
            bobRepo.sendPushNotificationAsAdmin(
                title = "Fake Alert",
                message = "Bob trying to send a push notification",
                imageUrl = "",
                category = "general_announcements",
                audienceType = "all",
                targetTopic = "general_announcements",
                targetUserId = "",
                targetUserEmail = "",
                targetDeviceId = "",
                deepLinkRoute = "home",
                targetServiceId = "",
                actionLabel = "Open",
                idempotencyKey = "bob_unauth_${UUID.randomUUID()}"
            )
        }
        assertTrue("Non-admin sendPushNotificationAsAdmin must fail", bobSendAttempt.isFailure)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            bobSendAttempt.exceptionOrNull()?.unwrapFirestoreException()?.code
        )

        // 3. Admin signs in, observes registered FCM devices, and sends a broadcast + user-targeted notification
        signInTestUser(ADMIN_EMAIL)
        val adminRepo = AdityaRepository(firestore, auth)

        val allDevices = withTimeout(FLOW_TIMEOUT_MS) {
            adminRepo.observeAllFcmDevicesForAdmin().first { list -> list.any { it.deviceId == aliceDeviceId } }
        }
        assertTrue(allDevices.any { it.deviceId == aliceDeviceId })

        val idempotencyKey = "admin_campaign_${UUID.randomUUID().toString().take(8)}"
        val broadcastResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.sendPushNotificationAsAdmin(
                title = "Bihar Scholarship Portal Live",
                message = "Apply for Post-Matric Scholarship at Aditya Online Center, Kateya.",
                imageUrl = "https://aditya-online-centre-jk87.vercel.app/banner.png",
                category = "scholarships",
                audienceType = "all",
                targetTopic = "scholarships",
                targetUserId = "",
                targetUserEmail = "",
                targetDeviceId = "",
                deepLinkRoute = "service:svc_bihar_scholarship",
                targetServiceId = "svc_bihar_scholarship",
                actionLabel = "Apply Now",
                idempotencyKey = idempotencyKey
            )
        }
        assertTrue(
            "Admin broadcast notification should succeed: ${broadcastResult.exceptionOrNull()}",
            broadcastResult.isSuccess
        )
        val createdCampaign = broadcastResult.getOrThrow()
        assertTrue(createdCampaign.attemptedCount >= 1L)

        // Verify duplicate-send protection with the same idempotencyKey returns the existing campaign without creating a second document
        val duplicateAttempt = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.sendPushNotificationAsAdmin(
                title = "Bihar Scholarship Portal Live",
                message = "Apply for Post-Matric Scholarship at Aditya Online Center, Kateya.",
                imageUrl = "",
                category = "scholarships",
                audienceType = "all",
                targetTopic = "scholarships",
                targetUserId = "",
                targetUserEmail = "",
                targetDeviceId = "",
                deepLinkRoute = "home",
                targetServiceId = "",
                actionLabel = "Open",
                idempotencyKey = idempotencyKey
            )
        }
        assertTrue("Duplicate idempotency key should return existing campaign", duplicateAttempt.isSuccess)
        assertEquals(createdCampaign.id, duplicateAttempt.getOrThrow().id)

        // Admin sends a user-specific notification targeted only at Alice
        val targetedResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.sendPushNotificationAsAdmin(
                title = "Order AOC-2026-1001 Completed",
                message = "Your Resume PDF is ready for download in My Orders.",
                imageUrl = "",
                category = "general_announcements",
                audienceType = "user",
                targetTopic = "general_announcements",
                targetUserId = aliceUid,
                targetUserEmail = ALICE_EMAIL,
                targetDeviceId = "",
                deepLinkRoute = "my_orders",
                targetServiceId = "",
                actionLabel = "View Order",
                idempotencyKey = "alice_target_${UUID.randomUUID().toString().take(8)}"
            )
        }
        assertTrue(
            "Admin user-targeted notification should succeed: ${targetedResult.exceptionOrNull()}",
            targetedResult.isSuccess
        )

        // 4. Alice signs back in, reads her targeted & broadcast notifications, and marks one as read
        signInTestUser(ALICE_EMAIL)
        val aliceTargetedList = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeUserTargetedNotifications(aliceUid).first { it.isNotEmpty() }
        }
        assertTrue(aliceTargetedList.any { it.targetUserId == aliceUid })

        val markReadRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.markNotificationAsRead(aliceUid, createdCampaign.id)
        }
        assertTrue("Alice marking notification as read should succeed", markReadRes.isSuccess)

        val aliceReadIds = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeUserNotificationReads(aliceUid).first { it.contains(createdCampaign.id) }
        }
        assertTrue(aliceReadIds.contains(createdCampaign.id))

        // 5. Bob signs in and cannot read Alice's read receipts
        signInTestUser(BOB_EMAIL)
        var bobReadReceiptEx: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeUserNotificationReads(aliceUid).first()
            }
        } catch (e: Throwable) {
            bobReadReceiptEx = e
        }
        assertNotNull("Bob must not be able to read Alice's notification read receipts", bobReadReceiptEx)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            bobReadReceiptEx?.unwrapFirestoreException()?.code
        )
        assertNotNull(bobUid)
    }

    @Test
    fun automaticOrderStatusPushNotification_triggersOnlyOnChangeAndTargetsOnlyOrderOwner() = runBlocking {
        // 1. Admin seeds service
        val adminUid = signInTestUser(ADMIN_EMAIL)
        val adminRepo = AdityaRepository(firestore, auth)

        val sampleService = DefaultCatalogueSeed.services.first()
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { adminRepo.saveServiceAsAdmin(sampleService).isSuccess })

        // 2. Alice signs in, registers her FCM device token, and places an order
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = AdityaRepository(firestore, auth)
        val aliceDeviceId = "dev_${aliceUid.take(18)}_auto_ord"

        assertTrue(
            withTimeout(DEFAULT_TIMEOUT_MS) {
                aliceRepo.upsertFcmDeviceRegistration(
                    deviceId = aliceDeviceId,
                    userId = aliceUid,
                    userEmail = ALICE_EMAIL,
                    userName = "Alice Customer",
                    fcmToken = "fcm_valid_token_alice_auto_order_987654321",
                    appVersion = "1.0.0",
                    notificationsEnabled = true,
                    systemPermissionGranted = true,
                    promotionalOptIn = true,
                    subscribedTopics = listOf("general_announcements"),
                    isTestDevice = false
                ).isSuccess
            }
        )

        val createdOrder = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.submitOrder(
                serviceId = sampleService.id,
                customerName = "Alice Sharma",
                customerPhone = "9876543210",
                customerEmail = ALICE_EMAIL,
                applicantDetailsSummary = "Application for ${sampleService.title}",
                documentLinks = listOf("aadhaar_card.pdf"),
                upiReference = "412389012345"
            )
        }.getOrThrow()

        // 3. Admin updates order status through Accepted -> Processing -> Document Required -> Rejected (with reason) -> Completed
        signInTestUser(ADMIN_EMAIL)

        val acceptedNotifRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.adminUpdateOrder(
                orderId = createdOrder.id,
                status = "accepted",
                paymentStatus = "verified",
                adminNotes = "UPI verified at Kateya desk.",
                deliveryFileUrl = "",
                rejectionOrCancelReason = ""
            )
        }
        assertTrue("Accepted status update should succeed: ${acceptedNotifRes.exceptionOrNull()}", acceptedNotifRes.isSuccess)
        val acceptedCampaign = acceptedNotifRes.getOrThrow()
        assertNotNull("Changing status to accepted must trigger automatic notification", acceptedCampaign)
        assertEquals("user", acceptedCampaign?.audienceType)
        assertEquals(aliceUid, acceptedCampaign?.targetUserId)
        assertEquals("order:${createdOrder.id}", acceptedCampaign?.deepLinkRoute)
        assertTrue(acceptedCampaign!!.message.contains("Good news! Your order has been accepted."))
        assertTrue(acceptedCampaign.message.contains(sampleService.title))
        assertTrue(acceptedCampaign.message.contains(createdOrder.orderNumber))

        // 4. Updating admin notes WITHOUT changing status must NOT send a duplicate notification
        val unchangedStatusRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.adminUpdateOrder(
                orderId = createdOrder.id,
                status = "accepted",
                paymentStatus = "verified",
                adminNotes = "Updated note only, status still accepted.",
                deliveryFileUrl = "",
                rejectionOrCancelReason = ""
            )
        }
        assertTrue("Unchanged status update should succeed", unchangedStatusRes.isSuccess)
        assertEquals(
            "No duplicate notification should be sent when status is unchanged",
            null,
            unchangedStatusRes.getOrThrow()
        )

        // 5. Admin marks order as Rejected with a rejection reason -> notification includes reason
        val rejectedNotifRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.adminUpdateOrder(
                orderId = createdOrder.id,
                status = "rejected",
                paymentStatus = "verified",
                adminNotes = "Please re-upload a clear Aadhaar front and back scan.",
                deliveryFileUrl = "",
                rejectionOrCancelReason = "Blurred Aadhaar scan uploaded"
            )
        }
        assertTrue("Rejected status update should succeed", rejectedNotifRes.isSuccess)
        val rejectedCampaign = rejectedNotifRes.getOrThrow()
        assertNotNull("Changing status to rejected must trigger notification", rejectedCampaign)
        assertTrue(rejectedCampaign!!.message.contains("Your order could not be processed. Please check the reason."))
        assertTrue(rejectedCampaign.message.contains("Blurred Aadhaar scan uploaded"))

        // 6. Verify order document in Firestore has statusHistorySpec and notification delivery tracking
        val updatedOrder = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.getOrderById(createdOrder.id)
        }.getOrThrow()
        assertEquals("rejected", updatedOrder.status)
        assertEquals("Blurred Aadhaar scan uploaded", updatedOrder.rejectionOrCancelReason)
        assertEquals("rejected", updatedOrder.lastNotifiedStatus)
        assertTrue("Order must record status history", updatedOrder.parsedStatusHistory().size >= 2)
        assertTrue("Order must record notification send status", updatedOrder.lastNotificationSendStatus.isNotBlank())

        // 7. Verify Bob cannot read Alice's order-targeted notifications
        val bobUid = signInTestUser(BOB_EMAIL)
        val bobRepo = AdityaRepository(firestore, auth)
        val bobTargetedNotifs = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeUserTargetedNotifications(bobUid).first()
        }
        assertTrue("Bob must not receive Alice's order notifications", bobTargetedNotifs.none { it.targetUserId == aliceUid })
        assertNotNull(adminUid)
    }

    @Test
    fun customerDocumentVault_enforcesOwnerPrivacy_replacementReset_andAdminVerification() = runBlocking {
        // 1. Alice signs in and uploads an Aadhaar Card to her Document Vault
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = AdityaRepository(firestore, auth)

        val saveRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.saveOrReplaceCustomerDocument(
                customerName = "Alice Sharma",
                documentTypeKey = "aadhaar_card",
                documentName = "Aadhaar Card",
                categoryKey = "identity",
                categoryLabel = "Identity Proof",
                fileName = "aadhaar.jpg",
                mimeType = "image/jpeg",
                fileSizeBytes = 493568L,
                storagePath = "customer_documents/$aliceUid/doc_1/aadhaar.jpg",
                localFilePath = "/data/user/0/com.example/files/vault_documents/aadhaar.jpg",
                expiryDate = "31/12/2032",
                saveForFutureOrders = true
            )
        }
        assertTrue("Alice should save document to vault: ${saveRes.exceptionOrNull()}", saveRes.isSuccess)
        val savedDoc = saveRes.getOrThrow()
        assertEquals("pending", savedDoc.verificationStatus)
        assertEquals("aadhaar_card", savedDoc.documentTypeKey)

        // 2. Bob signs in and cannot see Alice's documents
        val bobUid = signInTestUser(BOB_EMAIL)
        val bobRepo = AdityaRepository(firestore, auth)
        val bobDocs = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeCustomerDocuments(bobUid).first()
        }
        assertTrue("Bob must not read Alice's vault documents", bobDocs.none { it.id == savedDoc.id })

        // 3. Admin signs in and verifies Alice's Aadhaar Card
        signInTestUser(ADMIN_EMAIL)
        val adminRepo = AdityaRepository(firestore, auth)
        val verifyRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.adminVerifyOrRejectDocument(
                documentId = savedDoc.id,
                verificationStatus = "verified",
                adminRemarks = "Verified original scan at Aditya Online Center Kateya.",
                triggerCustomerNotification = false
            )
        }
        assertTrue("Admin should verify customer document: ${verifyRes.exceptionOrNull()}", verifyRes.isSuccess)
        val verifiedDoc = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.getCustomerDocumentById(savedDoc.id)
        }.getOrThrow()
        assertEquals("verified", verifiedDoc.verificationStatus)

        // 4. Alice signs back in and replaces the verified Aadhaar Card -> verificationStatus resets to pending
        signInTestUser(ALICE_EMAIL)
        val replaceRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.saveOrReplaceCustomerDocument(
                documentId = savedDoc.id,
                customerName = "Alice Sharma",
                documentTypeKey = "aadhaar_card",
                documentName = "Aadhaar Card Updated",
                categoryKey = "identity",
                categoryLabel = "Identity Proof",
                fileName = "aadhaar_v2.jpg",
                mimeType = "image/jpeg",
                fileSizeBytes = 502000L,
                storagePath = "customer_documents/$aliceUid/${savedDoc.id}/aadhaar_v2.jpg",
                localFilePath = "/data/user/0/com.example/files/vault_documents/aadhaar_v2.jpg",
                expiryDate = "31/12/2035",
                saveForFutureOrders = true
            )
        }
        assertTrue("Alice should replace document: ${replaceRes.exceptionOrNull()}", replaceRes.isSuccess)
        val replacedDoc = replaceRes.getOrThrow()
        assertEquals(savedDoc.id, replacedDoc.id)
        assertEquals("pending", replacedDoc.verificationStatus)

        // 5. Alice deletes her document
        val deleteRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.deleteCustomerDocument(savedDoc.id)
        }
        assertTrue("Alice should delete her own document: ${deleteRes.exceptionOrNull()}", deleteRes.isSuccess)
    }

    @Test
    fun onlinePaymentAndReceipt_enforcesPendingVerification_andAdminVerification() = runBlocking {
        // 1. Admin configures shared UPI payment settings (/settings/payment_config) and seeds service
        val adminUid = signInTestUser(ADMIN_EMAIL)
        val adminRepo = AdityaRepository(firestore, auth)
        val sampleService = DefaultCatalogueSeed.services.first()
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { adminRepo.saveServiceAsAdmin(sampleService).isSuccess })

        val saveSettingsRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.savePaymentSettingsAsAdmin(
                com.example.data.model.PaymentSettingsConfig(
                    upiId = "adityaonlinecenter@okaxis",
                    payeeDisplayName = "Aditya Online Center",
                    receiptPrefix = "AOC-R"
                )
            )
        }
        assertTrue("Admin should save payment settings: ${saveSettingsRes.exceptionOrNull()}", saveSettingsRes.isSuccess)

        // 2. Alice signs in, creates an order, and initiates a payment record
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = AdityaRepository(firestore, auth)

        val docId = "doc_${UUID.randomUUID()}"
        val upload = aliceRepo.saveOrReplaceCustomerDocument(
            documentId = docId, customerName = "Alice Sharma", documentTypeKey = "aadhaar_card",
            documentName = "Test proof", categoryKey = "identity", categoryLabel = "Identity Proof",
            fileName = "test.pdf", mimeType = "application/pdf", fileSizeBytes = 111L,
            storagePath = "private_customer_documents/$aliceUid/$docId/test.pdf"
        ).getOrThrow()
        val requestId = UUID.randomUUID().toString()
        val createdOrder = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.submitOrder(
                serviceId = sampleService.id,
                customerName = "Alice Sharma",
                customerPhone = "9876543210",
                customerEmail = ALICE_EMAIL,
                applicantDetailsSummary = "Bihar Scholarship Application",
                documentLinks = listOf(upload.toOrderAttachmentReference()),
                requestId = requestId,
                upiReference = ""
            )
        }.getOrThrow()
        val retry = aliceRepo.submitOrder(sampleService.id, "Alice Sharma", "9876543210", ALICE_EMAIL,
            "Bihar Scholarship Application", listOf(upload.toOrderAttachmentReference()), "", requestId).getOrThrow()
        assertEquals(createdOrder.id, retry.id)
        assertEquals(listOf(upload.toOrderAttachmentReference()), retry.documentLinks)
        assertEquals(listOf(retry.id), aliceRepo.getCustomerDocumentById(docId).getOrThrow().attachedOrderIds)


        val paymentId = "pay_${createdOrder.id}"
        val initiatedRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createOrUpdateInitiatedPayment(
                paymentId = paymentId,
                orderId = createdOrder.id,
                orderNumber = createdOrder.orderNumber,
                receiptNumber = "AOC-R-20261031-001",
                customerName = "Alice Sharma",
                customerPhone = "9876543210",
                customerEmail = ALICE_EMAIL,
                serviceId = sampleService.id,
                serviceTitle = sampleService.title,
                serviceCategory = sampleService.category,
                serviceCharge = sampleService.price.toInt(),
                governmentFee = 0,
                governmentFeeNote = "₹0 - ₹100",
                additionalCharges = 0,
                taxAmount = 0,
                discountAmount = 0,
                couponCode = "",
                paymentMethod = "upi_qr",
                upiIdUsed = "adityaonlinecenter@okaxis",
                orderStatusSnapshot = "order_received"
            )
        }
        assertTrue("Alice should create initiated payment: ${initiatedRes.exceptionOrNull()}", initiatedRes.isSuccess)
        assertEquals("initiated", initiatedRes.getOrThrow().paymentStatus)

        // 3. Alice submits her 12-digit UTR -> paymentStatus MUST become 'pending_verification', NOT 'paid'
        val submitUtrRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.submitManualUpiPaymentClaim(
                paymentId = paymentId,
                orderId = createdOrder.id,
                transactionReference = "T261031094125",
                paymentTimestampText = "31 Oct 2026, 09:41 AM",
                screenshotPath = "",
                paymentMethod = "upi_qr",
                upiIdUsed = "adityaonlinecenter@okaxis"
            )
        }
        assertTrue("Alice should submit UTR claim: ${submitUtrRes.exceptionOrNull()}", submitUtrRes.isSuccess)

        val alicePaymentsAfterClaim = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeCustomerPayments(aliceUid).first()
        }
        val pendingPayment = alicePaymentsAfterClaim.first { it.effectiveId == paymentId }
        assertEquals("pending_verification", pendingPayment.paymentStatus)
        assertEquals("T261031094125", pendingPayment.transactionReference)

        // 4. Bob signs in and cannot see Alice's payments
        val bobUid = signInTestUser(BOB_EMAIL)
        val bobRepo = AdityaRepository(firestore, auth)
        val bobPayments = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeCustomerPayments(bobUid).first()
        }
        assertTrue("Bob must not see Alice's payment records", bobPayments.none { it.effectiveId == paymentId })

        // 5. Admin signs in and verifies Alice's payment -> paymentStatus becomes 'paid' & order paymentStatus becomes 'verified'
        signInTestUser(ADMIN_EMAIL)
        val adminVerifyRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.adminVerifyOrUpdatePayment(
                paymentId = paymentId,
                newStatus = com.example.data.model.PaymentStatusType.PAID,
                verificationNote = "Verified UTR T261031094125 at Kateya desk"
            )
        }
        assertTrue("Admin should verify payment: ${adminVerifyRes.exceptionOrNull()}", adminVerifyRes.isSuccess)

        val verifiedOrders = withTimeout(DEFAULT_TIMEOUT_MS) {
            adminRepo.getOrderById(createdOrder.id)
        }.getOrThrow()
        assertEquals("verified", verifiedOrders.paymentStatus)
        assertTrue(adminRepo.findOrdersByReference(createdOrder.orderNumber).any { it.id == createdOrder.id })
        assertTrue(adminRepo.findOrdersByReference("T261031094125").any { it.id == createdOrder.id })
        assertNotNull(adminUid)
    }

    @Test
    fun applicationRequestReceivesOnlyAnUploadedFileAndPublishesOneInboxEntry() = runBlocking {
        org.junit.Assume.assumeTrue(System.getenv("FIREBASE_STORAGE_EMULATOR_HOST") == "127.0.0.1:9199")
        val repository = AdityaRepository(firestore, auth)
        val service = DefaultCatalogueSeed.services.first()
        signInTestUser(ADMIN_EMAIL)
        withTimeout(DEFAULT_TIMEOUT_MS) { repository.saveServiceAsAdmin(service).getOrThrow() }
        val customer = signInTestUser(ALICE_EMAIL)
        val order = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.submitOrder(service.id, "Test Customer", "9876543210", ALICE_EMAIL,
                "Test application", emptyList(), "").getOrThrow()
        }
        val requestId = UUID.randomUUID().toString()
        val tracking = com.example.data.model.ApplicationTracking("ACK-123", "2026-02-01", "2026-02-05")
        signInTestUser(ADMIN_EMAIL)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveApplicationTracking(order.id, tracking)
            repository.requestOrderDocument(order.id, requestId, "Please send the updated document.")
            repository.requestOrderDocument(order.id, requestId, "Please send the updated document.")
        }
        signInTestUser(ALICE_EMAIL)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            val saved = repository.getOrderById(order.id).getOrThrow()
            assertEquals(tracking, saved.applicationTracking)
            assertEquals(requestId, saved.pendingDocumentRequest()?.id)
            val campaign = repository.observeUserTargetedNotifications(customer).first { items ->
                items.any { it.idempotencyKey == "doc_request_$requestId" }
            }.single { it.idempotencyKey == "doc_request_$requestId" }
            assertEquals("order:${order.id}", campaign.deepLinkRoute)

            val id = "doc_${UUID.randomUUID()}"
            val filename = "dummy.pdf"
            val storagePath = "private_customer_documents/$customer/$id/$filename"
            val bytes = "%PDF-emulator".toByteArray()
            val document = repository.saveOrReplaceCustomerDocument(
                documentId = id, customerName = "Test Customer", documentTypeKey = "other",
                documentName = "Test PDF", categoryKey = "other", categoryLabel = "Other",
                fileName = filename, mimeType = "application/pdf", fileSizeBytes = bytes.size.toLong(), storagePath = storagePath
            ).getOrThrow()
            val links = listOf(document.toOrderAttachmentReference())
            assertTrue(repository.attachDocumentsToOrder(order.id, order.orderNumber, listOf(id), links, requestId).isFailure)
            assertEquals(requestId, repository.getOrderById(order.id).getOrThrow().pendingDocumentRequest()?.id)

            com.google.firebase.storage.FirebaseStorage.getInstance().reference.child(storagePath)
                .putBytes(bytes, com.google.firebase.storage.StorageMetadata.Builder().setContentType("application/pdf").build()).await()
            repository.attachDocumentsToOrder(order.id, order.orderNumber, listOf(id), links, requestId).getOrThrow()
            repository.attachDocumentsToOrder(order.id, order.orderNumber, listOf(id), links, requestId).getOrThrow()
            val sent = repository.getOrderById(order.id).getOrThrow()
            assertEquals(id, sent.documentRequest?.responseDocumentId)
            assertEquals(1, sent.documentLinks.size)
        }
        signInTestUser(ADMIN_EMAIL)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.closeOrderDocumentRequest(order.id, requestId, reviewed = true)
            assertEquals(true, repository.getOrderById(order.id).getOrThrow().documentRequest?.reviewed)
        }
    }

    private companion object {
        const val ADMIN_EMAIL = "adityakty77@gmail.com"
        const val ALICE_EMAIL = "alice_customer@example.com"
        const val BOB_EMAIL = "bob_customer@example.com"
        // The first SDK call includes a cold Firestore emulator connection.
        const val DEFAULT_TIMEOUT_MS = 20000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}


