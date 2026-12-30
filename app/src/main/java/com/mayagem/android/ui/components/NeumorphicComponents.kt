package com.mayagem.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.ui.theme.MayaColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MayaTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    onBellClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (onBack != null) {
            NeuCircleButton(icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = onBack)
        } else {
            Spacer(Modifier.size(44.dp))
        }

        Text(
            text = title,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = MayaColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
        )

        if (onBellClick != null) {
            NeuCircleButton(icon = Icons.Rounded.Notifications, onClick = onBellClick)
        } else {
            Spacer(Modifier.size(44.dp))
        }
    }
}

@Composable
fun NeuCircleButton(
    icon: ImageVector,
    onClick: () -> Unit,
    size: Dp = 44.dp,
    tint: Color = MayaColors.TextPrimary
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = MayaColors.NeuShadowDark, spotColor = MayaColors.NeuShadowDark)
            .clip(CircleShape)
            .background(MayaColors.NeuCard)
            .border(1.dp, MayaColors.NeuShadowLight.copy(alpha = 0.8f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = modifier
        .fillMaxWidth()
        .shadow(8.dp, shape, ambientColor = MayaColors.NeuShadowDark, spotColor = MayaColors.NeuShadowDark)
        .clip(shape)
        .background(MayaColors.NeuCard)
        .border(1.dp, MayaColors.NeuShadowLight.copy(alpha = 0.85f), shape)
    val finalMod = if (onClick != null) baseMod.clickable(onClick = onClick) else baseMod

    Column(
        modifier = finalMod.padding(16.dp),
        content = content
    )
}

@Composable
fun NeuInsetBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MayaColors.NeuInset.copy(alpha = 0.65f))
            .border(1.dp, MayaColors.NeuShadowLight.copy(alpha = 0.6f), shape)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun NeuSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd))),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, fontSize = 12.sp, color = MayaColors.TextSecondary)
            }
        }
    }
}

@Composable
fun NeuToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, fontSize = 12.sp, color = MayaColors.TextSecondary, lineHeight = 16.sp)
            }
        }
        NeuSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun NeuSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val thumbOffset by animateDpAsState(if (checked) 24.dp else 4.dp, label = "switchOffset")
    val trackColor by animateColorAsState(
        if (checked) MayaColors.BlueEnd.copy(alpha = 0.25f) else MayaColors.NeuInset,
        label = "trackColor"
    )
    val thumbBrush = if (checked) {
        Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd))
    } else {
        Brush.linearGradient(listOf(Color(0xFFBCC7D8), Color(0xFF9BA8BD)))
    }

    Box(
        modifier = Modifier
            .width(52.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, MayaColors.NeuShadowLight, CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(thumbBrush)
        )
    }
}

