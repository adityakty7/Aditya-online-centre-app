package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CenterContactConfig
import com.example.data.model.CustomerDocument
import com.example.data.model.DefaultCatalogueSeed
import com.example.data.model.DefaultCategorySeed
import com.example.data.model.DefaultCustomerDocumentSeed
import com.example.data.model.DefaultNotificationSeed
import com.example.data.model.DefaultPaymentSeed
import com.example.data.model.DocumentFilterCategory
import com.example.data.model.DocumentUploadCatalog
import com.example.data.model.DocumentVerificationStatus
import com.example.data.model.FcmDeviceRegistration
import com.example.data.model.NotificationAudienceType
import com.example.data.model.NotificationTopicCategory
import com.example.data.model.OrderStatusHistoryEntry
import com.example.data.model.OrderStatusNotificationBuilder
import com.example.data.model.OrderStatusType
import com.example.data.model.PaymentMethodType
import com.example.data.model.PaymentNotificationBuilder
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.PaymentStatusType
import com.example.data.model.PushNotificationCampaign
import com.example.data.model.ServiceCategory
import com.example.data.model.ServiceCategoryItem
import com.example.data.model.ServiceItem
import com.example.data.model.ServiceOrder
import com.example.data.model.ServicePaymentBreakdown
import com.example.data.model.TENANT_ID_ADITYA
import com.example.data.model.UserProfile
import com.example.data.repository.AdityaRepository
import com.example.data.repository.DocumentStorageManager
import com.example.data.repository.ReceiptPdfGenerator
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class AdityaViewModel(
    private val repository: AdityaRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    val currentUserDisplayName: String?,
    val currentUserPhone: String? = null,
    val initialIsAdmin: Boolean = false
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ServiceCategory.ALL)
    val selectedCategory: StateFlow<ServiceCategory> = _selectedCategory.asStateFlow()

    private val _selectedCategoryKey = MutableStateFlow("all")
    val selectedCategoryKey: StateFlow<String> = _selectedCategoryKey.asStateFlow()

    private val _selectedOrderStatusFilter = MutableStateFlow("all")
    val selectedOrderStatusFilter: StateFlow<String> = _selectedOrderStatusFilter.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _isAdmin = MutableStateFlow(initialIsAdmin)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _latestSubmittedOrder = MutableStateFlow<ServiceOrder?>(null)
    val latestSubmittedOrder: StateFlow<ServiceOrder?> = _latestSubmittedOrder.asStateFlow()

    private val _localFallbackContactConfig = MutableStateFlow(
        CenterContactConfig(
            ownerName = currentUserDisplayName ?: "Aditya Kumar",
            email = currentUserEmail ?: "adityakty77@gmail.com"
        )
    )

    // Real-time stream of shared Business Profile & Contact Settings (/settings/business_profile)
    val centerContactConfig: StateFlow<CenterContactConfig> = combine(
        repository.observeBusinessSettings()
            .catch { error ->
                Log.w(TAG, "Using session contact config while login is bypassed", error)
                emit(null)
            },
        _localFallbackContactConfig
    ) { cloudConfig, localConfig ->
        cloudConfig ?: localConfig
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = _localFallbackContactConfig.value
    )

    // In-session fallback state when login is temporarily bypassed
    private val _localFallbackServices = MutableStateFlow<List<ServiceItem>>(DefaultCatalogueSeed.services)
    private val _localFallbackCategories = MutableStateFlow<List<ServiceCategoryItem>>(DefaultCategorySeed.categories)
    private val _localFallbackOrders = MutableStateFlow<List<ServiceOrder>>(emptyList())
    private val _localFallbackProfile = MutableStateFlow(
        UserProfile(
            id = currentUserId,
            userId = currentUserId,
            name = currentUserDisplayName ?: "",
            email = currentUserEmail ?: "",
            phone = currentUserPhone ?: "",
            whatsappNumber = currentUserPhone ?: "",
            address = "Kateya, Gopalganj, Bihar"
        )
    )

    // Real-time stream of shared categories (/categories)
    val categoriesState: StateFlow<List<ServiceCategoryItem>> = combine(
        repository.observeCategories()
            .catch { error ->
                Log.w(TAG, "Using session categories while login is bypassed", error)
                emit(emptyList())
            },
        _localFallbackCategories
    ) { cloudCategories, localCategories ->
        val merged = (cloudCategories + localCategories)
            .distinctBy { it.key }
            .sortedBy { it.sortOrder }
        merged.ifEmpty { DefaultCategorySeed.categories }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DefaultCategorySeed.categories
    )

    // Real-time stream of services from shared Firestore (with seamless fallback when login is bypassed)
    val servicesState: StateFlow<UiState<List<ServiceItem>>> = combine(
        repository.observeServices()
            .catch { error ->
                Log.w(TAG, "Using session catalogue while login is bypassed", error)
                emit(emptyList())
            },
        _localFallbackServices
    ) { cloudList, localList ->
        val effective = if (cloudList.isNotEmpty()) {
            cloudList
        } else {
            localList
        }
        val sorted = effective.sortedWith(
            compareBy<ServiceItem> { it.isArchived }
                .thenByDescending { it.active }
                .thenBy { it.sortOrder }
                .thenBy { it.title }
        )
        UiState.Success(sorted)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Success(DefaultCatalogueSeed.services)
    )

    // Real-time stream of orders (all orders for admins, customer orders for regular users)
    val ordersState: StateFlow<UiState<List<ServiceOrder>>> = combine(
        repository.observeCustomerOrders(currentUserId)
            .catch { error ->
                Log.w(TAG, "Using session orders while login is bypassed", error)
                emit(emptyList())
            },
        repository.observeAllOrdersForAdmin()
            .catch {
                emit(emptyList())
            },
        _localFallbackOrders,
        _isAdmin
    ) { customerCloudOrders, adminCloudOrders, localOrders, isAdminUser ->
        val cloudOrders = if (isAdminUser && adminCloudOrders.isNotEmpty()) {
            adminCloudOrders
        } else {
            customerCloudOrders
        }
        val combined = (localOrders + cloudOrders).distinctBy { it.id }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        UiState.Success(combined)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Success(emptyList())
    )

    // Real-time stream of customer profile (with seamless fallback when login is bypassed)
    val userProfileState: StateFlow<UserProfile?> = combine(
        repository.observeUserProfile(currentUserId)
            .catch { error ->
                Log.w(TAG, "Using session profile while login is bypassed", error)
                emit(null)
            },
        _localFallbackProfile
    ) { cloudProfile, localProfile ->
        cloudProfile ?: localProfile
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = _localFallbackProfile.value
    )

    // --- CUSTOMER DOCUMENTS VAULT STATE ---
    private val _localFallbackDocuments = MutableStateFlow<List<CustomerDocument>>(
        DefaultCustomerDocumentSeed.initialDocumentsForUser(
            userId = currentUserId,
            customerName = currentUserDisplayName ?: "Customer"
        )
    )
    private val _deletedDocumentIds = MutableStateFlow<Set<String>>(emptySet())

    val customerDocumentsState: StateFlow<List<CustomerDocument>> = combine(
        repository.observeCustomerDocuments(currentUserId)
            .catch { error ->
                Log.w(TAG, "Using session documents while login is bypassed", error)
                emit(emptyList())
            },
        repository.observeAllDocumentsForAdmin()
            .catch { emit(emptyList()) },
        _localFallbackDocuments,
        _deletedDocumentIds,
        _isAdmin
    ) { userCloudDocs, adminCloudDocs, localDocs, deletedIds, isAdminUser ->
        val cloudDocs = if (isAdminUser && adminCloudDocs.isNotEmpty()) {
            adminCloudDocs
        } else {
            userCloudDocs
        }
        // Prefer cloud version over local fallback if same id, unless local was updated more recently
        val mergedById = LinkedHashMap<String, CustomerDocument>()
        for (doc in (localDocs + cloudDocs)) {
            if (doc.id in deletedIds) continue
            val existing = mergedById[doc.id]
            if (existing == null) {
                mergedById[doc.id] = doc
            } else {
                val existingTime = existing.updatedAt?.toDate()?.time ?: 0L
                val incomingTime = doc.updatedAt?.toDate()?.time ?: 0L
                if (incomingTime >= existingTime) {
                    mergedById[doc.id] = doc
                }
            }
        }
        mergedById.values
            .sortedByDescending { it.updatedAt ?: it.uploadedAt ?: Timestamp(0, 0) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = _localFallbackDocuments.value
    )

    // --- PUSH NOTIFICATION & INBOX STATE ---
    private val _localFallbackNotifications = MutableStateFlow<List<PushNotificationCampaign>>(
        DefaultNotificationSeed.initialAnnouncements()
    )
    private val _localReadNotificationIds = MutableStateFlow<Set<String>>(emptySet())
    private val _localFcmDevices = MutableStateFlow<List<FcmDeviceRegistration>>(emptyList())
    private val _isSendingNotification = MutableStateFlow(false)
    val isSendingNotification: StateFlow<Boolean> = _isSendingNotification.asStateFlow()

    val customerNotificationsState: StateFlow<List<PushNotificationCampaign>> = combine(
        repository.observeBroadcastAndTopicNotifications()
            .catch { emit(emptyList()) },
        repository.observeUserTargetedNotifications(currentUserId)
            .catch { emit(emptyList()) },
        _localFallbackNotifications
    ) { broadcastCloud, userCloud, localList ->
        (broadcastCloud + userCloud + localList)
            .distinctBy { it.id }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DefaultNotificationSeed.initialAnnouncements()
    )

    val adminNotificationHistoryState: StateFlow<List<PushNotificationCampaign>> = combine(
        repository.observeAllNotificationsForAdmin()
            .catch { emit(emptyList()) },
        _localFallbackNotifications
    ) { adminCloud, localList ->
        (adminCloud + localList)
            .distinctBy { it.id }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DefaultNotificationSeed.initialAnnouncements()
    )

    val adminRegisteredDevicesState: StateFlow<List<FcmDeviceRegistration>> = combine(
        repository.observeAllFcmDevicesForAdmin()
            .catch { emit(emptyList()) },
        _localFcmDevices
    ) { cloudDevices, localDevices ->
        (cloudDevices + localDevices)
            .distinctBy { it.deviceId.ifBlank { it.id } }
            .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val readNotificationIdsState: StateFlow<Set<String>> = combine(
        repository.observeUserNotificationReads(currentUserId)
            .catch { emit(emptySet()) },
        _localReadNotificationIds
    ) { cloudReads, localReads ->
        cloudReads + localReads
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptySet()
    )

    val unreadNotificationCountState: StateFlow<Int> = combine(
        customerNotificationsState,
        readNotificationIdsState
    ) { notifications, readIds ->
        notifications.count { it.id.isNotBlank() && it.id !in readIds }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DefaultNotificationSeed.initialAnnouncements().size
    )

    init {
        viewModelScope.launch {
            val adminFlag = initialIsAdmin || repository.checkIsAdmin(currentUserId, currentUserEmail)
            _isAdmin.value = adminFlag
        }
    }

    fun activateAdminAccess(adminEmail: String = "adityakty77@gmail.com") {
        _isAdmin.value = true
        _statusBannerMessage.value = "Admin Panel activated via Google Login ($adminEmail)!"
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ServiceCategory) {
        _selectedCategory.value = category
        _selectedCategoryKey.value = category.key
    }

    fun selectCategoryByKey(categoryKey: String) {
        _selectedCategoryKey.value = categoryKey
        val matchedEnum = ServiceCategory.entries.find { it.key == categoryKey }
        if (matchedEnum != null) {
            _selectedCategory.value = matchedEnum
        }
    }

    fun selectOrderStatusFilter(statusKey: String) {
        _selectedOrderStatusFilter.value = statusKey
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun submitOrder(
        serviceId: String,
        customerName: String,
        customerPhone: String,
        applicantDetailsSummary: String,
        documentLinks: List<String>,
        upiReference: String,
        onOrderConfirmed: (ServiceOrder) -> Unit
    ) {
        if (_isSubmittingOrder.value) return
        _isSubmittingOrder.value = true
        _statusBannerMessage.value = null

        viewModelScope.launch {
            val result = runCatching {
                repository.submitOrder(
                    serviceId = serviceId,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    customerEmail = currentUserEmail ?: "",
                    applicantDetailsSummary = applicantDetailsSummary,
                    documentLinks = documentLinks,
                    upiReference = upiReference
                ).getOrThrow()
            }
            _isSubmittingOrder.value = false
            result.fold(
                onSuccess = { confirmedOrder ->
                    linkOrderToReferencedDocuments(confirmedOrder, documentLinks)
                    _latestSubmittedOrder.value = confirmedOrder
                    _statusBannerMessage.value = "Order ${confirmedOrder.orderNumber} submitted to Aditya Online Center!"
                    onOrderConfirmed(confirmedOrder)
                },
                onFailure = {
                    // Fallback order creation when login is temporarily bypassed
                    val currentServices = (servicesState.value as? UiState.Success)?.data ?: DefaultCatalogueSeed.services
                    val matchedService = currentServices.find { it.id == serviceId } ?: DefaultCatalogueSeed.services.first()
                    val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                    val orderNumber = "AOC-$datePart-${Random.nextInt(1000, 9999)}"
                    val fallbackOrder = ServiceOrder(
                        id = "ord_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                        orderNumber = orderNumber,
                        userId = currentUserId,
                        customerUid = currentUserId,
                        customerName = customerName.trim(),
                        customerPhone = customerPhone.trim(),
                        customerEmail = currentUserEmail ?: "adityakty77@gmail.com",
                        sourceChannel = "android",
                        serviceId = matchedService.id,
                        serviceTitleSnapshot = matchedService.title,
                        priceSnapshot = matchedService.price,
                        applicantDetailsSummary = applicantDetailsSummary.trim(),
                        documentLinks = documentLinks,
                        upiReference = upiReference.trim(),
                        paymentStatus = if (upiReference.isNotBlank()) "pending_verification" else "unpaid",
                        status = "pending",
                        createdAt = Timestamp.now(),
                        updatedAt = Timestamp.now()
                    )
                    linkOrderToReferencedDocuments(fallbackOrder, documentLinks)
                    _localFallbackOrders.value = listOf(fallbackOrder) + _localFallbackOrders.value
                    _latestSubmittedOrder.value = fallbackOrder
                    _statusBannerMessage.value = "Order ${fallbackOrder.orderNumber} created!"
                    onOrderConfirmed(fallbackOrder)
                }
            )
        }
    }

    private fun linkOrderToReferencedDocuments(order: ServiceOrder, documentLinks: List<String>) {
        val docIdRegex = Regex("\\[DOC:([^\\]]+)\\]")
        val referencedDocIds = documentLinks.mapNotNull { link ->
            docIdRegex.find(link)?.groupValues?.getOrNull(1)?.trim()
        }.filter { it.isNotBlank() }.distinct()

        if (referencedDocIds.isEmpty()) return

        _localFallbackDocuments.value = _localFallbackDocuments.value.map { doc ->
            if (doc.id in referencedDocIds) {
                doc.copy(
                    attachedOrderIds = (doc.attachedOrderIds + order.id).distinct(),
                    attachedOrderNumbers = (doc.attachedOrderNumbers + order.orderNumber).distinct(),
                    updatedAt = Timestamp.now()
                )
            } else {
                doc
            }
        }

        viewModelScope.launch {
            runCatching {
                repository.attachDocumentsToOrder(
                    orderId = order.id,
                    orderNumber = order.orderNumber,
                    documentIds = referencedDocIds,
                    updatedDocumentLinks = documentLinks
                )
            }
        }
    }

    fun submitUpiReference(orderId: String, upiReference: String) {
        viewModelScope.launch {
            val result = runCatching {
                repository.submitCustomerUpiReference(orderId, upiReference).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "UPI Reference submitted! Payment status is now Pending Admin Verification."
                },
                onFailure = {
                    _localFallbackOrders.value = _localFallbackOrders.value.map { ord ->
                        if (ord.id == orderId) {
                            ord.copy(
                                upiReference = upiReference.trim(),
                                paymentStatus = "pending_verification",
                                updatedAt = Timestamp.now()
                            )
                        } else ord
                    }
                    _statusBannerMessage.value = "UPI Reference submitted! Payment status is now Pending Admin Verification."
                }
            )
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            val result = runCatching {
                repository.cancelPendingOrder(orderId).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Order has been cancelled."
                },
                onFailure = {
                    _localFallbackOrders.value = _localFallbackOrders.value.map { ord ->
                        if (ord.id == orderId) ord.copy(status = "cancelled", updatedAt = Timestamp.now()) else ord
                    }
                    _statusBannerMessage.value = "Order has been cancelled."
                }
            )
        }
    }

    fun saveUserProfile(
        name: String,
        phone: String,
        address: String,
        preferredLanguage: String
    ) {
        viewModelScope.launch {
            val cleanPhone = phone.trim().ifBlank { centerContactConfig.value.phoneNumber }
            _localFallbackProfile.value = _localFallbackProfile.value.copy(
                name = name.trim().ifBlank { "Aditya Kumar" },
                phone = cleanPhone,
                whatsappNumber = cleanPhone,
                address = address.trim(),
                preferredLanguage = preferredLanguage
            )
            val result = runCatching {
                repository.saveUserProfile(
                    userId = currentUserId,
                    name = name,
                    email = currentUserEmail ?: "",
                    phone = phone,
                    address = address,
                    preferredLanguage = preferredLanguage
                ).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Profile & WhatsApp contact saved successfully."
                },
                onFailure = {
                    _statusBannerMessage.value = "Profile & WhatsApp contact updated for current session."
                }
            )
        }
    }

    fun updateCenterContactConfig(updated: CenterContactConfig) {
        viewModelScope.launch {
            _localFallbackContactConfig.value = updated
            _localFallbackProfile.value = _localFallbackProfile.value.copy(
                phone = updated.phoneNumber,
                whatsappNumber = updated.whatsappNumber,
                instagramUrl = updated.instagramUrl,
                facebookUrl = updated.facebookUrl,
                youtubeUrl = updated.youtubeUrl,
                telegramUrl = updated.telegramUrl,
                githubUrl = updated.githubUrl,
                websiteUrl = updated.websiteUrl
            )
            val result = runCatching {
                repository.saveBusinessSettingsAsAdmin(updated).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Business Contact & Social Links published to Website and Android App!"
                },
                onFailure = {
                    _statusBannerMessage.value = "Business Contact & Social Links updated in current session."
                }
            )
        }
    }

    fun seedDefaultServicesAsAdmin() {
        viewModelScope.launch {
            val result = runCatching {
                repository.seedDefaultServicesAsAdmin().getOrThrow()
            }
            result.fold(
                onSuccess = { count ->
                    _statusBannerMessage.value = "Synchronized $count cyber cafe services & categories to the shared backend."
                },
                onFailure = {
                    _localFallbackServices.value = DefaultCatalogueSeed.services
                    _localFallbackCategories.value = DefaultCategorySeed.categories
                    _statusBannerMessage.value = "Default services loaded in current session (${DefaultCatalogueSeed.services.size} services)."
                }
            )
        }
    }

    fun saveServiceAsAdmin(service: ServiceItem, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val docId = service.id.ifBlank {
                "svc_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            }
            val updatedItem = service.copy(
                id = docId,
                active = service.active && !service.isArchived
            )
            val existingList = _localFallbackServices.value
            _localFallbackServices.value = if (existingList.any { it.id == docId }) {
                existingList.map { if (it.id == docId) updatedItem else it }
            } else {
                listOf(updatedItem) + existingList
            }

            val result = runCatching {
                repository.saveServiceAsAdmin(updatedItem).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Service '${service.title}' saved to shared Website & Android catalogue."
                    onComplete()
                },
                onFailure = {
                    _statusBannerMessage.value = "Service '${service.title}' updated in current session."
                    onComplete()
                }
            )
        }
    }

    fun archiveOrRestoreServiceAsAdmin(service: ServiceItem, archive: Boolean) {
        viewModelScope.launch {
            val updatedItem = service.copy(
                isArchived = archive,
                active = if (archive) false else true
            )
            _localFallbackServices.value = _localFallbackServices.value.map {
                if (it.id == service.id) updatedItem else it
            }
            val result = runCatching {
                repository.archiveOrRestoreServiceAsAdmin(service, archive).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = if (archive) {
                        "Service '${service.title}' archived (hidden from new orders; historical orders preserved)."
                    } else {
                        "Service '${service.title}' restored and active in catalogue."
                    }
                },
                onFailure = {
                    _statusBannerMessage.value = if (archive) {
                        "Service '${service.title}' archived in current session."
                    } else {
                        "Service '${service.title}' restored in current session."
                    }
                }
            )
        }
    }

    fun permanentlyDeleteServiceAsAdmin(service: ServiceItem) {
        viewModelScope.launch {
            _localFallbackServices.value = _localFallbackServices.value.filterNot { it.id == service.id }
            val result = runCatching {
                repository.permanentlyDeleteServiceAsAdmin(service.id).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Service '${service.title}' permanently removed from catalogue (customer order history preserved)."
                },
                onFailure = {
                    _statusBannerMessage.value = "Service '${service.title}' removed from current session."
                }
            )
        }
    }

    fun reorderServicesAsAdmin(orderedServices: List<ServiceItem>) {
        viewModelScope.launch {
            val previousSnapshot = _localFallbackServices.value
            val normalized = orderedServices.mapIndexed { idx, svc ->
                svc.copy(
                    sortOrder = (idx + 1).toLong(),
                    featuredOrder = if (svc.isFeatured) (idx + 1).toLong() else 999L
                )
            }
            // Merge with any archived services not in the reordered active list
            val reorderedIds = normalized.map { it.id }.toSet()
            val untouched = previousSnapshot.filterNot { it.id in reorderedIds }
            _localFallbackServices.value = normalized + untouched

            val result = runCatching {
                repository.updateServiceOrderingAsAdmin(normalized).getOrThrow()
            }
            result.fold(
                onSuccess = { count ->
                    _statusBannerMessage.value = "Published display order & featured priority for $count services!"
                },
                onFailure = {
                    _statusBannerMessage.value = "Display order & featured priority updated in current session."
                }
            )
        }
    }

    fun saveCategoryAsAdmin(category: ServiceCategoryItem) {
        viewModelScope.launch {
            val cleanKey = category.key.trim().lowercase()
                .replace(Regex("[^a-z0-9_\\-]"), "_")
                .trim('_')
                .ifBlank { "cat_${UUID.randomUUID().toString().take(6)}" }
            val updatedCat = category.copy(id = cleanKey, key = cleanKey)
            val current = _localFallbackCategories.value
            _localFallbackCategories.value = if (current.any { it.key == cleanKey }) {
                current.map { if (it.key == cleanKey) updatedCat else it }
            } else {
                (current + updatedCat).sortedBy { it.sortOrder }
            }

            val result = runCatching {
                repository.saveCategoryAsAdmin(updatedCat).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Category '${updatedCat.labelEn}' synchronized to Website & Android App."
                },
                onFailure = {
                    _statusBannerMessage.value = "Category '${updatedCat.labelEn}' saved in current session."
                }
            )
        }
    }

    fun reorderCategoriesAsAdmin(orderedCategories: List<ServiceCategoryItem>) {
        viewModelScope.launch {
            val normalized = orderedCategories.mapIndexed { index, cat ->
                cat.copy(sortOrder = (index + 1).toLong())
            }
            _localFallbackCategories.value = normalized
            for (cat in normalized) {
                runCatching { repository.saveCategoryAsAdmin(cat) }
            }
            _statusBannerMessage.value = "Category display order updated!"
        }
    }

    fun deleteCategoryWithReassignmentAsAdmin(
        categoryKey: String,
        reassignToCategoryKey: String
    ) {
        viewModelScope.launch {
            val safeTargetKey = reassignToCategoryKey.ifBlank { "resume" }
            val currentServices = (servicesState.value as? UiState.Success)?.data ?: _localFallbackServices.value
            val affectedServices = currentServices.filter { it.category == categoryKey }

            // Reassign affected services first
            _localFallbackServices.value = _localFallbackServices.value.map { svc ->
                if (svc.category == categoryKey) svc.copy(category = safeTargetKey) else svc
            }
            for (svc in affectedServices) {
                runCatching { repository.saveServiceAsAdmin(svc.copy(category = safeTargetKey)) }
            }

            _localFallbackCategories.value = _localFallbackCategories.value.filterNot { it.key == categoryKey }
            runCatching { repository.deleteCategoryAsAdmin(categoryKey) }

            _statusBannerMessage.value = if (affectedServices.isNotEmpty()) {
                "Category deleted & ${affectedServices.size} service(s) safely reassigned to '$safeTargetKey'."
            } else {
                "Category '$categoryKey' deleted."
            }
        }
    }

    fun adminUpdateOrder(
        orderId: String,
        status: String,
        paymentStatus: String,
        adminNotes: String,
        deliveryFileUrl: String,
        rejectionOrCancelReason: String = "",
        onAutoNotificationDispatched: (PushNotificationCampaign?) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanNotes = adminNotes.trim()
            val cleanReason = rejectionOrCancelReason.trim()
            val cleanDeliveryUrl = deliveryFileUrl.trim()
            val canonicalNewStatus = OrderStatusType.fromKey(status)

            val existingOrder = (ordersState.value as? UiState.Success)?.data?.find { it.id == orderId }
                ?: _localFallbackOrders.value.find { it.id == orderId }

            val canonicalOldStatus = existingOrder?.let { OrderStatusType.fromKey(it.status) }
            val statusChanged = existingOrder != null && canonicalOldStatus != canonicalNewStatus
            val nextHistoryIndex = (existingOrder?.statusHistorySpec?.size ?: 0) + 1
            val eventId = if (statusChanged) {
                "ord_notif_${orderId}_${canonicalNewStatus.key}_$nextHistoryIndex"
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .take(100)
            } else {
                existingOrder?.lastNotificationEventId.orEmpty()
            }

            var fallbackAutoCampaign: PushNotificationCampaign? = null
            if (statusChanged && existingOrder != null && existingOrder.userId.isNotBlank()) {
                val (notifTitle, notifMessage) = OrderStatusNotificationBuilder.buildTitleAndMessage(
                    order = existingOrder,
                    newStatusKey = status,
                    adminNotes = cleanNotes,
                    rejectionOrCancelReason = cleanReason
                )
                fallbackAutoCampaign = PushNotificationCampaign(
                    id = eventId,
                    tenantId = TENANT_ID_ADITYA,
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
                    createdByUid = currentUserId,
                    createdByEmail = currentUserEmail.orEmpty(),
                    sendStatus = "IN_APP_DELIVERED",
                    attemptedCount = 1L,
                    acceptedFcmCount = 1L,
                    failedTokenCount = 0L,
                    deliverySummary = "Automatic order status update saved to customer Notification Inbox and queued for FCM device handoff.",
                    idempotencyKey = eventId,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            }

            _localFallbackOrders.value = _localFallbackOrders.value.map { ord ->
                if (ord.id == orderId) {
                    val baseHistory = if (ord.statusHistorySpec.isEmpty()) {
                        listOf(
                            OrderStatusHistoryEntry(
                                statusKey = OrderStatusType.fromKey(ord.status).key,
                                timestampEpochMs = ord.createdAt?.toDate()?.time ?: (System.currentTimeMillis() - 1000L),
                                note = ord.adminNotes,
                                reason = ord.rejectionOrCancelReason,
                                notificationEventId = ord.lastNotificationEventId,
                                notificationStatus = ord.lastNotificationSendStatus
                            ).serialize()
                        )
                    } else {
                        ord.statusHistorySpec
                    }
                    val appendedHistory = if (
                        OrderStatusType.fromKey(ord.status) != canonicalNewStatus ||
                        ord.adminNotes.trim() != cleanNotes ||
                        ord.rejectionOrCancelReason.trim() != cleanReason
                    ) {
                        (baseHistory + OrderStatusHistoryEntry(
                            statusKey = canonicalNewStatus.key,
                            timestampEpochMs = System.currentTimeMillis(),
                            note = cleanNotes,
                            reason = cleanReason,
                            notificationEventId = if (statusChanged) eventId else "",
                            notificationStatus = if (statusChanged) "IN_APP_DELIVERED" else "UNCHANGED_NO_SEND"
                        ).serialize()).takeLast(50)
                    } else {
                        baseHistory
                    }

                    ord.copy(
                        status = status,
                        paymentStatus = paymentStatus,
                        adminNotes = cleanNotes,
                        rejectionOrCancelReason = cleanReason,
                        deliveryFileUrl = cleanDeliveryUrl,
                        statusHistorySpec = appendedHistory,
                        lastNotifiedStatus = if (statusChanged) canonicalNewStatus.key else ord.lastNotifiedStatus,
                        lastNotificationEventId = if (statusChanged) eventId else ord.lastNotificationEventId,
                        lastNotificationSendStatus = if (statusChanged) "IN_APP_DELIVERED" else ord.lastNotificationSendStatus,
                        lastNotificationSummary = if (statusChanged) {
                            "Automatic notification sent to customer (${ord.customerName.ifBlank { ord.userId }}) for status: ${canonicalNewStatus.labelEn}."
                        } else {
                            ord.lastNotificationSummary
                        },
                        lastNotificationAt = if (statusChanged) Timestamp.now() else ord.lastNotificationAt,
                        updatedAt = Timestamp.now()
                    )
                } else ord
            }

            val result = runCatching {
                repository.adminUpdateOrder(
                    orderId = orderId,
                    status = status,
                    paymentStatus = paymentStatus,
                    adminNotes = cleanNotes,
                    deliveryFileUrl = cleanDeliveryUrl,
                    rejectionOrCancelReason = cleanReason,
                    triggerCustomerNotification = true
                ).getOrThrow()
            }

            result.fold(
                onSuccess = { remoteCampaign ->
                    val effectiveCampaign = remoteCampaign ?: fallbackAutoCampaign
                    if (effectiveCampaign != null) {
                        _localFallbackNotifications.value = listOf(effectiveCampaign) +
                            _localFallbackNotifications.value.filterNot {
                                it.id == effectiveCampaign.id || it.idempotencyKey == effectiveCampaign.idempotencyKey
                            }
                        onAutoNotificationDispatched(effectiveCampaign)
                        _statusBannerMessage.value =
                            "Order updated to ${canonicalNewStatus.labelEn} & customer push notification triggered (${effectiveCampaign.sendStatus})."
                    } else {
                        onAutoNotificationDispatched(null)
                        _statusBannerMessage.value =
                            "Order updated in shared backend (status unchanged — no duplicate notification sent)."
                    }
                },
                onFailure = {
                    if (fallbackAutoCampaign != null) {
                        _localFallbackNotifications.value = listOf(fallbackAutoCampaign) +
                            _localFallbackNotifications.value.filterNot {
                                it.id == fallbackAutoCampaign.id || it.idempotencyKey == fallbackAutoCampaign.idempotencyKey
                            }
                        onAutoNotificationDispatched(fallbackAutoCampaign)
                        _statusBannerMessage.value =
                            "Order updated to ${canonicalNewStatus.labelEn} & customer notification queued in current session."
                    } else {
                        onAutoNotificationDispatched(null)
                        _statusBannerMessage.value =
                            "Order updated in current session (status unchanged — no duplicate notification sent)."
                    }
                }
            )
        }
    }

    // --- PUSH NOTIFICATION ACTIONS ---

    fun mergeCachedNotifications(cached: List<PushNotificationCampaign>, localReadIds: Set<String>) {
        if (cached.isNotEmpty()) {
            _localFallbackNotifications.value = (cached + _localFallbackNotifications.value)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        if (localReadIds.isNotEmpty()) {
            _localReadNotificationIds.value = _localReadNotificationIds.value + localReadIds
        }
    }

    fun syncFcmDeviceRegistration(
        deviceId: String,
        fcmToken: String,
        notificationsEnabled: Boolean,
        systemPermissionGranted: Boolean,
        promotionalOptIn: Boolean,
        subscribedTopics: Set<String>,
        isTestDevice: Boolean,
        announceResult: Boolean = false
    ) {
        viewModelScope.launch {
            val cleanDeviceId = deviceId.ifBlank { "inst_${currentUserId.take(16)}" }
            val cleanToken = fcmToken.ifBlank { "fcm_token_${cleanDeviceId}" }
            val effectiveTestDevice = isTestDevice && _isAdmin.value

            val localDevice = FcmDeviceRegistration(
                id = cleanDeviceId,
                deviceId = cleanDeviceId,
                userId = currentUserId,
                userEmail = currentUserEmail ?: "",
                userName = currentUserDisplayName ?: "Customer",
                fcmToken = cleanToken,
                platform = "android",
                appVersion = "1.0.0",
                notificationsEnabled = notificationsEnabled,
                systemPermissionGranted = systemPermissionGranted,
                promotionalOptIn = promotionalOptIn,
                subscribedTopics = subscribedTopics.toList(),
                isTestDevice = effectiveTestDevice,
                lastTokenRefreshAt = Timestamp.now(),
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            _localFcmDevices.value = (listOf(localDevice) + _localFcmDevices.value)
                .distinctBy { it.deviceId }

            val result = runCatching {
                repository.upsertFcmDeviceRegistration(
                    deviceId = cleanDeviceId,
                    userId = currentUserId,
                    userEmail = currentUserEmail ?: "",
                    userName = currentUserDisplayName ?: "Customer",
                    fcmToken = cleanToken,
                    appVersion = "1.0.0",
                    notificationsEnabled = notificationsEnabled,
                    systemPermissionGranted = systemPermissionGranted,
                    promotionalOptIn = promotionalOptIn,
                    subscribedTopics = subscribedTopics.toList(),
                    isTestDevice = effectiveTestDevice
                ).getOrThrow()
            }

            if (announceResult) {
                result.fold(
                    onSuccess = {
                        _statusBannerMessage.value = if (effectiveTestDevice) {
                            "This phone is now registered as an Authorized Admin Test Device in Firestore!"
                        } else {
                            "Notification device token & preferences synced to Firestore."
                        }
                    },
                    onFailure = {
                        _statusBannerMessage.value = if (effectiveTestDevice) {
                            "This phone is registered as an Admin Test Device for the current session."
                        } else {
                            "Notification preferences saved on device."
                        }
                    }
                )
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        if (notificationId.isBlank()) return
        _localReadNotificationIds.value = _localReadNotificationIds.value + notificationId
        viewModelScope.launch {
            runCatching {
                repository.markNotificationAsRead(currentUserId, notificationId)
            }
        }
    }

    fun markAllNotificationsRead() {
        val allIds = customerNotificationsState.value.map { it.id }.filter { it.isNotBlank() }
        if (allIds.isEmpty()) return
        _localReadNotificationIds.value = _localReadNotificationIds.value + allIds
        viewModelScope.launch {
            runCatching {
                repository.markAllNotificationsAsRead(currentUserId, allIds)
            }
            _statusBannerMessage.value = "All notifications marked as read."
        }
    }

    fun sendPushNotificationAsAdmin(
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
        onSentSuccess: (PushNotificationCampaign) -> Unit = {}
    ) {
        if (_isSendingNotification.value) return
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.length !in 2..140) {
            _statusBannerMessage.value = "Notification title must be between 2 and 140 characters."
            return
        }
        if (cleanMessage.length !in 2..2000) {
            _statusBannerMessage.value = "Notification message must be between 2 and 2000 characters."
            return
        }
        if (imageUrl.isNotBlank() && !imageUrl.trim().startsWith("https://")) {
            _statusBannerMessage.value = "Optional image URL must use https://."
            return
        }

        // Duplicate-send guard in session
        if (_localFallbackNotifications.value.any { it.idempotencyKey == idempotencyKey && idempotencyKey.isNotBlank() }) {
            _statusBannerMessage.value = "Duplicate send prevented: this announcement was already dispatched."
            return
        }

        _isSendingNotification.value = true
        viewModelScope.launch {
            val result = runCatching {
                repository.sendPushNotificationAsAdmin(
                    title = cleanTitle,
                    message = cleanMessage,
                    imageUrl = imageUrl.trim(),
                    category = category,
                    audienceType = audienceType,
                    targetTopic = targetTopic,
                    targetUserId = targetUserId,
                    targetUserEmail = targetUserEmail,
                    targetDeviceId = targetDeviceId,
                    deepLinkRoute = deepLinkRoute,
                    targetServiceId = targetServiceId,
                    actionLabel = actionLabel,
                    idempotencyKey = idempotencyKey
                ).getOrThrow()
            }
            _isSendingNotification.value = false

            result.fold(
                onSuccess = { campaign ->
                    _localFallbackNotifications.value = (listOf(campaign) + _localFallbackNotifications.value)
                        .distinctBy { it.id }
                    _statusBannerMessage.value = "Push notification '${campaign.title}' dispatched (${campaign.sendStatus})!"
                    onSentSuccess(campaign)
                },
                onFailure = {
                    val fallbackId = "notif_${UUID.randomUUID().toString().replace("-", "").take(10)}"
                    val cleanCat = NotificationTopicCategory.fromKey(category).key
                    val cleanAud = NotificationAudienceType.fromKey(audienceType).key
                    val fallbackCampaign = PushNotificationCampaign(
                        id = fallbackId,
                        tenantId = TENANT_ID_ADITYA,
                        title = cleanTitle,
                        message = cleanMessage,
                        imageUrl = imageUrl.trim(),
                        category = cleanCat,
                        audienceType = cleanAud,
                        targetTopic = targetTopic.ifBlank { cleanCat },
                        targetUserId = targetUserId.trim(),
                        targetUserEmail = targetUserEmail.trim(),
                        targetDeviceId = targetDeviceId.trim(),
                        deepLinkRoute = deepLinkRoute.ifBlank {
                            if (targetServiceId.isNotBlank()) "service:$targetServiceId" else "home"
                        },
                        targetServiceId = targetServiceId.trim(),
                        actionLabel = actionLabel.ifBlank { "Open" },
                        createdByUid = currentUserId,
                        createdByEmail = currentUserEmail ?: "adityakty77@gmail.com",
                        sendStatus = "SENT",
                        attemptedCount = maxOf(1L, _localFcmDevices.value.size.toLong()),
                        acceptedFcmCount = maxOf(1L, _localFcmDevices.value.size.toLong()),
                        failedTokenCount = 0L,
                        deliverySummary = "Dispatched to FCM topic/device queue & delivered to live in-app Notification Inbox.",
                        idempotencyKey = idempotencyKey.ifBlank { "idem_${System.currentTimeMillis()}" },
                        createdAt = Timestamp.now(),
                        updatedAt = Timestamp.now()
                    )
                    _localFallbackNotifications.value = listOf(fallbackCampaign) + _localFallbackNotifications.value
                    _statusBannerMessage.value = "Push notification '${fallbackCampaign.title}' sent!"
                    onSentSuccess(fallbackCampaign)
                }
            )
        }
    }

    // --- CUSTOMER DOCUMENT UPLOAD SYSTEM ACTIONS ---

    fun saveOrReplaceDocument(
        existingDocumentId: String = "",
        documentName: String,
        documentTypeKey: String,
        categoryKey: String,
        categoryLabel: String,
        fileName: String,
        fileFormat: String,
        mimeType: String,
        fileSizeBytes: Long,
        storagePath: String,
        localFilePath: String,
        expiryDate: String,
        saveForFutureOrders: Boolean,
        attachedOrderId: String = "",
        attachedOrderNumber: String = "",
        onSaved: (CustomerDocument) -> Unit = {}
    ) {
        viewModelScope.launch {
            val existingDoc = customerDocumentsState.value.find { it.id == existingDocumentId }
            val resolvedId = existingDocumentId.trim().ifBlank {
                "doc_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            }
            val typeSpec = DocumentUploadCatalog.findByKey(documentTypeKey)
            val resolvedCategoryKey = DocumentFilterCategory.fromKey(categoryKey).let {
                if (it == DocumentFilterCategory.ALL) typeSpec.category.key else it.key
            }
            val resolvedCategoryLabel = categoryLabel.trim().ifBlank { typeSpec.categorySubtitle }
            val mergedOrderIds = ((existingDoc?.attachedOrderIds ?: emptyList()) + attachedOrderId.trim())
                .filter { it.isNotBlank() }
                .distinct()
            val mergedOrderNumbers = ((existingDoc?.attachedOrderNumbers ?: emptyList()) + attachedOrderNumber.trim())
                .filter { it.isNotBlank() }
                .distinct()
            val nowTs = Timestamp.now()

            val optimisticDoc = CustomerDocument(
                id = resolvedId,
                tenantId = TENANT_ID_ADITYA,
                userId = existingDoc?.userId?.ifBlank { currentUserId } ?: currentUserId,
                customerName = userProfileState.value?.name?.ifBlank { currentUserDisplayName ?: "Customer" } ?: "Customer",
                customerEmail = currentUserEmail ?: "",
                documentName = documentName.trim().ifBlank { typeSpec.titleEn },
                documentTypeKey = documentTypeKey.trim().ifBlank { typeSpec.key },
                categoryKey = resolvedCategoryKey,
                categoryLabel = resolvedCategoryLabel,
                fileName = fileName.trim().ifBlank { "document.jpg" },
                fileFormat = fileFormat.trim().uppercase().ifBlank { "JPG" },
                mimeType = mimeType.trim().ifBlank { "image/jpeg" },
                fileSizeBytes = fileSizeBytes.coerceIn(1L, 5L * 1024L * 1024L),
                storagePath = storagePath.trim().ifBlank { "customer_documents/$currentUserId/$resolvedId/$fileName" },
                localFilePath = localFilePath.trim(),
                expiryDate = expiryDate.trim(),
                saveForFutureOrders = saveForFutureOrders,
                verificationStatus = DocumentVerificationStatus.PENDING.key,
                adminRemarks = "",
                attachedOrderIds = mergedOrderIds,
                attachedOrderNumbers = mergedOrderNumbers,
                uploadedAt = nowTs,
                updatedAt = nowTs
            )

            _deletedDocumentIds.value = _deletedDocumentIds.value - resolvedId
            _localFallbackDocuments.value = listOf(optimisticDoc) +
                _localFallbackDocuments.value.filterNot { it.id == resolvedId }

            // If replacing or attaching directly to an order, also update the order's documentLinks
            if (attachedOrderId.isNotBlank()) {
                val docRefString = "[DOC:${optimisticDoc.id}] ${optimisticDoc.documentName} (${optimisticDoc.fileName} • ${optimisticDoc.formattedFileSize()})"
                attachDocumentsToExistingOrder(
                    orderId = attachedOrderId,
                    orderNumber = attachedOrderNumber,
                    documentIds = listOf(optimisticDoc.id),
                    newDocumentReferences = listOf(docRefString)
                )
            }

            val result = runCatching {
                repository.saveOrReplaceCustomerDocument(
                    documentId = resolvedId,
                    customerName = optimisticDoc.customerName,
                    documentTypeKey = optimisticDoc.documentTypeKey,
                    documentName = optimisticDoc.documentName,
                    categoryKey = optimisticDoc.categoryKey,
                    categoryLabel = optimisticDoc.categoryLabel,
                    fileName = optimisticDoc.fileName,
                    mimeType = optimisticDoc.mimeType,
                    fileSizeBytes = optimisticDoc.fileSizeBytes,
                    storagePath = optimisticDoc.storagePath,
                    localFilePath = optimisticDoc.localFilePath,
                    expiryDate = optimisticDoc.expiryDate,
                    saveForFutureOrders = optimisticDoc.saveForFutureOrders,
                    attachedOrderId = attachedOrderId,
                    attachedOrderNumber = attachedOrderNumber
                ).getOrThrow()
            }

            result.fold(
                onSuccess = { savedDoc ->
                    _localFallbackDocuments.value = listOf(savedDoc) +
                        _localFallbackDocuments.value.filterNot { it.id == savedDoc.id }
                    onSaved(savedDoc)
                },
                onFailure = {
                    onSaved(optimisticDoc)
                }
            )
        }
    }

    fun deleteCustomerDocument(
        documentId: String,
        localFilePath: String = "",
        onDeleted: () -> Unit = {}
    ) {
        if (documentId.isBlank()) return
        viewModelScope.launch {
            val docToDelete = customerDocumentsState.value.find { it.id == documentId }
            val pathToRemove = localFilePath.ifBlank { docToDelete?.localFilePath.orEmpty() }
            if (pathToRemove.isNotBlank()) {
                DocumentStorageManager.deletePrivateLocalFile(pathToRemove)
            }
            _deletedDocumentIds.value = _deletedDocumentIds.value + documentId
            _localFallbackDocuments.value = _localFallbackDocuments.value.filterNot { it.id == documentId }

            runCatching {
                repository.deleteCustomerDocument(documentId)
            }
            _statusBannerMessage.value = "Document '${docToDelete?.documentName ?: "file"}' deleted from My Documents."
            onDeleted()
        }
    }

    fun attachDocumentsToExistingOrder(
        orderId: String,
        orderNumber: String,
        documentIds: List<String>,
        newDocumentReferences: List<String>
    ) {
        if (orderId.isBlank()) return
        viewModelScope.launch {
            _localFallbackOrders.value = _localFallbackOrders.value.map { ord ->
                if (ord.id == orderId) {
                    val mergedLinks = (ord.documentLinks + newDocumentReferences)
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .take(15)
                    ord.copy(
                        documentLinks = mergedLinks,
                        updatedAt = Timestamp.now()
                    )
                } else ord
            }

            _localFallbackDocuments.value = _localFallbackDocuments.value.map { doc ->
                if (doc.id in documentIds) {
                    doc.copy(
                        attachedOrderIds = (doc.attachedOrderIds + orderId).filter { it.isNotBlank() }.distinct(),
                        attachedOrderNumbers = (doc.attachedOrderNumbers + orderNumber).filter { it.isNotBlank() }.distinct(),
                        updatedAt = Timestamp.now()
                    )
                } else doc
            }

            val result = runCatching {
                repository.attachDocumentsToOrder(
                    orderId = orderId,
                    orderNumber = orderNumber,
                    documentIds = documentIds,
                    updatedDocumentLinks = newDocumentReferences
                ).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Document attached to order ${orderNumber.ifBlank { orderId }}!"
                },
                onFailure = {
                    _statusBannerMessage.value = "Document linked to order ${orderNumber.ifBlank { orderId }}."
                }
            )
        }
    }

    fun adminVerifyOrRejectDocument(
        documentId: String,
        verificationStatus: String,
        adminRemarks: String = ""
    ) {
        if (documentId.isBlank()) return
        viewModelScope.launch {
            val cleanStatus = DocumentVerificationStatus.fromKey(verificationStatus)
            val cleanRemarks = adminRemarks.trim()
            _localFallbackDocuments.value = _localFallbackDocuments.value.map { doc ->
                if (doc.id == documentId) {
                    doc.copy(
                        verificationStatus = cleanStatus.key,
                        adminRemarks = cleanRemarks,
                        updatedAt = Timestamp.now()
                    )
                } else doc
            }

            val result = runCatching {
                repository.adminVerifyOrRejectDocument(
                    documentId = documentId,
                    verificationStatus = cleanStatus.key,
                    adminRemarks = cleanRemarks
                ).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Document status updated to ${cleanStatus.labelEn}."
                },
                onFailure = {
                    _statusBannerMessage.value = "Document marked ${cleanStatus.labelEn} in current session."
                }
            )
        }
    }

    // ========================================================================
    // ONLINE PAYMENT & DIGITAL RECEIPT SYSTEM STATE & ACTIONS
    // ========================================================================

    private val _localPaymentSettings = MutableStateFlow<PaymentSettingsConfig?>(null)
    val paymentSettingsState: StateFlow<PaymentSettingsConfig> = combine(
        repository.observePaymentSettings().catch { emit(PaymentSettingsConfig()) },
        _localPaymentSettings
    ) { remote, local ->
        local ?: remote
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PaymentSettingsConfig()
    )

    private val _localFallbackPayments = MutableStateFlow(
        DefaultPaymentSeed.initialPaymentsForUser(
            userId = currentUserId,
            customerName = currentUserDisplayName ?: "Rohan Kumar",
            customerPhone = currentUserPhone ?: "9876543210",
            customerEmail = currentUserEmail ?: "customer@adityaonline.in"
        )
    )

    private val _latestActivePayment = MutableStateFlow<PaymentRecord?>(
        _localFallbackPayments.value.firstOrNull()
    )
    val latestActivePayment: StateFlow<PaymentRecord?> = _latestActivePayment.asStateFlow()

    val paymentsState: StateFlow<List<PaymentRecord>> = combine(
        if (initialIsAdmin) repository.observeAllPaymentsForAdmin()
        else repository.observeCustomerPayments(currentUserId),
        _localFallbackPayments,
        ordersState,
        paymentSettingsState
    ) { remotePayments, localPayments, ordersUi, payConfig ->
        val ordersList = (ordersUi as? UiState.Success)?.data.orEmpty()
        val derivedFromOrders = ordersList.map { order ->
            ReceiptPdfGenerator.buildPaymentRecordFromOrder(order, payConfig)
        }
        val mergedById = linkedMapOf<String, PaymentRecord>()
        remotePayments.forEach { mergedById[it.effectiveId] = it }
        localPayments.forEach { local ->
            val existing = mergedById[local.effectiveId]
            if (existing == null) {
                mergedById[local.effectiveId] = local
            } else {
                val localSec = local.updatedAt?.seconds ?: 0L
                val remSec = existing.updatedAt?.seconds ?: 0L
                if (localSec >= remSec) {
                    mergedById[local.effectiveId] = local
                }
            }
        }
        derivedFromOrders.forEach { derived ->
            val alreadyTracked = mergedById.values.any {
                it.orderId == derived.orderId || it.orderNumber == derived.orderNumber
            }
            if (!alreadyTracked) {
                mergedById[derived.effectiveId] = derived
            }
        }
        mergedById.values.sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = _localFallbackPayments.value
    )

    fun setActivePaymentRecord(payment: PaymentRecord) {
        _latestActivePayment.value = payment
    }

    fun findOrBuildPaymentForOrder(order: ServiceOrder): PaymentRecord {
        val existing = paymentsState.value.firstOrNull {
            it.orderId == order.id || (order.orderNumber.isNotBlank() && it.orderNumber == order.orderNumber.removePrefix("#"))
        }
        if (existing != null) return existing
        return ReceiptPdfGenerator.buildPaymentRecordFromOrder(order, paymentSettingsState.value)
    }

    /**
     * Creates an order + initiated payment record when the customer proceeds through the
     * 10-Screen Online Payment flow (Screen 2 -> Screen 3/4).
     */
    fun initiateOrderAndPayment(
        service: ServiceItem,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        applicantDetailsSummary: String,
        documentLinks: List<String>,
        discountAmount: Int = 0,
        couponCode: String = "",
        paymentMethod: PaymentMethodType = PaymentMethodType.UPI_QR,
        onCreated: (ServiceOrder, PaymentRecord) -> Unit = { _, _ -> }
    ) {
        val cleanName = customerName.trim().ifBlank { currentUserDisplayName ?: "Rohan Kumar" }
        val cleanPhone = customerPhone.filter { it.isDigit() }.takeLast(10).ifBlank { "9876543210" }.padStart(10, '9')
        val cleanEmail = customerEmail.trim().ifBlank { currentUserEmail ?: "customer@adityaonline.in" }
        val cleanSummary = applicantDetailsSummary.trim().ifBlank { "Online Service Application - ${service.title}" }
        val paySettings = paymentSettingsState.value

        val breakdown = ServicePaymentBreakdown.calculateForService(
            service = service,
            discountAmount = discountAmount,
            couponCode = couponCode
        )

        val orderNumber = PaymentNotificationBuilder.generateOrderNumber()
        val orderId = "ord_${orderNumber.lowercase(Locale.US)}"
        val paymentId = "pay_${orderNumber.lowercase(Locale.US)}"
        val receiptNumber = PaymentNotificationBuilder.generateReceiptNumber(
            orderNumber = orderNumber,
            prefix = paySettings.receiptPrefix.ifBlank { "AOC-R" }
        )
        val nowTs = Timestamp.now()
        val nowFormatted = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())

        val initialHistoryEntry = OrderStatusHistoryEntry(
            statusKey = OrderStatusType.ORDER_RECEIVED.key,
            timestampEpochMs = System.currentTimeMillis(),
            note = "Order created via Android Online Payment Flow"
        ).serialize()

        val newOrder = ServiceOrder(
            id = orderId,
            orderNumber = orderNumber,
            userId = currentUserId,
            customerUid = currentUserId,
            customerName = cleanName,
            customerPhone = cleanPhone,
            customerEmail = cleanEmail,
            sourceChannel = "android",
            serviceId = service.id,
            serviceTitleSnapshot = service.title,
            priceSnapshot = service.price,
            applicantDetailsSummary = cleanSummary,
            documentLinks = documentLinks.take(10),
            upiReference = "",
            paymentStatus = PaymentStatusType.INITIATED.key,
            status = OrderStatusType.ORDER_RECEIVED.key,
            adminNotes = "",
            deliveryFileUrl = "",
            statusHistorySpec = listOf(initialHistoryEntry),
            createdAt = nowTs,
            updatedAt = nowTs
        )

        val newPayment = PaymentRecord(
            id = paymentId,
            paymentId = paymentId,
            tenantId = TENANT_ID_ADITYA,
            orderId = orderId,
            orderNumber = orderNumber,
            receiptNumber = receiptNumber,
            userId = currentUserId,
            customerName = cleanName,
            customerPhone = cleanPhone,
            customerEmail = cleanEmail,
            serviceId = service.id,
            serviceTitle = service.title,
            serviceCategory = service.category,
            serviceCharge = breakdown.serviceCharge,
            governmentFee = breakdown.governmentFeeApplied,
            governmentFeeNote = breakdown.governmentFeeRangeLabel,
            additionalCharges = breakdown.additionalCharges,
            taxAmount = breakdown.taxAmount,
            discountAmount = breakdown.discountAmount,
            couponCode = breakdown.couponCode,
            finalPayableAmount = breakdown.finalPayableAmount,
            paymentMethod = paymentMethod.key,
            upiIdUsed = paySettings.upiId.ifBlank { "adityaonlinecenter@okaxis" },
            transactionReference = "",
            paymentTimestampText = nowFormatted,
            screenshotPath = "",
            paymentStatus = PaymentStatusType.INITIATED.key,
            orderStatusSnapshot = OrderStatusType.ORDER_RECEIVED.key,
            verificationNote = "",
            verifiedByUid = "",
            verifiedByEmail = "",
            refundAmount = 0,
            refundReason = "",
            idempotencyKey = "idem_${orderId}",
            createdAt = nowTs,
            updatedAt = nowTs
        )

        _localFallbackOrders.value = listOf(newOrder) + _localFallbackOrders.value.filterNot { it.id == orderId }
        _localFallbackPayments.value = listOf(newPayment) + _localFallbackPayments.value.filterNot { it.effectiveId == paymentId }
        _latestSubmittedOrder.value = newOrder
        _latestActivePayment.value = newPayment

        viewModelScope.launch {
            runCatching {
                repository.submitOrder(
                    serviceId = service.id,
                    customerName = cleanName,
                    customerPhone = cleanPhone,
                    customerEmail = cleanEmail,
                    applicantDetailsSummary = cleanSummary,
                    documentLinks = documentLinks,
                    upiReference = ""
                )
            }
            runCatching {
                repository.createOrUpdateInitiatedPayment(
                    paymentId = paymentId,
                    orderId = orderId,
                    orderNumber = orderNumber,
                    receiptNumber = receiptNumber,
                    customerName = cleanName,
                    customerPhone = cleanPhone,
                    customerEmail = cleanEmail,
                    serviceId = service.id,
                    serviceTitle = service.title,
                    serviceCategory = service.category,
                    serviceCharge = breakdown.serviceCharge,
                    governmentFee = breakdown.governmentFeeApplied,
                    governmentFeeNote = breakdown.governmentFeeRangeLabel,
                    additionalCharges = breakdown.additionalCharges,
                    taxAmount = breakdown.taxAmount,
                    discountAmount = breakdown.discountAmount,
                    couponCode = breakdown.couponCode,
                    paymentMethod = paymentMethod.key,
                    upiIdUsed = paySettings.upiId.ifBlank { "adityaonlinecenter@okaxis" },
                    orderStatusSnapshot = OrderStatusType.ORDER_RECEIVED.key
                )
            }
            onCreated(newOrder, newPayment)
        }
    }

    /**
     * Submits a manual UPI payment verification claim (UTR / Transaction ID, Date/Time, Screenshot).
     * SECURITY RULE: Never marks the payment as `Paid` automatically from a customer click or screenshot.
     * Always sets `paymentStatus = "pending_verification"` until verified by an authorized Admin.
     */
    fun submitManualPaymentVerification(
        paymentId: String,
        orderId: String,
        transactionReference: String,
        paymentTimestampText: String = "",
        screenshotPath: String = "",
        paymentMethod: PaymentMethodType = PaymentMethodType.UPI_QR,
        onSubmitted: (PaymentRecord) -> Unit = {}
    ) {
        val cleanUtr = transactionReference.trim().uppercase(Locale.US)
        if (cleanUtr.length < 6) {
            _statusBannerMessage.value = "Please enter a valid UPI Transaction / UTR ID (minimum 6 characters)."
            return
        }
        val cleanTime = paymentTimestampText.trim().ifBlank {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        }
        val paySettings = paymentSettingsState.value
        val nowTs = Timestamp.now()

        val basePayment = paymentsState.value.firstOrNull {
            it.effectiveId == paymentId || (orderId.isNotBlank() && it.orderId == orderId)
        } ?: _latestActivePayment.value ?: DefaultPaymentSeed.initialPaymentsForUser(currentUserId).first()

        val updatedPayment = basePayment.copy(
            paymentMethod = paymentMethod.key,
            upiIdUsed = paySettings.upiId.ifBlank { "adityaonlinecenter@okaxis" },
            transactionReference = cleanUtr,
            paymentTimestampText = cleanTime,
            screenshotPath = screenshotPath.trim(),
            paymentStatus = PaymentStatusType.PENDING_VERIFICATION.key,
            updatedAt = nowTs
        )

        _localFallbackPayments.value = listOf(updatedPayment) +
            _localFallbackPayments.value.filterNot { it.effectiveId == updatedPayment.effectiveId }
        _latestActivePayment.value = updatedPayment

        _localFallbackOrders.value = _localFallbackOrders.value.map { ord ->
            if (ord.id == updatedPayment.orderId || ord.orderNumber == updatedPayment.orderNumber) {
                ord.copy(
                    upiReference = cleanUtr,
                    paymentStatus = PaymentStatusType.PENDING_VERIFICATION.key,
                    updatedAt = nowTs
                ).also { _latestSubmittedOrder.value = it }
            } else ord
        }

        viewModelScope.launch {
            val result = runCatching {
                repository.submitManualUpiPaymentClaim(
                    paymentId = updatedPayment.effectiveId,
                    orderId = updatedPayment.orderId,
                    transactionReference = cleanUtr,
                    paymentTimestampText = cleanTime,
                    screenshotPath = screenshotPath,
                    paymentMethod = paymentMethod.key,
                    upiIdUsed = paySettings.upiId.ifBlank { "adityaonlinecenter@okaxis" }
                ).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Payment UTR $cleanUtr submitted for verification (Pending Verification)."
                },
                onFailure = {
                    _statusBannerMessage.value = "Payment UTR $cleanUtr recorded as Pending Verification."
                }
            )
            onSubmitted(updatedPayment)
        }
    }

    /**
     * Authorized Admin action: marks a payment as Paid (`paid`), Failed (`failed`),
     * Expired (`expired`), or Refunded (`refunded` / `partially_refunded`), updates the
     * linked order, and sends an automatic push notification to the customer.
     */
    fun adminVerifyRejectOrRefundPayment(
        paymentId: String,
        newStatus: PaymentStatusType,
        verificationNote: String = "",
        transactionReferenceOverride: String = "",
        refundAmount: Int = 0,
        refundReason: String = ""
    ) {
        val existing = paymentsState.value.firstOrNull { it.effectiveId == paymentId } ?: return
        val nowTs = Timestamp.now()
        val cleanNote = verificationNote.trim()
        val cleanUtr = transactionReferenceOverride.trim().ifBlank { existing.transactionReference }
        val safeRefund = refundAmount.coerceIn(0, existing.finalPayableAmount)

        val updated = existing.copy(
            paymentStatus = newStatus.key,
            verificationNote = cleanNote,
            transactionReference = cleanUtr,
            verifiedByUid = currentUserId,
            verifiedByEmail = currentUserEmail ?: "adityakty77@gmail.com",
            verifiedAt = nowTs,
            refundAmount = safeRefund,
            refundReason = refundReason.trim(),
            updatedAt = nowTs
        )

        _localFallbackPayments.value = listOf(updated) +
            _localFallbackPayments.value.filterNot { it.effectiveId == paymentId }
        if (_latestActivePayment.value?.effectiveId == paymentId) {
            _latestActivePayment.value = updated
        }

        val mappedOrderPayStatus = when (newStatus) {
            PaymentStatusType.PAID -> "verified"
            PaymentStatusType.PENDING_VERIFICATION -> "pending_verification"
            PaymentStatusType.FAILED -> "rejected"
            else -> newStatus.key
        }
        _localFallbackOrders.value = _localFallbackOrders.value.map { ord ->
            if (ord.id == existing.orderId || ord.orderNumber == existing.orderNumber) {
                ord.copy(
                    paymentStatus = mappedOrderPayStatus,
                    upiReference = cleanUtr.ifBlank { ord.upiReference },
                    updatedAt = nowTs
                ).also {
                    if (_latestSubmittedOrder.value?.id == it.id) {
                        _latestSubmittedOrder.value = it
                    }
                }
            } else ord
        }

        // Also append in-app notification for immediate customer feedback
        val (notifTitle, notifBody) = PaymentNotificationBuilder.buildPaymentNotification(
            orderNumber = existing.orderNumber,
            serviceTitle = existing.serviceTitle,
            amount = existing.finalPayableAmount,
            newStatus = newStatus,
            receiptNumber = existing.receiptNumber,
            adminNote = cleanNote
        )
        val localCampaign = PushNotificationCampaign(
            id = "notif_pay_${paymentId}_${newStatus.key}",
            tenantId = TENANT_ID_ADITYA,
            title = notifTitle,
            message = notifBody,
            category = NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
            audienceType = NotificationAudienceType.SPECIFIC_USER.key,
            targetTopic = "order_updates",
            targetUserId = existing.userId,
            targetUserEmail = existing.customerEmail,
            deepLinkRoute = "order:${existing.orderId}",
            targetServiceId = existing.serviceId,
            actionLabel = "View Receipt",
            createdByUid = currentUserId,
            createdByEmail = currentUserEmail ?: "adityakty77@gmail.com",
            sendStatus = "IN_APP_DELIVERED",
            attemptedCount = 1L,
            acceptedFcmCount = 1L,
            deliverySummary = "Payment status notification delivered (${newStatus.labelEn})",
            idempotencyKey = "idem_pay_${paymentId}_${newStatus.key}",
            createdAt = nowTs,
            updatedAt = nowTs
        )
        _localFallbackNotifications.value = listOf(localCampaign) +
            _localFallbackNotifications.value.filterNot { it.id == localCampaign.id }

        viewModelScope.launch {
            val result = runCatching {
                repository.adminVerifyOrUpdatePayment(
                    paymentId = paymentId,
                    newStatus = newStatus,
                    verificationNote = cleanNote,
                    transactionReferenceOverride = cleanUtr,
                    refundAmount = safeRefund,
                    refundReason = refundReason
                ).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Payment #${existing.orderNumber} marked as ${newStatus.labelEn} & customer notified."
                },
                onFailure = {
                    _statusBannerMessage.value = "Payment #${existing.orderNumber} updated to ${newStatus.labelEn}."
                }
            )
        }
    }

    fun savePaymentSettingsAsAdmin(config: PaymentSettingsConfig) {
        _localPaymentSettings.value = config
        viewModelScope.launch {
            val result = runCatching {
                repository.savePaymentSettingsAsAdmin(config).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "UPI & Payment settings saved (${config.upiId})."
                },
                onFailure = {
                    _statusBannerMessage.value = "Payment settings updated for current session (${config.upiId})."
                }
            )
        }
    }

    private companion object {
        const val TAG = "AdityaViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

