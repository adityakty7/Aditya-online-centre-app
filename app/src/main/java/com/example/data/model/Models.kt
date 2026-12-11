package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val TENANT_ID_ADITYA = "aditya_online_center"
const val BOOTSTRAPPED_ADMIN_EMAIL = "adityakty77@gmail.com"
const val BUSINESS_SETTINGS_DOC_ID = "business_profile"

@IgnoreExtraProperties
data class ServiceItem(
    @DocumentId val id: String = "",
    val tenantId: String = TENANT_ID_ADITYA,
    val title: String = "",
    val titleHi: String = "",
    val category: String = "resume",
    val shortDescription: String = "",
    val shortDescriptionHi: String = "",
    val description: String = "",
    val descriptionHi: String = "",
    val price: Long = 0L,
    val turnaroundTime: String = "2 - 4 Hours",
    val iconKey: String = "description",
    val requirements: List<String> = emptyList(),
    val imageUrl: String = "",
    val active: Boolean = true,
    val isFeatured: Boolean = false,
    val featuredOrder: Long = 999L,
    val sortOrder: Long = 100L,
    val isArchived: Boolean = false,
    val promoBadge: String = "",
    val featureChips: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedTitle(isHindi: Boolean): String =
        if (isHindi && titleHi.isNotBlank()) titleHi else title

    fun cleanShortDescriptionEn(): String =
        shortDescription.substringBefore("||chips:").trim()

    fun cleanShortDescriptionHi(): String =
        shortDescriptionHi.substringBefore("||chips:").trim()

    fun localizedShortDescription(isHindi: Boolean): String {
        val candidate = if (isHindi && cleanShortDescriptionHi().isNotBlank()) {
            cleanShortDescriptionHi()
        } else if (cleanShortDescriptionEn().isNotBlank()) {
            cleanShortDescriptionEn()
        } else {
            ""
        }
        return candidate.ifBlank { localizedDescription(isHindi) }
    }

    fun localizedDescription(isHindi: Boolean): String =
        if (isHindi && descriptionHi.isNotBlank()) descriptionHi else description

    fun baseIconKey(): String =
        iconKey.substringBefore("|").trim().ifBlank { "description" }

    fun effectivePromoBadge(): String {
        val explicit = promoBadge.trim().ifBlank {
            iconKey.substringAfter("|", "").trim()
        }
        if (explicit.equals("none", ignoreCase = true)) return ""
        if (explicit.isNotBlank()) return explicit
        return if (isFeatured) "Popular" else ""
    }

    fun localizedPromoBadge(isHindi: Boolean): String {
        val badge = effectivePromoBadge()
        if (badge.isBlank() || !isHindi) return badge
        return when (badge.lowercase()) {
            "popular" -> "लोकप्रिय"
            "recommended" -> "अनुशंसित"
            "fast service" -> "त्वरित सेवा"
            "featured" -> "प्रमुख"
            else -> badge
        }
    }

    fun effectiveFeatureChips(): List<String> {
        if (featureChips.isNotEmpty()) {
            if (featureChips.size == 1 && featureChips.first().equals("none", ignoreCase = true)) {
                return emptyList()
            }
            return featureChips.map { it.trim() }.filter { it.isNotBlank() }.take(3)
        }
        if (shortDescription.contains("||chips:")) {
            val rawCsv = shortDescription.substringAfter("||chips:", "").trim()
            if (rawCsv.equals("none", ignoreCase = true) || rawCsv.isBlank()) {
                return emptyList()
            }
            return rawCsv.split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .take(3)
        }
        return DefaultCatalogueSeed.defaultChipsForServiceId(id)
    }

    fun requiredDocumentsCount(): Int = requirements.size
}

@IgnoreExtraProperties
data class ServiceCategoryItem(
    @DocumentId val id: String = "",
    val tenantId: String = TENANT_ID_ADITYA,
    val key: String = "",
    val labelEn: String = "",
    val labelHi: String = "",
    val iconKey: String = "category",
    val sortOrder: Long = 10L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedLabel(isHindi: Boolean): String =
        if (isHindi && labelHi.isNotBlank()) labelHi else labelEn
}

data class DocumentRequirementSpec(
    val id: String,
    val labelEn: String,
    val labelHi: String = "",
    val isRequired: Boolean = true,
    val instructions: String = ""
) {
    fun toFormattedRequirementString(): String {
        val reqTag = if (isRequired) "[Required]" else "[Optional]"
        val cleanInstr = instructions.trim()
        return if (cleanInstr.isNotBlank()) {
            "${labelEn.trim()} $reqTag - $cleanInstr".take(280)
        } else {
            "${labelEn.trim()} $reqTag".take(280)
        }
    }

    companion object {
        fun fromFormattedString(raw: String, index: Int = 0): DocumentRequirementSpec {
            val trimmed = raw.trim()
            val isOptional = trimmed.contains("[Optional]", ignoreCase = true)
            val isRequired = !isOptional
            val withoutTag = trimmed
                .replace("[Required]", "", ignoreCase = true)
                .replace("[Optional]", "", ignoreCase = true)
                .trim()
            val parts = withoutTag.split(" - ", limit = 2)
            val label = parts.firstOrNull()?.trim().orEmpty().ifBlank { trimmed }
            val instr = if (parts.size > 1) parts[1].trim() else ""
            val matchedDefault = DocumentLibraryCatalog.defaultDocuments.find {
                it.labelEn.equals(label, ignoreCase = true)
            }
            return DocumentRequirementSpec(
                id = matchedDefault?.id ?: "doc_custom_${index}_${label.lowercase().replace(Regex("[^a-z0-9]+"), "_").take(20)}",
                labelEn = label,
                labelHi = matchedDefault?.labelHi ?: label,
                isRequired = isRequired,
                instructions = instr
            )
        }
    }
}

object DocumentLibraryCatalog {
    val defaultDocuments: List<DocumentRequirementSpec> = listOf(
        DocumentRequirementSpec("doc_aadhaar", "Aadhaar Card", "आधार कार्ड", true, "Front & Back clear copy"),
        DocumentRequirementSpec("doc_pan", "PAN Card", "पैन कार्ड", true, "Clear copy of PAN card"),
        DocumentRequirementSpec("doc_voter_id", "Voter ID", "वोटर आईडी कार्ड (EPIC)", false, "EPIC card front & back"),
        DocumentRequirementSpec("doc_passport", "Passport", "पासपोर्ट", false, "Bio page scan"),
        DocumentRequirementSpec("doc_photograph", "Photograph", "फोटोग्राफ", true, "Recent clear colour photo"),
        DocumentRequirementSpec("doc_signature", "Signature", "हस्ताक्षर (Signature)", true, "Black or blue ink on white paper"),
        DocumentRequirementSpec("doc_mobile", "Mobile Number", "मोबाइल नंबर", true, "Active 10-digit WhatsApp/SMS number"),
        DocumentRequirementSpec("doc_email", "Email Address", "ईमेल आईडी", false, "Active email ID for portal OTP"),
        DocumentRequirementSpec("doc_bank_passbook", "Bank Passbook", "बैंक पासबुक", false, "First page showing Account No. & IFSC"),
        DocumentRequirementSpec("doc_bank_details", "Bank Account Details", "बैंक खाता विवरण", false, "Account Number, IFSC & Branch name"),
        DocumentRequirementSpec("doc_income_cert", "Income Certificate", "आय प्रमाण पत्र (RTPS)", false, "Valid Bihar RTPS Income Certificate"),
        DocumentRequirementSpec("doc_caste_cert", "Caste Certificate", "जाति प्रमाण पत्र (RTPS)", false, "Valid Bihar RTPS Caste Certificate"),
        DocumentRequirementSpec("doc_residence_cert", "Residence/Domicile Certificate", "निवास / आवासीय प्रमाण पत्र", false, "Valid Bihar RTPS Residence Certificate"),
        DocumentRequirementSpec("doc_birth_cert", "Birth Certificate", "जन्म प्रमाण पत्र", false, "Official birth certificate"),
        DocumentRequirementSpec("doc_death_cert", "Death Certificate", "मृत्यु प्रमाण पत्र", false, "Official death certificate"),
        DocumentRequirementSpec("doc_class10", "Class 10 Marksheet", "10वीं (मैट्रिक) मार्कशीट", false, "Board marksheet / certificate"),
        DocumentRequirementSpec("doc_class12", "Class 12 Marksheet", "12वीं (इंटर) मार्कशीट", false, "Intermediate marksheet"),
        DocumentRequirementSpec("doc_graduation", "Graduation Certificate", "स्नातक (Graduation) प्रमाण पत्र", false, "Final year marksheet / degree"),
        DocumentRequirementSpec("doc_school_id", "School/College ID", "स्कूल / कॉलेज आईडी कार्ड", false, "Current session ID or admission receipt"),
        DocumentRequirementSpec("doc_bonafide", "Bonafide Certificate", "बोनाफाइड प्रमाण पत्र", false, "Signed & stamped by Principal/Institute"),
        DocumentRequirementSpec("doc_disability", "Disability Certificate", "दिव्यांग प्रमाण पत्र (UDID)", false, "Medical board disability certificate"),
        DocumentRequirementSpec("doc_ration_card", "Ration Card", "राशन कार्ड", false, "Family ration card copy"),
        DocumentRequirementSpec("doc_driving_licence", "Driving Licence", "ड्राइविंग लाइसेंस", false, "Valid LMV/MCWG driving licence"),
        DocumentRequirementSpec("doc_passport_photo", "Passport-size Photo", "पासपोर्ट साइज फोटो", true, "Light background, both ears visible"),
        DocumentRequirementSpec("doc_other_custom", "Other / Custom Document", "अन्य / कस्टम दस्तावेज़", false, "Specify custom requirement instructions")
    )
}

data class SocialMediaProfileLink(
    val id: String,
    val platform: String,
    val label: String,
    val url: String,
    val iconKey: String = "public",
    val enabled: Boolean = true,
    val sortOrder: Int = 1
) {
    fun serialize(): String {
        val safePlatform = platform.replace("|", " ").trim().ifBlank { "Social" }
        val safeLabel = label.replace("|", " ").trim().ifBlank { safePlatform }
        val safeUrl = url.replace("|", "").trim()
        val safeIcon = iconKey.replace("|", "").trim().ifBlank { "public" }
        return "${id.replace("|", "")}|$safePlatform|$safeLabel|$safeUrl|$safeIcon|$enabled|$sortOrder"
    }

    companion object {
        fun deserialize(spec: String, fallbackOrder: Int = 1): SocialMediaProfileLink? {
            val parts = spec.split("|")
            if (parts.size < 4) return null
            return if (parts.size >= 7) {
                SocialMediaProfileLink(
                    id = parts[0].ifBlank { "soc_$fallbackOrder" },
                    platform = parts[1].ifBlank { "Social" },
                    label = parts[2].ifBlank { parts[1] },
                    url = parts[3],
                    iconKey = parts[4].ifBlank { "public" },
                    enabled = parts[5].toBooleanStrictOrNull() ?: true,
                    sortOrder = parts[6].toIntOrNull() ?: fallbackOrder
                )
            } else {
                // 6-part legacy format: id|label|url|iconKey|enabled|sortOrder
                SocialMediaProfileLink(
                    id = parts[0].ifBlank { "soc_$fallbackOrder" },
                    platform = parts[1].ifBlank { "Social" },
                    label = parts[1].ifBlank { "Social" },
                    url = parts[2],
                    iconKey = parts.getOrNull(3)?.ifBlank { "public" } ?: "public",
                    enabled = parts.getOrNull(4)?.toBooleanStrictOrNull() ?: true,
                    sortOrder = parts.getOrNull(5)?.toIntOrNull() ?: fallbackOrder
                )
            }
        }
    }
}