@Composable
fun NeuPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true
) {
    val shape = RoundedCornerShape(16.dp)
    val bgModifier = if (primary) {
        Modifier.background(Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd)))
    } else {
        Modifier
            .background(MayaColors.NeuCard)
            .border(1.dp, MayaColors.NeuShadowLight, shape)
    }
    Box(
        modifier = modifier
            .shadow(if (primary) 6.dp else 4.dp, shape)
            .clip(shape)
            .then(bgModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (primary) Color.White else MayaColors.BlueEnd,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun NeuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    NeuInsetBox(modifier = modifier, cornerRadius = 16.dp) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (value.isEmpty()) {
                Text(placeholder, color = MayaColors.TextSecondary.copy(alpha = 0.7f), fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = TextStyle(color = MayaColors.TextPrimary, fontSize = 14.sp),
                cursorBrush = SolidColor(MayaColors.BlueEnd),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun InfoDotBanner(
    text: String,
    isWarning: Boolean = false
) {
    NeuInsetBox(cornerRadius = 16.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (isWarning) MayaColors.RedDot else MayaColors.GreenDot)
            )
            Spacer(Modifier.width(10.dp))
            Text(text, fontSize = 12.5.sp, color = MayaColors.TextSecondary, lineHeight = 18.sp)
        }
    }
}

@Composable
fun CosmicOrbCanvas(
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "orb")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = if (isSpeaking) 1.15f else 1.06f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pulse"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.42f * pulse

        // Outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    MayaColors.CosmicCyan.copy(alpha = 0.35f),
                    MayaColors.BlueEnd.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = maxR * 1.45f
            ),
            radius = maxR * 1.45f,
            center = Offset(cx, cy)
        )

        // Neural mesh rings
        val points = mutableListOf<Offset>()
        val count = 26
        for (i in 0 until count) {
            val theta = (angle + i * (360f / count)) * (PI / 180.0)
            val r = maxR * (0.65f + 0.32f * sin(i * 1.7 + angle * 0.03).toFloat())
            val px = cx + r * cos(theta).toFloat()
            val py = cy + r * sin(theta).toFloat()
            points.add(Offset(px, py))
        }

        for (i in points.indices) {
            val p1 = points[i]
            val p2 = points[(i + 3) % points.size]
            val p3 = points[(i + 7) % points.size]
            drawLine(MayaColors.CosmicCyan.copy(alpha = 0.25f), p1, p2, strokeWidth = 1.4f)
            drawLine(MayaColors.BlueStart.copy(alpha = 0.18f), p1, p3, strokeWidth = 1.0f)
            drawCircle(
                color = if (i % 5 == 0) MayaColors.CosmicGold else MayaColors.CosmicCyan,
                radius = if (i % 5 == 0) 4.2f else 2.6f,
                center = p1
            )
        }

        // Core bright orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, MayaColors.CosmicCyan, MayaColors.BlueEnd.copy(alpha = 0.2f)),
                center = Offset(cx, cy),
                radius = maxR * 0.35f
            ),
            radius = maxR * 0.35f,
            center = Offset(cx, cy)
        )
    }
}


