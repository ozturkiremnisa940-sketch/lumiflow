package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HomeDecorItem
import com.example.model.MascotHomeTheme
import com.example.model.TimeSlot
import com.example.ui.theme.BlushPink
import com.example.ui.theme.DeepLavender
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PastelPink
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPurple
import com.example.ui.theme.WarmGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MascotHouseBackdrop(
    theme: MascotHomeTheme,
    timeSlot: TimeSlot,
    decorItems: Set<HomeDecorItem>,
    isMiniPlayActive: Boolean,
    onCatchPlayStar: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "house_ambient")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    val starFloat by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_float"
    )

    var starPositionIndex by remember { mutableIntStateOf(0) }

    BoxWithConstraints(modifier = modifier) {
        val boxW = maxWidth
        val boxH = maxHeight

        // Cozy Room Canvas Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.72f

            // 1. Wall / Sky Backdrop by Theme
            val (wallTop, wallBottom, floorTop, floorBottom, rugColor) = when (theme) {
                MascotHomeTheme.LAVENDER_ROOM -> listOf(
                    Color(0xFFF6F0FE), Color(0xFFE7DAFA),
                    Color(0xFFEBD9C5), Color(0xFFD9C0A6),
                    SoftPurple
                )
                MascotHomeTheme.FOREST_CABIN -> listOf(
                    Color(0xFFF1F7ED), Color(0xFFD8EAD4),
                    Color(0xFFDCC1A0), Color(0xFFC5A37D),
                    MintAccent
                )
                MascotHomeTheme.CLOUD_TERRACE -> listOf(
                    skyTopFor(timeSlot), skyBottomFor(timeSlot),
                    Color(0xFFF1E8FA), Color(0xFFDFCFF2),
                    PastelPink
                )
                MascotHomeTheme.FLOWER_GARDEN -> listOf(
                    Color(0xFFFFF2F5), Color(0xFFFBE1E8),
                    Color(0xFFD9F0E3), Color(0xFFB7E1CB),
                    BlushPink
                )
            }

            drawRect(
                brush = Brush.verticalGradient(listOf(wallTop, wallBottom)),
                size = Size(w, floorY)
            )

            // 2. Cozy Floor
            drawRect(
                brush = Brush.verticalGradient(listOf(floorTop, floorBottom)),
                topLeft = Offset(0f, floorY),
                size = Size(w, h - floorY)
            )
            // Baseboard trim
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(0f, floorY),
                end = Offset(w, floorY),
                strokeWidth = 3.dp.toPx()
            )

            // 3. Arched / Round Window showing live Time of Day!
            if (theme != MascotHomeTheme.CLOUD_TERRACE) {
                drawCozyWindow(
                    center = Offset(w * 0.50f, h * 0.34f),
                    width = w * 0.36f,
                    height = h * 0.34f,
                    isRound = theme == MascotHomeTheme.FOREST_CABIN,
                    timeSlot = timeSlot,
                    twinkle = twinkle
                )
            } else {
                // Cloud Terrace floating clouds & stars + balcony railing
                drawSkyCelestials(
                    areaTopLeft = Offset(w * 0.12f, h * 0.08f),
                    areaSize = Size(w * 0.76f, h * 0.45f),
                    timeSlot = timeSlot,
                    twinkle = twinkle
                )
                // Terrace clouds
                drawFluffyCloud(Offset(w * 0.22f, h * 0.32f), w * 0.09f)
                drawFluffyCloud(Offset(w * 0.78f, h * 0.25f), w * 0.08f)
                // Balcony railing posts
                val railY = floorY - h * 0.09f
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(w * 0.04f, railY),
                    end = Offset(w * 0.96f, railY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                for (i in 1..7) {
                    val px = w * (i / 8f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(px, railY),
                        end = Offset(px, floorY),
                        strokeWidth = 2.5.dp.toPx()
                    )
                }
            }

            // Garden blossoms on Flower Garden theme
            if (theme == MascotHomeTheme.FLOWER_GARDEN) {
                val blossomOffsets = listOf(
                    Offset(w * 0.14f, h * 0.22f),
                    Offset(w * 0.85f, h * 0.20f),
                    Offset(w * 0.22f, h * 0.84f),
                    Offset(w * 0.80f, h * 0.86f)
                )
                blossomOffsets.forEach { pos ->
                    drawCircle(color = BlushPink.copy(alpha = 0.75f), radius = 6.dp.toPx(), center = pos)
                    drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = pos)
                }
            }

            // 4. Optional Decor: Mini Bookshelf on upper-left wall
            if (HomeDecorItem.BOOKSHELF in decorItems) {
                drawMiniBookshelf(topLeft = Offset(w * 0.07f, h * 0.24f), width = w * 0.20f)
            }

            // 5. Optional Decor: Twinkling Fairy Lights draped across ceiling!
            if (HomeDecorItem.FAIRY_LIGHTS in decorItems) {
                drawFairyLights(width = w, height = h, twinkle = twinkle)
            }

            // 6. Soft Woven Circular Rug under Mascot
            drawOval(
                color = rugColor.copy(alpha = 0.55f),
                topLeft = Offset(w * 0.17f, floorY + h * 0.03f),
                size = Size(w * 0.66f, h * 0.21f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.5f),
                topLeft = Offset(w * 0.21f, floorY + h * 0.055f),
                size = Size(w * 0.58f, h * 0.16f),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // 7. Optional Decor: Fluffy Cushion on floor left-back
            if (HomeDecorItem.CUSHION in decorItems) {
                drawCozyCushion(center = Offset(w * 0.21f, floorY + h * 0.06f), unit = w * 0.009f)
            }

            // 8. Optional Decor: Glowing Star Floor Lamp on left
            if (HomeDecorItem.LAMP in decorItems) {
                drawStarLamp(
                    base = Offset(w * 0.13f, floorY + h * 0.04f),
                    height = h * 0.30f,
                    isNight = timeSlot == TimeSlot.NIGHT || timeSlot == TimeSlot.EVENING,
                    twinkle = twinkle
                )
            }

            // 9. Optional Decor: Potted Bamboo Plant on right
            if (HomeDecorItem.PLANT in decorItems) {
                drawPottedBamboo(base = Offset(w * 0.86f, floorY + h * 0.06f), scale = w * 0.0085f)
            }
        }

        // Foreground Mascot Stage Content
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            content()
        }

        // Interactive Mini-Play Floating Collectible Star right inside the house!
        if (isMiniPlayActive) {
            val positions = remember {
                listOf(
                    0.16f to 0.22f,
                    0.78f to 0.24f,
                    0.18f to 0.62f,
                    0.76f to 0.58f,
                    0.48f to 0.14f
                )
            }
            val (fx, fy) = positions[starPositionIndex % positions.size]
            val starX = (boxW - 52.dp) * fx
            val starY = (boxH - 52.dp) * fy + starFloat.dp

            Surface(
                shape = CircleShape,
                color = WarmGold.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .offset(x = starX, y = starY)
                    .size(50.dp)
                    .clip(CircleShape)
                    .testTag("mini_play_star_button")
                    .clickable {
                        starPositionIndex += 1
                        onCatchPlayStar()
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "⭐", fontSize = 24.sp)
                }
            }
        }
    }
}

