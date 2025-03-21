package com.hikvision.f2module.region

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Point
import android.util.AttributeSet
import android.util.Log
import android.util.Size
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.widget.AppCompatTextView
import com.hik.viewer.hikmob.widget.region.BoxView
import com.hik.viewer.hikmob.widget.region.DotView
import com.hikvision.f2module.R
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Created by zhufangquan on 2024/3/25.
 */
class RegionShowLayout : FrameLayout {
    companion object {
        private const val TAG = "RegionShowLayout"

        const val REGION_TYPE_NONE = 0
        const val REGION_TYPE_DOT = 1
        const val REGION_TYPE_LINE = 2
        const val REGION_TYPE_BOX = 3

        const val EDGE_OFFSET_SIZE = 20 //边缘限制
    }

    constructor(context: Context) : super(context) {
        initView()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        initView()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        initView()
    }

    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        initView()
    }

    init {

    }

    private fun initView() {


    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)

        val parentLeft = left
        val parentTop = top
        val parentRight = right
        val parentBottom = bottom
        val parentWid = parentRight - parentLeft
        val parentHei = parentBottom - parentTop

        var childLeft: Int
        var childTop: Int
//        for (i in 0 until this.childCount) {
//            val childView = this.getChildAt(i)
//            if (childView.visibility != View.GONE) {
//                val mlp = childView.layoutParams as MarginLayoutParams
//                val childWid = childView.measuredWidth
//                val childHei = childView.measuredHeight
//
//                childLeft =
//                    parentLeft + mlp.marginStart + (parentWid - childWid) / 2 - mlp.marginEnd
//                if (direct == direct_top) {
//                    childTop =
//                        parentTop + mlp.topMargin + (parentHei - childHei) / 2 - mlp.bottomMargin
//
//                } else if (direct == direct_bottom) {
//                    childTop =
//                        parentTop + mlp.topMargin + (parentHei - childHei) / 2 - mlp.bottomMargin
//                } else if (direct == direct_inside) {
//                    childTop = parentTop + mlp.topMargin
//                }
//                childView.layout(childLeft, childTop, childLeft + childWid, childTop + childHei)
//            }
//        }
    }

    //<vId,View>
    private var dotViews: LinkedHashMap<Int, DotView> = linkedMapOf()
    private var lineViews: LinkedHashMap<Int, LineView> = linkedMapOf()
    private var boxViews: LinkedHashMap<Int, BoxView> = linkedMapOf()

    //    private var dotOperateViews: LinkedHashMap<Int, View> = linkedMapOf()