@Composable
fun MayaBottomBar(
    currentRoute: String,
    isListening: Boolean,
    onNavigate: (String) -> Unit,
    onMicClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = MayaColors.NeuShadowDark, spotColor = MayaColors.NeuShadowDark)
                .clip(RoundedCornerShape(28.dp))
                .background(MayaColors.NeuCard)
                .border(1.dp, MayaColors.NeuShadowLight, RoundedCornerShape(28.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavTab("Home", Icons.Rounded.Home, currentRoute == "home") { onNavigate("home") }
            BottomNavTab("Scan", Icons.Rounded.QrCodeScanner, currentRoute == "hub/rea") { onNavigate("hub/rea") }
            Spacer(Modifier.width(64.dp))
            BottomNavTab("Yaadein", Icons.Rounded.Psychology, currentRoute == "settings/yaadein") { onNavigate("settings/yaadein") }
            BottomNavTab("Chat", Icons.Rounded.ChatBubbleOutline, currentRoute == "chat") { onNavigate("chat") }
        }

        // Elevated Center Glowing Mic Button (032.jpg)
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(66.dp)
                .shadow(14.dp, CircleShape, ambientColor = MayaColors.BlueEnd, spotColor = MayaColors.BlueEnd)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        if (isListening) listOf(MayaColors.RedDot, Color(0xFFDC2626))
                        else listOf(MayaColors.BlueStart, MayaColors.BlueEnd)
                    )
                )
                .border(3.dp, MayaColors.NeuCard, CircleShape)
                .clickable(onClick = onMicClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = "Voice Mic",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) MayaColors.BlueEnd else MayaColors.TextSecondary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) MayaColors.BlueEnd.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 10.5.sp, color = tint, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun VoiceListeningOverlay(
    partialText: String,
    replyText: String?,
    errorText: String?,
    isListening: Boolean,
    onStop: () -> Unit,
    onMicAgain: () -> Unit,
    onOpenInChat: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .shadow(16.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(MayaColors.CosmicBgTop, MayaColors.CosmicBgBottom)))
            .border(1.dp, MayaColors.CosmicCyan.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isListening) "Maya Sun Rahi Hai..." else "Maya Voice Assistant",
                    color = MayaColors.CosmicCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(22.dp).clickable(onClick = onDismiss)
                )
            }
            Spacer(Modifier.height(10.dp))
            CosmicOrbCanvas(modifier = Modifier.size(96.dp), isSpeaking = isListening || replyText != null)
            Spacer(Modifier.height(10.dp))
            if (partialText.isNotBlank()) {
                Text(
                    text = "\"$partialText\"",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
            }
            if (!replyText.isNullOrBlank()) {
                Text(
                    text = replyText,
                    color = MayaColors.CosmicCyan,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(12.dp))
            } else if (errorText != null) {
                Text(text = errorText, color = MayaColors.RedDot, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (isListening) {
                    NeuPillButton("Stop", onClick = onStop, modifier = Modifier.weight(1f))
                } else {
                    NeuPillButton("Phir Bolo", onClick = onMicAgain, modifier = Modifier.weight(1f))
                    NeuPillButton("Chat me Bhejo", primary = false, onClick = onOpenInChat, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}


@Composable
fun MayaDrawerContent(
    currentRoute: String,
    persona: String,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .width(290.dp)
            .background(MayaColors.NeuBg)
            .padding(16.dp)
    ) {
        Text("MayaGem", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MayaColors.TextPrimary)
        Text("Persona: $persona • v1.0", fontSize = 12.sp, color = MayaColors.BlueEnd)
        Spacer(Modifier.height(14.dp))

        Text("HOME", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MayaColors.TextSecondary)
        Spacer(Modifier.height(6.dp))
        DrawerRow("Home", currentRoute == "home") { onNavigate("home") }
        DrawerRow("Maya Chat", currentRoute == "chat") { onNavigate("chat") }
        DrawerRow("Persona ($persona)", currentRoute == "maya/persona") { onNavigate("maya/persona") }

        Spacer(Modifier.height(12.dp))
        Text("KAAM-KAAJ & ANTIGEM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MayaColors.TextSecondary)
        Spacer(Modifier.height(6.dp))
        DrawerRow("Craft Anything", currentRoute == "hub/craft") { onNavigate("hub/craft") }
        DrawerRow("Automation Hub", currentRoute == "hub/automation") { onNavigate("hub/automation") }
        DrawerRow("MCP Hub", currentRoute == "hub/mcp") { onNavigate("hub/mcp") }
        DrawerRow("Skills Engine", currentRoute == "hub/skills") { onNavigate("hub/skills") }
        DrawerRow("REA Inspector", currentRoute == "hub/rea") { onNavigate("hub/rea") }
        DrawerRow("Study Mode", currentRoute == "maya/study") { onNavigate("maya/study") }
        DrawerRow("Games with Maya", currentRoute == "maya/games") { onNavigate("maya/games") }

        Spacer(Modifier.height(12.dp))
        Text("SYSTEM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MayaColors.TextSecondary)
        Spacer(Modifier.height(6.dp))
        DrawerRow("Settings", currentRoute == "settings") { onNavigate("settings") }
        DrawerRow("Maya ke rules", currentRoute == "maya/rules") { onNavigate("maya/rules") }
        DrawerRow("PC ⇄ Phone", currentRoute == "maya/pc_relay") { onNavigate("maya/pc_relay") }
        DrawerRow("Privacy Policy", currentRoute == "maya/privacy") { onNavigate("maya/privacy") }
        DrawerRow("About & Language", currentRoute == "maya/about") { onNavigate("maya/about") }
    }
}

@Composable
private fun DrawerRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd))
                else Brush.linearGradient(listOf(MayaColors.NeuCard, MayaColors.NeuCard))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else MayaColors.TextPrimary
        )
    }
}
