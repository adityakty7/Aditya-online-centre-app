package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ServiceItem

// These photos were shipped as catalogue or editor presets. Recognize them locally
// so existing Firestore documents also display the bundled artwork offline.
private val legacyPhotos = mapOf(
    "1586281380349-632531db7ed4" to R.drawable.cover_resume,
    "1517842645767-c639042777db" to R.drawable.cover_biodata,
    "1511285560929-80b456fea0bc" to R.drawable.cover_biodata,
    "1523240795612-9a054b0db644" to R.drawable.cover_scholarship,
    "1434030216411-0b793f4b4173" to R.drawable.cover_exam,
    "1554224155-8d04cb21cd6c" to R.drawable.cover_certificate,
    "1450101499163-c8848c66ca85" to R.drawable.cover_certificate,
    "1618005182384-a83a8bd57fbe" to R.drawable.cover_scan,
    "1568667256549-094345857637" to R.drawable.cover_scan,
    "1563013544-824ae1b704d3" to R.drawable.cover_pan,
    "1554224155-6726b3ff858f" to R.drawable.cover_pan
)

@DrawableRes
internal fun legacyServiceCover(url: String): Int? {
    val prefix = "https://images.unsplash.com/photo-"
    if (!url.startsWith(prefix)) return null
    return legacyPhotos[url.removePrefix(prefix).substringBefore('?')]
}

@DrawableRes
internal fun defaultServiceCover(service: ServiceItem): Int = when (service.id) {
    "svc_marriage_biodata" -> R.drawable.cover_biodata
    "svc_pan_assistance" -> R.drawable.cover_pan
    "svc_gov_exam_form" -> R.drawable.cover_exam
    else -> when (service.category.lowercase()) {
        "resume" -> R.drawable.cover_resume
        "certificate", "gov_schemes" -> R.drawable.cover_certificate
        "gov_form", "online_form_filling" -> R.drawable.cover_application
        "pdf_doc", "doc_print_scan" -> R.drawable.cover_scan
        "scholarship", "education_services" -> R.drawable.cover_scholarship
        "aadhaar_services" -> R.drawable.cover_aadhaar
        "pan_card" -> R.drawable.cover_pan
        "voter_id" -> R.drawable.cover_voter
        "passport" -> R.drawable.cover_passport
        "railway_ticket" -> R.drawable.cover_train
        "flight_ticket" -> R.drawable.cover_flight
        "bus_ticket" -> R.drawable.cover_bus
        else -> R.drawable.cover_folder
    }
}

@Composable
internal fun ServiceCoverImagePreview(
    service: ServiceItem,
    modifier: Modifier = Modifier,
    artworkScale: ContentScale = ContentScale.Crop
) {
    val url = service.imageUrl.trim()
    val preset = legacyServiceCover(url)
    val cover = painterResource(preset ?: defaultServiceCover(service))
    if (url.startsWith("data:image/")) {
        val bitmap = remember(url) {
            runCatching {
                val bytes = Base64.decode(url.substringAfter("base64,"), Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
        if (bitmap != null) {
            Image(bitmap, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
            return
        }
    }
    if (preset == null && url.startsWith("https://")) {
        AsyncImage(
            model = url,
            contentDescription = null,
            placeholder = cover,
            error = cover,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Image(cover, contentDescription = null, modifier = modifier, contentScale = artworkScale)
    }
}