//    private var lineOperateViews: LinkedHashMap<Int, View> = linkedMapOf()
    private var boxOperateViews: LinkedHashMap<Int, View> = linkedMapOf()

    private fun layout_line_otv(
        lineView: LineView,
        operateView: View
    ) {
        val lineRegionRect = lineView.getLineRegionRect()
        //
        val parentView = lineView.parent as? View ?: return
        val parentLeft = parentView.left
        val parentTop = parentView.top
        val parentRight = parentView.right
        val parentBottom = parentView.bottom

        val lineRegionWid = lineRegionRect.width()
        val lineRegionHei = lineRegionRect.height()
//            val left = lineView.left //抖动
//            val top = lineView.top //抖动
        val lineRegionLeft = lineRegionRect.left
        val lineRegionTop = lineRegionRect.top
        val lineRegionRight = lineRegionRect.right
        val lineRegionBottom = lineRegionRect.bottom

        val lineDotWid = lineView.getLineDotWid()
        val startEndPoints = lineView.getStartEndPoints()
        val startPoint = startEndPoints.first
        val endPoint = startEndPoints.second
//        Log.e(
//            "TAG",
//            "layout_line_otv: operateTextView.height=${operateTextView.height} operateTextView.width=${operateTextView.width}" +
//                    " parentLeft=$parentLeft parentTop=$parentTop  left=$lineRegionLeft top=$lineRegionTop" +
//                    " parentRight=$parentRight parentBottom=$parentBottom  right=$lineRegionRight bottom=$lineRegionBottom"
//        )
//            val mlp = operateTextView.layoutParams as MarginLayoutParams
//            mlp.marginStart = lineDotStart.x + lineRegionWid / 2
//            mlp.topMargin = lineDotStart.y + lineRegionHei
//            operateTextView.layout()
//            operateTextView.layoutParams = mlp
        val centerNameRectWid = 50 + 5
        val centerNameRectHei = 50 + 5
        var otvLeft = 0
        var otvTop = 0
        Log.e(
            TAG,
            "layout_line_otv: left ${operateView.left}  ${operateView.top}  ${operateView.right}  ${operateView.bottom}",
        )
        Log.e(TAG, "layout_line_otv: startPoint ${startPoint}  ${endPoint}")
        val startCh =
            (startPoint.x >= operateView.left && startPoint.x <= operateView.right)
                    && (startPoint.y >= operateView.top && startPoint.y <= operateView.bottom)
        val endCh =
            (endPoint.x >= operateView.left && endPoint.x <= operateView.right)
                    && (endPoint.y >= operateView.top && endPoint.y <= operateView.bottom)
        Log.e(TAG, "layout_line_otv: startCh=$startCh endCh=$endCh")
        if (startCh || endCh) {
            if (parentBottom - operateView.bottom > operateView.height) {
                //显示在下方
                otvLeft = lineRegionLeft + lineRegionWid / 2 - operateView.width / 2
                otvTop = lineRegionTop + lineRegionHei / 2 + centerNameRectHei / 2
            } else {
                //显示在上方
                otvLeft = lineRegionLeft + lineRegionWid / 2 - operateView.width / 2
                otvTop =
                    lineRegionTop + lineRegionHei / 2 - centerNameRectHei / 2 - operateView.height
            }
        } else {
            if (parentRight - operateView.right > operateView.width) {
                //显示在右方
                otvLeft = lineRegionLeft + lineRegionWid / 2 + centerNameRectWid / 2
                otvTop = lineRegionTop + lineRegionHei / 2 - operateView.height / 2
            } else {
                //显示在左方
                otvLeft =
                    lineRegionLeft + lineRegionWid / 2 - centerNameRectWid / 2 - operateView.width
                otvTop = lineRegionTop + lineRegionHei / 2 - operateView.height / 2
            }
        }

//        if (operateTextView.right - parentRight > operateTextView.width) {
//            val otvLeft = lineRegionLeft + lineRegionWid / 2 + centerNameRectWid / 2
//            val otvTop = lineRegionTop + lineRegionHei / 2 - operateTextView.height / 2
//            val otvRight = otvLeft + operateTextView.width
//            val otvBottom = otvTop + operateTextView.height
//            operateTextView.layout(otvLeft, otvTop, otvRight, otvBottom)
//            Log.e(
//                "“ATG”",
//                "layout_line_otv: right1 otvLeft=$otvLeft  otvTop=$otvTop lineRegionLeft=$lineRegionLeft "
//            )
//        } else if (operateTextView.right - parentRight > operateTextView.width) {
//            val otvLeft = lineRegionLeft + lineRegionWid / 2 + centerNameRectWid / 2
//            val otvTop = lineRegionTop + lineRegionHei / 2 - operateTextView.height / 2
//            val otvRight = otvLeft + operateTextView.width
//            val otvBottom = otvTop + operateTextView.height
//            operateTextView.layout(otvLeft, otvTop, otvRight, otvBottom)
//            Log.e(
//                "“ATG”",
//                "layout_line_otv: right1 otvLeft=$otvLeft  otvTop=$otvTop lineRegionLeft=$lineRegionLeft "
//            )
//        } else if (operateTextView.left - parentLeft > operateTextView.width) {
//            Log.e("“ATG”", "layout_line_otv: left1 operateTextView.width=${operateTextView.width}")
//            Log.e(
//                "“ATG”",
//                "layout_line_otv: left1 operateTextView.height=${operateTextView.height}"
//            )
//            val otvLeft =
//                lineRegionLeft + lineRegionWid / 2 - centerNameRectWid / 2 - operateTextView.width
//            val otvTop = lineRegionTop + lineRegionHei / 2 - operateTextView.height / 2
//            val otvRight = otvLeft + operateTextView.width
//            val otvBottom = otvTop + operateTextView.height
//            operateTextView.layout(otvLeft, otvTop, otvRight, otvBottom)
//        } else {
//            Log.e("“ATG”", "layout_line_otv: inside")
//            val otvLeft = lineRegionLeft + lineRegionWid / 4 - operateTextView.width / 2
//            val otvTop = lineRegionTop + 3 * operateTextView.height
//            val otvRight = otvLeft + operateTextView.width
//            val otvBottom = otvTop + operateTextView.height
//            operateTextView.layout(otvLeft, otvTop, otvRight, otvBottom)
//        }
        val otvRight = otvLeft + operateView.width
        val otvBottom = otvTop + operateView.height
        operateView.layout(otvLeft, otvTop, otvRight, otvBottom)
//        operateView.visibility = View.VISIBLE
//            operateTextView.left = otvLeft
//            operateTextView.top = otvTop
//            operateTextView.right = otvRight
//            operateTextView.bottom = otvBottom
    }

    private fun layout_box_otv(boxView: BoxView, operateView: View) {
        val boxRegionRect = boxView.getBoxRegionRect()
        //
        val parentView = boxView.parent as? View ?: return
        val parentLeft = parentView.left
        val parentTop = parentView.top
        val parentRight = parentView.right
        val parentBottom = parentView.bottom

        val lineRegionWid = boxRegionRect.width()
        val lineRegionHei = boxRegionRect.height()
//            val left = lineView.left //抖动
//            val top = lineView.top //抖动
        val lineRegionLeft = boxRegionRect.left
        val lineRegionTop = boxRegionRect.top
        val lineRegionRight = boxRegionRect.right
        val lineRegionBottom = boxRegionRect.bottom
        Log.e(
            TAG,
            "layout_box_otv: operateView.height=${operateView.height} operateView.width=${operateView.width}" +
                    " parentLeft=$parentLeft parentTop=$parentTop  left=$lineRegionLeft top=$lineRegionTop" +
                    " parentRight=$parentRight parentBottom=$parentBottom  right=$lineRegionRight bottom=$lineRegionBottom"
        )
//            val mlp = operateTextView.layoutParams as MarginLayoutParams
//            mlp.marginStart = lineDotStart.x + lineRegionWid / 2
//            mlp.topMargin = lineDotStart.y + lineRegionHei
//            operateTextView.layout()
//            operateTextView.layoutParams = mlp
        if (lineRegionTop - parentTop > operateView.height) {
            val otvLeft = lineRegionLeft + lineRegionWid / 2 - operateView.width / 2
            val otvTop = lineRegionTop - operateView.height
            val otvRight = otvLeft + operateView.width
            val otvBottom = otvTop + operateView.height
            operateView.layout(otvLeft, otvTop, otvRight, otvBottom)
            Log.e(
                "ATG",
                "layout_box_otv: otvLeft=$otvLeft  otvTop=$otvTop lineRegionLeft=$lineRegionLeft "
            )
        } else if (parentBottom - lineRegionBottom > operateView.height) {
            Log.e("ATG", "layout_box_otv: bo1 operateView.width=${operateView.width}")
            Log.e("ATG", "layout_box_otv: bo2 operateView.height=${operateView.height}")
            val otvLeft = lineRegionLeft + lineRegionWid / 2 - operateView.width / 2
            val otvTop = lineRegionTop + lineRegionHei
            val otvRight = otvLeft + operateView.width
            val otvBottom = otvTop + operateView.height
            operateView.layout(otvLeft, otvTop, otvRight, otvBottom)
        } else {
            Log.e("ATG", "layout_box_otv: inside")
            val otvLeft = lineRegionLeft + lineRegionWid / 4 - operateView.width / 2
            val otvTop = lineRegionTop + 3 * operateView.height
            val otvRight = otvLeft + operateView.width
            val otvBottom = otvTop + operateView.height
            operateView.layout(otvLeft, otvTop, otvRight, otvBottom)
        }
        //
//        operateTextView.visibility = View.VISIBLE
//            operateTextView.left = otvLeft
//            operateTextView.top = otvTop
//            operateTextView.right = otvRight
//            operateTextView.bottom = otvBottom
    }


    fun addDotView(vId: Int, dotPoint: Point) {
//        val minX = min(lineDotStart.x, lineDotEnd.x)
//        val minY = min(lineDotStart.y, lineDotEnd.y)
        //
        val dotView = DotView(context)
        dotView.id = if (vId > 0) vId else View.generateViewId()
        dotView.setPaddingRelative(25, 25, 25, 25)
        dotView.visibility = View.INVISIBLE
        val mlp = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
//        marginLayoutParams.marginStart = dotPoint.x - bmpDotWid / 2
//        marginLayoutParams.topMargin = dotPoint.y - dotView.height / 2
        dotView.setOnClickListener {
            onRegionViewClickListener?.invoke(it)
        }
        dotView.setOnRegionViewMoveListener {
            onRegionViewMoveListener?.invoke(it)
        }
        dotView.setOnRegionViewUpListener {
            //
            var maxZ = 0F
            for (i in 0 until this.childCount) {
                val childView = this.getChildAt(i)
                maxZ = max(maxZ, childView.z)
            }
            val newZ = maxZ + 1
            dotView.z = newZ
        }
        dotView.setOnRegionViewSizeChangeListener {
            Log.e(TAG, "addDotView: setOnRegionViewSizeChangeListener")
            onRegionViewSizeChangeListener?.invoke(dotView)
        }
        dotView.setOnOperateViewClickListener {
            onRegionOperateViewClickListener?.invoke(vId, "", REGION_TYPE_DOT)
        }
        //
        this.addView(dotView, mlp)
        //
        dotViews[dotView.id] = dotView
        //
        dotView.post {
            val bmpDotWid = dotView.getBmpDotWid()
            val marginLayoutParams = dotView.layoutParams as MarginLayoutParams
            marginLayoutParams.marginStart = dotPoint.x - bmpDotWid / 2 - dotView.paddingStart
//            marginLayoutParams.topMargin = dotPoint.y - dotView.height / 2- dotView.paddingTop
            marginLayoutParams.topMargin = dotPoint.y - dotView.height / 2 //!!!
            dotView.layoutParams = marginLayoutParams
            dotView.visibility = View.VISIBLE
        }
//        val operateView = ImageView(context)
//        operateView.setImageResource(R.drawable.test_delete)
////        operateView.setPaddingRelative(5, 5, 5, 5)
////        operateView.visibility = View.INVISIBLE
//        operateView.setOnClickListener {
//            Toast.makeText(context, "点击del", Toast.LENGTH_SHORT).show()
//        }
//        val otv_mlp = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
//
////        otv_mlp.marginStart = lineDotStart.x + lineRegionSize.width / 2
////        otv_mlp.topMargin = lineDotStart.y -
//        this.addView(operateView, otv_mlp)
        //
//        dotView.setOnMoveOrSizeChangeListener { dotRegionRect, dotPoint, bmpDotWid ->
//            Log.e("TAG", "addDotView: dotRegionRect=$dotRegionRect")
////            Log.e("TAG", "addLineView: startEndPoints=$startEndPoints")
//            val lineParentView = dotView.parent as? View ?: return
//            val parentLeft = lineParentView.left
//            val parentTop = lineParentView.top
//            val parentRight = lineParentView.right
//            val parentBottom = lineParentView.bottom
//
//            val dotRegionWid = dotRegionRect.width()
//            val dotRegionHei = dotRegionRect.height()
////            val left = dotView.left //抖动
////            val top = dotView.top //抖动
//            val dotRegionLeft = dotRegionRect.left
//            val dotRegionTop = dotRegionRect.top
//            val dotRegionRight = dotRegionRect.right
//            val dotRegionBottom = dotRegionRect.bottom
//
////            Log.e("TAG", "addDotView: parentRight=$parentRight dotRegionRight=$dotRegionRight", )
//            var otvLeft = 0
//            var otvRight = 0
//            val directReverse = dotView.getDirectReverse()
//            if (directReverse) {
//                //线、叉在左侧
//            } else {
//                //线、叉在右侧
//                var newRight = dotPoint.x.toInt() - bmpDotWid + dotRegionWid
////                Log.e("TAG", "addDotView: newRight=$newRight")
//                if (parentRight - newRight == 0) {
////                    dotView.setDirectReverse(!directReverse)
////                    //
////                    otvLeft = dotPoint.x.toInt() + bmpDotWid - dotRegionWid
////                    otvRight = otvLeft + dotRegionWid
////                    dotView.layout(otvLeft, dotRegionTop, otvRight, dotRegionBottom)
//                } else {
////                    dotView.setDirect(DotView0302.direct_right)
////                dotView.layout(otvLeft, otvTop, otvRight, otvBottom)
//                }
//            }
//
//
//        }
    }

    fun addLineView(
        vId: Int,
        name: String,
        pointStart: Point,
        pointEnd: Point,
        operateTxt: String
    ) {
        //
        Log.e(TAG, "addLineView:in pointStart=$pointStart pointEnd=$pointEnd")
        val regionWid = abs(pointEnd.x - pointStart.x)
        val regionHei = abs(pointEnd.y - pointStart.y)
        val regionSize = Size(regionWid, regionHei)

        val lineDotMinX = min(pointStart.x, pointEnd.x)
        val lineDotMinY = min(pointStart.y, pointEnd.y)
        //
        val lineView = LineView(context)
        lineView.id = if (vId > 0) vId else View.generateViewId()
//        lineView.visibility = View.INVISIBLE
        lineView.setPaddingRelative(50, 50, 50, 50)
        val lineDotWid = lineView.getLineDotWid()
        val mlp = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
//        mlp.marginStart = lineDotMinX
//        mlp.topMargin = lineDotMinY
        mlp.marginStart = lineDotMinX - lineDotWid / 2 - lineView.paddingStart
        mlp.topMargin = lineDotMinY - lineDotWid / 2 - lineView.paddingTop

        lineView.setNameTxt(operateTxt)
        lineView.setLineRegionSize(regionSize)
        //!!!!
        lineView.setLineDirect(pointStart, pointEnd)
//        lineView.setOnClickListener {
//            onRegionViewClickListener?.invoke(it)
//        }
        lineView.setOnRegionViewClickListener {
            onRegionViewClickListener?.invoke(it)
        }
        lineView.setOnRegionViewMoveListener {
            onRegionViewMoveListener?.invoke(it)
        }
        lineView.setOnRegionViewUpListener {
            //
            var maxZ = 0F
            for (i in 0 until this.childCount) {
                val childView = this.getChildAt(i)
                maxZ = max(maxZ, childView.z)
            }
            val newZ = maxZ + 1
            lineView.z = newZ
        }
        lineView.setOnRegionViewSizeChangeListener {
            Log.e(TAG, "addLineView: setOnRegionViewSizeChangeListener")
            onRegionViewSizeChangeListener?.invoke(lineView)
        }
        lineView.setOnOperateViewClickListener {
            onRegionOperateViewClickListener?.invoke(vId, name, REGION_TYPE_LINE)
        }
        //
        this.addView(lineView, mlp)
        //
        lineViews[lineView.id] = lineView
        //
//        lineView.post {
//            val lineDotWid = lineView.getLineDotWid()
//            val marginLayoutParams = lineView.layoutParams as MarginLayoutParams
//            marginLayoutParams.marginStart = lineDotMinX - lineDotWid / 2
//            marginLayoutParams.topMargin = lineDotMinY - lineDotWid / 2
//            lineView.layoutParams = marginLayoutParams
//            lineView.visibility = View.VISIBLE
//        }
//        //
//        val operateView = AppCompatTextView(context)
//        operateView.id = View.generateViewId()
//        operateView.text = operateTxt
//        operateView.setTextColor(Color.WHITE)
//        operateView.setPaddingRelative(14, 8, 14, 8)
//        operateView.setBackgroundResource(R.drawable.round_corner_bg)
//        operateView.isSingleLine = true
//        operateView.maxLines = 1
//        operateView.textSize = 10f
//        operateView.gravity = Gravity.CENTER
//        operateView.visibility = View.INVISIBLE
//        operateView.setOnClickListener {
////            Toast.makeText(context, "点击编辑$name", Toast.LENGTH_SHORT).show()
//            onRegionOperateClickListener?.invoke(vId, name, Constants.REGION_TYPE_LINE)
//        }
//        val otv_mlp = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
////        otv_mlp.marginStart = lineDotStart.x + lineRegionSize.width / 2
////        otv_mlp.topMargin = lineDotStart.y -
//        this.addView(operateView, otv_mlp)
//        lineOperateViews[vId] = operateView //沿用规则的vId
        //
//        lineView.setOnMoveOrSizeChangeListener {
//            onRegionViewMoveListener?.invoke(lineView)
//            //
//            if (operateView.width == 0 && operateView.height == 0) {
//                lineView.post {
//                    layout_line_otv(lineView, operateView)
//                }
//            } else {
//                layout_line_otv(lineView, operateView)
//            }
//
//        }
    }

    private fun layoutLineOperateView(lineView: LineView, operateView: View) {
        if (operateView.width == 0 && operateView.height == 0) {
            lineView.post {
                layout_line_otv(lineView, operateView)
            }
        } else {
            layout_line_otv(lineView, operateView)
        }
    }

    fun addBoxView(vId: Int, name: String, pointStart: Point, pointEnd: Point, operateTxt: String) {
        //
        val regionWid = abs(pointEnd.x - pointStart.x)
        val regionHei = abs(pointEnd.y - pointStart.y)
        val regionSize = Size(regionWid, regionHei)
        //
        val boxDotMinX = min(pointStart.x, pointEnd.x)
        val boxDotMinY = min(pointStart.y, pointEnd.y)
        //
        val boxView = BoxView(context)
        boxView.id = if (vId > 0) vId else View.generateViewId()
        boxView.setPaddingRelative(50, 50, 50, 50)
//        boxView.visibility = View.INVISIBLE
        boxView.setBoxRegionSize(regionSize)
        //
        val boxDotWid = boxView.getBoxDotWid()
        val mlp = MarginLayoutParams(regionSize.width, regionSize.height)
//        mlp.marginStart = boxDotMinX
//        mlp.topMargin = boxDotMinY
        mlp.marginStart = boxDotMinX - boxDotWid / 2 - boxView.paddingStart
        mlp.topMargin = boxDotMinY - boxDotWid / 2 - boxView.paddingTop
        boxView.setOnClickListener {
            onRegionViewClickListener?.invoke(it)
        }
        boxView.setOnRegionViewMoveListener {
            onRegionViewMoveListener?.invoke(it)
        }
        boxView.setOnRegionViewUpListener {
            //
            var maxZ = 0F
            for (i in 0 until this.childCount) {
                val childView = this.getChildAt(i)
                maxZ = max(maxZ, childView.z)
            }
            val newZ = maxZ + 1
            boxView.z = newZ
            val operateView = boxOperateViews[vId]
            operateView?.z = newZ
            //bringToFront
//            boxView.bringToFront()
//            val operateView = boxOperateViews[vId]
//            operateView?.let {
//                operateView.post {
//                    operateView.bringToFront()
//                }
//            }
        }
        this.addView(boxView, mlp)
        Log.e(TAG, "addBoxView: 完成")
        //
        boxViews[boxView.id] = boxView
//        val marginLayoutParams = boxView.layoutParams as MarginLayoutParams
//        marginLayoutParams.marginStart = boxDotMinX - boxDotWid / 2
//        marginLayoutParams.topMargin = boxDotMinY - boxDotWid / 2
//        boxView.layoutParams = marginLayoutParams
//        boxView.visibility = View.VISIBLE
//        boxView.post {
//
//        }
        //
        val operateView = AppCompatTextView(context)
        operateView.id = View.generateViewId()
        operateView.text = operateTxt
        operateView.setTextColor(Color.WHITE)
        operateView.setPaddingRelative(14, 8, 14, 8)
        operateView.setBackgroundResource(R.drawable.round_corner_bg)
        operateView.isSingleLine = true
        operateView.maxLines = 1
        operateView.textSize = 10f
        operateView.gravity = Gravity.CENTER
        operateView.visibility = View.INVISIBLE
        operateView.setOnClickListener {
//            Toast.makeText(context, "点击编辑$name", Toast.LENGTH_SHORT).show()
            onRegionOperateViewClickListener?.invoke(vId, name, REGION_TYPE_BOX)
        }
        val otv_mlp = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
//        otv_mlp.marginStart = lineDotStart.x + lineRegionSize.width / 2
//        otv_mlp.topMargin = lineDotStart.y -
        this.addView(operateView, otv_mlp)
        boxOperateViews[vId] = operateView //沿用规则的vId
        //
        boxView.setOnRegionViewSizeChangeListener { boxRegionRect ->
            Log.e(TAG, "addBoxView: setOnRegionViewSizeChangeListener")
            onRegionViewSizeChangeListener?.invoke(boxView)
            //
            layoutBoxOperateView(boxView, operateView)
        }
    }

    private fun layoutBoxOperateView(boxView: BoxView, operateView: View) {
        if (operateView.width == 0 && operateView.height == 0) {
            boxView.post {
                layout_box_otv(boxView, operateView)
            }
        } else {
            layout_box_otv(boxView, operateView)
        }
    }

