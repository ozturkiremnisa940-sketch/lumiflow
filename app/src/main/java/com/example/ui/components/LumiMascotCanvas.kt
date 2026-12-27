package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.LumiMood
import com.example.model.MascotAnimal
import com.example.ui.theme.BlushPink
import com.example.ui.theme.DeepLavender
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.MascotTearDrop
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PastelPink
import com.example.ui.theme.SoftPurple
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class BreathVisualPhase {
    NONE,
    INHALE,
    HOLD,
    EXHALE
}

enum class StretchVisualPose {
    NONE,
    NECK_RIGHT,
    NECK_LEFT,
    SHOULDER_ROLL,
    ARMS_UP
}

private data class ChubbyPlushPalette(
    val specular: Color,
    val main: Color,
    val shadow: Color,
    val deepShadow: Color,
    val cheekLight: Color,
    val cheekShadow: Color,
    val snoutLight: Color,
    val snoutShadow: Color,
    val earInner: Color,
    val noseColor: Color,
    val pawColor: Color
)

private fun plushPaletteFor(animal: MascotAnimal): ChubbyPlushPalette = when (animal) {
    // Exact glossy chubby 3D Mor Tilki palette inspired by user's screenshot!
    MascotAnimal.FOX -> ChubbyPlushPalette(
        specular = Color(0xFF9270F5),
        main = Color(0xFF6B46D4),
        shadow = Color(0xFF4C2CA8),
        deepShadow = Color(0xFF341A7C),
        cheekLight = Color(0xFFF6F4FA),
        cheekShadow = Color(0xFFBDB8CC),
        snoutLight = Color(0xFFF3F1F8),
        snoutShadow = Color(0xFFB5AFC5),
        earInner = Color(0xFFF3B7C7),
        noseColor = Color(0xFF141020),
        pawColor = Color(0xFF5333B0)
    )
    MascotAnimal.MONKEY -> ChubbyPlushPalette(
        specular = Color(0xFFD69F78),
        main = Color(0xFFA86F4B),
        shadow = Color(0xFF7D4C2F),
        deepShadow = Color(0xFF57321D),
        cheekLight = Color(0xFFFFECDD),
        cheekShadow = Color(0xFFDAB69C),
        snoutLight = Color(0xFFFFE9D8),
        snoutShadow = Color(0xFFD6AE92),
        earInner = Color(0xFFF9D1B7),
        noseColor = Color(0xFF281915),
        pawColor = Color(0xFF865334)
    )
    MascotAnimal.BEAR -> ChubbyPlushPalette(
        specular = Color(0xFFE6B58E),
        main = Color(0xFFC1885E),
        shadow = Color(0xFF94613D),
        deepShadow = Color(0xFF694126),
        cheekLight = Color(0xFFFFF5EA),
        cheekShadow = Color(0xFFD9C0AA),
        snoutLight = Color(0xFFFFF4E8),
        snoutShadow = Color(0xFFD4B9A1),
        earInner = Color(0xFFFBE1CC),
        noseColor = Color(0xFF261A16),
        pawColor = Color(0xFF9B6642)
    )
    MascotAnimal.SQUIRREL -> ChubbyPlushPalette(
        specular = Color(0xFFF5A978),
        main = Color(0xFFD57544),
        shadow = Color(0xFFA64F26),
        deepShadow = Color(0xFF763315),
        cheekLight = Color(0xFFFFF7F0),
        cheekShadow = Color(0xFFDFC4B4),
        snoutLight = Color(0xFFFFF5ED),
        snoutShadow = Color(0xFFD7BCAC),
        earInner = Color(0xFFFAD1D9),
        noseColor = Color(0xFF231618),
        pawColor = Color(0xFFB0572B)
    )
    MascotAnimal.PANDA -> ChubbyPlushPalette(
        specular = Color(0xFFFFFFFF),
        main = Color(0xFFF4F1F8),
        shadow = Color(0xFFD8D0E4),
        deepShadow = Color(0xFFB8ACC9),
        cheekLight = Color(0xFFFFFFFF),
        cheekShadow = Color(0xFFDCD5E6),
        snoutLight = Color(0xFFFFFFFF),
        snoutShadow = Color(0xFFD4CCE0),
        earInner = Color(0xFF332642),
        noseColor = Color(0xFF1A1226),
        pawColor = Color(0xFF332642)
    )
    MascotAnimal.RABBIT -> ChubbyPlushPalette(
        specular = Color(0xFFFFFFFF),
        main = Color(0xFFF3EBFF),
        shadow = Color(0xFFD7C6F0),
        deepShadow = Color(0xFFB49ED8),
        cheekLight = Color(0xFFFFFAFE),
        cheekShadow = Color(0xFFE3D3EC),
        snoutLight = Color(0xFFFFFFFF),
        snoutShadow = Color(0xFFDECDE8),
        earInner = Color(0xFFF9BFC9),
        noseColor = Color(0xFFE58AA4),
        pawColor = Color(0xFFDECFF5)
    )
}

