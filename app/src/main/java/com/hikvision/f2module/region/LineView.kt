package com.hikvision.f2module.region

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.util.Size
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.hik.library.tool.SizeTool
import com.hikvision.f2module.region.RegionShowLayout.Companion.EDGE_OFFSET_SIZE
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Created by zhufangquan on 2024/4/2.
 */
class LineView : View {
    companion object {
        private const val TAG = "LineView"
        private val TOUCH_AREA_WID = SizeTool.dp2px(48)
        private const val LINE_LENGTH_MIN = 25
        private const val touchRectLineCenterListMax = 20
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


    private var touchDisWid = 0F
    private var touchDisHei = 0F

    private var TOUCH_NONE = 0
    private var TOUCH_LINE_START = 1
    private var TOUCH_LINE_END = 2
    private var TOUCH_LINE_CENTER = 3
    private var touchArea = TOUCH_NONE

    //
    private var touchRectLineStart = RectF()
    private var touchRectLineEnd = RectF()

    //    private var touchRectLineCenter = RectF()
    private var touchRectLineCenterList: MutableList<RectF> = mutableListOf()

    private var nameBgRect = RectF()
    private var nameTextCenterX = 0F
    private var nameTextBaselineY = 0F

    //line
    private lateinit var paintLine: Paint //画线
    private lateinit var paintLineDot: Paint //画线的两个端点
    private lateinit var paintNameBg: Paint
    private lateinit var paintText: Paint
    private lateinit var paintTest: Paint
    private var lineDotStart = PointF() //线的起点坐标
    private var lineDotEnd = PointF() //线的终点坐标
    private var LINE_WIDTH = 6 //线的宽度
    private var LINE_DOT_WID = 26 //线上点的宽度


    //
    private var lineLengthMin = 100 //线的最小长度
    private var lineDirectLR_Reverse = false
    private var lineDirectTB_Reverse = false


    private var canOutWid = 0
    private var canOutHei = 0
    private fun init() {
        //
        paintLine = Paint()
        paintLine.isAntiAlias = true
        paintLine.style = Paint.Style.STROKE
        paintLine.color = Color.parseColor("#B3B3B3")
        paintLine.strokeWidth = LINE_WIDTH.toFloat()

        paintLineDot = Paint()
        paintLineDot.isAntiAlias = true
        paintLineDot.style = Paint.Style.STROKE
        paintLineDot.color = Color.parseColor("#1075E4")
        paintLineDot.strokeWidth = LINE_DOT_WID.toFloat()
        paintLineDot.strokeCap = Paint.Cap.ROUND

        paintNameBg = Paint()
        paintNameBg.isAntiAlias = true
        paintNameBg.style = Paint.Style.FILL_AND_STROKE
        paintNameBg.color = Color.parseColor("#B3333333")
        paintNameBg.strokeWidth = 2F

        paintText = Paint()
        paintText.isAntiAlias = true
        paintText.color = Color.WHITE
        paintText.textSize = sp2px(10F)
        paintText.textAlign = Paint.Align.CENTER //居中对齐 — 文字的中心位置!!!

        paintTest = Paint()
        paintTest.isAntiAlias = true
        paintTest.style = Paint.Style.FILL_AND_STROKE
        paintTest.color = Color.BLUE
        paintTest.strokeWidth = 2F


//        setPaddingRelative(20, 20, 20, 20)

    }

    private fun sp2px(spValue: Float): Float {
        val displayMetrics = context.resources.displayMetrics
        val scaledDensity = displayMetrics.scaledDensity
        return spValue * scaledDensity
    }

    private fun refreshSize(wid: Float, hei: Float) {
        //设定可触摸区域
        touchDisWid = 1.0F * TOUCH_AREA_WID / 2
        touchDisHei = 1.0F * TOUCH_AREA_WID / 2

        val offsetSize = EDGE_OFFSET_SIZE //边缘限制
        canOutWid = LINE_DOT_WID / 2 + min(paddingStart, paddingEnd) - offsetSize
        canOutHei = LINE_DOT_WID / 2 + min(paddingTop, paddingBottom) - offsetSize

        Log.e(TAG, "refreshSize: wid=$wid hei=$hei")
        //设定线的启动和终点---以view为基准
        val viewPointLeftTop =
            PointF(0F + LINE_DOT_WID / 2 + paddingStart, 0F + LINE_DOT_WID / 2 + paddingTop)
        val viewPointTopRight =
            PointF(wid - LINE_DOT_WID / 2 - paddingEnd, 0F + LINE_DOT_WID / 2 + paddingTop)
        val viewPointRightBottom =
            PointF(wid - LINE_DOT_WID / 2 - paddingEnd, hei - LINE_DOT_WID / 2 - paddingBottom)
        val viewPointBottomLeft =
            PointF(0F + LINE_DOT_WID / 2 + paddingStart, hei - LINE_DOT_WID / 2 - paddingBottom)
        //
        val leftTop_To_RightBottom = !lineDirectLR_Reverse && !lineDirectTB_Reverse
        val topRight_To_BottomLeft = lineDirectLR_Reverse && !lineDirectTB_Reverse
        val rightBottom_To_LeftTop = lineDirectLR_Reverse && lineDirectTB_Reverse
        val bottomLeft_To_TopRight = !lineDirectLR_Reverse && lineDirectTB_Reverse
        if (leftTop_To_RightBottom) {
            lineDotStart.set(viewPointLeftTop)
            lineDotEnd.set(viewPointRightBottom)
        } else if (topRight_To_BottomLeft) {
            lineDotStart.set(viewPointTopRight)
            lineDotEnd.set(viewPointBottomLeft)
        } else if (rightBottom_To_LeftTop) {
            lineDotStart.set(viewPointRightBottom)
            lineDotEnd.set(viewPointLeftTop)
        } else if (bottomLeft_To_TopRight) {
            lineDotStart.set(viewPointBottomLeft)
            lineDotEnd.set(viewPointTopRight)
        }


        touchRectLineStart.set(
            lineDotStart.x - touchDisWid,
            lineDotStart.y - touchDisHei,
            lineDotStart.x + touchDisWid,
            lineDotStart.y + touchDisHei
        )

        touchRectLineEnd.set(
            lineDotEnd.x - touchDisWid,
            lineDotEnd.y - touchDisHei,
            lineDotEnd.x + touchDisWid,
            lineDotEnd.y + touchDisHei
        )

//        touchRectLineCenter.set(
//            lineDotStart.x + touchDisWid,
//            lineDotStart.y - touchDisHei,
//            lineDotEnd.x - touchDisWid,
//            lineDotEnd.y + touchDisHei
//        )
        Log.e(TAG, "refreshSize: touchRectLineStart=$touchRectLineStart")
        Log.e(TAG, "refreshSize: touchRectLineEnd=$touchRectLineEnd")
//        Log.e(TAG, "refreshSize: touchRectLineCenter=$touchRectLineCenter")

        val touchDis = TOUCH_AREA_WID
        val touchDisHalf = touchDis / 2
        val canUseW = abs(lineDotEnd.x - lineDotStart.x) + 2 * touchDisHalf
        val canUseH = abs(lineDotEnd.y - lineDotStart.y) + 2 * touchDisHalf
        val canUseMax = max(canUseW, canUseH)
//        val disForMax = touchDis
//        val disForMax = touchDis / 2
        val disForMax = touchDis / 4
        val canLayoutSize = (canUseMax / disForMax).toInt() //!!!
        val disWDiff = (canUseW - touchDis) / (canLayoutSize - 1)
        val disHDiff = (canUseH - touchDis) / (canLayoutSize - 1)
        //
        touchRectLineCenterList.clear()
        for (i in 0 until canLayoutSize) {
            var left = 0F
            var top = 0f
            if (leftTop_To_RightBottom) {
                left = lineDotStart.x - touchDisHalf + disWDiff * i
                top = lineDotStart.y - touchDisHalf + disHDiff * i
            } else if (topRight_To_BottomLeft) {
                left = lineDotEnd.x - touchDisHalf + disWDiff * i
                top = lineDotEnd.y - touchDisHalf - disHDiff * i
            } else if (rightBottom_To_LeftTop) {
                left = lineDotEnd.x - touchDisHalf + disWDiff * i
                top = lineDotEnd.y - touchDisHalf + disHDiff * i
            } else if (bottomLeft_To_TopRight) {
                left = lineDotStart.x - touchDisHalf + disWDiff * i
                top = lineDotStart.y - touchDisHalf - disHDiff * i
            }
            touchRectLineCenterList.add(RectF(left, top, left + touchDis, top + touchDis))
        }

        val textPadding = 0
        val nameTextWidth = textPadding + paintText.measureText(nameText) + textPadding
        val textHeight = paintText.descent() - paintText.ascent()
        val baselineY = abs(paintText.ascent() + paintText.descent()) / 2
        Log.e(
            TAG,
            "refreshSize: nameTextWidth=${nameTextWidth} textHeight=${textHeight} this.width=${this.width} this.width=${this.height}"
        )
        nameTextCenterX = this.width / 2f
        nameTextBaselineY = this.height / 2f + baselineY

        val nameLeft = this.width / 2 - nameTextWidth / 2
        val nameTop = this.height / 2 - textHeight / 2
        val nameRight = nameLeft + nameTextWidth
        val nameBottom = nameTop + textHeight
        val textPaddingHor = 14
        val textPaddingVer = 8
        nameBgRect.set(
            nameLeft - textPaddingHor,
            nameTop - textPaddingVer,
            nameRight + textPaddingHor,
            nameBottom + textPaddingVer
        )
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        //
        val wid =
            this.paddingStart + LINE_DOT_WID / 2 + lineRegionSize.width + LINE_DOT_WID / 2 + this.paddingEnd
        val hei =
            this.paddingTop + LINE_DOT_WID / 2 + lineRegionSize.height + LINE_DOT_WID / 2 + this.paddingBottom
        setMeasuredDimension(wid, hei)

        refreshSize(measuredWidth.toFloat(), measuredHeight.toFloat())
        //
//        lineLengthMin = (1.0F / 4 * min(measuredWidth, measuredHeight)).toInt()
        Log.e(TAG, "onMeasure: zfq ")
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        refreshSize(w.toFloat(), h.toFloat())

        val xxx = getLineRegionRect()
        Log.e(TAG, "onSizeChanged: zfq xxx=$xxx")
        val startEndPoints = getStartEndPoints()
        onRegionViewSizeChangeListener?.invoke()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!regionShow) {
            Log.e(TAG, "onDraw: 不显示内容")
            return
        }
//        canvas.drawColor(Color.YELLOW)

//        paintTest.color = Color.GREEN
//        canvas.drawRect(touchRectLineCenter, paintTest)
//        touchRectLineCenterList.forEach { rect ->
//            canvas.drawRect(rect, paintTest)
//        }
//        paintTest.color = Color.CYAN
//        canvas.drawRect(touchRectLineStart, paintTest)
//        paintTest.color = Color.MAGENTA
//        canvas.drawRect(touchRectLineEnd, paintTest)

        canvas.drawLine(
            lineDotStart.x,
            lineDotStart.y,
            lineDotEnd.x,
            lineDotEnd.y,
            paintLine
        )
        if (operatePointShow) {
//        paintLineDot.color = Color.BLUE
            canvas.drawPoint(
                lineDotStart.x,
                lineDotStart.y,
                paintLineDot
            )
//        paintLineDot.color = Color.GREEN
            canvas.drawPoint(
                lineDotEnd.x,
                lineDotEnd.y,
                paintLineDot
            )
        }

        if (operateViewShow) {
            val corner = SizeTool.dp2px(8)
            canvas.drawRoundRect(nameBgRect, corner.toFloat(), corner.toFloat(), paintNameBg)

            canvas.drawText(nameText, nameTextCenterX, nameTextBaselineY, paintText)
        }

        Log.e(TAG, "onDraw: lineDotStart.y=${lineDotStart.y}")
//        paintTest.color = Color.BLACK
//        canvas.drawLine(
//            0F,
//            lineDotStart.y - LINE_DOT_WID / 2,
//            this.width.toFloat(),
//            lineDotStart.y - LINE_DOT_WID / 2,
//            paintTest
//        )
//        canvas.drawLine(
//            0F,
//            lineDotStart.y + LINE_DOT_WID / 2,
//            this.width.toFloat(),
//            lineDotStart.y + LINE_DOT_WID / 2,
//            paintTest
//        )
//        paintTest.color = Color.CYAN
//        canvas.drawLine(
//            0F,
//            lineDotEnd.y - LINE_DOT_WID / 2,
//            this.width.toFloat(),
//            lineDotEnd.y - LINE_DOT_WID / 2,
//            paintTest
//        )
//        canvas.drawLine(
//            0F,
//            lineDotEnd.y + LINE_DOT_WID / 2,
//            this.width.toFloat(),
//            lineDotEnd.y + LINE_DOT_WID / 2,
//            paintTest
//        )
    }