@IgnoreExtraProperties
data class ApplicationTracking(
    val acknowledgementNumber: String = "",
    val submittedDate: String = "",
    val expectedUpdateDate: String = ""
)

@IgnoreExtraProperties
data class OrderDocumentRequest(
    val id: String = "",
    val instructions: String = "",
    val responseDocumentId: String = "",
    val reviewed: Boolean = false
)

@IgnoreExtraProperties
data class ServiceOrder(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val userId: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val sourceChannel: String = "android",
    val serviceId: String = "",
    val serviceTitleSnapshot: String = "",
    val priceSnapshot: Long = 0L,
    val applicantDetailsSummary: String = "",
    val documentLinks: List<String> = emptyList(),
    val upiReference: String = "",
    val paymentStatus: String = "unpaid",
    val status: String = "pending",
    val adminNotes: String = "",
    val rejectionOrCancelReason: String = "",
    val applicationTracking: ApplicationTracking? = null,
    val documentRequest: OrderDocumentRequest? = null,
    val privateDeliveryId: String = "",
    val deliveryFileUrl: String = "",
    val statusHistorySpec: List<String> = emptyList(),
    val lastNotifiedStatus: String = "",
    val lastNotificationEventId: String = "",
    val lastNotificationSendStatus: String = "",
    val lastNotificationSummary: String = "",
    val lastNotificationAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun acceptsRequestedDocument(): Boolean =
        OrderStatusType.fromKey(status) !in setOf(OrderStatusType.COMPLETED, OrderStatusType.CANCELLED, OrderStatusType.REJECTED)

    fun pendingDocumentRequest(): OrderDocumentRequest? =
        documentRequest?.takeIf { acceptsRequestedDocument() && !it.reviewed && it.responseDocumentId.isBlank() }

    fun parsedStatusHistory(): List<OrderStatusHistoryEntry> {
        val parsed = statusHistorySpec.mapNotNull { OrderStatusHistoryEntry.deserialize(it) }
        if (parsed.isNotEmpty()) return parsed.sortedByDescending { it.timestampEpochMs }
        val fallbackEpoch = (updatedAt?.toDate()?.time ?: createdAt?.toDate()?.time ?: 0L)
        return listOf(
            OrderStatusHistoryEntry(
                statusKey = OrderStatusType.fromKey(status).key,
                timestampEpochMs = fallbackEpoch,
                note = adminNotes,
                reason = rejectionOrCancelReason,
                notificationEventId = lastNotificationEventId,
                notificationStatus = lastNotificationSendStatus
            )
        )
    }
}

enum class OrderStatusType(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val defaultHeadlineEn: String,
    val defaultHeadlineHi: String,
    val requiresReason: Boolean = false
) {
    ORDER_RECEIVED(
        key = "order_received",
        labelEn = "Order Received",
        labelHi = "ऑर्डर प्राप्त हुआ (Order Received)",
        defaultHeadlineEn = "We have received your order and it is queued for review.",
        defaultHeadlineHi = "आपका ऑर्डर प्राप्त हो गया है और समीक्षा के लिए कतार में है।"
    ),
    ACCEPTED(
        key = "accepted",
        labelEn = "Accepted",
        labelHi = "स्वीकृत (Accepted)",
        defaultHeadlineEn = "Good news! Your order has been accepted.",
        defaultHeadlineHi = "खुशखबरी! आपका ऑर्डर स्वीकार कर लिया गया है।"
    ),
    PROCESSING(
        key = "processing",
        labelEn = "Processing",
        labelHi = "प्रोसेसिंग में (Processing)",
        defaultHeadlineEn = "Your order is now being processed.",
        defaultHeadlineHi = "आपके ऑर्डर पर अब कार्य किया जा रहा है।"
    ),
    DOCUMENT_REQUIRED(
        key = "document_required",
        labelEn = "Document Required",
        labelHi = "दस्तावेज़ आवश्यक (Document Required)",
        defaultHeadlineEn = "Additional documents are required for your order.",
        defaultHeadlineHi = "आपके ऑर्डर के लिए अतिरिक्त दस्तावेज़ों की आवश्यकता है।"
    ),
    ON_HOLD(
        key = "on_hold",
        labelEn = "On Hold",
        labelHi = "होल्ड पर (On Hold)",
        defaultHeadlineEn = "Your order is currently on hold. Please check the update note.",
        defaultHeadlineHi = "आपका ऑर्डर अभी होल्ड पर है। कृपया अपडेट नोट देखें।"
    ),
    COMPLETED(
        key = "completed",
        labelEn = "Completed",
        labelHi = "पूर्ण (Completed)",
        defaultHeadlineEn = "Your order has been completed successfully.",
        defaultHeadlineHi = "आपका ऑर्डर सफलतापूर्वक पूर्ण हो गया है।"
    ),
    REJECTED(
        key = "rejected",
        labelEn = "Rejected",
        labelHi = "अस्वीकृत (Rejected)",
        defaultHeadlineEn = "Your order could not be processed. Please check the reason.",
        defaultHeadlineHi = "आपका ऑर्डर प्रोसेस नहीं किया जा सका। कृपया कारण देखें।",
        requiresReason = true
    ),
    CANCELLED(
        key = "cancelled",
        labelEn = "Cancelled",
        labelHi = "रद्द (Cancelled)",
        defaultHeadlineEn = "Your order has been cancelled.",
        defaultHeadlineHi = "आपका ऑर्डर रद्द कर दिया गया है।",
        requiresReason = true
    );

    companion object {
        fun fromKey(raw: String): OrderStatusType {
            return when (raw.trim().lowercase()) {
                "pending", "order_received" -> ORDER_RECEIVED
                "accepted" -> ACCEPTED
                "processing", "in_progress" -> PROCESSING
                "action_required", "document_required" -> DOCUMENT_REQUIRED
                "on_hold" -> ON_HOLD
                "completed" -> COMPLETED
                "rejected" -> REJECTED
                "cancelled" -> CANCELLED
                else -> ORDER_RECEIVED
            }
        }

        fun matchesFilter(orderStatus: String, filterKey: String): Boolean {
            if (filterKey.equals("all", ignoreCase = true)) return true
            val canonicalOrder = fromKey(orderStatus)
            val canonicalFilter = fromKey(filterKey)
            return canonicalOrder == canonicalFilter
        }
    }
}

data class OrderStatusHistoryEntry(
    val statusKey: String,
    val timestampEpochMs: Long,
    val note: String = "",
    val reason: String = "",
    val notificationEventId: String = "",
    val notificationStatus: String = ""
) {
    fun serialize(): String {
        val cleanNote = note.replace("|", "/").replace("\n", " ").trim().take(160)
        val cleanReason = reason.replace("|", "/").replace("\n", " ").trim().take(160)
        val cleanEventId = notificationEventId.replace("|", "_").trim().take(80)
        val cleanNotifStatus = notificationStatus.replace("|", "_").trim().take(40)
        return "${OrderStatusType.fromKey(statusKey).key}|$timestampEpochMs|$cleanNote|$cleanReason|$cleanEventId|$cleanNotifStatus"
    }

    companion object {
        fun deserialize(raw: String): OrderStatusHistoryEntry? {
            val parts = raw.split("|")
            if (parts.size < 2) return null
            val statusKey = parts[0].trim().ifBlank { return null }
            val epochMs = parts[1].trim().toLongOrNull() ?: 0L
            return OrderStatusHistoryEntry(
                statusKey = OrderStatusType.fromKey(statusKey).key,
                timestampEpochMs = epochMs,
                note = parts.getOrNull(2)?.trim().orEmpty(),
                reason = parts.getOrNull(3)?.trim().orEmpty(),
                notificationEventId = parts.getOrNull(4)?.trim().orEmpty(),
                notificationStatus = parts.getOrNull(5)?.trim().orEmpty()
            )
        }
    }
}