@Composable
fun LumiMascot(
    animal: MascotAnimal = MascotAnimal.FOX,
    petName: String = "Lumi",
    mood: LumiMood = LumiMood.CALM,
    modifier: Modifier = Modifier,
    size: Dp = 186.dp,
    interactive3D: Boolean = false,
    spinTrigger: Int = 0,
    danceTrigger: Int = 0,
    jumpTrigger: Int = 0,
    breathScale: Float? = null,
    breathPhase: BreathVisualPhase = BreathVisualPhase.NONE,
    stretchPose: StretchVisualPose = StretchVisualPose.NONE,
    eyeGazeX: Float = 0f,
    onDarkSurface: Boolean = false,
    onTap: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val yawAnim = remember { Animatable(0f) }
    val jumpAnim = remember { Animatable(0f) }
    val danceAnim = remember { Animatable(0f) }

    LaunchedEffect(spinTrigger) {
        if (spinTrigger > 0) {
            val target = yawAnim.value + 360f
            yawAnim.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
            )
            yawAnim.snapTo(yawAnim.value % 360f)
        }
    }

    LaunchedEffect(jumpTrigger) {
        if (jumpTrigger > 0) {
            jumpAnim.animateTo(-17f, animationSpec = tween(145, easing = FastOutSlowInEasing))
            jumpAnim.animateTo(
                0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(danceTrigger) {
        if (danceTrigger > 0) {
            repeat(3) {
                danceAnim.animateTo(11f, animationSpec = tween(135))
                danceAnim.animateTo(-11f, animationSpec = tween(135))
            }
            danceAnim.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "chubby_mascot_alive")

    val idleBreath by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_breath"
    )

    val floatY by infiniteTransition.animateFloat(
        initialValue = -2.4f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == LumiMood.CELEBRATE) 580 else 2100,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    val tailWag by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 11f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == LumiMood.HAPPY || mood == LumiMood.CELEBRATE) 700 else 2000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tail_wag"
    )

    val blinkPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val chewPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chew"
    )

    val breathFlowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_flow"
    )

    val shoulderRollAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shoulder_roll"
    )

    val sparkleAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkles"
    )

    // Independent articulated Head Tilt for Neck Stretch!
    val targetHeadTilt = when (stretchPose) {
        StretchVisualPose.NECK_RIGHT -> 24f
        StretchVisualPose.NECK_LEFT -> -24f
        else -> 0f
    }
    val articulatedHeadTilt by androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetHeadTilt,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "head_neck_tilt"
    )

    val targetArmsUp = if (stretchPose == StretchVisualPose.ARMS_UP) 1f else 0f
    val armsUpProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetArmsUp,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "arms_up"
    )

    val isBlinking = blinkPhase > 0.94f && mood != LumiMood.HAPPY && mood != LumiMood.EATING
    val palette = remember(animal) { plushPaletteFor(animal) }

    val gestureModifier = if (interactive3D) {
        Modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    scope.launch {
                        val next = (yawAnim.value + dragAmount * 0.85f) % 360f
                        yawAnim.snapTo(next)
                    }
                }
            }
            .pointerInput(onTap) {
                detectTapGestures {
                    scope.launch {
                        jumpAnim.animateTo(-17f, animationSpec = tween(135))
                        jumpAnim.animateTo(
                            0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    onTap?.invoke()
                }
            }
    } else if (onTap != null) {
        Modifier.pointerInput(onTap) {
            detectTapGestures { onTap.invoke() }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .testTag("lumi_mascot_canvas")
            .semantics {
                contentDescription = "$petName (${animal.trName}), ruh hali: ${mood.trLabel}"
            }
            .then(gestureModifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val unit = minOf(w, h) / 100f
            val center = Offset(w / 2f, h / 2f + 2f * unit)

            val activeBreathScale = breathScale ?: idleBreath
            val bellyExpandX = when (breathPhase) {
                BreathVisualPhase.INHALE, BreathVisualPhase.HOLD -> 1f + (activeBreathScale - 1f) * 1.15f
                BreathVisualPhase.EXHALE -> 0.97f + (activeBreathScale - 0.90f) * 0.8f
                BreathVisualPhase.NONE -> activeBreathScale
            }
            val stretchTallY = 1f + armsUpProgress * 0.08f

            val yawRad = (yawAnim.value * PI / 180.0)
            val sinY = sin(yawRad).toFloat()
            val cosY = cos(yawRad).toFloat()
            val isFrontVisible = cosY >= -0.15f
            val faceAlpha = ((cosY + 0.15f) / 0.52f).coerceIn(0f, 1f)
            val faceShiftX = sinY * 14f * unit
            val faceScaleX = (0.52f + 0.48f * abs(cosY)).coerceIn(0.52f, 1f)

            // 1. Breathing Studio Outer Halo Rings (matching screenshot's glowing circle!)
            if (breathScale != null || onDarkSurface) {
                val ringColor = when (breathPhase) {
                    BreathVisualPhase.INHALE -> DeepLavender
                    BreathVisualPhase.HOLD -> WarmGold
                    BreathVisualPhase.EXHALE -> MintAccent
                    BreathVisualPhase.NONE -> DeepLavender
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.34f),
                            ringColor.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = 48f * unit * activeBreathScale
                    ),
                    radius = 48f * unit * activeBreathScale,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = if (breathPhase == BreathVisualPhase.HOLD) 0.42f else 0.24f),
                    radius = 45f * unit * activeBreathScale,
                    center = center,
                    style = Stroke(width = 1.6f * unit)
                )
            }

            // Soft 3D stage floor shadow pad (just like the purple pad in the user's screenshot!)
            val shadowScale = (1f + jumpAnim.value / 60f).coerceIn(0.68f, 1.05f)
            drawOval(
                color = (if (onDarkSurface) Color(0xFF4D347E) else DeepPlum).copy(alpha = if (onDarkSurface) 0.48f else 0.14f),
                topLeft = Offset(center.x - 30f * unit * shadowScale, center.y + 27f * unit),
                size = Size(60f * unit * shadowScale, 15f * unit * shadowScale)
            )

            val totalOffsetY = (floatY + jumpAnim.value) * unit

            translate(top = totalOffsetY) {
                rotate(degrees = danceAnim.value, pivot = Offset(center.x, center.y + 26f * unit)) {

                    // Tail behind body when front-facing
                    if (cosY >= 0f) {
                        drawChubbyTail(
                            animal = animal,
                            palette = palette,
                            center = center,
                            unit = unit,
                            sinY = sinY,
                            tailWag = tailWag,
                            isBackView = false
                        )
                    }

                    // 2. ULTRA-CHUBBY PLUSH 3D EGG BODY (inflates during Inhale!)
                    scale(
                        scaleX = bellyExpandX,
                        scaleY = activeBreathScale * stretchTallY,
                        pivot = Offset(center.x, center.y + 24f * unit)
                    ) {
                        // Plump round vinyl-shaded body
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.specular,
                                    palette.main,
                                    palette.shadow,
                                    palette.deepShadow
                                ),
                                center = Offset(center.x - 7f * unit, center.y + 6f * unit),
                                radius = 36f * unit
                            ),
                            topLeft = Offset(center.x - 23.5f * unit, center.y - 3f * unit),
                            size = Size(47f * unit, 39f * unit)
                        )

                        // Soft chin contact shadow under head for genuine 3D depth!
                        drawOval(
                            color = palette.deepShadow.copy(alpha = 0.28f),
                            topLeft = Offset(center.x - 19f * unit, center.y - 2.5f * unit),
                            size = Size(38f * unit, 7f * unit)
                        )

                        // Subtle belly patch for Squirrel/Monkey/Bear
                        if (animal == MascotAnimal.MONKEY || animal == MascotAnimal.BEAR || animal == MascotAnimal.SQUIRREL) {
                            if (cosY > -0.1f) {
                                val bellyAlpha = ((cosY + 0.1f) / 0.5f).coerceIn(0f, 1f)
                                drawOval(
                                    color = palette.cheekLight.copy(alpha = 0.55f * bellyAlpha),
                                    topLeft = Offset(center.x - 12f * unit + sinY * 9f * unit, center.y + 8f * unit),
                                    size = Size(24f * unit * faceScaleX, 18f * unit)
                                )
                            }
                        }

                        // Chubby little side arms (roll during SHOULDER_ROLL, lift during ARMS_UP/CELEBRATE!)
                        val rollRad = (shoulderRollAngle * PI / 180.0)
                        val rollDx = if (stretchPose == StretchVisualPose.SHOULDER_ROLL) (cos(rollRad) * 3.5f * unit).toFloat() else 0f
                        val rollDy = if (stretchPose == StretchVisualPose.SHOULDER_ROLL) (sin(rollRad) * 4.5f * unit).toFloat() else 0f
                        val armLiftY = when {
                            armsUpProgress > 0.01f -> -16f * unit * armsUpProgress
                            mood == LumiMood.CELEBRATE -> -8f * unit
                            mood == LumiMood.EATING -> -4f * unit - chewPhase * 2f * unit
                            else -> 0f
                        }
                        // Left arm sphere
                        draw3DSphere(
                            center = Offset(center.x - 22.5f * unit + rollDx, center.y + 12f * unit + armLiftY + rollDy),
                            radiusX = 6.2f * unit,
                            radiusY = 7.5f * unit,
                            light = palette.specular,
                            main = palette.pawColor,
                            shadow = palette.deepShadow
                        )
                        // Right arm sphere
                        draw3DSphere(
                            center = Offset(center.x + 22.5f * unit - rollDx, center.y + 12f * unit + armLiftY + rollDy),
                            radiusX = 6.2f * unit,
                            radiusY = 7.5f * unit,
                            light = palette.specular,
                            main = palette.pawColor,
                            shadow = palette.deepShadow
                        )

                        // Two Plump Round 3D Feet tucked at bottom front (exact match to screenshot!)
                        val feetShift = sinY * 4f * unit
                        draw3DSphere(
                            center = Offset(center.x - 13.5f * unit + feetShift, center.y + 32f * unit),
                            radiusX = 7.6f * unit,
                            radiusY = 6.2f * unit,
                            light = palette.specular,
                            main = palette.pawColor,
                            shadow = palette.deepShadow
                        )
                        draw3DSphere(
                            center = Offset(center.x + 13.5f * unit + feetShift, center.y + 32f * unit),
                            radiusX = 7.6f * unit,
                            radiusY = 6.2f * unit,
                            light = palette.specular,
                            main = palette.pawColor,
                            shadow = palette.deepShadow
                        )
                    }

                    // 3. ARTICULATED PLUMP 3D HEAD (tilts independently during Neck Stretch!)
                    val neckPivot = Offset(center.x, center.y + 1f * unit)
                    rotate(degrees = articulatedHeadTilt, pivot = neckPivot) {
                        scale(
                            scaleX = activeBreathScale,
                            scaleY = activeBreathScale,
                            pivot = Offset(center.x, center.y - 12f * unit)
                        ) {
                            // Animal-specific 3D ears attached to head so they tilt with neck!
                            drawChubbyEars(
                                animal = animal,
                                palette = palette,
                                center = center,
                                unit = unit,
                                sinY = sinY,
                                cosY = cosY,
                                mood = mood
                            )

                            // Plump glossy vinyl-shaded head sphere
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        palette.specular,
                                        palette.main,
                                        palette.shadow,
                                        palette.deepShadow
                                    ),
                                    center = Offset(center.x - 7f * unit, center.y - 24f * unit),
                                    radius = 38f * unit
                                ),
                                topLeft = Offset(center.x - 26.5f * unit, center.y - 31f * unit),
                                size = Size(53f * unit, 37.5f * unit)
                            )

                            // Soft top studio reflection sheen
                            drawOval(
                                color = Color.White.copy(alpha = 0.16f),
                                topLeft = Offset(center.x - 14f * unit, center.y - 29f * unit),
                                size = Size(24f * unit, 8f * unit)
                            )

                            // Focus headband when FOCUSED
                            if (mood == LumiMood.FOCUSED && isFrontVisible) {
                                drawRoundRect(
                                    color = MintAccent.copy(alpha = 0.92f * faceAlpha),
                                    topLeft = Offset(center.x - 22f * unit, center.y - 26f * unit),
                                    size = Size(44f * unit, 4.4f * unit),
                                    cornerRadius = CornerRadius(2.2f * unit, 2.2f * unit)
                                )
                            }

                            // 4. FRONT FACE: HUGE PUFFY 3D CHEEKS, PROTRUDING SNOUT BALL, MARBLE EYES!
                            if (isFrontVisible && faceAlpha > 0.05f) {
                                drawChubby3DFace(
                                    animal = animal,
                                    palette = palette,
                                    center = center,
                                    unit = unit,
                                    faceShiftX = faceShiftX,
                                    faceScaleX = faceScaleX,
                                    faceAlpha = faceAlpha,
                                    mood = mood,
                                    isBlinking = isBlinking,
                                    chewPhase = chewPhase,
                                    breathPhase = breathPhase,
                                    breathFlowPhase = breathFlowPhase,
                                    stretchPose = stretchPose,
                                    eyeGazeX = eyeGazeX
                                )
                            }
                        }
                    }

                    // Tail in FRONT when viewing from the back (360° drag!)
                    if (cosY < 0f) {
                        drawChubbyTail(
                            animal = animal,
                            palette = palette,
                            center = center,
                            unit = unit,
                            sinY = sinY,
                            tailWag = tailWag,
                            isBackView = true
                        )
                    }
                }
            }

            // 5. Celebration / Happy / Hold-breath ambient sparkles
            if (mood == LumiMood.CELEBRATE || mood == LumiMood.HAPPY || breathPhase == BreathVisualPhase.HOLD) {
                val colors = listOf(DeepLavender, BlushPink, MintAccent, WarmGold)
                for (i in 0 until 6) {
                    val angleRad = ((sparkleAngle + i * 60f) * PI / 180.0)
                    val radius = (40f + (i % 2) * 4.5f) * unit
                    val px = center.x + (cos(angleRad) * radius).toFloat()
                    val py = center.y + (sin(angleRad) * radius * 0.86f).toFloat()
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = 0.88f),
                        radius = (if (mood == LumiMood.CELEBRATE) 2.7f else 2.0f) * unit,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

private fun DrawScope.draw3DSphere(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    light: Color,
    main: Color,
    shadow: Color,
    alpha: Float = 1f
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                light.copy(alpha = alpha),
                main.copy(alpha = alpha),
                shadow.copy(alpha = alpha)
            ),
            center = Offset(center.x - radiusX * 0.30f, center.y - radiusY * 0.32f),
            radius = maxOf(radiusX, radiusY) * 1.45f
        ),
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f)
    )
}

