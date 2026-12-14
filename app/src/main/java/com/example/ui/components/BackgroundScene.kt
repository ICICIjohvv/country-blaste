package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import com.example.game.Mulberry32
import com.example.ui.theme.BackgroundScene
import com.example.ui.theme.LocalCountryBlastPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BgParticle(
    val xFrac: Float,
    val yFrac: Float,
    val sizeDp: Float,
    val speed: Float,
    val phase: Float,
    val colorIdx: Int,
    val kind: Int
)

@Composable
fun AnimatedGameBackground(
    scene: BackgroundScene,
    animationsEnabled: Boolean,
    pauseMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalCountryBlastPalette.current
    val context = LocalContext.current
    val isLowSpec = remember(context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.isLowRamDevice == true || Runtime.getRuntime().availableProcessors() <= 4
    }

    val animateActive = animationsEnabled && !pauseMotion
    val clockState: State<Float> = if (animateActive) {
        val transition = rememberInfiniteTransition(label = "bg_loop")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_clock"
        )
    } else {
        remember { mutableFloatStateOf(0.15f) }
    }

    val starCount = if (isLowSpec) 36 else 60
    val particleCount = if (isLowSpec) 14 else 22

    val stars = remember(starCount) {
        val r = Mulberry32(7919)
        List(starCount) {
            BgParticle(
                xFrac = r.nextFloat(),
                yFrac = r.nextFloat(),
                sizeDp = 0.8f + r.nextFloat() * 1.5f,
                speed = if (r.nextFloat() > 0.5f) 1f else -1f,
                phase = r.nextFloat() * 6.28f,
                colorIdx = if (r.nextFloat() < 0.08f) 1 else 0,
                kind = 0
            )
        }
    }

    val sceneParticles = remember(scene, particleCount) {
        val r = Mulberry32(scene.ordinal * 3137 + 19)
        List(particleCount) { idx ->
            BgParticle(
                xFrac = r.nextFloat(),
                yFrac = r.nextFloat(),
                sizeDp = 10f + r.nextFloat() * 16f,
                speed = 0.5f + r.nextFloat() * 0.9f,
                phase = r.nextFloat(),
                colorIdx = idx % 3,
                kind = idx % 2
            )
        }
    }

    val scratchPath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val sp1Brush = Brush.radialGradient(
                    colors = listOf(palette.sp1, Color.Transparent),
                    center = Offset(w * 0.5f, 0f),
                    radius = maxOf(w, h) * 0.72f
                )
                val sp2Brush = Brush.radialGradient(
                    colors = listOf(palette.sp2, Color.Transparent),
                    center = Offset(w, h),
                    radius = maxOf(w, h) * 0.68f
                )

                val moonCenter = Offset(w * 0.04f, h * 0.21f)
                val moonR = 29f * density
                val moonBrush = Brush.radialGradient(
                    colors = listOf(palette.moon1, palette.moon2),
                    center = Offset(moonCenter.x - moonR * 0.35f, moonCenter.y - moonR * 0.35f),
                    radius = moonR * 1.6f
                )

                val plCenter = Offset(w * 0.96f, h * 0.74f)
                val plR = 112f * density
                val planetBrush = Brush.radialGradient(
                    colors = listOf(palette.planet1, palette.planet2),
                    center = Offset(plCenter.x - plR * 0.35f, plCenter.y - plR * 0.35f),
                    radius = plR * 1.6f
                )

                val rayCol = Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.22f)
                val oceanRayBrush = Brush.verticalGradient(listOf(rayCol, Color.Transparent))
                val neonSunBrush = Brush.verticalGradient(listOf(Color(0xFFFFD60A), Color(0xFFFF2D95)))
                val sakuraSunBrush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFFFC2D6)),
                    center = Offset(w * 0.82f, h * 0.14f),
                    radius = 44f * density
                )

                onDrawBehind {
                    val clock = clockState.value
                    drawRect(brush = sp1Brush)
                    drawRect(brush = sp2Brush)

                    when (scene) {
                        BackgroundScene.SPACE -> drawSpaceScene(
                            stars = stars,
                            clock = clock,
                            starCol = palette.star,
                            moonCenter = moonCenter,
                            moonR = moonR,
                            moonBrush = moonBrush,
                            plCenter = plCenter,
                            plR = plR,
                            planetBrush = planetBrush,
                            animate = animateActive
                        )
                        BackgroundScene.CANDY -> drawCandyScene(sceneParticles, clock, palette.isDark, scratchPath)
                        BackgroundScene.OCEAN -> drawOceanScene(sceneParticles, clock, palette.isDark, oceanRayBrush, scratchPath)
                        BackgroundScene.NEON -> drawNeonScene(sceneParticles, clock, palette.isDark, neonSunBrush)
                        BackgroundScene.SAKURA -> drawSakuraScene(sceneParticles, clock, palette.isDark, sakuraSunBrush)
                        BackgroundScene.FOREST -> drawForestScene(sceneParticles, clock, palette.isDark)
                    }
                }
            }
    )
}

