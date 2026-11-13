package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CenterContactConfig
import com.example.data.model.ServiceItem
import com.example.data.model.WhatsAppOrderHelper
import com.example.ui.theme.BlueToPurpleGradientBrush
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.PurpleToCyanGradientBrush
import com.example.ui.theme.RoyalBlueAccent
import com.example.ui.theme.StatusVerifiedGreen
import com.example.ui.theme.VividViolet
import kotlinx.coroutines.delay

val WhatsAppBrandGreen = Color(0xFF25D366)

fun launchExternalUriSafely(context: Context, uriString: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

/**
 * Deep Blue-Black glassmorphic card surface with restrained translucency over the midnight navy backdrop.
 */
@Composable
fun glassCardContainerColor(alpha: Float = 0.82f): Color =
    MaterialTheme.colorScheme.surface.copy(alpha = alpha)

fun glassSurfaceOverlayBrush(
    topHighlightAlpha: Float = 0.09f,
    accentTint: Color = ElectricBlueBright,
    accentAlpha: Float = 0.10f
): Brush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = topHighlightAlpha),
        ElectricBlue.copy(alpha = 0.04f),
        accentTint.copy(alpha = accentAlpha)
    )
)

fun glassSpecularBorderBrush(
    primaryAccent: Color = ElectricBlueBright,
    secondaryAccent: Color = VividViolet
): Brush = Brush.linearGradient(
    colors = listOf(
        ElectricCyan.copy(alpha = 0.55f),
        primaryAccent.copy(alpha = 0.62f),
        secondaryAccent.copy(alpha = 0.58f)
    )
)

/**
 * Reusable Blue-to-Purple or Purple-to-Cyan Gradient Pill Button for primary futuristic CTAs.
 */
@Composable
fun FuturisticGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    usePurpleToCyan: Boolean = false,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val brush = if (!enabled) {
        Brush.horizontalGradient(
            listOf(
                Color(0xFF1E293B),
                Color(0xFF334155)
            )
        )
    } else if (usePurpleToCyan) {
        PurpleToCyanGradientBrush
    } else {
        BlueToPurpleGradientBrush
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .bounceClick()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush, shape = RoundedCornerShape(cornerRadius))
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            ElectricCyan.copy(alpha = if (enabled) 0.65f else 0.2f),
                            LuminousPurple.copy(alpha = if (enabled) 0.55f else 0.2f)
                        )
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Full-screen Midnight Navy background with soft Electric Blue, Vivid Violet, and Luminous Cyan
 * gradient lighting pools and a subtle architectural grid.
 */
@Composable
fun AmbientCyberGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val baseBg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawBehind {
                val w = size.width
                val h = size.height
                val maxDim = w.coerceAtLeast(h)

                // Static top-left Electric Blue & Luminous Cyan radial glow (drawn once, zero per-frame invalidation)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = 0.24f),
                            ElectricCyan.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(x = w * 0.22f, y = h * 0.12f),
                        radius = maxDim * 0.52f
                    ),
                    radius = maxDim * 0.52f,
                    center = Offset(x = w * 0.22f, y = h * 0.12f)
                )

                // Static mid-right Vivid Violet & Purple ambient lighting
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VividViolet.copy(alpha = 0.20f),
                            LuminousPurple.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(x = w * 0.80f, y = h * 0.44f),
                        radius = maxDim * 0.48f
                    ),
                    radius = maxDim * 0.48f,
                    center = Offset(x = w * 0.80f, y = h * 0.44f)
                )
            }
    ) {
        content()
    }
}

/**
 * Luminous futuristic service icon badge with subtle neon edge border and deep navy glass backing.
 */
@Composable
fun Glowing3DIconBadge(
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 10.dp,
    contentDescription: String? = null,
    animateGlow: Boolean = false
) {
    val effectiveRadius = if (cornerRadius > 0.dp) cornerRadius else (size.value * 0.30f).dp
    val effectiveBoxSize = size.coerceIn(22.dp, 54.dp)
    val effectiveIconSize = iconSize.coerceIn(13.dp, (effectiveBoxSize.value * 0.62f).dp)

    Surface(
        modifier = modifier.size(effectiveBoxSize),
        shape = RoundedCornerShape(effectiveRadius),
        color = accentColor.copy(alpha = if (animateGlow) 0.22f else 0.14f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = if (animateGlow) 0.70f else 0.40f),
                    accentColor.copy(alpha = if (animateGlow) 0.85f else 0.55f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = accentColor,
                modifier = Modifier.size(effectiveIconSize)
            )
        }
    }
}

