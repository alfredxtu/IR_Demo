package com.hik.viewer.hikmob.widget.region

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.util.Size
import android.view.MotionEvent
import android.view.View
import com.hik.library.tool.SizeTool
import com.hikvision.f2module.region.RegionShowLayout.Companion.EDGE_OFFSET_SIZE
import kotlin.math.abs
import kotlin.math.min

/**
 * Created by zhufangquan on 2024/3/25.
 */
class BoxView : View {
    companion object {
        private const val TAG = "BoxView"
        private val TOUCH_AREA_WID = SizeTool.dp2px(36)
        private const val BOX_LENGTH_MIN = 25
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


    private lateinit var paintTest: Paint
    private var touchDisWid = 0F
    private var touchDisHei = 0F

    private var TOUCH_NONE = 0
    private var TOUCH_LEFT_TOP = 1
    private var TOUCH_TOP_RIGHT = 2
    private var TOUCH_RIGHT_BOTTOM = 3
    private var TOUCH_BOTTOM_LEFT = 4
    private var TOUCH_CENTER = 5
    private var TOUCH_LEFT = 6
    private var TOUCH_TOP = 7
    private var TOUCH_RIGHT = 8
    private var TOUCH_BOTTOM = 9
    private var touchArea = TOUCH_NONE

    //
    private var touchRectLeftTop = RectF()
    private var touchRectTopRight = RectF()
    private var touchRectRightBottom = RectF()
    private var touchRectBottomLeft = RectF()
    private var touchRectLeft = RectF()
    private var touchRectTop = RectF()
    private var touchRectRight = RectF()
    private var touchRectBottom = RectF()
    private var touchRectCenter = RectF()


    //box
    private lateinit var paintBox: Paint //画框
    private lateinit var paintBoxDot: Paint //画框的四个端点
    private var boxRect = RectF()
    private var LINE_WIDTH = 6 //线的宽度
    private var LINE_DOT_WID = 26 //线上点的宽度


    //
    private var boxLengthMin = 0 //线的最小长度
//    private var lineDirectLR_Reverse = false
//    private var lineDirectTB_Reverse = false


    private fun init() {
        paintTest = Paint()
        paintTest.isAntiAlias = true
        paintTest.style = Paint.Style.FILL_AND_STROKE
        paintTest.color = Color.BLUE
        paintTest.strokeWidth = 2F

        //
        paintBox = Paint()
        paintBox.isAntiAlias = true
        paintBox.style = Paint.Style.STROKE
        paintBox.color = Color.parseColor("#B3B3B3")
        paintBox.strokeWidth = LINE_WIDTH.toFloat()

        paintBoxDot = Paint()
        paintBoxDot.isAntiAlias = true
        paintBoxDot.style = Paint.Style.STROKE
        paintBoxDot.color = Color.parseColor("#1075E4")
        paintBoxDot.strokeWidth = LINE_DOT_WID.toFloat()
        paintBoxDot.strokeCap = Paint.Cap.ROUND


    }

    private var canOutWid = 0
    private var canOutHei = 0

    private fun refreshSize(wid: Float, hei: Float) {
        //设定可触摸区域
        touchDisWid = 1.0F * TOUCH_AREA_WID / 2
        touchDisHei = 1.0F * TOUCH_AREA_WID / 2

        val offsetSize = EDGE_OFFSET_SIZE //边缘限制
        canOutWid = LINE_DOT_WID / 2 + min(paddingStart, paddingEnd) - offsetSize
        canOutHei = LINE_DOT_WID / 2 + min(paddingTop, paddingBottom) - offsetSize

        //设定线的启动和终点---以view为基准
        //
        boxRect.set(
            0F + LINE_DOT_WID / 2 + paddingStart,
            0F + LINE_DOT_WID / 2 + paddingTop,
            wid - LINE_DOT_WID / 2 - paddingEnd,
            hei - LINE_DOT_WID / 2 - paddingBottom
        )

        touchRectLeftTop.set(
            boxRect.left - touchDisWid,
            boxRect.top - touchDisHei,
            boxRect.left + touchDisWid,
            boxRect.top + touchDisHei
        )
        touchRectTopRight.set(
            boxRect.right - touchDisWid,
            boxRect.top - touchDisHei,
            boxRect.right + touchDisWid,
            boxRect.top + touchDisHei
        )
        touchRectRightBottom.set(
            boxRect.right - touchDisWid,
            boxRect.bottom - touchDisHei,
            boxRect.right + touchDisWid,
            boxRect.bottom + touchDisHei
        )
        touchRectBottomLeft.set(
            boxRect.left - touchDisWid,
            boxRect.bottom - touchDisHei,
            boxRect.left + touchDisWid,
            boxRect.bottom + touchDisHei
        )

        touchRectLeft.set(
            boxRect.left - touchDisWid,
            boxRect.top + touchDisHei,
            boxRect.left + touchDisWid,
            boxRect.bottom - touchDisHei
        )
        touchRectTop.set(
            boxRect.left + touchDisWid,
            boxRect.top - touchDisHei,
            boxRect.right - touchDisWid,
            boxRect.top + touchDisHei
        )
        touchRectRight.set(
            boxRect.right - touchDisWid,
            boxRect.top + touchDisHei,
            boxRect.right + touchDisWid,
            boxRect.bottom - touchDisHei
        )
        touchRectBottom.set(
            boxRect.left + touchDisWid,
            boxRect.bottom - touchDisHei,
            boxRect.right - touchDisWid,
            boxRect.bottom + touchDisHei
        )


        touchRectCenter.set(
            boxRect.left + touchDisWid,
            boxRect.top + touchDisHei,
            boxRect.right - touchDisWid,
            boxRect.bottom - touchDisHei
        )

    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        //
        val wid =
            this.paddingStart + LINE_DOT_WID / 2 + boxRegionSize.width + LINE_DOT_WID / 2 + this.paddingEnd
        val hei =
            this.paddingTop + LINE_DOT_WID / 2 + boxRegionSize.height + LINE_DOT_WID / 2 + this.paddingBottom
        setMeasuredDimension(wid, hei)

        refreshSize(measuredWidth.toFloat(), measuredHeight.toFloat())
        //
//        lineLengthMin = (1.0F / 4 * min(measuredWidth, measuredHeight)).toInt()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        refreshSize(w.toFloat(), h.toFloat())

        val xxx = getBoxRegionRect()
        Log.e(TAG, "onSizeChanged: zfq xxx=$xxx")
        onMoveOrSizeChangeListener?.invoke(xxx)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!regionShow) {
            Log.e(TAG, "onDraw: 不显示内容")
            return
        }
//        canvas.drawColor(Color.YELLOW)
////
//        paintTest.color = Color.CYAN
//        canvas.drawRect(touchRectLeftTop, paintTest)
//        paintTest.color = Color.GRAY
//        canvas.drawRect(touchRectTopRight, paintTest)
//        paintTest.color = Color.BLACK
//        canvas.drawRect(touchRectRightBottom, paintTest)
//        paintTest.color = Color.DKGRAY
//        canvas.drawRect(touchRectBottomLeft, paintTest)
//        paintTest.color = Color.RED
//        canvas.drawRect(touchRectCenter, paintTest)
//
//        paintTest.color = Color.GREEN
//        canvas.drawRect(touchRectLeft, paintTest)
//        paintTest.color = Color.BLUE
//        canvas.drawRect(touchRectTop, paintTest)
//        paintTest.color = Color.MAGENTA
//        canvas.drawRect(touchRectRight, paintTest)
//        paintTest.color = Color.WHITE
//        canvas.drawRect(touchRectBottom, paintTest)

        //
        canvas.drawRect(boxRect, paintBox)

        if (operatePointShow) {
//        paintBoxDot.color = Color.BLUE
            canvas.drawPoint(
                boxRect.left,
                boxRect.top,
                paintBoxDot
            )
//        paintBoxDot.color = Color.GREEN
            canvas.drawPoint(
                boxRect.right,
                boxRect.top,
                paintBoxDot
            )
//        paintBoxDot.color = Color.DKGRAY
            canvas.drawPoint(
                boxRect.right,
                boxRect.bottom,
                paintBoxDot
            )
//        paintBoxDot.color = Color.CYAN
            canvas.drawPoint(
                boxRect.left,
                boxRect.bottom,
                paintBoxDot
            )
        }

//        paintBoxDot.color = Color.BLUE
//        canvas.drawPoint(
//            boxDotLeftTop.x,
//            boxDotLeftTop.y,
//            paintBoxDot
//        )
//        paintBoxDot.color = Color.GREEN
//        canvas.drawPoint(
//            boxDotBottomLeft.x,
//            boxDotBottomLeft.y,
//            paintBoxDot
//        )

    }