private fun DrawScope.drawSpaceScene(
    stars: List<BgParticle>,
    clock: Float,
    starCol: Color,
    moonCenter: Offset,
    moonR: Float,
    moonBrush: Brush,
    plCenter: Offset,
    plR: Float,
    planetBrush: Brush,
    animate: Boolean
) {
    val w = size.width
    val h = size.height
    for (s in stars) {
        val tw = 0.28f + 0.72f * (0.5f + 0.5f * sin(clock * 4f * PI.toFloat() * s.speed + s.phase))
        val cx = s.xFrac * w
        val cy = s.yFrac * h
        val rad = s.sizeDp * density
        drawCircle(starCol.copy(alpha = tw), radius = rad, center = Offset(cx, cy))
        if (s.colorIdx == 1) {
            drawCircle(starCol.copy(alpha = tw * 0.22f), radius = rad * 2.8f, center = Offset(cx, cy))
        }
    }

    drawCircle(brush = moonBrush, radius = moonR, center = moonCenter, alpha = 0.85f)
    drawCircle(brush = planetBrush, radius = plR, center = plCenter, alpha = 0.9f)
    rotate(-16f, pivot = plCenter) {
        drawOval(
            color = Color.White.copy(alpha = 0.25f),
            topLeft = Offset(plCenter.x - plR * 1.45f, plCenter.y - plR * 0.24f),
            size = Size(plR * 2.9f, plR * 0.48f),
            style = Stroke(width = 6f * density)
        )
    }

    if (animate) {
        val t = (clock * 1.5f) % 1f
        if (t < 0.14f) {
            val p = t / 0.14f
            val sx = -0.1f * w + p * 1.3f * w
            val sy = 0.10f * h + p * 0.45f * w
            val len = 90f * density
            drawLine(
                color = starCol.copy(alpha = (1f - p) * 0.85f),
                start = Offset(sx - len, sy - len * 0.44f),
                end = Offset(sx, sy),
                strokeWidth = 2f * density
            )
        }
    }
}

private val candyColorsDark = listOf(Color(0xFFFF6FB5), Color(0xFFFFE27A), Color(0xFF7AFFD1))
private val candyColorsLight = listOf(Color(0xFFFF4F9D), Color(0xFFFFB300), Color(0xFF26C28F))

private fun DrawScope.drawCandyScene(
    particles: List<BgParticle>,
    clock: Float,
    isDark: Boolean,
    scratchPath: Path
) {
    val w = size.width
    val h = size.height
    val colors = if (isDark) candyColorsDark else candyColorsLight

    for (p in particles) {
        val prog = (p.phase + clock * p.speed) % 1f
        val y = (1f - prog) * (h + 120f) - 60f
        val sway = sin(prog * PI.toFloat() * 4f + p.phase * 6f) * 18f * density
        val x = p.xFrac * w + sway
        val col = colors[p.colorIdx].copy(alpha = 0.45f)
        val r = p.sizeDp * density * 0.5f
        if (p.kind == 0) {
            drawHeart(scratchPath, Offset(x, y), r, col)
        } else {
            drawMiniStar(scratchPath, Offset(x, y), r, col)
        }
    }
}

private val oceanRayPositions = floatArrayOf(0.15f, 0.45f, 0.75f)

private fun DrawScope.drawOceanScene(
    particles: List<BgParticle>,
    clock: Float,
    isDark: Boolean,
    rayBrush: Brush,
    scratchPath: Path
) {
    val w = size.width
    val h = size.height
    for (i in oceanRayPositions.indices) {
        val xF = oceanRayPositions[i]
        val angle = sin(clock * PI.toFloat() * 2f + i) * 5f
        rotate(angle, pivot = Offset(w * xF, 0f)) {
            scratchPath.reset()
            scratchPath.moveTo(w * xF - 20f * density, 0f)
            scratchPath.lineTo(w * xF + 20f * density, 0f)
            scratchPath.lineTo(w * xF + 95f * density, h * 0.85f)
            scratchPath.lineTo(w * xF - 95f * density, h * 0.85f)
            scratchPath.close()
            drawPath(scratchPath, rayBrush)
        }
    }
    val bubbleCol = (if (isDark) Color(0xFFBFEAFF) else Color(0xFF2A8FC4)).copy(alpha = 0.35f)
    val stroke = Stroke(1.5f * density)
    for (p in particles) {
        val prog = (p.phase + clock * p.speed) % 1f
        val y = (1f - prog) * h
        val x = p.xFrac * w + sin(prog * 10f) * 10f * density
        val r = (4f + p.sizeDp * 0.35f) * density
        drawCircle(bubbleCol, radius = r, center = Offset(x, y), style = stroke)
    }
}