/**
 * Lightweight pass-through modifier so touch events are never intercepted during LazyColumn scrolling.
 */
fun Modifier.bounceClick(scaleDown: Float = 0.95f): Modifier = this

/**
 * Zero-delay container for list/grid items so LazyColumn scrolling remains instant and smooth.
 */
@Composable
fun StaggeredEntranceItem(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

/**
 * Luminous status indicator dot for live Firestore sync and active order stages.
 */
@Composable
fun PulsingDotIndicator(
    color: Color,
    dotSize: Dp = 8.dp
) {
    Box(
        modifier = Modifier
            .size(dotSize)
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * Official Aditya Online Center Brand Logo Emblem using the uploaded custom artwork
 * (`R.drawable.aditya_brand_logo`) framed in a deep midnight-navy glass badge with a subtle neon edge.
 */
@Composable
fun AdityaBrandEmblem(
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp
) {
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color(0xFF070D1F),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = 0.75f),
                    ElectricBlueBright.copy(alpha = 0.65f),
                    LuminousPurple.copy(alpha = 0.75f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = 0.28f),
                            Color(0xFF070D1F)
                        )
                    )
                )
                .padding((size.value * 0.06f).dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.aditya_brand_logo),
                contentDescription = "Aditya Online Center Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Glassmorphic Business Contact Card ("Connect With Me").
 * Displays the existing business logo, real online/open status indicator, configured WhatsApp,
 * support email, business address, admin-only Edit button, and 3 evenly sized action buttons
 * (WhatsApp, Call Now, Email) that wrap gracefully on narrow screens.
 */