private fun DrawScope.drawChubbyEars(
    animal: MascotAnimal,
    palette: ChubbyPlushPalette,
    center: Offset,
    unit: Float,
    sinY: Float,
    cosY: Float,
    mood: LumiMood
) {
    val sadDroop = if (mood == LumiMood.SAD) 12f else 0f
    val leftX = center.x - 16f * unit * (0.76f + 0.24f * abs(cosY)) - sinY * 4f * unit
    val rightX = center.x + 16f * unit * (0.76f + 0.24f * abs(cosY)) - sinY * 4f * unit
    val showInner = cosY > -0.15f

    when (animal) {
        MascotAnimal.FOX, MascotAnimal.SQUIRREL -> {
            val earH = if (animal == MascotAnimal.FOX) 18f * unit else 13.5f * unit
            // Left pointed 3D ear (matching user's screenshot!)
            rotate(degrees = -7f - sadDroop, pivot = Offset(leftX, center.y - 25f * unit)) {
                val p = Path().apply {
                    moveTo(leftX - 6.5f * unit, center.y - 21f * unit)
                    lineTo(leftX - 1.5f * unit, center.y - 23f * unit - earH)
                    lineTo(leftX + 7.5f * unit, center.y - 25f * unit)
                    close()
                }
                drawPath(
                    p,
                    brush = Brush.linearGradient(
                        colors = listOf(palette.specular, palette.main, palette.shadow),
                        start = Offset(leftX - 4f * unit, center.y - 38f * unit),
                        end = Offset(leftX + 6f * unit, center.y - 22f * unit)
                    )
                )
                if (showInner) {
                    val inner = Path().apply {
                        moveTo(leftX - 3.6f * unit, center.y - 22.5f * unit)
                        lineTo(leftX - 1f * unit, center.y - 22f * unit - earH * 0.72f)
                        lineTo(leftX + 4.2f * unit, center.y - 25f * unit)
                        close()
                    }
                    drawPath(inner, color = palette.earInner)
                }
            }
            // Right pointed 3D ear
            rotate(degrees = 7f + sadDroop, pivot = Offset(rightX, center.y - 25f * unit)) {
                val p = Path().apply {
                    moveTo(rightX + 6.5f * unit, center.y - 21f * unit)
                    lineTo(rightX + 1.5f * unit, center.y - 23f * unit - earH)
                    lineTo(rightX - 7.5f * unit, center.y - 25f * unit)
                    close()
                }
                drawPath(
                    p,
                    brush = Brush.linearGradient(
                        colors = listOf(palette.specular, palette.main, palette.shadow),
                        start = Offset(rightX - 6f * unit, center.y - 38f * unit),
                        end = Offset(rightX + 4f * unit, center.y - 22f * unit)
                    )
                )
                if (showInner) {
                    val inner = Path().apply {
                        moveTo(rightX + 3.6f * unit, center.y - 22.5f * unit)
                        lineTo(rightX + 1f * unit, center.y - 22f * unit - earH * 0.72f)
                        lineTo(rightX - 4.2f * unit, center.y - 25f * unit)
                        close()
                    }
                    drawPath(inner, color = palette.earInner)
                }
            }
        }

        MascotAnimal.RABBIT -> {
            // Tall chubby 3D plush bunny ears
            rotate(degrees = -9f - sadDroop, pivot = Offset(leftX + 2f * unit, center.y - 26f * unit)) {
                draw3DSphere(
                    center = Offset(leftX + 1f * unit, center.y - 38f * unit),
                    radiusX = 6.2f * unit,
                    radiusY = 14.5f * unit,
                    light = palette.specular,
                    main = palette.main,
                    shadow = palette.shadow
                )
                if (showInner) {
                    drawOval(
                        color = palette.earInner,
                        topLeft = Offset(leftX - 2f * unit, center.y - 47f * unit),
                        size = Size(6f * unit, 19f * unit)
                    )
                }
            }
            rotate(degrees = 9f + sadDroop, pivot = Offset(rightX - 2f * unit, center.y - 26f * unit)) {
                draw3DSphere(
                    center = Offset(rightX - 1f * unit, center.y - 38f * unit),
                    radiusX = 6.2f * unit,
                    radiusY = 14.5f * unit,
                    light = palette.specular,
                    main = palette.main,
                    shadow = palette.shadow
                )
                if (showInner) {
                    drawOval(
                        color = palette.earInner,
                        topLeft = Offset(rightX - 4f * unit, center.y - 47f * unit),
                        size = Size(6f * unit, 19f * unit)
                    )
                }
            }
        }

        MascotAnimal.MONKEY -> {
            val earY = center.y - 14f * unit
            draw3DSphere(
                center = Offset(leftX - 11f * unit, earY),
                radiusX = 8.5f * unit,
                radiusY = 8.5f * unit,
                light = palette.specular,
                main = palette.main,
                shadow = palette.shadow
            )
            draw3DSphere(
                center = Offset(rightX + 11f * unit, earY),
                radiusX = 8.5f * unit,
                radiusY = 8.5f * unit,
                light = palette.specular,
                main = palette.main,
                shadow = palette.shadow
            )
            if (showInner) {
                drawCircle(color = palette.earInner, radius = 4.8f * unit, center = Offset(leftX - 11f * unit, earY))
                drawCircle(color = palette.earInner, radius = 4.8f * unit, center = Offset(rightX + 11f * unit, earY))
            }
        }

        MascotAnimal.BEAR, MascotAnimal.PANDA -> {
            val earMain = if (animal == MascotAnimal.PANDA) DeepPlum else palette.main
            val earLight = if (animal == MascotAnimal.PANDA) Color(0xFF56426B) else palette.specular
            val earDark = if (animal == MascotAnimal.PANDA) Color(0xFF1D132B) else palette.shadow
            draw3DSphere(
                center = Offset(leftX - 2f * unit, center.y - 28f * unit),
                radiusX = 8.8f * unit,
                radiusY = 8.8f * unit,
                light = earLight,
                main = earMain,
                shadow = earDark
            )
            draw3DSphere(
                center = Offset(rightX + 2f * unit, center.y - 28f * unit),
                radiusX = 8.8f * unit,
                radiusY = 8.8f * unit,
                light = earLight,
                main = earMain,
                shadow = earDark
            )
            if (showInner && animal == MascotAnimal.BEAR) {
                drawCircle(color = palette.earInner, radius = 4.5f * unit, center = Offset(leftX - 2f * unit, center.y - 28f * unit))
                drawCircle(color = palette.earInner, radius = 4.5f * unit, center = Offset(rightX + 2f * unit, center.y - 28f * unit))
            }
        }
    }
}

