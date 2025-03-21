package com.hik.viewer.ui.colorful

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import com.hikvision.f2module.R
import java.util.Stack
import java.util.Vector
import kotlin.math.abs

/**
 * Created by zhufangquan on 2024/3/7.
 */
class ColorfulMoveView : View {
    companion object {
        private const val TAG = "ColorfulMoveView"
        const val COLOR_MAX_INT = 256
    }

    constructor(context: Context?) : super(context) {
//        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
//        init()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
//        init()
    }

    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
//        init()
    }

    private lateinit var paintText: Paint
    private lateinit var paint: Paint
    private lateinit var paintTest: Paint
    private lateinit var paintFrame: Paint

    //
    private lateinit var path: Path


    lateinit var bmpPseudo: Bitmap
    lateinit var bmpLump: Bitmap
    lateinit var bmpLumpSel: Bitmap
    private var bmpPseudoRectF = RectF()
    private var pseudoFrameRectF = RectF()

    private var bmpLumpRectFMap: MutableMap<Int, RectF> = mutableMapOf()
    private var coloLumpRectF = RectF()
    fun init() {
        paintText = Paint()
        paintText.style = Paint.Style.FILL_AND_STROKE
        paintText.isAntiAlias = true
        paintText.textSize = 40F
        paintText.color = Color.WHITE
//        paintText.strokeWidth = 5F

        paint = Paint()
        paint.isAntiAlias = true;
//        paint.style = Paint.Style.FILL_AND_STROKE
        paint.style = Paint.Style.FILL
//        paint.color = Color.RED
//        paint.strokeWidth = 5F
        //
//        path = Path()
        paintFrame = Paint()
        paintFrame.isAntiAlias = true
        paintFrame.style = Paint.Style.STROKE
        paintFrame.color = Color.WHITE
        paintFrame.strokeWidth = 3F

        paintTest = Paint()
        paintTest.style = Paint.Style.STROKE
        paintTest.isAntiAlias = true
        paintTest.color = Color.RED
        paintTest.strokeWidth = 1F
        //
//        bmpPseudo = BitmapFactory.decodeResource(resources, R.drawable.test_wc)
        //
        bmpLump = BitmapFactory.decodeResource(resources, R.drawable.point_nor)
        bmpLumpSel = BitmapFactory.decodeResource(resources, R.drawable.point_sel)

    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (!::paintText.isInitialized) {
            return
        }
        setMeasuredDimension(
            getMeasureW(suggestedMinimumWidth, widthMeasureSpec),
            getMeasureH(suggestedMinimumHeight, heightMeasureSpec)
        )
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


    private fun getMeasureH(height: Int, measureSpec: Int): Int {
        val specMode = MeasureSpec.getMode(measureSpec)
        val specSize = MeasureSpec.getSize(measureSpec)
        return when (specMode) {
            MeasureSpec.UNSPECIFIED -> {
                height
            }

            MeasureSpec.AT_MOST -> {
                val textHeight = abs(paintText.ascent() + paintText.descent())
                paddingTop + paddingBottom + (textPaddingTop + textHeight + textPaddingBottom).toInt() + bmpPseudo.height + bmpLump.height
            }

            MeasureSpec.EXACTLY -> {
                specSize
            }

            else -> {
                height
            }
        }
    }


    private val textPaddingTop = 20F
    private val textPaddingBottom = 20F
    private val textPaddingStart = 0F
    private val textPaddingEnd = 0F
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!::paintText.isInitialized) {
            return
        }
        // 文字宽
        val startTextWidth = paintText.measureText(startText)
        val endTextWidth = paintText.measureText(endText)
        val textHeight = abs(paintText.ascent() + paintText.descent())
        val baseLineY = abs(paintText.ascent() + paintText.descent()) / 2
        canvas?.drawText(
            startText,
            0F + 1.0F * bmpLump.width / 2 + textPaddingStart,
            textPaddingTop + textHeight,
            paintText
        )
        canvas?.drawText(
            endText,
            this.width - 1.0F * bmpLump.width / 2 - endTextWidth - textPaddingEnd,
            textPaddingTop + textHeight,
            paintText
        )
//        val testRectF = RectF(
//            this.width - 1.0F * bmpLump.width / 2 - endTextWidth,
//            0f,
//            this.width - 1.0F * bmpLump.width / 2 + textPaddingSE + textPaddingSE,
//            textPaddingTB + textPaddingTB
//        )
//        testRectF.inset(1F,1F)
//        canvas?.drawRect(testRectF, paintTest)
//        val bmpPseudoWidth = 1.0F * bmpPseudo.width
        val textBottom = textPaddingTop + textHeight + textPaddingBottom
        val bmpPseudoWidth = 1.0F * this.width
        bmpPseudoRectF.set(
            0F + 1.0F * bmpLump.width / 2,
            textBottom,
            1.0F * bmpPseudoWidth - 1.0F * bmpLump.width / 2,
            textBottom + 1.0F * bmpPseudo.height
        )
        pseudoFrameRectF.set(bmpPseudoRectF)
        //
        val offset = paintFrame.strokeWidth / 2
        bmpPseudoRectF.inset(offset, offset)
        //
        canvas?.drawBitmap(bmpPseudo, null, bmpPseudoRectF, null)
        //
        canvas?.drawRect(pseudoFrameRectF, paintFrame)