//    private fun getMLayoutParams(): MarginLayoutParams {
//        val mlp = MarginLayoutParams(LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
////        mlp.marginStart = lineDotStart.x + lineViewSize.width / 2
////        mlp.topMargin = lineDotStart.y + lineViewSize.height
//        return mlp
//    }


    fun getDotViews(): LinkedHashMap<Int, DotView> {
        return dotViews
    }

    fun getLineViews(): LinkedHashMap<Int, LineView> {
        return lineViews
    }

    fun getBoxViews(): LinkedHashMap<Int, BoxView> {
        return boxViews
    }

    fun getDotPointsList(): MutableList<Point> {
        var dotPointsList: MutableList<Point> = mutableListOf()
        dotViews.entries.forEach { (vId, dotView) ->
            val dotPoint = dotView.getDotPoint()
            Log.e(TAG, "dotPoint: $dotPoint")
            dotPointsList.add(dotPoint)
        }
        return dotPointsList
    }

    fun getLinePointsList(): MutableList<Pair<Point, Point>> {
        var linePointsList: MutableList<Pair<Point, Point>> = mutableListOf()
        lineViews.entries.forEach { (vId, lineView) ->
            val startEndPoints = lineView.getStartEndPoints()
            Log.e(TAG, "startEndPoints: $startEndPoints")
            linePointsList.add(startEndPoints)
        }
        return linePointsList
    }

    fun getBoxPointsList(): MutableList<Pair<Point, Point>> {
        var boxPointsList: MutableList<Pair<Point, Point>> = mutableListOf()
        boxViews.entries.forEach { (vId, boxView) ->
            val startEndPoints = boxView.getStartEndPoints()
            Log.e(TAG, "startEndPoints: $startEndPoints")
            boxPointsList.add(startEndPoints)
        }
        return boxPointsList
    }

    fun removeAll() {
        //规则
        dotViews.entries.forEach { (vId, dotView) ->
            this.removeView(dotView)
        }
        dotViews.clear()
        //
        lineViews.entries.forEach { (vId, lineView) ->
            this.removeView(lineView)
        }
        lineViews.clear()
        //
        boxViews.entries.forEach { (vId, boxView) ->
            this.removeView(boxView)
        }
        boxViews.clear()
        //规则的操作view
//        lineOperateViews.entries.forEach { (vId, operateView) ->
//            this.removeView(operateView)
//        }
//        lineOperateViews.clear()
        //
        boxOperateViews.entries.forEach { (vId, operateView) ->
            this.removeView(operateView)
        }
        boxOperateViews.clear()
    }

    fun removeDot(key: Int) {
        val dotView = dotViews[key]
        this.removeView(dotView)
        dotViews.remove(key)
    }

    fun removeLine(key: Int) {
        val lineView = lineViews[key]
        this.removeView(lineView)
        lineViews.remove(key)
    }

    fun removeBox(key: Int) {
        val boxView = boxViews[key]
        this.removeView(boxView)
        boxViews.remove(key)
    }

    fun setDotViewSelected(viewId: Int, sel: Boolean) {
        dotViews.entries.forEach { (vId, dotView) ->
            if (viewId == vId) {
//                dotView.seTVis(sel)
            }
        }
    }

    fun setLineViewSelected(viewId: Int, sel: Boolean) {
        lineViews.entries.forEach { (vId, lineView) ->
            if (viewId == vId) {
//                lineView.setShowLineDot(sel)
            }
        }
    }

    fun setBoxViewSelected(viewId: Int, sel: Boolean) {
        boxViews.entries.forEach { (vId, boxView) ->
            if (viewId == vId) {
//                boxView.
            }
        }
    }


    fun setAllRegionViewShow(show: Boolean) {
        if (!show) {
            //规则都不显示
            this.setAllOperatePointVisible(false)
            this.setAllOperateViewVisible(false)
        }
        //
        dotViews.entries.forEach { (vId, dotView) ->
            dotView.setRegionShow(show)
        }

        lineViews.entries.forEach { (vId, lineView) ->
            lineView.setRegionShow(show)
        }

        boxViews.entries.forEach { (vId, boxView) ->
            boxView.setRegionShow(show)
        }
    }

    fun setRegionViewFocus(viewId: Int) {
        //先clear
        this.setAllOperatePointVisible(false)
        this.setAllOperateViewVisible(false)
        //
        dotViews.entries.forEach { (vId, dotView) ->
            if (viewId == vId) {
                dotView.setOperatePointShow(true)
                dotView.setOperateViewShow(true)
            } else {
                dotView.setOperatePointShow(false)
                dotView.setOperateViewShow(false)
            }
        }
        lineViews.entries.forEach { (vId, lineView) ->
            if (viewId == vId) {
                Log.e(TAG, "initListener: qqtest03 vId=${vId}")
                lineView.setOperatePointShow(true)
//                lineOperateViews[vId]?.let { operateView ->
//                    layoutLineOperateView(lineView, operateView)
//                    operateView.visibility = View.VISIBLE
//                }
                lineView.setOperateViewShow(true)
            } else {
                lineView.setOperatePointShow(false)
//                lineOperateViews[vId]?.visibility = View.INVISIBLE
                lineView.setOperateViewShow(false)
            }
        }
        boxViews.entries.forEach { (vId, boxView) ->
            if (viewId == vId) {
                Log.e(TAG, "initListener: qqtest04 vId=${vId}")
                boxView.setOperatePointShow(true)
                boxOperateViews[vId]?.let { operateView ->
                    layoutBoxOperateView(boxView, operateView)
                    operateView.visibility = View.VISIBLE
                }
            } else {
                boxView.setOperatePointShow(false)
                boxOperateViews[vId]?.visibility = View.INVISIBLE
            }
        }
    }

    fun setAllOperatePointVisible(visible: Boolean) {
        dotViews.entries.forEach { (vId, dotView) ->
            dotView.setOperatePointShow(visible)
        }
        lineViews.entries.forEach { (vId, lineView) ->
            lineView.setOperatePointShow(visible)
        }
        boxViews.entries.forEach { (vId, boxView) ->
            boxView.setOperatePointShow(visible)
        }
    }

    fun setAllOperateViewVisible(visible: Boolean) {
        dotViews.entries.forEach { (vId, dotView) ->
            dotView.setOperateViewShow(visible)
        }
        lineViews.entries.forEach { (vId, lineView) ->
            lineView.setOperateViewShow(visible)
        }
//        lineOperateViews.entries.forEach { (vId, operateView) ->
//            operateView.visibility = if (visible) View.VISIBLE else View.INVISIBLE
//        }
        boxOperateViews.entries.forEach { (vId, operateView) ->
            operateView.visibility = if (visible) View.VISIBLE else View.INVISIBLE
        }
    }


    private var onRegionViewClickListener: ((view: View) -> Unit)? = null
    fun setOnRegionViewClickListener(listener: ((view: View) -> Unit)? = null) {
        onRegionViewClickListener = listener
    }


    private var onRegionViewMoveListener: ((view: View) -> Unit)? = null
    fun setOnRegionViewMoveListener(listener: ((view: View) -> Unit)? = null) {
        onRegionViewMoveListener = listener
    }

    private var onRegionOperateViewClickListener: ((vId: Int, name: String, type: Int) -> Unit)? =
        null

    fun setOnRegionOperateViewClickListener(listener: ((vId: Int, name: String, type: Int) -> Unit)? = null) {
        onRegionOperateViewClickListener = listener
    }


    private var onRegionViewSizeChangeListener: ((view: View) -> Unit)? = null
    fun setOnRegionViewSizeChangeListener(listener: ((view: View) -> Unit)? = null) {
        onRegionViewSizeChangeListener = listener
    }
}