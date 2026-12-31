package com.jarvis.assistant.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.assistant.audio.UiSoundPlayer
import com.jarvis.assistant.data.ConversationEntry
import com.jarvis.assistant.data.CustomSkill
import com.jarvis.assistant.data.JarvisPreferences
import com.jarvis.assistant.data.MemoryCategory
import com.jarvis.assistant.ui.orb.OrbState
import com.jarvis.assistant.ui.theme.LocalJarvisPalette
import com.jarvis.assistant.ui.theme.bounceClick
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    orbState: OrbState,
    audioLevel: Float,
    hasApiKey: Boolean,
    transientError: String?,
    memoryCount: Int,
    storageLabel: String,
    wakeWordEnabled: Boolean,
    recentHistory: List<ConversationEntry>,
    onOrbTap: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNeuralMemory: (MemoryCategory?) -> Unit,
    onOpenCameraVision: () -> Unit,
    onOpenDevelopment: () -> Unit = {},
    onOpenChat: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onSubmitTask: (String) -> Unit,
    customSkills: List<CustomSkill> = emptyList(),
    onSaveSkill: (title: String, content: String) -> Unit = { _, _ -> },
    onReloadSkills: () -> Unit = {},
    wallpaperType: String = JarvisPreferences.WALLPAPER_COLOR,
    wallpaperColor: Long = 0xFF030D14L,
    customWallpaperPath: String = "",
    selectedCharacter: String = JarvisPreferences.CHARACTER_NOVA
) {
    val isDark = LocalJarvisPalette.current.isDark
    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF04141F), Color(0xFF030C13), Color(0xFF02070B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF2FAFC), Color(0xFFE7F5F9), Color(0xFFDDF0F7)))
    }
    val cardBg = if (isDark) Color(0xD9071722) else Color(0xF5FFFFFF)
    val cardBorder = if (isDark) Color(0xFF1A4254) else Color(0xFFBBDDE8)
    val textPrimary = if (isDark) Color(0xFFECFEFF) else Color(0xFF08202C)
    val textMuted = if (isDark) Color(0xFF8FB4C4) else Color(0xFF4B6D7D)
    val cyan = if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)
    val mint = Color(0xFF34D399)
    val violet = Color(0xFFA78BFA)
    val gold = Color(0xFFFBBF24)

    var showCleared by remember { mutableStateOf(false) }

    val inf = rememberInfiniteTransition(label = "brain_pulse")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val pulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    val isActive = orbState != OrbState.STANDBY
    val statusLabel = when (orbState) {
        OrbState.LISTENING -> "LISTENING"
        OrbState.THINKING -> "THINKING"
        OrbState.SPEAKING -> "SPEAKING"
        OrbState.STANDBY -> "STANDBY"
    }
    val statusDotColor = when (orbState) {
        OrbState.LISTENING -> cyan
        OrbState.SPEAKING -> mint
        OrbState.THINKING -> gold
        OrbState.STANDBY -> if (hasApiKey) cyan.copy(alpha = 0.7f) else textMuted
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP BAR: ≡ + JARVIS (left) | Notes & Settings pills (right) — exact ANTROX video clone!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable { onOpenDrawer() }
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val st = 2.dp.toPx()
                        drawLine(cyan, Offset(0f, size.height * 0.22f), Offset(size.width, size.height * 0.22f), st, StrokeCap.Round)
                        drawLine(cyan, Offset(0f, size.height * 0.50f), Offset(size.width, size.height * 0.50f), st, StrokeCap.Round)
                        drawLine(cyan, Offset(0f, size.height * 0.78f), Offset(size.width, size.height * 0.78f), st, StrokeCap.Round)
                    }
                    Text(
                        text = "JARVIS",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 3.2.sp,
                        color = cyan
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderOutlinePill("Notes", cardBg, cardBorder, textPrimary) { onOpenChat() }
                    HeaderOutlinePill("Settings", cardBg, cardBorder, textPrimary) { onOpenSettings() }
                }
            }

            // 2. HERO: 4 Connected Module Cards (left) + Circuit Lines + Glowing 3D Neural Brain (right)!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.width(126.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleNodeCard("MEMORY", cyan, cardBg, isDark) {
                        UiSoundPlayer.playClick()
                        onOpenNeuralMemory(MemoryCategory.IDENTITY)
                    }
                    ModuleNodeCard("SKILLS", mint, cardBg, isDark) {
                        UiSoundPlayer.playClick()
                        onOpenChat()
                    }
                    ModuleNodeCard("SOUL", violet, cardBg, isDark) {
                        UiSoundPlayer.playClick()
                        onOpenNeuralMemory(MemoryCategory.PREFERENCES)
                    }
                    ModuleNodeCard("SYSTEM", gold, cardBg, isDark) {
                        UiSoundPlayer.playClick()
                        onOpenDevelopment()
                    }
                }

                // Circuit Connector Lines + Glowing 3D Holographic Neural Brain
                Box(modifier = Modifier.weight(1f).height(276.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val brainCx = w * 0.60f
                        val brainCy = h * 0.50f
                        val brainR = minOf(w * 0.44f, h * 0.40f)

                        // Glowing ambient aura behind brain
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(cyan.copy(alpha = 0.26f + 0.14f * pulse), Color.Transparent),
                                center = Offset(brainCx, brainCy),
                                radius = brainR * 1.65f
                            ),
                            radius = brainR * 1.65f,
                            center = Offset(brainCx, brainCy)
                        )

                        // 4 glowing curved circuit lines from module cards into the brain
                        val anchorsY = listOf(h * 0.14f, h * 0.38f, h * 0.62f, h * 0.86f)
                        val colors = listOf(cyan, mint, violet, gold)
                        anchorsY.forEachIndexed { idx, y0 ->
                            val targetY = brainCy + (idx - 1.5f) * (brainR * 0.36f)
                            val path = Path().apply {
                                moveTo(0f, y0)
                                cubicTo(w * 0.18f, y0, w * 0.20f, targetY, brainCx - brainR * 0.65f, targetY)
                            }
                            drawPath(
                                path = path,
                                color = colors[idx].copy(alpha = 0.82f),
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawCircle(colors[idx], 3.dp.toPx(), Offset(0f, y0))
                        }

                        // Dashed/segmented orbital HUD ring around the brain
                        drawCircle(
                            color = cyan.copy(alpha = 0.28f),
                            radius = brainR * 1.15f,
                            center = Offset(brainCx, brainCy),
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Holographic 3D Neural Brain mesh & synaptic nodes
                        val nodeCount = 22
                        val nodes = List(nodeCount) { i ->
                            val angle = phase * 0.35f + (i.toFloat() / nodeCount) * 6.283185f
                            val ring = if (i % 2 == 0) 0.84f else 0.48f
                            val rx = brainR * ring * (0.92f + 0.10f * sin(phase + i))
                            val ry = brainR * ring * 1.05f * (0.92f + 0.10f * cos(phase + i * 0.7f))
                            Offset(brainCx + cos(angle) * rx, brainCy + sin(angle) * ry)
                        }

                        // Inner neural glow silhouettes (brain hemispheres)
                        drawOval(
                            brush = Brush.radialGradient(
                                listOf(cyan.copy(alpha = 0.55f), Color(0xFF0284C7).copy(alpha = 0.18f), Color.Transparent),
                                center = Offset(brainCx - brainR * 0.18f, brainCy),
                                radius = brainR * 0.72f
                            ),
                            topLeft = Offset(brainCx - brainR * 0.76f, brainCy - brainR * 0.88f),
                            size = Size(brainR * 0.90f, brainR * 1.76f)
                        )
                        drawOval(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF38BDF8).copy(alpha = 0.55f), Color(0xFF0369A1).copy(alpha = 0.18f), Color.Transparent),
                                center = Offset(brainCx + brainR * 0.18f, brainCy),
                                radius = brainR * 0.72f
                            ),
                            topLeft = Offset(brainCx - brainR * 0.14f, brainCy - brainR * 0.88f),
                            size = Size(brainR * 0.90f, brainR * 1.76f)
                        )

                        // Connecting neural filaments
                        for (i in nodes.indices) {
                            val next = nodes[(i + 1) % nodes.size]
                            val cross = nodes[(i + 5) % nodes.size]
                            drawLine(cyan.copy(alpha = 0.36f), nodes[i], next, 1.dp.toPx())
                            if (i % 2 == 0) {
                                drawLine(Color(0xFF67E8F9).copy(alpha = 0.26f), nodes[i], cross, 0.9.dp.toPx())
                            }
                        }

                        // Glowing synaptic node dots
                        nodes.forEachIndexed { idx, pt ->
                            val r = (if (isActive) 3.4f else 2.2f) + (if (idx % 3 == 0) pulse * 1.6f else 0f)
                            drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.9f), r.dp.toPx() * 0.55f, pt)
                            drawCircle(cyan.copy(alpha = 0.35f), r.dp.toPx(), pt)
                        }
                    }
                }
            }

            // 3. STATUS PILL + NEURAL MEMORY / LIVE CONVERSATION PANEL (exact video layout!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status Indicator Pill: • STANDBY / • LISTENING / • SPEAKING
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.2.sp,
                        color = textMuted
                    )
                }

                if (!isActive) {
                    // Standby Card: Neural memory + Open 3D brain (exact clone of 00:10 / 05:25!)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                            .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Neural memory",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (!hasApiKey) {
                                "Add Gemini or Groq API key in Settings to begin."
                            } else {
                                transientError ?: "See what your assistant remembers ($memoryCount memories)."
                            },
                            fontSize = 12.5.sp,
                            color = textMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(cyan.copy(alpha = 0.14f))
                                .border(1.dp, cyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .bounceClick {
                                    if (!hasApiKey) onOpenSettings() else onOpenNeuralMemory(null)
                                }
                                .padding(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (!hasApiKey) "Open Settings" else "Open 3D brain",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cyan
                            )
                        }
                    }
                } else {
                    // Active Live Conversation Card (exact clone of 05:50 / 06:02!)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(146.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                            .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.width(3.dp).height(14.dp).background(cyan))
                                Text("Conversation", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, cardBorder, RoundedCornerShape(8.dp))
                                    .clickable { showCleared = true }
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text("Clear", fontSize = 11.sp, color = textMuted)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val entries = if (showCleared) emptyList() else recentHistory.takeLast(4)
                            if (entries.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Start speaking...", fontSize = 13.sp, color = textMuted)
                                }
                            } else {
                                entries.forEach { entry ->
                                    val isUser = entry.role.equals("user", ignoreCase = true)
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                                    ) {
                                        if (!isUser) {
                                            Text("Jarvis", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = cyan)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isUser) cyan.copy(alpha = 0.16f) else Color.Transparent)
                                                .padding(horizontal = if (isUser) 10.dp else 2.dp, vertical = if (isUser) 6.dp else 2.dp)
                                        ) {
                                            Text(entry.text, fontSize = 12.5.sp, color = textPrimary, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. BOTTOM 3 PILLS + FULL-WIDTH "Start talking" / "Stop" CTA (exact video layout!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BottomQuickPill("Chat", cardBg, cardBorder, textPrimary, Modifier.weight(1f)) { onOpenChat() }
                    BottomQuickPill("Camera", cardBg, cardBorder, textPrimary, Modifier.weight(1f)) { onOpenCameraVision() }
                    BottomQuickPill("APK Builder", cardBg, cardBorder, textPrimary, Modifier.weight(1f)) { onOpenDevelopment() }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isActive) Color(0xFF0A2433) else cyan.copy(alpha = 0.16f))
                        .border(1.4.dp, if (isActive) Color(0xFFEF4444) else cyan, RoundedCornerShape(14.dp))
                        .bounceClick {
                            showCleared = false
                            onOrbTap()
                        }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isActive) "Stop" else "Start talking",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        color = if (isActive) Color(0xFFFCA5A5) else textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderOutlinePill(
    label: String,
    bg: Color,
    border: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .bounceClick { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textColor)
    }
}

@Composable
private fun ModuleNodeCard(
    label: String,
    accent: Color,
    bg: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
            .bounceClick { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                drawCircle(accent, radius = size.minDimension * 0.34f, style = Stroke(width = 1.6.dp.toPx()))
                drawCircle(accent, radius = size.minDimension * 0.12f)
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = if (isDark) Color(0xFFECFEFF) else Color(0xFF08202C),
            maxLines = 1
        )
    }
}

@Composable
private fun BottomQuickPill(
    label: String,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .bounceClick { onClick() }
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textColor, maxLines = 1)
    }
}
