package com.mashaface.game

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * Transparent overlay view for drawing makeup on top of Masha's face.
 * Handles touch events and renders makeup strokes with different tool effects.
 */
class MakeupCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Drawing state
    private var makeupBitmap: Bitmap? = null
    private var makeupCanvas: Canvas? = null
    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)

    // Stroke history for undo
    private data class Stroke(
        val tool: MakeupTool,
        val color: Int,
        val points: MutableList<PointF> = mutableListOf()
    )

    private val strokes = mutableListOf<Stroke>()
    private var currentStroke: Stroke? = null

    // Current tool settings
    var currentTool: MakeupTool = MakeupTool.LIPSTICK
    var currentColor: Int = Color.parseColor("#FF0000")

    // Sound manager reference
    var soundManager: SoundManager? = null

    // Stroke completion callback for stage tracking
    var onStrokeCompleted: ((MakeupTool) -> Unit)? = null

    // Sticker cycling
    private var stickerIndex = 0
    private val stickerTypes = listOf("star", "heart", "flower")

    // Density for dp conversion
    private val density = context.resources.displayMetrics.density

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            makeupBitmap?.recycle()
            makeupBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            makeupCanvas = Canvas(makeupBitmap!!)
            redrawAll()
        }
    }

    override fun onDraw(canvas: Canvas) {
        makeupBitmap?.let { canvas.drawBitmap(it, 0f, 0f, bitmapPaint) }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                if (currentTool == MakeupTool.STICKERS) {
                    // Stickers: just place on tap
                    val stroke = Stroke(currentTool, currentColor, mutableListOf(PointF(x, y)))
                    strokes.add(stroke)
                    drawSticker(x, y, currentColor)
                    soundManager?.playForTool(currentTool)
                    onStrokeCompleted?.invoke(currentTool)
                    invalidate()
                } else {
                    currentStroke = Stroke(currentTool, currentColor).also {
                        it.points.add(PointF(x, y))
                    }
                    applyPoint(x, y)
                    soundManager?.playForTool(currentTool)
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                currentStroke?.let { stroke ->
                    stroke.points.add(PointF(x, y))
                    applyPoint(x, y)
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                currentStroke?.let { stroke ->
                    strokes.add(stroke)
                    onStrokeCompleted?.invoke(stroke.tool)
                    currentStroke = null
                }
                soundManager?.stopPlaying()
                if (currentTool == MakeupTool.STICKERS) {
                    stickerIndex = (stickerIndex + 1) % stickerTypes.size
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun applyPoint(x: Float, y: Float) {
        val canvas = makeupCanvas ?: return

        when (currentTool) {
            MakeupTool.ERASER -> {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                }
                canvas.drawCircle(x, y, currentTool.brushSize * density, paint)
            }
            MakeupTool.STICKERS -> {
                // Handled in ACTION_DOWN
            }
            MakeupTool.BLUSH -> {
                // Blush: soft radial gradient stamp
                val radius = currentTool.brushSize * density
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        x, y, radius,
                        Color.argb(currentTool.brushAlpha, Color.red(currentColor), Color.green(currentColor), Color.blue(currentColor)),
                        Color.argb(0, Color.red(currentColor), Color.green(currentColor), Color.blue(currentColor)),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(x, y, radius, paint)
            }
            MakeupTool.EYESHADOW -> {
                // Eyeshadow: medium soft gradient
                val radius = currentTool.brushSize * density
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        x, y, radius,
                        Color.argb(currentTool.brushAlpha, Color.red(currentColor), Color.green(currentColor), Color.blue(currentColor)),
                        Color.argb(0, Color.red(currentColor), Color.green(currentColor), Color.blue(currentColor)),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(x, y, radius, paint)
            }
            MakeupTool.LIPSTICK -> {
                // Lipstick: thick semi-transparent strokes
                val radius = currentTool.brushSize * density
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(
                        currentTool.brushAlpha,
                        Color.red(currentColor),
                        Color.green(currentColor),
                        Color.blue(currentColor)
                    )
                    maskFilter = BlurMaskFilter(currentTool.blurRadius * density, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawCircle(x, y, radius, paint)
            }
            MakeupTool.EYELINER -> {
                // Eyeliner: thin precise line
                val radius = currentTool.brushSize * density
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(
                        currentTool.brushAlpha,
                        Color.red(currentColor),
                        Color.green(currentColor),
                        Color.blue(currentColor)
                    )
                }
                canvas.drawCircle(x, y, radius, paint)
            }
        }
    }

    private fun drawSticker(x: Float, y: Float, color: Int) {
        val canvas = makeupCanvas ?: return
        val size = currentTool.brushSize * density
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }

        when (stickerTypes[stickerIndex]) {
            "star" -> drawStar(canvas, x, y, size, paint)
            "heart" -> drawHeart(canvas, x, y, size, paint)
            "flower" -> drawFlower(canvas, x, y, size, paint)
        }
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, size: Float, paint: Paint) {
        val path = Path()
        val outerR = size
        val innerR = size * 0.4f
        val points = 5
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 360.0 / (points * 2)) - 90)
            val px = cx + (r * Math.cos(angle)).toFloat()
            val py = cy + (r * Math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, paint)

        // Add sparkle outline
        val outlinePaint = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f * density
            color = Color.WHITE
            alpha = 180
        }
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawHeart(canvas: Canvas, cx: Float, cy: Float, size: Float, paint: Paint) {
        val path = Path()
        val w = size
        val h = size * 1.1f
        path.moveTo(cx, cy + h * 0.4f) // bottom point
        path.cubicTo(cx - w * 1.2f, cy - h * 0.2f, cx - w * 0.4f, cy - h * 0.9f, cx, cy - h * 0.3f)
        path.cubicTo(cx + w * 0.4f, cy - h * 0.9f, cx + w * 1.2f, cy - h * 0.2f, cx, cy + h * 0.4f)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawFlower(canvas: Canvas, cx: Float, cy: Float, size: Float, paint: Paint) {
        val petalR = size * 0.45f
        val petalDist = size * 0.35f
        val petalCount = 6

        for (i in 0 until petalCount) {
            val angle = Math.toRadians(i * 360.0 / petalCount)
            val px = cx + (petalDist * Math.cos(angle)).toFloat()
            val py = cy + (petalDist * Math.sin(angle)).toFloat()
            canvas.drawCircle(px, py, petalR, paint)
        }

        // Center circle in gold/yellow
        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, size * 0.22f, centerPaint)
    }

    fun undo() {
        if (strokes.isNotEmpty()) {
            strokes.removeAt(strokes.lastIndex)
            redrawAll()
        }
    }

    fun reset() {
        strokes.clear()
        makeupBitmap?.eraseColor(Color.TRANSPARENT)
        invalidate()
    }

    private fun redrawAll() {
        makeupBitmap?.eraseColor(Color.TRANSPARENT)
        val canvas = makeupCanvas ?: return

        for (stroke in strokes) {
            when (stroke.tool) {
                MakeupTool.STICKERS -> {
                    if (stroke.points.isNotEmpty()) {
                        val p = stroke.points[0]
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = stroke.color
                            style = Paint.Style.FILL
                        }
                        // Redraw sticker - we cycle through types based on stroke index
                        val idx = strokes.indexOf(stroke) % stickerTypes.size
                        val size = stroke.tool.brushSize * density
                        when (stickerTypes[idx]) {
                            "star" -> drawStar(canvas, p.x, p.y, size, paint)
                            "heart" -> drawHeart(canvas, p.x, p.y, size, paint)
                            "flower" -> drawFlower(canvas, p.x, p.y, size, paint)
                        }
                    }
                }
                MakeupTool.ERASER -> {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                    }
                    for (point in stroke.points) {
                        canvas.drawCircle(point.x, point.y, stroke.tool.brushSize * density, paint)
                    }
                }
                MakeupTool.BLUSH, MakeupTool.EYESHADOW -> {
                    for (point in stroke.points) {
                        val radius = stroke.tool.brushSize * density
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            shader = RadialGradient(
                                point.x, point.y, radius,
                                Color.argb(stroke.tool.brushAlpha, Color.red(stroke.color), Color.green(stroke.color), Color.blue(stroke.color)),
                                Color.argb(0, Color.red(stroke.color), Color.green(stroke.color), Color.blue(stroke.color)),
                                Shader.TileMode.CLAMP
                            )
                        }
                        canvas.drawCircle(point.x, point.y, radius, paint)
                    }
                }
                MakeupTool.LIPSTICK -> {
                    for (point in stroke.points) {
                        val radius = stroke.tool.brushSize * density
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(
                                stroke.tool.brushAlpha,
                                Color.red(stroke.color),
                                Color.green(stroke.color),
                                Color.blue(stroke.color)
                            )
                            maskFilter = BlurMaskFilter(stroke.tool.blurRadius * density, BlurMaskFilter.Blur.NORMAL)
                        }
                        canvas.drawCircle(point.x, point.y, radius, paint)
                    }
                }
                MakeupTool.EYELINER -> {
                    for (point in stroke.points) {
                        val radius = stroke.tool.brushSize * density
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(
                                stroke.tool.brushAlpha,
                                Color.red(stroke.color),
                                Color.green(stroke.color),
                                Color.blue(stroke.color)
                            )
                        }
                        canvas.drawCircle(point.x, point.y, radius, paint)
                    }
                }
            }
        }
        invalidate()
    }
}
