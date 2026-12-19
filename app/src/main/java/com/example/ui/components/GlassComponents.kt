package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import com.example.core.Formatters
import com.example.core.I18n
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors
import com.example.ui.theme.UchqunPalette
import kotlin.math.roundToInt

/**
 * Luminous Aurora Liquid Glass background that gently breathes unless calmMotion is enabled.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    wallpaperUri: String = "",
    imageLoader: ImageLoader? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val drift = if (prefs.features.calmMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "aurora")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(14000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "auroraDrift"
        )
        v
    }

    Box(modifier = modifier.fillMaxSize().background(uc.bgBase)) {
        if (wallpaperUri.isNotBlank() && imageLoader != null) {
            AsyncImage(
                model = wallpaperUri,
                imageLoader = imageLoader,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (uc.isDark) Color(0x99060B16) else Color(0x40FFFFFF))
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val alphaScale = if (uc.isDark) 0.26f else 0.19f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(uc.accent.copy(alpha = alphaScale), Color.Transparent),
                        center = Offset(w * (0.18f + 0.12f * drift), h * (0.10f + 0.06f * drift)),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * (0.18f + 0.12f * drift), h * (0.10f + 0.06f * drift)),
                    radius = w * 0.85f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(uc.accentSecondary.copy(alpha = alphaScale * 0.85f), Color.Transparent),
                        center = Offset(w * (0.88f - 0.1f * drift), h * (0.28f + 0.08f * drift)),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * (0.88f - 0.1f * drift), h * (0.28f + 0.08f * drift)),
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(uc.accent.copy(alpha = alphaScale * 0.55f), Color.Transparent),
                        center = Offset(w * (0.5f + 0.15f * drift), h * 0.92f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * (0.5f + 0.15f * drift), h * 0.92f),
                    radius = w * 0.75f
                )
            }
        }
        content()
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    strong: Boolean = false,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val uc = LocalUchqunColors.current
    val fill = if (strong) uc.glassStrong else uc.glassSurface
    val stroke = borderColor ?: uc.glassRim
    val base = modifier
        .clip(shape)
        .background(fill, shape)
        .border(BorderStroke(0.9.dp, stroke), shape)
    val interactive = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = interactive, content = content)
}

@Composable
fun UchqunAvatar(
    name: String,
    photoUrl: String?,
    imageLoader: ImageLoader,
    size: Dp = 48.dp,
    seed: String = name,
    isSaved: Boolean = false,
    storyRing: Boolean = false,
    storySeen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val uc = LocalUchqunColors.current
    val pair = UchqunPalette.AvatarPairs[Formatters.colorIndex(seed, UchqunPalette.AvatarPairs.size)]
    val ringPad = if (storyRing) 3.dp else 0.dp
    val ringBrush = if (storySeen) {
        Brush.linearGradient(listOf(uc.textMuted.copy(alpha = 0.45f), uc.textMuted.copy(alpha = 0.35f)))
    } else {
        Brush.linearGradient(listOf(uc.accent, uc.accentSecondary, Color(0xFFA855F7)))
    }

    Box(
        modifier = modifier
            .size(size + ringPad * 2)
            .then(
                if (storyRing) {
                    Modifier.border(BorderStroke(2.2.dp, ringBrush), CircleShape).padding(ringPad)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(pair.first, pair.second))),
            contentAlignment = Alignment.Center
        ) {
            if (isSaved) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.5f)
                )
            } else {
                Text(
                    text = Formatters.initials(name),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.34f).sp,
                    maxLines = 1
                )
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        imageLoader = imageLoader,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun ReadTicks(
    read: Boolean,
    tint: Color? = null,
    size: Dp = 15.dp,
    modifier: Modifier = Modifier
) {
    val uc = LocalUchqunColors.current
    Icon(
        imageVector = if (read) Icons.Rounded.DoneAll else Icons.Rounded.Check,
        contentDescription = if (read) "O‘qilgan" else "Yuborilgan",
        tint = tint ?: if (read) uc.tickRead else uc.tickSent,
        modifier = modifier.size(size)
    )
}

@Composable
fun UnreadBadge(
    count: Int,
    muted: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (count <= 0) return
    val uc = LocalUchqunColors.current
    Surface(
        modifier = modifier,
        color = if (muted) uc.unreadMuted else uc.unreadBadge,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = if (count > 999) "999+" else count.toString(),
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ToastBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uc = LocalUchqunColors.current
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        GlassSurface(
            strong = true,
            shape = RoundedCornerShape(999.dp),
            borderColor = uc.accent.copy(alpha = 0.35f),
            onClick = onDismiss,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Text(
                text = message.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = uc.textPrimary,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val uc = LocalUchqunColors.current
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(uc.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = uc.textPrimary,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = uc.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 4-digit PBKDF2 passcode overlay supporting unlock, setup (with confirmation), and vault access.
 */