private fun skyTopFor(slot: TimeSlot): Color = when (slot) {
    TimeSlot.MORNING -> Color(0xFFFFE7C7)
    TimeSlot.AFTERNOON -> Color(0xFFCDE9FF)
    TimeSlot.EVENING -> Color(0xFFF6C2DA)
    TimeSlot.NIGHT -> Color(0xFF2B1F48)
}

private fun skyBottomFor(slot: TimeSlot): Color = when (slot) {
    TimeSlot.MORNING -> Color(0xFFFFF5E2)
    TimeSlot.AFTERNOON -> Color(0xFFEAF7FF)
    TimeSlot.EVENING -> Color(0xFFDCC7F5)
    TimeSlot.NIGHT -> Color(0xFF4F3A7A)
}

private fun DrawScope.drawCozyWindow(
    center: Offset,
    width: Float,
    height: Float,
    isRound: Boolean,
    timeSlot: TimeSlot,
    twinkle: Float
) {
    val topLeft = Offset(center.x - width / 2f, center.y - height / 2f)
    val frameColor = Color.White.copy(alpha = 0.94f)
    val skyBrush = Brush.verticalGradient(
        colors = listOf(skyTopFor(timeSlot), skyBottomFor(timeSlot)),
        startY = topLeft.y,
        endY = topLeft.y + height
    )

    if (isRound) {
        val r = minOf(width, height) * 0.52f
        drawCircle(brush = skyBrush, radius = r, center = center)
        drawSkyCelestials(
            areaTopLeft = Offset(center.x - r * 0.8f, center.y - r * 0.8f),
            areaSize = Size(r * 1.6f, r * 1.6f),
            timeSlot = timeSlot,
            twinkle = twinkle
        )
        drawCircle(color = frameColor, radius = r, center = center, style = Stroke(width = 4.5.dp.toPx()))
        drawLine(color = frameColor, start = Offset(center.x - r, center.y), end = Offset(center.x + r, center.y), strokeWidth = 2.5.dp.toPx())
        drawLine(color = frameColor, start = Offset(center.x, center.y - r), end = Offset(center.x, center.y + r), strokeWidth = 2.5.dp.toPx())
    } else {
        drawRoundRect(
            brush = skyBrush,
            topLeft = topLeft,
            size = Size(width, height),
            cornerRadius = CornerRadius(width * 0.45f, width * 0.45f)
        )
        drawSkyCelestials(topLeft, Size(width, height), timeSlot, twinkle)
        drawRoundRect(
            color = frameColor,
            topLeft = topLeft,
            size = Size(width, height),
            cornerRadius = CornerRadius(width * 0.45f, width * 0.45f),
            style = Stroke(width = 4.5.dp.toPx())
        )
        drawLine(
            color = frameColor,
            start = Offset(center.x, topLeft.y),
            end = Offset(center.x, topLeft.y + height),
            strokeWidth = 2.4.dp.toPx()
        )
        drawLine(
            color = frameColor,
            start = Offset(topLeft.x, center.y + height * 0.08f),
            end = Offset(topLeft.x + width, center.y + height * 0.08f),
            strokeWidth = 2.4.dp.toPx()
        )
        // Window sill
        drawRoundRect(
            color = frameColor,
            topLeft = Offset(topLeft.x - 6.dp.toPx(), topLeft.y + height - 2.dp.toPx()),
            size = Size(width + 12.dp.toPx(), 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }
}

private fun DrawScope.drawSkyCelestials(
    areaTopLeft: Offset,
    areaSize: Size,
    timeSlot: TimeSlot,
    twinkle: Float
) {
    when (timeSlot) {
        TimeSlot.MORNING, TimeSlot.AFTERNOON -> {
            val sunCenter = Offset(areaTopLeft.x + areaSize.width * 0.70f, areaTopLeft.y + areaSize.height * 0.32f)
            drawCircle(color = WarmGold.copy(alpha = 0.28f), radius = areaSize.width * 0.16f, center = sunCenter)
            drawCircle(color = WarmGold, radius = areaSize.width * 0.10f, center = sunCenter)
            drawFluffyCloud(
                Offset(areaTopLeft.x + areaSize.width * 0.34f, areaTopLeft.y + areaSize.height * 0.60f),
                areaSize.width * 0.10f
            )
        }
        TimeSlot.EVENING -> {
            val sunCenter = Offset(areaTopLeft.x + areaSize.width * 0.52f, areaTopLeft.y + areaSize.height * 0.62f)
            drawCircle(color = Color(0xFFFFB28B).copy(alpha = 0.85f), radius = areaSize.width * 0.13f, center = sunCenter)
            drawCircle(color = Color.White.copy(alpha = twinkle), radius = 2.dp.toPx(), center = Offset(areaTopLeft.x + areaSize.width * 0.26f, areaTopLeft.y + areaSize.height * 0.25f))
            drawCircle(color = Color.White.copy(alpha = twinkle * 0.8f), radius = 1.6.dp.toPx(), center = Offset(areaTopLeft.x + areaSize.width * 0.74f, areaTopLeft.y + areaSize.height * 0.28f))
        }
        TimeSlot.NIGHT -> {
            val moonCenter = Offset(areaTopLeft.x + areaSize.width * 0.68f, areaTopLeft.y + areaSize.height * 0.32f)
            drawCircle(color = WarmGold.copy(alpha = 0.92f), radius = areaSize.width * 0.10f, center = moonCenter)
            drawCircle(color = skyTopFor(TimeSlot.NIGHT), radius = areaSize.width * 0.085f, center = Offset(moonCenter.x + areaSize.width * 0.045f, moonCenter.y - areaSize.width * 0.02f))
            val stars = listOf(0.25f to 0.28f, 0.42f to 0.20f, 0.30f to 0.55f, 0.74f to 0.62f)
            stars.forEachIndexed { i, (sx, sy) ->
                val a = if (i % 2 == 0) twinkle else (1.4f - twinkle).coerceIn(0.3f, 1f)
                drawCircle(
                    color = Color.White.copy(alpha = a),
                    radius = 2.dp.toPx(),
                    center = Offset(areaTopLeft.x + areaSize.width * sx, areaTopLeft.y + areaSize.height * sy)
                )
            }
        }
    }
}

private fun DrawScope.drawFluffyCloud(center: Offset, r: Float) {
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r, center = center)
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.78f, center = Offset(center.x - r * 0.85f, center.y + r * 0.15f))
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.78f, center = Offset(center.x + r * 0.85f, center.y + r * 0.15f))
}