private fun DrawScope.drawChubbyTail(
    animal: MascotAnimal,
    palette: ChubbyPlushPalette,
    center: Offset,
    unit: Float,
    sinY: Float,
    tailWag: Float,
    isBackView: Boolean
) {
    val tailBaseX = if (isBackView) center.x - sinY * 14f * unit else center.x + 17f * unit - sinY * 10f * unit
    val tailBaseY = center.y + 24f * unit

    rotate(degrees = tailWag, pivot = Offset(tailBaseX, tailBaseY)) {
        when (animal) {
            MascotAnimal.FOX -> {
                val tailPath = Path().apply {
                    moveTo(tailBaseX - 3f * unit, tailBaseY)
                    cubicTo(
                        tailBaseX + 18f * unit, tailBaseY + 3f * unit,
                        tailBaseX + 27f * unit, tailBaseY - 14f * unit,
                        tailBaseX + 19f * unit, tailBaseY - 22f * unit
                    )
                    cubicTo(
                        tailBaseX + 11f * unit, tailBaseY - 25f * unit,
                        tailBaseX + 4f * unit, tailBaseY - 11f * unit,
                        tailBaseX, tailBaseY - 2f * unit
                    )
                    close()
                }
                drawPath(
                    tailPath,
                    brush = Brush.radialGradient(
                        colors = listOf(palette.specular, palette.main, palette.shadow),
                        center = Offset(tailBaseX + 10f * unit, tailBaseY - 10f * unit),
                        radius = 24f * unit
                    )
                )
                draw3DSphere(
                    center = Offset(tailBaseX + 18.5f * unit, tailBaseY - 18.5f * unit),
                    radiusX = 6.2f * unit,
                    radiusY = 6.2f * unit,
                    light = palette.cheekLight,
                    main = palette.cheekLight,
                    shadow = palette.cheekShadow
                )
            }

            MascotAnimal.SQUIRREL -> {
                val bigTail = Path().apply {
                    moveTo(tailBaseX - 2f * unit, tailBaseY)
                    cubicTo(
                        tailBaseX + 24f * unit, tailBaseY + 2f * unit,
                        tailBaseX + 30f * unit, tailBaseY - 28f * unit,
                        tailBaseX + 14f * unit, tailBaseY - 32f * unit
                    )
                    cubicTo(
                        tailBaseX + 3f * unit, tailBaseY - 33f * unit,
                        tailBaseX + 5f * unit, tailBaseY - 15f * unit,
                        tailBaseX, tailBaseY - 4f * unit
                    )
                    close()
                }
                drawPath(bigTail, color = palette.main)
                draw3DSphere(
                    center = Offset(tailBaseX + 15f * unit, tailBaseY - 21f * unit),
                    radiusX = 7.5f * unit,
                    radiusY = 7.5f * unit,
                    light = palette.specular,
                    main = palette.specular,
                    shadow = palette.main
                )
            }

            MascotAnimal.MONKEY -> {
                val curlyTail = Path().apply {
                    moveTo(tailBaseX, tailBaseY)
                    cubicTo(
                        tailBaseX + 16f * unit, tailBaseY + 4f * unit,
                        tailBaseX + 23f * unit, tailBaseY - 16f * unit,
                        tailBaseX + 14f * unit, tailBaseY - 20f * unit
                    )
                }
                drawPath(curlyTail, color = palette.shadow, style = Stroke(4.2f * unit, cap = StrokeCap.Round))
            }

            MascotAnimal.BEAR, MascotAnimal.PANDA, MascotAnimal.RABBIT -> {
                val light = if (animal == MascotAnimal.RABBIT) Color.White else palette.specular
                val main = if (animal == MascotAnimal.PANDA) DeepPlum else palette.main
                draw3DSphere(
                    center = Offset(if (isBackView) tailBaseX else tailBaseX + 5f * unit, tailBaseY - 2f * unit),
                    radiusX = if (animal == MascotAnimal.RABBIT) 8f * unit else 6.6f * unit,
                    radiusY = if (animal == MascotAnimal.RABBIT) 8f * unit else 6.6f * unit,
                    light = light,
                    main = main,
                    shadow = palette.deepShadow
                )
            }
        }
    }
}

