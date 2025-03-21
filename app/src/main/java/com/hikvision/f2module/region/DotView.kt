package com.hik.viewer.hikmob.widget.region

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.marginEnd
import androidx.core.view.marginStart
import com.hik.library.tool.SizeTool
import com.hikvision.f2module.R
import com.hikvision.f2module.region.RegionShowLayout.Companion.EDGE_OFFSET_SIZE
import com.hikvision.f2module.utils.BitmapTool
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Created by zhufangquan on 2024/3/25.
 */
class DotView : View {
    companion object {
        private const val TAG = "DotView0302"

        var direct_left = -1
        var direct_right = 0
    }

    constructor(context: Context?) : super(context) {
        initView()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        initView()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        initView()
    }

    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        initView()
    }

    private lateinit var paint: Paint
    private lateinit var paintLine: Paint

    private lateinit var bmpDot: Bitmap
    private lateinit var bmpDotSel: Bitmap
    private lateinit var bmpDelete: Bitmap
    private var bmpDeleteRect = RectF()

    //    private  var bmpDotRect = RectF()
    private var lineWid = SizeTool.dp2px(16)
    private var lineSize = 2

//    private var bmpDotPoint = PointF(0F, 0F)

    //    private var bmpDotLeft = 0F
//    private var bmpDotTop = 0F
    private fun initView() {
        paint = Paint()
        paint.isAntiAlias = true
//        paint.style = Paint.Style.STROKE
//        paint.color = Color.RED
//        paint.strokeWidth = 3F

        paintLine = Paint()
        paintLine.isAntiAlias = true
        paintLine.style = Paint.Style.STROKE
        paintLine.color = Color.WHITE
        paintLine.strokeWidth = lineSize.toFloat()
//        rectF = RectF()
//        rectF.set(110F, 120F, 300F, 400F)


        val bmpDotDrawable = ContextCompat.getDrawable(context, R.drawable.dot_indicator) ?: return
        val bmpDotSelDrawable =
            ContextCompat.getDrawable(context, R.drawable.dot_indicator_selected) ?: return

        //        bmpDot = BitmapFactory.decodeResource(resources, R.drawable.dot_indicator)
        val bmpSize = SizeTool.dp2px(10).toFloat()
        //
        val bmpDotTmp = BitmapTool.drawableToBitmap(bmpDotDrawable)
        bmpDot = BitmapTool.scale(bmpDotTmp, bmpSize, bmpSize)
        //
        val bmpDotSelTmp = BitmapTool.drawableToBitmap(bmpDotSelDrawable)
        bmpDotSel = BitmapTool.scale(bmpDotSelTmp, bmpSize, bmpSize)
        //
        bmpDelete = BitmapFactory.decodeResource(resources, R.drawable.offline_deletetemp_nor)


//        bmpDotLeft = bmpDotPoint.x - bmpDot.width / 2
//        bmpDotTop = bmpDotPoint.y - bmpDot.height / 2
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

//        Log.e(TAG, "onMeasure: ${bitmap.width},${bitmap.height}")
        val wid = this.paddingStart + bmpDot.width + lineWid + bmpDelete.width + this.paddingEnd
        val hei = this.paddingTop + max(bmpDot.width, bmpDelete.width) + this.paddingBottom
        setMeasuredDimension(wid, hei)

        //
        refreshSize(measuredWidth.toFloat(), measuredHeight.toFloat())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        refreshSize(w.toFloat(), h.toFloat())
    }

    private fun refreshSize(wid: Float, hei: Float) {

        val offsetSize = EDGE_OFFSET_SIZE //边缘限制
        canOutWid = bmpDot.width / 2 + min(paddingStart, paddingEnd) - offsetSize
        canOutHei = (hei / 2).toInt() - offsetSize
//        if (direct == direct_left) {
//
//        }else if (direct == direct_right){
//
//        }
        val xxx = Rect(this.left, this.top, this.right, this.bottom)
        Log.e(TAG, "onSizeChanged: zfq xxx=$xxx")
        val yyy = getDotPoint()
        onRegionViewSizeChangeListener?.invoke()
    }


    private var downPoint = Point()
    private var lastPoint = Point()

    private var originViewRect = Rect()
    private var newViewRect = Rect()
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
                var disX = event.rawX.toInt() - downPoint.x
                var disY = event.rawY.toInt() - downPoint.y
                val diffX = event.rawX.toInt() - lastPoint.x
                val diffY = event.rawY.toInt() - lastPoint.y
                if ((abs(disX) > 10 || abs(disY) > 10) && regionShow) { //regionShow!!!
                    newViewRect.left = originViewRect.left + disX
                    newViewRect.top = originViewRect.top + disY
                    newViewRect.right = originViewRect.right + disX
                    newViewRect.bottom = originViewRect.bottom + disY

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

                    if (directReverse) {
                        //线、叉在左侧
                        if (newViewRect.right < parentView.right - (this.width - bmpDot.width - paddingEnd)) {
                            setDirectReverse(false)
                            //通过篡改 originViewRect 变相实现 fixme
                            originViewRect.left =
                                originViewRect.left + (this.width - bmpDot.width - paddingEnd)
                            originViewRect.right =
                                originViewRect.right + (this.width - bmpDot.width - paddingEnd)
                            newViewRect.left = originViewRect.left + disX
                            newViewRect.right = newViewRect.left + this.width
//                            disX =  disX + (this.width - bmpDot.width)
//                            newViewRect.left = originViewRect.left + disX
//                            newViewRect.right = newViewRect.left + this.width
                        }
                    } else {
                        //线、叉在右侧
                        if (newViewRect.right > parentView.right - paddingEnd) {
                            setDirectReverse(true)
                            //通过篡改 originViewRect 变相实现 fixme
                            originViewRect.left =
                                originViewRect.left - (this.width - bmpDot.width - paddingEnd)
                            originViewRect.right =
                                originViewRect.right - (this.width - bmpDot.width - paddingEnd)
                            newViewRect.left = originViewRect.left + disX
                            newViewRect.right = newViewRect.left + this.width
//                            disX =  disX - (this.width - bmpDot.width)
//                            newViewRect.left = newViewRect.left -  (this.width - bmpDot.width)
//                            newViewRect.right = newViewRect.left + this.width
                        }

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
                    if (bmpDeleteRect.contains(
                            event.x,
                            event.y
                        ) && operateViewShow
                    ) { //operateViewShow!!!
                        //todo
                        onOperateViewListener?.invoke(0)
                    } else {
                        //callOnClick()
                        performClick()
                    }
                }
                //
                onRegionViewUpListener?.invoke(this)
                //
                downPoint.set(0, 0)
                lastPoint.set(0, 0)
//                downLineDirectLR_Reverse = false
//                downLineDirectTB_Reverse = false
//                touchArea = TOUCH_NONE
            }
        }

        return super.onTouchEvent(event)
    }

    private fun dealDown(event: MotionEvent) {

    }


    private var canOutWid = 0
    private var canOutHei = 0
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!regionShow) {
            Log.e(TAG, "onDraw: 不显示内容")
            return
        }
