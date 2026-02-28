package com.mashaface.game

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

/**
 * Custom View that draws Masha's cartoon face with highly realistic graphics.
 * Features: gradient shading, specular highlights, soft shadows, detailed eyes,
 * realistic scarf folds, hair strands, and volumetric lighting effects.
 */
class MashaFaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Face skin paints with gradients
    private val skinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val skinHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18FFFFFF")
        style = Paint.Style.FILL
    }
    private val skinOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#30D4A574")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }

    // Scarf paints
    private val scarfPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val scarfDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val scarfHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#30FFFFFF")
        style = Paint.Style.FILL
    }
    private val scarfOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C03A6F")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        strokeCap = Paint.Cap.ROUND
    }
    private val scarfFoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#20000000")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        strokeCap = Paint.Cap.ROUND
    }
    private val scarfPatternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#15FFFFFF")
        style = Paint.Style.FILL
    }

    // Hair paints
    private val hairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val hairHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40C4873D")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
    }
    private val hairStrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#60704020")
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
        strokeCap = Paint.Cap.ROUND
    }

    // Eye paints
    private val irisRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B5E34")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val irisDetailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = 0.8f
    }
    private val eyeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val eyeHighlightSoftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#60FFFFFF")
        style = Paint.Style.FILL
    }
    private val eyelidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4A2810")
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }
    private val lashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E1505")
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
        strokeCap = Paint.Cap.ROUND
    }
    private val eyeOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#30000000")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    // Eyebrow paints
    private val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C2D0E")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
    }
    private val eyebrowFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6B3410")
        style = Paint.Style.FILL
    }

    // Nose paint
    private val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D4A574")
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
        strokeCap = Paint.Cap.ROUND
    }
    private val noseHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#20FFFFFF")
        style = Paint.Style.FILL
    }
    private val noseShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#15000000")
        style = Paint.Style.FILL
    }

    // Mouth paint
    private val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val mouthDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D44060")
        style = Paint.Style.FILL
    }
    private val mouthLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C03850")
        style = Paint.Style.STROKE
        strokeWidth = 1.8f
        strokeCap = Paint.Cap.ROUND
    }
    private val mouthHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40FFFFFF")
        style = Paint.Style.FILL
    }
    private val mouthOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#50B03050")
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
        strokeCap = Paint.Cap.ROUND
    }

    // Ear paint
    private val earShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#20000000")
        style = Paint.Style.FILL
    }
    private val earInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F0C8A0")
        style = Paint.Style.FILL
    }

    // Neck paint
    private val neckPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val neckShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18000000")
        style = Paint.Style.FILL
    }

    private var cachedBitmap: Bitmap? = null
    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val path = Path()
    private val path2 = Path()
    private val rectF = RectF()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            cachedBitmap?.recycle()
            cachedBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(cachedBitmap!!)
            drawFace(canvas, w.toFloat(), h.toFloat())
        }
    }

    override fun onDraw(canvas: Canvas) {
        cachedBitmap?.let { canvas.drawBitmap(it, 0f, 0f, bitmapPaint) }
    }

    private fun drawFace(canvas: Canvas, w: Float, h: Float) {
        val cx = w / 2f
        val cy = h * 0.42f
        val faceW = w * 0.38f
        val faceH = h * 0.30f

        val scale = faceW / 150f
        eyelidPaint.strokeWidth = 3f * scale
        lashPaint.strokeWidth = 2.2f * scale
        eyebrowPaint.strokeWidth = 4f * scale
        nosePaint.strokeWidth = 2.2f * scale
        mouthLinePaint.strokeWidth = 1.8f * scale
        mouthOutlinePaint.strokeWidth = 1.2f * scale
        scarfOutlinePaint.strokeWidth = 2.5f * scale
        scarfFoldPaint.strokeWidth = 1.5f * scale
        skinOutlinePaint.strokeWidth = 1.5f * scale
        hairHighlightPaint.strokeWidth = 2f * scale
        hairStrandPaint.strokeWidth = 1.2f * scale
        irisRingPaint.strokeWidth = 2f * scale
        irisDetailPaint.strokeWidth = 0.8f * scale
        eyeOutlinePaint.strokeWidth = 1f * scale

        setupGradientPaints(cx, cy, faceW, faceH)

        drawNeck(canvas, cx, cy, faceW, faceH)
        drawScarfBack(canvas, cx, cy, faceW, faceH, scale)
        drawHairBangs(canvas, cx, cy, faceW, faceH, scale)
        drawFaceOval(canvas, cx, cy, faceW, faceH)
        drawFaceShadingAndHighlights(canvas, cx, cy, faceW, faceH)
        drawEars(canvas, cx, cy, faceW, faceH)
        drawEyes(canvas, cx, cy, faceW, faceH, scale)
        drawEyebrows(canvas, cx, cy, faceW, faceH, scale)
        drawNose(canvas, cx, cy, faceW, faceH, scale)
        drawMouth(canvas, cx, cy, faceW, faceH, scale)
        drawCheeks(canvas, cx, cy, faceW, faceH)
        drawScarfFront(canvas, cx, cy, faceW, faceH, scale)
        drawScarfKnot(canvas, cx, cy, faceW, faceH, scale)
    }

    private fun setupGradientPaints(cx: Float, cy: Float, fw: Float, fh: Float) {
        skinPaint.shader = RadialGradient(
            cx, cy - fh * 0.1f, fw * 1.3f,
            intArrayOf(
                Color.parseColor("#FFE8CC"),
                Color.parseColor("#FFDBB8"),
                Color.parseColor("#F5C8A0")
            ),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )

        scarfPaint.shader = LinearGradient(
            cx - fw, cy - fh * 1.3f, cx + fw * 0.5f, cy + fh * 1.2f,
            intArrayOf(
                Color.parseColor("#FF7EC0"),
                Color.parseColor("#FF69B4"),
                Color.parseColor("#E8508A")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )

        scarfDarkPaint.shader = LinearGradient(
            cx - fw, cy, cx + fw, cy,
            Color.parseColor("#D04080"),
            Color.parseColor("#C83878"),
            Shader.TileMode.CLAMP
        )

        hairPaint.shader = LinearGradient(
            cx - fw * 0.5f, cy - fh * 0.8f, cx + fw * 0.3f, cy - fh * 0.4f,
            intArrayOf(
                Color.parseColor("#A0582A"),
                Color.parseColor("#8B4513"),
                Color.parseColor("#6E3510")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )

        mouthPaint.shader = LinearGradient(
            cx, cy + fh * 0.35f, cx, cy + fh * 0.58f,
            intArrayOf(
                Color.parseColor("#FF7090"),
                Color.parseColor("#FF6080"),
                Color.parseColor("#E85070")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )

        neckPaint.shader = LinearGradient(
            cx, cy + fh * 0.9f, cx, cy + fh * 1.5f,
            Color.parseColor("#FDDCB5"),
            Color.parseColor("#F0C8A0"),
            Shader.TileMode.CLAMP
        )
    }

    private fun drawNeck(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        path.reset()
        path.moveTo(cx - fw * 0.3f, cy + fh * 0.85f)
        path.lineTo(cx - fw * 0.35f, cy + fh * 1.4f)
        path.quadTo(cx, cy + fh * 1.5f, cx + fw * 0.35f, cy + fh * 1.4f)
        path.lineTo(cx + fw * 0.3f, cy + fh * 0.85f)
        path.close()
        canvas.drawPath(path, neckPaint)

        path.reset()
        path.moveTo(cx - fw * 0.5f, cy + fh * 0.85f)
        path.quadTo(cx, cy + fh * 1.05f, cx + fw * 0.5f, cy + fh * 0.85f)
        path.quadTo(cx, cy + fh * 0.92f, cx - fw * 0.5f, cy + fh * 0.85f)
        path.close()
        canvas.drawPath(path, neckShadowPaint)
    }

    private fun drawScarfBack(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        path.reset()
        path.moveTo(cx - fw * 0.15f, cy + fh * 1.2f)
        path.quadTo(cx - fw * 1.3f, cy + fh * 0.3f, cx - fw * 0.8f, cy - fh * 0.7f)
        path.quadTo(cx - fw * 0.3f, cy - fh * 1.3f, cx, cy - fh * 1.2f)
        path.quadTo(cx + fw * 0.3f, cy - fh * 1.3f, cx + fw * 0.8f, cy - fh * 0.7f)
        path.quadTo(cx + fw * 1.3f, cy + fh * 0.3f, cx + fw * 0.15f, cy + fh * 1.2f)
        path.close()
        canvas.drawPath(path, scarfPaint)

        // Scarf highlight
        path2.reset()
        path2.moveTo(cx - fw * 0.5f, cy - fh * 1.0f)
        path2.quadTo(cx - fw * 0.1f, cy - fh * 1.25f, cx + fw * 0.3f, cy - fh * 0.9f)
        path2.quadTo(cx + fw * 0.1f, cy - fh * 1.0f, cx - fw * 0.2f, cy - fh * 0.85f)
        path2.close()
        canvas.drawPath(path2, scarfHighlightPaint)

        canvas.drawPath(path, scarfOutlinePaint)

        // Fold lines
        path2.reset()
        path2.moveTo(cx - fw * 0.9f, cy - fh * 0.3f)
        path2.quadTo(cx - fw * 0.7f, cy + fh * 0.1f, cx - fw * 0.5f, cy + fh * 0.5f)
        canvas.drawPath(path2, scarfFoldPaint)

        path2.reset()
        path2.moveTo(cx + fw * 0.9f, cy - fh * 0.3f)
        path2.quadTo(cx + fw * 0.7f, cy + fh * 0.1f, cx + fw * 0.5f, cy + fh * 0.5f)
        canvas.drawPath(path2, scarfFoldPaint)

        path2.reset()
        path2.moveTo(cx - fw * 1.05f, cy + fh * 0.0f)
        path2.quadTo(cx - fw * 0.8f, cy + fh * 0.4f, cx - fw * 0.3f, cy + fh * 0.9f)
        canvas.drawPath(path2, scarfFoldPaint)

        path2.reset()
        path2.moveTo(cx + fw * 1.05f, cy + fh * 0.0f)
        path2.quadTo(cx + fw * 0.8f, cy + fh * 0.4f, cx + fw * 0.3f, cy + fh * 0.9f)
        canvas.drawPath(path2, scarfFoldPaint)

        // Decorative pattern dots
        val patternR = 5f * scale
        for (angle in 0 until 360 step 30) {
            val rad = Math.toRadians(angle.toDouble())
            val px = cx + (fw * 0.85f * Math.cos(rad)).toFloat()
            val py = (cy - fh * 0.25f) + (fh * 0.75f * Math.sin(rad)).toFloat()
            canvas.drawCircle(px, py, patternR, scarfPatternPaint)
        }
        for (angle in 15 until 360 step 30) {
            val rad = Math.toRadians(angle.toDouble())
            val px = cx + (fw * 0.55f * Math.cos(rad)).toFloat()
            val py = (cy - fh * 0.15f) + (fh * 0.5f * Math.sin(rad)).toFloat()
            canvas.drawCircle(px, py, patternR * 0.7f, scarfPatternPaint)
        }
    }

    private fun drawHairBangs(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        path.reset()
        path.moveTo(cx - fw * 0.58f, cy - fh * 0.52f)
        path.quadTo(cx - fw * 0.38f, cy - fh * 0.78f, cx - fw * 0.18f, cy - fh * 0.62f)
        path.quadTo(cx - fw * 0.05f, cy - fh * 0.80f, cx + fw * 0.08f, cy - fh * 0.62f)
        path.quadTo(cx + fw * 0.22f, cy - fh * 0.76f, cx + fw * 0.38f, cy - fh * 0.62f)
        path.quadTo(cx + fw * 0.48f, cy - fh * 0.72f, cx + fw * 0.58f, cy - fh * 0.52f)
        path.quadTo(cx + fw * 0.32f, cy - fh * 0.42f, cx, cy - fh * 0.48f)
        path.quadTo(cx - fw * 0.32f, cy - fh * 0.42f, cx - fw * 0.58f, cy - fh * 0.52f)
        path.close()
        canvas.drawPath(path, hairPaint)

        // Hair strands
        for (i in -3..3) {
            val offsetX = fw * 0.12f * i
            path2.reset()
            path2.moveTo(cx + offsetX - fw * 0.05f, cy - fh * 0.65f)
            path2.quadTo(cx + offsetX, cy - fh * 0.55f, cx + offsetX + fw * 0.03f, cy - fh * 0.45f)
            canvas.drawPath(path2, hairStrandPaint)
        }

        // Hair highlights
        path2.reset()
        path2.moveTo(cx - fw * 0.2f, cy - fh * 0.7f)
        path2.quadTo(cx - fw * 0.1f, cy - fh * 0.6f, cx - fw * 0.15f, cy - fh * 0.48f)
        canvas.drawPath(path2, hairHighlightPaint)

        path2.reset()
        path2.moveTo(cx + fw * 0.15f, cy - fh * 0.68f)
        path2.quadTo(cx + fw * 0.2f, cy - fh * 0.58f, cx + fw * 0.12f, cy - fh * 0.46f)
        canvas.drawPath(path2, hairHighlightPaint)
    }

    private fun drawFaceOval(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        rectF.set(cx - fw, cy - fh, cx + fw, cy + fh)
        canvas.drawOval(rectF, skinPaint)
        canvas.drawOval(rectF, skinOutlinePaint)
    }

    private fun drawFaceShadingAndHighlights(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        // Forehead highlight
        val foreheadHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy - fh * 0.5f, fw * 0.5f,
                Color.parseColor("#18FFFFFF"),
                Color.parseColor("#00FFFFFF"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy - fh * 0.5f, fw * 0.5f, foreheadHighlight)

        // Temple shadows
        val templeShadowLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - fw * 0.85f, cy - fh * 0.1f, fw * 0.4f,
                Color.parseColor("#12000000"),
                Color.parseColor("#00000000"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx - fw * 0.85f, cy - fh * 0.1f, fw * 0.4f, templeShadowLeft)

        val templeShadowRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx + fw * 0.85f, cy - fh * 0.1f, fw * 0.4f,
                Color.parseColor("#12000000"),
                Color.parseColor("#00000000"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx + fw * 0.85f, cy - fh * 0.1f, fw * 0.4f, templeShadowRight)

        // Chin shadow
        val chinShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy + fh * 0.75f, fw * 0.6f,
                Color.parseColor("#15D4A060"),
                Color.parseColor("#00D4A060"),
                Shader.TileMode.CLAMP
            )
        }
        rectF.set(cx - fw * 0.7f, cy + fh * 0.5f, cx + fw * 0.7f, cy + fh * 1.05f)
        canvas.drawOval(rectF, chinShadow)

        // Nose bridge light
        val noseBridgeLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, cy - fh * 0.3f, cx, cy + fh * 0.2f,
                Color.parseColor("#10FFFFFF"),
                Color.parseColor("#00FFFFFF"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(cx - fw * 0.08f, cy - fh * 0.3f, cx + fw * 0.08f, cy + fh * 0.15f, noseBridgeLight)
    }

    private fun drawEars(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        val earPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - fw * 0.93f, cy + fh * 0.05f, fw * 0.12f,
                Color.parseColor("#FFE0BD"),
                Color.parseColor("#F5C8A0"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(cx - fw * 1.05f, cy - fh * 0.12f, cx - fw * 0.83f, cy + fh * 0.27f, earPaint)
        canvas.drawOval(cx - fw * 1.0f, cy - fh * 0.04f, cx - fw * 0.88f, cy + fh * 0.18f, earInnerPaint)
        canvas.drawOval(cx - fw * 1.03f, cy - fh * 0.1f, cx - fw * 0.85f, cy + fh * 0.25f, earShadowPaint)

        val earPaintR = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx + fw * 0.93f, cy + fh * 0.05f, fw * 0.12f,
                Color.parseColor("#FFE0BD"),
                Color.parseColor("#F5C8A0"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(cx + fw * 0.83f, cy - fh * 0.12f, cx + fw * 1.05f, cy + fh * 0.27f, earPaintR)
        canvas.drawOval(cx + fw * 0.88f, cy - fh * 0.04f, cx + fw * 1.0f, cy + fh * 0.18f, earInnerPaint)
        canvas.drawOval(cx + fw * 0.85f, cy - fh * 0.1f, cx + fw * 1.03f, cy + fh * 0.25f, earShadowPaint)
    }

    private fun drawEyes(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val eyeSpacing = fw * 0.38f
        val eyeY = cy - fh * 0.08f
        val eyeW = fw * 0.30f
        val eyeH = fh * 0.32f

        for (side in listOf(-1f, 1f)) {
            val ex = cx + eyeSpacing * side

            // Eye socket shadow
            val socketShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ex, eyeY - eyeH * 0.15f, eyeW * 1.4f,
                    Color.parseColor("#10000000"),
                    Color.parseColor("#00000000"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(ex, eyeY - eyeH * 0.15f, eyeW * 1.4f, socketShadow)

            // Eye white with gradient
            val eyeWhiteGrad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ex - eyeW * 0.1f, eyeY - eyeH * 0.1f, eyeW * 1.2f,
                    Color.parseColor("#FFFFFF"),
                    Color.parseColor("#ECE8E0"),
                    Shader.TileMode.CLAMP
                )
            }
            rectF.set(ex - eyeW, eyeY - eyeH, ex + eyeW, eyeY + eyeH)
            canvas.drawOval(rectF, eyeWhiteGrad)
            canvas.drawOval(rectF, eyeOutlinePaint)

            // Iris with gradient rings
            val irisR = eyeW * 0.68f
            val irisGrad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ex, eyeY + eyeH * 0.03f, irisR,
                    intArrayOf(
                        Color.parseColor("#3AA06B"),
                        Color.parseColor("#2E8B57"),
                        Color.parseColor("#1E6B40"),
                        Color.parseColor("#155030")
                    ),
                    floatArrayOf(0f, 0.3f, 0.7f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(ex, eyeY + eyeH * 0.03f, irisR, irisGrad)
            canvas.drawCircle(ex, eyeY + eyeH * 0.03f, irisR, irisRingPaint)

            // Iris radial detail lines
            for (i in 0 until 12) {
                val angle = Math.toRadians(i * 30.0)
                val innerR = irisR * 0.3f
                val outerR = irisR * 0.85f
                canvas.drawLine(
                    ex + (innerR * Math.cos(angle)).toFloat(),
                    eyeY + eyeH * 0.03f + (innerR * Math.sin(angle)).toFloat(),
                    ex + (outerR * Math.cos(angle)).toFloat(),
                    eyeY + eyeH * 0.03f + (outerR * Math.sin(angle)).toFloat(),
                    irisDetailPaint
                )
            }

            // Pupil with gradient
            val pupilR = irisR * 0.5f
            val pupilGrad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ex, eyeY + eyeH * 0.03f, pupilR,
                    Color.parseColor("#000000"),
                    Color.parseColor("#1A1A1A"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(ex, eyeY + eyeH * 0.03f, pupilR, pupilGrad)

            // Eye highlights
            val hlR = irisR * 0.28f
            canvas.drawCircle(ex - irisR * 0.22f, eyeY - eyeH * 0.15f, hlR, eyeHighlightPaint)
            canvas.drawCircle(ex + irisR * 0.2f, eyeY + eyeH * 0.12f, hlR * 0.45f, eyeHighlightPaint)
            canvas.drawCircle(ex - irisR * 0.35f, eyeY + eyeH * 0.05f, hlR * 0.6f, eyeHighlightSoftPaint)

            // Upper eyelid
            path.reset()
            path.moveTo(ex - eyeW * 1.08f, eyeY - eyeH * 0.12f)
            path.quadTo(ex, eyeY - eyeH * 1.2f, ex + eyeW * 1.08f, eyeY - eyeH * 0.12f)
            canvas.drawPath(path, eyelidPaint)

            // Lower eyelid (subtle)
            val lowerLidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#20000000")
                style = Paint.Style.STROKE
                strokeWidth = 1.5f * scale
                strokeCap = Paint.Cap.ROUND
            }
            path.reset()
            path.moveTo(ex - eyeW * 0.9f, eyeY + eyeH * 0.4f)
            path.quadTo(ex, eyeY + eyeH * 0.85f, ex + eyeW * 0.9f, eyeY + eyeH * 0.4f)
            canvas.drawPath(path, lowerLidPaint)

            // Eyelashes (varied length)
            val lashCount = 6
            for (i in 0 until lashCount) {
                val t = (i + 1).toFloat() / (lashCount + 1)
                val lx = ex - eyeW * 1.08f + (eyeW * 2.16f) * t
                val ly = eyeY - eyeH * 0.12f + (eyeY - eyeH * 1.2f - (eyeY - eyeH * 0.12f)) * 4 * t * (1 - t)
                val angle = -Math.PI / 2 + (t - 0.5) * 0.9
                val lashLen = eyeH * (0.22f + (1f - Math.abs(t - 0.5f) * 2f) * 0.12f)
                canvas.drawLine(
                    lx, ly,
                    lx + (lashLen * Math.cos(angle)).toFloat(),
                    ly + (lashLen * Math.sin(angle)).toFloat(),
                    lashPaint
                )
            }

            // Corner lash
            val cornerLashPaint = Paint(lashPaint).apply {
                strokeWidth = 1.5f * scale
            }
            val outerX = ex + eyeW * 1.05f * side
            canvas.drawLine(
                outerX, eyeY - eyeH * 0.05f,
                outerX + eyeW * 0.12f * side, eyeY - eyeH * 0.2f,
                cornerLashPaint
            )
        }
    }

    private fun drawEyebrows(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val browY = cy - fh * 0.44f
        val browSpacing = fw * 0.38f
        val browW = fw * 0.24f

        // Left eyebrow
        path.reset()
        path.moveTo(cx - browSpacing - browW, browY + fh * 0.05f)
        path.quadTo(cx - browSpacing, browY - fh * 0.10f, cx - browSpacing + browW, browY + fh * 0.01f)
        path.quadTo(cx - browSpacing, browY - fh * 0.04f, cx - browSpacing - browW, browY + fh * 0.05f)
        path.close()
        canvas.drawPath(path, eyebrowFillPaint)
        canvas.drawPath(path, eyebrowPaint)

        // Right eyebrow
        path.reset()
        path.moveTo(cx + browSpacing - browW, browY + fh * 0.01f)
        path.quadTo(cx + browSpacing, browY - fh * 0.10f, cx + browSpacing + browW, browY + fh * 0.05f)
        path.quadTo(cx + browSpacing, browY - fh * 0.04f, cx + browSpacing - browW, browY + fh * 0.01f)
        path.close()
        canvas.drawPath(path, eyebrowFillPaint)
        canvas.drawPath(path, eyebrowPaint)
    }

    private fun drawNose(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val noseY = cy + fh * 0.18f

        // Nose side shadows
        val noseSideShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - fw * 0.1f, noseY - fh * 0.05f, fw * 0.12f,
                Color.parseColor("#10000000"),
                Color.parseColor("#00000000"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx - fw * 0.1f, noseY - fh * 0.05f, fw * 0.12f, noseSideShadow)
        val noseSideShadow2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx + fw * 0.1f, noseY - fh * 0.05f, fw * 0.12f,
                Color.parseColor("#10000000"),
                Color.parseColor("#00000000"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx + fw * 0.1f, noseY - fh * 0.05f, fw * 0.12f, noseSideShadow2)

        // Nose tip highlight
        canvas.drawCircle(cx, noseY + fh * 0.03f, fw * 0.06f, noseHighlightPaint)

        // Nostril shadows
        canvas.drawCircle(cx - fw * 0.05f, noseY + fh * 0.08f, fw * 0.03f, noseShadowPaint)
        canvas.drawCircle(cx + fw * 0.05f, noseY + fh * 0.08f, fw * 0.03f, noseShadowPaint)

        // Nose curve
        path.reset()
        path.moveTo(cx - fw * 0.07f, noseY)
        path.quadTo(cx, noseY + fh * 0.12f, cx + fw * 0.07f, noseY)
        canvas.drawPath(path, nosePaint)

        // Bridge line (very subtle)
        val bridgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#08000000")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f * scale
            strokeCap = Paint.Cap.ROUND
        }
        path.reset()
        path.moveTo(cx, cy - fh * 0.15f)
        path.quadTo(cx + fw * 0.01f, noseY - fh * 0.05f, cx, noseY)
        canvas.drawPath(path, bridgePaint)
    }

    private fun drawMouth(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val mouthY = cy + fh * 0.46f
        val mouthW = fw * 0.27f
        val mouthH = fh * 0.13f

        // Mouth shadow below
        val mouthShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, mouthY + mouthH * 1.5f, mouthW * 0.8f,
                Color.parseColor("#08000000"),
                Color.parseColor("#00000000"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, mouthY + mouthH * 1.5f, mouthW * 0.8f, mouthShadow)

        // Lip shape
        path.reset()
        path.moveTo(cx - mouthW, mouthY)
        path.quadTo(cx - mouthW * 0.4f, mouthY - mouthH * 0.9f, cx, mouthY - mouthH * 0.35f)
        path.quadTo(cx + mouthW * 0.4f, mouthY - mouthH * 0.9f, cx + mouthW, mouthY)
        path.quadTo(cx + mouthW * 0.5f, mouthY + mouthH * 1.3f, cx, mouthY + mouthH * 1.1f)
        path.quadTo(cx - mouthW * 0.5f, mouthY + mouthH * 1.3f, cx - mouthW, mouthY)
        path.close()
        canvas.drawPath(path, mouthPaint)
        canvas.drawPath(path, mouthOutlinePaint)

        // Darker lower lip area
        path2.reset()
        path2.moveTo(cx - mouthW * 0.85f, mouthY + mouthH * 0.1f)
        path2.quadTo(cx, mouthY + mouthH * 0.3f, cx + mouthW * 0.85f, mouthY + mouthH * 0.1f)
        path2.quadTo(cx + mouthW * 0.5f, mouthY + mouthH * 1.2f, cx, mouthY + mouthH * 1.0f)
        path2.quadTo(cx - mouthW * 0.5f, mouthY + mouthH * 1.2f, cx - mouthW * 0.85f, mouthY + mouthH * 0.1f)
        path2.close()
        canvas.drawPath(path2, mouthDarkPaint)

        // Lip highlights
        canvas.drawOval(
            cx - mouthW * 0.2f, mouthY + mouthH * 0.3f,
            cx + mouthW * 0.2f, mouthY + mouthH * 0.7f,
            mouthHighlightPaint
        )
        canvas.drawOval(
            cx - mouthW * 0.15f, mouthY - mouthH * 0.6f,
            cx + mouthW * 0.15f, mouthY - mouthH * 0.2f,
            mouthHighlightPaint
        )

        // Mouth center line
        path.reset()
        path.moveTo(cx - mouthW * 0.88f, mouthY)
        path.quadTo(cx, mouthY + mouthH * 0.12f, cx + mouthW * 0.88f, mouthY)
        canvas.drawPath(path, mouthLinePaint)

        // Cupid's bow detail
        path.reset()
        path.moveTo(cx - mouthW * 0.15f, mouthY - mouthH * 0.3f)
        path.quadTo(cx, mouthY - mouthH * 0.5f, cx + mouthW * 0.15f, mouthY - mouthH * 0.3f)
        val cupidBowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15000000")
            style = Paint.Style.STROKE
            strokeWidth = 1f * scale
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawPath(path, cupidBowPaint)
    }

    private fun drawCheeks(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        val cheekY = cy + fh * 0.22f
        val cheekR = fw * 0.20f

        // Gradient cheeks
        val leftCheekPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - fw * 0.58f, cheekY, cheekR,
                Color.parseColor("#30FFB0C0"),
                Color.parseColor("#00FFB0C0"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx - fw * 0.58f, cheekY, cheekR, leftCheekPaint)

        val rightCheekPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx + fw * 0.58f, cheekY, cheekR,
                Color.parseColor("#30FFB0C0"),
                Color.parseColor("#00FFB0C0"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx + fw * 0.58f, cheekY, cheekR, rightCheekPaint)

        // Cheek shimmer
        val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - fw * 0.55f, cheekY - cheekR * 0.3f, cheekR * 0.3f,
                Color.parseColor("#12FFFFFF"),
                Color.parseColor("#00FFFFFF"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx - fw * 0.55f, cheekY - cheekR * 0.3f, cheekR * 0.3f, shimmerPaint)

        val shimmerPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx + fw * 0.55f, cheekY - cheekR * 0.3f, cheekR * 0.3f,
                Color.parseColor("#12FFFFFF"),
                Color.parseColor("#00FFFFFF"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx + fw * 0.55f, cheekY - cheekR * 0.3f, cheekR * 0.3f, shimmerPaint2)
    }

    private fun drawScarfFront(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        // Left side
        path.reset()
        path.moveTo(cx - fw * 0.88f, cy - fh * 0.55f)
        path.quadTo(cx - fw * 1.12f, cy - fh * 0.1f, cx - fw * 0.98f, cy + fh * 0.38f)
        path.lineTo(cx - fw * 0.78f, cy + fh * 0.38f)
        path.quadTo(cx - fw * 0.92f, cy - fh * 0.05f, cx - fw * 0.68f, cy - fh * 0.5f)
        path.close()
        canvas.drawPath(path, scarfDarkPaint)

        path2.reset()
        path2.moveTo(cx - fw * 0.82f, cy - fh * 0.45f)
        path2.quadTo(cx - fw * 1.0f, cy - fh * 0.05f, cx - fw * 0.9f, cy + fh * 0.2f)
        canvas.drawPath(path2, scarfFoldPaint)

        // Right side
        path.reset()
        path.moveTo(cx + fw * 0.88f, cy - fh * 0.55f)
        path.quadTo(cx + fw * 1.12f, cy - fh * 0.1f, cx + fw * 0.98f, cy + fh * 0.38f)
        path.lineTo(cx + fw * 0.78f, cy + fh * 0.38f)
        path.quadTo(cx + fw * 0.92f, cy - fh * 0.05f, cx + fw * 0.68f, cy - fh * 0.5f)
        path.close()
        canvas.drawPath(path, scarfDarkPaint)

        path2.reset()
        path2.moveTo(cx + fw * 0.82f, cy - fh * 0.45f)
        path2.quadTo(cx + fw * 1.0f, cy - fh * 0.05f, cx + fw * 0.9f, cy + fh * 0.2f)
        canvas.drawPath(path2, scarfFoldPaint)
    }

    private fun drawScarfKnot(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val knotY = cy + fh * 1.05f
        val knotR = fw * 0.13f

        // Center knot
        val knotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - knotR * 0.3f, knotY - knotR * 0.3f, knotR * 1.2f,
                Color.parseColor("#E05898"),
                Color.parseColor("#C04080"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, knotY, knotR, knotPaint)
        canvas.drawCircle(cx - knotR * 0.25f, knotY - knotR * 0.25f, knotR * 0.35f, scarfHighlightPaint)

        // Left bow
        path.reset()
        path.moveTo(cx - knotR, knotY)
        path.quadTo(cx - fw * 0.48f, knotY - fh * 0.22f, cx - fw * 0.38f, knotY + fh * 0.16f)
        path.quadTo(cx - fw * 0.22f, knotY + fh * 0.27f, cx - knotR, knotY)
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        path2.reset()
        path2.moveTo(cx - knotR * 1.2f, knotY - fh * 0.02f)
        path2.quadTo(cx - fw * 0.35f, knotY - fh * 0.08f, cx - fw * 0.38f, knotY + fh * 0.1f)
        canvas.drawPath(path2, scarfFoldPaint)

        // Right bow
        path.reset()
        path.moveTo(cx + knotR, knotY)
        path.quadTo(cx + fw * 0.48f, knotY - fh * 0.22f, cx + fw * 0.38f, knotY + fh * 0.16f)
        path.quadTo(cx + fw * 0.22f, knotY + fh * 0.27f, cx + knotR, knotY)
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        path2.reset()
        path2.moveTo(cx + knotR * 1.2f, knotY - fh * 0.02f)
        path2.quadTo(cx + fw * 0.35f, knotY - fh * 0.08f, cx + fw * 0.38f, knotY + fh * 0.1f)
        canvas.drawPath(path2, scarfFoldPaint)

        // Tails
        path.reset()
        path.moveTo(cx - fw * 0.22f, knotY + fh * 0.12f)
        path.quadTo(cx - fw * 0.38f, knotY + fh * 0.5f, cx - fw * 0.18f, knotY + fh * 0.72f)
        path.quadTo(cx - fw * 0.08f, knotY + fh * 0.5f, cx - fw * 0.12f, knotY + fh * 0.12f)
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        path2.reset()
        path2.moveTo(cx - fw * 0.2f, knotY + fh * 0.2f)
        path2.quadTo(cx - fw * 0.25f, knotY + fh * 0.4f, cx - fw * 0.18f, knotY + fh * 0.6f)
        canvas.drawPath(path2, scarfFoldPaint)

        path.reset()
        path.moveTo(cx + fw * 0.22f, knotY + fh * 0.12f)
        path.quadTo(cx + fw * 0.38f, knotY + fh * 0.5f, cx + fw * 0.18f, knotY + fh * 0.72f)
        path.quadTo(cx + fw * 0.08f, knotY + fh * 0.5f, cx + fw * 0.12f, knotY + fh * 0.12f)
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        path2.reset()
        path2.moveTo(cx + fw * 0.2f, knotY + fh * 0.2f)
        path2.quadTo(cx + fw * 0.25f, knotY + fh * 0.4f, cx + fw * 0.18f, knotY + fh * 0.6f)
        canvas.drawPath(path2, scarfFoldPaint)
    }
}
