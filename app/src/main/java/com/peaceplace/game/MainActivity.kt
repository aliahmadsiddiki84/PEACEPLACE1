package com.peaceplace.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.hypot
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private lateinit var audio: PeaceAudio
    private var inGame = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        audio = PeaceAudio()
        val prefs = PeacePrefs(this)
        audio.isMuted = prefs.isMuted()

        setContent {
            MaterialTheme {
                PeacePlaceApp(
                    prefs = prefs,
                    audio = audio,
                    onEnterWorld = {
                        inGame = true
                        audio.start()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (inGame) audio.start()
    }

    override fun onPause() {
        audio.stop()
        super.onPause()
    }

    override fun onDestroy() {
        audio.stop()
        super.onDestroy()
    }
}

@Composable
private fun PeacePlaceApp(
    prefs: PeacePrefs,
    audio: PeaceAudio,
    onEnterWorld: () -> Unit
) {
    var started by remember { mutableStateOf(false) }

    if (!started) {
        TitleScreen(
            onStart = {
                started = true
                onEnterWorld()
            }
        )
    } else {
        GameWorldScreen(prefs = prefs, audio = audio)
    }
}

@Composable
private fun TitleScreen(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF7DD3FC), Color(0xFFBAE6FD), Color(0xFFA7F3D0))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_peace_logo),
                contentDescription = "PEACEPLACE Logo",
                modifier = Modifier.size(110.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "PEACEPLACE",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                letterSpacing = 2.sp
            )
            Text(
                text = "Explore the village, feel the breeze, learn & grow up",
                fontSize = 14.sp,
                color = Color(0xFF334155),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xB3FFFFFF))
                    .border(2.dp, Color(0xE6FFFFFF), RoundedCornerShape(28.dp))
                    .clickable { onStart() }
                    .padding(horizontal = 36.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF0284C7))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enter Village",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
            }
        }
    }
}

