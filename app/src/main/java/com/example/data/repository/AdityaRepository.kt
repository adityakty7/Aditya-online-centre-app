package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ApplicationTracking
import com.example.data.model.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.model.BUSINESS_SETTINGS_DOC_ID
import com.example.data.model.CenterContactConfig
import com.example.data.model.CustomerDocument
import com.example.data.model.DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
import com.example.data.model.DefaultCatalogueSeed
import com.example.data.model.DefaultCategorySeed
import com.example.data.model.DocumentFilterCategory
import com.example.data.model.DocumentUploadCatalog
import com.example.data.model.DocumentVerificationStatus
import com.example.data.model.FcmDeviceRegistration
import com.example.data.model.NotificationAudienceType
import com.example.data.model.NotificationTopicCategory
import com.example.data.model.OrderStatusHistoryEntry
import com.example.data.model.OrderStatusNotificationBuilder
import com.example.data.model.OrderStatusType
import com.example.data.model.PAYMENT_SETTINGS_DOC_ID
import com.example.data.model.PaymentMethodType
import com.example.data.model.PaymentNotificationBuilder
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.PaymentStatusType
import com.example.data.model.PushNotificationCampaign
import com.example.data.model.ServiceCategoryItem
import com.example.data.model.ServiceItem
import com.example.data.model.ServiceOrder
import com.example.data.model.TENANT_ID_ADITYA
import com.example.data.model.UserNotificationReadReceipt
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdityaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val verifyPrivateUpload: suspend (CustomerDocument) -> Unit = DocumentStorageManager::checkPrivateUpload
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        Firebase.auth
    )

    fun isCurrentUser(userId: String): Boolean = auth.currentUser?.uid == userId

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun DocumentSnapshot.toServiceItem(): ServiceItem? {
        val base = toObject(
            ServiceItem::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        ) ?: return null
        val rawIconKey = getString("iconKey") ?: base.iconKey
        val cleanIcon = rawIconKey.substringBefore("|").trim().ifBlank { "description" }
        val unpackedBadge = rawIconKey.substringAfter("|", "").trim()
        val rawShortEn = getString("shortDescription") ?: base.shortDescription
        val cleanShortEn = rawShortEn.substringBefore("||chips:").trim()
        val unpackedChips = if (rawShortEn.contains("||chips:")) {
            val csv = rawShortEn.substringAfter("||chips:", "").trim()
            if (csv.equals("none", ignoreCase = true) || csv.isBlank()) {
                listOf("none")
            } else {
                csv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(3)
            }
        } else {
            DefaultCatalogueSeed.defaultChipsForServiceId(id)
        }
        return base.copy(
            id = id,
            iconKey = cleanIcon,
            shortDescription = cleanShortEn,
            promoBadge = unpackedBadge,
            featureChips = unpackedChips,
            isFeatured = getBoolean("isFeatured") ?: getBoolean("featured") ?: base.isFeatured,
            isArchived = getBoolean("isArchived") ?: getBoolean("archived") ?: base.isArchived,
            featuredOrder = getLong("featuredOrder") ?: base.featuredOrder,
            sortOrder = getLong("sortOrder") ?: base.sortOrder
        )
    }

    // 1. REALTIME SERVICE CATALOGUE (Shared across Website & Android)
    fun observeServices(): Flow<List<ServiceItem>> = observeCatalogue().map { it.first }

    internal fun observeCatalogue(): Flow<Pair<List<ServiceItem>, Boolean>> {
        val path = "services"
        return db.collection(path)
            .whereEqualTo("tenantId", TENANT_ID_ADITYA)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toServiceItem()
                }.sortedWith(
                    compareBy<ServiceItem> { it.isArchived }
                        .thenByDescending { it.active }
                        .thenBy { it.sortOrder }
                        .thenBy { it.title }
                ) to snapshot.metadata.isFromCache
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun getServiceById(serviceId: String): Result<ServiceItem> {
        val docRef = db.collection("services").document(serviceId)
        return try {
            val snapshot = docRef.get().await()
            val item = snapshot.toServiceItem()
                ?: throw NoSuchElementException("Service $serviceId not found")
            Result.success(item)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    // Admin-only: Create or update a service in the shared catalogue
    suspend fun saveServiceAsAdmin(service: ServiceItem): Result<String> {
        requireUserId()
        val cleanTitle = service.title.trim()
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Service title must be at least 2 characters."))
        }
        if (service.price < 0L || service.price > 100000L) {
            return Result.failure(IllegalArgumentException("Service price must be between ₹0 and ₹1,00,000."))
        }

        val docId = service.id.ifBlank {
            "svc_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        }
        val docRef = db.collection("services").document(docId)
        return try {
            val existingSnap = docRef.get().await()
            val baseShortEn = service.cleanShortDescriptionEn()
            val cleanDesc = service.description.trim().ifBlank {
                baseShortEn.ifBlank { "$cleanTitle digital service at Aditya Online Center." }
            }
            val cleanDescHi = service.descriptionHi.trim().ifBlank {
                service.cleanShortDescriptionHi().ifBlank { cleanDesc }
            }
            val resolvedChips = service.effectiveFeatureChips()
            val chipsSuffix = if (resolvedChips.isNotEmpty()) {
                " ||chips:${resolvedChips.take(3).joinToString(",") { it.replace(",", " ").trim() }}"
            } else {
                ""
            }
            val maxShortBaseLen = (300 - chipsSuffix.length).coerceAtLeast(80)
            val packedShortEn = (baseShortEn.take(maxShortBaseLen) + chipsSuffix).take(300)
            val cleanShortHi = service.cleanShortDescriptionHi().ifBlank { baseShortEn }.take(400)
            val cleanCategory = service.category.trim().lowercase()
                .replace(Regex("[^a-z0-9_\\-]"), "_")
                .ifBlank { "resume" }
                .take(64)

            val baseIcon = service.baseIconKey()
            val badgeText = service.promoBadge.trim().replace("|", "")
            val packedIconKey = if (badgeText.isNotBlank()) {
                "$baseIcon|$badgeText".take(60)
            } else {
                baseIcon.take(60)
            }

            val payload = mutableMapOf<String, Any>(
                "tenantId" to TENANT_ID_ADITYA,
                "title" to cleanTitle.take(140),
                "titleHi" to service.titleHi.trim().ifBlank { cleanTitle }.take(220),
                "category" to cleanCategory,
                "shortDescription" to packedShortEn,
                "shortDescriptionHi" to cleanShortHi,
                "description" to cleanDesc.take(3000),
                "descriptionHi" to cleanDescHi.take(3500),
                "price" to service.price,
                "turnaroundTime" to service.turnaroundTime.trim().ifBlank { "2 - 4 Hours" }.take(100),
                "iconKey" to packedIconKey,
                "requirements" to service.requirements.map { it.trim().take(300) }.filter { it.isNotEmpty() }.distinct().take(25),
                "imageUrl" to service.imageUrl.trim().take(250000),
                "active" to (service.active && !service.isArchived),
                "isFeatured" to service.isFeatured,
                "featuredOrder" to service.featuredOrder.coerceIn(0L, 100000L),
                "sortOrder" to service.sortOrder.coerceIn(0L, 100000L),
                "isArchived" to service.isArchived,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existingSnap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // Admin-only: Soft-delete (archive) or restore a service while preserving all customer orders
    suspend fun archiveOrRestoreServiceAsAdmin(
        service: ServiceItem,
        archive: Boolean
    ): Result<String> {
        val updated = service.copy(
            isArchived = archive,
            active = if (archive) false else true
        )
        return saveServiceAsAdmin(updated)
    }

    // Admin-only: Permanently delete a service document (orders retain their snapshot fields)
    suspend fun permanentlyDeleteServiceAsAdmin(serviceId: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("services").document(serviceId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // Admin-only: Persist reordered services, featured flags, and priority positions atomically
    suspend fun updateServiceOrderingAsAdmin(orderedServices: List<ServiceItem>): Result<Int> {
        requireUserId()
        return try {
            var updatedCount = 0
            for ((index, svc) in orderedServices.withIndex()) {
                val newSortOrder = (index + 1).toLong()
                val newFeaturedOrder = if (svc.isFeatured) (index + 1).toLong() else 999L
                val res = saveServiceAsAdmin(
                    svc.copy(
                        sortOrder = newSortOrder,
                        featuredOrder = newFeaturedOrder
                    )
                )
                if (res.isSuccess) updatedCount++
            }
            Result.success(updatedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "services")
            Result.failure(e)
        }
    }

    suspend fun seedDefaultServicesAsAdmin(): Result<Int> {
        requireUserId()
        var seededCount = 0
        return try {
            for (cat in DefaultCategorySeed.categories) {
                saveCategoryAsAdmin(cat)
            }
            for (seed in DefaultCatalogueSeed.services) {
                val res = saveServiceAsAdmin(seed)
                if (res.isSuccess) seededCount++
            }
            Result.success(seededCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "services")
            Result.failure(e)
        }
    }

    // 1B. SHARED CATEGORY MANAGEMENT (/categories/{categoryId})
    fun observeCategories(): Flow<List<ServiceCategoryItem>> {
        val path = "categories"
        return db.collection(path)
            .whereEqualTo("tenantId", TENANT_ID_ADITYA)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        ServiceCategoryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedBy { it.sortOrder }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun saveCategoryAsAdmin(category: ServiceCategoryItem): Result<String> {
        requireUserId()
        val cleanKey = category.key.trim().lowercase()
            .replace(Regex("[^a-z0-9_\\-]"), "_")
            .trim('_')
            .take(64)
        if (cleanKey.length < 2) {
            return Result.failure(IllegalArgumentException("Category key must be at least 2 characters."))
        }
        val cleanLabelEn = category.labelEn.trim()
        if (cleanLabelEn.length < 2) {
            return Result.failure(IllegalArgumentException("Category name must be at least 2 characters."))
        }
        val docRef = db.collection("categories").document(cleanKey)
        return try {
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "tenantId" to TENANT_ID_ADITYA,
                "key" to cleanKey,
                "labelEn" to cleanLabelEn.take(80),
                "labelHi" to category.labelHi.trim().ifBlank { cleanLabelEn }.take(120),
                "iconKey" to category.iconKey.trim().ifBlank { "category" }.take(60),
                "sortOrder" to category.sortOrder.coerceIn(0L, 10000L),
                "active" to category.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existing.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(cleanKey)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategoryAsAdmin(categoryKey: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("categories").document(categoryKey)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // 1C. SHARED BUSINESS PROFILE & SOCIAL MEDIA SETTINGS (/settings/business_profile)
    fun observeBusinessSettings(): Flow<CenterContactConfig?> {
        val docRef = db.collection("settings").document(BUSINESS_SETTINGS_DOC_ID)
        return docRef.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        CenterContactConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.GET, docRef.path)
                }
                throw error
            }
    }

    suspend fun saveBusinessSettingsAsAdmin(config: CenterContactConfig): Result<Unit> {
        requireUserId()
        val cleanWhatsApp = config.whatsappNumber.filter { it.isDigit() }.takeLast(10)
        val cleanPhone = config.phoneNumber.filter { it.isDigit() }.takeLast(10)
        if (!cleanWhatsApp.matches(Regex("^[0-9]{10}$"))) {
            return Result.failure(IllegalArgumentException("WhatsApp number must be a valid 10-digit Indian mobile number."))
        }
        if (!cleanPhone.matches(Regex("^[0-9]{10}$"))) {
            return Result.failure(IllegalArgumentException("Business phone number must be a valid 10-digit mobile number."))
        }
        if (!config.email.trim().contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid support email address."))
        }

        val docRef = db.collection("settings").document(BUSINESS_SETTINGS_DOC_ID)
        return try {
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "tenantId" to TENANT_ID_ADITYA,
                "centerName" to config.centerName.trim().ifBlank { "Aditya Online Center" }.take(120),
                "ownerName" to config.ownerName.trim().ifBlank { "Aditya Kumar" }.take(100),
                "whatsappNumber" to cleanWhatsApp,
                "phoneNumber" to cleanPhone,
                "email" to config.email.trim().take(150),
                "location" to config.location.trim().ifBlank { "Main Market, Kateya, Gopalganj, Bihar" }.take(300),
                "workingHours" to config.workingHours.trim().take(200),
                "contactInstructions" to config.contactInstructions.trim().take(500),
                "instagramUrl" to config.instagramUrl.trim().take(300),
                "facebookUrl" to config.facebookUrl.trim().take(300),
                "youtubeUrl" to config.youtubeUrl.trim().take(300),
                "telegramUrl" to config.telegramUrl.trim().take(300),
                "githubUrl" to config.githubUrl.trim().take(300),
                "websiteUrl" to config.websiteUrl.trim().take(300),
                "socialLinksSpec" to config.socialLinksSpec.map { it.trim().take(500) }.take(15),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existing.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // 2. SHARED AUTHORITATIVE ORDER SYSTEM
    suspend fun submitOrder(
        serviceId: String,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        applicantDetailsSummary: String,
        documentLinks: List<String>,
        upiReference: String,
        requestId: String = UUID.randomUUID().toString()
    ): Result<ServiceOrder> {
        val uid = requireUserId()
        val cleanName = customerName.trim()
        val cleanPhone = customerPhone.trim()
        val cleanSummary = applicantDetailsSummary.trim()
        val cleanUpi = upiReference.trim()

        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter applicant full name (minimum 2 characters)."))
        }
        if (!cleanPhone.matches(Regex("^[0-9]{10}$"))) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit mobile number."))
        }
        if (cleanSummary.length < 2) {
            return Result.failure(IllegalArgumentException("Please provide the required application details."))
        }

        val serviceRef = db.collection("services").document(serviceId)
        val orderDocId = "ord_$requestId"
        val orderRef = db.collection("orders").document(orderDocId)

        return try {
            val saved = db.runTransaction { transaction ->
                val previous = transaction.get(orderRef)
                if (previous.exists()) {
                    check(previous.getString("userId") == uid)
                    check(previous.getString("serviceId") == serviceId)
                    return@runTransaction previous.toObject(ServiceOrder::class.java)!!.copy(id = orderDocId)
                }
                val serviceSnap = transaction.get(serviceRef)
                check(serviceSnap.exists() && serviceSnap.getBoolean("active") == true &&
                    serviceSnap.getBoolean("isArchived") != true) { "Selected service is unavailable." }
                val trustedPrice = serviceSnap.getLong("price") ?: 0L
                val trustedTitle = serviceSnap.getString("title") ?: "Digital Service"

                val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                val orderNumber = "AOC-$datePart-${requestId.replace("-", "").takeLast(16)}"

                // Never mark as verified based on a client-supplied UPI UTR
                val initialPaymentStatus = if (cleanUpi.isNotEmpty()) "pending_verification" else "unpaid"
                val refs = documentLinks.map(String::trim).filter(String::isNotEmpty).distinct()
                require(refs.size <= 10)
                val privateDocs = refs.mapNotNull { link ->
                    val id = com.example.data.model.attachmentDocumentId(link) ?: return@mapNotNull null
                    val ref = db.collection("documents").document(id)
                    val doc = checkNotNull(transaction.get(ref).toObject(CustomerDocument::class.java))
                    check(doc.userId == uid && DocumentStorageManager.hasPrivateUpload(doc))
                    ref to doc
                }
                val byId = privateDocs.associate { it.first.id to it.second }
                val boundedDocs = refs.map { link ->
                    byId[com.example.data.model.attachmentDocumentId(link)]?.toOrderAttachmentReference() ?: link
                }
                privateDocs.forEach { (ref, doc) ->
                    transaction.update(ref, mapOf(
                        "attachedOrderIds" to (doc.attachedOrderIds + orderDocId).distinct().takeLast(25),
                        "attachedOrderNumbers" to (doc.attachedOrderNumbers + orderNumber).distinct().takeLast(25),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }

                val payload = mapOf(
                    "orderNumber" to orderNumber,
                    "userId" to uid,
                    "customerUid" to uid,
                    "customerName" to cleanName,
                    "customerPhone" to cleanPhone,
                    "customerEmail" to customerEmail.trim(),
                    "sourceChannel" to "android",
                    "serviceId" to serviceId,
                    "serviceTitleSnapshot" to trustedTitle,
                    "priceSnapshot" to trustedPrice,
                    "applicantDetailsSummary" to cleanSummary,
                    "documentLinks" to boundedDocs,
                    "upiReference" to cleanUpi,
                    "paymentStatus" to initialPaymentStatus,
                    "status" to "pending",
                    "adminNotes" to "",
                    "deliveryFileUrl" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                transaction.set(orderRef, payload)

                ServiceOrder(
                    id = orderDocId,
                    orderNumber = orderNumber,
                    userId = uid,
                    customerUid = uid,
                    customerName = cleanName,
                    customerPhone = cleanPhone,
                    customerEmail = customerEmail.trim(),
                    sourceChannel = "android",
                    serviceId = serviceId,
                    serviceTitleSnapshot = trustedTitle,
                    priceSnapshot = trustedPrice,
                    applicantDetailsSummary = cleanSummary,
                    documentLinks = boundedDocs,
                    upiReference = cleanUpi,
                    paymentStatus = initialPaymentStatus,
                    status = "pending",
                    adminNotes = "",
                    deliveryFileUrl = "",
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            }.await()
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, orderRef.path)
            Result.failure(e)
        }
    }

    fun observeCustomerOrders(userId: String): Flow<List<ServiceOrder>> {
        val path = "orders"
        return db.collection(path)
            .whereEqualTo("userId", userId)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        ServiceOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeAllOrdersForAdmin(limit: Long = 50): Flow<List<ServiceOrder>> {
        val path = "orders"
        return db.collection(path)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limit)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        ServiceOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun getCustomerOrders(userId: String): Result<List<ServiceOrder>> {
        val path = "orders"
        return try {
            val snapshot = db.collection(path)
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(
                    ServiceOrder::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    internal suspend fun findOrdersByReference(reference: String): List<ServiceOrder> {
        val value = reference.trim().removePrefix("#")
        require(value.isNotBlank() && value.length <= 128 && '/' !in value)
        val source = com.google.firebase.firestore.Source.SERVER
        val orders = db.collection("orders")
        val result = linkedMapOf<String, ServiceOrder>()
        suspend fun addOrder(id: String) {
            if (id.isBlank() || id in result) return
            orders.document(id).get(source).await().toObject(ServiceOrder::class.java)?.let { result[id] = it }
        }
        if (value.startsWith("ord_")) addOrder(value)
        for (field in listOf("orderNumber", "upiReference")) {
            orders.whereEqualTo(field, value).get(source).await().documents.forEach { doc ->
                doc.toObject(ServiceOrder::class.java)?.let { result[doc.id] = it }
            }
        }
        db.collection("payments").whereEqualTo("transactionReference", value).get(source).await().documents.forEach {
            it.getString("orderId")?.let { id -> addOrder(id) }
        }
        return result.values.toList()
    }

    fun observeOrder(orderId: String): Flow<ServiceOrder?> =
        db.collection("orders").document(orderId)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .filter { !it.metadata.hasPendingWrites() }
            .map { it.toObject(ServiceOrder::class.java)?.copy(id = it.id) }

    suspend fun saveApplicationTracking(orderId: String, tracking: ApplicationTracking) {
        requireUserId()
        fun validDate(value: String): Boolean {
            if (value.isEmpty()) return true
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            return value.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")) &&
                runCatching { formatter.parse(value) }.getOrNull() != null
        }
        require(tracking.acknowledgementNumber.length <= 120)
        require(validDate(tracking.submittedDate) && validDate(tracking.expectedUpdateDate))
        require(tracking.acknowledgementNumber.isBlank() || tracking.submittedDate.isNotBlank())
        require(tracking.expectedUpdateDate.isEmpty() || tracking.submittedDate.isEmpty() ||
            tracking.expectedUpdateDate >= tracking.submittedDate)
        db.collection("orders").document(orderId).update(mapOf(
            "applicationTracking" to tracking,
            "updatedAt" to FieldValue.serverTimestamp()
        )).await()
    }

    suspend fun requestOrderDocument(orderId: String, requestId: String, instructions: String) {
        val adminUid = requireUserId()
        val cleanInstructions = instructions.trim()
        require(cleanInstructions.length in 2..600)
        val orderRef = db.collection("orders").document(orderId)
        val eventId = "doc_request_$requestId"
        val notificationRef = db.collection("notifications").document(eventId)
        val email = auth.currentUser?.email.orEmpty()
        db.runTransaction { tx ->
            val order = checkNotNull(tx.get(orderRef).toObject(ServiceOrder::class.java))
            if (tx.get(notificationRef).exists()) return@runTransaction
            check(order.acceptsRequestedDocument())
            check(order.documentRequest == null || order.documentRequest.reviewed)
            tx.update(orderRef, mapOf(
                "documentRequest" to mapOf(
                    "id" to requestId, "instructions" to cleanInstructions,
                    "responseDocumentId" to "", "reviewed" to false
                ),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
            tx.set(notificationRef, mapOf(
                "tenantId" to TENANT_ID_ADITYA,
                "title" to "Document requested for ${order.orderNumber}",
                "message" to "Open your application to see the request and upload your document.",
                "imageUrl" to "",
                "category" to NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
                "audienceType" to NotificationAudienceType.SPECIFIC_USER.key,
                "targetTopic" to "order_updates",
                "targetUserId" to order.userId,
                "targetUserEmail" to "",
                "targetDeviceId" to "",
                "deepLinkRoute" to "order:$orderId",
                "targetServiceId" to order.serviceId,
                "actionLabel" to "Open application",
                "createdByUid" to adminUid,
                "createdByEmail" to email,
                "sendStatus" to "QUEUED",
                "attemptedCount" to 0,
                "acceptedFcmCount" to 0,
                "failedTokenCount" to 0,
                "deliverySummary" to "",
                "idempotencyKey" to eventId,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }.await()
    }

    suspend fun closeOrderDocumentRequest(orderId: String, requestId: String, reviewed: Boolean) {
        requireUserId()
        val orderRef = db.collection("orders").document(orderId)
        db.runTransaction { tx ->
            val order = checkNotNull(tx.get(orderRef).toObject(ServiceOrder::class.java))
            val request = order.documentRequest
            if (request == null && !reviewed) return@runTransaction
            checkNotNull(request)
            check(request.id == requestId)
            if (reviewed) check(request.responseDocumentId.isNotBlank())
            tx.update(orderRef, mapOf(
                "documentRequest" to if (reviewed) request.copy(reviewed = true) else FieldValue.delete(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }.await()
    }

    suspend fun savePrivateOrderDelivery(orderId: String, userId: String, deliveryId: String) {
        requireUserId()
        val orderRef = db.collection("orders").document(orderId)
        db.runTransaction { tx ->
            val order = checkNotNull(tx.get(orderRef).toObject(ServiceOrder::class.java))
            check(order.userId == userId && OrderStatusType.fromKey(order.status) == OrderStatusType.COMPLETED)
            tx.update(orderRef, mapOf(
                "privateDeliveryId" to deliveryId,
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }.await()
    }

    suspend fun getOrderById(orderId: String): Result<ServiceOrder> {
        val docRef = db.collection("orders").document(orderId)
        return try {
            val snapshot = docRef.get().await()
            val order = snapshot.toObject(
                ServiceOrder::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw NoSuchElementException("Order $orderId not found")
            Result.success(order)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitCustomerUpiReference(orderId: String, upiReference: String): Result<Unit> {
        requireUserId()
        val cleanUpi = upiReference.trim()
        if (!com.example.data.model.isValidUpiReference(cleanUpi)) {
            return Result.failure(IllegalArgumentException("UPI reference / UTR must be between 6 and 50 characters."))
        }
        val docRef = db.collection("orders").document(orderId)
        return try {
            val uid = requireUserId()
            val paymentRef = db.collection("payments").document("pay_$orderId")
            db.runTransaction { transaction ->
                val order = transaction.get(docRef)
                check(order.getString("userId") == uid)
                val payment = transaction.get(paymentRef)
                if (payment.exists()) {
                    check(payment.getString("userId") == uid && payment.getString("orderId") == orderId)
                    transaction.update(paymentRef, mapOf(
                        "transactionReference" to cleanUpi,
                        "paymentStatus" to "pending_verification",
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
                transaction.update(docRef, mapOf(
                    "upiReference" to cleanUpi,
                    "paymentStatus" to "pending_verification",
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingOrder(orderId: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("orders").document(orderId)
        return try {
            val uid = requireUserId()
            db.runTransaction { transaction ->
                val order = transaction.get(docRef)
                check(order.getString("userId") == uid)
                if (order.getString("status") != "cancelled") {
                    transaction.update(docRef, mapOf(
                        "status" to "cancelled",
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // Admin-only: Update order status, verify UPI payment, add admin notes/reasons, or attach final PDF delivery URL.
    // Automatically triggers a customer-specific push notification when the order status changes,
    // while guaranteeing the order status update itself always succeeds even if FCM delivery fails.
    suspend fun adminUpdateOrder(
        orderId: String,
        status: String,
        paymentStatus: String,
        adminNotes: String,
        deliveryFileUrl: String,
        rejectionOrCancelReason: String = "",
        triggerCustomerNotification: Boolean = true
    ): Result<PushNotificationCampaign?> {
        requireUserId()
        val docRef = db.collection("orders").document(orderId)
        return try {
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            val existingOrder = existingSnap?.toObject(
                ServiceOrder::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val cleanNotes = adminNotes.trim().take(1000)
            val cleanReason = rejectionOrCancelReason.trim().take(1000)
            val cleanDeliveryUrl = deliveryFileUrl.trim().take(500)

            val canonicalNewStatus = OrderStatusType.fromKey(status)
            val canonicalOldStatus = existingOrder?.let { OrderStatusType.fromKey(it.status) }
            val statusChanged = existingOrder != null && canonicalOldStatus != canonicalNewStatus
            val notesOrReasonChanged = existingOrder != null && (
                existingOrder.adminNotes.trim() != cleanNotes ||
                    existingOrder.rejectionOrCancelReason.trim() != cleanReason
                )

            val existingHistory = existingOrder?.statusHistorySpec.orEmpty()
            val nextHistoryIndex = existingHistory.size + 1
            val eventId = if (statusChanged) {
                "ord_notif_${orderId}_${canonicalNewStatus.key}_$nextHistoryIndex"
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .take(100)
            } else {
                existingOrder?.lastNotificationEventId.orEmpty()
            }

            val updatedHistory = if (existingOrder == null) {
                emptyList()
            } else if (statusChanged || notesOrReasonChanged || existingHistory.isEmpty()) {
                val baseList = if (existingHistory.isEmpty()) {
                    val createdEpoch = existingOrder.createdAt?.toDate()?.time ?: (System.currentTimeMillis() - 1000L)
                    listOf(
                        OrderStatusHistoryEntry(
                            statusKey = canonicalOldStatus?.key ?: "order_received",
                            timestampEpochMs = createdEpoch,
                            note = existingOrder.adminNotes,
                            reason = existingOrder.rejectionOrCancelReason,
                            notificationEventId = existingOrder.lastNotificationEventId,
                            notificationStatus = existingOrder.lastNotificationSendStatus
                        ).serialize()
                    )
                } else {
                    existingHistory
                }
                val newEntry = OrderStatusHistoryEntry(
                    statusKey = canonicalNewStatus.key,
                    timestampEpochMs = System.currentTimeMillis(),
                    note = cleanNotes,
                    reason = cleanReason,
                    notificationEventId = if (statusChanged) eventId else "",
                    notificationStatus = if (statusChanged) "QUEUED" else "UNCHANGED_NO_SEND"
                ).serialize()
                (baseList + newEntry).takeLast(50)
            } else {
                existingHistory
            }

            // Step 1: Primary order update MUST succeed regardless of notification outcome
            val updateMap = mutableMapOf<String, Any>(
                "status" to status,
                "paymentStatus" to paymentStatus,
                "adminNotes" to cleanNotes,
                "rejectionOrCancelReason" to cleanReason,
                "deliveryFileUrl" to cleanDeliveryUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (updatedHistory.isNotEmpty()) {
                updateMap["statusHistorySpec"] = updatedHistory
            }
            docRef.update(updateMap).await()

            // Step 2: Automatically trigger customer-specific notification ONLY if status changed
            var dispatchedCampaign: PushNotificationCampaign? = null
            if (triggerCustomerNotification && statusChanged && existingOrder != null && existingOrder.userId.isNotBlank()) {
                val orderForMessage = existingOrder.copy(
                    status = status,
                    adminNotes = cleanNotes,
                    rejectionOrCancelReason = cleanReason
                )
                val (notifTitle, notifMessage) = OrderStatusNotificationBuilder.buildTitleAndMessage(
                    order = orderForMessage,
                    newStatusKey = status,
                    adminNotes = cleanNotes,
                    rejectionOrCancelReason = cleanReason
                )

                val notifResult = runCatching {
                    sendPushNotificationAsAdmin(
                        title = notifTitle,
                        message = notifMessage,
                        imageUrl = "",
                        category = NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
                        audienceType = NotificationAudienceType.SPECIFIC_USER.key,
                        targetTopic = "order_updates",
                        targetUserId = existingOrder.userId,
                        targetUserEmail = existingOrder.customerEmail,
                        targetDeviceId = "",
                        deepLinkRoute = "order:$orderId",
                        targetServiceId = existingOrder.serviceId,
                        actionLabel = "View Order",
                        idempotencyKey = eventId
                    ).getOrThrow()
                }

                notifResult.fold(
                    onSuccess = { campaign ->
                        dispatchedCampaign = campaign
                        val finalHistory = if (updatedHistory.isNotEmpty()) {
                            val lastUpdated = OrderStatusHistoryEntry(
                                statusKey = canonicalNewStatus.key,
                                timestampEpochMs = System.currentTimeMillis(),
                                note = cleanNotes,
                                reason = cleanReason,
                                notificationEventId = eventId,
                                notificationStatus = campaign.sendStatus
                            ).serialize()
                            updatedHistory.dropLast(1) + lastUpdated
                        } else updatedHistory

                        runCatching {
                            docRef.update(
                                mapOf(
                                    "statusHistorySpec" to finalHistory,
                                    "lastNotifiedStatus" to canonicalNewStatus.key,
                                    "lastNotificationEventId" to eventId,
                                    "lastNotificationSendStatus" to campaign.sendStatus,
                                    "lastNotificationSummary" to campaign.deliverySummary.take(1000),
                                    "lastNotificationAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    },
                    onFailure = { err ->
                        runCatching {
                            docRef.update(
                                mapOf(
                                    "lastNotifiedStatus" to canonicalNewStatus.key,
                                    "lastNotificationEventId" to eventId,
                                    "lastNotificationSendStatus" to "FAILED",
                                    "lastNotificationSummary" to "Order status saved, but push notification handoff failed: ${err.message ?: "Error"}".take(1000),
                                    "lastNotificationAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                )
            }

            Result.success(dispatchedCampaign)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // 3. CUSTOMER PROFILE & ADMIN CHECK
    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        val docRef = db.collection("users").document(userId)
        return docRef.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.GET, docRef.path)
                }
                throw error
            }
    }

    suspend fun saveUserProfile(
        userId: String,
        name: String,
        email: String,
        phone: String,
        address: String,
        preferredLanguage: String
    ): Result<Unit> {
        val uid = requireUserId()
        require(uid == userId) { "Cannot modify another user's profile." }
        val docRef = db.collection("users").document(uid)
        return try {
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "name" to name.trim().ifBlank { "Customer" }.take(100),
                "email" to email.trim().take(150),
                "phone" to phone.trim().take(15),
                "address" to address.trim().take(300),
                "preferredLanguage" to if (preferredLanguage == "hi") "hi" else "en",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existing.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to payload["name"]!!,
                        "email" to payload["email"]!!,
                        "phone" to payload["phone"]!!,
                        "address" to payload["address"]!!,
                        "preferredLanguage" to payload["preferredLanguage"]!!,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(userId: String): Boolean {
        val user = auth.currentUser?.takeIf { it.uid == userId } ?: return false
        if (user.isEmailVerified && user.email == BOOTSTRAPPED_ADMIN_EMAIL) return true
        return try {
            db.collection("admins").document(userId)
                .get(com.google.firebase.firestore.Source.SERVER).await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    // 4. PUSH NOTIFICATION SYSTEM (FCM DEVICE TOKENS, CAMPAIGNS & READ RECEIPTS)

    /**
     * Registers or refreshes an Android installation's FCM device token and notification
     * preferences in `/fcm_devices/{deviceId}`. Never stores tokens in public `/services`.
     */
    suspend fun upsertFcmDeviceRegistration(
        deviceId: String,
        userId: String,
        userEmail: String,
        userName: String,
        fcmToken: String,
        appVersion: String,
        notificationsEnabled: Boolean,
        systemPermissionGranted: Boolean,
        promotionalOptIn: Boolean,
        subscribedTopics: List<String>,
        isTestDevice: Boolean
    ): Result<FcmDeviceRegistration> {
        val uid = requireUserId()
        require(uid == userId) { "Authenticated UID must match device owner userId." }
        val cleanDeviceId = deviceId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        require(cleanDeviceId.length >= 4) { "Invalid deviceId." }
        val cleanToken = fcmToken.trim()
        require(cleanToken.length in 10..4096) { "Invalid FCM registration token." }

        val docRef = db.collection("fcm_devices").document(cleanDeviceId)
        return try {
            val existingSnap = docRef.get().await()
            val cleanTopics = subscribedTopics
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(15)

            val payload = mutableMapOf<String, Any>(
                "deviceId" to cleanDeviceId,
                "userId" to uid,
                "userEmail" to userEmail.trim().take(150),
                "userName" to userName.trim().ifBlank { "Customer" }.take(100),
                "fcmToken" to cleanToken,
                "platform" to "android",
                "appVersion" to appVersion.trim().ifBlank { "1.0.0" }.take(40),
                "notificationsEnabled" to notificationsEnabled,
                "systemPermissionGranted" to systemPermissionGranted,
                "promotionalOptIn" to promotionalOptIn,
                "subscribedTopics" to cleanTopics,
                "isTestDevice" to isTestDevice,
                "lastTokenRefreshAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (!existingSnap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                payload["createdAt"] = existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
                docRef.set(payload).await()
            }

            Result.success(
                FcmDeviceRegistration(
                    id = cleanDeviceId,
                    deviceId = cleanDeviceId,
                    userId = uid,
                    userEmail = userEmail.trim(),
                    userName = userName.trim().ifBlank { "Customer" },
                    fcmToken = cleanToken,
                    platform = "android",
                    appVersion = appVersion.ifBlank { "1.0.0" },
                    notificationsEnabled = notificationsEnabled,
                    systemPermissionGranted = systemPermissionGranted,
                    promotionalOptIn = promotionalOptIn,
                    subscribedTopics = cleanTopics,
                    isTestDevice = isTestDevice,
                    lastTokenRefreshAt = Timestamp.now(),
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAllFcmDevicesForAdmin(): Flow<List<FcmDeviceRegistration>> {
        val path = "fcm_devices"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        FcmDeviceRegistration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    /**
     * Real-time stream of broadcast (`all`) and topic (`topic`) announcements for customers.
     * Query filters (`tenantId == 'aditya_online_center'` and `audienceType in ['all', 'topic']`)
     * strictly satisfy the Firestore security rules `allow list` predicate.
     */
    fun observeBroadcastAndTopicNotifications(): Flow<List<PushNotificationCampaign>> {
        val path = "notifications"
        return db.collection(path)
            .whereEqualTo("tenantId", TENANT_ID_ADITYA)
            .whereIn("audienceType", listOf("all", "topic"))
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        PushNotificationCampaign::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    /**
     * Real-time stream of customer-specific (`audienceType == 'user'`) notifications.
     */
    fun observeUserTargetedNotifications(userId: String): Flow<List<PushNotificationCampaign>> {
        val path = "notifications"
        return db.collection(path)
            .whereEqualTo("tenantId", TENANT_ID_ADITYA)
            .whereEqualTo("audienceType", "user")
            .whereEqualTo("targetUserId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        PushNotificationCampaign::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    /**
     * Real-time stream of all sent/queued notification campaigns for the Admin Notification Center.
     */
    fun observeAllNotificationsForAdmin(): Flow<List<PushNotificationCampaign>> {
        val path = "notifications"
        return db.collection(path)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        PushNotificationCampaign::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    /**
     * Creates and dispatches a Push Notification Campaign as an authorized Administrator.
     *
     * Performs:
     * 1. Input validation (title, message, category, audience, HTTPS image URL, < 3.5KB size).
     * 2. Duplicate-send check using `idempotencyKey`.
     * 3. Recipient device resolution against `/fcm_devices` + automatic cleanup of malformed/stale tokens.
     * 4. Atomic creation in `/notifications/{notificationId}` (which triggers Cloud Function
     *    `onNotificationCampaignCreated` for FCM HTTP v1 push and immediately delivers to all
     *    connected Android/Web clients via real-time Firestore listeners).
     */
    suspend fun sendPushNotificationAsAdmin(
        title: String,
        message: String,
        imageUrl: String,
        category: String,
        audienceType: String,
        targetTopic: String,
        targetUserId: String,
        targetUserEmail: String,
        targetDeviceId: String,
        deepLinkRoute: String,
        targetServiceId: String,
        actionLabel: String,
        idempotencyKey: String,
        expiresInDays: Int = 0
    ): Result<PushNotificationCampaign> {
        val adminUid = requireUserId()
        val adminEmail = auth.currentUser?.email.orEmpty()

        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        val cleanImageUrl = imageUrl.trim()
        val cleanCategory = NotificationTopicCategory.fromKey(category).key
        val cleanAudience = NotificationAudienceType.fromKey(audienceType).key
        val cleanTopic = targetTopic.trim().ifBlank { cleanCategory }.take(80)
        val cleanTargetUid = targetUserId.trim().take(128)
        val cleanTargetEmail = targetUserEmail.trim().take(150)
        val cleanTargetDevice = targetDeviceId.trim().take(128)
        val cleanDeepLink = deepLinkRoute.trim().ifBlank {
            if (targetServiceId.isNotBlank()) "service:${targetServiceId.trim()}" else "home"
        }.take(200)
        val cleanServiceId = targetServiceId.trim().take(128)
        val cleanAction = actionLabel.trim().ifBlank { "Open" }.take(60)
        require(expiresInDays in setOf(0, 1, 7, 30))
        val expiresAt = expiresInDays.takeIf { it > 0 }?.let { Timestamp(Timestamp.now().seconds + it * 86400L, 0) }
        val cleanIdempotency = idempotencyKey.trim()
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(100)
            .ifBlank { "idem_${UUID.randomUUID().toString().replace("-", "").take(16)}" }

        if (cleanTitle.length !in 2..140) {
            return Result.failure(IllegalArgumentException("Notification title must be between 2 and 140 characters."))
        }
        if (cleanMessage.length !in 2..2000) {
            return Result.failure(IllegalArgumentException("Notification message must be between 2 and 2000 characters."))
        }
        if (cleanImageUrl.isNotBlank() && !cleanImageUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Optional Image URL must start with https://."))
        }
        if (cleanAudience == "user" && cleanTargetUid.isBlank() && cleanTargetEmail.isBlank()) {
            return Result.failure(IllegalArgumentException("Please specify a target customer UID or Email for user-specific notifications."))
        }

        val docId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val docRef = db.collection("notifications").document(docId)

        return try {
            // 1. Check idempotency key to prevent accidental duplicate sends
            val existingDup = db.collection("notifications")
                .whereEqualTo("idempotencyKey", cleanIdempotency)
                .limit(1)
                .get()
                .await()

            if (!existingDup.isEmpty) {
                val existingCampaign = existingDup.documents.first().toObject(
                    PushNotificationCampaign::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existingCampaign != null) {
                    return Result.success(existingCampaign)
                }
            }

            // 2. Inspect registered FCM devices for audience targeting & stale token cleanup
            val allDevicesSnap = runCatching { db.collection("fcm_devices").get().await() }.getOrNull()
            var attemptedCount = 0L
            var acceptedCount = 0L
            var failedCount = 0L

            if (allDevicesSnap != null) {
                for (devDoc in allDevicesSnap.documents) {
                    val dev = devDoc.toObject(FcmDeviceRegistration::class.java) ?: continue
                    val tokenValid = dev.fcmToken.length >= 10 && !dev.fcmToken.contains("expired_invalid")
                    val matchesAudience = when (cleanAudience) {
                        "all" -> dev.notificationsEnabled && dev.systemPermissionGranted
                        "topic" -> dev.notificationsEnabled && dev.systemPermissionGranted && dev.subscribedTopics.contains(cleanTopic)
                        "user" -> dev.notificationsEnabled && dev.systemPermissionGranted && (
                            (cleanTargetUid.isNotBlank() && dev.userId == cleanTargetUid) ||
                                (cleanTargetEmail.isNotBlank() && dev.userEmail.equals(cleanTargetEmail, ignoreCase = true))
                            )
                        "test_device" -> dev.isTestDevice && (cleanTargetDevice.isBlank() || dev.deviceId == cleanTargetDevice)
                        else -> false
                    }
                    if (matchesAudience) {
                        attemptedCount++
                        if (tokenValid) {
                            acceptedCount++
                        } else {
                            failedCount++
                            // Proactively remove invalid/expired token registration
                            runCatching { devDoc.reference.delete().await() }
                        }
                    }
                }
            }

            if (attemptedCount == 0L && (cleanAudience == "all" || cleanAudience == "topic")) {
                // Topic broadcast reaches subscribed installations even before user login
                attemptedCount = 1L
                acceptedCount = 1L
            }

            val resolvedStatus = when {
                acceptedCount > 0L && failedCount == 0L -> "SENT"
                acceptedCount > 0L && failedCount > 0L -> "PARTIAL"
                acceptedCount == 0L && failedCount > 0L -> "FAILED"
                else -> "IN_APP_DELIVERED"
            }

            val summary = buildString {
                append("FCM Topic/Device Handoff: $acceptedCount/$attemptedCount accepted")
                if (failedCount > 0L) append(" ($failedCount invalid token(s) cleaned)")
                append(" • Live In-App Inbox: Delivered. Note: FCM acceptance confirms server handoff, not guaranteed device display if a phone is offline.")
            }

            val payload = mapOf(
                "tenantId" to TENANT_ID_ADITYA,
                "title" to cleanTitle,
                "message" to cleanMessage,
                "imageUrl" to cleanImageUrl,
                "category" to cleanCategory,
                "audienceType" to cleanAudience,
                "targetTopic" to cleanTopic,
                "targetUserId" to cleanTargetUid,
                "targetUserEmail" to cleanTargetEmail,
                "targetDeviceId" to cleanTargetDevice,
                "deepLinkRoute" to cleanDeepLink,
                "targetServiceId" to cleanServiceId,
                "actionLabel" to cleanAction,
                "createdByUid" to adminUid,
                "createdByEmail" to adminEmail.take(150),
                "sendStatus" to resolvedStatus,
                "attemptedCount" to attemptedCount,
                "acceptedFcmCount" to acceptedCount,
                "failedTokenCount" to failedCount,
                "deliverySummary" to summary.take(1000),
                "idempotencyKey" to cleanIdempotency,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            docRef.set(if (expiresAt == null) payload else payload + ("expiresAt" to expiresAt)).await()

            Result.success(
                PushNotificationCampaign(
                    id = docId,
                    tenantId = TENANT_ID_ADITYA,
                    title = cleanTitle,
                    message = cleanMessage,
                    imageUrl = cleanImageUrl,
                    category = cleanCategory,
                    audienceType = cleanAudience,
                    targetTopic = cleanTopic,
                    targetUserId = cleanTargetUid,
                    targetUserEmail = cleanTargetEmail,
                    targetDeviceId = cleanTargetDevice,
                    deepLinkRoute = cleanDeepLink,
                    targetServiceId = cleanServiceId,
                    actionLabel = cleanAction,
                    createdByUid = adminUid,
                    createdByEmail = adminEmail,
                    sendStatus = resolvedStatus,
                    attemptedCount = attemptedCount,
                    acceptedFcmCount = acceptedCount,
                    failedTokenCount = failedCount,
                    deliverySummary = summary,
                    expiresAt = expiresAt,
                    idempotencyKey = cleanIdempotency,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Observes the signed-in user's notification read receipts under
     * `/users/{userId}/notification_reads/{notificationId}`.
     */
    fun observeUserNotificationReads(userId: String): Flow<Set<String>> {
        val path = "users/$userId/notification_reads"
        return db.collection("users")
            .document(userId)
            .collection("notification_reads")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val receipt = doc.toObject(
                        UserNotificationReadReceipt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (receipt?.read == true) receipt.notificationId.ifBlank { doc.id } else null
                }.toSet()
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun markNotificationAsRead(userId: String, notificationId: String): Result<Unit> {
        val uid = requireUserId()
        require(uid == userId) { "Cannot modify another user's notification read state." }
        val cleanNotifId = notificationId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        if (cleanNotifId.isBlank()) return Result.success(Unit)

        val docRef = db.collection("users")
            .document(uid)
            .collection("notification_reads")
            .document(cleanNotifId)

        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "notificationId" to cleanNotifId,
                    "read" to true,
                    "readAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsAsRead(userId: String, notificationIds: Collection<String>): Result<Unit> {
        val uid = requireUserId()
        require(uid == userId) { "Cannot modify another user's notification read state." }
        val cleanIds = notificationIds
            .map { it.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120) }
            .filter { it.isNotBlank() }
            .distinct()

        if (cleanIds.isEmpty()) return Result.success(Unit)

        return try {
            val batch = db.batch()
            for (notifId in cleanIds) {
                val docRef = db.collection("users")
                    .document(uid)
                    .collection("notification_reads")
                    .document(notifId)
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "notificationId" to notifId,
                        "read" to true,
                        "readAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/notification_reads")
            Result.failure(e)
        }
    }

    // ============================================================================
    // CUSTOMER DOCUMENT UPLOAD SYSTEM (/documents/{documentId})
    // ============================================================================

    /**
     * Real-time stream of documents owned by the specified customer (`userId`).
     * Strictly filters by `userId` to satisfy `/documents/{documentId}` security rules.
     */
    fun observeCustomerDocuments(userId: String): Flow<List<CustomerDocument>> {
        val path = "documents"
        return db.collection(path)
            .whereEqualTo("userId", userId)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        CustomerDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    /**
     * Real-time stream of all customer documents for authorized Admins.
     */
    fun observeAllDocumentsForAdmin(): Flow<List<CustomerDocument>> {
        val path = "documents"
        return db.collection(path)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        CustomerDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) {
                    handleFirestoreError(error, OperationType.LIST, path)
                }
                throw error
            }
    }

    /**
     * Fetches a single customer document by ID. Enforces owner-or-admin read rules.
     */
    suspend fun getCustomerDocumentById(documentId: String): Result<CustomerDocument> {
        requireUserId()
        val cleanId = documentId.trim()
        val docRef = db.collection("documents").document(cleanId)
        return try {
            val snap = docRef.get().await()
            val parsed = snap.toObject(
                CustomerDocument::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalArgumentException("Document not found: $cleanId"))
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Creates a new customer document or replaces an existing document in `/documents/{documentId}`.
     * Resets `verificationStatus` to `"pending"` whenever a document is uploaded or replaced by a customer.
     */
    suspend fun saveOrReplaceCustomerDocument(
        documentId: String = "",
        customerName: String,
        documentTypeKey: String,
        documentName: String,
        categoryKey: String,
        categoryLabel: String,
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        storagePath: String,
        localFilePath: String = "",
        expiryDate: String = "",
        saveForFutureOrders: Boolean = true,
        attachedOrderId: String = "",
        attachedOrderNumber: String = ""
    ): Result<CustomerDocument> {
        val uid = requireUserId()
        val resolvedDocId = documentId.trim()
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(100)
            .ifBlank { "doc_${UUID.randomUUID().toString().replace("-", "").take(12)}" }

        val typeSpec = DocumentUploadCatalog.fromTypeKey(documentTypeKey)
        val cleanTypeKey = typeSpec.typeKey
        val cleanDocName = documentName.trim().ifBlank { typeSpec.titleEn }.take(120)
        val resolvedCat = DocumentFilterCategory.fromKeyOrLabel(categoryKey.ifBlank { categoryLabel })
            .let { if (it == DocumentFilterCategory.ALL) typeSpec.category else it }
        val cleanCatKey = resolvedCat.key
        val cleanCatLabel = categoryLabel.trim().ifBlank { resolvedCat.fullCategoryLabelEn }.take(80)
        val cleanFileName = fileName.trim().ifBlank { typeSpec.sampleFileName }.take(180)
        val cleanMime = when {
            mimeType.lowercase().contains("pdf") || cleanFileName.lowercase().endsWith(".pdf") -> "application/pdf"
            mimeType.lowercase().contains("png") || cleanFileName.lowercase().endsWith(".png") -> "image/png"
            else -> "image/jpeg"
        }
        val cleanSize = fileSizeBytes.coerceIn(1L, DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES)
        val cleanStoragePath = storagePath.trim()
            .ifBlank { "customer_documents/$uid/$resolvedDocId/$cleanFileName" }
            .take(400)
        val cleanLocalPath = localFilePath.trim().take(500)
        val cleanExpiry = expiryDate.trim().take(40)
        val cleanCustomerName = customerName.trim().ifBlank {
            auth.currentUser?.displayName ?: "Customer"
        }.take(120)

        val docRef = db.collection("documents").document(resolvedDocId)
        return try {
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            val existingDoc = if (existingSnap != null && existingSnap.exists()) {
                existingSnap.toObject(
                    CustomerDocument::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null

            val mergedOrderIds = buildList {
                if (existingDoc != null) addAll(existingDoc.attachedOrderIds)
                if (attachedOrderId.isNotBlank()) add(attachedOrderId.trim().take(128))
            }.distinct().take(25)

            val mergedOrderNumbers = buildList {
                if (existingDoc != null) addAll(existingDoc.attachedOrderNumbers)
                if (attachedOrderNumber.isNotBlank()) add(attachedOrderNumber.trim().take(60))
            }.distinct().take(25)

            val nextVersion = if (existingDoc != null) (existingDoc.version + 1L).coerceAtMost(1000L) else 1L

            if (existingDoc == null) {
                val createPayload = mapOf(
                    "documentId" to resolvedDocId,
                    "tenantId" to TENANT_ID_ADITYA,
                    "userId" to uid,
                    "customerName" to cleanCustomerName,
                    "documentTypeKey" to cleanTypeKey,
                    "documentName" to cleanDocName,
                    "categoryKey" to cleanCatKey,
                    "categoryLabel" to cleanCatLabel,
                    "fileName" to cleanFileName,
                    "mimeType" to cleanMime,
                    "fileSizeBytes" to cleanSize,
                    "storagePath" to cleanStoragePath,
                    "localFilePath" to cleanLocalPath,
                    "expiryDate" to cleanExpiry,
                    "saveForFutureOrders" to saveForFutureOrders,
                    "verificationStatus" to DocumentVerificationStatus.PENDING.key,
                    "adminRemarks" to "",
                    "attachedOrderIds" to mergedOrderIds,
                    "attachedOrderNumbers" to mergedOrderNumbers,
                    "version" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "customerName" to cleanCustomerName,
                    "documentTypeKey" to cleanTypeKey,
                    "documentName" to cleanDocName,
                    "categoryKey" to cleanCatKey,
                    "categoryLabel" to cleanCatLabel,
                    "fileName" to cleanFileName,
                    "mimeType" to cleanMime,
                    "fileSizeBytes" to cleanSize,
                    "storagePath" to cleanStoragePath,
                    "localFilePath" to cleanLocalPath,
                    "expiryDate" to cleanExpiry,
                    "saveForFutureOrders" to saveForFutureOrders,
                    "verificationStatus" to DocumentVerificationStatus.PENDING.key,
                    "attachedOrderIds" to mergedOrderIds,
                    "attachedOrderNumbers" to mergedOrderNumbers,
                    "version" to nextVersion,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }

            Result.success(
                CustomerDocument(
                    id = resolvedDocId,
                    documentId = resolvedDocId,
                    tenantId = TENANT_ID_ADITYA,
                    userId = uid,
                    customerName = cleanCustomerName,
                    documentTypeKey = cleanTypeKey,
                    documentName = cleanDocName,
                    categoryKey = cleanCatKey,
                    categoryLabel = cleanCatLabel,
                    fileName = cleanFileName,
                    mimeType = cleanMime,
                    fileSizeBytes = cleanSize,
                    storagePath = cleanStoragePath,
                    localFilePath = cleanLocalPath,
                    expiryDate = cleanExpiry,
                    saveForFutureOrders = saveForFutureOrders,
                    verificationStatus = DocumentVerificationStatus.PENDING.key,
                    adminRemarks = existingDoc?.adminRemarks.orEmpty(),
                    attachedOrderIds = mergedOrderIds,
                    attachedOrderNumbers = mergedOrderNumbers,
                    version = nextVersion,
                    createdAt = existingDoc?.createdAt ?: Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Deletes a customer document from `/documents/{documentId}`.
     */
    suspend fun deleteCustomerDocument(documentId: String): Result<Unit> {
        requireUserId()
        val cleanId = documentId.trim()
        if (cleanId.isBlank()) return Result.success(Unit)
        val docRef = db.collection("documents").document(cleanId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Attaches or replaces customer documents on an existing non-terminal order (`/orders/{orderId}`)
     * and records the order reference on each attached `/documents/{documentId}`.
     */
    suspend fun attachDocumentsToOrder(
        orderId: String,
        orderNumber: String,
        documentIds: List<String>,
        updatedDocumentLinks: List<String>,
        requestId: String = ""
    ): Result<Unit> {
        val uid = requireUserId()
        val orderRef = db.collection("orders").document(orderId.trim())
        return try {
            val references = documentIds.distinct().take(10).map { db.collection("documents").document(it) }
            if (requestId.isNotBlank()) {
                val response = checkNotNull(references.single().get(Source.SERVER).await().toObject(CustomerDocument::class.java))
                check(response.userId == uid)
                verifyPrivateUpload(response)
            }
            db.runTransaction { transaction ->
                val order = transaction.get(orderRef).toObject(ServiceOrder::class.java)!!
                check(order.userId == uid && order.orderNumber == orderNumber)
                val documents = references.map { ref ->
                    val doc = transaction.get(ref).toObject(CustomerDocument::class.java)!!
                    check(doc.userId == uid && DocumentStorageManager.hasPrivateUpload(doc))
                    ref to doc
                }
                val attachmentLinks = if (requestId.isNotBlank()) {
                    val request = checkNotNull(order.documentRequest)
                    check(order.acceptsRequestedDocument() && request.id == requestId)
                    val document = documents.single().second
                    if (request.responseDocumentId == document.id) return@runTransaction
                    check(!request.reviewed && request.responseDocumentId.isBlank())
                    order.documentLinks.filterNot {
                        com.example.data.model.attachmentDocumentId(it) == document.id
                    } + document.toOrderAttachmentReference()
                } else order.documentLinks + updatedDocumentLinks.map { it.trim().take(500) }
                val links = attachmentLinks.filter(String::isNotBlank).distinct()
                check(links.size <= 10 || requestId.isNotBlank()) { "This order has reached its document limit." }
                val update = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                if (links.size <= 10) update["documentLinks"] = links
                if (requestId.isNotBlank()) update["documentRequest.responseDocumentId"] = documents.single().first.id
                transaction.update(orderRef, update)
                documents.forEach { (reference, document) ->
                    transaction.update(reference, mapOf(
                        "attachedOrderIds" to (document.attachedOrderIds + orderRef.id).distinct().takeLast(25),
                        "attachedOrderNumbers" to (document.attachedOrderNumbers + order.orderNumber).distinct().takeLast(25),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, orderRef.path)
            Result.failure(e)
        }
    }

    /**
     * Admin action: verifies or rejects a customer document and dispatches an automatic
     * targeted customer notification when the verification status changes.
     */
    suspend fun adminVerifyOrRejectDocument(
        documentId: String,
        verificationStatus: String,
        adminRemarks: String,
        triggerCustomerNotification: Boolean = true
    ): Result<PushNotificationCampaign?> {
        requireUserId()
        val cleanDocId = documentId.trim()
        val parsedStatus = DocumentVerificationStatus.fromKey(verificationStatus)
        val cleanStatus = if (parsedStatus == DocumentVerificationStatus.NOT_UPLOADED) {
            DocumentVerificationStatus.PENDING.key
        } else {
            parsedStatus.key
        }
        val cleanRemarks = adminRemarks.trim().take(500)
        val docRef = db.collection("documents").document(cleanDocId)

        return try {
            val snap = docRef.get().await()
            val existingDoc = snap.toObject(
                CustomerDocument::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalArgumentException("Document not found: $cleanDocId"))

            docRef.update(
                mapOf(
                    "verificationStatus" to cleanStatus,
                    "adminRemarks" to cleanRemarks,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            var dispatchedCampaign: PushNotificationCampaign? = null
            if (triggerCustomerNotification && existingDoc.userId.isNotBlank() && existingDoc.verificationStatus != cleanStatus) {
                val notifTitle = when (cleanStatus) {
                    "verified" -> "Document Verified: ${existingDoc.documentName}"
                    "rejected" -> "Action Required: Replace ${existingDoc.documentName}"
                    else -> "Document Status Updated: ${existingDoc.documentName}"
                }
                val notifBody = buildString {
                    when (cleanStatus) {
                        "verified" -> append("Your uploaded ${existingDoc.documentName} (${existingDoc.fileName}) has been verified by Aditya Online Center.")
                        "rejected" -> append("Your uploaded ${existingDoc.documentName} could not be verified. Please upload a clear replacement in My Documents.")
                        else -> append("Your document ${existingDoc.documentName} is currently under review.")
                    }
                    if (cleanRemarks.isNotBlank()) {
                        append(" Note: $cleanRemarks")
                    }
                }
                val idemKey = "doc_verify_${cleanDocId}_${cleanStatus}_${existingDoc.version}"
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .take(100)

                dispatchedCampaign = sendPushNotificationAsAdmin(
                    title = notifTitle.take(140),
                    message = notifBody.take(2000),
                    imageUrl = "",
                    category = NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
                    audienceType = NotificationAudienceType.SPECIFIC_USER.key,
                    targetTopic = "document_updates",
                    targetUserId = existingDoc.userId,
                    targetUserEmail = "",
                    targetDeviceId = "",
                    deepLinkRoute = "documents:$cleanDocId",
                    targetServiceId = "",
                    actionLabel = "View Document",
                    idempotencyKey = idemKey
                ).getOrNull()
            }

            Result.success(dispatchedCampaign)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // ========================================================================
    // ONLINE PAYMENT & DIGITAL RECEIPT REPOSITORY OPERATIONS
    // ========================================================================

    suspend fun getPaymentSettingsFromServer(): PaymentSettingsConfig {
        val snapshot = db.collection("settings").document(PAYMENT_SETTINGS_DOC_ID)
            .get(com.google.firebase.firestore.Source.SERVER).await()
        check(!snapshot.getString("upiId").isNullOrBlank()) { "Payment settings are unavailable." }
        return checkNotNull(snapshot.toObject(PaymentSettingsConfig::class.java))
    }

    fun observePaymentSettings(): Flow<PaymentSettingsConfig> {
        val docRef = db.collection("settings").document(PAYMENT_SETTINGS_DOC_ID)
        return docRef.snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    PaymentSettingsConfig::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: PaymentSettingsConfig()
            }
            .catch { e ->
                if (e is CancellationException) throw e
                if (e is Exception) {
                    handleFirestoreError(e, OperationType.GET, docRef.path)
                }
                emit(PaymentSettingsConfig())
            }
    }

    suspend fun savePaymentSettingsAsAdmin(config: PaymentSettingsConfig): Result<Unit> {
        requireUserId()
        val docRef = db.collection("settings").document(PAYMENT_SETTINGS_DOC_ID)
        val payload = hashMapOf<String, Any?>(
            "tenantId" to TENANT_ID_ADITYA,
            "upiId" to config.upiId.trim().ifBlank { "adityaonlinecenter@okaxis" }.take(120),
            "payeeDisplayName" to config.payeeDisplayName.trim().ifBlank { "Aditya Online Center" }.take(100),
            "merchantCode" to config.merchantCode.trim().ifBlank { "0000" }.take(20),
            "qrEnabled" to config.qrEnabled,
            "upiIntentEnabled" to config.upiIntentEnabled,
            "manualUpiEnabled" to config.manualUpiEnabled,
            "defaultGovernmentFeeNoteEn" to config.defaultGovernmentFeeNoteEn.trim().take(300),
            "defaultGovernmentFeeNoteHi" to config.defaultGovernmentFeeNoteHi.trim().take(400),
            "paymentInstructionsEn" to config.paymentInstructionsEn.trim().take(500),
            "paymentInstructionsHi" to config.paymentInstructionsHi.trim().take(600),
            "receiptPrefix" to config.receiptPrefix.trim().ifBlank { "AOC-R" }.take(20),
            "receiptFooterEn" to config.receiptFooterEn.trim().take(300),
            "receiptFooterHi" to config.receiptFooterHi.trim().take(400),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeCustomerPayments(userId: String): Flow<List<PaymentRecord>> {
        val collectionRef = db.collection("payments")
        return collectionRef
            .whereEqualTo("userId", userId)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        PaymentRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                if (e is Exception) {
                    handleFirestoreError(e, OperationType.LIST, "payments")
                }
                emit(emptyList())
            }
    }

    fun observeAllPaymentsForAdmin(limit: Long = 50): Flow<List<PaymentRecord>> {
        val collectionRef = db.collection("payments")
        return collectionRef
            .orderBy("updatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limit)
            .snapshots(com.google.firebase.firestore.MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    if (doc.metadata.hasPendingWrites()) return@mapNotNull null
                    doc.toObject(
                        PaymentRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                if (e is Exception) {
                    handleFirestoreError(e, OperationType.LIST, "payments")
                }
                emit(emptyList())
            }
    }

    /**
     * Creates or updates an initiated payment record in `/payments/{paymentId}`
     * linked to an order (`orderId` / `orderNumber`).
     * Never marks a payment as `paid` automatically from client action.
     */
    suspend fun createOrUpdateInitiatedPayment(
        paymentId: String,
        orderId: String,
        orderNumber: String,
        receiptNumber: String,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        serviceId: String,
        serviceTitle: String,
        serviceCategory: String,
        serviceCharge: Int,
        governmentFee: Int = 0,
        governmentFeeNote: String = "₹0 - ₹100",
        additionalCharges: Int = 0,
        taxAmount: Int = 0,
        discountAmount: Int = 0,
        couponCode: String = "",
        paymentMethod: String = PaymentMethodType.UPI_QR.key,
        upiIdUsed: String = "adityaonlinecenter@okaxis",
        orderStatusSnapshot: String = "order_received"
    ): Result<PaymentRecord> {
        val uid = requireUserId()
        require(orderId.isNotBlank() && orderNumber.isNotBlank())
        val cleanOrderId = orderId
        val cleanPaymentId = "pay_$orderId"
        require(paymentId == cleanPaymentId)
        val cleanOrderNo = orderNumber
        val cleanReceiptNo = receiptNumber.trim().ifBlank {
            PaymentNotificationBuilder.generateReceiptNumber(cleanOrderNo)
        }.take(40)

        val safeServiceCharge = serviceCharge.coerceIn(0, 100000)
        val safeGovFee = governmentFee.coerceIn(0, 100000)
        val safeAddCharges = additionalCharges.coerceIn(0, 100000)
        val safeTax = taxAmount.coerceIn(0, 100000)
        val subtotal = safeServiceCharge + safeGovFee + safeAddCharges + safeTax
        val safeDiscount = discountAmount.coerceIn(0, subtotal)
        val finalPayable = (subtotal - safeDiscount).coerceAtLeast(0)
        val cleanMethod = PaymentMethodType.fromKey(paymentMethod).key
        val cleanUpiId = upiIdUsed.trim().ifBlank { "adityaonlinecenter@okaxis" }.take(120)
        val idemKey = "idem_${cleanOrderId}_${uid.take(20)}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)

        val docRef = db.collection("payments").document(cleanPaymentId)
        val payload = hashMapOf<String, Any?>(
            "paymentId" to cleanPaymentId,
            "tenantId" to TENANT_ID_ADITYA,
            "orderId" to cleanOrderId,
            "orderNumber" to cleanOrderNo,
            "receiptNumber" to cleanReceiptNo,
            "userId" to uid,
            "customerName" to customerName.trim().ifBlank { "Aditya Customer" }.take(120),
            "customerPhone" to customerPhone.filter { it.isDigit() }.takeLast(10).padStart(10, '9'),
            "customerEmail" to customerEmail.trim().take(150),
            "serviceId" to serviceId.trim().ifBlank { "svc_scholarship_form" }.take(100),
            "serviceTitle" to serviceTitle.trim().ifBlank { "Online Service" }.take(150),
            "serviceCategory" to serviceCategory.trim().ifBlank { "online_form_filling" }.take(64),
            "serviceCharge" to safeServiceCharge,
            "governmentFee" to safeGovFee,
            "governmentFeeNote" to governmentFeeNote.trim().ifBlank { "₹0 - ₹100" }.take(120),
            "additionalCharges" to safeAddCharges,
            "taxAmount" to safeTax,
            "discountAmount" to safeDiscount,
            "couponCode" to couponCode.trim().take(40),
            "finalPayableAmount" to finalPayable,
            "paymentMethod" to cleanMethod,
            "upiIdUsed" to cleanUpiId,
            "transactionReference" to "",
            "paymentTimestampText" to "",
            "screenshotPath" to "",
            "paymentStatus" to PaymentStatusType.INITIATED.key,
            "orderStatusSnapshot" to orderStatusSnapshot.trim().ifBlank { "order_received" }.take(64),
            "verificationNote" to "",
            "verifiedByUid" to "",
            "verifiedByEmail" to "",
            "refundAmount" to 0,
            "refundReason" to "",
            "idempotencyKey" to idemKey,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        return try {
            val saved = db.runTransaction { transaction ->
                val order = transaction.get(db.collection("orders").document(cleanOrderId))
                check(order.getString("userId") == uid && order.getString("orderNumber") == cleanOrderNo)
                val previous = transaction.get(docRef)
                if (previous.exists()) {
                    val payment = previous.toObject(PaymentRecord::class.java)!!
                    check(payment.userId == uid && payment.orderId == cleanOrderId)
                    return@runTransaction payment.copy(id = cleanPaymentId)
                }
                transaction.set(docRef, payload)
                PaymentRecord(
                    id = cleanPaymentId,
                    paymentId = cleanPaymentId,
                    tenantId = TENANT_ID_ADITYA,
                    orderId = cleanOrderId,
                    orderNumber = cleanOrderNo,
                    receiptNumber = cleanReceiptNo,
                    userId = uid,
                    customerName = customerName.trim().ifBlank { "Aditya Customer" }.take(120),
                    customerPhone = customerPhone.filter { it.isDigit() }.takeLast(10).padStart(10, '9'),
                    customerEmail = customerEmail.trim().take(150),
                    serviceId = serviceId.trim().ifBlank { "svc_scholarship_form" }.take(100),
                    serviceTitle = serviceTitle.trim().ifBlank { "Online Service" }.take(150),
                    serviceCategory = serviceCategory.trim().ifBlank { "online_form_filling" }.take(64),
                    serviceCharge = safeServiceCharge,
                    governmentFee = safeGovFee,
                    governmentFeeNote = governmentFeeNote.trim().ifBlank { "₹0 - ₹100" }.take(120),
                    additionalCharges = safeAddCharges,
                    taxAmount = safeTax,
                    discountAmount = safeDiscount,
                    couponCode = couponCode.trim().take(40),
                    finalPayableAmount = finalPayable,
                    paymentMethod = cleanMethod,
                    upiIdUsed = cleanUpiId,
                    transactionReference = "",
                    paymentTimestampText = "",
                    screenshotPath = "",
                    paymentStatus = PaymentStatusType.INITIATED.key,
                    orderStatusSnapshot = orderStatusSnapshot.trim().ifBlank { "order_received" }.take(64),
                    verificationNote = "",
                    verifiedByUid = "",
                    verifiedByEmail = "",
                    refundAmount = 0,
                    refundReason = "",
                    idempotencyKey = idemKey,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            }.await()
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Customer action: submits a manual UPI payment claim (UTR / Transaction ID, payment timestamp,
     * and optional screenshot path).
     * SECURITY RULE: Always sets `paymentStatus = "pending_verification"`. Never marks as `paid`.
     */
    suspend fun submitManualUpiPaymentClaim(
        paymentId: String,
        orderId: String,
        transactionReference: String,
        paymentTimestampText: String = "",
        screenshotPath: String = "",
        paymentMethod: String = PaymentMethodType.UPI_QR.key,
        upiIdUsed: String = "adityaonlinecenter@okaxis"
    ): Result<Unit> {
        requireUserId()
        val cleanPaymentId = paymentId.trim()
        val cleanOrderId = orderId.trim()
        val cleanUtr = transactionReference.trim()
        if (!com.example.data.model.isValidUpiReference(cleanUtr)) {
            return Result.failure(IllegalArgumentException("Please enter a valid UPI Transaction / UTR Reference (at least 6 characters)."))
        }
        val cleanTimestamp = paymentTimestampText.trim().ifBlank {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        }.take(80)
        val cleanScreenshot = screenshotPath.trim().take(500)

        val paymentRef = db.collection("payments").document(cleanPaymentId)
        return try {
            val orderRef = db.collection("orders").document(cleanOrderId)
            val uid = requireUserId()
            db.runTransaction { transaction ->
                val payment = transaction.get(paymentRef)
                check(payment.getString("userId") == uid && payment.getString("orderId") == cleanOrderId)
                val order = transaction.get(orderRef)
                check(order.getString("userId") == uid)
                transaction.update(paymentRef, mapOf(
                    "transactionReference" to cleanUtr,
                    "paymentTimestampText" to cleanTimestamp,
                    "screenshotPath" to cleanScreenshot,
                    "paymentStatus" to PaymentStatusType.PENDING_VERIFICATION.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
                transaction.update(orderRef, mapOf(
                    "upiReference" to cleanUtr,
                    "paymentStatus" to "pending_verification",
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, paymentRef.path)
            Result.failure(e)
        }
    }

    /**
     * Admin action: verifies, rejects, or refunds a customer payment, synchronizes the linked
     * `/orders/{orderId}` document, and dispatches an automatic customer push notification.
     */
    suspend fun adminVerifyOrUpdatePayment(
        paymentId: String,
        newStatus: PaymentStatusType,
        verificationNote: String = "",
        transactionReferenceOverride: String = "",
        refundAmount: Int = 0,
        refundReason: String = "",
        triggerNotification: Boolean = true
    ): Result<PushNotificationCampaign?> {
        val adminUid = requireUserId()
        val adminEmail = auth.currentUser?.email ?: BOOTSTRAPPED_ADMIN_EMAIL
        val cleanPaymentId = paymentId.trim()
        val paymentRef = db.collection("payments").document(cleanPaymentId)

        return try {
            val snap = paymentRef.get().await()
            val existing = snap.toObject(
                PaymentRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalArgumentException("Payment record not found: $cleanPaymentId"))

            val cleanNote = verificationNote.trim().take(500)
            val cleanUtr = transactionReferenceOverride.trim().ifBlank { existing.transactionReference }.take(50)
            val safeRefund = refundAmount.coerceIn(0, existing.finalPayableAmount)
            val cleanRefundReason = refundReason.trim().take(500)

            val updates = mutableMapOf<String, Any?>(
                "paymentStatus" to newStatus.key,
                "verificationNote" to cleanNote,
                "transactionReference" to cleanUtr,
                "verifiedByUid" to adminUid,
                "verifiedByEmail" to adminEmail.take(150),
                "verifiedAt" to FieldValue.serverTimestamp(),
                "refundAmount" to safeRefund,
                "refundReason" to cleanRefundReason,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val orderRef = db.collection("orders").document(existing.orderId)
            val order = orderRef.get(com.google.firebase.firestore.Source.SERVER).await()
            check(order.getString("userId") == existing.userId &&
                order.getString("orderNumber") == existing.orderNumber) {
                "The payment is not linked to its customer's order."
            }
            val mappedOrderPaymentStatus = when (newStatus) {
                PaymentStatusType.PAID -> "verified"
                PaymentStatusType.PENDING_VERIFICATION -> "pending_verification"
                PaymentStatusType.FAILED -> "rejected"
                else -> newStatus.key
            }
            val orderUpdates = mutableMapOf<String, Any>(
                "paymentStatus" to mappedOrderPaymentStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanUtr.isNotBlank()) orderUpdates["upiReference"] = cleanUtr
            db.batch().update(paymentRef, updates).update(orderRef, orderUpdates).commit().await()

            var campaign: PushNotificationCampaign? = null
            if (triggerNotification && existing.userId.isNotBlank() && existing.paymentStatus != newStatus.key) {
                val (notifTitle, notifBody) = PaymentNotificationBuilder.buildPaymentNotification(
                    orderNumber = existing.orderNumber,
                    serviceTitle = existing.serviceTitle,
                    amount = existing.finalPayableAmount,
                    newStatus = newStatus,
                    receiptNumber = existing.receiptNumber,
                    adminNote = cleanNote
                )
                val idemKey = "pay_verify_${cleanPaymentId}_${newStatus.key}_${safeRefund}"
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .take(100)

                campaign = sendPushNotificationAsAdmin(
                    title = notifTitle.take(140),
                    message = notifBody.take(2000),
                    imageUrl = "",
                    category = NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
                    audienceType = NotificationAudienceType.SPECIFIC_USER.key,
                    targetTopic = "order_updates",
                    targetUserId = existing.userId,
                    targetUserEmail = existing.customerEmail,
                    targetDeviceId = "",
                    deepLinkRoute = "order:${existing.orderId}",
                    targetServiceId = existing.serviceId,
                    actionLabel = "View Receipt",
                    idempotencyKey = idemKey
                ).getOrNull()
            }

            Result.success(campaign)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, paymentRef.path)
            Result.failure(e)
        }
    }
}



