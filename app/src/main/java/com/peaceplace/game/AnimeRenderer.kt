package com.peaceplace.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object AnimePaints {
    val labelBg = Paint().apply {
        color = android.graphics.Color.argb(175, 255, 255, 255)
        isAntiAlias = true
    }
    val labelText = Paint().apply {
        color = android.graphics.Color.rgb(30, 41, 59)
        textSize = 26f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    val subText = Paint().apply {
        color = android.graphics.Color.rgb(71, 85, 105)
        textSize = 20f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
}

fun DrawScope.drawOutdoorWorld(
    timeSec: Float,
    camX: Float,
    camY: Float,
    playerX: Float,
    playerY: Float,
    walkCycle: Float,
    facingRight: Boolean,
    onBike: Boolean,
    stage: GrowthStage,
    talkedIds: Set<String>,
    vehicles: List<MovingVehicle>,
    petals: List<BreezePetal>
) {
    val w = size.width
    val h = size.height
    val offX = w / 2f - camX
    val offY = h / 2f - camY

    // Lush anime meadow gradient base
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFA7F3D0), Color(0xFF6EE7B7), Color(0xFF86EFAC))
        )
    )

    // Soft sunny flower patches & meadow hills
    val meadowSpots = listOf(
        Offset(420f, 650f), Offset(820f, 1450f), Offset(1350f, 620f),
        Offset(1720f, 1420f), Offset(2680f, 760f), Offset(2780f, 1340f)
    )
    for (spot in meadowSpots) {
        val sx = spot.x + offX
        val sy = spot.y + offY
        if (sx < -300f || sx > w + 300f || sy < -300f || sy > h + 300f) continue
        drawOval(
            color = Color(0x55FEF08A),
            topLeft = Offset(sx - 180f, sy - 110f),
            size = Size(360f, 220f)
        )
    }

    // Swaying anime grass tufts & flowers
    for (gx in 180..3050 step 170) {
        for (gy in 180..2050 step 170) {
            if (gy.toFloat() in 1000f..1220f || gx.toFloat() in 2190f..2390f) continue
            val sx = gx + offX
            val sy = gy + offY
            if (sx < -40f || sx > w + 40f || sy < -40f || sy > h + 40f) continue
            val sway = sin(timeSec * 2.6f + gx * 0.02f) * 8f
            drawLine(
                color = Color(0xFF10B981),
                start = Offset(sx, sy),
                end = Offset(sx - 6f + sway, sy - 18f),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF34D399),
                start = Offset(sx + 5f, sy),
                end = Offset(sx + 10f + sway, sy - 15f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            if ((gx + gy) % 340 == 0) {
                val flowerColor = if (gx > 2350) Color(0xFFF9A8D4) else Color(0xFFFDE047)
                drawCircle(color = flowerColor, radius = 5.5f, center = Offset(sx + 10f + sway, sy - 16f))
            }
        }
    }

    // Main Horizontal Village Road (Blossom Boulevard)
    val roadTop = WorldRepo.ROAD_Y_TOP + offY
    val roadH = WorldRepo.ROAD_Y_BOTTOM - WorldRepo.ROAD_Y_TOP
    drawRect(
        color = Color(0xFFFDE68A),
        topLeft = Offset(0f, roadTop - 10f),
        size = Size(w, roadH + 20f)
    )
    drawRect(
        color = Color(0xFFCBD5E1),
        topLeft = Offset(0f, roadTop),
        size = Size(w, roadH)
    )
    // Dashed road center line
    for (dx in 40..3150 step 90) {
        val sx = dx + offX
        if (sx < -60f || sx > w + 60f) continue
        drawLine(
            color = Color(0xFFFFFFFF),
            start = Offset(sx, roadTop + roadH / 2f),
            end = Offset(sx + 46f, roadTop + roadH / 2f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
    }

    // Vertical Country Path
    val vRoadLeft = 1480f + offX
    drawRect(
        color = Color(0xFFFDE68A),
        topLeft = Offset(vRoadLeft, 220f + offY),
        size = Size(120f, 1800f)
    )

    // Sparkling Emerald River
    val riverLeft = WorldRepo.RIVER_X_LEFT + offX
    val riverW = WorldRepo.RIVER_X_RIGHT - WorldRepo.RIVER_X_LEFT
    if (riverLeft < w + 60f && riverLeft + riverW > -60f) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF0EA5E9), Color(0xFF38BDF8))
            ),
            topLeft = Offset(riverLeft, 0f),
            size = Size(riverW, h)
        )
        // Animated water sparkles
        for (ry in 80..2150 step 95) {
            val sy = ry + offY
            if (sy < -30f || sy > h + 30f) continue
            val waveX = sin(timeSec * 2.2f + ry * 0.05f) * 14f
            drawLine(
                color = Color(0xAAFFFFFF),
                start = Offset(riverLeft + 30f + waveX, sy),
                end = Offset(riverLeft + 65f + waveX, sy),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }
    }

    // Two Wooden Bridges across the river
    drawBridge(riverLeft - 24f, 1020f + offY, riverW + 48f, 180f)
    drawBridge(riverLeft - 20f, 440f + offY, riverW + 40f, 120f)

    // Blossom Hilltop Shrine monument at (2740, 440)
    drawShrine(2740f + offX, 440f + offY, timeSec)

    // Moving Vehicles (Bicycles, Motorbikes, Cool Cars)
    for (v in vehicles) {
        drawVehicle(v, offX, offY, timeSec)
    }

    // Village Houses (with animated Windmill on Library!)
    for (house in WorldRepo.houses) {
        drawVillageHouse(house, offX, offY, timeSec)
    }

    // Side Characters outside
    for (npc in WorldRepo.npcs) {
        if (npc.zone != HouseId.OUTSIDE) continue
        val dist = kotlin.math.hypot((npc.x - playerX).toDouble(), (npc.y - playerY).toDouble()).toFloat()
        drawAnimePerson(
            x = npc.x + offX,
            y = npc.y + offY,
            scale = 1.08f,
            walkCycle = 0f,
            facingRight = playerX >= npc.x,
            shirtColor = npc.shirtColor,
            hairColor = npc.hairColor,
            hasScarf = false,
            hasHat = npc.hasHat,
            hasAura = false,
            timeSec = timeSec,
            nameLabel = npc.name,
            showPromptBubble = dist < 115f,
            alreadyLearned = npc.id in talkedIds
        )
    }

    // Main Kid Character (or riding Bicycle!)
    if (onBike) {
        drawPlayerOnBike(
            x = playerX + offX,
            y = playerY + offY,
            facingRight = facingRight,
            walkCycle = walkCycle,
            stage = stage,
            timeSec = timeSec
        )
    } else {
        drawAnimePerson(
            x = playerX + offX,
            y = playerY + offY,
            scale = stage.heightScale,
            walkCycle = walkCycle,
            facingRight = facingRight,
            shirtColor = Color(0xFF38BDF8),
            hairColor = Color(0xFF1E293B),
            hasScarf = stage.hasScarf,
            hasHat = stage.hasHat,
            hasAura = stage.hasAura,
            timeSec = timeSec,
            nameLabel = null,
            showPromptBubble = false,
            alreadyLearned = false
        )
    }

    // Anime Trees (drawn with soft canopy shadows & highlights)
    for (tree in WorldRepo.trees) {
        drawAnimeTree(tree.x + offX, tree.y + offY, tree.radius, tree.isSakura, timeSec)
    }

    // Heavenly Animated Breeze Ribbons & Drifting Blossom Petals (screen-wide!)
    drawHeavenBreezeOverlay(timeSec, petals, w, h)
}