@Composable
private fun GameWorldScreen(prefs: PeacePrefs, audio: PeaceAudio) {
    var xp by remember { mutableStateOf(prefs.getXp()) }
    var talkedIds by remember { mutableStateOf(prefs.getTalkedIds()) }
    var isMuted by remember { mutableStateOf(prefs.isMuted()) }
    var stage by remember(xp) { mutableStateOf(GrowthStage.forXp(xp)) }

    var currentZone by remember { mutableStateOf(HouseId.OUTSIDE) }
    var outdoorX by remember { mutableStateOf(1540f) }
    var outdoorY by remember { mutableStateOf(1280f) }
    var roomX by remember { mutableStateOf(WorldRepo.ROOM_DOOR_X) }
    var roomY by remember { mutableStateOf(WorldRepo.ROOM_DOOR_Y - 50f) }

    var camX by remember { mutableStateOf(1540f) }
    var camY by remember { mutableStateOf(1280f) }
    var facingRight by remember { mutableStateOf(true) }
    var walkCycle by remember { mutableStateOf(0f) }
    var onBike by remember { mutableStateOf(false) }

    // Joystick vector (-1..1)
    var joyX by remember { mutableStateOf(0f) }
    var joyY by remember { mutableStateOf(0f) }

    // Active UI overlays
    var activeNpc by remember { mutableStateOf<NpcCharacter?>(null) }
    var dialogueStep by remember { mutableStateOf(0) }
    var showJournal by remember { mutableStateOf(false) }
    var growthBanner by remember { mutableStateOf<String?>(null) }

    var timeSec by remember { mutableStateOf(0f) }

    val vehicles = remember {
        mutableStateListOf(
            MovingVehicle(VehicleType.COOL_CAR, 350f, 1140f, 220f, Color(0xFFFB7185)),
            MovingVehicle(VehicleType.MOTORBIKE, 1450f, 1140f, 280f, Color(0xFF38BDF8)),
            MovingVehicle(VehicleType.BICYCLE, 2300f, 1080f, -110f, Color(0xFF34D399)),
            MovingVehicle(VehicleType.COOL_CAR, 2750f, 1080f, -240f, Color(0xFFFBBF24)),
            MovingVehicle(VehicleType.MOTORBIKE, 850f, 1080f, -260f, Color(0xFFA78BFA))
        )
    }

    val petals = remember {
        mutableStateListOf<BreezePetal>().apply {
            repeat(34) {
                add(
                    BreezePetal(
                        x = Random.nextFloat() * 2000f,
                        y = Random.nextFloat() * 1100f,
                        speedX = 55f + Random.nextFloat() * 65f,
                        speedY = 20f + Random.nextFloat() * 35f,
                        size = 4f + Random.nextFloat() * 5f,
                        phase = Random.nextFloat() * 6.28f,
                        color = if (it % 3 == 0) Color(0xCCFEF08A) else Color(0xCCF9A8D4)
                    )
                )
            }
        }
    }

    // Main 60fps anime loop
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) lastNanos = now
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                timeSec += dt

                // Animate breeze petals across screen
                for (i in petals.indices) {
                    val p = petals[i]
                    var nx = p.x + p.speedX * dt
                    var ny = p.y + p.speedY * dt
                    if (nx > 2400f) nx = -30f
                    if (ny > 1300f) ny = -30f
                    petals[i] = p.copy(x = nx, y = ny)
                }

                // Animate village traffic
                for (i in vehicles.indices) {
                    val v = vehicles[i]
                    var nx = v.x + v.speed * dt
                    if (v.speed > 0f && nx > WorldRepo.WORLD_W + 120f) nx = -120f
                    if (v.speed < 0f && nx < -120f) nx = WorldRepo.WORLD_W + 120f
                    vehicles[i] = v.copy(x = nx)
                }

                // Player movement (paused while talking or reading journal)
                if (activeNpc == null && !showJournal) {
                    val mag = hypot(joyX.toDouble(), joyY.toDouble()).toFloat()
                    if (mag > 0.08f) {
                        val speed = if (onBike && currentZone == HouseId.OUTSIDE) 360f else 225f
                        val dx = (joyX / maxOf(mag, 1f)) * speed * dt * minOf(mag, 1f)
                        val dy = (joyY / maxOf(mag, 1f)) * speed * dt * minOf(mag, 1f)
                        if (dx > 0.5f) facingRight = true else if (dx < -0.5f) facingRight = false
                        walkCycle += dt * (if (onBike) 14f else 11f)

                        if (currentZone == HouseId.OUTSIDE) {
                            val candX = (outdoorX + dx).coerceIn(80f, WorldRepo.WORLD_W - 80f)
                            val candY = (outdoorY + dy).coerceIn(120f, WorldRepo.WORLD_H - 80f)
                            if (!hitsOutdoorObstacle(candX, outdoorY)) outdoorX = candX
                            if (!hitsOutdoorObstacle(outdoorX, candY)) outdoorY = candY
                        } else {
                            roomX = (roomX + dx).coerceIn(55f, WorldRepo.ROOM_W - 55f)
                            roomY = (roomY + dy).coerceIn(155f, WorldRepo.ROOM_H - 42f)
                        }
                    }
                }

                // Smooth camera tracking
                camX += (outdoorX - camX) * minOf(1f, dt * 8f)
                camY += (outdoorY - camY) * minOf(1f, dt * 8f)
            }
        }
    }

    // Find nearby NPC or Door
    val px = if (currentZone == HouseId.OUTSIDE) outdoorX else roomX
    val py = if (currentZone == HouseId.OUTSIDE) outdoorY else roomY

    val nearbyNpc = WorldRepo.npcs.firstOrNull { npc ->
        npc.zone == currentZone && hypot((npc.x - px).toDouble(), (npc.y - py).toDouble()) < 115.0
    }
    val nearbyHouse = if (currentZone == HouseId.OUTSIDE) {
        WorldRepo.houses.firstOrNull { h ->
            hypot((h.doorX - outdoorX).toDouble(), (h.doorY - outdoorY).toDouble()) < 85.0
        }
    } else null
    val nearRoomExit = currentZone != HouseId.OUTSIDE &&
        hypot((WorldRepo.ROOM_DOOR_X - roomX).toDouble(), (WorldRepo.ROOM_DOOR_Y - roomY).toDouble()) < 85.0

    Box(modifier = Modifier.fillMaxSize()) {
        // World Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (currentZone == HouseId.OUTSIDE) {
                drawOutdoorWorld(
                    timeSec = timeSec,
                    camX = camX,
                    camY = camY,
                    playerX = outdoorX,
                    playerY = outdoorY,
                    walkCycle = walkCycle,
                    facingRight = facingRight,
                    onBike = onBike,
                    stage = stage,
                    talkedIds = talkedIds,
                    vehicles = vehicles,
                    petals = petals
                )
            } else {
                val house = WorldRepo.houses.first { it.id == currentZone }
                drawIndoorRoom(
                    house = house,
                    timeSec = timeSec,
                    playerX = roomX,
                    playerY = roomY,
                    walkCycle = walkCycle,
                    facingRight = facingRight,
                    stage = stage,
                    talkedIds = talkedIds
                )
            }
        }

        // Top-Left: Soft Transparent Growth Stage & XP Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x99FFFFFF))
                .border(1.5.dp, Color(0xCCFFFFFF), RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = stage.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "Wisdom: $xp XP  -  ${talkedIds.size}/${WorldRepo.npcs.size} friends",
                    fontSize = 11.sp,
                    color = Color(0xFF334155)
                )
            }
        }

        // Top-Right: Soft Transparent Journal & Music Buttons
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SoftGlassPillButton(
                label = "Lessons",
                bgColor = Color(0x99FFFFFF)
            ) {
                showJournal = true
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0x99FFFFFF))
                    .border(1.5.dp, Color(0xCCFFFFFF), CircleShape)
                    .clickable {
                        isMuted = !isMuted
                        audio.isMuted = isMuted
                        prefs.setMuted(isMuted)
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val col = if (isMuted) Color(0xFF94A3B8) else Color(0xFF0284C7)
                    drawCircle(color = col, radius = 4.5f, center = Offset(size.width * 0.32f, size.height * 0.72f))
                    drawLine(color = col, start = Offset(size.width * 0.44f, size.height * 0.72f), end = Offset(size.width * 0.44f, size.height * 0.22f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                    drawLine(color = col, start = Offset(size.width * 0.44f, size.height * 0.22f), end = Offset(size.width * 0.76f, size.height * 0.34f), strokeWidth = 4f, cap = StrokeCap.Round)
                    if (isMuted) {
                        drawLine(color = Color(0xFFEF4444), start = Offset(3f, 3f), end = Offset(size.width - 3f, size.height - 3f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                    }
                }
            }
        }

        // Growth Celebration Banner
        AnimatedVisibility(
            visible = growthBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 74.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xDDFEF08A))
                    .border(2.dp, Color(0xFFFFFFFF), RoundedCornerShape(24.dp))
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFB7185))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = growthBanner.orEmpty(),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp
                    )
                }
            }
        }

        LaunchedEffect(growthBanner) {
            if (growthBanner != null) {
                kotlinx.coroutines.delay(3200L)
                growthBanner = null
            }
        }

        // Bottom-Left: Soft Pastel Transparent Analog Joystick
        if (activeNpc == null && !showJournal) {
            SoftTransparentJoystick(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp),
                onMove = { x, y ->
                    joyX = x
                    joyY = y
                }
            )
        }

        // Bottom-Right: Soft Transparent Action Buttons (Bike + Talk/Enter/Exit)
        if (activeNpc == null && !showJournal) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentZone == HouseId.OUTSIDE) {
                    SoftActionCircleButton(
                        label = if (onBike) "Walk" else "Bike",
                        bgColor = if (onBike) Color(0xAA7DD3FC) else Color(0x88FFFFFF)
                    ) {
                        onBike = !onBike
                    }
                }

                val actionLabel = when {
                    nearbyNpc != null -> "Talk"
                    nearbyHouse != null -> "Enter"
                    nearRoomExit -> "Exit"
                    else -> null
                }

                if (actionLabel != null) {
                    SoftActionCircleButton(
                        label = actionLabel,
                        bgColor = Color(0xBBFBCFE8)
                    ) {
                        when {
                            nearbyNpc != null -> {
                                activeNpc = nearbyNpc
                                dialogueStep = 0
                                audio.triggerSparkle()
                            }
                            nearbyHouse != null -> {
                                onBike = false
                                currentZone = nearbyHouse.id
                                roomX = WorldRepo.ROOM_DOOR_X
                                roomY = WorldRepo.ROOM_DOOR_Y - 60f
                                audio.triggerSparkle()
                            }
                            nearRoomExit -> {
                                val h = WorldRepo.houses.first { it.id == currentZone }
                                currentZone = HouseId.OUTSIDE
                                outdoorX = h.doorX
                                outdoorY = h.doorY + 25f
                            }
                        }
                    }
                }
            }
        }

        // Cozy Anime Dialogue Overlay
        if (activeNpc != null) {
            val npc = activeNpc!!
            val line = npc.dialogueLines.getOrElse(dialogueStep) { npc.dialogueLines.last() }
            val isLast = dialogueStep >= npc.dialogueLines.lastIndex

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 18.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xE6FFFBEB))
                    .border(2.dp, Color(0xFFFFFFFF), RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Mini portrait badge
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(npc.shirtColor.copy(alpha = 0.25f))
                            .border(2.dp, npc.shirtColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = npc.name.take(1),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${npc.name}  -  ${npc.role}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0284C7)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = line,
                            fontSize = 15.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF7DD3FC))
                            .clickable {
                                if (!isLast) {
                                    dialogueStep++
                                } else {
                                    if (npc.id !in talkedIds) {
                                        val oldStage = GrowthStage.forXp(xp)
                                        xp += npc.xpReward
                                        prefs.setXp(xp)
                                        prefs.markTalked(npc.id)
                                        talkedIds = prefs.getTalkedIds()
                                        audio.triggerSparkle()

                                        val newStage = GrowthStage.forXp(xp)
                                        if (newStage != oldStage) {
                                            growthBanner = "You grew up into: ${newStage.title}!"
                                        } else {
                                            growthBanner = "Learned: ${npc.lessonTitle} (+${npc.xpReward} XP)"
                                        }
                                    }
                                    activeNpc = null
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (isLast) "Learn" else "Next",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }
        }

        // Learned Lessons & Growth Journal Overlay
        if (showJournal) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x660F172A))
                    .clickable { showJournal = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .fillMaxHeight(0.82f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xF5FFFBEB))
                        .border(2.dp, Color.White, RoundedCornerShape(26.dp))
                        .clickable(enabled = false) {}
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Peace Journal", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                            Text("Stage: ${stage.title}  |  $xp Wisdom XP", fontSize = 12.sp, color = Color(0xFF0284C7))
                        }
                        IconButton(onClick = { showJournal = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF0F172A))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WorldRepo.npcs) { npc ->
                            val learned = npc.id in talkedIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (learned) Color(0xFFDCFCE7) else Color(0xFFF1F5F9))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (learned) npc.shirtColor else Color(0xFFCBD5E1)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (learned) "OK" else "?",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (learned) npc.lessonTitle else "Meet ${npc.name}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = if (learned) "From ${npc.name} (${npc.role})" else "Explore ${if (npc.zone == HouseId.OUTSIDE) "the village" else "inside houses"}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569)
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