object OrderStatusNotificationBuilder {
    fun buildTitleAndMessage(
        order: ServiceOrder,
        newStatusKey: String,
        adminNotes: String = "",
        rejectionOrCancelReason: String = ""
    ): Pair<String, String> {
        val statusType = OrderStatusType.fromKey(newStatusKey)
        val safeServiceTitle = order.serviceTitleSnapshot.ifBlank { "Online Service" }.trim()
        val safeOrderNumber = order.orderNumber.ifBlank { order.id.ifBlank { "Order" } }.trim()

        val rawTitle = "Order ${statusType.labelEn}: $safeServiceTitle ($safeOrderNumber)"
        val title = if (rawTitle.length <= 140) rawTitle else rawTitle.take(137) + "..."

        val parts = mutableListOf<String>()
        parts.add(statusType.defaultHeadlineEn)
        parts.add("Service: $safeServiceTitle")
        parts.add("Order ID: $safeOrderNumber")
        parts.add("Status: ${statusType.labelEn}")

        val cleanReason = rejectionOrCancelReason.trim()
        if (cleanReason.isNotEmpty()) {
            parts.add("Reason: $cleanReason")
        }
        val cleanNote = adminNotes.trim()
        if (cleanNote.isNotEmpty() && cleanNote != cleanReason) {
            parts.add("Note: $cleanNote")
        }

        val rawMessage = parts.joinToString(" • ")
        val message = if (rawMessage.length <= 2000) rawMessage else rawMessage.take(1997) + "..."
        return title to message
    }
}

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "Kateya, Gopalganj, Bihar",
    val preferredLanguage: String = "en",
    val whatsappNumber: String = "9876543210",
    val instagramUrl: String = "https://www.instagram.com/adityakty77",
    val facebookUrl: String = "https://www.facebook.com/adityakty77",
    val youtubeUrl: String = "https://www.youtube.com/@adityakty77",
    val telegramUrl: String = "https://t.me/adityakty77",
    val githubUrl: String = "https://github.com/adityakty7",
    val websiteUrl: String = "https://ais-pre-cmbpndycglfr6alxk6xzvv-470845985162.asia-east1.run.app",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class CenterContactConfig(
    @DocumentId val id: String = BUSINESS_SETTINGS_DOC_ID,
    val tenantId: String = TENANT_ID_ADITYA,
    val centerName: String = "Aditya Online Center",
    val ownerName: String = "Aditya Kumar",
    val whatsappNumber: String = "9876543210",
    val phoneNumber: String = "9876543210",
    val email: String = BOOTSTRAPPED_ADMIN_EMAIL,
    val location: String = "Main Market, Kateya, Gopalganj, Bihar - 841437",
    val workingHours: String = "Mon - Sat: 8:00 AM - 8:00 PM | Sun: 9:00 AM - 2:00 PM",
    val contactInstructions: String = "Send your documents on WhatsApp with your Order ID for fast processing.",
    val instagramUrl: String = "https://www.instagram.com/adityakty77",
    val facebookUrl: String = "https://www.facebook.com/adityakty77",
    val youtubeUrl: String = "https://www.youtube.com/@adityakty77",
    val telegramUrl: String = "https://t.me/adityakty77",
    val githubUrl: String = "https://github.com/adityakty7",
    val websiteUrl: String = "https://ais-pre-cmbpndycglfr6alxk6xzvv-470845985162.asia-east1.run.app",
    val socialLinksSpec: List<String> = defaultSocialLinksSpec(
        whatsappNumber = "9876543210",
        instagramUrl = "https://www.instagram.com/adityakty77",
        facebookUrl = "https://www.facebook.com/adityakty77",
        youtubeUrl = "https://www.youtube.com/@adityakty77",
        telegramUrl = "https://t.me/adityakty77",
        githubUrl = "https://github.com/adityakty7",
        websiteUrl = "https://ais-pre-cmbpndycglfr6alxk6xzvv-470845985162.asia-east1.run.app"
    ),
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun normalizedWhatsAppPhone(): String {
        val digits = whatsappNumber.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length > 10 -> digits
            else -> "919876543210"
        }
    }

    fun normalizedDialPhone(): String {
        val digits = phoneNumber.filter { it.isDigit() }
        return if (digits.length == 10) "+91$digits" else "+919876543210"
    }

    fun parsedSocialLinks(): List<SocialMediaProfileLink> {
        val parsed = socialLinksSpec.mapIndexedNotNull { idx, raw ->
            SocialMediaProfileLink.deserialize(raw, idx + 1)
        }.sortedBy { it.sortOrder }
        if (parsed.isNotEmpty()) return parsed
        return defaultSocialLinks(
            whatsappNumber = whatsappNumber,
            instagramUrl = instagramUrl,
            facebookUrl = facebookUrl,
            youtubeUrl = youtubeUrl,
            telegramUrl = telegramUrl,
            githubUrl = githubUrl,
            websiteUrl = websiteUrl
        )
    }

    companion object {
        fun defaultSocialLinks(
            whatsappNumber: String = "9876543210",
            instagramUrl: String = "https://www.instagram.com/adityakty77",
            facebookUrl: String = "https://www.facebook.com/adityakty77",
            youtubeUrl: String = "https://www.youtube.com/@adityakty77",
            telegramUrl: String = "https://t.me/adityakty77",
            githubUrl: String = "https://github.com/adityakty7",
            websiteUrl: String = "https://ais-pre-cmbpndycglfr6alxk6xzvv-470845985162.asia-east1.run.app"
        ): List<SocialMediaProfileLink> = listOf(
            SocialMediaProfileLink("soc_instagram", "Instagram", "Instagram", instagramUrl, "camera", instagramUrl.isNotBlank(), 1),
            SocialMediaProfileLink("soc_facebook", "Facebook", "Facebook", facebookUrl, "people", facebookUrl.isNotBlank(), 2),
            SocialMediaProfileLink("soc_youtube", "YouTube", "YouTube", youtubeUrl, "video", youtubeUrl.isNotBlank(), 3),
            SocialMediaProfileLink("soc_telegram", "Telegram", "Telegram", telegramUrl, "send", telegramUrl.isNotBlank(), 4),
            SocialMediaProfileLink("soc_whatsapp", "WhatsApp", "WhatsApp Channel", "https://wa.me/91${whatsappNumber.filter { it.isDigit() }.takeLast(10)}", "chat", true, 5),
            SocialMediaProfileLink("soc_github", "GitHub", "GitHub", githubUrl, "code", githubUrl.isNotBlank(), 6),
            SocialMediaProfileLink("soc_website", "Website", "Website", websiteUrl, "language", websiteUrl.isNotBlank(), 7)
        )

        fun defaultSocialLinksSpec(
            whatsappNumber: String = "9876543210",
            instagramUrl: String = "https://www.instagram.com/adityakty77",
            facebookUrl: String = "https://www.facebook.com/adityakty77",
            youtubeUrl: String = "https://www.youtube.com/@adityakty77",
            telegramUrl: String = "https://t.me/adityakty77",
            githubUrl: String = "https://github.com/adityakty7",
            websiteUrl: String = "https://ais-pre-cmbpndycglfr6alxk6xzvv-470845985162.asia-east1.run.app"
        ): List<String> = defaultSocialLinks(
            whatsappNumber = whatsappNumber,
            instagramUrl = instagramUrl,
            facebookUrl = facebookUrl,
            youtubeUrl = youtubeUrl,
            telegramUrl = telegramUrl,
            githubUrl = githubUrl,
            websiteUrl = websiteUrl
        ).map { it.serialize() }
    }
}

object WhatsAppOrderHelper {
    fun buildDirectChatUrl(
        contactConfig: CenterContactConfig,
        isHindi: Boolean
    ): String {
        val greeting = if (isHindi) {
            "नमस्ते आदित्य ऑनलाइन सेंटर (कटेया), मुझे ऑनलाइन सेवा के बारे में जानकारी चाहिए।"
        } else {
            "Hello Aditya Online Center (Kateya), I would like to inquire about your digital services."
        }
        val encoded = android.net.Uri.encode(greeting)
        return "https://wa.me/${contactConfig.normalizedWhatsAppPhone()}?text=$encoded"
    }

    fun buildServiceInquiryWhatsAppUrl(
        contactConfig: CenterContactConfig,
        service: ServiceItem,
        isHindi: Boolean = false
    ): String {
        val serviceName = service.localizedTitle(isHindi).ifBlank { service.title }
        val message = if (isHindi) {
            "नमस्ते ${contactConfig.centerName} (कटेया), मुझे \"$serviceName\" सेवा (शुल्क: ₹${service.price}, प्रोसेसिंग समय: ${service.turnaroundTime}) के बारे में जानकारी चाहिए।"
        } else {
            "Hello ${contactConfig.centerName} (Kateya), I would like to inquire about the \"$serviceName\" service (Fee: ₹${service.price}, Delivery Time: ${service.turnaroundTime})."
        }
        val encoded = android.net.Uri.encode(message)
        return "https://wa.me/${contactConfig.normalizedWhatsAppPhone()}?text=$encoded"
    }

    fun buildServiceOrderWhatsAppUrl(
        contactConfig: CenterContactConfig,
        service: ServiceItem,
        customerName: String,
        customerPhone: String,
        fatherOrGuardianName: String = "",
        address: String = "",
        serviceDetails: String = "",
        documentLinks: List<String> = emptyList(),
        upiReference: String = "",
        orderNumber: String = "",
        isHindi: Boolean = false
    ): String {
        val message = buildString {
            if (isHindi) {
                appendLine("*नमस्ते आदित्य ऑनलाइन सेंटर (कटेया, बिहार)*")
                appendLine("मैं व्हाट्सएप के माध्यम से नीचे दी गई सेवा बुक करना चाहता/चाहती हूँ:")
                appendLine()
                if (orderNumber.isNotBlank()) {
                    appendLine("*ऑर्डर आईडी:* $orderNumber")
                }
                appendLine("*सेवा का नाम:* ${service.localizedTitle(true)}")
                appendLine("*सेवा शुल्क:* ₹${service.price}")
                appendLine("*समय सीमा:* ${service.turnaroundTime}")
                appendLine()
                appendLine("*--- आवेदक का विवरण ---*")
                appendLine("*नाम:* ${customerName.ifBlank { "N/A" }}")
                appendLine("*मोबाइल नंबर:* ${customerPhone.ifBlank { "N/A" }}")
                if (fatherOrGuardianName.isNotBlank()) {
                    appendLine("*पिता/अभिभावक:* $fatherOrGuardianName")
                }
                if (address.isNotBlank()) {
                    appendLine("*पता:* $address")
                }
                if (serviceDetails.isNotBlank()) {
                    appendLine("*सेवा विवरण:* $serviceDetails")
                }
                if (documentLinks.isNotEmpty()) {
                    appendLine("*संलग्न दस्तावेज़:* ${documentLinks.joinToString(", ")}")
                }
                if (upiReference.isNotBlank()) {
                    appendLine("*UPI UTR संदर्भ:* $upiReference")
                }
                appendLine()
                append("कृपया मेरा ऑर्डर कन्फर्म करें। धन्यवाद!")
            } else {
                appendLine("*Hello Aditya Online Center (Kateya, Bihar)*")
                appendLine("I would like to place an order for the following service via WhatsApp:")
                appendLine()
                if (orderNumber.isNotBlank()) {
                    appendLine("*Order ID:* $orderNumber")
                }
                appendLine("*Service:* ${service.title}")
                appendLine("*Fee:* ₹${service.price}")
                appendLine("*Turnaround:* ${service.turnaroundTime}")
                appendLine()
                appendLine("*--- Applicant Details ---*")
                appendLine("*Name:* ${customerName.ifBlank { "N/A" }}")
                appendLine("*Mobile:* ${customerPhone.ifBlank { "N/A" }}")
                if (fatherOrGuardianName.isNotBlank()) {
                    appendLine("*Guardian Name:* $fatherOrGuardianName")
                }
                if (address.isNotBlank()) {
                    appendLine("*Address:* $address")
                }
                if (serviceDetails.isNotBlank()) {
                    appendLine("*Application Details:* $serviceDetails")
                }
                if (documentLinks.isNotEmpty()) {
                    appendLine("*Documents:* ${documentLinks.joinToString(", ")}")
                }
                if (upiReference.isNotBlank()) {
                    appendLine("*UPI UTR Ref:* $upiReference")
                }
                appendLine()
                append("Please confirm my service order. Thank you!")
            }
        }
        val encoded = android.net.Uri.encode(message)
        return "https://wa.me/${contactConfig.normalizedWhatsAppPhone()}?text=$encoded"
    }

    fun buildConfirmedOrderWhatsAppUrl(
        contactConfig: CenterContactConfig,
        order: ServiceOrder,
        isHindi: Boolean = false
    ): String {
        val message = buildString {
            if (isHindi) {
                appendLine("*आदित्य ऑनलाइन सेंटर - ऑर्डर विवरण*")
                appendLine("*ऑर्डर आईडी:* ${order.orderNumber}")
                appendLine("*सेवा:* ${order.serviceTitleSnapshot}")
                appendLine("*शुल्क:* ₹${order.priceSnapshot}")
                appendLine("*आवेदक:* ${order.customerName} (${order.customerPhone})")
                appendLine("*विवरण:* ${order.applicantDetailsSummary}")
                if (order.upiReference.isNotBlank()) {
                    appendLine("*UPI UTR:* ${order.upiReference}")
                }
                append("कृपया मेरे ऑर्डर की स्थिति अपडेट करें।")
            } else {
                appendLine("*Aditya Online Center - Order Details*")
                appendLine("*Order ID:* ${order.orderNumber}")
                appendLine("*Service:* ${order.serviceTitleSnapshot}")
                appendLine("*Fee:* ₹${order.priceSnapshot}")
                appendLine("*Applicant:* ${order.customerName} (${order.customerPhone})")
                appendLine("*Details:* ${order.applicantDetailsSummary}")
                if (order.upiReference.isNotBlank()) {
                    appendLine("*UPI UTR:* ${order.upiReference}")
                }
                append("Please check my order and share updates.")
            }
        }
        val encoded = android.net.Uri.encode(message)
        return "https://wa.me/${contactConfig.normalizedWhatsAppPhone()}?text=$encoded"
    }
}