fun DrawScope.drawIndoorRoom(
    house: VillageHouse,
    timeSec: Float,
    playerX: Float,
    playerY: Float,
    walkCycle: Float,
    facingRight: Boolean,
    stage: GrowthStage,
    talkedIds: Set<String>
) {
    val w = size.width
    val h = size.height
    val offX = w / 2f - WorldRepo.ROOM_W / 2f
    val offY = h / 2f - WorldRepo.ROOM_H / 2f

    // Warm dark cozy ambient backdrop outside the walls
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81))
        )
    )

    // Cozy wooden floor
    drawRoundRect(
        color = Color(0xFFFDE68A),
        topLeft = Offset(offX, offY),
        size = Size(WorldRepo.ROOM_W, WorldRepo.ROOM_H),
        cornerRadius = CornerRadius(24f, 24f)
    )
    for (fy in 90..560 step 60) {
        drawLine(
            color = Color(0x33B45309),
            start = Offset(offX + 16f, offY + fy),
            end = Offset(offX + WorldRepo.ROOM_W - 16f, offY + fy),
            strokeWidth = 2.5f
        )
    }

    // Cozy wall trim at the top
    drawRoundRect(
        color = house.wallColor,
        topLeft = Offset(offX, offY),
        size = Size(WorldRepo.ROOM_W, 130f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRect(
        color = house.roofColor.copy(alpha = 0.85f),
        topLeft = Offset(offX, offY),
        size = Size(WorldRepo.ROOM_W, 24f)
    )

    // Bright anime windows letting sunlight breeze in
    for (wx in listOf(220f, 620f)) {
        drawRoundRect(
            color = Color(0xFFBAE6FD),
            topLeft = Offset(offX + wx, offY + 34f),
            size = Size(96f, 72f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(offX + wx, offY + 34f),
            size = Size(96f, 72f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 5f)
        )
        // Sunlight beam
        val beam = Path().apply {
            moveTo(offX + wx + 10f, offY + 106f)
            lineTo(offX + wx + 86f, offY + 106f)
            lineTo(offX + wx + 135f, offY + 240f)
            lineTo(offX + wx - 20f, offY + 240f)
            close()
        }
        drawPath(beam, color = Color(0x33FEF08A))
    }

    // Center soft rug
    drawRoundRect(
        color = house.roofColor.copy(alpha = 0.35f),
        topLeft = Offset(offX + 270f, offY + 220f),
        size = Size(380f, 220f),
        cornerRadius = CornerRadius(30f, 30f)
    )
    drawRoundRect(
        color = house.roofColor,
        topLeft = Offset(offX + 285f, offY + 235f),
        size = Size(350f, 190f),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 4f)
    )

    // Bookshelf / Tea Table props
    drawRoundRect(
        color = Color(0xFFB45309),
        topLeft = Offset(offX + 60f, offY + 150f),
        size = Size(130f, 70f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFFB45309),
        topLeft = Offset(offX + 730f, offY + 150f),
        size = Size(130f, 70f),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Exit door mat at bottom center
    drawRoundRect(
        color = Color(0xFF34D399),
        topLeft = Offset(offX + WorldRepo.ROOM_DOOR_X - 65f, offY + WorldRepo.ROOM_H - 42f),
        size = Size(130f, 36f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawContext.canvas.nativeCanvas.drawText(
        "EXIT",
        offX + WorldRepo.ROOM_DOOR_X,
        offY + WorldRepo.ROOM_H - 16f,
        AnimePaints.labelText
    )

    // Room title
    drawContext.canvas.nativeCanvas.drawText(
        house.name,
        offX + WorldRepo.ROOM_W / 2f,
        offY + 75f,
        AnimePaints.labelText
    )

    // Indoor NPCs
    for (npc in WorldRepo.npcs) {
        if (npc.zone != house.id) continue
        val dist = kotlin.math.hypot((npc.x - playerX).toDouble(), (npc.y - playerY).toDouble()).toFloat()
        drawAnimePerson(
            x = offX + npc.x,
            y = offY + npc.y,
            scale = 1.15f,
            walkCycle = 0f,
            facingRight = playerX >= npc.x,
            shirtColor = npc.shirtColor,
            hairColor = npc.hairColor,
            hasScarf = false,
            hasHat = npc.hasHat,
            hasAura = false,
            timeSec = timeSec,
            nameLabel = npc.name,
            showPromptBubble = dist < 120f,
            alreadyLearned = npc.id in talkedIds
        )
    }

    // Player inside room
    drawAnimePerson(
        x = offX + playerX,
        y = offY + playerY,
        scale = stage.heightScale * 1.06f,
        walkCycle = walkCycle,
        facingRight = facingRight,
        shirtColor = Color(0xFF38BDF8),
        hairColor = Color(0xFF1E293B),
        hasScarf = stage.hasScarf,
        hasHat = stage.hasHat,
        hasAura = stage.hasAura,
        timeSec = timeSec,
        nameLabel = null,
        showPromptBubble = false,
        alreadyLearned = false
    )
}

private fun DrawScope.drawBridge(x: Float, y: Float, w: Float, h: Float) {
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(10f, 10f)
    )
    for (px in 12..w.toInt() step 22) {
        drawLine(
            color = Color(0xFF92400E),
            start = Offset(x + px, y + 4f),
            end = Offset(x + px, y + h - 4f),
            strokeWidth = 3f
        )
    }
    // Bridge railings
    drawRect(color = Color(0xFF78350F), topLeft = Offset(x, y), size = Size(w, 12f))
    drawRect(color = Color(0xFF78350F), topLeft = Offset(x, y + h - 12f), size = Size(w, 12f))
}

private fun DrawScope.drawShrine(x: Float, y: Float, timeSec: Float) {
    val w = size.width
    val h = size.height
    if (x < -160f || x > w + 160f || y < -160f || y > h + 160f) return

    // Soft golden aura
    val pulse = 90f + sin(timeSec * 2f) * 10f
    drawCircle(color = Color(0x44FDE047), radius = pulse, center = Offset(x, y))

    // Torii-style Blossom Arch
    drawRect(color = Color(0xFFFB7185), topLeft = Offset(x - 60f, y - 40f), size = Size(16f, 100f))
    drawRect(color = Color(0xFFFB7185), topLeft = Offset(x + 44f, y - 40f), size = Size(16f, 100f))
    drawRoundRect(
        color = Color(0xFFF43F5E),
        topLeft = Offset(x - 84f, y - 58f),
        size = Size(168f, 22f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRect(color = Color(0xFFFB7185), topLeft = Offset(x - 66f, y - 22f), size = Size(132f, 12f))
}

private fun DrawScope.drawVillageHouse(house: VillageHouse, offX: Float, offY: Float, timeSec: Float) {
    val sx = house.x + offX
    val sy = house.y + offY
    if (sx < -250f || sx > size.width + 250f || sy < -250f || sy > size.height + 250f) return

    val hw = house.width
    val hh = house.height

    // Soft drop shadow
    drawOval(
        color = Color(0x33000000),
        topLeft = Offset(sx - hw * 0.52f, sy + hh * 0.36f),
        size = Size(hw * 1.04f, 34f)
    )

    // Wall
    drawRoundRect(
        color = house.wallColor,
        topLeft = Offset(sx - hw / 2f, sy - hh * 0.1f),
        size = Size(hw, hh * 0.6f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Cute wood door
    drawRoundRect(
        color = Color(0xFFB45309),
        topLeft = Offset(sx - 24f, sy + hh * 0.18f),
        size = Size(48f, hh * 0.32f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawCircle(color = Color(0xFFFDE047), radius = 4f, center = Offset(sx + 12f, sy + hh * 0.35f))

    // Glowing anime windows
    for (wx in listOf(-hw * 0.32f, hw * 0.16f)) {
        drawRoundRect(
            color = Color(0xFFBAE6FD),
            topLeft = Offset(sx + wx, sy + hh * 0.08f),
            size = Size(34f, 32f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(sx + wx, sy + hh * 0.08f),
            size = Size(34f, 32f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 3f)
        )
    }

    // Sloped Anime Roof
    val roofPath = Path().apply {
        moveTo(sx - hw * 0.58f, sy - hh * 0.06f)
        lineTo(sx, sy - hh * 0.56f)
        lineTo(sx + hw * 0.58f, sy - hh * 0.06f)
        close()
    }
    drawPath(roofPath, color = house.roofColor)
    drawPath(roofPath, color = Color(0x33000000), style = Stroke(width = 4f))

    // Animated Windmill on the Library!
    if (house.id == HouseId.WINDMILL_LIBRARY) {
        val hub = Offset(sx, sy - hh * 0.42f)
        rotate(degrees = (timeSec * 55f) % 360f, pivot = hub) {
            for (angle in listOf(0f, 90f, 180f, 270f)) {
                rotate(degrees = angle, pivot = hub) {
                    drawRoundRect(
                        color = Color(0xFFFFFBEB),
                        topLeft = Offset(hub.x - 8f, hub.y - 78f),
                        size = Size(16f, 70f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        drawCircle(color = Color(0xFFF59E0B), radius = 10f, center = hub)
    }

    // House Name Sign
    drawContext.canvas.nativeCanvas.drawRoundRect(
        sx - 105f, sy - hh * 0.72f, sx + 105f, sy - hh * 0.54f,
        14f, 14f, AnimePaints.labelBg
    )
    drawContext.canvas.nativeCanvas.drawText(
        house.name, sx, sy - hh * 0.59f, AnimePaints.subText
    )
}

private fun DrawScope.drawAnimeTree(x: Float, y: Float, radius: Float, isSakura: Boolean, timeSec: Float) {
    if (x < -140f || x > size.width + 140f || y < -140f || y > size.height + 140f) return

    val sway = sin(timeSec * 1.9f + x * 0.01f) * 5f
    drawOval(
        color = Color(0x28000000),
        topLeft = Offset(x - radius * 0.65f, y + radius * 0.35f),
        size = Size(radius * 1.3f, radius * 0.45f)
    )
    // Trunk
    drawRoundRect(
        color = Color(0xFF92400E),
        topLeft = Offset(x - radius * 0.16f, y - radius * 0.1f),
        size = Size(radius * 0.32f, radius * 0.65f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Leafy canopy
    val mainLeaf = if (isSakura) Color(0xFFF9A8D4) else Color(0xFF10B981)
    val highLeaf = if (isSakura) Color(0xFFFBCFE8) else Color(0xFF34D399)

    drawCircle(color = mainLeaf, radius = radius * 0.72f, center = Offset(x + sway, y - radius * 0.38f))
    drawCircle(color = mainLeaf, radius = radius * 0.54f, center = Offset(x - radius * 0.42f + sway, y - radius * 0.22f))
    drawCircle(color = mainLeaf, radius = radius * 0.54f, center = Offset(x + radius * 0.42f + sway, y - radius * 0.22f))
    drawCircle(color = highLeaf, radius = radius * 0.44f, center = Offset(x - radius * 0.14f + sway, y - radius * 0.52f))
}

private fun DrawScope.drawVehicle(v: MovingVehicle, offX: Float, offY: Float, timeSec: Float) {
    val sx = v.x + offX
    val sy = v.y + offY
    if (sx < -140f || sx > size.width + 140f || sy < -100f || sy > size.height + 100f) return

    val dir = if (v.speed >= 0f) 1f else -1f
    val bounce = sin(timeSec * 16f) * 1.8f

    when (v.type) {
        VehicleType.BICYCLE -> {
            drawCircle(color = Color(0xFF334155), radius = 14f, center = Offset(sx - 20f, sy + 10f), style = Stroke(width = 4f))
            drawCircle(color = Color(0xFF334155), radius = 14f, center = Offset(sx + 20f, sy + 10f), style = Stroke(width = 4f))
            drawLine(color = v.bodyColor, start = Offset(sx - 20f, sy + 10f), end = Offset(sx, sy - 6f + bounce), strokeWidth = 4f)
            drawLine(color = v.bodyColor, start = Offset(sx + 20f, sy + 10f), end = Offset(sx + 10f * dir, sy - 12f + bounce), strokeWidth = 4f)
            // Rider head
            drawCircle(color = Color(0xFFFDE68A), radius = 10f, center = Offset(sx - 2f * dir, sy - 24f + bounce))
        }
        VehicleType.MOTORBIKE -> {
            drawOval(color = Color(0x33000000), topLeft = Offset(sx - 34f, sy + 14f), size = Size(68f, 12f))
            drawCircle(color = Color(0xFF1E293B), radius = 13f, center = Offset(sx - 22f, sy + 10f))
            drawCircle(color = Color(0xFF1E293B), radius = 13f, center = Offset(sx + 22f, sy + 10f))
            drawRoundRect(
                color = v.bodyColor,
                topLeft = Offset(sx - 26f, sy - 8f + bounce),
                size = Size(52f, 18f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Cute helmeted rider
            drawCircle(color = Color(0xFFFFFFFF), radius = 12f, center = Offset(sx - 4f * dir, sy - 22f + bounce))
            drawCircle(color = Color(0xFF38BDF8), radius = 6f, center = Offset(sx + 2f * dir, sy - 22f + bounce))
        }
        VehicleType.COOL_CAR -> {
            drawOval(color = Color(0x33000000), topLeft = Offset(sx - 56f, sy + 16f), size = Size(112f, 16f))
            // Car cabin
            drawRoundRect(
                color = Color(0xFFE0F2FE),
                topLeft = Offset(sx - 28f, sy - 28f + bounce),
                size = Size(56f, 24f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Sleek body
            drawRoundRect(
                color = v.bodyColor,
                topLeft = Offset(sx - 52f, sy - 10f + bounce),
                size = Size(104f, 24f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Headlight
            drawCircle(color = Color(0xFFFEF08A), radius = 5f, center = Offset(sx + 48f * dir, sy + 2f + bounce))
            // Wheels
            drawCircle(color = Color(0xFF1E293B), radius = 12f, center = Offset(sx - 30f, sy + 14f))
            drawCircle(color = Color(0xFFE2E8F0), radius = 5f, center = Offset(sx - 30f, sy + 14f))
            drawCircle(color = Color(0xFF1E293B), radius = 12f, center = Offset(sx + 30f, sy + 14f))
            drawCircle(color = Color(0xFFE2E8F0), radius = 5f, center = Offset(sx + 30f, sy + 14f))
        }
    }
}

private fun DrawScope.drawPlayerOnBike(
    x: Float,
    y: Float,
    facingRight: Boolean,
    walkCycle: Float,
    stage: GrowthStage,
    timeSec: Float
) {
    val dir = if (facingRight) 1f else -1f
    val bob = sin(walkCycle * 2f) * 2f
    drawOval(color = Color(0x33000000), topLeft = Offset(x - 32f, y + 18f), size = Size(64f, 14f))
    drawCircle(color = Color(0xFF1E293B), radius = 15f, center = Offset(x - 22f, y + 14f), style = Stroke(width = 4.5f))
    drawCircle(color = Color(0xFF1E293B), radius = 15f, center = Offset(x + 22f, y + 14f), style = Stroke(width = 4.5f))
    drawLine(color = Color(0xFF38BDF8), start = Offset(x - 22f, y + 14f), end = Offset(x, y - 4f + bob), strokeWidth = 5f)
    drawLine(color = Color(0xFF38BDF8), start = Offset(x + 22f, y + 14f), end = Offset(x + 12f * dir, y - 14f + bob), strokeWidth = 5f)

    drawAnimePerson(
        x = x - 2f * dir,
        y = y - 16f + bob,
        scale = stage.heightScale * 0.92f,
        walkCycle = 0f,
        facingRight = facingRight,
        shirtColor = Color(0xFF38BDF8),
        hairColor = Color(0xFF1E293B),
        hasScarf = stage.hasScarf,
        hasHat = stage.hasHat,
        hasAura = stage.hasAura,
        timeSec = timeSec,
        nameLabel = null,
        showPromptBubble = false,
        alreadyLearned = false
    )
}

private fun DrawScope.drawAnimePerson(
    x: Float,
    y: Float,
    scale: Float,
    walkCycle: Float,
    facingRight: Boolean,
    shirtColor: Color,
    hairColor: Color,
    hasScarf: Boolean,
    hasHat: Boolean,
    hasAura: Boolean,
    timeSec: Float,
    nameLabel: String?,
    showPromptBubble: Boolean,
    alreadyLearned: Boolean
) {
    val dir = if (facingRight) 1f else -1f
    val bob = kotlin.math.abs(sin(walkCycle)) * -5f * scale
    val legSwing = sin(walkCycle) * 10f * scale

    // Peaceful Sage Golden Aura
    if (hasAura) {
        val pulse = 36f * scale + sin(timeSec * 3f) * 4f
        drawCircle(color = Color(0x44FDE047), radius = pulse, center = Offset(x, y - 14f * scale))
    }

    // Shadow
    drawOval(
        color = Color(0x33000000),
        topLeft = Offset(x - 18f * scale, y + 18f * scale),
        size = Size(36f * scale, 12f * scale)
    )

    // Legs
    drawLine(
        color = Color(0xFF334155),
        start = Offset(x - 6f * scale, y + 4f * scale),
        end = Offset(x - 6f * scale - legSwing, y + 22f * scale),
        strokeWidth = 6f * scale,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF334155),
        start = Offset(x + 6f * scale, y + 4f * scale),
        end = Offset(x + 6f * scale + legSwing, y + 22f * scale),
        strokeWidth = 6f * scale,
        cap = StrokeCap.Round
    )

    // Flowing Anime Scarf in the breeze!
    if (hasScarf) {
        val breezeWave = sin(timeSec * 5f) * 5f
        val scarfPath = Path().apply {
            moveTo(x, y - 14f * scale + bob)
            lineTo(x - 24f * dir * scale, y - 8f * scale + breezeWave)
            lineTo(x - 20f * dir * scale, y + 2f * scale + breezeWave)
            close()
        }
        drawPath(scarfPath, color = Color(0xFFFB7185))
    }

    // Torso / Tunic
    drawRoundRect(
        color = shirtColor,
        topLeft = Offset(x - 14f * scale, y - 16f * scale + bob),
        size = Size(28f * scale, 26f * scale),
        cornerRadius = CornerRadius(10f * scale, 10f * scale)
    )

    // Cute Anime Head
    val headY = y - 30f * scale + bob
    drawCircle(color = Color(0xFFFFEDD5), radius = 16f * scale, center = Offset(x, headY))

    // Hair
    drawArc(
        color = hairColor,
        startAngle = 175f,
        sweepAngle = 190f,
        useCenter = true,
        topLeft = Offset(x - 17f * scale, headY - 17f * scale),
        size = Size(34f * scale, 32f * scale)
    )

    // Expressive Anime Eyes + Rosy Cheeks
    val eyeOffsetX = 4f * dir * scale
    drawCircle(color = Color(0xFF0F172A), radius = 2.6f * scale, center = Offset(x + eyeOffsetX - 4f * scale, headY + 1f * scale))
    drawCircle(color = Color(0xFF0F172A), radius = 2.6f * scale, center = Offset(x + eyeOffsetX + 5f * scale, headY + 1f * scale))
    drawCircle(color = Color(0x66FB7185), radius = 3.2f * scale, center = Offset(x + eyeOffsetX - 7f * scale, headY + 5f * scale))
    drawCircle(color = Color(0x66FB7185), radius = 3.2f * scale, center = Offset(x + eyeOffsetX + 8f * scale, headY + 5f * scale))

    // Straw Adventurer Hat
    if (hasHat) {
        drawOval(
            color = Color(0xFFFDE047),
            topLeft = Offset(x - 22f * scale, headY - 18f * scale),
            size = Size(44f * scale, 12f * scale)
        )
        drawRoundRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(x - 13f * scale, headY - 26f * scale),
            size = Size(26f * scale, 12f * scale),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )
    }

    // Name tag for NPCs
    if (nameLabel != null) {
        val tagY = headY - 32f * scale
        drawContext.canvas.nativeCanvas.drawRoundRect(
            x - 62f, tagY - 22f, x + 62f, tagY + 8f, 12f, 12f, AnimePaints.labelBg
        )
        val badge = if (alreadyLearned) nameLabel else "$nameLabel *"
        drawContext.canvas.nativeCanvas.drawText(badge, x, tagY, AnimePaints.subText)
    }

    // Floating "..." indicator when player is close enough to talk
    if (showPromptBubble) {
        val bounce = sin(timeSec * 5f) * 4f
        val by = headY - 58f * scale + bounce
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(x - 26f, by - 18f),
            size = Size(52f, 28f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawCircle(color = Color(0xFF0EA5E9), radius = 3f, center = Offset(x - 10f, by - 4f))
        drawCircle(color = Color(0xFF0EA5E9), radius = 3f, center = Offset(x, by - 4f))
        drawCircle(color = Color(0xFF0EA5E9), radius = 3f, center = Offset(x + 10f, by - 4f))
    }
}

private fun DrawScope.drawHeavenBreezeOverlay(
    timeSec: Float,
    petals: List<BreezePetal>,
    w: Float,
    h: Float
) {
    // Gentle diagonal sunlight rays
    drawLine(
        color = Color(0x1EFFFFFF),
        start = Offset(w * 0.15f, 0f),
        end = Offset(w * 0.45f, h),
        strokeWidth = 90f
    )
    drawLine(
        color = Color(0x16FEF08A),
        start = Offset(w * 0.55f, 0f),
        end = Offset(w * 0.85f, h),
        strokeWidth = 120f
    )

    // Smoothly sweeping animated wind ribbons
    for (r in 0..2) {
        val baseY = h * (0.22f + r * 0.27f)
        val progress = ((timeSec * 0.26f + r * 0.35f) % 1.4f) - 0.2f
        val startX = w * progress
        val windPath = Path().apply {
            moveTo(startX, baseY)
            cubicTo(
                startX + 90f, baseY - 24f,
                startX + 180f, baseY + 24f,
                startX + 270f, baseY - 8f
            )
        }
        drawPath(
            path = windPath,
            color = Color(0x4DFFFFFF),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
    }

    // Floating cherry blossom petals & light motes
    for (p in petals) {
        val wobble = sin(timeSec * 2.5f + p.phase) * 8f
        rotate(degrees = (timeSec * 60f + p.phase * 40f) % 360f, pivot = Offset(p.x, p.y + wobble)) {
            drawOval(
                color = p.color,
                topLeft = Offset(p.x - p.size, p.y + wobble - p.size * 0.55f),
                size = Size(p.size * 2f, p.size * 1.15f)
            )
        }
    }
}