private fun DrawScope.drawChubby3DFace(
    animal: MascotAnimal,
    palette: ChubbyPlushPalette,
    center: Offset,
    unit: Float,
    faceShiftX: Float,
    faceScaleX: Float,
    faceAlpha: Float,
    mood: LumiMood,
    isBlinking: Boolean,
    chewPhase: Float,
    breathPhase: BreathVisualPhase,
    breathFlowPhase: Float,
    stretchPose: StretchVisualPose,
    eyeGazeX: Float
) {
    val fx = center.x + faceShiftX
    val cheekPuff = when (breathPhase) {
        BreathVisualPhase.INHALE, BreathVisualPhase.HOLD -> 1.12f
        else -> 1.0f
    }

    // Panda dark plush eye patches
    if (animal == MascotAnimal.PANDA) {
        drawOval(
            color = DeepPlum.copy(alpha = 0.94f * faceAlpha),
            topLeft = Offset(fx - 17.5f * unit * faceScaleX, center.y - 21f * unit),
            size = Size(12.2f * unit * faceScaleX, 13.5f * unit)
        )
        drawOval(
            color = DeepPlum.copy(alpha = 0.94f * faceAlpha),
            topLeft = Offset(fx + 5.3f * unit * faceScaleX, center.y - 21f * unit),
            size = Size(12.2f * unit * faceScaleX, 13.5f * unit)
        )
    }

    // SIGNATURE HUGE PUFFY 3D CHEEK SPHERES (exactly like user's Mor Tilki screenshot!)
    val cheekRadiusX = (if (animal == MascotAnimal.SQUIRREL) 10.6f else 9.6f) * unit * faceScaleX * cheekPuff
    val cheekRadiusY = 8.4f * unit * cheekPuff
    rotate(degrees = -16f, pivot = Offset(fx - 21f * unit * faceScaleX, center.y - 3.5f * unit)) {
        draw3DSphere(
            center = Offset(fx - 21f * unit * faceScaleX, center.y - 3.5f * unit),
            radiusX = cheekRadiusX,
            radiusY = cheekRadiusY,
            light = palette.cheekLight,
            main = palette.cheekLight,
            shadow = palette.cheekShadow,
            alpha = faceAlpha
        )
    }
    rotate(degrees = 16f, pivot = Offset(fx + 21f * unit * faceScaleX, center.y - 3.5f * unit)) {
        draw3DSphere(
            center = Offset(fx + 21f * unit * faceScaleX, center.y - 3.5f * unit),
            radiusX = cheekRadiusX,
            radiusY = cheekRadiusY,
            light = palette.cheekLight,
            main = palette.cheekLight,
            shadow = palette.cheekShadow,
            alpha = faceAlpha
        )
    }

    // Soft pastel blush tint over cheeks when happy/eating/celebrating
    if (mood == LumiMood.HAPPY || mood == LumiMood.CELEBRATE || mood == LumiMood.EATING) {
        drawOval(
            color = BlushPink.copy(alpha = 0.55f * faceAlpha),
            topLeft = Offset(fx - 24f * unit * faceScaleX, center.y - 6f * unit),
            size = Size(8.5f * unit * faceScaleX, 5f * unit)
        )
        drawOval(
            color = BlushPink.copy(alpha = 0.55f * faceAlpha),
            topLeft = Offset(fx + 15.5f * unit * faceScaleX, center.y - 6f * unit),
            size = Size(8.5f * unit * faceScaleX, 5f * unit)
        )
    }

    // BIG GLOSSY KAWAII MARBLE EYES
    val leftEye = Offset(fx - 10.8f * unit * faceScaleX, center.y - 14.5f * unit)
    val rightEye = Offset(fx + 10.8f * unit * faceScaleX, center.y - 14.5f * unit)
    val peacefulClosed = breathPhase == BreathVisualPhase.INHALE ||
        breathPhase == BreathVisualPhase.HOLD ||
        stretchPose == StretchVisualPose.NECK_LEFT ||
        stretchPose == StretchVisualPose.NECK_RIGHT

    when {
        peacefulClosed || mood == LumiMood.GENTLE -> {
            val arcColor = if (animal == MascotAnimal.PANDA) Color.White else Color(0xFF1A1228)
            drawPlushEyeArc(leftEye, unit, arcColor.copy(alpha = faceAlpha), smiling = false)
            drawPlushEyeArc(rightEye, unit, arcColor.copy(alpha = faceAlpha), smiling = false)
        }
        isBlinking || mood == LumiMood.EATING || mood == LumiMood.HAPPY -> {
            val arcColor = if (animal == MascotAnimal.PANDA) Color.White else Color(0xFF1A1228)
            drawPlushEyeArc(leftEye, unit, arcColor.copy(alpha = faceAlpha), smiling = true)
            drawPlushEyeArc(rightEye, unit, arcColor.copy(alpha = faceAlpha), smiling = true)
        }
        mood == LumiMood.SAD -> {
            drawKawaiiMarbleEye(leftEye, unit, eyeGazeX, faceAlpha)
            drawKawaiiMarbleEye(rightEye, unit, eyeGazeX, faceAlpha)
            drawCircle(
                color = MascotTearDrop.copy(alpha = faceAlpha),
                radius = 2.5f * unit,
                center = Offset(leftEye.x - 2.6f * unit, leftEye.y + 6.2f * unit)
            )
        }
        mood == LumiMood.ANGRY -> {
            drawKawaiiMarbleEye(leftEye, unit, eyeGazeX, faceAlpha)
            drawKawaiiMarbleEye(rightEye, unit, eyeGazeX, faceAlpha)
            val browColor = if (animal == MascotAnimal.PANDA) Color.White else Color(0xFF1A1228)
            drawLine(
                color = browColor.copy(alpha = faceAlpha),
                start = Offset(leftEye.x - 4.5f * unit, leftEye.y - 6.8f * unit),
                end = Offset(leftEye.x + 4.5f * unit, leftEye.y - 3.6f * unit),
                strokeWidth = 2.4f * unit,
                cap = StrokeCap.Round
            )
            drawLine(
                color = browColor.copy(alpha = faceAlpha),
                start = Offset(rightEye.x + 4.5f * unit, rightEye.y - 6.8f * unit),
                end = Offset(rightEye.x - 4.5f * unit, rightEye.y - 3.6f * unit),
                strokeWidth = 2.4f * unit,
                cap = StrokeCap.Round
            )
        }
        mood == LumiMood.CELEBRATE -> {
            drawStarMarbleEye(leftEye, unit, faceAlpha)
            drawStarMarbleEye(rightEye, unit, faceAlpha)
        }
        else -> {
            drawKawaiiMarbleEye(leftEye, unit, eyeGazeX, faceAlpha)
            drawKawaiiMarbleEye(rightEye, unit, eyeGazeX, faceAlpha)
        }
    }

    // SIGNATURE PROTRUDING 3D WHITE SNOUT BALL + GLOSSY BUTTON NOSE (just like screenshot!)
    val snoutCenter = Offset(fx, center.y - 5.5f * unit)
    draw3DSphere(
        center = snoutCenter,
        radiusX = 7.2f * unit * faceScaleX,
        radiusY = 6.8f * unit,
        light = palette.snoutLight,
        main = palette.snoutLight,
        shadow = palette.snoutShadow,
        alpha = faceAlpha
    )
    draw3DSphere(
        center = Offset(fx, center.y - 7.0f * unit),
        radiusX = 4.2f * unit * faceScaleX,
        radiusY = 3.9f * unit,
        light = Color(0xFF3E3552),
        main = palette.noseColor,
        shadow = Color(0xFF0A0712),
        alpha = faceAlpha
    )
    // Bright glossy nose highlight dot
    drawCircle(
        color = Color.White.copy(alpha = 0.82f * faceAlpha),
        radius = 1.25f * unit,
        center = Offset(fx + 1.1f * unit * faceScaleX, center.y - 8.2f * unit)
    )

    // EXPRESSIVE MOUTH + BREATHING VISUAL EFFECTS!
    when {
        breathPhase == BreathVisualPhase.EXHALE -> {
            // Cute round 'o' exhale mouth blowing soothing pastel breath puffs outward!
            drawCircle(
                color = BlushPink.copy(alpha = 0.9f * faceAlpha),
                radius = 2.4f * unit,
                center = Offset(fx, center.y + 0.2f * unit)
            )
            // Floating outward exhale breath puffs/wisps
            for (i in 0 until 3) {
                val p = (breathFlowPhase + i * 0.33f) % 1f
                val dist = (4f + p * 20f) * unit
                val spreadX = (i - 1) * 7f * unit * p
                val puffAlpha = (1f - p) * 0.65f * faceAlpha
                drawCircle(
                    color = MintSoft.copy(alpha = puffAlpha),
                    radius = (2.2f + p * 3.8f) * unit,
                    center = Offset(fx + spreadX, center.y + 1f * unit + dist)
                )
            }
        }
        breathPhase == BreathVisualPhase.INHALE -> {
            // Soft inward breathing streams pulling gently toward the nose!
            for (i in 0 until 3) {
                val p = (breathFlowPhase + i * 0.33f) % 1f
                val inv = 1f - p
                val dist = (4f + inv * 20f) * unit
                val spreadX = (i - 1) * 10f * unit * inv
                val streamAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.7f * faceAlpha
                drawCircle(
                    color = DeepLavender.copy(alpha = streamAlpha),
                    radius = (1.8f + inv * 2.2f) * unit,
                    center = Offset(fx + spreadX, center.y - 6f * unit + dist * 0.55f)
                )
            }
        }
        mood == LumiMood.EATING -> {
            val openH = (2.8f + chewPhase * 3.2f) * unit
            drawOval(
                color = BlushPink.copy(alpha = faceAlpha),
                topLeft = Offset(fx - 3.6f * unit * faceScaleX, center.y - 1.2f * unit),
                size = Size(7.2f * unit * faceScaleX, openH)
            )
            drawRoundRect(
                color = MintAccent.copy(alpha = faceAlpha),
                topLeft = Offset(fx - 9f * unit * faceScaleX, center.y + 0.5f * unit - chewPhase * 1.4f * unit),
                size = Size(10f * unit * faceScaleX, 3.4f * unit),
                cornerRadius = CornerRadius(1.7f * unit, 1.7f * unit)
            )
        }
        mood == LumiMood.SAD || mood == LumiMood.ANGRY -> {
            val frown = Path().apply {
                moveTo(fx - 3.6f * unit * faceScaleX, center.y + 1.5f * unit)
                quadraticTo(fx, center.y - 1.5f * unit, fx + 3.6f * unit * faceScaleX, center.y + 1.5f * unit)
            }
            drawPath(frown, color = DeepPlum.copy(alpha = faceAlpha), style = Stroke(1.8f * unit, cap = StrokeCap.Round))
        }
        mood == LumiMood.HAPPY || mood == LumiMood.CELEBRATE -> {
            val smile = Path().apply {
                moveTo(fx - 4.4f * unit * faceScaleX, center.y - 0.8f * unit)
                quadraticTo(fx, center.y + 3.6f * unit, fx + 4.4f * unit * faceScaleX, center.y - 0.8f * unit)
            }
            drawPath(smile, color = DeepPlum.copy(alpha = faceAlpha), style = Stroke(1.9f * unit, cap = StrokeCap.Round))
        }
        else -> {
            // Subtle kawaii little smile tucked right under the snout ball
            val smile = Path().apply {
                moveTo(fx - 3.2f * unit * faceScaleX, center.y - 0.8f * unit)
                quadraticTo(fx, center.y + 1.8f * unit, fx + 3.2f * unit * faceScaleX, center.y - 0.8f * unit)
            }
            drawPath(smile, color = DeepPlum.copy(alpha = 0.72f * faceAlpha), style = Stroke(1.6f * unit, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawKawaiiMarbleEye(
    center: Offset,
    unit: Float,
    gazeX: Float,
    alpha: Float
) {
    val gx = gazeX * 1.6f * unit
    draw3DSphere(
        center = Offset(center.x + gx, center.y),
        radiusX = 4.6f * unit,
        radiusY = 4.6f * unit,
        light = Color(0xFF3E3554),
        main = Color(0xFF140F20),
        shadow = Color(0xFF07050C),
        alpha = alpha
    )
    // Crisp kawaii upper-right white specular marble highlight (exact match to screenshot!)
    drawCircle(
        color = Color.White.copy(alpha = 0.95f * alpha),
        radius = 1.65f * unit,
        center = Offset(center.x + gx + 1.45f * unit, center.y - 1.55f * unit)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.55f * alpha),
        radius = 0.75f * unit,
        center = Offset(center.x + gx - 1.4f * unit, center.y + 1.5f * unit)
    )
}

private fun DrawScope.drawPlushEyeArc(
    center: Offset,
    unit: Float,
    color: Color,
    smiling: Boolean
) {
    val arc = Path().apply {
        if (smiling) {
            moveTo(center.x - 4.2f * unit, center.y + 0.8f * unit)
            quadraticTo(center.x, center.y - 4.4f * unit, center.x + 4.2f * unit, center.y + 0.8f * unit)
        } else {
            moveTo(center.x - 4.0f * unit, center.y - 0.5f * unit)
            quadraticTo(center.x, center.y + 3.6f * unit, center.x + 4.0f * unit, center.y - 0.5f * unit)
        }
    }
    drawPath(arc, color = color, style = Stroke(width = 2.4f * unit, cap = StrokeCap.Round))
}

private fun DrawScope.drawStarMarbleEye(center: Offset, unit: Float, alpha: Float) {
    drawCircle(color = Color(0xFF140F20).copy(alpha = alpha), radius = 4.6f * unit, center = center)
    drawCircle(color = WarmGold.copy(alpha = alpha), radius = 2.2f * unit, center = center)
    drawCircle(
        color = Color.White.copy(alpha = alpha),
        radius = 1.15f * unit,
        center = Offset(center.x + 1.4f * unit, center.y - 1.4f * unit)
    )
}