enum class ServiceCategory(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val defaultIconKey: String,
    val defaultSortOrder: Long
) {
    ALL("all", "All Services", "सभी सेवाएं", "apps", 0L),
    RESUME("resume", "Resume & Biodata", "रिज्यूमे और बायोडाटा", "description", 1L),
    GOV_FORM("gov_form", "Gov & Online Forms", "सरकारी और ऑनलाइन फॉर्म", "account_balance", 2L),
    SCHOLARSHIP("scholarship", "Scholarships", "छात्रवृत्ति फॉर्म", "school", 3L),
    PDF_DOC("pdf_doc", "PDF & Typing", "पीडीएफ और टाइपिंग", "picture_as_pdf", 4L),
    CERTIFICATE("certificate", "PAN, ID & RTPS", "पैन, प्रमाण पत्र व आईडी", "badge", 5L);

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn

    companion object {
        fun fromKey(key: String): ServiceCategory =
            entries.find { it.key == key } ?: RESUME
    }
}

object DefaultCategorySeed {
    val categories: List<ServiceCategoryItem> = ServiceCategory.entries
        .filter { it != ServiceCategory.ALL }
        .map { cat ->
            ServiceCategoryItem(
                id = cat.key,
                tenantId = TENANT_ID_ADITYA,
                key = cat.key,
                labelEn = cat.labelEn,
                labelHi = cat.labelHi,
                iconKey = cat.defaultIconKey,
                sortOrder = cat.defaultSortOrder,
                active = true
            )
        }
}

object DefaultCatalogueSeed {
    val presetFeatureChipOptions: List<String> = listOf(
        "ATS Friendly",
        "Professional Design",
        "Editable PDF",
        "Attractive Design",
        "Personalised",
        "Fast Processing",
        "Portal Verified",
        "Photo & Sign Setup",
        "Instant Receipt"
    )

    val presetPromoBadgeOptions: List<String> = listOf(
        "",
        "Popular",
        "Recommended",
        "Fast Service"
    )

    fun defaultChipsForServiceId(serviceId: String): List<String> =
        services.firstOrNull { it.id == serviceId }?.featureChips.orEmpty().take(3)

    val services: List<ServiceItem> = listOf(
        ServiceItem(
            id = "svc_resume_modern",
            tenantId = TENANT_ID_ADITYA,
            title = "Professional ATS Resume & CV Design",
            titleHi = "प्रोफेशनल एटीएस (ATS) रिज्यूमे और सीवी डिज़ाइन",
            category = "resume",
            shortDescription = "Recruiter-ready modern ATS resume with fast PDF delivery.",
            shortDescriptionHi = "नौकरी और फ्रेशर्स के लिए आधुनिक एटीएस रिज्यूमे पीडीएफ।",
            description = "Modern, recruiter-ready resume formatted for private sector jobs, fresher placements, and gulf/overseas applications with high-resolution PDF delivery.",
            descriptionHi = "प्राइवेट नौकरी, फ्रेशर्स और विदेश में आवेदन के लिए आकर्षक एवं आधुनिक रिज्यूमे/सीवी डिज़ाइन, तुरंत हाई-क्वालिटी पीडीएफ डिलीवरी के साथ।",
            price = 80L,
            turnaroundTime = "1 - 2 Hours",
            iconKey = "description",
            requirements = listOf(
                "Mobile Number [Required] - Active 10-digit WhatsApp/SMS number",
                "Class 10 Marksheet [Required] - Qualification details",
                "Graduation Certificate [Optional] - Work experience & skills",
                "Passport-size Photo [Optional] - Clear background"
            ),
            imageUrl = "https://images.unsplash.com/photo-1586281380349-632531db7ed4?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = true,
            featuredOrder = 1L,
            sortOrder = 1L,
            isArchived = false,
            promoBadge = "Popular",
            featureChips = listOf("ATS Friendly", "Professional Design", "Editable PDF")
        ),
        ServiceItem(
            id = "svc_marriage_biodata",
            tenantId = TENANT_ID_ADITYA,
            title = "Premium Marriage Biodata (Hindi / English)",
            titleHi = "प्रीमियम शादी बायोडाटा डिज़ाइन (हिंदी / अंग्रेजी)",
            category = "resume",
            shortDescription = "Traditional & modern marriage biodata in Hindi/English PDF.",
            shortDescriptionHi = "सुंदर बॉर्डर और पारिवारिक विवरण के साथ शादी बायोडाटा पीडीएफ।",
            description = "Culturally traditional or modern clean marriage biodata in Hindi or English with decorative borders, family details, horoscope section, and instant WhatsApp/PDF output.",
            descriptionHi = "हिंदी या अंग्रेजी में सुंदर बॉर्डर, पारिवारिक विवरण और कुंडली विवरण के साथ आकर्षक विवाह बायोडाटा पीडीएफ।",
            price = 100L,
            turnaroundTime = "2 Hours",
            iconKey = "favorite",
            requirements = listOf(
                "Photograph [Optional] - Full or passport size photo",
                "Mobile Number [Required] - Family contact number",
                "Other / Custom Document [Required] - Personal, Education & Family details"
            ),
            imageUrl = "https://images.unsplash.com/photo-1517842645767-c639042777db?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = true,
            featuredOrder = 2L,
            sortOrder = 2L,
            isArchived = false,
            promoBadge = "Recommended",
            featureChips = listOf("Attractive Design", "Personalised", "Fast Processing")
        ),
        ServiceItem(
            id = "svc_bihar_scholarship",
            tenantId = TENANT_ID_ADITYA,
            title = "Bihar Post-Matric & NSP Scholarship Form",
            titleHi = "बिहार पोस्ट-मैट्रिक एवं NSP छात्रवृत्ति ऑनलाइन आवेदन",
            category = "scholarship",
            shortDescription = "Bihar PMS, Kanya Utthan & NSP scholarship registration.",
            shortDescriptionHi = "बिहार पोस्ट-मैट्रिक, कन्या उत्थान और NSP छात्रवृत्ति ऑनलाइन फॉर्म।",
            description = "Complete online registration, document resizing, bonafide certificate formatting, and final lock assistance for Bihar PMS, Mukhyamantri Kanya Utthan, and NSP portals.",
            descriptionHi = "बिहार पोस्ट-मैट्रिक स्कॉलरशिप, मुख्यमंत्री कन्या उत्थान और नेशनल स्कॉलरशिप पोर्टल (NSP) का सही-सही ऑनलाइन फॉर्म भरना व डॉक्यूमेंट अपलोड।",
            price = 120L,
            turnaroundTime = "2 - 4 Hours",
            iconKey = "school",
            requirements = listOf(
                "Aadhaar Card [Required] - Linked with mobile number",
                "Bank Passbook [Required] - Aadhaar-seeded DBT account",
                "Income Certificate [Required] - Current year RTPS",
                "Caste Certificate [Required] - Bihar RTPS",
                "Residence/Domicile Certificate [Required] - Bihar RTPS",
                "Bonafide Certificate [Required] - Signed by college/school"
            ),
            imageUrl = "https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = true,
            featuredOrder = 3L,
            sortOrder = 3L,
            isArchived = false,
            promoBadge = "Popular",
            featureChips = listOf("Portal Verified", "Photo & Sign Setup", "Fast Processing")
        ),
        ServiceItem(
            id = "svc_gov_exam_form",
            tenantId = TENANT_ID_ADITYA,
            title = "Government Job & Competitive Exam Form Filling",
            titleHi = "सरकारी नौकरी एवं प्रतियोगिता परीक्षा ऑनलाइन फॉर्म",
            category = "gov_form",
            shortDescription = "BSSC, BPSC, Bihar Police, SSC, Railway & Agniveer forms.",
            shortDescriptionHi = "BSSC, BPSC, बिहार पुलिस, SSC, रेलवे व अग्निवीर ऑनलाइन आवेदन।",
            description = "Error-free online application for BSSC, BPSC, Bihar Police, SSC, Railway, Army Agniveer, and University admissions including photo/signature resizing as per official specs.",
            descriptionHi = "BSSC, BPSC, बिहार पुलिस, SSC, रेलवे, अग्निवीर और यूनिवर्सिटी एडमिशन फॉर्म का फोटो-सिग्नेचर रिसाइजिंग सहित सटीक ऑनलाइन आवेदन।",
            price = 70L,
            turnaroundTime = "1 - 3 Hours",
            iconKey = "work",
            requirements = listOf(
                "Class 10 Marksheet [Required] - For exact name & DOB",
                "Class 12 Marksheet [Optional] - As per exam eligibility",
                "Aadhaar Card [Required] - Front & Back",
                "Passport-size Photo [Required] - Clear light background",
                "Signature [Required] - Hindi & English signatures"
            ),
            imageUrl = "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = false,
            featuredOrder = 4L,
            sortOrder = 4L,
            isArchived = false,
            promoBadge = "Fast Service",
            featureChips = listOf("Photo & Sign Setup", "Portal Verified", "Instant Receipt")
        ),
        ServiceItem(
            id = "svc_rtps_certificates",
            tenantId = TENANT_ID_ADITYA,
            title = "Bihar RTPS Caste, Income & Residence Certificate",
            titleHi = "जाति, आय एवं निवास प्रमाण पत्र (RTPS बिहार)",
            category = "certificate",
            shortDescription = "ServicePlus Bihar Caste, Income, Residence & NCL apply.",
            shortDescriptionHi = "सर्विस प्लस बिहार जाति, आय, निवास एवं NCL प्रमाण पत्र आवेदन।",
            description = "Fast online application on Bihar ServicePlus (RTPS) portal for Caste, Income, Residence, and Non-Creamy Layer (NCL) certificates with acknowledgment slip delivery.",
            descriptionHi = "सर्विस प्लस (RTPS बिहार) पोर्टल के माध्यम से जाति, आय, आवासीय और एनसीएल (NCL) प्रमाण पत्र के लिए ऑनलाइन आवेदन व रिसीविंग।",
            price = 50L,
            turnaroundTime = "1 - 2 Hours",
            iconKey = "verified",
            requirements = listOf(
                "Aadhaar Card [Required] - Applicant Aadhaar card",
                "Passport-size Photo [Required] - Self-attested photo",
                "Mobile Number [Required] - For RTPS SMS receipt"
            ),
            imageUrl = "https://images.unsplash.com/photo-1554224155-8d04cb21cd6c?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = false,
            featuredOrder = 5L,
            sortOrder = 5L,
            isArchived = false,
            promoBadge = "Recommended",
            featureChips = listOf("Portal Verified", "Instant Receipt", "Fast Processing")
        ),
        ServiceItem(
            id = "svc_pdf_formatting",
            tenantId = TENANT_ID_ADITYA,
            title = "PDF Merge, Compress, Scan Clean-Up & Hindi/English Typing",
            titleHi = "पीडीएफ मर्ज, साइज कम करना, स्कैन क्लीनअप व हिंदी/अंग्रेजी टाइपिंग",
            category = "pdf_doc",
            shortDescription = "Convert photos to A4 PDF, resize under 100KB & Hindi typing.",
            shortDescriptionHi = "मोबाइल फोटो से साफ A4 पीडीएफ, साइज कम करना और हिंदी टाइपिंग।",
            description = "Convert phone photos into clean A4 PDF documents, compress PDF under 100KB/200KB for portal uploads, merge multiple files, or get custom affidavits/applications typed in Hindi & English.",
            descriptionHi = "मोबाइल फोटो को साफ A4 पीडीएफ में बदलना, फॉर्म अपलोड के लिए पीडीएफ साइज कम करना (100KB/200KB), या हिंदी व अंग्रेजी में आवेदन/शपथ-पत्र टाइपिंग।",
            price = 40L,
            turnaroundTime = "30 - 60 Minutes",
            iconKey = "picture_as_pdf",
            requirements = listOf(
                "Other / Custom Document [Required] - Source document photos or draft text",
                "Mobile Number [Required] - WhatsApp number for PDF delivery"
            ),
            imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = false,
            featuredOrder = 6L,
            sortOrder = 6L,
            isArchived = false,
            promoBadge = "Fast Service",
            featureChips = listOf("Editable PDF", "Professional Design", "Fast Processing")
        ),
        ServiceItem(
            id = "svc_pan_assistance",
            tenantId = TENANT_ID_ADITYA,
            title = "PAN Card New Application & Correction Assistance",
            titleHi = "नया पैन कार्ड आवेदन एवं सुधार सेवा (e-PAN + फिजिकल)",
            category = "certificate",
            shortDescription = "New PAN card & name/DOB correction with 300 DPI cropping.",
            shortDescriptionHi = "नया पैन कार्ड एवं नाम/जन्मतिथि सुधार (e-PAN व फिजिकल कार्ड)।",
            description = "Assisted PAN card form preparation, photo/signature cropping to 213x213 px @ 300 DPI, and supporting PDF compilation for NSDL/UTIITSL submission.",
            descriptionHi = "नए पैन कार्ड या नाम/जन्मतिथि सुधार के लिए फॉर्म तैयार करना, 300 DPI फोटो/सिग्नेचर सेटिंग और डॉक्यूमेंट पीडीएफ तैयार करना।",
            price = 150L,
            turnaroundTime = "2 - 4 Hours",
            iconKey = "badge",
            requirements = listOf(
                "Aadhaar Card [Required] - With correct Date of Birth",
                "Passport-size Photo [Required] - 2 clear colour photos",
                "Signature [Required] - Black ink signature on white paper"
            ),
            imageUrl = "https://images.unsplash.com/photo-1563013544-824ae1b704d3?auto=format&fit=crop&w=800&q=80",
            active = true,
            isFeatured = false,
            featuredOrder = 7L,
            sortOrder = 7L,
            isArchived = false,
            promoBadge = "",
            featureChips = listOf("Photo & Sign Setup", "Portal Verified", "Fast Processing")
        )
    )
}

