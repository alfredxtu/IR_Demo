package com.hikvision.f2module.region

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import com.hikvision.f2module.R
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_BOX
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_DOT
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_LINE
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_NONE

/**
 * Created by zhufangquan on 2024/3/25.
 */
class BatDrawView : View {
    companion object {
        private const val TAG = "BatDrawView"
    }

    constructor(context: Context?) : super(context) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init()
    }

    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        init()
    }

    private lateinit var paint: Paint
    private var rectF = RectF()
    private lateinit var bmpPoint: Bitmap

    private var drawMode = REGION_TYPE_NONE
    private var downX = 0F
    private var downY = 0F
    private var axisCorrect = true
    private var fillAfter = true

    fun init() {
        paint = Paint()
        paint.isAntiAlias = true
//        paint.style = Paint.Style.FILL_AND_STROKE
        paint.style = Paint.Style.STROKE
        paint.color = Color.WHITE
        paint.strokeWidth = 2F
        //
//        bmpPoint = BitmapFactory.decodeResource(resources, R.drawable.custom_temperature_sel)
        bmpPoint = BitmapFactory.decodeResource(resources, R.drawable.custom_temperature_nor)

    }

    fun setFillAfter(fillAfter: Boolean) {
        this.fillAfter = fillAfter
    }

    fun setAxisCorrect(axisCorrect: Boolean) {
        this.axisCorrect = axisCorrect
    }

    fun setDrawMode(drawMode: Int) {
        this.drawMode = drawMode
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        when (drawMode) {
            REGION_TYPE_DOT -> {
                val rectIsEmpty =
                    rectF.left == 0F && rectF.top == 0F && rectF.right == 0F && rectF.bottom == 0F
                if (rectIsEmpty && !fillAfter) {
                    /* no-op */
                } else {
                    canvas.drawBitmap(
                        bmpPoint,
                        rectF.left - 1.0f * bmpPoint.width / 2,
                        rectF.top - 1.0f * bmpPoint.height / 2,
                        paint
                    )
                }
            }

            REGION_TYPE_LINE -> {
                canvas.drawLine(rectF.left, rectF.top, rectF.right, rectF.bottom, paint)
            }

            REGION_TYPE_BOX -> {
                canvas.drawRect(rectF, paint)
            }

        }
    }


    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event == null) return super.onTouchEvent(event)
        //
        Log.e(TAG, "onTouchEvent: action=${event.action}")
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                //
                rectF.set(downX, downY, downX, downY)
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - downX
                val dy = event.y - downY
                //
                rectF.set(downX, downY, event.x, event.y)
                invalidate()
                //
//                downX = event.x
//                downY = event.y
//                return true
            }

            MotionEvent.ACTION_UP -> {
                rectF.set(downX, downY, event.x, event.y)
                //
                downX = 0F
                downY = 0F
                //
                if (axisCorrect) {
                    //
                    if (rectF.left < 0) {
                        rectF.left = 0F
                    }
                    if (rectF.right < 0) {
                        rectF.right = 0F
                    }
                    if (rectF.top < 0) {
                        rectF.top = 0F
                    }
                    if (rectF.bottom < 0) {
                        rectF.bottom = 0F
                    }
                    //
                    if (rectF.left > width) {
                        rectF.left = width.toFloat()
                    }
                    if (rectF.right > width) {
                        rectF.right = width.toFloat()
                    }
                    if (rectF.top > height) {
                        rectF.top = height.toFloat()
                    }
                    if (rectF.bottom > height) {
                        rectF.bottom = height.toFloat()
                    }
                }
                onLocationListener?.locationRect(drawMode, rectF)
                Log.e(TAG, "onTouchEvent: rectF=$rectF")
                if (!fillAfter) {
                    rectF.setEmpty()
                    invalidate()
                }
            }

        }
        return super.onTouchEvent(event)
    }


    private var onLocationListener: OnLocationListener? = null

    fun setOnLocationListener(listener: OnLocationListener?) {
        onLocationListener = listener
    }

    interface OnLocationListener {
        fun locationRect(drawMode: Int, rectF: RectF)
    }

}