    private var downPoint = Point()
    private var lastPoint = Point()

    private var originViewRect = Rect()
    private var newViewRect = Rect()

    private var downLineDirectLR_Reverse = false
    private var downLineDirectTB_Reverse = false

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downPoint.set(event.rawX.toInt(), event.rawY.toInt())
                lastPoint.set(event.rawX.toInt(), event.rawY.toInt())
                //
                originViewRect.set(this.left, this.top, this.right, this.bottom)
                Log.e(TAG, "onTouchEvent: ori=$originViewRect downPoint=$downPoint")
                //init
                newViewRect.set(this.left, this.top, this.right, this.bottom)
                //
                downLineDirectLR_Reverse = lineDirectLR_Reverse
                downLineDirectTB_Reverse = lineDirectTB_Reverse

                return dealDown(event)
            }

            MotionEvent.ACTION_MOVE -> {
                val disX = event.rawX.toInt() - downPoint.x
                val disY = event.rawY.toInt() - downPoint.y
                val diffX = event.rawX.toInt() - lastPoint.x
                val diffY = event.rawY.toInt() - lastPoint.y
                if ((abs(disX) > 10 || abs(disY) > 10) && regionShow) { //regionShow!!!
                    val leftTop_To_RightBottom =
                        !downLineDirectLR_Reverse && !downLineDirectTB_Reverse
                    val topRight_To_BottomLeft =
                        downLineDirectLR_Reverse && !downLineDirectTB_Reverse
                    val rightBottom_To_LeftTop =
                        downLineDirectLR_Reverse && downLineDirectTB_Reverse
                    val bottomLeft_To_TopRight =
                        !downLineDirectLR_Reverse && downLineDirectTB_Reverse
                    when {
                        leftTop_To_RightBottom -> {
                            if (touchArea == TOUCH_LINE_START) {
                                changeLeft(disX)
                                changeTop(disY)
                            } else if (touchArea == TOUCH_LINE_END) {
                                changeRight(disX)
                                changeBottom(disY)
                            }
                        }

                        topRight_To_BottomLeft -> {
                            if (touchArea == TOUCH_LINE_START) {
                                changeTop(disY)
                                changeRight(disX)
                            } else if (touchArea == TOUCH_LINE_END) {
                                changeBottom(disY)
                                changeLeft(disX)
                            }
                        }

                        rightBottom_To_LeftTop -> {
                            if (touchArea == TOUCH_LINE_START) {
                                changeRight(disX)
                                changeBottom(disY)
                            } else if (touchArea == TOUCH_LINE_END) {
                                changeLeft(disX)
                                changeTop(disY)
                            }
                        }

                        bottomLeft_To_TopRight -> {
                            if (touchArea == TOUCH_LINE_START) {
                                changeBottom(disY)
                                changeLeft(disX)
                            } else if (touchArea == TOUCH_LINE_END) {
                                changeTop(disY)
                                changeRight(disX)
                            }
                        }
                    }
                    //
                    if (touchArea == TOUCH_LINE_CENTER) {
                        newViewRect.left = originViewRect.left + disX
                        newViewRect.top = originViewRect.top + disY
                        newViewRect.right = originViewRect.right + disX
                        newViewRect.bottom = originViewRect.bottom + disY
                    }
                    val mLayoutParams = this.layoutParams as ViewGroup.MarginLayoutParams
                    Log.e(
                        TAG,
                        "onTouchEvent: topMargin=${mLayoutParams.topMargin} marginStart=${mLayoutParams.marginStart}"
                    )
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
                    if (nameBgRect.contains(
                            event.x,
                            event.y
                        ) && operateViewShow
                    ) { //operateViewShow!!
                        //
                        onLineOperateClickListener?.invoke(this)
                    } else {
                        //callOnClick()
                        //performClick()
                        onRegionViewClickListener?.invoke(this)
                    }
                }
                //
                onRegionViewUpListener?.invoke(this)
                //
                downPoint.set(0, 0)
                lastPoint.set(0, 0)
                downLineDirectLR_Reverse = false
                downLineDirectTB_Reverse = false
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
            lineDirectLR_Reverse = !downLineDirectLR_Reverse //!按下
        }
        if (lineDirectLR_Reverse != downLineDirectLR_Reverse) {
            if (newViewRect.left < originViewRect.right - LINE_DOT_WID - paddingHor) {
                lineDirectLR_Reverse = downLineDirectLR_Reverse //按下
            }
        }
