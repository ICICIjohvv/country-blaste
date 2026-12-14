package com.example.ui.components

import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.CountryCatalog
import com.example.data.CountryInfo
import com.example.data.FlagBase
import com.example.data.FlagShape
import com.example.game.CellInfo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private object FlagCellBitmapCache {
    private val cache = LruCache<Long, ImageBitmap>(180)
    private val drawScope = CanvasDrawScope()
    private val reusablePath = Path()

    fun getOrCreate(cell: CellInfo, sizePx: Int): ImageBitmap? {
        if (sizePx !in 8..256) return null
        val key = buildKey(cell, sizePx)
        cache.get(key)?.let { return it }

        return try {
            val bmp = ImageBitmap(sizePx, sizePx, ImageBitmapConfig.Argb8888)
            val canvas = ComposeCanvas(bmp)
            drawScope.draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(sizePx.toFloat(), sizePx.toFloat())
            ) {
                drawFlagCellUncached(0f, 0f, sizePx.toFloat(), cell, alpha = 1f, scratchPath = reusablePath)
            }
            cache.put(key, bmp)
            bmp
        } catch (_: Throwable) {
            null
        }
    }

    private fun buildKey(cell: CellInfo, sizePx: Int): Long {
        var k = (cell.countryIndex.toLong() and 0xFFL)
        k = (k shl 4) or (cell.colOffset.toLong() and 0xFL)
        k = (k shl 4) or (cell.rowOffset.toLong() and 0xFL)
        k = (k shl 4) or (cell.blockCols.toLong() and 0xFL)
        k = (k shl 4) or (cell.blockRows.toLong() and 0xFL)
        k = (k shl 10) or (sizePx.toLong() and 0x3FFL)
        return k
    }
}

fun DrawScope.drawFlag(
    country: CountryInfo,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    scratchPath: Path = Path()
) {
    val m = min(w, h)
    when (val b = country.base) {
        is FlagBase.Solid -> {
            drawRect(b.color, topLeft = Offset(x, y), size = Size(w, h))
        }
        is FlagBase.Horizontal -> {
            val ws = b.weights
            val tot = if (ws != null) {
                var sum = 0f
                for (v in ws) sum += v
                sum
            } else b.colors.size.toFloat()
            var acc = 0f
            for (i in b.colors.indices) {
                val fr = (ws?.get(i) ?: 1f) / tot
                drawRect(
                    color = b.colors[i],
                    topLeft = Offset(x, y + acc * h),
                    size = Size(w, fr * h + 0.8f)
                )
                acc += fr
            }
        }
        is FlagBase.Vertical -> {
            val ws = b.weights
            val tot = if (ws != null) {
                var sum = 0f
                for (v in ws) sum += v
                sum
            } else b.colors.size.toFloat()
            var acc = 0f
            for (i in b.colors.indices) {
                val fr = (ws?.get(i) ?: 1f) / tot
                drawRect(
                    color = b.colors[i],
                    topLeft = Offset(x + acc * w, y),
                    size = Size(fr * w + 0.8f, h)
                )
                acc += fr
            }
        }
    }

    for (s in country.shapes) {
        when (s) {
            is FlagShape.Rect -> {
                drawRect(
                    color = s.color,
                    topLeft = Offset(x + s.x * w, y + s.y * h),
                    size = Size(s.w * w, s.h * h)
                )
            }
            is FlagShape.Circle -> {
                drawCircle(
                    color = s.color,
                    radius = s.r * m,
                    center = Offset(x + s.cx * w, y + s.cy * h)
                )
            }
            is FlagShape.Ring -> {
                drawCircle(
                    color = s.color,
                    radius = s.r * m,
                    center = Offset(x + s.cx * w, y + s.cy * h),
                    style = Stroke(width = s.stroke * m)
                )
            }
            is FlagShape.HalfCircle -> {
                val rPx = s.r * m
                val cx = x + s.cx * w
                val cy = y + s.cy * h
                drawArc(
                    color = s.color,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - rPx, cy - rPx),
                    size = Size(rPx * 2f, rPx * 2f)
                )
            }
            is FlagShape.Star -> {
                fillStarPath(scratchPath, x + s.cx * w, y + s.cy * h, s.r * m, s.points)
                drawPath(scratchPath, color = s.color)
            }
            is FlagShape.Poly -> {
                scratchPath.reset()
                if (s.pts.size >= 2) {
                    scratchPath.moveTo(x + s.pts[0] * w, y + s.pts[1] * h)
                    var idx = 2
                    while (idx + 1 < s.pts.size) {
                        scratchPath.lineTo(x + s.pts[idx] * w, y + s.pts[idx + 1] * h)
                        idx += 2
                    }
                    scratchPath.close()
                }
                drawPath(scratchPath, color = s.color)
            }
            is FlagShape.Line -> {
                drawLine(
                    color = s.color,
                    start = Offset(x + s.x1 * w, y + s.y1 * h),
                    end = Offset(x + s.x2 * w, y + s.y2 * h),
                    strokeWidth = s.width * m
                )
            }
            is FlagShape.Union -> {
                drawUnion(x + s.x * w, y + s.y * h, s.w * w, s.h * h)
            }
        }
    }
}