//        var bmpLumpRectFList: MutableList<Pair<RectF, Boolean>> = mutableListOf()
        for (i in colorfulMoveList.indices) {
            val movBean = colorfulMoveList[i]
            val ratio = movBean.ratio
            val colorData = movBean.colorData
            val selected = movBean.selected
            paint.color = colorData

            val left =
                bmpPseudoRectF.left - 1.0F * bmpLump.width / 2 + bmpPseudoRectF.width() * ratio
            //
            var bmpLumpRectF = bmpLumpRectFMap[i]
            if (bmpLumpRectF == null) {
                bmpLumpRectF = RectF()
                bmpLumpRectFMap[i] = bmpLumpRectF
            }
            bmpLumpRectF.set(
                left,
                bmpPseudoRectF.bottom,
                left + bmpLump.width,
                bmpPseudoRectF.bottom + bmpLump.height
            )
            if (selected) {
                canvas?.drawBitmap(bmpLumpSel, null, bmpLumpRectF, null)
            } else {
                canvas?.drawBitmap(bmpLump, null, bmpLumpRectF, null)
            }
            //add!!!
            movBean.rectF = bmpLumpRectF

            val fixS = 1
            coloLumpRectF.set(
                bmpLumpRectF.left,
                bmpLumpRectF.bottom - bmpLumpRectF.width() + fixS,
                bmpLumpRectF.right,
                bmpLumpRectF.bottom + fixS
            )
            coloLumpRectF.inset(6F, 6F)
            canvas?.drawOval(coloLumpRectF, paint)

        }