//        canvas.drawColor(Color.YELLOW)

        Log.e(TAG, "onDraw: left=$left top=$top right=$right bottom=$bottom")
        var bmpDotLeft = 0F
        var bmpDotTop = 0F
        if (directReverse) {
            //线、叉在左侧
            bmpDotLeft = (this.width - bmpDot.width - this.paddingEnd).toFloat()
        } else {
            bmpDotLeft = 0F + this.paddingStart
        }
        bmpDotTop = (this.height / 2 - bmpDot.height / 2).toFloat()
        canvas.drawBitmap(bmpDot, bmpDotLeft, bmpDotTop, paint)
//
        var startX = 0F
        var startY = 0F
        var stopX = 0F
        var stopY = 0F
        var bmpDeleteLeft = 0F
        var bmpDeleteTop = 0F
        if (directReverse) {
            //线、叉在左侧
            startX = bmpDotLeft - lineWid
            startY = bmpDotTop + bmpDot.height / 2
            stopX = startX + lineWid
            stopY = startY

            bmpDeleteLeft = startX - bmpDelete.width
            bmpDeleteTop = startY - bmpDelete.height / 2
        } else {
            //线、叉在右侧
            startX = bmpDotLeft + bmpDot.width
            startY = bmpDotTop + bmpDot.height / 2
            stopX = startX + lineWid
            stopY = startY

            bmpDeleteLeft = stopX
            bmpDeleteTop = startY - bmpDelete.height / 2
        }
        canvas.drawLine(startX, startY, stopX, stopY, paintLine)

        if (operateViewShow) {
            bmpDeleteRect.set(
                bmpDeleteLeft,
                bmpDeleteTop,
                bmpDeleteLeft + bmpDelete.width,
                bmpDeleteTop + bmpDelete.height
            )
            canvas.drawBitmap(bmpDelete, bmpDeleteLeft, bmpDeleteTop, paint)
        }
    }


    private var directReverse = false
    private fun setDirectReverse(directReverse: Boolean) {
        this.directReverse = directReverse
        invalidate()
    }

    fun getDirectReverse(): Boolean {
        return directReverse
    }

    fun getBmpDotWid(): Int {
        return bmpDot.width
    }

    fun getDotPoint(): Point {
        Log.e(TAG, "getDotPoint: marginStart=${this.marginStart} marginEnd=${this.marginEnd}")
        Log.e(TAG, "getDotPoint: left=${this.left} top=${this.top}")
        val bmpDotPoint = Point()
        if (directReverse) {
            //线、叉在左侧
            bmpDotPoint.x = this.right - bmpDot.width / 2 - this.paddingEnd
            bmpDotPoint.y = this.top + this.height / 2
        } else {
            //线、叉在右侧
            bmpDotPoint.x = this.left + bmpDot.width / 2 + this.paddingStart
            bmpDotPoint.y = this.top + this.height / 2
        }
        return bmpDotPoint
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

    private var onOperateViewListener: ((u: Int) -> Unit)? = null

    fun setOnOperateViewClickListener(listener: ((u: Int) -> Unit)? = null) {
        onOperateViewListener = listener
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
}