private fun DrawScope.drawFairyLights(width: Float, height: Float, twinkle: Float) {
    val y0 = height * 0.04f
    val sag = height * 0.08f
    val wire = Path().apply {
        moveTo(0f, y0)
        quadraticTo(width * 0.25f, y0 + sag, width * 0.5f, y0 + sag * 0.35f)
        quadraticTo(width * 0.75f, y0 + sag, width, y0)
    }
    drawPath(wire, color = DeepLavender.copy(alpha = 0.45f), style = Stroke(width = 1.4.dp.toPx()))
    val bulbColors = listOf(WarmGold, BlushPink, MintSoft, SoftLilacSurface)
    for (i in 1..9) {
        val t = i / 10f
        val bx = width * t
        val by = y0 + (sin(t * PI * 2.0).toFloat() * 0.35f + 0.55f) * sag * 0.65f
        val alpha = if (i % 2 == 0) twinkle else (1.45f - twinkle).coerceIn(0.45f, 1f)
        val c = bulbColors[i % bulbColors.size]
        drawCircle(color = c.copy(alpha = alpha * 0.35f), radius = 7.dp.toPx(), center = Offset(bx, by))
        drawCircle(color = c.copy(alpha = alpha), radius = 3.2.dp.toPx(), center = Offset(bx, by))
    }
}