/**
 * Push Notification Topic Categories supported across the Android app, Website Admin Panel,
 * and Firebase Cloud Messaging topics.
 */
enum class NotificationTopicCategory(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val isPromotional: Boolean = false
) {
    GENERAL_ANNOUNCEMENTS(
        key = "general_announcements",
        labelEn = "General Announcements",
        labelHi = "सामान्य सूचनाएं",
        descriptionEn = "Important center timings, portal status & public notices",
        descriptionHi = "सेंटर समय, पोर्टल अपडेट और महत्वपूर्ण सूचनाएं"
    ),
    GOV_JOBS(
        key = "gov_jobs",
        labelEn = "Government Jobs",
        labelHi = "सरकारी नौकरी अलर्ट",
        descriptionEn = "BSSC, BPSC, Bihar Police, SSC, Railway & Agniveer notifications",
        descriptionHi = "BSSC, BPSC, बिहार पुलिस, SSC, रेलवे व अग्निवीर भर्ती सूचनाएं"
    ),
    SCHOLARSHIPS(
        key = "scholarships",
        labelEn = "Scholarships",
        labelHi = "छात्रवृत्ति (स्कॉलरशिप)",
        descriptionEn = "Bihar Post-Matric (PMS), Kanya Utthan & NSP portal dates",
        descriptionHi = "बिहार पोस्ट-मैट्रिक, कन्या उत्थान और NSP छात्रवृत्ति तिथियां"
    ),
    EDUCATION(
        key = "education",
        labelEn = "Education",
        labelHi = "शिक्षा एवं एडमिशन",
        descriptionEn = "Board results, university admissions, admit cards & counselling",
        descriptionHi = "बोर्ड रिजल्ट, यूनिवर्सिटी एडमिशन, एडमिट कार्ड और काउंसलिंग"
    ),
    NEW_SERVICES(
        key = "new_services",
        labelEn = "New Services",
        labelHi = "नई ऑनलाइन सेवाएं",
        descriptionEn = "Newly launched digital, Aadhaar, PAN & certificate services",
        descriptionHi = "नई डिजिटल, आधार, पैन और प्रमाण पत्र सेवाएं"
    ),
    OFFERS_UPDATES(
        key = "offers_updates",
        labelEn = "Offers and Updates",
        labelHi = "ऑफ़र एवं विशेष अपडेट",
        descriptionEn = "Seasonal discounts, student combo packs & special offers",
        descriptionHi = "छात्रों के लिए विशेष छूट और कॉम्बो ऑफ़र",
        isPromotional = true
    );

    companion object {
        fun fromKey(key: String): NotificationTopicCategory {
            return entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) }
                ?: GENERAL_ANNOUNCEMENTS
        }

        val allDefaultKeys: Set<String>
            get() = entries.map { it.key }.toSet()
    }
}

enum class NotificationAudienceType(
    val key: String,
    val labelEn: String,
    val labelHi: String
) {
    ALL_USERS(
        key = "all",
        labelEn = "All Opted-In Android Users",
        labelHi = "सभी नोटिफिकेशन ऑन किए हुए ग्राहक"
    ),
    TOPIC_SUBSCRIBERS(
        key = "topic",
        labelEn = "Topic Category Subscribers",
        labelHi = "चुनी गई श्रेणी के ग्राहक (Topic)"
    ),
    SPECIFIC_USER(
        key = "user",
        labelEn = "Specific Customer (UID / Email)",
        labelHi = "विशेष ग्राहक (UID / ईमेल)"
    ),
    TEST_DEVICE(
        key = "test_device",
        labelEn = "Authorized Admin Test Device",
        labelHi = "एडमिन टेस्ट डिवाइस"
    );

    companion object {
        fun fromKey(key: String): NotificationAudienceType {
            return entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) }
                ?: ALL_USERS
        }
    }
}

/**
 * Firestore document stored in `/fcm_devices/{deviceId}`.
 * Never stored inside public `/services` or `/settings` documents.
 */