private fun DrawScope.drawUnion(x: Float, y: Float, w: Float, h: Float) {
    val clip = Path().apply { addRect(Rect(x, y, x + w, y + h)) }
    clipPath(clip) {
        drawRect(Color(0xFF012169), topLeft = Offset(x, y), size = Size(w, h))
        drawLine(Color.White, Offset(x, y), Offset(x + w, y + h), strokeWidth = h * 0.22f)
        drawLine(Color.White, Offset(x, y + h), Offset(x + w, y), strokeWidth = h * 0.22f)
        drawLine(Color(0xFFC8102E), Offset(x, y), Offset(x + w, y + h), strokeWidth = h * 0.09f)
        drawLine(Color(0xFFC8102E), Offset(x, y + h), Offset(x + w, y), strokeWidth = h * 0.09f)
        drawRect(Color.White, topLeft = Offset(x, y + h * 0.5f - h * 0.17f), size = Size(w, h * 0.34f))
        drawRect(Color.White, topLeft = Offset(x + w * 0.5f - w * 0.085f, y), size = Size(w * 0.17f, h))
        drawRect(Color(0xFFC8102E), topLeft = Offset(x, y + h * 0.5f - h * 0.1f), size = Size(w, h * 0.2f))
        drawRect(Color(0xFFC8102E), topLeft = Offset(x + w * 0.5f - w * 0.05f, y), size = Size(w * 0.1f, h))
    }
}

private fun fillStarPath(path: Path, cx: Float, cy: Float, r: Float, points: Int) {
    path.reset()
    val innerFactor = if (points == 5) 0.4f else 0.55f
    for (i in 0 until points * 2) {
        val angle = -PI / 2.0 + i * PI / points
        val rr = if (i % 2 == 1) r * innerFactor else r
        val px = cx + (cos(angle) * rr).toFloat()
        val py = cy + (sin(angle) * rr).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
}

private val glossStops = arrayOf(
    0f to Color.White.copy(alpha = 0.30f),
    0.45f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.30f)
)

fun DrawScope.drawFlagCell(
    x: Float,
    y: Float,
    size: Float,
    cell: CellInfo,
    alpha: Float = 1f
) {
    val sizePx = size.roundToInt()
    if (sizePx in 8..256) {
        val bmp = FlagCellBitmapCache.getOrCreate(cell, sizePx)
        if (bmp != null) {
            if (abs(size - sizePx) < 1.25f) {
                drawImage(
                    image = bmp,
                    topLeft = Offset(x, y),
                    alpha = alpha
                )
            } else {
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                    dstSize = IntSize(sizePx, sizePx),
                    alpha = alpha
                )
            }
            return
        }
    }
    drawFlagCellUncached(x, y, size, cell, alpha)
}

private fun DrawScope.drawFlagCellUncached(
    x: Float,
    y: Float,
    size: Float,
    cell: CellInfo,
    alpha: Float = 1f,
    scratchPath: Path = Path()
) {
    val country = CountryCatalog.countries[cell.countryIndex]
    val pad = 1.2f
    val r = maxOf(4f, size * 0.14f)
    val clip = Path().apply {
        addRoundRect(
            RoundRect(
                left = x + pad,
                top = y + pad,
                right = x + size - pad,
                bottom = y + size - pad,
                cornerRadius = CornerRadius(r, r)
            )
        )
    }
    clipPath(clip) {
        drawFlag(
            country = country,
            x = x - cell.colOffset * size,
            y = y - cell.rowOffset * size,
            w = cell.blockCols * size,
            h = cell.blockRows * size,
            scratchPath = scratchPath
        )
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = glossStops,
                startY = y,
                endY = y + size
            ),
            topLeft = Offset(x, y),
            size = Size(size, size)
        )
        if (alpha < 1f) {
            drawRect(
                color = Color.Black.copy(alpha = (1f - alpha) * 0.5f),
                topLeft = Offset(x, y),
                size = Size(size, size)
            )
        }
    }
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.52f * alpha),
        topLeft = Offset(x + pad, y + pad),
        size = Size(size - pad * 2f, size - pad * 2f),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(width = 1.2f, cap = StrokeCap.Round)
    )
}

@Composable
fun CountryFlagCanvas(
    countryIndex: Int,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = 6f,
    isTileCell: Boolean = false
) {
    val country = CountryCatalog.countries.getOrNull(countryIndex) ?: return
    Canvas(modifier = modifier) {
        val r = cornerRadiusDp * density
        if (isTileCell) {
            drawFlagCell(
                x = 0f,
                y = 0f,
                size = min(size.width, size.height),
                cell = CellInfo(countryIndex, 0, 0, 1, 1, 0)
            )
        } else {
            val clip = Path().apply {
                addRoundRect(
                    RoundRect(
                        0f, 0f, size.width, size.height, CornerRadius(r, r)
                    )
                )
            }
            clipPath(clip) {
                drawFlag(country, 0f, 0f, size.width, size.height)
            }
            drawRoundRect(
                color = Color.White.copy(alpha = 0.3f),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 1f)
            )
        }
    }
}