@Composable
fun ConnectWithMeCard(
    contactConfig: CenterContactConfig,
    isHindi: Boolean,
    modifier: Modifier = Modifier,
    showSocialLinks: Boolean = true,
    onEditContactsClick: (() -> Unit)? = null,
    onContactActionTriggered: ((actionType: String, targetUri: String) -> Unit)? = null
) {
    val context = LocalContext.current
    var missingContactMessage by remember(contactConfig) { mutableStateOf<String?>(null) }

    val hasValidBusinessChannel = remember(contactConfig) {
        contactConfig.normalizedWhatsAppPhone().isNotBlank() ||
            contactConfig.normalizedDialPhone().isNotBlank() ||
            contactConfig.email.isNotBlank()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("connect_with_me_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF071226).copy(alpha = 0.94f)),
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    ElectricCyan,
                    ElectricBlueBright,
                    LuminousPurple
                )
            )
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    glassSurfaceOverlayBrush(
                        topHighlightAlpha = 0.09f,
                        accentTint = ElectricBlueBright,
                        accentAlpha = 0.12f
                    )
                )
                .padding(16.dp)
        ) {
            val isNarrowCard = maxWidth < 330.dp
            val emblemSize = if (isNarrowCard) 54.dp else 68.dp

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    AdityaBrandEmblem(
                        size = emblemSize,
                        cornerRadius = 16.dp
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (hasValidBusinessChannel) {
                                    PulsingDotIndicator(color = StatusVerifiedGreen, dotSize = 8.dp)
                                }
                                Text(
                                    text = if (isHindi) {
                                        "मुझसे जुड़ें • ${contactConfig.centerName.ifBlank { "आदित्य ऑनलाइन सेंटर" }}"
                                    } else {
                                        "Connect With Me • ${contactConfig.centerName.ifBlank { "Aditya Online Center" }}"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (onEditContactsClick != null) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    onClick = onEditContactsClick,
                                    shape = RoundedCornerShape(50),
                                    color = VividViolet.copy(alpha = 0.24f),
                                    border = BorderStroke(1.dp, LuminousPurple.copy(alpha = 0.75f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .bounceClick()
                                        .testTag("edit_connect_details_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isHindi) "बदलें" else "Edit",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        if (contactConfig.whatsappNumber.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = null,
                                    tint = NeonOrange,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "WhatsApp: +91 ${contactConfig.whatsappNumber.trim()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (contactConfig.email.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = LuminousPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = contactConfig.email.trim(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (contactConfig.location.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = contactConfig.location.trim(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (missingContactMessage != null) {
                    Surface(
                        color = NeonOrange.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonOrange.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_missing_feedback_text")
                    ) {
                        Text(
                            text = missingContactMessage!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonOrange,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                val handleWhatsAppClick = {
                    val rawDigits = contactConfig.whatsappNumber.filter { it.isDigit() }
                    if (rawDigits.length < 10) {
                        missingContactMessage = if (isHindi) {
                            "व्हाट्सएप नंबर उपलब्ध नहीं है। कृपया एडमिन सेटिंग्स में नंबर जोड़ें।"
                        } else {
                            "WhatsApp number is not configured yet."
                        }
                    } else {
                        missingContactMessage = null
                        val url = WhatsAppOrderHelper.buildDirectChatUrl(contactConfig, isHindi)
                        onContactActionTriggered?.invoke("whatsapp", url)
                        launchExternalUriSafely(context, url)
                    }
                }

                val handleCallClick = {
                    val rawPhone = contactConfig.phoneNumber.ifBlank { contactConfig.whatsappNumber }.filter { it.isDigit() }
                    if (rawPhone.length < 10) {
                        missingContactMessage = if (isHindi) {
                            "कॉलिंग नंबर उपलब्ध नहीं है।"
                        } else {
                            "Calling phone number is not configured yet."
                        }
                    } else {
                        missingContactMessage = null
                        val telUri = "tel:${contactConfig.normalizedDialPhone()}"
                        onContactActionTriggered?.invoke("call", telUri)
                        launchExternalUriSafely(context, telUri)
                    }
                }

                val handleEmailClick = {
                    val cleanEmail = contactConfig.email.trim()
                    if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                        missingContactMessage = if (isHindi) {
                            "सहायता ईमेल पता उपलब्ध नहीं है।"
                        } else {
                            "Support email address is not configured yet."
                        }
                    } else {
                        missingContactMessage = null
                        val mailUri = "mailto:$cleanEmail"
                        onContactActionTriggered?.invoke("email", mailUri)
                        launchExternalUriSafely(context, mailUri)
                    }
                }

                if (isNarrowCard) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BusinessContactActionButton(
                                label = if (isHindi) "व्हाट्सएप" else "WhatsApp",
                                subtitle = if (isHindi) "चैट करें" else "Chat Now",
                                icon = Icons.AutoMirrored.Filled.Chat,
                                gradientColors = listOf(Color(0xFF0A4D2E), Color(0xFF15803D)),
                                accentColor = WhatsAppBrandGreen,
                                testTag = "connect_whatsapp_button",
                                onClick = handleWhatsAppClick,
                                modifier = Modifier.weight(1f)
                            )
                            BusinessContactActionButton(
                                label = if (isHindi) "कॉल करें" else "Call Now",
                                subtitle = if (isHindi) "तुरंत कॉल" else "Tap to Call",
                                icon = Icons.Default.Call,
                                gradientColors = listOf(Color(0xFF0B3B75), Color(0xFF1D4ED8)),
                                accentColor = ElectricCyan,
                                testTag = "connect_call_button",
                                onClick = handleCallClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        BusinessContactActionButton(
                            label = if (isHindi) "ईमेल" else "Email",
                            subtitle = if (isHindi) "मेल भेजें" else "Send Mail",
                            icon = Icons.Default.Email,
                            gradientColors = listOf(Color(0xFF4C1D95), Color(0xFF9333EA)),
                            accentColor = LuminousPurple,
                            testTag = "connect_email_button",
                            onClick = handleEmailClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BusinessContactActionButton(
                            label = if (isHindi) "व्हाट्सएप" else "WhatsApp",
                            subtitle = if (isHindi) "चैट करें" else "Chat Now",
                            icon = Icons.AutoMirrored.Filled.Chat,
                            gradientColors = listOf(Color(0xFF0A4D2E), Color(0xFF15803D)),
                            accentColor = WhatsAppBrandGreen,
                            testTag = "connect_whatsapp_button",
                            onClick = handleWhatsAppClick,
                            modifier = Modifier.weight(1f)
                        )
                        BusinessContactActionButton(
                            label = if (isHindi) "कॉल करें" else "Call Now",
                            subtitle = if (isHindi) "तुरंत कॉल" else "Tap to Call",
                            icon = Icons.Default.Call,
                            gradientColors = listOf(Color(0xFF0B3B75), Color(0xFF1D4ED8)),
                            accentColor = ElectricCyan,
                            testTag = "connect_call_button",
                            onClick = handleCallClick,
                            modifier = Modifier.weight(1f)
                        )
                        BusinessContactActionButton(
                            label = if (isHindi) "ईमेल" else "Email",
                            subtitle = if (isHindi) "मेल भेजें" else "Send Mail",
                            icon = Icons.Default.Email,
                            gradientColors = listOf(Color(0xFF4C1D95), Color(0xFF9333EA)),
                            accentColor = LuminousPurple,
                            testTag = "connect_email_button",
                            onClick = handleEmailClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (showSocialLinks) {
                    HorizontalDivider(color = ElectricBlueBright.copy(alpha = 0.18f))

                    Text(
                        text = if (isHindi) "सोशल मीडिया और आधिकारिक प्रोफ़ाइल लिंक:" else "Social Media & Official Profiles:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SocialMediaBadgesRow(
                        contactConfig = contactConfig,
                        isHindi = isHindi
                    )
                }
            }
        }
    }
}

@Composable
private fun BusinessContactActionButton(
    label: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .minimumInteractiveComponentSize()
            .bounceClick()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(colors = gradientColors))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy((-1).dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    lineHeight = 11.sp,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Dedicated "Social Media & Official Profiles" glassmorphic card for the Profile & Help screen.
 * Displays modern vertical square-style social profile tiles in a 4-column row on >= 360.dp
 * (and a 2x2 grid on narrow < 360.dp screens) for Instagram, Facebook, YouTube, and Telegram.
 */
@Composable
fun SocialMediaOfficialProfilesCard(
    contactConfig: CenterContactConfig,
    isHindi: Boolean,
    modifier: Modifier = Modifier,
    onSocialProfileClicked: ((platform: String, url: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val enabledSocialLinks = remember(contactConfig) {
        contactConfig.parsedSocialLinks()
            .filter { it.enabled && it.url.isNotBlank() }
            .sortedBy { it.sortOrder }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("social_media_profiles_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF071226).copy(alpha = 0.94f)),
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    ElectricCyan,
                    ElectricBlueBright,
                    VividViolet
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    glassSurfaceOverlayBrush(
                        topHighlightAlpha = 0.08f,
                        accentTint = VividViolet,
                        accentAlpha = 0.11f
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ElectricBlue.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isHindi) "सोशल मीडिया और आधिकारिक प्रोफ़ाइल" else "Social Media & Official Profiles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = if (isHindi) {
                            "नवीनतम अपडेट और महत्वपूर्ण सूचनाओं के लिए सोशल मीडिया पर हमसे जुड़ें।"
                        } else {
                            "Follow us on social media for latest updates & important notices."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            if (enabledSocialLinks.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("social_links_empty_state")
                ) {
                    Text(
                        text = if (isHindi) {
                            "कोई सोशल मीडिया प्रोफ़ाइल लिंक कॉन्फ़िगर नहीं किया गया है।"
                        } else {
                            "No official social media profiles are currently configured."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                val primaryPlatformsOrder = listOf("instagram", "facebook", "youtube", "telegram")
                val primaryLinks = remember(enabledSocialLinks) {
                    val matched = primaryPlatformsOrder.mapNotNull { key ->
                        enabledSocialLinks.firstOrNull { it.platform.trim().lowercase().contains(key) }
                    }
                    if (matched.isNotEmpty()) matched else enabledSocialLinks.take(4)
                }
                val extraLinks = remember(enabledSocialLinks, primaryLinks) {
                    enabledSocialLinks.filterNot { link -> primaryLinks.any { it.id == link.id && it.platform == link.platform } }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columnsCount = if (maxWidth >= 325.dp && primaryLinks.size == 4) 4 else 2
                    val rows = primaryLinks.chunked(columnsCount)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { link ->
                                    val keyLower = link.platform.trim().lowercase()
                                    val (iconVec, badgeBrush, borderAccent, tagKey) = when {
                                        keyLower.contains("instagram") -> QuadrupleSocialStyle(
                                            icon = Icons.Default.PhotoCamera,
                                            badgeBrush = Brush.linearGradient(
                                                colors = listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
                                            ),
                                            borderAccent = Color(0xFFE1306C),
                                            testTag = "social_link_instagram"
                                        )
                                        keyLower.contains("facebook") -> QuadrupleSocialStyle(
                                            icon = Icons.Default.People,
                                            badgeBrush = Brush.linearGradient(
                                                colors = listOf(Color(0xFF1877F2), Color(0xFF0C5DC7))
                                            ),
                                            borderAccent = ElectricBlueBright,
                                            testTag = "social_link_facebook"
                                        )
                                        keyLower.contains("youtube") -> QuadrupleSocialStyle(
                                            icon = Icons.Default.OndemandVideo,
                                            badgeBrush = Brush.linearGradient(
                                                colors = listOf(Color(0xFFFF0033), Color(0xFFCC0000))
                                            ),
                                            borderAccent = Color(0xFFF43F5E),
                                            testTag = "social_link_youtube"
                                        )
                                        keyLower.contains("telegram") -> QuadrupleSocialStyle(
                                            icon = Icons.AutoMirrored.Filled.Send,
                                            badgeBrush = Brush.linearGradient(
                                                colors = listOf(Color(0xFF2AABEE), Color(0xFF229ED9))
                                            ),
                                            borderAccent = ElectricCyan,
                                            testTag = "social_link_telegram"
                                        )
                                        else -> QuadrupleSocialStyle(
                                            icon = Icons.Default.Language,
                                            badgeBrush = Brush.linearGradient(
                                                colors = listOf(ElectricBlue, VividViolet)
                                            ),
                                            borderAccent = ElectricCyan,
                                            testTag = "social_link_${keyLower.replace(" ", "_")}"
                                        )
                                    }
                                    val displayLabel = link.label.ifBlank { link.platform }

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(92.dp)
                                            .minimumInteractiveComponentSize()
                                            .bounceClick(scaleDown = 0.95f)
                                            .clickable {
                                                onSocialProfileClicked?.invoke(link.platform, link.url)
                                                launchExternalUriSafely(context, link.url)
                                            }
                                            .testTag(tagKey),
                                        color = Color(0xFF0A162E),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(
                                            width = 1.2.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    borderAccent.copy(alpha = 0.85f),
                                                    ElectricCyan.copy(alpha = 0.45f)
                                                )
                                            )
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 6.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(badgeBrush),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconVec,
                                                    contentDescription = displayLabel,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Text(
                                                text = displayLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (rowItems.size < columnsCount) {
                                    repeat(columnsCount - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        if (extraLinks.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                extraLinks.forEach { link ->
                                    val keyLower = link.platform.trim().lowercase()
                                    val (iconVec, accentColor, tagKey) = when {
                                        keyLower.contains("github") -> Triple(Icons.Default.Code, LuminousPurple, "social_link_github")
                                        keyLower.contains("web") -> Triple(Icons.Default.Language, ElectricBlueBright, "social_link_website")
                                        else -> Triple(Icons.Default.Language, ElectricCyan, "social_link_${keyLower.replace(" ", "_")}")
                                    }
                                    val displayLabel = if (keyLower == "website" && isHindi) "वेबसाइट" else link.label.ifBlank { link.platform }
                                    SocialProfileBadge(
                                        label = displayLabel,
                                        icon = iconVec,
                                        accentColor = accentColor,
                                        testTag = tagKey,
                                        onClick = {
                                            onSocialProfileClicked?.invoke(link.platform, link.url)
                                            launchExternalUriSafely(context, link.url)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuadrupleSocialStyle(
    val icon: ImageVector,
    val badgeBrush: Brush,
    val borderAccent: Color,
    val testTag: String
)

@Composable
fun SocialMediaBadgesRow(
    contactConfig: CenterContactConfig,
    isHindi: Boolean
) {
    val context = LocalContext.current
    val enabledSocialLinks = remember(contactConfig) {
        contactConfig.parsedSocialLinks().filter { it.enabled && it.url.isNotBlank() }.sortedBy { it.sortOrder }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        enabledSocialLinks.forEach { link ->
            val keyLower = link.platform.trim().lowercase()
            val (iconVec, accentColor, tagKey) = when {
                keyLower.contains("instagram") -> Triple(Icons.Default.PhotoCamera, LuminousPurple, "social_link_instagram")
                keyLower.contains("facebook") -> Triple(Icons.Default.People, ElectricBlueBright, "social_link_facebook")
                keyLower.contains("youtube") -> Triple(Icons.Default.OndemandVideo, Color(0xFFF43F5E), "social_link_youtube")
                keyLower.contains("telegram") -> Triple(Icons.AutoMirrored.Filled.Send, ElectricCyan, "social_link_telegram")
                keyLower.contains("whatsapp") -> Triple(Icons.AutoMirrored.Filled.Chat, WhatsAppBrandGreen, "social_link_whatsapp")
                keyLower.contains("github") -> Triple(Icons.Default.Code, ElectricCyan, "social_link_github")
                keyLower.contains("web") -> Triple(Icons.Default.Language, ElectricBlueBright, "social_link_website")
                else -> Triple(Icons.Default.Language, ElectricCyan, "social_link_${keyLower.replace(" ", "_")}")
            }
            val displayLabel = if (keyLower == "website" && isHindi) "वेबसाइट" else link.label.ifBlank { link.platform }

            SocialProfileBadge(
                label = displayLabel,
                icon = iconVec,
                accentColor = accentColor,
                testTag = tagKey,
                onClick = { launchExternalUriSafely(context, link.url) }
            )
        }
    }
}

@Composable
private fun SocialProfileBadge(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .bounceClick(scaleDown = 0.93f)
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = accentColor.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = 0.45f),
                    accentColor.copy(alpha = 0.80f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Glowing3DIconBadge(
                icon = icon,
                accentColor = accentColor,
                size = 26.dp,
                iconSize = 14.dp,
                cornerRadius = 8.dp
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

enum class QuickMenuDialogSection {
    CONTACT_ME,
    SOCIAL_MEDIA,
    ORDER_SERVICES,
    ADMIN_PANEL
}

/**
 * Glassmorphic dialog opened from the Top-Right 3-Dot Menu for:
 * - Contact Me
 * - Social Media Profiles
 * - Order Services (WhatsApp / Online)
 * - Admin Panel
 */
@Composable
fun TopBarQuickMenuModalDialog(
    section: QuickMenuDialogSection,
    contactConfig: CenterContactConfig,
    services: List<ServiceItem>,
    isHindi: Boolean,
    isAdmin: Boolean,
    cloudDocCount: Int,
    onDismiss: () -> Unit,
    onEditContactsInProfile: () -> Unit,
    onSelectServiceForApply: (ServiceItem) -> Unit,
    onSelectServiceForWhatsApp: (ServiceItem) -> Unit,
    onAddNewServiceAsAdmin: () -> Unit,
    onSyncDefaultCatalogueAsAdmin: () -> Unit,
    onOpenOrdersManagement: () -> Unit,
    onOpenAdminDashboard: () -> Unit = {},
    onAdminGoogleLoginAndOpenDashboard: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val (icon, color, titleText) = when (section) {
                    QuickMenuDialogSection.CONTACT_ME -> Triple(
                        Icons.AutoMirrored.Filled.Chat,
                        ElectricCyan,
                        if (isHindi) "मुझसे संपर्क करें (Contact Me)" else "Contact Aditya Online Center"
                    )
                    QuickMenuDialogSection.SOCIAL_MEDIA -> Triple(
                        Icons.Default.PhotoCamera,
                        LuminousPurple,
                        if (isHindi) "सोशल मीडिया प्रोफ़ाइल" else "Social Media & Official Links"
                    )
                    QuickMenuDialogSection.ORDER_SERVICES -> Triple(
                        Icons.Default.ShoppingBag,
                        ElectricBlueBright,
                        if (isHindi) "सेवा ऑर्डर करें (Order Services)" else "Quick Order Services"
                    )
                    QuickMenuDialogSection.ADMIN_PANEL -> Triple(
                        Icons.Default.AdminPanelSettings,
                        ElectricCyan,
                        if (isHindi) "एडमिन पैनल (Admin Panel)" else "Admin Control Panel"
                    )
                }
                AdityaBrandEmblem(
                    size = 38.dp,
                    cornerRadius = 11.dp
                )
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (section) {
                    QuickMenuDialogSection.CONTACT_ME -> {
                        ConnectWithMeCard(
                            contactConfig = contactConfig,
                            isHindi = isHindi,
                            showSocialLinks = false,
                            onEditContactsClick = if (isAdmin) {
                                {
                                    onDismiss()
                                    onEditContactsInProfile()
                                }
                            } else {
                                null
                            }
                        )
                    }

                    QuickMenuDialogSection.SOCIAL_MEDIA -> {
                        Text(
                            text = if (isHindi) {
                                "हमारे आधिकारिक सोशल मीडिया अकाउंट और वेबसाइट से जुड़ने के लिए किसी भी बैज पर टैप करें:"
                            } else {
                                "Tap any badge below to visit our official social media profiles & web portal:"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SocialMediaBadgesRow(
                            contactConfig = contactConfig,
                            isHindi = isHindi
                        )
                        if (isAdmin) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onEditContactsInProfile()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isHindi) "प्रोफ़ाइल में सोशल लिंक संपादित करें" else "Customize Social Links in Profile",
                                    color = ElectricCyan
                                )
                            }
                        }
                    }

                    QuickMenuDialogSection.ORDER_SERVICES -> {
                        Text(
                            text = if (isHindi) {
                                "किसी भी सेवा को तुरंत व्हाट्सएप या ऑनलाइन फॉर्म से ऑर्डर करें:"
                            } else {
                                "Order any digital service directly via WhatsApp or online application form:"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        services.filter { it.active && !it.isArchived }.sortedBy { it.sortOrder }.forEach { svc ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = glassCardContainerColor(alpha = 0.85f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = glassSpecularBorderBrush(ElectricCyan, VividViolet)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = svc.localizedTitle(isHindi),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "₹${svc.price}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ElectricCyan
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                onDismiss()
                                                onSelectServiceForWhatsApp(svc)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, WhatsAppBrandGreen),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = null,
                                                tint = WhatsAppBrandGreen,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "WhatsApp",
                                                color = WhatsAppBrandGreen,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                        FuturisticGradientButton(
                                            onClick = {
                                                onDismiss()
                                                onSelectServiceForApply(svc)
                                            },
                                            cornerRadius = 12.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Text(
                                                text = if (isHindi) "आवेदन करें" else "Apply",
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    QuickMenuDialogSection.ADMIN_PANEL -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = glassCardContainerColor(alpha = 0.82f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!isAdmin) {
                                    Text(
                                        text = if (isHindi) {
                                            "एडमिन पैनल खोलने के लिए अपने अधिकृत एडमिन Google खाते से लॉग इन करें:"
                                        } else {
                                            "Sign in with your authorized Admin Google account to unlock the Admin Panel:"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FuturisticGradientButton(
                                        onClick = {
                                            onDismiss()
                                            onAdminGoogleLoginAndOpenDashboard()
                                        },
                                        cornerRadius = 12.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("menu_admin_google_login_btn")
                                    ) {
                                        Icon(Icons.Default.AccountCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "Google से एडमिन लॉग इन करें" else "Admin Login with Google",
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PulsingDotIndicator(color = StatusVerifiedGreen, dotSize = 8.dp)
                                        Text(
                                            text = if (isHindi) {
                                                "एडमिन कंट्रोल सक्रिय • $cloudDocCount क्लाउड सेवाएं"
                                            } else {
                                                "Admin Access Active • $cloudDocCount Cloud Services"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = StatusVerifiedGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    FuturisticGradientButton(
                                        onClick = {
                                            onDismiss()
                                            onOpenAdminDashboard()
                                        },
                                        cornerRadius = 12.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("menu_open_full_admin_dashboard_btn")
                                    ) {
                                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "पूर्ण एडमिन डैशबोर्ड खोलें" else "Open Advanced Admin Dashboard",
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            onDismiss()
                                            onAddNewServiceAsAdmin()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("menu_admin_add_service_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "नई सेवा जोड़ें (Add New Service)" else "Add New Service",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onSyncDefaultCatalogueAsAdmin()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ElectricCyan),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CloudSync,
                                            contentDescription = null,
                                            tint = ElectricCyan
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "डिफ़ॉल्ट कैटलॉग क्लाउड में सिंक करें" else "Sync Default Catalogue to Cloud",
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onOpenOrdersManagement()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, LuminousPurple),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ShoppingBag,
                                            contentDescription = null,
                                            tint = LuminousPurple
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "सभी ऑर्डर और भुगतान प्रबंधित करें" else "Manage Orders & Verify Payments",
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onEditContactsInProfile()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) "व्हाट्सएप और सोशल लिंक अपडेट करें" else "Update WhatsApp & Social Links",
                                            color = ElectricCyan
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isHindi) "बंद करें" else "Close",
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

/**
 * Modal dialog allowing any customer to order a service directly through WhatsApp
 * with their personal and service-specific details.
 */
@Composable
fun QuickWhatsAppOrderDialog(
    service: ServiceItem,
    contactConfig: CenterContactConfig,
    defaultName: String,
    defaultPhone: String,
    defaultAddress: String,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onOrderCreatedThroughWhatsApp: (
        customerName: String,
        customerPhone: String,
        detailsSummary: String
    ) -> Unit
) {
    val context = LocalContext.current
    var customerName by remember(defaultName) { mutableStateOf(defaultName) }
    var customerPhone by remember(defaultPhone) { mutableStateOf(defaultPhone) }
    var customerAddress by remember(defaultAddress) {
        mutableStateOf(defaultAddress.ifBlank { "Kateya, Gopalganj, Bihar" })
    }
    var serviceDetails by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Glowing3DIconBadge(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        accentColor = WhatsAppBrandGreen,
                        size = 36.dp,
                        iconSize = 18.dp,
                        animateGlow = true
                    )
                    Text(
                        text = if (isHindi) "व्हाट्सएप द्वारा ऑर्डर करें" else "Order via WhatsApp",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${service.localizedTitle(isHindi)} • ₹${service.price}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isHindi) {
                        "अपना विवरण भरें। 'व्हाट्सएप पर भेजें' दबाते ही आपका ऑर्डर दर्ज हो जाएगा और पूरा विवरण हमारे व्हाट्सएप (+91 ${contactConfig.whatsappNumber}) पर खुल जाएगा।"
                    } else {
                        "Fill in your details below. Tapping 'Send on WhatsApp' records your order and opens WhatsApp (+91 ${contactConfig.whatsappNumber}) with your complete application details."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = customerName,
                    onValueChange = {
                        customerName = it
                        validationMessage = null
                    },
                    label = { Text(if (isHindi) "आपका पूरा नाम *" else "Your Full Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_dialog_name_input")
                )

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { input ->
                        customerPhone = input.filter { it.isDigit() }.take(10)
                        validationMessage = null
                    },
                    label = { Text(if (isHindi) "10-अंकीय मोबाइल / व्हाट्सएप नंबर *" else "10-Digit Mobile / WhatsApp No. *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_dialog_phone_input")
                )

                OutlinedTextField(
                    value = customerAddress,
                    onValueChange = { customerAddress = it },
                    label = { Text(if (isHindi) "ग्राम / पता (कटेया, गोपालगंज)" else "Village / Address (Kateya, Bihar)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = serviceDetails,
                    onValueChange = {
                        serviceDetails = it
                        validationMessage = null
                    },
                    label = {
                        Text(
                            if (isHindi) "सेवा विवरण / आवश्यक जानकारी लिखें *"
                            else "Service Details / Requirements *"
                        )
                    },
                    placeholder = {
                        Text(
                            if (isHindi) "जैसे: योग्यता, प्रमाण-पत्र प्रकार या फॉर्म का नाम..."
                            else "e.g. Qualifications, Certificate type, Exam name..."
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_dialog_details_input")
                )

                AnimatedVisibility(visible = validationMessage != null) {
                    Text(
                        text = validationMessage ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerName.trim().length < 2) {
                        validationMessage = if (isHindi) "कृपया अपना नाम लिखें।" else "Please enter your full name."
                        return@Button
                    }
                    if (customerPhone.trim().length != 10) {
                        validationMessage = if (isHindi) "कृपया 10-अंकीय मोबाइल नंबर लिखें।" else "Please enter a valid 10-digit mobile number."
                        return@Button
                    }
                    val effectiveDetails = serviceDetails.trim().ifBlank {
                        if (isHindi) "व्हाट्सएप पर दस्तावेज़ और विवरण साझा किए जाएंगे"
                        else "Details & documents to be shared on WhatsApp chat"
                    }
                    val combinedSummary = "WhatsApp Order | Details: $effectiveDetails | Address: ${customerAddress.trim()}"
                    val waUrl = WhatsAppOrderHelper.buildServiceOrderWhatsAppUrl(
                        contactConfig = contactConfig,
                        service = service,
                        customerName = customerName.trim(),
                        customerPhone = customerPhone.trim(),
                        address = customerAddress.trim(),
                        serviceDetails = effectiveDetails,
                        isHindi = isHindi
                    )
                    onOrderCreatedThroughWhatsApp(
                        customerName.trim(),
                        customerPhone.trim(),
                        combinedSummary
                    )
                    launchExternalUriSafely(context, waUrl)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppBrandGreen,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .bounceClick()
                    .testTag("confirm_whatsapp_order_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "व्हाट्सएप पर भेजें" else "Send on WhatsApp",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        }
    )
}
