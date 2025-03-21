package com.hik.viewer.ui.colorful

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.hikvision.f2module.R
import kotlin.math.abs

/**
 * Created by zhufangquan on 2024/3/6.
 */
class ColorfulView : View {
    companion object {
        private const val TAG = "ColorfulView"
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

    //
    private lateinit var path: Path
    private lateinit var paintFrame: Paint
    private lateinit var bmp: Bitmap
    private fun getRBGColorFromHSL(hsl: FloatArray): Int {
        var hue = hsl[0]
        var saturation = hsl[1]
        var lightness = hsl[2]
        //
        hue = 1.0F * hue / 360
        saturation = 1.0F * saturation / 100
        var luminance = 1.0F * lightness / 100

        var c = (1 - abs(2 * luminance - 1)) * saturation
        var h = hue * 6;
        var x = c * (1 - abs(h.mod(2F) - 1));
        var m = luminance - c / 2;

        var r = 0f
        var g = 0f
        var b = 0f
        if (h < 1) {
            r = c;
            g = x;
            b = 0F
        } else if (h < 2) {
            r = x;
            g = c;
            b = 0F
        } else if (h < 3) {
            r = 0F
            g = c;
            b = x;
        } else if (h < 4) {
            r = 0F
            g = x;
            b = c;
        } else if (h < 5) {
            r = x;
            g = 0F
            b = c;
        } else {
            r = c;
            g = 0F
            b = x;
        }

        r += m;
        g += m;
        b += m;

        return setRGB(r.toInt(), g.toInt(), b.toInt())

    }

    private fun setRGB(red: Int, green: Int, blue: Int): Int {
        return red or (green shl 8) or (blue shl 16)
    }

    private fun init() {
        paint = Paint()
        paint.isAntiAlias = true;
//        paint.style = Paint.Style.FILL_AND_STROKE
        paint.style = Paint.Style.FILL
//        paint.color = Color.RED
//        paint.strokeWidth = 5F
        //
        path = Path()
        paintFrame = Paint()
        paintFrame.isAntiAlias = true
        paintFrame.style = Paint.Style.STROKE
        paintFrame.color = ContextCompat.getColor(context, R.color.viewer_primary_color)
        paintFrame.strokeWidth = 6F

        bmp = BitmapFactory.decodeResource(resources, R.drawable.selected_color)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
//        setMeasuredDimension(
//            getMeasureW(suggestedMinimumWidth, widthMeasureSpec),
//            getMeasureH(suggestedMinimumHeight, heightMeasureSpec)
//        )
        initXX(measuredWidth, measuredHeight)
    }

    private fun initXX(width: Int, height: Int) {
        if (colNum == 0) {
            return
        }
        coloList.clear()
        //
        colLen = width / colNum
        //
        for (i in 0 until rowNum) {
            val hei = height / rowNum
            val top = startPoint.y + i * (hei + dis)
            val bottom = top + hei
            for (j in 0 until colNum) {
                val wid = width / colNum
                val left = startPoint.x + j * (wid + dis)
                val right = left + wid
                //
                val rectF = RectF(left, top, right, bottom)
                val colorDataF = colorArray3d[i][j]
                val colorData = ColorUtils.HSLToColor(colorDataF)
                val colorfulBean = ColorfulBean(i, j, rectF, colorData)
                coloList.add(colorfulBean)
            }
        }
        Log.e(TAG, "initXX: coloList add end coloList size=${coloList.size}")
    }

    private fun getMeasureW(width: Int, measureSpec: Int): Int {
        var result = width
        val specMode = MeasureSpec.getMode(measureSpec)
        val specSize = MeasureSpec.getSize(measureSpec)
        when (specMode) {
            MeasureSpec.UNSPECIFIED -> result = width
            MeasureSpec.AT_MOST, MeasureSpec.EXACTLY -> result = specSize
        }
        return result
    }


//    private fun getMeasureH(height: Int, measureSpec: Int): Int {
//        val specMode = MeasureSpec.getMode(measureSpec)
//        val specSize = MeasureSpec.getSize(measureSpec)
//        return when (specMode) {
//            MeasureSpec.UNSPECIFIED -> {
//                height
//            }
//
//            MeasureSpec.AT_MOST -> {
////                val textHeight = abs(paintText.ascent() + paintText.descent())
//                paddingTop + paddingBottom + textHeight.toInt() + bmpPseudoRectF.height().toInt() + bmpLump.height
//            }
//
//            MeasureSpec.EXACTLY -> {
//                specSize
//            }
//
//            else -> {
//                height
//            }
//        }
//    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (coloBean in coloList) {
            val row = coloBean.rowIndex
            val col = coloBean.colIndex
//            val colSize = coloList.size / coloBean.rowIndex
//            val index = row * colSize + col
            val rectF = coloBean.rectF
            val colorData = coloBean.colorData
            paint.color = colorData
            canvas?.drawRect(rectF, paint)
            //
            if (selectedRow == row && selectedCol == col) {
                selectedRectF.set(rectF)
                val offset = paintFrame.strokeWidth / 2 //FIXME
                selectedRectF.inset(offset, offset)
                canvas?.drawRoundRect(selectedRectF, 3F, 3F, paintFrame)
                //
                if (selectedRectShow) {
                    val bmpLeft = selectedRectF.left + selectedRectF.width() / 2 - bmp.width / 2
                    val bmpTop = selectedRectF.top - bmp.height
                    val bmpRight = selectedRectF.right - selectedRectF.width() / 2 + bmp.width / 2
                    bmpRectF.set(bmpLeft, bmpTop, bmpRight, selectedRectF.top)
                    //
//                val offsets = 20F / 2
                    roundSelectedRectF.set(bmpRectF)
                    roundSelectedRectF.bottom = roundSelectedRectF.bottom - 10F
//                roundSelectedRectF.inset(offsets, offsets)
                    canvas?.drawRoundRect(roundSelectedRectF, 10F, 10F, paint)
                    //
                    canvas?.drawBitmap(bmp, null, bmpRectF, null)
                }


            }
        }
    }

    private var startPoint = PointF()
    private var rowNum = 0
    private var colNum = 0
    private var dis = 0
    private var colorArray3d: Array<Array<FloatArray>> = arrayOf()

    private var colLen = 0
    private var selectedRow = 0
    private var selectedCol = 0
    private var selectedRectF = RectF()
    private var selectedRectShow = false

    private var bmpRectF = RectF()
    private var roundSelectedRectF = RectF()

    private var coloList: ArrayList<ColorfulBean> = arrayListOf()
    fun setParam(
        startPoint: PointF,
        row: Int,
        col: Int,
        dis: Int,
        colorArray3d: Array<Array<FloatArray>>
    ) {
        this.startPoint = startPoint
        rowNum = row
        colNum = col
        this.dis = dis
        this.colorArray3d = colorArray3d
        //
        invalidate()
    }

    fun updateSelected(
        color: Int
    ) {
        val selectedBean = coloList.find { it.colorData == color }
        Log.e(TAG, "updateSelected: size=${coloList.size} selectedBean=$selectedBean")
        selectedBean?.let {
            this.selectedRow = selectedBean.rowIndex
            this.selectedCol = selectedBean.colIndex
            //
            invalidate()
        }

    }


    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event == null) return super.onTouchEvent(event)
        //
        val actionMask = event.action and MotionEvent.ACTION_MASK
        when (actionMask) {
//        when(event.action){
            MotionEvent.ACTION_DOWN -> {
                dealEvent(event.x, event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                Log.e("TAG", "qqqonTouchEvent: event.x=${event.x} colIndex=${event.y}")
                return dealEvent(event.x, event.y)
            }

            MotionEvent.ACTION_UP -> {

            }

        }
        return super.onTouchEvent(event)
    }

    private fun dealEvent(x: Float, y: Float): Boolean {
        for (coloBean in coloList) {
            val rowIndex = coloBean.rowIndex
            val colIndex = coloBean.colIndex
            val rectF = coloBean.rectF
            val colorData = coloBean.colorData
            if (rectF.contains(x, y)) {
                if (selectedRow == rowIndex && selectedCol == colIndex) {
                    return false
                }
                selectedRow = rowIndex
                selectedCol = colIndex
                //
                selectedRectShow = true
                invalidate()
                Log.e("TAG", "qqqonTouchEvent: rowIndex=$rowIndex colIndex=$colIndex")
                postDelayed({
                    selectedRectShow = false
                    invalidate()
                }, 1_000)
                //
                listener?.invoke(rowIndex, colIndex, colorData)
            }
        }
        return false
    }

    private var listener: ((rowIndex: Int, colIndex: Int, color: Int) -> Unit)? = null
    fun setColorListener(colorListener: ((rowIndex: Int, colIndex: Int, color: Int) -> Unit)?) {
        listener = colorListener
    }
}