    private var downPoint = Point()
    private var lastPoint = Point()

    private var originViewRect = Rect()
    private var newViewRect = Rect()

//    private var downLineDirectLR_Reverse = false
//    private var downLineDirectTB_Reverse = false

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downPoint.set(event.rawX.toInt(), event.rawY.toInt())
                lastPoint.set(event.rawX.toInt(), event.rawY.toInt())
                //
                originViewRect.set(this.left, this.top, this.right, this.bottom)
                Log.e(TAG, "onTouchEvent: ori=$originViewRect")
                //init
                newViewRect.set(this.left, this.top, this.right, this.bottom)
                //
//                downLineDirectLR_Reverse = lineDirectLR_Reverse
//                downLineDirectTB_Reverse = lineDirectTB_Reverse

                dealDown(event)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val disX = event.rawX.toInt() - downPoint.x
                val disY = event.rawY.toInt() - downPoint.y
                val diffX = event.rawX.toInt() - lastPoint.x
                val diffY = event.rawY.toInt() - lastPoint.y
                if ((abs(disX) > 10 || abs(disY) > 10) && regionShow) { //regionShow!!!
                    if (touchArea == TOUCH_LEFT_TOP) {
                        changeLeft(disX)
                        changeTop(disY)
                    } else if (touchArea == TOUCH_TOP_RIGHT) {
                        changeTop(disY)
                        changeRight(disX)
                    } else if (touchArea == TOUCH_RIGHT_BOTTOM) {
                        changeRight(disX)
                        changeBottom(disY)
                    } else if (touchArea == TOUCH_BOTTOM_LEFT) {
                        changeBottom(disY)
                        changeLeft(disX)
                    } else if (touchArea == TOUCH_LEFT) {
                        changeLeft(disX)
                    } else if (touchArea == TOUCH_TOP) {
                        changeTop(disY)
                    } else if (touchArea == TOUCH_RIGHT) {
                        changeRight(disX)
                    } else if (touchArea == TOUCH_BOTTOM) {
                        changeBottom(disY)
                    } else if (touchArea == TOUCH_CENTER) {
                        newViewRect.left = originViewRect.left + disX
                        newViewRect.top = originViewRect.top + disY
                        newViewRect.right = originViewRect.right + disX
                        newViewRect.bottom = originViewRect.bottom + disY
                    }
                    //
                    val parentView = this.parent as View
                    if (newViewRect.left < parentView.left - canOutWid) {
                        newViewRect.left = parentView.left - canOutWid
                        newViewRect.right = this.width - canOutWid
                    }
                    if (newViewRect.top < parentView.top - canOutHei) {
                        newViewRect.top = parentView.top - canOutHei
                        newViewRect.bottom = this.height - canOutHei
                    }
                    if (newViewRect.right > parentView.right + canOutWid) {
                        newViewRect.right = parentView.right + canOutWid
                        newViewRect.left = parentView.right + canOutWid - this.width
                    }
                    if (newViewRect.bottom > parentView.bottom + canOutHei) {
                        newViewRect.bottom = parentView.bottom + canOutHei
                        newViewRect.top = parentView.bottom + canOutHei - this.height
                    }
                    //
                    this.left = newViewRect.left
                    this.top = newViewRect.top
                    this.right = newViewRect.right
                    this.bottom = newViewRect.bottom
//                    this.layout(newViewRect.left,newViewRect.top,newViewRect.right,newViewRect.bottom)
                    //
                    onRegionViewMoveListener?.invoke(this)
                }
                //
                lastPoint.set(event.rawX.toInt(), event.rawY.toInt())
            }

            MotionEvent.ACTION_UP -> {
                val disX = event.rawX.toInt() - downPoint.x
                val disY = event.rawY.toInt() - downPoint.y
                if (abs(disX) <= 10 && abs(disY) <= 10) {
//                    callOnClick()
                    performClick()
                }
                //
                onRegionViewUpListener?.invoke(this)
                //
                downPoint.set(0, 0)
                lastPoint.set(0, 0)
//                downLineDirectLR_Reverse = false
//                downLineDirectTB_Reverse = false
                touchArea = TOUCH_NONE
            }
        }

        return super.onTouchEvent(event)
    }

    private fun changeLeft(disX: Int) {
        Log.e(TAG, "changeLeft: disX=$disX")
        newViewRect.left = originViewRect.left + disX
        //
        val paddingHor = paddingStart + paddingEnd
        if (newViewRect.left > originViewRect.right - LINE_DOT_WID - paddingHor) {
            newViewRect.left = originViewRect.right - LINE_DOT_WID - paddingHor
            newViewRect.right = originViewRect.left + disX + LINE_DOT_WID + paddingHor
        }
    }

    private fun changeTop(disY: Int) {
        newViewRect.top = originViewRect.top + disY
        //
        val paddingVer = paddingTop + paddingBottom
        if (newViewRect.top > originViewRect.bottom - LINE_DOT_WID - paddingVer) {
            newViewRect.top = originViewRect.bottom - LINE_DOT_WID - paddingVer
            newViewRect.bottom = originViewRect.top + disY + LINE_DOT_WID + paddingVer
        }
    }

    private fun changeRight(disX: Int) {
        Log.e(TAG, "changeRight: disX=$disX")
        newViewRect.right = originViewRect.right + disX
        //
        val paddingHor = paddingStart + paddingEnd
        if (newViewRect.right < originViewRect.left + LINE_DOT_WID + paddingHor) {
            newViewRect.right = originViewRect.left + LINE_DOT_WID + paddingHor
            newViewRect.left = originViewRect.right + disX - LINE_DOT_WID - paddingHor
        }
    }

    private fun changeBottom(disY: Int) {
        Log.e(TAG, "changeBottom: disY=$disY")
        newViewRect.bottom = originViewRect.bottom + disY
        //
        val paddingVer = paddingTop + paddingBottom
        if (newViewRect.bottom < originViewRect.top + LINE_DOT_WID + paddingVer) {
            newViewRect.bottom = originViewRect.top + LINE_DOT_WID + paddingVer
            newViewRect.top = originViewRect.bottom + disY - LINE_DOT_WID - paddingVer
        }
    }

    private fun dealDown(event: MotionEvent) {
        val eventX = event.x
        val eventY = event.y
        val wid = this.width
        val hei = this.height

//        if (x > 0 - TOUCH_DIS && x < 0 + TOUCH_DIS &&
//            y > 0 - TOUCH_DIS && y < 0 + TOUCH_DIS
//        ) {
//            touchW = TOUCH_LEFT_TOP
//            Log.e(TAG, "dealDown: TOUCH_LEFT_TOP")
//        } else if (x > w - TOUCH_DIS && x < w + TOUCH_DIS &&
//            y > 0 - TOUCH_DIS && y < 0 + TOUCH_DIS
//        ) {
//            touchW = TOUCH_TOP_RIGHT
//            Log.e(TAG, "dealDown: TOUCH_TOP_RIGHT")
//        } else if (x > w - TOUCH_DIS && x < w + TOUCH_DIS &&
//            y > h - TOUCH_DIS && h < h + TOUCH_DIS
//        ) {
//            touchW = TOUCH_RIGHT_BOTTOM
//            Log.e(TAG, "dealDown: TOUCH_RIGHT_BOTTOM")
//        } else if (x > 0 - TOUCH_DIS && x < 0 + TOUCH_DIS &&
//            y > h - TOUCH_DIS && y < h + TOUCH_DIS
//        ) {
//            touchW = TOUCH_BOTTOM_LEFT
//            Log.e(TAG, "dealDown: TOUCH_BOTTOM_LEFT")
//        } else if (x > 0 + TOUCH_DIS && x < w - TOUCH_DIS &&
//            y > 0 + TOUCH_DIS && y < h - TOUCH_DIS
//        ) {
//            touchW = TOUCH_CENTER
//            Log.e(TAG, "dealDown: TOUCH_CENTER")
//        }

        if (touchRectLeftTop.contains(eventX, eventY)) {
            touchArea = TOUCH_LEFT_TOP
            Log.e(TAG, "dealDown: TOUCH_LEFT_TOP")
        } else if (touchRectTopRight.contains(eventX, eventY)) {
            touchArea = TOUCH_TOP_RIGHT
            Log.e(TAG, "dealDown: TOUCH_TOP_RIGHT")
        } else if (touchRectRightBottom.contains(eventX, eventY)) {
            touchArea = TOUCH_RIGHT_BOTTOM
            Log.e(TAG, "dealDown: TOUCH_RIGHT_BOTTOM")
        } else if (touchRectBottomLeft.contains(eventX, eventY)) {
            touchArea = TOUCH_BOTTOM_LEFT
            Log.e(TAG, "dealDown: TOUCH_BOTTOM_LEFT")
        } else if (touchRectLeft.contains(eventX, eventY)) {
            touchArea = TOUCH_LEFT
            Log.e(TAG, "dealDown: TOUCH_LEFT")
        } else if (touchRectTop.contains(eventX, eventY)) {
            touchArea = TOUCH_TOP
            Log.e(TAG, "dealDown: TOUCH_TOP")
        } else if (touchRectRight.contains(eventX, eventY)) {
            touchArea = TOUCH_RIGHT
            Log.e(TAG, "dealDown: TOUCH_RIGHT")
        } else if (touchRectBottom.contains(eventX, eventY)) {
            touchArea = TOUCH_BOTTOM
            Log.e(TAG, "dealDown: TOUCH_BOTTOM")
        } else if (touchRectCenter.contains(eventX, eventY)) {
            touchArea = TOUCH_CENTER
            Log.e(TAG, "dealDown: TOUCH_CENTER")
        }
    }

    fun getBoxRegionRect(): Rect {
        val boxRegionRect = Rect(
            this.left + paddingStart,
            this.top + paddingTop,
            this.right - paddingEnd,
            this.bottom - paddingBottom
        )
        return boxRegionRect
    }

    fun getStartEndPoints(): Pair<Point, Point> {
        val start = Point()
        val end = Point()
        start.set(
            this.left + paddingStart + LINE_DOT_WID / 2,
            this.top + paddingTop + LINE_DOT_WID / 2
        )
        end.set(
            this.right - paddingEnd - LINE_DOT_WID / 2,
            this.bottom - paddingBottom - LINE_DOT_WID / 2
        )
        return Pair(start, end)
    }

    private var onRegionViewMoveListener: ((view: View) -> Unit)? = null
    fun setOnRegionViewMoveListener(listener: ((view: View) -> Unit)? = null) {
        onRegionViewMoveListener = listener
    }

    private var onRegionViewUpListener: ((view: View) -> Unit)? = null
    fun setOnRegionViewUpListener(listener: ((view: View) -> Unit)? = null) {
        onRegionViewUpListener = listener
    }

    private var onMoveOrSizeChangeListener: ((boxRegionRect: Rect) -> Unit)? = null
    fun setOnRegionViewSizeChangeListener(listener: ((boxRegionRect: Rect) -> Unit)? = null) {
        onMoveOrSizeChangeListener = listener
    }

    private var boxRegionSize = Size(0, 0)
    fun setBoxRegionSize(boxRegionSize: Size) {
        this.boxRegionSize = boxRegionSize
    }

    fun getBoxDotWid(): Int {
        return LINE_DOT_WID
    }


    private var regionShow = false
    fun setRegionShow(regionShow: Boolean) {
        this.regionShow = regionShow
        invalidate()
    }


    private var operatePointShow = false
    fun setOperatePointShow(operatePointShow: Boolean) {
        this.operatePointShow = operatePointShow
        invalidate()
    }


//    private var operateViewShow = false
//    fun setOperateViewShow(operateViewShow: Boolean) {
//        this.operateViewShow = operateViewShow
//        invalidate()
//    }
}