private fun hitsOutdoorObstacle(x: Float, y: Float): Boolean {
    // River blocks movement EXCEPT across the two bridges
    if (x in (WorldRepo.RIVER_X_LEFT - 14f)..(WorldRepo.RIVER_X_RIGHT + 14f)) {
        val onMainBridge = y in 1025f..1195f
        val onNorthBridge = y in 445f..555f
        if (!onMainBridge && !onNorthBridge) return true
    }

    // House walls (leave door area open!)
    for (h in WorldRepo.houses) {
        val left = h.x - h.width * 0.45f
        val right = h.x + h.width * 0.45f
        val top = h.y - h.height * 0.25f
        val bottom = h.y + h.height * 0.46f
        if (x in left..right && y in top..bottom) return true
    }

    // Tree trunks
    for (t in WorldRepo.trees) {
        if (hypot((x - t.x).toDouble(), (y - (t.y + t.radius * 0.28f)).toDouble()) < 26.0) {
            return true
        }
    }
    return false
}

@Composable
private fun SoftTransparentJoystick(
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = 46f

    Box(
        modifier = modifier
            .size(124.dp)
            .clip(CircleShape)
            .background(Color(0x66FFFFFF))
            .border(2.dp, Color(0xAAFFFFFF), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    fun update(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x.toDouble(), delta.y.toDouble()).toFloat()
                        val clamped = if (dist > maxRadius) delta * (maxRadius / dist) else delta
                        knobOffset = clamped
                        onMove(clamped.x / maxRadius, clamped.y / maxRadius)
                    }
                    update(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        change.consume()
                        update(change.position)
                    }
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0x99BAE6FD),
                radius = 26.dp.toPx(),
                center = Offset(size.width / 2f + knobOffset.x, size.height / 2f + knobOffset.y)
            )
            drawCircle(
                color = Color(0xCCFFFFFF),
                radius = 26.dp.toPx(),
                center = Offset(size.width / 2f + knobOffset.x, size.height / 2f + knobOffset.y),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun SoftActionCircleButton(
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, Color(0xDDFFFFFF), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
        )
    }
}

@Composable
private fun SoftGlassPillButton(
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .border(1.5.dp, Color(0xCCFFFFFF), RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    }
}
