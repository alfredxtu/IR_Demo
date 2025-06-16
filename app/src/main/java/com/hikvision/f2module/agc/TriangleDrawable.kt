package hik.common.yyrj.uicommon.widget

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.util.Log


/**
 * @Author: Wu Youliang
 * @Create: 2024/1/15 14:14
 * @Company: Hangzhou Hikvision Co.,Ltd.
 */

class TriangleDrawable(
    private val upsideDown: Boolean = false,
    bgColor: Int = Color.WHITE
) : Drawable() {

    companion object {
        private const val TAG = "TriangleDrawable"
    }

    private val paint = Paint()

    init {
        paint.style = Paint.Style.FILL
        paint.isAntiAlias = true
        paint.isDither = true
        paint.color = bgColor
    }

    override fun draw(canvas: Canvas) {
        Log.d(TAG, "draw")
        val p1 = if (upsideDown) {
            PointF(0f, 0f)
        } else {
            PointF(0f, bounds.bottom.toFloat())
        }
        val p2 = if (upsideDown) {
            PointF(bounds.right.toFloat(), 0f)
        } else {
            PointF(bounds.right.toFloat(), bounds.bottom.toFloat())
        }
        val p3 = if (upsideDown) {
            PointF(bounds.exactCenterX(), bounds.bottom.toFloat())
        } else {
            PointF(bounds.exactCenterX(), 0f)
        }

        val path = Path().apply {
            reset()
            moveTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            lineTo(p3.x, p3.y)
        }
        canvas.drawPath(path, paint)
    }

    override fun setAlpha(alpha: Int) {
        Log.d(TAG, "setAlpha")
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        Log.d(TAG, "setColorFilter")
    }

    override fun getOpacity(): Int {
        return PixelFormat.TRANSLUCENT
    }
}