@Composable
fun PinLockOverlay(
    mode: PinMode,
    lang: String,
    onVerify: suspend (String) -> Boolean,
    onSavePin: suspend (String) -> Unit,
    onSuccess: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val uc = LocalUchqunColors.current
    val haptics = LocalHapticFeedback.current
    var digits by remember { mutableStateOf("") }
    var firstEntry by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }
    var pendingCheck by remember { mutableStateOf(false) }

    val title = when {
        mode == PinMode.SETUP && firstEntry == null -> I18n.tr("new_pin", lang)
        mode == PinMode.SETUP && firstEntry != null -> I18n.tr("repeat_pin", lang)
        mode == PinMode.VAULT -> I18n.tr("hidden_chats", lang)
        else -> I18n.tr("enter_pin", lang)
    }

    LaunchedEffect(digits, pendingCheck) {
        if (digits.length == 4 && !pendingCheck) {
            pendingCheck = true
            when (mode) {
                PinMode.SETUP -> {
                    if (firstEntry == null) {
                        firstEntry = digits
                        digits = ""
                    } else if (firstEntry == digits) {
                        onSavePin(digits)
                        onSuccess()
                    } else {
                        errorText = I18n.tr("pin_mismatch", lang)
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        repeat(3) {
                            shakeOffset.animateTo(18f, tween(45))
                            shakeOffset.animateTo(-18f, tween(45))
                        }
                        shakeOffset.animateTo(0f, tween(45))
                        digits = ""
                        firstEntry = null
                    }
                }
                PinMode.UNLOCK, PinMode.VAULT -> {
                    val ok = onVerify(digits)
                    if (ok) {
                        onSuccess()
                    } else {
                        errorText = I18n.tr("pin_wrong", lang)
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        repeat(3) {
                            shakeOffset.animateTo(18f, tween(45))
                            shakeOffset.animateTo(-18f, tween(45))
                        }
                        shakeOffset.animateTo(0f, tween(45))
                        digits = ""
                    }
                }
            }
            pendingCheck = false
        }
    }

    AuroraBackground(modifier = Modifier.fillMaxSize()) {
        if (onCancel != null) {
            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 16.dp)
                    .testTag("pin_close_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = I18n.tr("close", lang), tint = uc.textPrimary)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(uc.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = uc.accent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, color = uc.textPrimary)
            Spacer(Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            ) {
                repeat(4) { i ->
                    val filled = i < digits.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) uc.accent else Color.Transparent)
                            .border(2.dp, if (filled) uc.accent else uc.textMuted.copy(alpha = 0.5f), CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = errorText.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = uc.danger,
                modifier = Modifier.height(20.dp)
            )
            Spacer(Modifier.height(24.dp))
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "del")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "" -> Spacer(Modifier.size(72.dp))
                                "del" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                errorText = null
                                                if (digits.isNotEmpty()) digits = digits.dropLast(1)
                                            }
                                            .testTag("pin_key_del"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Delete",
                                            tint = uc.textPrimary
                                        )
                                    }
                                }
                                else -> {
                                    GlassSurface(
                                        shape = CircleShape,
                                        onClick = {
                                            errorText = null
                                            if (digits.length < 4) digits += key
                                        },
                                        modifier = Modifier.size(72.dp).testTag("pin_key_$key")
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = uc.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(1.dp))
        }
    }
}

enum class PinMode { UNLOCK, VAULT, SETUP }