//        for (coloBean in coloList) {
//            val row = coloBean.rowIndex
//            val col = coloBean.colIndex
////            val colSize = coloList.size / coloBean.rowIndex
////            val index = row * colSize + col
//            val rectF = coloBean.rectF
//            val colorData = coloBean.colorData
//            paint.color = colorData
//            canvas?.drawRect(rectF, paint)
//            //
//            if (selectedRow == row && selectedCol == col) {
//                selectedRectF.set(rectF)
//                val offset = paintFrame.strokeWidth / 2
//                selectedRectF.inset(offset, offset)
//                canvas?.drawRoundRect(selectedRectF, 1F, 1F, paintFrame)
//                //
//                val bmp = BitmapFactory.decodeResource(resources, R.drawable.selected_color)
//                val bmpLeft = selectedRectF.left + selectedRectF.width() / 2 - bmp.width / 2
//                val bmpTop = selectedRectF.top - bmp.height
//                val bmpRight = selectedRectF.right - selectedRectF.width() / 2 + bmp.width / 2
//                val bmpRectF = RectF(bmpLeft, bmpTop, bmpRight, selectedRectF.top)
//                //
//                //
////                val offsets = 20F / 2
//                val selectedRectF = RectF()
//                selectedRectF.set(bmpRectF)
//                selectedRectF.bottom = selectedRectF.bottom - 10F
////                selectedRectF.inset(offsets, offsets)
//                canvas?.drawRoundRect(selectedRectF, 10F, 10F, paint)
//                //
//                canvas?.drawBitmap(bmp, null, bmpRectF, null)
//
//            }
//        }
    }

    private var startText: String = "Min"
    private var endText: String = "Max"
    private var colorfulMoveList: Stack<ColorfulMoveBean> = Stack()
    fun refreshDataList(dataList: Vector<ColorfulMoveBean>) {
        this.colorfulMoveList.clear()
        this.colorfulMoveList.addAll(dataList)
        //
        dealData()
        invalidate()
    }

    fun getDataList(): Vector<ColorfulMoveBean> {
        return Vector(this.colorfulMoveList)
    }

    private fun dealData() {
        val dataList = getDataList()
        dataList.sortBy { it.ratio } //按比例排序 !!!!
        //    val pointNumArr = arrayOf(150, 106) //二段
        var count = 0
        val pointNumArr: Array<Int> = Array(dataList.size - 1) { 0 }
        for (i in pointNumArr.indices) {
            val disP = dataList[i + 1].ratio - dataList[i].ratio
            val disZ = (disP * COLOR_MAX_INT+0.5).toInt()
            pointNumArr[i] = disZ
            //
            count += disZ
        }
        if (count != COLOR_MAX_INT) {
            //修正
            val lastPointNum = pointNumArr[pointNumArr.size - 1]
            pointNumArr[pointNumArr.size - 1] = lastPointNum - (count - COLOR_MAX_INT)
        }
        //
//    val rgb1 = Color.rgb(0, 0, 100)
//    val rgb2 = Color.rgb(230, 255, 8)
//    val rgb3 = Color.rgb(0, 255, 255)
//    val rgbArr = arrayOf(rgb1, rgb2, rgb3) //二段
        val rgbArr: Array<Int> = Array(dataList.size) { 0 }
        dataList.forEachIndexed { index, movBean ->
            rgbArr[index] = movBean.colorData
        }
        val bmpRgbPoint = RGBHelper.getBmpFromRgbPoint(pointNumArr, rgbArr, 50)
        val bmp = bmpRgbPoint.first
        bmp?.let {
            bmpPseudo = bmp
        }
        //
        val movBeanSelectedItemPos: Int
        val colorfulMoveBeanSelectedItem: ColorfulMoveBean
        for ((index, colorfulMoveBean) in dataList.withIndex()) {
            Log.e(
                TAG,
                "dealData: index=$index selected=${colorfulMoveBean.selected} colorData=${colorfulMoveBean.colorData} "
            )
            if (colorfulMoveBean.selected) {
                movBeanSelectedItemPos = index
                colorfulMoveBeanSelectedItem = colorfulMoveBean
                onSelectedListener?.invoke(movBeanSelectedItemPos, colorfulMoveBeanSelectedItem)
                break
            }
        }
    }

    private val touchSlop = 8
    var downX = 0F
    var downY = 0F

    //    lateinit var downMovBean: MovBean
    var downColorfulMoveBean: ColorfulMoveBean? = null

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event == null) return super.onTouchEvent(event)
        //
        val actionMask = event.action and MotionEvent.ACTION_MASK
        when (actionMask) {
//        when(event.action){
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                //
                var hasCanMoveSelectedItem = false
                for (movBean in colorfulMoveList) {
                    val rectF = movBean.rectF
                    if (rectF.contains(event.x, event.y) && movBean.canMove) {
                        hasCanMoveSelectedItem = true
                        break
                    }
                }
                var colorfulMoveBeanSelectedItem: ColorfulMoveBean? = null
                var movBeanSelectedItemPos = -1
                for (i in colorfulMoveList.indices) {
                    val movBean = colorfulMoveList[i]
                    val rectF = movBean.rectF
                    if (rectF.contains(event.x, event.y)) {
                        if (hasCanMoveSelectedItem) {
                            if (movBean.canMove) {
                                colorfulMoveBeanSelectedItem = movBean
                                movBeanSelectedItemPos = i
                                break  //
                            }
                        } else {
                            colorfulMoveBeanSelectedItem = movBean
                            movBeanSelectedItemPos = i
                            break  //
                        }
                    }
                }
                if (colorfulMoveBeanSelectedItem != null) {
                    colorfulMoveList.forEach { it.selected = false }
                    colorfulMoveBeanSelectedItem.selected = true
                    downColorfulMoveBean = colorfulMoveBeanSelectedItem
                    onSelectedListener?.invoke(movBeanSelectedItemPos, colorfulMoveBeanSelectedItem)
                    //
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - downX
                val dy = event.y - downY
                //
                downColorfulMoveBean?.let { downMovBean ->
                    if (downMovBean.canMove) {
                        colorfulMoveList.remove(downMovBean)
                        //
                        val rectF = downMovBean.rectF
//                    if (rectF.contains(event.x, event.y)) {
                        var newLeft = rectF.left + dx
                        val lumpRectWidth = rectF.width()
                        if (newLeft < bmpPseudoRectF.left - lumpRectWidth / 2) {
                            newLeft = bmpPseudoRectF.left - lumpRectWidth / 2
                        }
                        if (newLeft > bmpPseudoRectF.right - lumpRectWidth / 2) {
                            newLeft = bmpPseudoRectF.right - lumpRectWidth / 2
                        }
                        rectF.left = newLeft
                        rectF.right = newLeft + lumpRectWidth
//                   val left = bmpPseudoRectF.left - 1.0F * bmpLump.width / 2 + bmpPseudoRectF.width() * pset
                        downMovBean.ratio = newLeft / bmpPseudoRectF.width()
                        Log.d(TAG, "onTouchEvent:ratio  ${downMovBean.ratio}")
                        checkColorRatio(downMovBean)
//                  (rectF.left - (bmpPseudoRectF.left - 1.0F * bmpLump.width / 2)) / bmpPseudoRectF.width()
                        //
                        colorfulMoveList.add(downMovBean)
                        //
                        dealData() //滑动的时候更新伪彩条
                        invalidate()
//                    return true
//                    }
                    }
                }
                downX = event.x
                downY = event.y
                return true
            }

            MotionEvent.ACTION_UP -> {
                downX = 0F
                downY = 0F
                //
                downColorfulMoveBean = null
            }

        }
        return super.onTouchEvent(event)
    }

    private fun checkColorRatio(downMovBean:ColorfulMoveBean){
        if (downMovBean.ratio>1F){
            downMovBean.ratio=1F
        }
        colorfulMoveList.find { it.ratio==downMovBean.ratio }?.let {
            downMovBean.ratio-=0.0000001F
            checkColorRatio(downMovBean)
        }
    }


    private var onSelectedListener: ((index: Int, colorfulMoveBean: ColorfulMoveBean) -> Unit)? =
        null

    fun setOnSelectedListener(selectedListener: ((index: Int, colorfulMoveBean: ColorfulMoveBean) -> Unit)?) {
        onSelectedListener = selectedListener
    }

}

