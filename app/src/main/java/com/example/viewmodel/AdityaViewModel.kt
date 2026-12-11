package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CenterContactConfig
import com.example.data.model.CustomerDocument
import com.example.data.model.DefaultCatalogueSeed
import com.example.data.model.DefaultCategorySeed
import com.example.data.model.DocumentFilterCategory
import com.example.data.model.DocumentUploadCatalog
import com.example.data.model.DocumentVerificationStatus
import com.example.data.model.FcmDeviceRegistration
import com.example.data.model.NotificationAudienceType
import com.example.data.model.NotificationTopicCategory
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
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
    data class Success<T>(val data: T, val cached: Boolean = false, val guestPreview: Boolean = false, val checkedAt: Long? = null) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class AdityaViewModel(
    private val repository: AdityaRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    val currentUserDisplayName: String?,
    val currentUserPhone: String? = null,
    private val cataloguePreferences: android.content.SharedPreferences? = null,
    private val noBackupDirectory: java.io.File? = null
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

    private val _isAdmin = MutableStateFlow(false)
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
    private val _localFallbackCategories = MutableStateFlow<List<ServiceCategoryItem>>(DefaultCategorySeed.categories)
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

    private val catalogueAttempt = MutableStateFlow(0)
    private var lastCatalogueCheck = cataloguePreferences?.getLong(currentUserId, 0L)?.takeIf { it > 0 }
    fun retryCatalogue() { catalogueAttempt.value++ }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val servicesState: StateFlow<UiState<List<ServiceItem>>> = catalogueAttempt.flatMapLatest {
        if (currentUserId == "customer_session") {
            flowOf(UiState.Success(DefaultCatalogueSeed.services, guestPreview = true))
        } else repository.observeCatalogue().map<Pair<List<ServiceItem>, Boolean>, UiState<List<ServiceItem>>> { (items, cached) ->
            if (!cached) {
                lastCatalogueCheck = System.currentTimeMillis().also { cataloguePreferences?.edit()?.putLong(currentUserId, it)?.apply() }
            }
            UiState.Success(items, cached = cached, checkedAt = lastCatalogueCheck)
        }.catch { emit(UiState.Error("Could not refresh the catalogue.")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminWindow = MutableStateFlow(50L)
    suspend fun searchAdminOrders(reference: String): List<ServiceOrder> {
        check(_isAdmin.value && repository.isCurrentUser(currentUserId))
        return kotlinx.coroutines.withTimeout(15_000) { repository.findOrdersByReference(reference) }
    }
    fun loadOlderRecords() { adminWindow.value += 50 }
    private val adminScreenOpen = MutableStateFlow(false)
    fun setAdminScreenOpen(open: Boolean) { adminScreenOpen.value = open }
    private val adminAccess = combine(_isAdmin, adminScreenOpen) { admin, open -> admin && open }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val ordersState: StateFlow<UiState<List<ServiceOrder>>> = combine(adminAccess, adminWindow) { admin, limit ->
        admin to limit
    }.flatMapLatest { (admin, limit) ->
        val orders = when {
            admin -> repository.observeAllOrdersForAdmin(limit)
            currentUserId == "customer_session" -> flowOf(emptyList())
            else -> repository.observeCustomerOrders(currentUserId)
        }
        orders.map<List<ServiceOrder>, UiState<List<ServiceOrder>>> { UiState.Success(it) }
            .catch { emit(UiState.Error("Could not load orders.")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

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
    private val _localFallbackDocuments = MutableStateFlow<List<CustomerDocument>>(emptyList())
    private val _deletedDocumentIds = MutableStateFlow<Set<String>>(emptySet())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customerDocumentsState: StateFlow<List<CustomerDocument>> = combine(
        adminAccess.flatMapLatest { admin ->
            val docs = if (admin) repository.observeAllDocumentsForAdmin() else repository.observeCustomerDocuments(currentUserId)
            docs.catch { emit(emptyList()) }
        },
        _localFallbackDocuments,
        _deletedDocumentIds
    ) { cloudDocs, localDocs, deletedIds ->
        // Prefer cloud version over local fallback if same id, unless local was updated more recently
        val mergedById = LinkedHashMap<String, CustomerDocument>()
        for (doc in (localDocs + cloudDocs.filter(DocumentStorageManager::hasPrivateUpload))) {
            if (doc.id in deletedIds) continue
            val existing = mergedById[doc.id]
            if (existing == null) {
                mergedById[doc.id] = doc
            } else {
                val existingTime = existing.updatedAt?.toDate()?.time ?: 0L
                val incomingTime = doc.updatedAt?.toDate()?.time ?: 0L
                if (incomingTime >= existingTime) {
                    mergedById[doc.id] = doc.copy(localFilePath = existing.localFilePath)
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
        emptyList()
    )
    private val _localReadNotificationIds = MutableStateFlow<Set<String>>(emptySet())
    private val _localFcmDevices = MutableStateFlow<List<FcmDeviceRegistration>>(emptyList())
    private val _isSendingNotification = MutableStateFlow(false)
    val isSendingNotification: StateFlow<Boolean> = _isSendingNotification.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customerNotificationsState: StateFlow<List<PushNotificationCampaign>> = combine(
        repository.observeBroadcastAndTopicNotifications()
            .catch { emit(emptyList()) },
        repository.observeUserTargetedNotifications(currentUserId)
            .catch { emit(emptyList()) },
        _localFallbackNotifications
    ) { broadcastCloud, userCloud, localList ->
        (broadcastCloud + userCloud + localList.filter {
            it.audienceType in listOf("all", "topic") || (it.targetUserId == currentUserId && it.audienceType == "user")
        })
            .distinctBy { it.id }
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.flatMapLatest { campaigns ->
        kotlinx.coroutines.flow.flow {
            while (true) {
                val now = System.currentTimeMillis()
                val current = campaigns.filter { (it.expiresAt?.toDate()?.time ?: Long.MAX_VALUE) > now }
                emit(current)
                val next = current.mapNotNull { it.expiresAt?.toDate()?.time }.minOrNull() ?: break
                kotlinx.coroutines.delay((next - now).coerceAtLeast(1))
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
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
        initialValue = emptyList()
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
        initialValue = 0
    )

    init {
        viewModelScope.launch {
            val adminFlag = repository.checkIsAdmin(currentUserId)
            _isAdmin.value = adminFlag
        }
        viewModelScope.launch {
            val local = noBackupDirectory ?: return@launch
            if (!repository.isCurrentUser(currentUserId)) return@launch
            val saved = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                DocumentStorageManager.readLocalDocumentRecords(local, currentUserId)
            }
            _localFallbackDocuments.value = (_localFallbackDocuments.value + saved).distinctBy { it.id }
        }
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
        _selectedCategory.value = ServiceCategory.fromKey(categoryKey)
    }

    fun selectOrderStatusFilter(statusKey: String) {
        _selectedOrderStatusFilter.value = statusKey
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }

    private var retryAction: (() -> Unit)? = null
    private val _canRetry = MutableStateFlow(false)
    val canRetry = _canRetry.asStateFlow()

    fun retryCustomerAction() {
        retryAction?.invoke()
    }

    private fun runCustomerAction(
        retry: () -> Unit,
        failureMessage: () -> String = { "अभी भेजा नहीं गया · Not sent yet." },
        action: suspend () -> Unit
    ) {
        if (!repository.isCurrentUser(currentUserId)) {
            _statusBannerMessage.value = "Please sign in to continue."
            return
        }
        if (_isSubmittingOrder.value) return
        _isSubmittingOrder.value = true
        _canRetry.value = false
        retryAction = null
        _statusBannerMessage.value = null
        viewModelScope.launch {
            try {
                action()
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                retryAction = retry
                _canRetry.value = true
                _statusBannerMessage.value = failureMessage()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                retryAction = retry
                _canRetry.value = true
                _statusBannerMessage.value = failureMessage()
            } finally {
                _isSubmittingOrder.value = false
            }
        }
    }

    private fun orderDraft(kind: String, serviceId: String): android.util.AtomicFile {
        val key = UUID.nameUUIDFromBytes("$currentUserId:$kind:$serviceId".toByteArray())
        return android.util.AtomicFile(java.io.File(checkNotNull(noBackupDirectory), "customer_drafts/$key.json"))
    }

    private suspend fun saveDraft(
        draft: android.util.AtomicFile,
        fields: Map<String, Any>
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val requestId = if (draft.baseFile.exists()) {
            org.json.JSONObject(String(draft.readFully(), Charsets.UTF_8)).getString("requestId")
        } else UUID.randomUUID().toString()
        val json = org.json.JSONObject(fields).put("requestId", requestId)
        check(draft.baseFile.parentFile!!.isDirectory || draft.baseFile.parentFile!!.mkdirs())
        val output = draft.startWrite()
        try {
            output.write(json.toString().toByteArray(Charsets.UTF_8))
            draft.finishWrite(output)
        } catch (e: Exception) {
            draft.failWrite(output)
            throw e
        }
        requestId
    }

    fun offerOrderDraftRetry(
        service: ServiceItem,
        onlinePayment: Boolean,
        onOrderConfirmed: (ServiceOrder) -> Unit,
        onPaymentReady: (ServiceOrder, PaymentRecord) -> Unit
    ) {
        if (!repository.isCurrentUser(currentUserId)) return
        viewModelScope.launch {
            val draft = orderDraft(if (onlinePayment) "payment" else "order", service.id)
            val data = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { org.json.JSONObject(String(draft.readFully(), Charsets.UTF_8)) }.getOrNull()
            } ?: return@launch
            val docs = data.optJSONArray("documents")
            val references = List(docs?.length() ?: 0) { docs!!.getString(it) }
            retryAction = {
                if (onlinePayment) {
                    initiateOrderAndPayment(service, data.optString("name"), data.optString("phone"),
                        data.optString("email"), data.optString("summary"), references,
                        data.optInt("discount"), data.optString("coupon"),
                        PaymentMethodType.fromKey(data.optString("method")), onPaymentReady)
                } else {
                    submitOrder(service.id, data.optString("name"), data.optString("phone"),
                        data.optString("summary"), references, data.optString("utr"), onOrderConfirmed)
                }
            }
            _canRetry.value = true
            _statusBannerMessage.value = "अभी भेजा नहीं गया · Unconfirmed draft saved on this phone."
        }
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
        runCustomerAction(retry = {
            submitOrder(serviceId, customerName, customerPhone, applicantDetailsSummary,
                documentLinks, upiReference, onOrderConfirmed)
        }) {
            val draft = orderDraft("order", serviceId)
            val requestId = saveDraft(draft, mapOf(
                "name" to customerName, "phone" to customerPhone,
                "summary" to applicantDetailsSummary, "documents" to org.json.JSONArray(documentLinks),
                "utr" to upiReference
            ))
            val confirmedOrder = kotlinx.coroutines.withTimeout(15_000) {
                repository.submitOrder(serviceId, customerName, customerPhone, currentUserEmail.orEmpty(),
                    applicantDetailsSummary, documentLinks, upiReference, requestId).getOrThrow()
            }
            draft.delete()
            _latestSubmittedOrder.value = confirmedOrder
            _statusBannerMessage.value = "Order ${confirmedOrder.orderNumber} submitted."
            onOrderConfirmed(confirmedOrder)
        }
    }

    fun offerUtrDraftRetry(orderId: String) {
        if (!repository.isCurrentUser(currentUserId)) return
        viewModelScope.launch {
            val paymentId = "pay_$orderId"
            val drafts = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                fun read(kind: String, key: String): org.json.JSONObject? = runCatching {
                    org.json.JSONObject(String(orderDraft(kind, key).readFully(), Charsets.UTF_8))
                }.getOrNull()
                read("utr", orderId) to read("payment-utr", paymentId)
            }
            val (orderDraft, paymentDraft) = drafts
            retryAction = when {
                orderDraft != null -> ({ submitUpiReference(orderId, orderDraft.getString("utr")) })
                paymentDraft != null -> ({
                    submitManualPaymentVerification(paymentId, orderId, paymentDraft.getString("utr"),
                        paymentDraft.optString("time"), paymentMethod = PaymentMethodType.fromKey(paymentDraft.optString("method")))
                })
                else -> return@launch
            }
            _canRetry.value = true
            _statusBannerMessage.value = "अभी भेजा नहीं गया · UTR draft saved on this phone."
        }
    }

    fun submitUpiReference(orderId: String, upiReference: String) {
        runCustomerAction(retry = { submitUpiReference(orderId, upiReference) }) {
            val draft = orderDraft("utr", orderId)
            saveDraft(draft, mapOf("utr" to upiReference))
            kotlinx.coroutines.withTimeout(15_000) {
                repository.submitCustomerUpiReference(orderId, upiReference).getOrThrow()
            }
            draft.delete()
            _statusBannerMessage.value = "Verification pending"
        }
    }

    fun cancelOrder(orderId: String) {
        runCustomerAction(retry = { cancelOrder(orderId) }) {
            kotlinx.coroutines.withTimeout(15_000) { repository.cancelPendingOrder(orderId).getOrThrow() }
            _statusBannerMessage.value = "Order has been cancelled."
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
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val result = runCatching {
                repository.saveBusinessSettingsAsAdmin(updated).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Business Contact & Social Links published to Website and Android App!"
                },
                onFailure = {
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun seedDefaultServicesAsAdmin() {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val result = runCatching {
                repository.seedDefaultServicesAsAdmin().getOrThrow()
            }
            result.fold(
                onSuccess = { count ->
                    _statusBannerMessage.value = "Synchronized $count cyber cafe services & categories to the shared backend."
                },
                onFailure = {
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun saveServiceAsAdmin(service: ServiceItem, onComplete: () -> Unit = {}) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val docId = service.id.ifBlank {
                "svc_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            }
            val updatedItem = service.copy(
                id = docId,
                active = service.active && !service.isArchived
            )
            val result = runCatching {
                repository.saveServiceAsAdmin(updatedItem).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Service '${service.title}' saved to shared Website & Android catalogue."
                    onComplete()
                },
                onFailure = {
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun archiveOrRestoreServiceAsAdmin(service: ServiceItem, archive: Boolean) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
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
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun permanentlyDeleteServiceAsAdmin(service: ServiceItem) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val result = runCatching {
                repository.permanentlyDeleteServiceAsAdmin(service.id).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Service '${service.title}' permanently removed from catalogue (customer order history preserved)."
                },
                onFailure = {
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun reorderServicesAsAdmin(orderedServices: List<ServiceItem>) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val normalized = orderedServices.mapIndexed { idx, svc ->
                svc.copy(
                    sortOrder = (idx + 1).toLong(),
                    featuredOrder = if (svc.isFeatured) (idx + 1).toLong() else 999L
                )
            }
            val result = runCatching {
                repository.updateServiceOrderingAsAdmin(normalized).getOrThrow()
            }
            result.fold(
                onSuccess = { count ->
                    _statusBannerMessage.value = "Published display order & featured priority for $count services!"
                },
                onFailure = {
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun saveCategoryAsAdmin(category: ServiceCategoryItem) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val cleanKey = category.key.trim().lowercase()
                .replace(Regex("[^a-z0-9_\\-]"), "_")
                .trim('_')
                .ifBlank { "cat_${UUID.randomUUID().toString().take(6)}" }
            val updatedCat = category.copy(id = cleanKey, key = cleanKey)
            val result = runCatching {
                repository.saveCategoryAsAdmin(updatedCat).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Category '${updatedCat.labelEn}' synchronized to Website & Android App."
                },
                onFailure = {
                    _statusBannerMessage.value = "Change could not be confirmed."
                }
            )
        }
    }

    fun reorderCategoriesAsAdmin(orderedCategories: List<ServiceCategoryItem>) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val normalized = orderedCategories.mapIndexed { index, cat ->
                cat.copy(sortOrder = (index + 1).toLong())
            }
            val saved = normalized.all { repository.saveCategoryAsAdmin(it).isSuccess }
            _statusBannerMessage.value = if (saved) "Category display order updated." else
                "Category order was only partly saved. Retry."
        }
    }

    fun deleteCategoryWithReassignmentAsAdmin(
        categoryKey: String,
        reassignToCategoryKey: String
    ) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val safeTargetKey = reassignToCategoryKey.ifBlank { "resume" }
            val currentServices = (servicesState.value as? UiState.Success)?.data ?: return@launch
            val affectedServices = currentServices.filter { it.category == categoryKey }

            val reassigned = affectedServices.all { service ->
                repository.saveServiceAsAdmin(service.copy(category = safeTargetKey)).isSuccess
            }
            val deleted = reassigned && repository.deleteCategoryAsAdmin(categoryKey).isSuccess
            _statusBannerMessage.value = if (deleted) "Category deleted." else
                "Category deletion could not be confirmed. Retry remaining changes."
        }
    }

    fun observeOrder(orderId: String) = repository.observeOrder(orderId).catch { emit(null) }

    suspend fun findOrderForNotification(orderId: String): ServiceOrder? {
        if (!repository.isCurrentUser(currentUserId)) return null
        return kotlinx.coroutines.withTimeoutOrNull(10_000) {
            repository.getOrderById(orderId).getOrNull()
                ?.takeIf { it.userId == currentUserId || _isAdmin.value }
        }
    }

    fun saveApplicationTracking(orderId: String, tracking: com.example.data.model.ApplicationTracking) {
        if (!_isAdmin.value) return
        runCustomerAction(
            retry = { saveApplicationTracking(orderId, tracking) },
            failureMessage = { "Application update could not be confirmed. Check the date fields or retry." }
        ) {
            kotlinx.coroutines.withTimeout(15_000) { repository.saveApplicationTracking(orderId, tracking) }
            _statusBannerMessage.value = "Application tracking saved."
        }
    }

    fun requestOrderDocument(orderId: String, instructions: String, requestId: String = UUID.randomUUID().toString()) {
        if (!_isAdmin.value) return
        runCustomerAction(
            retry = { requestOrderDocument(orderId, instructions, requestId) },
            failureMessage = { "Document request could not be confirmed. Refresh the order or retry." }
        ) {
            kotlinx.coroutines.withTimeout(15_000) { repository.requestOrderDocument(orderId, requestId, instructions) }
            _statusBannerMessage.value = "Document request saved and added to the customer's inbox."
        }
    }

    fun closeOrderDocumentRequest(orderId: String, requestId: String, reviewed: Boolean) {
        if (!_isAdmin.value) return
        runCustomerAction(
            retry = { closeOrderDocumentRequest(orderId, requestId, reviewed) },
            failureMessage = { "Document request update could not be confirmed. Retry." }
        ) {
            kotlinx.coroutines.withTimeout(15_000) { repository.closeOrderDocumentRequest(orderId, requestId, reviewed) }
            _statusBannerMessage.value = if (reviewed) "Document request marked reviewed." else "Document request withdrawn."
        }
    }

    fun uploadOrderDelivery(context: android.content.Context, uri: android.net.Uri, order: ServiceOrder) {
        if (!_isAdmin.value) return
        val app = context.applicationContext
        val deliveryId = UUID.randomUUID().toString()
        var uploaded = false
        fun submit() {
            runCustomerAction(
                retry = ::submit,
                failureMessage = { "Private PDF delivery could not be confirmed. Retry or choose the file again." }
            ) {
                kotlinx.coroutines.withTimeout(30_000) {
                    if (!uploaded) {
                        DocumentStorageManager.uploadOrderDelivery(app, uri, order.userId, order.id, deliveryId)
                        uploaded = true
                    }
                    repository.savePrivateOrderDelivery(order.id, order.userId, deliveryId)
                }
                _statusBannerMessage.value = "Private PDF attached to the completed application."
            }
        }
        submit()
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
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val result = repository.adminUpdateOrder(orderId, status, paymentStatus, adminNotes,
                deliveryFileUrl, rejectionOrCancelReason, triggerCustomerNotification = true)
            result.onSuccess { campaign ->
                onAutoNotificationDispatched(campaign)
                _statusBannerMessage.value = "Order updated."
            }.onFailure {
                _statusBannerMessage.value = "Order update could not be confirmed."
            }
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
        expiresInDays: Int = 0,
        onSentSuccess: (PushNotificationCampaign) -> Unit = {}
    ) {
        if (!_isAdmin.value) return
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
                    idempotencyKey = idempotencyKey,
                    expiresInDays = expiresInDays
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
                    _statusBannerMessage.value = "Notification send could not be confirmed."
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
        requestId: String = "",
        onSaved: (CustomerDocument) -> Unit = {}
    ) {
        if (!repository.isCurrentUser(currentUserId) || localFilePath.isBlank()) return
        val localDocument = CustomerDocument(
            id = existingDocumentId,
            userId = currentUserId,
            customerName = currentUserDisplayName.orEmpty(),
            documentName = documentName,
            documentTypeKey = documentTypeKey,
            categoryKey = categoryKey,
            categoryLabel = categoryLabel,
            fileName = fileName,
            fileFormat = fileFormat,
            mimeType = mimeType,
            fileSizeBytes = fileSizeBytes,
            localFilePath = localFilePath,
            expiryDate = expiryDate,
            saveForFutureOrders = saveForFutureOrders,
            updatedAt = Timestamp.now()
        )
        viewModelScope.launch {
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    DocumentStorageManager.saveLocalDocumentRecord(checkNotNull(noBackupDirectory), localDocument)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusBannerMessage.value = "Could not save the document entry on this phone."
            }
            _deletedDocumentIds.value -= existingDocumentId
            _localFallbackDocuments.value = listOf(localDocument) +
                _localFallbackDocuments.value.filterNot { it.id == existingDocumentId }
            try {
                val saved = kotlinx.coroutines.withTimeout(15_000) {
                    val path = DocumentStorageManager.uploadPrivateDocument(localDocument)
                    repository.saveOrReplaceCustomerDocument(
                        documentId = localDocument.id,
                        customerName = localDocument.customerName,
                        documentTypeKey = localDocument.documentTypeKey,
                        documentName = localDocument.documentName,
                        categoryKey = localDocument.categoryKey,
                        categoryLabel = localDocument.categoryLabel,
                        fileName = localDocument.fileName,
                        mimeType = localDocument.mimeType,
                        fileSizeBytes = localDocument.fileSizeBytes,
                        storagePath = path,
                        expiryDate = localDocument.expiryDate,
                        saveForFutureOrders = localDocument.saveForFutureOrders
                    ).getOrThrow()
                }
                val confirmed = saved.copy(localFilePath = localFilePath, uploadedAt = Timestamp.now())
                _localFallbackDocuments.value = listOf(confirmed) +
                    _localFallbackDocuments.value.filterNot { it.id == saved.id }
                onSaved(confirmed)
                if (attachedOrderId.isNotBlank()) {
                    attachDocumentsToExistingOrder(attachedOrderId, attachedOrderNumber, listOf(confirmed.id),
                        listOf(confirmed.toOrderAttachmentReference()), requestId)
                }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                onSaved(localDocument)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onSaved(localDocument)
            }
        }
    }

    fun deleteCustomerDocument(
        documentId: String,
        localFilePath: String = "",
        onDeleted: () -> Unit = {}
    ) {
        val document = customerDocumentsState.value.firstOrNull { it.id == documentId } ?: return
        if (document.userId != currentUserId && !_isAdmin.value) return
        runCustomerAction(retry = { deleteCustomerDocument(documentId, localFilePath, onDeleted) }) {
            if (DocumentStorageManager.hasPrivateUpload(document)) {
                kotlinx.coroutines.withTimeout(15_000) {
                    DocumentStorageManager.deletePrivateUpload(document)
                    repository.deleteCustomerDocument(documentId).getOrThrow()
                }
            }
            if (document.userId == currentUserId && noBackupDirectory != null) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    DocumentStorageManager.deleteLocalDocumentRecord(noBackupDirectory, document)
                }
            }
            _deletedDocumentIds.value += documentId
            _localFallbackDocuments.value = _localFallbackDocuments.value.filterNot { it.id == documentId }
            _statusBannerMessage.value = "Document deleted."
            onDeleted()
        }
    }

    fun attachDocumentsToExistingOrder(
        orderId: String,
        orderNumber: String,
        documentIds: List<String>,
        newDocumentReferences: List<String>,
        requestId: String = ""
    ) {
        if (orderId.isBlank()) return
        runCustomerAction(
            retry = { attachDocumentsToExistingOrder(orderId, orderNumber, documentIds, newDocumentReferences, requestId) },
            failureMessage = { "Document uploaded. Attachment to the order could not be confirmed." }
        ) {
            kotlinx.coroutines.withTimeout(15_000) {
                repository.attachDocumentsToOrder(orderId, orderNumber, documentIds,
                    newDocumentReferences, requestId).getOrThrow()
            }
            _statusBannerMessage.value = "Document attached to order $orderNumber."
        }
    }

    fun adminVerifyOrRejectDocument(
        documentId: String,
        verificationStatus: String,
        adminRemarks: String = ""
    ) {
        if (!_isAdmin.value) return
        if (documentId.isBlank()) return
        viewModelScope.launch {
            val cleanStatus = DocumentVerificationStatus.fromKey(verificationStatus)
            val cleanRemarks = adminRemarks.trim()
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
                    _statusBannerMessage.value = "Document verification could not be confirmed."
                }
            )
        }
    }

    // ========================================================================
    // ONLINE PAYMENT & DIGITAL RECEIPT SYSTEM STATE & ACTIONS
    // ========================================================================

    private val _confirmedPaymentSettings = MutableStateFlow<PaymentSettingsConfig?>(null)
    val confirmedPaymentSettings = _confirmedPaymentSettings.asStateFlow()

    fun refreshPaymentSettings() {
        if (!repository.isCurrentUser(currentUserId)) return
        viewModelScope.launch {
            try {
                _confirmedPaymentSettings.value = kotlinx.coroutines.withTimeout(10_000) {
                    repository.getPaymentSettingsFromServer()
                }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                _confirmedPaymentSettings.value = null
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _confirmedPaymentSettings.value = null
            }
        }
    }

    val paymentSettingsState = repository.observePaymentSettings()
        .catch { emit(PaymentSettingsConfig()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), PaymentSettingsConfig())

    private val _latestActivePayment = MutableStateFlow<PaymentRecord?>(null)
    val latestActivePayment: StateFlow<PaymentRecord?> = _latestActivePayment.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val paymentsState: StateFlow<List<PaymentRecord>> = combine(
        combine(adminAccess, adminWindow) { admin, limit -> admin to limit }.flatMapLatest { (admin, limit) ->
            if (admin) repository.observeAllPaymentsForAdmin(limit) else repository.observeCustomerPayments(currentUserId)
        },
        ordersState,
        paymentSettingsState
    ) { remotePayments, ordersUi, payConfig ->
        val ordersList = (ordersUi as? UiState.Success)?.data.orEmpty()
        val recordedOrderIds = remotePayments.mapTo(hashSetOf()) { it.orderId }
        val mergedById = remotePayments.associateByTo(linkedMapOf()) { it.effectiveId }
        ordersList.filter { recordedOrderIds.add(it.id) }.forEach { order ->
            val derived = ReceiptPdfGenerator.buildPaymentRecordFromOrder(order, payConfig)
            mergedById[derived.effectiveId] = derived
        }
        mergedById.values.sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    fun setActivePaymentRecord(payment: PaymentRecord) {
        _latestActivePayment.value = payment
    }

    fun findOrBuildPaymentForOrder(order: ServiceOrder): PaymentRecord {
        val existing = paymentsState.value.firstOrNull {
            it.orderId == order.id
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
        var confirmedOrder: ServiceOrder? = null
        runCustomerAction(
            retry = { initiateOrderAndPayment(service, customerName, customerPhone, customerEmail,
                applicantDetailsSummary, documentLinks, discountAmount, couponCode, paymentMethod, onCreated) },
            failureMessage = {
                confirmedOrder?.let { "Order ${it.orderNumber} saved. Payment setup could not be confirmed. Retry." }
                    ?: "अभी भेजा नहीं गया · Not sent yet."
            }
        ) {
            val draft = orderDraft("payment", service.id)
            val requestId = saveDraft(draft, mapOf(
                "name" to customerName, "phone" to customerPhone, "email" to customerEmail,
                "summary" to applicantDetailsSummary, "documents" to org.json.JSONArray(documentLinks),
                "discount" to discountAmount, "coupon" to couponCode, "method" to paymentMethod.key
            ))
            kotlinx.coroutines.withTimeout(15_000) {
                val order = repository.submitOrder(service.id, customerName, customerPhone.filter { it.isDigit() },
                    customerEmail, applicantDetailsSummary, documentLinks, "", requestId).getOrThrow()
                confirmedOrder = order
                val breakdown = ServicePaymentBreakdown.calculateForService(
                    service.copy(price = order.priceSnapshot), discountAmount, couponCode
                )
                val settings = repository.getPaymentSettingsFromServer()
                val payment = repository.createOrUpdateInitiatedPayment(
                    paymentId = "pay_${order.id}", orderId = order.id, orderNumber = order.orderNumber,
                    receiptNumber = PaymentNotificationBuilder.generateReceiptNumber(
                        order.orderNumber, settings.receiptPrefix),
                    customerName = order.customerName, customerPhone = order.customerPhone,
                    customerEmail = order.customerEmail, serviceId = order.serviceId,
                    serviceTitle = order.serviceTitleSnapshot, serviceCategory = service.category,
                    serviceCharge = order.priceSnapshot.toInt(), governmentFee = breakdown.governmentFeeApplied,
                    governmentFeeNote = breakdown.governmentFeeRangeLabel,
                    additionalCharges = breakdown.additionalCharges, taxAmount = breakdown.taxAmount,
                    discountAmount = breakdown.discountAmount, couponCode = breakdown.couponCode,
                    paymentMethod = paymentMethod.key, upiIdUsed = settings.upiId,
                    orderStatusSnapshot = order.status
                ).getOrThrow()
                draft.delete()
                _latestSubmittedOrder.value = order
                _latestActivePayment.value = payment
                onCreated(order, payment)
            }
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
        runCustomerAction(retry = { submitManualPaymentVerification(paymentId, orderId,
            transactionReference, paymentTimestampText, screenshotPath, paymentMethod, onSubmitted) }) {
            val payment = (listOfNotNull(_latestActivePayment.value) + paymentsState.value).first {
                it.effectiveId == paymentId && it.orderId == orderId && it.userId == currentUserId
            }
            val utr = transactionReference.trim().uppercase(Locale.US)
            val draft = orderDraft("payment-utr", paymentId)
            saveDraft(draft, mapOf("utr" to utr, "time" to paymentTimestampText, "method" to paymentMethod.key))
            kotlinx.coroutines.withTimeout(15_000) {
                repository.submitManualUpiPaymentClaim(paymentId, orderId, utr, paymentTimestampText,
                    "", paymentMethod.key, payment.upiIdUsed).getOrThrow()
            }
            draft.delete()
            val submitted = payment.copy(transactionReference = utr, paymentTimestampText = paymentTimestampText.trim(),
                paymentStatus = PaymentStatusType.PENDING_VERIFICATION.key, updatedAt = Timestamp.now())
            _latestActivePayment.value = submitted
            _statusBannerMessage.value = "Verification pending"
            onSubmitted(submitted)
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
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val result = repository.adminVerifyOrUpdatePayment(paymentId, newStatus, verificationNote,
                transactionReferenceOverride, refundAmount, refundReason)
            _statusBannerMessage.value = if (result.isSuccess) {
                "Payment updated to ${newStatus.labelEn}."
            } else "Payment update could not be confirmed."
        }
    }

    fun savePaymentSettingsAsAdmin(config: PaymentSettingsConfig) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            val result = runCatching {
                repository.savePaymentSettingsAsAdmin(config).getOrThrow()
            }
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "UPI & Payment settings saved (${config.upiId})."
                },
                onFailure = {
                    _statusBannerMessage.value = "Payment settings update could not be confirmed."
                }
            )
        }
    }

    private companion object {
        const val TAG = "AdityaViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