//        if (newViewRect.left < originViewRect.right - lineWidth) { //？？？
//            newViewRect.left = originViewRect.right - lineWidth
//            newViewRect.right = originViewRect.left + disX + lineWidth
//            lineDirectLR_RRRR = false
//        }
    }

    private fun changeTop(disY: Int) {
        newViewRect.top = originViewRect.top + disY
        //
        val paddingVer = paddingTop + paddingBottom
        if (newViewRect.top > originViewRect.bottom - LINE_DOT_WID - paddingVer) {
            //上边到了下边的下面--交换两边
            newViewRect.top = originViewRect.bottom - LINE_DOT_WID - paddingVer
            newViewRect.bottom = originViewRect.top + disY + LINE_DOT_WID + paddingVer
            lineDirectTB_Reverse = !downLineDirectTB_Reverse //!按下
        }
        if (lineDirectTB_Reverse != downLineDirectTB_Reverse) {
            if (newViewRect.top < originViewRect.bottom - LINE_DOT_WID - paddingVer) {
                lineDirectTB_Reverse = downLineDirectTB_Reverse //按下
            }
        }

//        if (newViewRect.top < originViewRect.bottom - lineWidth) { //？？？
//            newViewRect.top = originViewRect.bottom - lineWidth
//            newViewRect.bottom = originViewRect.top + disY + lineWidth
//            lineDirectTB_RRRR = false
//        }
    }

    private fun changeRight(disX: Int) {
        Log.e(TAG, "changeRight: disX=$disX")
        newViewRect.right = originViewRect.right + disX
        //
        val paddingHor = paddingStart + paddingEnd
        if (newViewRect.right < originViewRect.left + LINE_DOT_WID + paddingHor) {
            newViewRect.right = originViewRect.left + LINE_DOT_WID + paddingHor
            newViewRect.left = originViewRect.right + disX - LINE_DOT_WID - paddingHor
            lineDirectLR_Reverse = !downLineDirectLR_Reverse //!按下
        }
        if (lineDirectLR_Reverse != downLineDirectLR_Reverse) {
            if (newViewRect.right > originViewRect.left + LINE_DOT_WID + paddingHor) {
                lineDirectLR_Reverse = downLineDirectLR_Reverse //按下
            }
        }
//        if (newViewRect.right > originViewRect.left + lineWidth) { //？？？
//            newViewRect.right = originViewRect.left + lineWidth
//            newViewRect.left = originViewRect.right + disX - lineWidth
//        }
    }

    private fun changeBottom(disY: Int) {
        Log.e(TAG, "changeBottom: disY=$disY")
        newViewRect.bottom = originViewRect.bottom + disY
        //
        val paddingVer = paddingTop + paddingBottom
        if (newViewRect.bottom < originViewRect.top + LINE_DOT_WID + paddingVer) {
            newViewRect.bottom = originViewRect.top + LINE_DOT_WID + paddingVer
            newViewRect.top = originViewRect.bottom + disY - LINE_DOT_WID - paddingVer
            lineDirectTB_Reverse = !downLineDirectTB_Reverse //!按下
        }
        if (lineDirectTB_Reverse != downLineDirectTB_Reverse) {
            if (newViewRect.bottom > originViewRect.top + LINE_DOT_WID + paddingVer) {
                lineDirectTB_Reverse = downLineDirectTB_Reverse //按下
            }
        }
        //        if (newViewRect.bottom > originViewRect.top + lineWidth) { //???
//            newViewRect.bottom = originViewRect.top + lineWidth
//            newViewRect.top = originViewRect.bottom + disY - lineWidth
//            lineDirectTB_RRRR = false
//        }
    }


    private fun dealDown(event: MotionEvent): Boolean {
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
//        touchRectLeftTop.set(
//            0 - touchDisWid,
//            0 - touchDisHei,
//            0 + touchDisWid,
//            0 + touchDisHei
//        )
//        touchRectLeftTop.outset(paddingStart, paddingTop)
//
//        touchRectTopRight.set(
//            wid - touchDisWid,
//            0 - touchDisHei,
//            wid + touchDisWid,
//            0 + touchDisHei
//        )
//        touchRectTopRight.outset(paddingTop, paddingEnd)
//
//        touchRectRightBottom.set(
//            wid - touchDisWid,
//            hei - touchDisHei,
//            wid + touchDisWid,
//            hei + touchDisHei
//        )
//        touchRectBottomLeft.set(
//            0 - touchDisWid,
//            hei - touchDisHei,
//            0 + touchDisWid,
//            hei + touchDisHei
//        )
//        touchRectCenter.set(
//            0 + touchDisWid,
//            0 + touchDisHei,
//            wid - touchDisWid,
//            hei - touchDisHei
//        )

//        touchRectLeftTop.set(
//            0 - touchDisWid,
//            0 - touchDisHei,
//            0 + touchDisWid,
//            0 + touchDisHei
//        )
//        touchRectTopRight.set(
//            wid - touchDisWid,
//            0 - touchDisHei,
//            wid + touchDisWid,
//            0 + touchDisHei
//        )
//        touchRectRightBottom.set(
//            wid - touchDisWid,
//            hei - touchDisHei,
//            wid + touchDisWid,
//            hei + touchDisHei
//        )
//        touchRectBottomLeft.set(
//            0 - touchDisWid,
//            hei - touchDisHei,
//            0 + touchDisWid,
//            hei + touchDisHei
//        )
//        touchRectCenter.set(
//            0 + touchDisWid,
//            0 + touchDisHei,
//            wid - touchDisWid,
//            hei - touchDisHei
//        )

        if (touchRectLineStart.contains(eventX, eventY)) {
            touchArea = TOUCH_LINE_START
            return true
            Log.e(TAG, "dealDown: TOUCH_LINE_START")
        } else if (touchRectLineEnd.contains(eventX, eventY)) {
            touchArea = TOUCH_LINE_END
            Log.e(TAG, "dealDown: TOUCH_LINE_END")
            return true
//        } else if (touchRectLineCenter.contains(eventX, eventY)) {
//        } else { //!!!!!!!!!!!!
//            touchArea = TOUCH_LINE_CENTER
//            Log.e(TAG, "dealDown: TOUCH_LINE_CENTER")
        } else if (checkXYInCenter(eventX, eventY)) {
            touchArea = TOUCH_LINE_CENTER
            Log.e(TAG, "dealDown: TOUCH_LINE_CENTER")
            return true
        }
        return false
    }

    private fun checkXYInCenter(eventX: Float, eventY: Float): Boolean {
        touchRectLineCenterList.forEach {
            if (it.contains(eventX, eventY)) {
                return true
            }
        }
        return false
    }

    fun setLineDirect(pointStart: Point, pointEnd: Point) {
        val lineDirectLR_Reverse = pointStart.x > pointEnd.x
        val lineDirectTB_Reverse = pointStart.y > pointEnd.y
        //
        this.lineDirectLR_Reverse = lineDirectLR_Reverse
        this.lineDirectTB_Reverse = lineDirectTB_Reverse
    }

    fun getLineRegionRect(): Rect {
        val lineRegionRect = Rect(
            this.left + paddingStart,
            this.top + paddingTop,
            this.right - paddingEnd,
            this.bottom - paddingBottom
        )
        return lineRegionRect
    }

    fun getStartEndPoints(): Pair<Point, Point> {
        val leftTop_To_RightBottom =
            !lineDirectLR_Reverse && !lineDirectTB_Reverse
        val topRight_To_BottomLeft =
            lineDirectLR_Reverse && !lineDirectTB_Reverse
        val rightBottom_To_LeftTop =
            lineDirectLR_Reverse && lineDirectTB_Reverse
        val bottomLeft_To_TopRight =
            !lineDirectLR_Reverse && lineDirectTB_Reverse

        val start = Point()
        val end = Point()
        if (leftTop_To_RightBottom) {
            start.set(
                this.left + LINE_DOT_WID / 2 + paddingStart,
                this.top + LINE_DOT_WID / 2 + paddingTop
            )
            end.set(
                this.right - LINE_DOT_WID / 2 - paddingEnd,
                this.bottom - LINE_DOT_WID / 2 - paddingBottom
            )
        } else if (topRight_To_BottomLeft) {
            start.set(
                this.right - LINE_DOT_WID / 2 - paddingEnd,
                this.top + LINE_DOT_WID / 2 + paddingTop
            )
            end.set(
                this.left + LINE_DOT_WID / 2 + paddingStart,
                this.bottom - LINE_DOT_WID / 2 - paddingBottom
            )
        } else if (rightBottom_To_LeftTop) {
            start.set(
                this.right - LINE_DOT_WID / 2 - paddingEnd,
                this.bottom - LINE_DOT_WID / 2 - paddingBottom
            )
            end.set(
                this.left + LINE_DOT_WID / 2 + paddingStart,
                this.top + LINE_DOT_WID / 2 + paddingTop
            )
        } else if (bottomLeft_To_TopRight) {
            start.set(
                this.left + LINE_DOT_WID / 2 + paddingStart,
                this.bottom - LINE_DOT_WID / 2 - paddingBottom
            )
            end.set(
                this.right - LINE_DOT_WID / 2 - paddingEnd,
                this.top + LINE_DOT_WID / 2 + paddingTop
            )
        }
        Log.e(TAG, "getStartEndPoints:out start=$start end=$end")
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

    private var onRegionViewSizeChangeListener: (() -> Unit)? = null
    fun setOnRegionViewSizeChangeListener(listener: (() -> Unit)? = null) {
        onRegionViewSizeChangeListener = listener
    }

    private var onRegionViewClickListener: ((view: View) -> Unit)? = null
    fun setOnRegionViewClickListener(listener: ((view: View) -> Unit)? = null) {
        onRegionViewClickListener = listener
    }

    private var onLineOperateClickListener: ((view: View) -> Unit)? = null
    fun setOnOperateViewClickListener(listener: ((view: View) -> Unit)? = null) {
        onLineOperateClickListener = listener
    }

    fun getLineDotWid(): Int {
        return LINE_DOT_WID
    }

    private var lineRegionSize = Size(0, 0)
    fun setLineRegionSize(lineRegionSize: Size) {
        this.lineRegionSize = lineRegionSize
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

    private var operateViewShow = false
    fun setOperateViewShow(operateViewShow: Boolean) {
        this.operateViewShow = operateViewShow
        invalidate()
    }

    private var nameText = ""
    fun setNameTxt(nameTxt: String) {
        this.nameText = nameTxt
        invalidate()
    }
}