package com.mashaface.game

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

/**
 * Custom View that draws Masha's cartoon face using Canvas.
 * All proportions are relative to the view size for proper scaling.
 */
class MashaFaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paints
    private val scarfPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF69B4")
        style = Paint.Style.FILL
    }
    private val scarfDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0559E")
        style = Paint.Style.FILL
    }
    private val scarfOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D44890")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val skinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFE0BD")
        style = Paint.Style.FILL
    }
    private val skinShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5D0A9")
        style = Paint.Style.FILL
    }
    private val hairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8B4513")
        style = Paint.Style.FILL
    }
    private val eyeWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val irisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E8B57")
        style = Paint.Style.FILL
    }
    private val pupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1A1A")
        style = Paint.Style.FILL
    }
    private val eyeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val eyelidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C3317")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        strokeCap = Paint.Cap.ROUND
    }
    private val lashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3E2110")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
    }
    private val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6B3410")
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }
    private val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8C8A0")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
    }
    private val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B81")
        style = Paint.Style.FILL
    }
    private val mouthLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E55A70")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        strokeCap = Paint.Cap.ROUND
    }
    private val cheekPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40FFB6C1")
        style = Paint.Style.FILL
    }
    private val scarfPatternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#20FFFFFF")
        style = Paint.Style.FILL
    }

    private var cachedBitmap: Bitmap? = null
    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val path = Path()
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

        // Scale stroke widths relative to face size
        val scale = faceW / 150f
        eyelidPaint.strokeWidth = 2.5f * scale
        lashPaint.strokeWidth = 2f * scale
        eyebrowPaint.strokeWidth = 3f * scale
        nosePaint.strokeWidth = 2f * scale
        mouthLinePaint.strokeWidth = 1.5f * scale
        scarfOutlinePaint.strokeWidth = 2f * scale

        drawScarfBack(canvas, cx, cy, faceW, faceH, scale)
        drawHairBangs(canvas, cx, cy, faceW, faceH, scale)
        drawFaceOval(canvas, cx, cy, faceW, faceH)
        drawEars(canvas, cx, cy, faceW, faceH)
        drawEyes(canvas, cx, cy, faceW, faceH, scale)
        drawEyebrows(canvas, cx, cy, faceW, faceH, scale)
        drawNose(canvas, cx, cy, faceW, faceH, scale)
        drawMouth(canvas, cx, cy, faceW, faceH, scale)
        drawCheeks(canvas, cx, cy, faceW, faceH)
        drawScarfFront(canvas, cx, cy, faceW, faceH, scale)
        drawScarfKnot(canvas, cx, cy, faceW, faceH, scale)
    }

    private fun drawScarfBack(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        // Main headscarf - a large rounded shape wrapping around the head
        path.reset()
        path.moveTo(cx - fw * 0.15f, cy + fh * 1.2f) // left bottom
        path.quadTo(cx - fw * 1.3f, cy + fh * 0.3f, cx - fw * 0.8f, cy - fh * 0.7f) // left side
        path.quadTo(cx - fw * 0.3f, cy - fh * 1.3f, cx, cy - fh * 1.2f) // top left
        path.quadTo(cx + fw * 0.3f, cy - fh * 1.3f, cx + fw * 0.8f, cy - fh * 0.7f) // top right
        path.quadTo(cx + fw * 1.3f, cy + fh * 0.3f, cx + fw * 0.15f, cy + fh * 1.2f) // right side
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        // Scarf decorative circles pattern
        val patternPaint = Paint(scarfPatternPaint)
        val patternR = 6f * scale
        for (angle in 0 until 360 step 40) {
            val rad = Math.toRadians(angle.toDouble())
            val px = cx + (fw * 0.9f * Math.cos(rad)).toFloat()
            val py = (cy - fh * 0.3f) + (fh * 0.8f * Math.sin(rad)).toFloat()
            canvas.drawCircle(px, py, patternR, patternPaint)
        }
    }

    private fun drawHairBangs(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        // Small bangs peeking from under the headscarf
        path.reset()
        path.moveTo(cx - fw * 0.55f, cy - fh * 0.55f)
        path.quadTo(cx - fw * 0.35f, cy - fh * 0.75f, cx - fw * 0.15f, cy - fh * 0.6f)
        path.quadTo(cx, cy - fh * 0.78f, cx + fw * 0.15f, cy - fh * 0.6f)
        path.quadTo(cx + fw * 0.35f, cy - fh * 0.75f, cx + fw * 0.55f, cy - fh * 0.55f)
        path.quadTo(cx + fw * 0.3f, cy - fh * 0.45f, cx, cy - fh * 0.5f)
        path.quadTo(cx - fw * 0.3f, cy - fh * 0.45f, cx - fw * 0.55f, cy - fh * 0.55f)
        path.close()
        canvas.drawPath(path, hairPaint)
    }

    private fun drawFaceOval(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        // Main face oval
        rectF.set(cx - fw, cy - fh, cx + fw, cy + fh)
        canvas.drawOval(rectF, skinPaint)

        // Subtle chin shadow
        rectF.set(cx - fw * 0.7f, cy + fh * 0.5f, cx + fw * 0.7f, cy + fh * 1.05f)
        canvas.drawOval(rectF, skinShadowPaint)
    }

    private fun drawEars(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        // Left ear
        canvas.drawOval(
            cx - fw * 1.02f, cy - fh * 0.1f,
            cx - fw * 0.85f, cy + fh * 0.25f,
            skinPaint
        )
        // Right ear
        canvas.drawOval(
            cx + fw * 0.85f, cy - fh * 0.1f,
            cx + fw * 1.02f, cy + fh * 0.25f,
            skinPaint
        )
    }

    private fun drawEyes(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val eyeSpacing = fw * 0.38f
        val eyeY = cy - fh * 0.08f
        val eyeW = fw * 0.28f
        val eyeH = fh * 0.30f

        for (side in listOf(-1f, 1f)) {
            val ex = cx + eyeSpacing * side

            // Eye white
            rectF.set(ex - eyeW, eyeY - eyeH, ex + eyeW, eyeY + eyeH)
            canvas.drawOval(rectF, eyeWhitePaint)

            // Iris
            val irisR = eyeW * 0.65f
            canvas.drawCircle(ex, eyeY + eyeH * 0.05f, irisR, irisPaint)

            // Pupil
            val pupilR = irisR * 0.55f
            canvas.drawCircle(ex, eyeY + eyeH * 0.05f, pupilR, pupilPaint)

            // Eye highlight (sparkle)
            val hlR = irisR * 0.25f
            canvas.drawCircle(ex - irisR * 0.25f, eyeY - eyeH * 0.12f, hlR, eyeHighlightPaint)
            canvas.drawCircle(ex + irisR * 0.15f, eyeY + eyeH * 0.1f, hlR * 0.5f, eyeHighlightPaint)

            // Upper eyelid line
            path.reset()
            path.moveTo(ex - eyeW * 1.05f, eyeY - eyeH * 0.15f)
            path.quadTo(ex, eyeY - eyeH * 1.15f, ex + eyeW * 1.05f, eyeY - eyeH * 0.15f)
            canvas.drawPath(path, eyelidPaint)

            // Eyelashes
            val lashCount = 4
            for (i in 0 until lashCount) {
                val t = (i + 1).toFloat() / (lashCount + 1)
                val lx = ex - eyeW * 1.05f + (eyeW * 2.1f) * t
                // Get Y position on the eyelid curve
                val ly = eyeY - eyeH * 0.15f + (eyeY - eyeH * 1.15f - (eyeY - eyeH * 0.15f)) * 4 * t * (1 - t)
                val angle = -Math.PI / 2 + (t - 0.5) * 0.8
                val lashLen = eyeH * 0.25f
                canvas.drawLine(
                    lx, ly,
                    lx + (lashLen * Math.cos(angle)).toFloat(),
                    ly + (lashLen * Math.sin(angle)).toFloat(),
                    lashPaint
                )
            }
        }
    }

    private fun drawEyebrows(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val browY = cy - fh * 0.42f
        val browSpacing = fw * 0.38f
        val browW = fw * 0.22f

        // Left eyebrow
        path.reset()
        path.moveTo(cx - browSpacing - browW, browY + fh * 0.04f)
        path.quadTo(cx - browSpacing, browY - fh * 0.08f, cx - browSpacing + browW, browY)
        canvas.drawPath(path, eyebrowPaint)

        // Right eyebrow
        path.reset()
        path.moveTo(cx + browSpacing - browW, browY)
        path.quadTo(cx + browSpacing, browY - fh * 0.08f, cx + browSpacing + browW, browY + fh * 0.04f)
        canvas.drawPath(path, eyebrowPaint)
    }

    private fun drawNose(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        // Small cute nose - just a tiny curved line
        path.reset()
        val noseY = cy + fh * 0.18f
        path.moveTo(cx - fw * 0.06f, noseY)
        path.quadTo(cx, noseY + fh * 0.1f, cx + fw * 0.06f, noseY)
        canvas.drawPath(path, nosePaint)
    }

    private fun drawMouth(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val mouthY = cy + fh * 0.45f
        val mouthW = fw * 0.25f
        val mouthH = fh * 0.12f

        // Upper lip
        path.reset()
        path.moveTo(cx - mouthW, mouthY)
        path.quadTo(cx - mouthW * 0.4f, mouthY - mouthH * 0.8f, cx, mouthY - mouthH * 0.3f)
        path.quadTo(cx + mouthW * 0.4f, mouthY - mouthH * 0.8f, cx + mouthW, mouthY)
        // Lower lip
        path.quadTo(cx + mouthW * 0.5f, mouthY + mouthH * 1.2f, cx, mouthY + mouthH)
        path.quadTo(cx - mouthW * 0.5f, mouthY + mouthH * 1.2f, cx - mouthW, mouthY)
        path.close()
        canvas.drawPath(path, mouthPaint)
        canvas.drawPath(path, mouthLinePaint)

        // Mouth line
        path.reset()
        path.moveTo(cx - mouthW * 0.85f, mouthY)
        path.quadTo(cx, mouthY + mouthH * 0.15f, cx + mouthW * 0.85f, mouthY)
        canvas.drawPath(path, mouthLinePaint)
    }

    private fun drawCheeks(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float) {
        val cheekY = cy + fh * 0.22f
        val cheekR = fw * 0.18f
        // Left cheek
        canvas.drawCircle(cx - fw * 0.6f, cheekY, cheekR, cheekPaint)
        // Right cheek
        canvas.drawCircle(cx + fw * 0.6f, cheekY, cheekR, cheekPaint)
    }

    private fun drawScarfFront(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        // Front edge of the headscarf framing the face
        path.reset()
        path.moveTo(cx - fw * 0.85f, cy - fh * 0.55f)
        path.quadTo(cx - fw * 1.1f, cy - fh * 0.1f, cx - fw * 0.95f, cy + fh * 0.35f)
        path.lineTo(cx - fw * 0.75f, cy + fh * 0.35f)
        path.quadTo(cx - fw * 0.9f, cy - fh * 0.05f, cx - fw * 0.65f, cy - fh * 0.5f)
        path.close()
        canvas.drawPath(path, scarfDarkPaint)

        path.reset()
        path.moveTo(cx + fw * 0.85f, cy - fh * 0.55f)
        path.quadTo(cx + fw * 1.1f, cy - fh * 0.1f, cx + fw * 0.95f, cy + fh * 0.35f)
        path.lineTo(cx + fw * 0.75f, cy + fh * 0.35f)
        path.quadTo(cx + fw * 0.9f, cy - fh * 0.05f, cx + fw * 0.65f, cy - fh * 0.5f)
        path.close()
        canvas.drawPath(path, scarfDarkPaint)
    }

    private fun drawScarfKnot(canvas: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, scale: Float) {
        val knotY = cy + fh * 1.05f
        val knotR = fw * 0.12f

        // Center knot circle
        canvas.drawCircle(cx, knotY, knotR, scarfDarkPaint)

        // Left bow
        path.reset()
        path.moveTo(cx - knotR, knotY)
        path.quadTo(cx - fw * 0.45f, knotY - fh * 0.2f, cx - fw * 0.35f, knotY + fh * 0.15f)
        path.quadTo(cx - fw * 0.2f, knotY + fh * 0.25f, cx - knotR, knotY)
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        // Right bow
        path.reset()
        path.moveTo(cx + knotR, knotY)
        path.quadTo(cx + fw * 0.45f, knotY - fh * 0.2f, cx + fw * 0.35f, knotY + fh * 0.15f)
        path.quadTo(cx + fw * 0.2f, knotY + fh * 0.25f, cx + knotR, knotY)
        path.close()
        canvas.drawPath(path, scarfPaint)
        canvas.drawPath(path, scarfOutlinePaint)

        // Tails hanging down
        path.reset()
        path.moveTo(cx - fw * 0.2f, knotY + fh * 0.1f)
        path.quadTo(cx - fw * 0.35f, knotY + fh * 0.5f, cx - fw * 0.15f, knotY + fh * 0.7f)
        path.quadTo(cx - fw * 0.05f, knotY + fh * 0.5f, cx - fw * 0.1f, knotY + fh * 0.1f)
        path.close()
        canvas.drawPath(path, scarfPaint)

        path.reset()
        path.moveTo(cx + fw * 0.2f, knotY + fh * 0.1f)
        path.quadTo(cx + fw * 0.35f, knotY + fh * 0.5f, cx + fw * 0.15f, knotY + fh * 0.7f)
        path.quadTo(cx + fw * 0.05f, knotY + fh * 0.5f, cx + fw * 0.1f, knotY + fh * 0.1f)
        path.close()
        canvas.drawPath(path, scarfPaint)
    }
}