@IgnoreExtraProperties
data class FcmDeviceRegistration(
    @DocumentId val id: String = "",
    val deviceId: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val fcmToken: String = "",
    val platform: String = "android",
    val appVersion: String = "1.0.0",
    val notificationsEnabled: Boolean = true,
    val systemPermissionGranted: Boolean = false,
    val promotionalOptIn: Boolean = true,
    val subscribedTopics: List<String> = NotificationTopicCategory.allDefaultKeys.toList(),
    val isTestDevice: Boolean = false,
    val lastTokenRefreshAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Firestore document stored in `/notifications/{notificationId}`.
 */
@IgnoreExtraProperties
data class PushNotificationCampaign(
    @DocumentId val id: String = "",
    val tenantId: String = TENANT_ID_ADITYA,
    val title: String = "",
    val message: String = "",
    val imageUrl: String = "",
    val category: String = NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
    val audienceType: String = NotificationAudienceType.ALL_USERS.key,
    val targetTopic: String = NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key,
    val targetUserId: String = "",
    val targetUserEmail: String = "",
    val targetDeviceId: String = "",
    val deepLinkRoute: String = "home",
    val targetServiceId: String = "",
    val actionLabel: String = "Open",
    val createdByUid: String = "",
    val createdByEmail: String = "",
    val sendStatus: String = "QUEUED",
    val attemptedCount: Long = 0L,
    val acceptedFcmCount: Long = 0L,
    val failedTokenCount: Long = 0L,
    val deliverySummary: String = "",
    val expiresAt: Timestamp? = null,
    val idempotencyKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Per-user read receipt stored under `/users/{userId}/notification_reads/{notificationId}`.
 */
@IgnoreExtraProperties
data class UserNotificationReadReceipt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val notificationId: String = "",
    val read: Boolean = true,
    @ServerTimestamp val readAt: Timestamp? = null
)

/**
 * Combined local + system notification preferences state exposed to the UI.
 */
data class CustomerNotificationPreferencesState(
    val installationId: String = "",
    val fcmToken: String = "",
    val hasSeenFirstLaunchPrompt: Boolean = false,
    val masterNotificationsEnabled: Boolean = true,
    val systemPermissionGranted: Boolean = false,
    val promotionalOptIn: Boolean = true,
    val subscribedTopics: Set<String> = NotificationTopicCategory.allDefaultKeys,
    val isRegisteredTestDevice: Boolean = false,
    val lastSyncedAtMillis: Long = 0L
) {
    /**
     * Authoritative check: notifications are only truly active when both the user preference
     * AND the Android OS system notification permission are enabled.
     */
    val isEffectivelyEnabled: Boolean
        get() = masterNotificationsEnabled && systemPermissionGranted
}

object DefaultNotificationSeed {
    fun initialAnnouncements(): List<PushNotificationCampaign> = listOf(
        PushNotificationCampaign(
            id = "seed_notif_scholarship_2026",
            tenantId = TENANT_ID_ADITYA,
            title = "Bihar Post-Matric & NSP Scholarship Portal Open",
            message = "Students in Kateya & Gopalganj can now apply for Bihar Post-Matric Scholarship and NSP with instant bonafide & RTPS document formatting.",
            imageUrl = "https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=800&q=80",
            category = NotificationTopicCategory.SCHOLARSHIPS.key,
            audienceType = NotificationAudienceType.ALL_USERS.key,
            targetTopic = NotificationTopicCategory.SCHOLARSHIPS.key,
            deepLinkRoute = "service:svc_bihar_scholarship",
            targetServiceId = "svc_bihar_scholarship",
            actionLabel = "Apply Scholarship",
            createdByUid = "system_seed",
            createdByEmail = BOOTSTRAPPED_ADMIN_EMAIL,
            sendStatus = "IN_APP_DELIVERED",
            attemptedCount = 1L,
            acceptedFcmCount = 1L,
            failedTokenCount = 0L,
            deliverySummary = "Official Aditya Online Center announcement available in your Notification Inbox.",
            idempotencyKey = "seed_scholarship_2026"
        ),
        PushNotificationCampaign(
            id = "seed_notif_gov_exam_2026",
            tenantId = TENANT_ID_ADITYA,
            title = "BSSC, BPSC & Railway Form Filling Assistance",
            message = "Get error-free online application, photo/signature 300 DPI resizing, and instant PDF receipt from Aditya Online Center, Kateya.",
            imageUrl = "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=800&q=80",
            category = NotificationTopicCategory.GOV_JOBS.key,
            audienceType = NotificationAudienceType.ALL_USERS.key,
            targetTopic = NotificationTopicCategory.GOV_JOBS.key,
            deepLinkRoute = "service:svc_gov_exam_form",
            targetServiceId = "svc_gov_exam_form",
            actionLabel = "View Exam Service",
            createdByUid = "system_seed",
            createdByEmail = BOOTSTRAPPED_ADMIN_EMAIL,
            sendStatus = "IN_APP_DELIVERED",
            attemptedCount = 1L,
            acceptedFcmCount = 1L,
            failedTokenCount = 0L,
            deliverySummary = "Official Aditya Online Center announcement available in your Notification Inbox.",
            idempotencyKey = "seed_gov_exam_2026"
        )
    )
}

// ============================================================================
// DOCUMENT UPLOAD SYSTEM MODELS & CATALOG (/documents/{documentId})
// ============================================================================

const val DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES: Long = 5L * 1024L * 1024L // 5 MB configurable limit

enum class DocumentFilterCategory(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val fullCategoryLabelEn: String,
    val fullCategoryLabelHi: String
) {
    ALL("all", "All", "सभी", "All Documents", "सभी दस्तावेज़"),
    IDENTITY("identity", "Identity", "पहचान", "Identity Proof", "पहचान प्रमाण"),
    EDUCATION("education", "Education", "शिक्षा", "Education Document", "शैक्षणिक दस्तावेज़"),
    ADDRESS("address", "Address", "पता", "Address Proof", "पता / निवास प्रमाण"),
    GOVERNMENT("government", "Government", "सरकारी", "Government Document", "सरकारी प्रमाण पत्र"),
    OTHER("other", "Other", "अन्य", "Other Document", "अन्य दस्तावेज़");

    fun shortLabel(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
    fun fullLabel(isHindi: Boolean): String = if (isHindi) fullCategoryLabelHi else fullCategoryLabelEn

    companion object {
        val selectableUploadCategories: List<DocumentFilterCategory> =
            listOf(IDENTITY, EDUCATION, ADDRESS, GOVERNMENT, OTHER)

        fun fromKey(raw: String): DocumentFilterCategory = fromKeyOrLabel(raw)

        fun fromKeyOrLabel(raw: String): DocumentFilterCategory {
            val clean = raw.trim().lowercase()
            return when {
                clean == "all" -> ALL
                clean.contains("ident") || clean.contains("पहचान") -> IDENTITY
                clean.contains("edu") || clean.contains("marksheet") || clean.contains("शिक्षा") -> EDUCATION
                clean.contains("addr") || clean.contains("residen") || clean.contains("domicile") || clean.contains("पता") || clean.contains("निवास") -> ADDRESS
                clean.contains("gov") || clean.contains("caste") || clean.contains("income") || clean.contains("rtps") || clean.contains("सरकारी") -> GOVERNMENT
                else -> OTHER
            }
        }
    }
}

enum class DocumentVerificationStatus(
    val key: String,
    val labelEn: String,
    val labelHi: String
) {
    VERIFIED("verified", "Verified", "सत्यापित (Verified)"),
    PENDING("pending", "Pending", "जाँच लंबित (Pending)"),
    REJECTED("rejected", "Rejected", "अस्वीकृत (Rejected)"),
    NOT_UPLOADED("not_uploaded", "Not uploaded", "अपलोड नहीं किया गया");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn

    companion object {
        fun fromKey(key: String): DocumentVerificationStatus {
            return entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: PENDING
        }
    }
}

data class UploadDocumentTypeSpec(
    val typeKey: String,
    val titleEn: String,
    val titleHi: String,
    val category: DocumentFilterCategory,
    val subtitleEn: String,
    val subtitleHi: String,
    val sampleFileName: String,
    val showOnHomeGridByDefault: Boolean = false
) {
    val key: String get() = typeKey
    val shortLabel: String get() = titleEn
    val categorySubtitle: String get() = subtitleEn
    fun localizedTitle(isHindi: Boolean): String = if (isHindi) titleHi else titleEn
    fun localizedSubtitle(isHindi: Boolean): String = if (isHindi) subtitleHi else subtitleEn
}

object DocumentUploadCatalog {
    val supportedMimeTypes: Set<String> = setOf(
        "application/pdf",
        "image/jpeg",
        "image/jpg",
        "image/png"
    )

    val supportedExtensions: Set<String> = setOf("pdf", "jpg", "jpeg", "png")

    val documentTypes: List<UploadDocumentTypeSpec> = listOf(
        UploadDocumentTypeSpec(
            typeKey = "aadhaar_card",
            titleEn = "Aadhaar Card",
            titleHi = "आधार कार्ड (Aadhaar Card)",
            category = DocumentFilterCategory.IDENTITY,
            subtitleEn = "Identity Proof",
            subtitleHi = "पहचान प्रमाण (Identity Proof)",
            sampleFileName = "aadhaar.jpg",
            showOnHomeGridByDefault = true
        ),
        UploadDocumentTypeSpec(
            typeKey = "pan_card",
            titleEn = "PAN Card",
            titleHi = "पैन कार्ड (PAN Card)",
            category = DocumentFilterCategory.IDENTITY,
            subtitleEn = "Identity Proof",
            subtitleHi = "पहचान प्रमाण (Identity Proof)",
            sampleFileName = "pan_card.jpg",
            showOnHomeGridByDefault = true
        ),
        UploadDocumentTypeSpec(
            typeKey = "voter_id",
            titleEn = "Voter ID",
            titleHi = "वोटर आईडी (Voter ID)",
            category = DocumentFilterCategory.IDENTITY,
            subtitleEn = "Identity Proof",
            subtitleHi = "पहचान प्रमाण (Identity Proof)",
            sampleFileName = "voter_id.jpg",
            showOnHomeGridByDefault = false
        ),
        UploadDocumentTypeSpec(
            typeKey = "passport",
            titleEn = "Passport",
            titleHi = "पासपोर्ट (Passport)",
            category = DocumentFilterCategory.IDENTITY,
            subtitleEn = "Identity Proof",
            subtitleHi = "पहचान प्रमाण (Identity Proof)",
            sampleFileName = "passport.pdf",
            showOnHomeGridByDefault = false
        ),
        UploadDocumentTypeSpec(
            typeKey = "marksheet",
            titleEn = "Marksheet",
            titleHi = "मार्कशीट (10th / 12th / Graduation)",
            category = DocumentFilterCategory.EDUCATION,
            subtitleEn = "Education Document",
            subtitleHi = "शैक्षणिक दस्तावेज़ (Education Document)",
            sampleFileName = "marksheet_10th.pdf",
            showOnHomeGridByDefault = true
        ),
        UploadDocumentTypeSpec(
            typeKey = "caste_certificate",
            titleEn = "Caste Certificate",
            titleHi = "जाति प्रमाण पत्र (Caste Certificate)",
            category = DocumentFilterCategory.GOVERNMENT,
            subtitleEn = "Government Document",
            subtitleHi = "सरकारी प्रमाण पत्र (RTPS Bihar)",
            sampleFileName = "caste_certificate.pdf",
            showOnHomeGridByDefault = false
        ),
        UploadDocumentTypeSpec(
            typeKey = "income_certificate",
            titleEn = "Income Certificate",
            titleHi = "आय प्रमाण पत्र (Income Certificate)",
            category = DocumentFilterCategory.GOVERNMENT,
            subtitleEn = "Government Document",
            subtitleHi = "सरकारी प्रमाण पत्र (RTPS Bihar)",
            sampleFileName = "income_certificate.pdf",
            showOnHomeGridByDefault = false
        ),
        UploadDocumentTypeSpec(
            typeKey = "residence_certificate",
            titleEn = "Residence Certificate",
            titleHi = "निवास प्रमाण पत्र (Residence Certificate)",
            category = DocumentFilterCategory.ADDRESS,
            subtitleEn = "Address Proof",
            subtitleHi = "पता / निवास प्रमाण (RTPS Bihar)",
            sampleFileName = "residence_certificate.pdf",
            showOnHomeGridByDefault = false
        ),
        UploadDocumentTypeSpec(
            typeKey = "photo",
            titleEn = "Photo",
            titleHi = "पासपोर्ट फोटो / हस्ताक्षर (Photo)",
            category = DocumentFilterCategory.IDENTITY,
            subtitleEn = "Identity Proof",
            subtitleHi = "पासपोर्ट साइज फोटो (Passport Photo)",
            sampleFileName = "passport_photo.jpg",
            showOnHomeGridByDefault = true
        ),
        UploadDocumentTypeSpec(
            typeKey = "other",
            titleEn = "Other Documents",
            titleHi = "अन्य दस्तावेज़ (Other Documents)",
            category = DocumentFilterCategory.OTHER,
            subtitleEn = "Other Document",
            subtitleHi = "अन्य प्रमाण पत्र / दस्तावेज़",
            sampleFileName = "supporting_document.pdf",
            showOnHomeGridByDefault = false
        )
    )

    val types: List<UploadDocumentTypeSpec> get() = documentTypes

    fun fromTypeKey(typeKey: String): UploadDocumentTypeSpec {
        val clean = typeKey.trim().lowercase()
        if (clean == "passport_photo" || clean == "photo") {
            return documentTypes.first { it.typeKey == "photo" }
        }
        return documentTypes.firstOrNull { it.typeKey.equals(clean, ignoreCase = true) }
            ?: documentTypes.first()
    }

    fun findByKey(key: String): UploadDocumentTypeSpec = fromTypeKey(key)

    /**
     * Resolves a service requirement string (e.g. "Aadhaar Card [Required] - Linked with mobile")
     * to a matching `UploadDocumentTypeSpec`, or null if the requirement is a non-file field
     * like "Mobile Number".
     */
    fun matchServiceRequirementToType(rawRequirement: String): UploadDocumentTypeSpec? {
        val lower = rawRequirement.lowercase()
        if (lower.contains("mobile number") && !lower.contains("aadhaar")) return null
        return when {
            lower.contains("aadhaar") || lower.contains("आधार") -> fromTypeKey("aadhaar_card")
            lower.contains("pan card") || lower.contains("पैन") -> fromTypeKey("pan_card")
            lower.contains("voter") || lower.contains("वोटर") -> fromTypeKey("voter_id")
            lower.contains("passport-size photo") || lower.contains("photograph") || lower.contains("signature") || lower.contains("फोटो") -> fromTypeKey("photo")
            lower.contains("passport") && !lower.contains("photo") -> fromTypeKey("passport")
            lower.contains("marksheet") || lower.contains("graduation") || lower.contains("bonafide") || lower.contains("मार्कशीट") -> fromTypeKey("marksheet")
            lower.contains("caste") || lower.contains("जाति") -> fromTypeKey("caste_certificate")
            lower.contains("income") || lower.contains("आय") -> fromTypeKey("income_certificate")
            lower.contains("residence") || lower.contains("domicile") || lower.contains("निवास") -> fromTypeKey("residence_certificate")
            lower.contains("passbook") || lower.contains("other") || lower.contains("custom") || lower.contains("document") -> fromTypeKey("other")
            else -> null
        }
    }
}

/**
 * Firestore document stored in `/documents/{documentId}`.
 * Stores document metadata, verification status, storage path, and linked order IDs.
 * Raw binary file contents are NEVER stored in Firestore.
 */
@IgnoreExtraProperties
data class CustomerDocument(
    @DocumentId val id: String = "",
    val documentId: String = "",
    val tenantId: String = TENANT_ID_ADITYA,
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val documentTypeKey: String = "aadhaar_card",
    val documentName: String = "Aadhaar Card",
    val categoryKey: String = DocumentFilterCategory.IDENTITY.key,
    val categoryLabel: String = DocumentFilterCategory.IDENTITY.fullCategoryLabelEn,
    val fileName: String = "aadhaar.jpg",
    val fileFormat: String = "JPG",
    val mimeType: String = "image/jpeg",
    val fileSizeBytes: Long = 493568L, // 482 KB
    val storagePath: String = "",
    val localFilePath: String = "",
    val expiryDate: String = "",
    val saveForFutureOrders: Boolean = true,
    val verificationStatus: String = DocumentVerificationStatus.PENDING.key,
    val adminRemarks: String = "",
    val attachedOrderIds: List<String> = emptyList(),
    val attachedOrderNumbers: List<String> = emptyList(),
    val version: Long = 1L,
    val uploadedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectiveId: String
        get() = documentId.ifBlank { id }

    val parsedVerificationStatus: DocumentVerificationStatus
        get() = DocumentVerificationStatus.fromKey(verificationStatus)

    val verificationEnum: DocumentVerificationStatus
        get() = parsedVerificationStatus

    val parsedCategory: DocumentFilterCategory
        get() = DocumentFilterCategory.fromKeyOrLabel(categoryKey.ifBlank { categoryLabel })

    fun formattedFileSize(): String {
        val bytes = fileSizeBytes.coerceAtLeast(1024L)
        return if (bytes >= 1024L * 1024L) {
            val mb = bytes.toDouble() / (1024.0 * 1024.0)
            String.format(java.util.Locale.US, "%.1f MB", mb)
        } else {
            val kb = (bytes / 1024L).coerceAtLeast(1L)
            "$kb KB"
        }
    }

    fun shortFormatLabel(): String {
        val lowerMime = mimeType.lowercase()
        val lowerName = fileName.lowercase()
        return when {
            fileFormat.isNotBlank() && fileFormat.uppercase() in setOf("PDF", "PNG", "JPG", "JPEG") -> fileFormat.uppercase()
            lowerMime.contains("pdf") || lowerName.endsWith(".pdf") -> "PDF"
            lowerMime.contains("png") || lowerName.endsWith(".png") -> "PNG"
            else -> "JPG"
        }
    }

    fun formattedUploadedDate(): String {
        val ts = uploadedAt ?: updatedAt ?: createdAt
        return if (ts != null) {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.US)
            sdf.format(ts.toDate())
        } else {
            "—"
        }
    }

    fun toOrderAttachmentReference(): String {
        val statusLabel = parsedVerificationStatus.labelEn
        return "$documentName ($fileName • ${formattedFileSize()} • $statusLabel) [DOC:$effectiveId]"
    }
}

private val attachmentSuffix = Regex("""\[DOC:([A-Za-z0-9_-]+)]$""")
internal fun attachmentDocumentId(reference: String): String? =
    attachmentSuffix.find(reference)?.groupValues?.get(1)

object DefaultCustomerDocumentSeed {
    fun getSampleDocumentsForPreview(userId: String, customerName: String = "Rohan Kumar"): List<CustomerDocument> =
        initialDocumentsForUser(userId, customerName)

    fun initialDocumentsForUser(userId: String, customerName: String): List<CustomerDocument> {
        val safeUid = userId.ifBlank { "customer_session" }
        val safeName = customerName.ifBlank { "Aditya Customer" }
        return listOf(
            CustomerDocument(
                id = "doc_seed_aadhaar_$safeUid",
                documentId = "doc_seed_aadhaar_$safeUid",
                tenantId = TENANT_ID_ADITYA,
                userId = safeUid,
                customerName = safeName,
                documentTypeKey = "aadhaar_card",
                documentName = "Aadhaar Card",
                categoryKey = DocumentFilterCategory.IDENTITY.key,
                categoryLabel = "Identity Proof",
                fileName = "aadhaar.jpg",
                fileFormat = "JPG",
                mimeType = "image/jpeg",
                fileSizeBytes = 493568L, // 482 KB
                storagePath = "customer_documents/$safeUid/doc_seed_aadhaar_$safeUid/aadhaar.jpg",
                localFilePath = "",
                expiryDate = "",
                saveForFutureOrders = true,
                verificationStatus = DocumentVerificationStatus.VERIFIED.key,
                adminRemarks = "Verified by Aditya Online Center desk",
                attachedOrderIds = emptyList(),
                attachedOrderNumbers = emptyList(),
                version = 1L,
                uploadedAt = Timestamp.now(),
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            CustomerDocument(
                id = "doc_seed_pan_$safeUid",
                documentId = "doc_seed_pan_$safeUid",
                tenantId = TENANT_ID_ADITYA,
                userId = safeUid,
                customerName = safeName,
                documentTypeKey = "pan_card",
                documentName = "PAN Card",
                categoryKey = DocumentFilterCategory.IDENTITY.key,
                categoryLabel = "Identity Proof",
                fileName = "pan_card.jpg",
                fileFormat = "JPG",
                mimeType = "image/jpeg",
                fileSizeBytes = 358400L, // 350 KB
                storagePath = "customer_documents/$safeUid/doc_seed_pan_$safeUid/pan_card.jpg",
                localFilePath = "",
                expiryDate = "",
                saveForFutureOrders = true,
                verificationStatus = DocumentVerificationStatus.VERIFIED.key,
                adminRemarks = "Verified e-PAN copy",
                attachedOrderIds = emptyList(),
                attachedOrderNumbers = emptyList(),
                version = 1L,
                uploadedAt = Timestamp.now(),
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
    }
}

// ============================================================================
// ONLINE PAYMENT & DIGITAL RECEIPT SYSTEM MODELS (10-Screen Flow + Admin Sync)
// ============================================================================

typealias BusinessSettings = CenterContactConfig
typealias OrderStatusCatalog = OrderStatusType
const val PRIMARY_ADMIN_EMAIL = BOOTSTRAPPED_ADMIN_EMAIL

enum class AppLanguage {
    ENGLISH,
    HINDI
}

private val upiReferencePattern = Regex("[A-Za-z0-9]{6,50}")
internal fun isValidUpiReference(value: String): Boolean = upiReferencePattern.matches(value.trim())

const val PAYMENT_SETTINGS_DOC_ID = "payment_config"

enum class PaymentStatusType(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val badgeTextEn: String,
    val badgeTextHi: String
) {
    INITIATED(
        key = "initiated",
        labelEn = "Initiated",
        labelHi = "भुगतान प्रारंभ",
        badgeTextEn = "Initiated",
        badgeTextHi = "प्रारंभ"
    ),
    PENDING_VERIFICATION(
        key = "pending_verification",
        labelEn = "Pending Verification",
        labelHi = "सत्यापन लंबित",
        badgeTextEn = "Pending Verification",
        badgeTextHi = "सत्यापन लंबित"
    ),
    PAID(
        key = "paid",
        labelEn = "Paid",
        labelHi = "भुगतान सफल",
        badgeTextEn = "Paid",
        badgeTextHi = "भुगतान सफल"
    ),
    FAILED(
        key = "failed",
        labelEn = "Failed",
        labelHi = "भुगतान अस्वीकृत",
        badgeTextEn = "Failed",
        badgeTextHi = "अस्वीकृत"
    ),
    EXPIRED(
        key = "expired",
        labelEn = "Expired",
        labelHi = "समय समाप्त",
        badgeTextEn = "Expired",
        badgeTextHi = "समय समाप्त"
    ),
    REFUNDED(
        key = "refunded",
        labelEn = "Refunded",
        labelHi = "रिफंड किया गया",
        badgeTextEn = "Refunded",
        badgeTextHi = "रिफंड"
    ),
    PARTIALLY_REFUNDED(
        key = "partially_refunded",
        labelEn = "Partially Refunded",
        labelHi = "आंशिक रिफंड",
        badgeTextEn = "Partial Refund",
        badgeTextHi = "आंशिक रिफंड"
    ),
    UNPAID(
        key = "unpaid",
        labelEn = "Unpaid",
        labelHi = "भुगतान बाकी",
        badgeTextEn = "Unpaid",
        badgeTextHi = "बाकी"
    );

    fun isVerifiedPaid(): Boolean = this == PAID

    companion object {
        fun fromKey(rawKey: String): PaymentStatusType {
            val clean = rawKey.trim().lowercase()
            return when (clean) {
                "verified", "paid", "success", "completed" -> PAID
                "pending_verification", "verifying", "pending" -> PENDING_VERIFICATION
                "initiated", "created" -> INITIATED
                "failed", "rejected", "declined" -> FAILED
                "expired", "timeout" -> EXPIRED
                "refunded" -> REFUNDED
                "partially_refunded", "partial_refund" -> PARTIALLY_REFUNDED
                else -> UNPAID
            }
        }
    }
}

enum class PaymentMethodType(
    val key: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val shortBadgeEn: String,
    val isRecommended: Boolean = false
) {
    UPI_QR(
        key = "upi_qr",
        titleEn = "UPI (Recommended)",
        titleHi = "UPI (अनुशंसित - QR और ऐप्स)",
        subtitleEn = "Scan Dynamic QR or pay with PhonePe, Google Pay, Paytm, BHIM",
        subtitleHi = "डायनामिक QR स्कैन करें या PhonePe, Google Pay, Paytm, BHIM से भुगतान करें",
        shortBadgeEn = "UPI",
        isRecommended = true
    ),
    UPI_INTENT(
        key = "upi_intent",
        titleEn = "Direct UPI App Intent",
        titleHi = "सीधे UPI ऐप से भुगतान",
        subtitleEn = "Open installed UPI app with pre-filled amount & order reference",
        subtitleHi = "राशि और ऑर्डर रेफरेंस के साथ सीधे UPI ऐप खोलें",
        shortBadgeEn = "UPI App"
    ),
    MANUAL_UPI(
        key = "manual_upi",
        titleEn = "UPI ID Transfer + UTR Verification",
        titleHi = "UPI ID ट्रांसफर + UTR सत्यापन",
        subtitleEn = "Pay to business UPI ID and submit 12-digit UTR / screenshot",
        subtitleHi = "व्यापारिक UPI ID पर भुगतान करें और 12-अंकीय UTR दर्ज करें",
        shortBadgeEn = "Manual UPI"
    );

    companion object {
        fun fromKey(rawKey: String): PaymentMethodType {
            val clean = rawKey.trim().lowercase()
            return entries.firstOrNull { it.key == clean } ?: UPI_QR
        }
    }
}

/**
 * Shared business payment & receipt configuration stored in `/settings/payment_config`.
 * Managed by authorized admins and read by Android & Web clients.
 */
@IgnoreExtraProperties
data class PaymentSettingsConfig(
    val tenantId: String = TENANT_ID_ADITYA,
    val upiId: String = "adityaonlinecenter@okaxis",
    val payeeDisplayName: String = "Aditya Online Center",
    val merchantCode: String = "0000",
    val qrEnabled: Boolean = true,
    val upiIntentEnabled: Boolean = true,
    val manualUpiEnabled: Boolean = true,
    val defaultGovernmentFeeNoteEn: String = "Final amount may vary as per government portal charges.",
    val defaultGovernmentFeeNoteHi: String = "सरकारी पोर्टल शुल्क के अनुसार अंतिम राशि भिन्न हो सकती है।",
    val paymentInstructionsEn: String = "After payment, submit your 12-digit UPI Ref/UTR number. Your order and digital receipt are confirmed once payment is verified.",
    val paymentInstructionsHi: String = "भुगतान के बाद अपना 12-अंकीय UPI Ref/UTR नंबर दर्ज करें। सत्यापन के बाद आपकी डिजिटल रसीद जारी की जाएगी।",
    val receiptPrefix: String = "AOC-R",
    val receiptFooterEn: String = "Thank you for choosing Aditya Online Center, Kateya, Gopalganj (Bihar).",
    val receiptFooterHi: String = "आदित्य ऑनलाइन सेंटर, कटेया, गोपालगंज (बिहार) को चुनने के लिए धन्यवाद।",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Pricing & service metadata helper for the 10-screen payment flow.
 */
data class ServicePaymentBreakdown(
    val serviceCharge: Int,
    val governmentFeeApproxMin: Int,
    val governmentFeeApproxMax: Int,
    val governmentFeeApplied: Int,
    val additionalCharges: Int,
    val taxAmount: Int,
    val discountAmount: Int,
    val couponCode: String,
    val finalPayableAmount: Int,
    val governmentFeeRangeLabel: String,
    val includedFeaturesEn: List<String>,
    val includedFeaturesHi: List<String>
) {
    companion object {
        fun calculateForService(
            service: ServiceItem,
            discountAmount: Int = 0,
            couponCode: String = "",
            additionalCharges: Int = 0,
            governmentFeeApplied: Int = 0
        ): ServicePaymentBreakdown {
            val basePrice = service.price.toInt().coerceAtLeast(0)
            val isGovOrForm = service.category in setOf("government_schemes", "education_services", "online_form_filling", "aadhaar_services", "pan_card", "voter_id", "passport")
            val govFeeMax = when (service.category) {
                "passport" -> 1500
                "pan_card" -> 107
                "aadhaar_services" -> 50
                else -> if (isGovOrForm) 100 else 0
            }
            val rangeLabel = if (govFeeMax > 0) "₹0 - ₹$govFeeMax" else "₹0"
            val subtotal = (basePrice + governmentFeeApplied + additionalCharges).coerceAtLeast(0)
            val safeDiscount = discountAmount.coerceIn(0, subtotal)
            val finalPayable = (subtotal - safeDiscount).coerceAtLeast(0)

            return ServicePaymentBreakdown(
                serviceCharge = basePrice,
                governmentFeeApproxMin = 0,
                governmentFeeApproxMax = govFeeMax,
                governmentFeeApplied = governmentFeeApplied,
                additionalCharges = additionalCharges,
                taxAmount = 0,
                discountAmount = safeDiscount,
                couponCode = couponCode,
                finalPayableAmount = finalPayable,
                governmentFeeRangeLabel = rangeLabel,
                includedFeaturesEn = listOf(
                    "Form filling with correct details",
                    "Document verification",
                    "Portal submission",
                    "Application number sharing",
                    "Status tracking support"
                ),
                includedFeaturesHi = listOf(
                    "सही विवरण के साथ फॉर्म भरना",
                    "दस्तावेज़ सत्यापन (Document Check)",
                    "पोर्टल पर सुरक्षित सबमिशन",
                    "आवेदन संख्या (Application No.) साझा करना",
                    "स्टेटस ट्रैकिंग सहायता"
                )
            )
        }
    }
}

/**
 * Firestore document stored in `/payments/{paymentId}`.
 * Tracks full payment lifecycle, itemized charges, manual UTR claim, admin verification,
 * digital receipt number (`AOC-R-YYYYMMDD-XXX`), and refund state.
 */
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val paymentId: String = "",
    val tenantId: String = TENANT_ID_ADITYA,
    val orderId: String = "",
    val orderNumber: String = "",
    val receiptNumber: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceId: String = "",
    val serviceTitle: String = "",
    val serviceCategory: String = "",
    val serviceCharge: Int = 0,
    val governmentFee: Int = 0,
    val governmentFeeNote: String = "₹0 - ₹100",
    val additionalCharges: Int = 0,
    val taxAmount: Int = 0,
    val discountAmount: Int = 0,
    val couponCode: String = "",
    val finalPayableAmount: Int = 0,
    val paymentMethod: String = PaymentMethodType.UPI_QR.key,
    val upiIdUsed: String = "adityaonlinecenter@okaxis",
    val transactionReference: String = "",
    val paymentTimestampText: String = "",
    val screenshotPath: String = "",
    val paymentStatus: String = PaymentStatusType.INITIATED.key,
    val orderStatusSnapshot: String = OrderStatusCatalog.ORDER_RECEIVED.key,
    val verificationNote: String = "",
    val verifiedByUid: String = "",
    val verifiedByEmail: String = "",
    val verifiedAt: Timestamp? = null,
    val refundAmount: Int = 0,
    val refundReason: String = "",
    val idempotencyKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectiveId: String
        get() = paymentId.ifBlank { id }

    val parsedStatus: PaymentStatusType
        get() = PaymentStatusType.fromKey(paymentStatus)

    val parsedMethod: PaymentMethodType
        get() = PaymentMethodType.fromKey(paymentMethod)

    fun documentTitle(isHindi: Boolean = false): String = when (parsedStatus) {
        PaymentStatusType.PAID -> if (isHindi) "भुगतान रसीद" else "Paid Receipt"
        else -> if (isHindi) "भुगतान विवरण" else "Payment Summary"
    }

    fun formattedDateTime(): String {
        if (paymentTimestampText.isNotBlank()) return paymentTimestampText
        val ts = verifiedAt ?: updatedAt ?: createdAt
        return if (ts != null) {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.US)
            sdf.format(ts.toDate())
        } else {
            "—"
        }
    }

    fun formattedMethodDisplay(): String {
        return when (parsedMethod) {
            PaymentMethodType.UPI_QR, PaymentMethodType.UPI_INTENT, PaymentMethodType.MANUAL_UPI ->
                if (upiIdUsed.isBlank()) "UPI" else "UPI ($upiIdUsed)"
        }
    }
}

object PaymentNotificationBuilder {
    fun buildPaymentNotification(
        orderNumber: String,
        serviceTitle: String,
        amount: Int,
        newStatus: PaymentStatusType,
        receiptNumber: String,
        adminNote: String = ""
    ): Pair<String, String> {
        val cleanOrder = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val title = when (newStatus) {
            PaymentStatusType.PAID -> "Payment Confirmed: ₹$amount ($cleanOrder)"
            PaymentStatusType.PENDING_VERIFICATION -> "Payment Under Verification ($cleanOrder)"
            PaymentStatusType.FAILED -> "Payment Verification Failed ($cleanOrder)"
            PaymentStatusType.REFUNDED, PaymentStatusType.PARTIALLY_REFUNDED -> "Refund Processed ($cleanOrder)"
            else -> "Payment Update ($cleanOrder)"
        }
        val baseBody = when (newStatus) {
            PaymentStatusType.PAID ->
                "Your payment of ₹$amount for $serviceTitle ($cleanOrder) has been verified! Digital Receipt $receiptNumber is now ready to download."
            PaymentStatusType.PENDING_VERIFICATION ->
                "We received your UPI payment claim of ₹$amount for $serviceTitle ($cleanOrder). Our desk is verifying your UTR reference."
            PaymentStatusType.FAILED ->
                "Your payment claim for $serviceTitle ($cleanOrder) could not be verified. Please check your UTR reference or contact support."
            PaymentStatusType.REFUNDED, PaymentStatusType.PARTIALLY_REFUNDED ->
                "A refund update has been recorded for $serviceTitle ($cleanOrder)."
            else ->
                "Payment status for $serviceTitle ($cleanOrder) updated to ${newStatus.labelEn}."
        }
        val fullMessage = if (adminNote.isNotBlank()) {
            "$baseBody Note: ${adminNote.trim()}"
        } else {
            baseBody
        }
        return title to fullMessage
    }

    fun generateReceiptNumber(orderNumber: String, prefix: String = "AOC-R"): String {
        val digits = orderNumber.filter { it.isDigit() }
        val datePart = if (digits.length >= 8) {
            digits.take(8)
        } else {
            java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        }
        val suffix = if (digits.length >= 3) {
            digits.takeLast(3)
        } else {
            ((kotlin.math.abs(orderNumber.hashCode()) % 900) + 100).toString()
        }
        return "$prefix-$datePart-$suffix"
    }

    fun generateOrderNumber(): String {
        val datePart = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val suffix = ((System.currentTimeMillis() % 900000L) + 100000L).toString().takeLast(6)
        return "AOC$datePart$suffix"
    }
}

object DefaultPaymentSeed {
    fun initialPaymentsForUser(
        userId: String,
        customerName: String = "Rohan Kumar",
        customerPhone: String = "9876543210",
        customerEmail: String = "customer@adityaonline.in"
    ): List<PaymentRecord> {
        val safeUid = userId.ifBlank { "customer_session" }
        val safeName = customerName.ifBlank { "Rohan Kumar" }
        val safePhone = customerPhone.ifBlank { "9876543210" }
        return listOf(
            PaymentRecord(
                id = "pay_seed_scholarship_$safeUid",
                paymentId = "pay_seed_scholarship_$safeUid",
                tenantId = TENANT_ID_ADITYA,
                orderId = "ord_seed_scholarship_$safeUid",
                orderNumber = "AOC202610311234",
                receiptNumber = "AOC-R-20261031-001",
                userId = safeUid,
                customerName = safeName,
                customerPhone = safePhone,
                customerEmail = customerEmail,
                serviceId = "svc_scholarship_form",
                serviceTitle = "Bihar Scholarship Form",
                serviceCategory = "education_services",
                serviceCharge = 150,
                governmentFee = 0,
                governmentFeeNote = "₹0 - ₹100",
                additionalCharges = 0,
                taxAmount = 0,
                discountAmount = 0,
                couponCode = "",
                finalPayableAmount = 150,
                paymentMethod = PaymentMethodType.UPI_QR.key,
                upiIdUsed = "adityaonlinecenter@okaxis",
                transactionReference = "T261031094125",
                paymentTimestampText = "31 Oct 2026, 09:41 AM",
                screenshotPath = "",
                paymentStatus = PaymentStatusType.PAID.key,
                orderStatusSnapshot = OrderStatusCatalog.ORDER_RECEIVED.key,
                verificationNote = "Verified via Axis Merchant UPI statement",
                verifiedByUid = "admin_aditya",
                verifiedByEmail = PRIMARY_ADMIN_EMAIL,
                verifiedAt = Timestamp.now(),
                refundAmount = 0,
                refundReason = "",
                idempotencyKey = "idem_seed_scholarship_$safeUid",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
    }
}



