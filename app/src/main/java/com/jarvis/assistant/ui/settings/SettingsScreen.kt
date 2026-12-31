package com.jarvis.assistant.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jarvis.assistant.audio.UiSoundPlayer
import com.jarvis.assistant.data.JarvisPreferences
import com.jarvis.assistant.service.JarvisAccessibilityService
import com.jarvis.assistant.ui.theme.bounceClick

@Composable
fun SettingsScreen(
    maskedApiKey: String,
    maskedGroqKey: String = "not set",
    selectedVoice: String,
    wakeWordEnabled: Boolean,
    isDarkTheme: Boolean,
    wallpaperType: String = JarvisPreferences.WALLPAPER_COLOR,
    overlayEnabled: Boolean = false,
    overlaySizeDp: Int = 88,
    onBack: () -> Unit,
    onOpenApiKey: () -> Unit,
    onOpenGroqKey: () -> Unit = {},
    onOpenVoicePicker: () -> Unit,
    onOpenWallpaper: () -> Unit = {},
    onOpenGitHubSettings: () -> Unit = {},
    onOpenDevelopment: () -> Unit = {},
    onToggleWakeWord: (Boolean) -> Unit,
    onToggleOverlay: (Boolean) -> Unit = {},
    onChangeOverlaySize: (Int) -> Unit = {},
    onToggleTheme: (Boolean) -> Unit,
    onOpenPhoneControlExplainer: () -> Unit,
    onOpenSupport: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Exact obsidian teal-navy (Dark) & crisp ice-white (Light) from ANTROX AI video (00:30 & 05:12)!
    val pageBg = if (isDarkTheme) {
        Brush.verticalGradient(listOf(Color(0xFF04141F), Color(0xFF030C13), Color(0xFF02070B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF2FAFC), Color(0xFFE7F5F9), Color(0xFFDDF0F7)))
    }
    val cardBg = if (isDarkTheme) Color(0xE0071722) else Color(0xF8FFFFFF)
    val cardBorder = if (isDarkTheme) Color(0xFF1A4254) else Color(0xFFBBDDE8)
    val dividerColor = if (isDarkTheme) Color(0xFF123040) else Color(0xFFD6EAF1)
    val cyan = if (isDarkTheme) Color(0xFF22D3EE) else Color(0xFF0891B2)
    val mint = Color(0xFF34D399)
    val violet = Color(0xFFA78BFA)
    val gold = Color(0xFFFBBF24)
    val textPrimary = if (isDarkTheme) Color(0xFFECFEFF) else Color(0xFF08202C)
    val textMuted = if (isDarkTheme) Color(0xFF8FB4C4) else Color(0xFF4B6D7D)

    var accessibilityOn by remember { mutableStateOf(JarvisAccessibilityService.isEnabled(context)) }
    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityOn = JarvisAccessibilityService.isEnabled(context)
                hasOverlayPermission = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val handleOverlayToggle: (Boolean) -> Unit = { enable ->
        if (enable && !Settings.canDrawOverlays(context)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
            runCatching { context.startActivity(intent) }
        } else {
            onToggleOverlay(enable)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(pageBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: bold "Settings" (left) | rounded "Done" pill (right) — exact video clone!
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(cardBg)
                        .border(1.dp, cardBorder, RoundedCornerShape(10.dp))
                        .bounceClick { onBack() }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text("Done", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = textPrimary)
                }
            }

            // Phone Control Banner Card (exact clone of 00:30!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDarkTheme) Color(0xCC12140D) else Color(0xFFFFFBEB))
                    .border(1.dp, if (accessibilityOn) mint.copy(alpha = 0.65f) else gold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .clickable { onOpenPhoneControlExplainer() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (accessibilityOn) "Phone control is active" else "Phone control is off",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (accessibilityOn) "Jarvis can tap, scroll and control your screen." else "Jarvis cannot tap, scroll or see your screen.",
                        fontSize = 12.sp,
                        color = textMuted
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (accessibilityOn) "Manage" else "Turn on",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (accessibilityOn) mint else gold
                )
            }

            // Assistant Section (exact clone of 00:30!)
            SectionHeading("Assistant", textMuted)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
            ) {
                SettingsRowItem("APK Builder", "Open >", gold, textPrimary, textMuted, onClick = onOpenDevelopment)
                RowDivider(dividerColor)
                SettingsRowItem("GitHub Settings", "Open >", cyan, textPrimary, textMuted, onClick = onOpenGitHubSettings)
                RowDivider(dividerColor)
                SettingsRowItem("Groq API key", "$maskedGroqKey >", mint, textPrimary, textMuted, onClick = onOpenGroqKey)
                RowDivider(dividerColor)
                SettingsRowItem("Gemini API key", "$maskedApiKey >", cyan, textPrimary, textMuted, onClick = onOpenApiKey)
                RowDivider(dividerColor)
                SettingsRowItem("Voice", "$selectedVoice >", violet, textPrimary, textMuted, onClick = onOpenVoicePicker)
                RowDivider(dividerColor)
                SettingsRowItem("Avatars & Wallpaper", "Open >", gold, textPrimary, textMuted, onClick = onOpenWallpaper)
                RowDivider(dividerColor)
                SettingsToggleItem("Dark Mode", isDarkTheme, cyan, textPrimary) { onToggleTheme(it) }
            }

            // Control Section (exact clone of 05:12!)
            SectionHeading("Control", textMuted)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
            ) {
                SettingsToggleItem("Wake word", wakeWordEnabled, violet, textPrimary) { onToggleWakeWord(it) }
                RowDivider(dividerColor)
                SettingsToggleItem("Floating control", overlayEnabled && hasOverlayPermission, cyan, textPrimary) { handleOverlayToggle(it) }
                if (overlayEnabled && hasOverlayPermission) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text("Bubble size: $overlaySizeDp dp", fontSize = 11.5.sp, color = textMuted)
                        Slider(
                            value = overlaySizeDp.toFloat(),
                            onValueChange = { onChangeOverlaySize(it.toInt()) },
                            valueRange = 60f..140f,
                            colors = SliderDefaults.colors(thumbColor = cyan, activeTrackColor = cyan)
                        )
                    }
                }
                RowDivider(dividerColor)
                SettingsRowItem("Support", "Open >", mint, textPrimary, textMuted, onClick = onOpenSupport)
            }

            // Locked Developer Card (Maruf Hossain)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text("Developer (locked)", fontSize = 11.5.sp, color = textMuted)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Maruf Hossain", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width; val h = size.height
                        drawArc(gold, 180f, 180f, false, Offset(w * 0.25f, h * 0.10f), Size(w * 0.50f, h * 0.45f), style = Stroke(2.dp.toPx()))
                        drawRoundRect(gold, Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.48f), CornerRadius(3.dp.toPx()))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeading(title: String, color: Color) {
    Text(
        text = title,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Medium,
        color = color,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun RowDivider(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 52.dp)
            .height(0.8.dp)
            .background(color)
    )
}

@Composable
private fun SettingsRowItem(
    title: String,
    trailing: String,
    accent: Color,
    textPrimary: Color,
    textMuted: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                UiSoundPlayer.playClick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(13.dp)) {
                    drawCircle(accent, radius = size.minDimension * 0.35f, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(accent, radius = size.minDimension * 0.12f)
                }
            }
            Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = textPrimary)
        }
        Text(trailing, fontSize = 12.5.sp, color = textMuted)
    }
}

@Composable
private fun SettingsToggleItem(
    title: String,
    checked: Boolean,
    accent: Color,
    textPrimary: Color,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                UiSoundPlayer.playClick()
                onToggle(!checked)
            }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(13.dp)) {
                    drawCircle(accent, radius = size.minDimension * 0.35f, style = Stroke(width = 1.6.dp.toPx()))
                }
            }
            Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = textPrimary)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (checked) accent else Color(0xFF1E3240))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (checked) "ON" else "OFF",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (checked) Color(0xFF021017) else Color(0xFF8FB4C4)
            )
        }
    }
}
