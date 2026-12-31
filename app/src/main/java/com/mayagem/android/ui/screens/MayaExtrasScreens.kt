package com.mayagem.android.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.mayagem.android.services.MayaAccessibilityService
import kotlin.math.hypot
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.ui.components.CosmicOrbCanvas
import com.mayagem.android.ui.components.InfoDotBanner
import com.mayagem.android.ui.components.MayaTopBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuInsetBox
import com.mayagem.android.ui.components.NeuPillButton
import com.mayagem.android.ui.components.NeuSectionHeader
import com.mayagem.android.ui.components.NeuTextField
import com.mayagem.android.ui.components.NeuToggleRow
import com.mayagem.android.ui.theme.MayaColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var progressTarget by remember { mutableStateOf(0.15f) }
    val progress by animateFloatAsState(progressTarget, tween(900), label = "splash")

    LaunchedEffect(Unit) {
        delay(200)
        progressTarget = 1f
        delay(1000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1026), Color(0xFF1A103D), Color(0xFF090D1C)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            CosmicOrbCanvas(modifier = Modifier.size(200.dp), isSpeaking = true)
            Spacer(Modifier.height(24.dp))
            Text("M A Y A", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp)
            Spacer(Modifier.height(8.dp))
            Text("Ek second... load ho raha hai ❤️", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(0.65f).height(6.dp).clip(CircleShape),
                color = Color(0xFFEC4899),
                trackColor = Color.White.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
fun PersonaScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    data class PersonaInfo(val name: String, val tagline: String, val bgTop: Color, val bgBot: Color, val accent: Color)
    val personas = listOf(
        PersonaInfo("Maya", "Pyaari, samajhdaar Hinglish dost", Color(0xFF060A17), Color(0xFF0E1B3A), MayaColors.CosmicCyan),
        PersonaInfo("Friday", "Kaam ki assistant: seedhi baat, poora kaam.", Color(0xFF2B070C), Color(0xFF0E0507), Color(0xFFEF4444)),
        PersonaInfo("Venom", "Dark, witty aur fearless partner.", Color(0xFF070709), Color(0xFF171721), Color(0xFFA855F7)),
        PersonaInfo("Jarvis", "Sharp, formal Tony-Stark style AI.", Color(0xFF061626), Color(0xFF090F1E), Color(0xFFF59E0B)),
        PersonaInfo("Asuka", "Energetic anime strategist.", Color(0xFF290B1A), Color(0xFF100717), Color(0xFFEC4899))
    )
    var selected by remember { mutableStateOf(personas.firstOrNull { it.name == settings.persona } ?: personas.first()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(selected.bgTop, selected.bgBot)))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "←",
                color = Color.White,
                fontSize = 22.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
            Spacer(Modifier.width(14.dp))
            Text("Persona", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            personas.forEach { p ->
                val active = p.name == selected.name
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) p.accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                        .border(1.dp, if (active) p.accent else Color.Transparent, RoundedCornerShape(20.dp))
                        .clickable { selected = p }
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                ) {
                    Text(p.name, color = Color.White, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            CosmicOrbCanvas(modifier = Modifier.size(250.dp), isSpeaking = true)
        }

        Text(selected.name, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(4.dp))
        Text(selected.tagline, color = Color.White.copy(alpha = 0.78f), fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(selected.accent)
                .clickable {
                    onUpdate { it.copy(persona = selected.name, activeChehra = selected.name) }
                    onBack()
                }
                .padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("${selected.name} ko chuno", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GameZoneScreen(onBack: () -> Unit) {
    var activeGame by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0F132A))) {
        MayaTopBar(
            title = activeGame ?: "Games with Maya",
            onBack = { if (activeGame != null) activeGame = null else onBack() }
        )

        if (activeGame != null) {
            val html = remember(activeGame) { buildGameHtml(activeGame!!) }
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        this.settings.javaScriptEnabled = true
                        webViewClient = WebViewClient()
                        loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                    }
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF1A1F42))
                            .padding(18.dp)
                    ) {
                        Text("GAME ZONE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Maya ke saath khelo — offline bhi chalta hai", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Ludo", "Chess", "Saanp", "Carrom").forEach { g ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF2B3263))
                                        .clickable { activeGame = g }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(g, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFFACC15))
                                .clickable { activeGame = "Carrom" }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                                Text("PLAY CARROM / RANDOM", color = Color.Black, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GameTile("Ludo", "2 se 4 player", Modifier.weight(1f)) { activeGame = "Ludo" }
                        GameTile("Chess", "Play vs Maya AI", Modifier.weight(1f)) { activeGame = "Chess" }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GameTile("Saanp Seedhi", "Classic 1-100", Modifier.weight(1f)) { activeGame = "Saanp" }
                        GameTile("Carrom", "Striker Physics", Modifier.weight(1f)) { activeGame = "Carrom" }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTile(title: String, sub: String, modifier: Modifier = Modifier, onPlay: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1A1F42))
            .clickable(onClick = onPlay)
            .padding(16.dp)
    ) {
        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = MayaColors.CosmicCyan, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(sub, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        NeuPillButton("Play with Maya", onClick = onPlay, modifier = Modifier.fillMaxWidth())
    }
}

private fun buildGameHtml(game: String): String = """
    <!DOCTYPE html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
    <style>
      body{margin:0;padding:16px;background:#0F132A;color:#fff;font-family:system-ui;text-align:center}
      .board{margin:16px auto;padding:18px;border-radius:20px;background:#1A1F42;max-width:340px}
      button{background:#3B82F6;color:#fff;border:none;border-radius:12px;padding:12px 20px;font-size:15px;font-weight:700;margin:6px}
      .big{font-size:44px;font-weight:800;color:#FACC15;margin:12px 0}
    </style></head><body>
    <div class="board">
      <h2>$game with Maya</h2>
      <div class="big" id="score">Ready!</div>
      <p id="log">Apni chaal chalo — Maya ready hai.</p>
      <button onclick="playMove()">Roll / Move</button>
    </div>
    <script>
      let p=0,m=0;
      function playMove(){
        let d=Math.floor(Math.random()*6)+1;
        let md=Math.floor(Math.random()*6)+1;
        p+=d; m+=md;
        document.getElementById('score').innerText='You: '+p+' | Maya: '+m;
        document.getElementById('log').innerText='Tumne '+d+' chala, Maya ne '+md+' chala!';
      }
    </script></body></html>
""".trimIndent()

@Composable
fun StudyModeScreen(onBack: () -> Unit) {
    var minutes by remember { mutableIntStateOf(60) }
    var breakMode by remember { mutableStateOf("Bina break") }
    var running by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
            if (secondsLeft == 0) running = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Study Mode", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Book, "Study Mode", "Padhte waqt calls aur messages chup")
                    Spacer(Modifier.height(10.dp))
                    Text("Kitni der padhna hai?", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25, 45, 60).forEach { m ->
                            NeuPillButton("$m min", primary = minutes == m, onClick = { minutes = m }, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(90, 120, 180).forEach { m ->
                            NeuPillButton("$m min", primary = minutes == m, onClick = { minutes = m }, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Beech me break", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    listOf("Bina break", "25 min padhai, 5 min break", "50 min padhai, 10 min break").forEach { b ->
                        NeuPillButton(b, primary = breakMode == b, onClick = { breakMode = b }, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    if (running) {
                        val mm = secondsLeft / 60
                        val ss = secondsLeft % 60
                        Text("Focus Timer: ${"%02d".format(mm)}:${"%02d".format(ss)}", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MayaColors.BlueEnd)
                        Spacer(Modifier.height(8.dp))
                        NeuPillButton("Padhai Roko", primary = false, onClick = { running = false }, modifier = Modifier.fillMaxWidth())
                    } else {
                        NeuPillButton("Padhai shuru karo", onClick = {
                            secondsLeft = minutes * 60
                            running = true
                        }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
fun DrivingModeScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Calls & Driving mode", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuToggleRow("Aane wali calls batao", null, settings.announceIncomingCalls) { v -> onUpdate { it.copy(announceIncomingCalls = v) } }
                    NeuToggleRow("Maya call uthaye to loudspeaker", null, settings.answerOnSpeaker) { v -> onUpdate { it.copy(answerOnSpeaker = v) } }
                    NeuToggleRow("Maya call lagaye to loudspeaker", null, settings.dialOnSpeaker) { v -> onUpdate { it.copy(dialOnSpeaker = v) } }
                }
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.DirectionsCar, "Driving mode", "Har call reject hoti hai, caller ko SMS jaata hai")
                    Spacer(Modifier.height(8.dp))
                    NeuToggleRow("Driving karte waqt calls reject karo", "Zyada se zyada 1 ghanta on rehta hai", settings.drivingModeEnabled) { v ->
                        onUpdate { it.copy(drivingModeEnabled = v) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Caller ko jaane wala auto-reply", fontSize = 12.5.sp, color = MayaColors.TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.drivingAutoReplyTemplate, { v -> onUpdate { it.copy(drivingAutoReplyTemplate = v) } }, "Auto-reply SMS", singleLine = false)
                }
            }
        }
    }
}

@Composable
fun FaceLockWatchmanScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Face Lock aur Watchman", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Face, "Re-lock Timeout")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuPillButton("1 minute", primary = settings.faceLockGraceMinutes == 1, onClick = { onUpdate { it.copy(faceLockGraceMinutes = 1) } }, modifier = Modifier.weight(1f))
                        NeuPillButton("5 minute", primary = settings.faceLockGraceMinutes == 5, onClick = { onUpdate { it.copy(faceLockGraceMinutes = 5) } }, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("Fail hui koshish ki photo", "Sirf Maya ke andar rehti hai, gallery me nahi.", settings.captureFailedPhoto) { v ->
                        onUpdate { it.copy(captureFailedPhoto = v) }
                    }
                }
            }
            item {
                NeuCard {
                    Text("Touch Guard", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    NeuToggleRow("Main hoon to guard khud band ho jaye", null, settings.autoDisableTouchGuardOnOwner) { v ->
                        onUpdate { it.copy(autoDisableTouchGuardOnOwner = v) }
                    }
                }
            }
        }
    }
}

@Composable
fun PatternCalibratorScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var drawnDots by remember { mutableStateOf(settings.lockPinOrPattern.filter { it in '1'..'9' }.map { it - '1' }) }
    var dragPos by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var statusMsg by remember { mutableStateOf("") }

    fun dotCenters(size: IntSize): List<Offset> {
        val w = size.width.toFloat()
        val h = size.height.toFloat()
        val cx = w / 2f
        val cy = h * (0.3f + settings.patternGridYOffset * 0.45f)
        val spacing = minOf(w, h) * (0.14f + settings.patternGridSize * 0.16f)
        return (0..8).map { idx ->
            val r = (idx / 3) - 1
            val c = (idx % 3) - 1
            Offset(cx + c * spacing, cy + r * spacing)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Pattern aur PIN", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.GridOn, "Pattern Draw & Calibrate", "Ungli se dots jod kar apna lock pattern save karo")
                    Spacer(Modifier.height(8.dp))
                    NeuToggleRow("Position lock screen se padh lo", "Recommended", settings.readPatternFromLockScreen) { v ->
                        onUpdate { it.copy(readPatternFromLockScreen = v) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MayaColors.NeuInset)
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(settings.patternGridYOffset, settings.patternGridSize) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        dragPos = offset
                                        val centers = dotCenters(canvasSize)
                                        val hit = centers.indexOfFirst { hypot(it.x - offset.x, it.y - offset.y) < 54f }
                                        drawnDots = if (hit >= 0) listOf(hit) else emptyList()
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val pos = change.position
                                        dragPos = pos
                                        val centers = dotCenters(canvasSize)
                                        val hit = centers.indexOfFirst { hypot(it.x - pos.x, it.y - pos.y) < 54f }
                                        if (hit >= 0 && hit !in drawnDots) {
                                            drawnDots = drawnDots + hit
                                        }
                                    },
                                    onDragEnd = {
                                        dragPos = null
                                        if (drawnDots.size >= 2) {
                                            val seq = drawnDots.joinToString("") { (it + 1).toString() }
                                            onUpdate { it.copy(lockPinOrPattern = seq, lockType = "Pattern") }
                                            statusMsg = "Pattern save ho gaya: $seq"
                                        }
                                    },
                                    onDragCancel = { dragPos = null }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val centers = dotCenters(IntSize(size.width.toInt(), size.height.toInt()))
                            if (drawnDots.isNotEmpty()) {
                                val path = Path()
                                val first = centers[drawnDots.first()]
                                path.moveTo(first.x, first.y)
                                for (i in 1 until drawnDots.size) {
                                    val pt = centers[drawnDots[i]]
                                    path.lineTo(pt.x, pt.y)
                                }
                                dragPos?.let { path.lineTo(it.x, it.y) }
                                drawPath(
                                    path = path,
                                    color = MayaColors.BlueStart,
                                    style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                            centers.forEachIndexed { idx, pt ->
                                val active = idx in drawnDots
                                if (active) {
                                    drawCircle(MayaColors.BlueStart.copy(alpha = 0.25f), radius = 26f, center = pt)
                                }
                                drawCircle(
                                    color = if (active) MayaColors.BlueEnd else MayaColors.TextSecondary.copy(alpha = 0.65f),
                                    radius = if (active) 12f else 8f,
                                    center = pt
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (drawnDots.isNotEmpty()) "Saved Pattern: ${drawnDots.joinToString("-") { (it + 1).toString() }}"
                        else "Grid par ungli ghuma kar pattern draw karo",
                        fontWeight = FontWeight.Bold,
                        color = MayaColors.BlueEnd,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuPillButton("Clear", primary = false, onClick = {
                            drawnDots = emptyList()
                            onUpdate { it.copy(lockPinOrPattern = "") }
                            statusMsg = "Pattern clear ho gaya."
                        }, modifier = Modifier.weight(1f))
                        NeuPillButton("Test Draw", onClick = {
                            val seq = drawnDots.joinToString("") { (it + 1).toString() }
                            val acc = MayaAccessibilityService.instance
                            statusMsg = when {
                                seq.length < 2 -> "Pehle kam se kam 2 dots ka pattern draw karo."
                                acc == null -> "Accessibility ON karo taaki Maya pattern draw kar sake."
                                else -> {
                                    val ok = acc.drawPatternOnLockScreen(seq, settings.patternGridYOffset, settings.patternGridSize, settings.patternDrawSpeedMs)
                                    if (ok) "Maya ne pattern gesture draw kiya!" else "Gesture fail hua."
                                }
                            }
                        }, modifier = Modifier.weight(1f))
                    }
                    if (statusMsg.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        InfoDotBanner(statusMsg)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Upar-neeche position", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
                    Slider(value = settings.patternGridYOffset, onValueChange = { v -> onUpdate { it.copy(patternGridYOffset = v) } })
                    Text("Size", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
                    Slider(value = settings.patternGridSize, onValueChange = { v -> onUpdate { it.copy(patternGridSize = v) } })
                    Text("Draw karne ki speed — har line ${settings.patternDrawSpeedMs} ms", fontSize = 12.sp, color = MayaColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
fun MayaRulesScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Maya ke rules", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.Gavel, "Personal Rules", "Har response me Maya in rules ko follow karegi")
                Spacer(Modifier.height(10.dp))
                NeuTextField(settings.mayaRules, { v -> onUpdate { it.copy(mayaRules = v) } }, "Rules likho...", singleLine = false)
            }
        }
    }
}

@Composable
fun PcPhoneRelayScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("PC ⇄ Phone", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.Laptop, "PC Relay Bridge", "Phone aur PC ke beech text, files & commands")
                Spacer(Modifier.height(10.dp))
                NeuTextField(settings.pcRelayUrl, { v -> onUpdate { it.copy(pcRelayUrl = v) } }, "http://192.168.1.10:8765")
                Spacer(Modifier.height(8.dp))
                NeuTextField(settings.pcRelayPairingCode, { v -> onUpdate { it.copy(pcRelayPairingCode = v) } }, "Pairing Code")
            }
        }
    }
}

@Composable
fun AboutLanguageScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val langs = listOf("Hinglish", "English (India)", "हिन्दी (Hindi)", "বাংলা (Bengali)", "اردو (Urdu)", "नेपाली (Nepali)")
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("About", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("App ki bhasha", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                Text("Screens aur buttons ki bhasha", fontSize = 12.sp, color = MayaColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
            }
            items(langs.size) { idx ->
                val l = langs[idx]
                val selected = settings.appLanguage == l
                NeuCard(onClick = { onUpdate { it.copy(appLanguage = l) } }) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(l, fontWeight = FontWeight.SemiBold, color = if (selected) MayaColors.BlueEnd else MayaColors.TextPrimary, modifier = Modifier.weight(1f))
                        if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = MayaColors.BlueEnd)
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Privacy Policy", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                NeuCard {
                    Text("Notifications, contacts aur calls", fontWeight = FontWeight.Bold, color = MayaColors.BlueEnd)
                    Spacer(Modifier.height(4.dp))
                    Text("Notification ka content, contact ke naam/numbers aur call ki state sirf DEVICE PE padhe jaate hain. Ye kabhi upload ya share nahi hote.", fontSize = 13.sp, color = MayaColors.TextSecondary)
                }
            }
            item {
                NeuCard {
                    Text("Analytics aur ads", fontWeight = FontWeight.Bold, color = MayaColors.BlueEnd)
                    Spacer(Modifier.height(4.dp))
                    Text("Is app me na analytics hai, na trackers, na ads.", fontSize = 13.sp, color = MayaColors.TextSecondary)
                }
            }
            item {
                NeuCard {
                    Text("Tumhara control", fontWeight = FontWeight.Bold, color = MayaColors.BlueEnd)
                    Spacer(Modifier.height(4.dp))
                    Text("Tum kabhi bhi Maya ki yaadein delete kar sakte ho, ya Permissions screen se koi bhi permission wapas le sakte ho.", fontSize = 13.sp, color = MayaColors.TextSecondary)
                }
            }
        }
    }
}