private fun DrawScope.drawNeonScene(
    particles: List<BgParticle>,
    clock: Float,
    isDark: Boolean,
    sunBrush: Brush
) {
    val w = size.width
    val h = size.height
    val sunCenter = Offset(w * 0.5f, h * 0.28f)
    val sunR = minOf(w, h) * 0.24f
    drawCircle(brush = sunBrush, radius = sunR, center = sunCenter, alpha = 0.85f)

    val horizon = h * 0.58f
    val lineCol = (if (isDark) Color(0xFF00E5FF) else Color(0xFF8A2BE2)).copy(alpha = 0.35f)
    val strokeW = 1.5f * density
    for (i in -6..6) {
        drawLine(
            color = lineCol,
            start = Offset(w * 0.5f + i * w * 0.08f, horizon),
            end = Offset(w * 0.5f + i * w * 0.36f, h),
            strokeWidth = strokeW
        )
    }
    for (j in 0..7) {
        val t = ((j / 8f) + clock * 2f) % 1f
        val y = horizon + (t * t) * (h - horizon)
        drawLine(
            color = Color(0xFFFF00AA).copy(alpha = 0.35f * t),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = strokeW
        )
    }
    val streakLimit = minOf(10, particles.size)
    for (idx in 0 until streakLimit) {
        val p = particles[idx]
        val prog = (p.phase + clock * p.speed * 2f) % 1f
        val y = prog * (h + 150f) - 100f
        val x = p.xFrac * w
        val col = if (p.colorIdx == 0) Color(0xFF00E5FF) else Color(0xFFFF2BD6)
        drawLine(
            color = col.copy(alpha = 0.55f),
            start = Offset(x, y - 65f * density),
            end = Offset(x, y),
            strokeWidth = 2f * density
        )
    }
}

private val sakuraDark = listOf(Color(0xFFFFB7D1), Color(0xFFFF8FB8), Color(0xFFFFD9E6))
private val sakuraLight = listOf(Color(0xFFFF7AA8), Color(0xFFFF5F96), Color(0xFFFFA3C2))

private fun DrawScope.drawSakuraScene(
    particles: List<BgParticle>,
    clock: Float,
    isDark: Boolean,
    sunBrush: Brush
) {
    val w = size.width
    val h = size.height
    drawCircle(
        brush = sunBrush,
        radius = 44f * density,
        center = Offset(w * 0.82f, h * 0.14f),
        alpha = 0.85f
    )
    val petalCols = if (isDark) sakuraDark else sakuraLight
    for (p in particles) {
        val prog = (p.phase + clock * p.speed) % 1f
        val y = prog * (h + 80f) - 40f
        val sway = sin(prog * PI.toFloat() * 4f + p.phase * 5f) * 22f * density
        val x = p.xFrac * w + sway
        val r = p.sizeDp * density * 0.45f
        rotate(prog * 360f, pivot = Offset(x, y)) {
            drawOval(
                color = petalCols[p.colorIdx].copy(alpha = 0.65f),
                topLeft = Offset(x - r * 0.6f, y - r),
                size = Size(r * 1.2f, r * 2f)
            )
        }
    }
}

private fun DrawScope.drawForestScene(particles: List<BgParticle>, clock: Float, isDark: Boolean) {
    val w = size.width
    val h = size.height
    val hill1 = if (isDark) Color(0xFF07331F) else Color(0xFF6FBF73)
    val hill2 = if (isDark) Color(0xFF0B4A2C) else Color(0xFF58A860)
    drawOval(hill1, topLeft = Offset(-w * 0.25f, h * 0.78f), size = Size(w * 0.95f, h * 0.34f))
    drawOval(hill2, topLeft = Offset(w * 0.30f, h * 0.82f), size = Size(w * 0.95f, h * 0.36f))

    val firefly = if (isDark) Color(0xFFE8FF6A) else Color(0xFFD4A000)
    for (p in particles) {
        val prog = (p.phase + clock * p.speed) % 1f
        val x = p.xFrac * w + cos(prog * 6.28f + p.phase) * 24f * density
        val y = p.yFrac * h + sin(prog * 6.28f) * 24f * density
        val alpha = 0.25f + 0.75f * (0.5f + 0.5f * sin(prog * 12.56f))
        drawCircle(firefly.copy(alpha = alpha * 0.4f), radius = 8f * density, center = Offset(x, y))
        drawCircle(firefly.copy(alpha = alpha), radius = 3f * density, center = Offset(x, y))
    }
}

private fun DrawScope.drawHeart(path: Path, center: Offset, r: Float, color: Color) {
    path.reset()
    path.moveTo(center.x, center.y + r * 0.85f)
    path.cubicTo(
        center.x - r * 1.4f, center.y - r * 0.1f,
        center.x - r * 0.8f, center.y - r * 1.1f,
        center.x, center.y - r * 0.3f
    )
    path.cubicTo(
        center.x + r * 0.8f, center.y - r * 1.1f,
        center.x + r * 1.4f, center.y - r * 0.1f,
        center.x, center.y + r * 0.85f
    )
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawMiniStar(path: Path, center: Offset, r: Float, color: Color) {
    path.reset()
    for (i in 0 until 10) {
        val a = -PI / 2.0 + i * PI / 5.0
        val rr = if (i % 2 == 1) r * 0.42f else r
        val px = center.x + (cos(a) * rr).toFloat()
        val py = center.y + (sin(a) * rr).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color)
}