private fun DrawScope.drawMiniBookshelf(topLeft: Offset, width: Float) {
    val shelfH = 5.dp.toPx()
    val bookH = 15.dp.toPx()
    val bookColors = listOf(DeepLavender, BlushPink, MintAccent, WarmGold)
    bookColors.forEachIndexed { idx, color ->
        val bx = topLeft.x + 4.dp.toPx() + idx * (width * 0.21f)
        val bh = bookH - (idx % 2) * 2.5.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(bx, topLeft.y - bh),
            size = Size(width * 0.17f, bh),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
    drawRoundRect(
        color = Color(0xFFD6B59C),
        topLeft = topLeft,
        size = Size(width, shelfH),
        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
    )
}

private fun DrawScope.drawCozyCushion(center: Offset, unit: Float) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(PastelPink, BlushPink),
            center = Offset(center.x - 4f * unit, center.y - 3f * unit),
            radius = 18f * unit
        ),
        topLeft = Offset(center.x - 14f * unit, center.y - 7f * unit),
        size = Size(28f * unit, 14f * unit)
    )
    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 2.2f * unit, center = center)
}

private fun DrawScope.drawStarLamp(base: Offset, height: Float, isNight: Boolean, twinkle: Float) {
    val headCenter = Offset(base.x, base.y - height)
    // Lamp glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                WarmGold.copy(alpha = (if (isNight) 0.55f else 0.26f) * twinkle),
                Color.Transparent
            ),
            center = headCenter,
            radius = height * 0.62f
        ),
        radius = height * 0.62f,
        center = headCenter
    )
    // Pole & base
    drawLine(
        color = Color(0xFFBBA3D9),
        start = base,
        end = headCenter,
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawOval(
        color = Color(0xFFBBA3D9),
        topLeft = Offset(base.x - 10.dp.toPx(), base.y - 3.dp.toPx()),
        size = Size(20.dp.toPx(), 6.dp.toPx())
    )
    // Cute pastel dome shade
    drawCircle(color = WarmGold, radius = 9.5.dp.toPx(), center = headCenter)
    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 4.dp.toPx(), center = Offset(headCenter.x - 2.dp.toPx(), headCenter.y - 2.dp.toPx()))
}

private fun DrawScope.drawPottedBamboo(base: Offset, scale: Float) {
    // Bamboo stalks
    drawLine(
        color = MintDeep,
        start = Offset(base.x - 2f * scale, base.y - 10f * scale),
        end = Offset(base.x - 5f * scale, base.y - 28f * scale),
        strokeWidth = 3.2f * scale,
        cap = StrokeCap.Round
    )
    drawLine(
        color = MintAccent,
        start = Offset(base.x + 2f * scale, base.y - 10f * scale),
        end = Offset(base.x + 4f * scale, base.y - 24f * scale),
        strokeWidth = 3.2f * scale,
        cap = StrokeCap.Round
    )
    // Bamboo leaves
    drawOval(color = MintAccent, topLeft = Offset(base.x - 13f * scale, base.y - 31f * scale), size = Size(10f * scale, 5f * scale))
    drawOval(color = MintDeep, topLeft = Offset(base.x + 2f * scale, base.y - 28f * scale), size = Size(10f * scale, 5f * scale))
    // Cute pastel ceramic pot
    drawRoundRect(
        color = Color(0xFFF3C6CE),
        topLeft = Offset(base.x - 10f * scale, base.y - 12f * scale),
        size = Size(20f * scale, 13f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    drawRoundRect(
        color = Color(0xFFE7AAB5),
        topLeft = Offset(base.x - 11.5f * scale, base.y - 14f * scale),
        size = Size(23f * scale, 4f * scale),
        cornerRadius = CornerRadius(2f * scale, 2f * scale)
    )
}
