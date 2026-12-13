package com.etudiantsdroitmaroc.app.ui.common

import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView

/**
 * صورة قابلة للتكبير: pinch (2 أصابع)، سحب ملي تكون مكبّرة، وضغط مزدوج باش تكبّر/ترجع.
 * [scaleFactor] = 1 معناها الصورة كاملة (fit center)، والعارض كيستعملها باش يعرف واش يخلي
 * السحب للأسفل يسد الشاشة ولا يخليه يحرك الصورة.
 */
class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    private var userScale = 1f
    private val maxScale = 4f
    private var lastX = 0f
    private var lastY = 0f
    private var dragging = false

    var scaleFactor: Float = 1f
        private set

    init {
        scaleType = ScaleType.MATRIX
    }

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val target = (userScale * detector.scaleFactor).coerceIn(1f, maxScale)
                if (target == userScale) return true
                val f = target / userScale
                userScale = target
                scaleFactor = target
                val m = imageMatrix
                m.postScale(f, f, detector.focusX, detector.focusY)
                imageMatrix = m
                clamp()
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onDoubleTap(e: MotionEvent): Boolean {
                val target = if (userScale > 1.2f) 1f else 2.5f
                val f = target / userScale
                userScale = target
                scaleFactor = target
                val m = imageMatrix
                m.postScale(f, f, e.x, e.y)
                imageMatrix = m
                clamp()
                return true
            }
        }
    )

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        post { fitCenter() }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        fitCenter()
    }

    /** الصورة كاملة فوسط الشاشة، والمقياس يرجع 1 */
    fun fitCenter() {
        val d = drawable ?: return
        val vw = width.toFloat()
        val vh = height.toFloat()
        val dw = d.intrinsicWidth.toFloat()
        val dh = d.intrinsicHeight.toFloat()
        if (vw <= 0f || vh <= 0f || dw <= 0f || dh <= 0f) return
        val s = minOf(vw / dw, vh / dh)
        val base = Matrix()
        base.postScale(s, s)
        base.postTranslate((vw - dw * s) / 2f, (vh - dh * s) / 2f)
        userScale = 1f
        scaleFactor = 1f
        imageMatrix = base
    }

    /** كنخليو الصورة دايمة مغطية الشاشة (بلا فراغات) وماشي خارجة منها */
    private fun clamp() {
        val d = drawable ?: return
        val m = imageMatrix
        val rect = RectF(0f, 0f, d.intrinsicWidth.toFloat(), d.intrinsicHeight.toFloat())
        m.mapRect(rect)
        val vw = width.toFloat()
        val vh = height.toFloat()
        val dx = when {
            rect.width() <= vw -> (vw - rect.width()) / 2f - rect.left
            rect.left > 0f -> -rect.left
            rect.right < vw -> vw - rect.right
            else -> 0f
        }
        val dy = when {
            rect.height() <= vh -> (vh - rect.height()) / 2f - rect.top
            rect.top > 0f -> -rect.top
            rect.bottom < vh -> vh - rect.bottom
            else -> 0f
        }
        m.postTranslate(dx, dy)
        imageMatrix = m
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
                dragging = true
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                if (dragging && userScale > 1f && !scaleDetector.isInProgress) {
                    val m = imageMatrix
                    m.postTranslate(event.x - lastX, event.y - lastY)
                    imageMatrix = m
                    clamp()
                    lastX = event.x
                    lastY = event.y
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragging = false
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }
}
