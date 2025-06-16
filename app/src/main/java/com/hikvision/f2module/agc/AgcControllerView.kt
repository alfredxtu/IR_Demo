package com.hikvision.f2module.agc

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.Log
import android.util.Size
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.animation.LinearInterpolator
import android.widget.TextView
import androidx.annotation.IntDef
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.core.widget.TextViewCompat
import com.hik.library.tool.SizeTool
import java.math.BigDecimal
import java.math.RoundingMode
import com.hikvision.f2module.R
import com.hikvision.f2module.utils.ModuleType
import com.hikvision.f2module.utils.TmpAccuracyHelper
import hik.common.yyrj.uicommon.widget.TriangleDrawable
import java.text.DecimalFormat


/**
 * @Author:   Wu Youliang
 * @Create:   2022/08/29  10:57
 * @Company:  Hangzhou HikVision CO.,LTD.
 */

class AgcControllerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    companion object {
        const val TAG = "AgcControllerView"

        const val MODE_AUTO = 0x0000              //全自动AGC(默认)
        const val MODE_MANUAL_BOTH = 0x0001       //全手动AGC
        const val MODE_MANUAL_UPPER = 0x0002      //高温手动AGC
        const val MODE_MANUAL_LOWER = 0x0003      //低温手动AGC

        const val ADJUST_TYPE_NONE = 0x0000       //未选中，不调节
        const val ADJUST_TYPE_DOWN = 0x0001       //调节AGC下限
        const val ADJUST_TYPE_UP = 0x0002         //调节AGC上限
        const val ADJUST_TYPE_CENTER = 0x0003     //调节AGC整体

        const val DEFAULT_MAX_ENV_TEMP = 0f       //默认环境最高温
        const val DEFAULT_MIN_ENV_TEMP = 0f       //默认环境最低温
        const val DEFAULT_AGC_TEMP_DIFF = 2f      //默认AGC最小温差

        const val TOUCH_TOLERANCE = 40            //触摸容差：触摸点偏差小于100像素视为有效触摸
        const val SEEK_BAR_WIDTH = 16
    }

    fun setNeedShadow(needShadow: Boolean) {
        if (needShadow) {
            maxEnvTempLabel.setShadowLayer(
                1F,
                0F,
                SizeTool.dp2px(1).toFloat(),
                Color.parseColor("#80000000")
            )
            minEnvTempLabel.setShadowLayer(
                1F,
                0F,
                SizeTool.dp2px(1).toFloat(),
                Color.parseColor("#80000000")
            )
        } else {
            maxEnvTempLabel.setShadowLayer(0F, 0F, 0F, Color.parseColor("#00000000"))
            minEnvTempLabel.setShadowLayer(0F, 0F, 0F, Color.parseColor("#00000000"))
        }
    }

    //默认AGC上限值
    private var maxEnvTemp = DEFAULT_MAX_ENV_TEMP
    private fun setMaxEnvTemp(newMaxEnvTemp: Float) {
        Log.d(TAG, "setMaxEnvTemp:newMaxEnvTemp $newMaxEnvTemp")
        maxEnvTemp = newMaxEnvTemp
//        if (newMaxEnvTemp - minEnvTemp >= minTempDiff) {
        //更新每个单位所占的像素
        resetPxPerUnit()
//        }
    }

    fun getMaxEnvTemp() = tempRestore(maxEnvTemp)

    //默认AGC下限值
    private var minEnvTemp = DEFAULT_MIN_ENV_TEMP
    private fun setMinEnvTemp(newMinEnvTemp: Float) {
        Log.d(TAG, "setMinEnvTemp:newMinEnvTemp $newMinEnvTemp")
        minEnvTemp = newMinEnvTemp
//        if (maxEnvTemp - newMinEnvTemp >= minTempDiff) {
        //更新每个单位所占的像素
        resetPxPerUnit()
//        }
    }

    private var refreshLocked = false

    fun getMinEnvTemp() = tempRestore(minEnvTemp)

    //差值，最大值最小值差值不小于差值
    var minTempDiff = DEFAULT_AGC_TEMP_DIFF

    private var currentTempDiff = 0f

    //温度单位:1-摄氏温度   2-华氏温度   3-开尔文温度
    private var tempUnit: Int = 1

    //默认AGC最大值
    private var upperAgcTemp = 300f
    fun setUpperAgcTemp(temp: Float) {
        val convertedTemp = tempConvert(temp)
        if (upperAgcTemp == convertedTemp) return

        if (convertedTemp - lowerAgcTemp >= minTempDiff) {
            upperAgcTemp = convertedTemp
            Log.d(TAG, "setUpperAgcTemp: Success")
        } else {
            upperAgcTemp = lowerAgcTemp + minTempDiff
            Log.d(TAG, "setUpperAgcTemp: Fail")
        }
        currentTempDiff = upperAgcTemp - lowerAgcTemp
        Log.d(TAG, "currentTempDiff: $currentTempDiff")

        upperAgcTempLabel.text = formatTemp(upperAgcTemp)
        upperAgcTempLabelV.text = formatTemp(upperAgcTemp)
        setPseudoColorBarMargin()
    }

    fun getUpperAgcTemp() = tempRestore(upperAgcTemp)

    //默认AGC最小值
    private var lowerAgcTemp = -300f
    fun setLowerAgcTemp(temp: Float) {
        val convertedTemp = tempConvert(temp)

        if (lowerAgcTemp == convertedTemp) return
        if (upperAgcTemp - convertedTemp >= minTempDiff) {
            lowerAgcTemp = convertedTemp
            Log.d(TAG, "setLowerAgcTemp: Success")
        } else {
            lowerAgcTemp = upperAgcTemp - minTempDiff
            Log.d(TAG, "setLowerAgcTemp: Fail : $lowerAgcTemp")
        }
        currentTempDiff = upperAgcTemp - lowerAgcTemp
        Log.d(TAG, "currentTempDiff: $currentTempDiff")

        lowerAgcTempLabel.text = formatTemp(lowerAgcTemp)
        lowerAgcTempLabelV.text = formatTemp(lowerAgcTemp)
        setPseudoColorBarMargin()
    }

    fun getLowerAgcTemp() = tempRestore(lowerAgcTemp)

    private var pxPerUnit = 0f

    private var seekBarHeight = 0

    /**
     * 手动AGC的白色边框
     */
    private lateinit var maskView: View

    /**
     * 全手动AGC上下尖尖的View
     */
    private lateinit var upperIndexView: View
    private lateinit var lowerIndexView: View

    //AGC上限锁
    private lateinit var upperAgcTempLock: TextView

    //AGC下限锁
    private lateinit var lowerAgcTempLock: TextView

    //环境最高温标签
    private lateinit var maxEnvTempLabel: TextView

    //环境最低温标签
    private lateinit var minEnvTempLabel: TextView

    //AGC上限温度标签
    private lateinit var upperAgcTempLabel: TextView
    private lateinit var upperAgcTempLabelV: TextView

    //AGC下限温度标签
    private lateinit var lowerAgcTempLabel: TextView
    private lateinit var lowerAgcTempLabelV: TextView

    //AGC背景图
    private lateinit var progressBackground: View

    //AGC伪彩条
    private lateinit var pseudoColorBar: View

    //伪彩条的布局条件
    private var pseudoColorBarMarginTop = 0
    private var pseudoColorBarMarginBottom = 0

    private var lastAdjust = ADJUST_TYPE_NONE

    private var isVisibleTemp = true //默认显示最高最低温度

    private val pseudoColorBarTouchListener = object : OnTouchListener {

        private var lastTouchY = -1f

        @AdjustType
        private var adjustType = ADJUST_TYPE_NONE

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouch(v: View, event: MotionEvent): Boolean {

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchY = event.rawY

                    val location = IntArray(2)
                    v.getLocationOnScreen(location)
                    val top = location[1]
                    val bottom = location[1] + v.height

                    return if (event.rawY - top <= TOUCH_TOLERANCE) {
                        Log.d(TAG, "SeekBar  UP")
                        adjustType = ADJUST_TYPE_UP
                        true
                    } else if (bottom - event.rawY <= TOUCH_TOLERANCE) {
                        Log.d(TAG, "SeekBar  DOWN")
                        adjustType = ADJUST_TYPE_DOWN
                        true
                    } else {
                        if (mode == MODE_MANUAL_BOTH) {
                            refreshLocked = true
                            currentTempDiff = upperAgcTemp - lowerAgcTemp
                            Log.d(TAG, "currentTempDiff: $currentTempDiff")
                            adjustType = ADJUST_TYPE_CENTER
                            true
                        } else {
                            false
                        }
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    val dy = (event.rawY - lastTouchY).toInt()
                    when (adjustType) {
                        ADJUST_TYPE_UP -> {
                            //调节上限
                            dealWithUpperMove(dy)
                        }

                        ADJUST_TYPE_DOWN -> {
                            //调节下限
                            dealWithLowerMove(dy)
                        }

                        else -> {
                            //调节整体
                            dealWithTotalMove(dy)
                        }
                    }
                    lastTouchY = event.rawY
                }

                MotionEvent.ACTION_UP -> {
                    lastTouchY = -1f
                    adjustType = ADJUST_TYPE_NONE
                    refreshLocked = false
                    invokeAgcStatusChanged(true)
                }
            }
            return true
        }
    }

    fun getBackgroundView(): View {
        return progressBackground
    }

    fun getAGCUpperLockView(): View {
        return upperAgcTempLock
    }

    fun getAGCLowerLockView(): View {
        return lowerAgcTempLock
    }

    fun getLowerTempView(): View {
        return minEnvTempLabel
    }

    private val upLabelTouchListener = object : OnTouchListener {

        private var lastTouchY = -1f

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouch(v: View, event: MotionEvent): Boolean {

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchY = event.rawY

                }

                MotionEvent.ACTION_MOVE -> {
                    val dy = (event.rawY - lastTouchY).toInt()
                    //调节上限
                    dealWithUpperMove(dy)
                    lastTouchY = event.rawY
                }

                MotionEvent.ACTION_UP -> {
                    lastTouchY = -1f
                    invokeAgcStatusChanged(true)
                }
            }
            return true
        }
    }

    private val downLabelTouchListener = object : OnTouchListener {

        private var lastTouchY = -1f

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouch(v: View, event: MotionEvent): Boolean {

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchY = event.rawY
                }

                MotionEvent.ACTION_MOVE -> {
                    val dy = (event.rawY - lastTouchY).toInt()
                    //调节下限
                    dealWithLowerMove(dy)
                    lastTouchY = event.rawY
                }

                MotionEvent.ACTION_UP -> {
                    lastTouchY = -1f
                    invokeAgcStatusChanged(true)
                }
            }
            return true
        }
    }

    @IntDef(MODE_AUTO, MODE_MANUAL_BOTH, MODE_MANUAL_UPPER, MODE_MANUAL_LOWER)
    @Retention(AnnotationRetention.SOURCE)
    annotation class Mode

    @IntDef(ADJUST_TYPE_DOWN, ADJUST_TYPE_UP, ADJUST_TYPE_NONE)
    @Retention(AnnotationRetention.SOURCE)
    annotation class AdjustType

    @Mode
    private var mode = MODE_AUTO

    fun getMode(): Int {
        return mode
    }

    /**
     * manual true 手点设置
     * manual false 代码设置
     */
    fun setMode(newMode: Int, manual: Boolean, isNotListener: Boolean = false) {
        Log.d(TAG, "setMode:newMode  $newMode")
        if (mode == newMode) return
        when (newMode) {
            MODE_AUTO -> {//可调整的自动AGC
                maskView.isVisible = false
                lowerIndexView.isVisible = false
                upperIndexView.isVisible = false

                lowerAgcTempLock.isSelected = true
                upperAgcTempLock.isSelected = true
                upperAgcTempLabel.visibility = INVISIBLE
                upperAgcTempLabelV.visibility = INVISIBLE
                lowerAgcTempLabel.visibility = INVISIBLE
                lowerAgcTempLabelV.visibility = INVISIBLE
            }

            MODE_MANUAL_BOTH -> {//高低温均手动
                maskView.isVisible = true
//                lowerIndexView.isVisible = true
                lowerIndexView.isVisible = false //2024-8-20 做YN项目时候去掉三角显示
//                upperIndexView.isVisible = true
                upperIndexView.isVisible = false //2024-8-20 做YN项目时候去掉三角显示

                lowerAgcTempLock.isSelected = false
                upperAgcTempLock.isSelected = false
                //防止由半手动，切换为全手动时，上下限小于2的情况
                if (mode == MODE_MANUAL_UPPER) {
                    if (upperAgcTemp - lowerAgcTemp < minTempDiff) {
                        lowerAgcTemp = upperAgcTemp - minTempDiff
                        lowerAgcTempLabel.text = formatTemp(lowerAgcTemp)
                        lowerAgcTempLabelV.text = formatTemp(lowerAgcTemp)
                    }
                }

                //防止由半手动，切换为全手动时，上下限小于2的情况
                if (mode == MODE_MANUAL_LOWER) {
                    if (upperAgcTemp - lowerAgcTemp < minTempDiff) {
                        upperAgcTemp = lowerAgcTemp + minTempDiff
                        upperAgcTempLabel.text = formatTemp(upperAgcTemp)
                        upperAgcTempLabelV.text = formatTemp(upperAgcTemp)
                    }
                }
            }

            MODE_MANUAL_UPPER -> {//高温手动，低温自动
                maskView.isVisible = true
                lowerIndexView.isVisible = false
                upperIndexView.isVisible = false

                upperAgcTempLock.isSelected = false
                lowerAgcTempLock.isSelected = true
                lowerAgcTempLabel.visibility = INVISIBLE
                lowerAgcTempLabelV.visibility = INVISIBLE
            }

            MODE_MANUAL_LOWER -> {//高温自动，低温手动
                maskView.isVisible = true
                lowerIndexView.isVisible = false
                upperIndexView.isVisible = false

                upperAgcTempLock.isSelected = true
                lowerAgcTempLock.isSelected = false
                upperAgcTempLabel.visibility = INVISIBLE
                upperAgcTempLabelV.visibility = INVISIBLE
            }
        }
        mode = newMode
        setUpperLabelByOrientation()
        setLowerLabelByOrientation()
        setPseudoColorBarMargin()
        if (!isNotListener) {
            invokeAgcStatusChanged(manual)
        }
    }

    private var labelTypeface: Typeface

    init {
        //2023-7-31
        labelTypeface = Typeface.createFromAsset(context.assets, "NotoSans-Regular.ttf")

        initAttrs(attrs)
        initChildViewId()

        initUpperAgcTempLock()
        initLowerAgcTempLock()

        initMaxEnvTempLabel()
        initMinEnvTempLabel()

        initProgressBackground()
        initPseudoColorBar()

        initUpperAgcTempLabel()
        initLowerAgcTempLabel()

        initMaskView()
    }

    private fun initAttrs(attrs: AttributeSet?) {
        val ta = context.obtainStyledAttributes(attrs, R.styleable.AgcControllerView)
        maxEnvTemp = ta.getFloat(R.styleable.AgcControllerView_maxValue, DEFAULT_MAX_ENV_TEMP)
        minEnvTemp = ta.getFloat(R.styleable.AgcControllerView_minValue, DEFAULT_MIN_ENV_TEMP)
        minTempDiff = ta.getFloat(R.styleable.AgcControllerView_tempDiff, DEFAULT_AGC_TEMP_DIFF)
        resetPxPerUnit()
        ta.recycle()
    }

    private fun initChildViewId() {
        upperAgcTempLock = TextView(context).apply {
            id = generateViewId()
            isSelected = true
            visibility = INVISIBLE
            setBackgroundResource(R.drawable.selector_lock)
            setOnClickListener {
                it.isSelected = !it.isSelected
                setMode(
                    when (mode) {
                        MODE_AUTO -> MODE_MANUAL_UPPER
                        MODE_MANUAL_BOTH -> MODE_MANUAL_LOWER
                        MODE_MANUAL_UPPER -> MODE_AUTO
                        MODE_MANUAL_LOWER -> MODE_MANUAL_BOTH
                        else -> MODE_MANUAL_UPPER
                    }, true
                )
            }
        }
        maxEnvTempLabel = TextView(context).apply {
            id = generateViewId()
            text = formatTemp(maxEnvTemp)
            textSize = 14f
            maxLines = 1
            gravity = Gravity.CENTER
            visibility = INVISIBLE
            setBackgroundResource(R.drawable.shape_agc_temp)
            setTextColor(Color.WHITE)
            //2023-7-31
            typeface = labelTypeface
            includeFontPadding = false
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,
                8,
                14,
                1,
                TypedValue.COMPLEX_UNIT_SP
            )
        }
        progressBackground = View(context).apply {
            id = generateViewId()
            setBackgroundResource(R.drawable.shape_agc_background)
        }
        pseudoColorBar = View(context).apply {
            id = generateViewId()
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                colors = intArrayOf(
                    Color.parseColor("#FFFFF9"),
                    Color.parseColor("#FFF5A8"),
                    Color.parseColor("#F0790C"),
                    Color.parseColor("#CB1974"),
                    Color.parseColor("#150074"),
                    Color.parseColor("#000000"),
                ) //添加颜色组
                gradientType = GradientDrawable.LINEAR_GRADIENT //设置线性渐变
                orientation = GradientDrawable.Orientation.TOP_BOTTOM //设置渐变方向
            }
            setOnTouchListener(pseudoColorBarTouchListener)
        }
        minEnvTempLabel = TextView(context).apply {
            id = generateViewId()
            text = formatTemp(minEnvTemp)
            textSize = 14f
            maxLines = 1
            gravity = Gravity.CENTER
            visibility = INVISIBLE
            setBackgroundResource(R.drawable.shape_agc_temp)
            setTextColor(Color.WHITE)
            //2023-7-31
            typeface = labelTypeface
            includeFontPadding = false
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,
                8,
                14,
                1,
                TypedValue.COMPLEX_UNIT_SP
            )
        }
        lowerAgcTempLock = TextView(context).apply {
            id = generateViewId()
            isSelected = true
            visibility = INVISIBLE
            setBackgroundResource(R.drawable.selector_lock)
            setOnClickListener {
                it.isSelected = !it.isSelected
                setMode(
                    when (mode) {
                        MODE_AUTO -> MODE_MANUAL_LOWER
                        MODE_MANUAL_BOTH -> MODE_MANUAL_UPPER
                        MODE_MANUAL_UPPER -> MODE_MANUAL_BOTH
                        MODE_MANUAL_LOWER -> MODE_AUTO
                        else -> MODE_MANUAL_LOWER
                    }, true
                )
            }
        }
    }

    private fun initUpperAgcTempLock() {
        val layoutParams = LayoutParams(dp2px(36), dp2px(36)).apply {
            topToTop = LayoutParams.PARENT_ID
            endToEnd = LayoutParams.PARENT_ID
        }
        addView(upperAgcTempLock, layoutParams)
    }

    private fun initLowerAgcTempLock() {
        val layoutParams = LayoutParams(dp2px(36), dp2px(36)).apply {
            startToStart = upperAgcTempLock.id
            endToEnd = upperAgcTempLock.id
            bottomToBottom = LayoutParams.PARENT_ID
        }
        addView(lowerAgcTempLock, layoutParams)
    }

    private fun initMaxEnvTempLabel() {
        val layoutParams = LayoutParams(dp2px(40), dp2px(20)).apply {
            startToStart = upperAgcTempLock.id
            endToEnd = upperAgcTempLock.id
            topToBottom = upperAgcTempLock.id
            topMargin = dp2px(5)
        }
        addView(maxEnvTempLabel, layoutParams)
    }

    private fun initMinEnvTempLabel() {
        val layoutParams = LayoutParams(dp2px(40), dp2px(20)).apply {
            startToStart = lowerAgcTempLock.id
            endToEnd = lowerAgcTempLock.id
            bottomToTop = lowerAgcTempLock.id
            bottomMargin = dp2px(5)
        }
        addView(minEnvTempLabel, layoutParams)
    }

    private fun initProgressBackground() {
        val width = dp2px(SEEK_BAR_WIDTH + 2)
        val layoutParams = LayoutParams(width, 0).apply {
            startToStart = maxEnvTempLabel.id
            endToEnd = maxEnvTempLabel.id
            topToBottom = maxEnvTempLabel.id
            bottomToTop = minEnvTempLabel.id
            topMargin = dp2px(5)
            bottomMargin = dp2px(5)
        }
        addView(progressBackground, layoutParams)
    }

    private fun initPseudoColorBar() {
        val width = dp2px(SEEK_BAR_WIDTH)

        pseudoColorBarMarginTop = dp2px(1)
        pseudoColorBarMarginBottom = dp2px(1)
        Log.d(TAG, "pseudoColorBarMarginBottom1: $pseudoColorBarMarginBottom")

        val layoutParams = LayoutParams(width, 0).apply {
            startToStart = progressBackground.id
            topToTop = progressBackground.id
            endToEnd = progressBackground.id
            bottomToBottom = progressBackground.id
            this.topMargin = pseudoColorBarMarginTop
            this.bottomMargin = pseudoColorBarMarginBottom
        }
        addView(pseudoColorBar, layoutParams)
    }

    private fun initUpperAgcTempLabel() {
        upperAgcTempLabel = TextView(context).apply {
            text = formatTemp(upperAgcTemp)
            visibility = INVISIBLE
            textSize = 16f
            gravity = Gravity.CENTER
            maxLines = 1
            elevation = dp2px(5).toFloat()
            setTextColor(ContextCompat.getColor(context, R.color.agc_label_text))
            setBackgroundResource(R.drawable.agc_label_up)
            setOnTouchListener(upLabelTouchListener)
            setPadding(dp2px(4), dp2px(3), dp2px(6), 0)
            //2023-7-31
            typeface = labelTypeface
            includeFontPadding = false
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,
                10,
                16,
                1,
                TypedValue.COMPLEX_UNIT_SP
            )
        }
        val layoutParams = LayoutParams(dp2px(50), dp2px(30)).apply {
            endToStart = pseudoColorBar.id
            bottomToTop = pseudoColorBar.id
            marginEnd = dp2px(5)
        }
        addView(upperAgcTempLabel, layoutParams)

        upperAgcTempLabelV = TextView(context).apply {
            visibility = INVISIBLE
            textSize = 16f
            gravity = Gravity.CENTER
            maxLines = 1
            rotation = 90f
            elevation = dp2px(5).toFloat()
            setTextColor(ContextCompat.getColor(context, R.color.agc_label_text))
            setBackgroundResource(R.drawable.agc_label_left_top)
            setOnTouchListener(upLabelTouchListener)
            //2023-7-31
            typeface = labelTypeface
            includeFontPadding = false
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,
                10,
                16,
                1,
                TypedValue.COMPLEX_UNIT_SP
            )
        }
        val layoutParamsV = LayoutParams(dp2px(50), dp2px(30)).apply {
            endToStart = pseudoColorBar.id
            bottomToTop = pseudoColorBar.id
            //marginEnd = dp2px(5)
            setMargins(0, 0, 0, dp2px(10))
        }
        addView(upperAgcTempLabelV, layoutParamsV)
    }

    private fun initLowerAgcTempLabel() {
        lowerAgcTempLabel = TextView(context).apply {
            text = formatTemp(lowerAgcTemp)
            visibility = INVISIBLE
            textSize = 16f
            maxLines = 1
            gravity = Gravity.CENTER
            elevation = dp2px(5).toFloat()
            setTextColor(ContextCompat.getColor(context, R.color.agc_label_text))
            setBackgroundResource(R.drawable.agc_label_down)
            setOnTouchListener(downLabelTouchListener)
            setPadding(dp2px(4), 0, dp2px(6), dp2px(3))
            //2023-7-31
            typeface = labelTypeface
            includeFontPadding = false
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,
                10,
                16,
                1,
                TypedValue.COMPLEX_UNIT_SP
            )
        }
        val layoutParams = LayoutParams(dp2px(50), dp2px(30)).apply {
            endToStart = pseudoColorBar.id
            topToBottom = pseudoColorBar.id
            marginEnd = dp2px(5)
        }
        addView(lowerAgcTempLabel, layoutParams)

        lowerAgcTempLabelV = TextView(context).apply {
            text = formatTemp(lowerAgcTemp)
            visibility = INVISIBLE
            textSize = 16f
            maxLines = 1
            rotation = 90f
            gravity = Gravity.CENTER
            elevation = dp2px(5).toFloat()
            setTextColor(ContextCompat.getColor(context, R.color.agc_label_text))
            setBackgroundResource(R.drawable.agc_label_right_top)
            setOnTouchListener(downLabelTouchListener)
            //2023-7-31
            typeface = labelTypeface
            includeFontPadding = false
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,
                10,
                16,
                1,
                TypedValue.COMPLEX_UNIT_SP
            )
        }
        val layoutParamsV = LayoutParams(dp2px(50), dp2px(30)).apply {
            endToStart = pseudoColorBar.id
            topToBottom = pseudoColorBar.id
            setMargins(0, dp2px(10), 0, 0)
        }
        addView(lowerAgcTempLabelV, layoutParamsV)
    }

    private fun initMaskView() {
        maskView = View(context).apply {
            id = generateViewId()
            isVisible = false
            setBackgroundResource(R.drawable.shape_agc_mask)
        }
        val maskViewLP = LayoutParams(0, 0).apply {
            startToStart = progressBackground.id
            endToEnd = progressBackground.id
            topToTop = pseudoColorBar.id
            bottomToBottom = pseudoColorBar.id
            val margin = dp2px(-1)
            setMargins(0, margin, 0, margin)
        }
        addView(maskView, maskViewLP)

        val indexWidth = dp2px(10)
        val indexHeight = dp2px(5)
        val agc_label_tr_bg = ContextCompat.getColor(context, R.color.agc_label_tr_bg)
        upperIndexView = View(context).apply {
            isVisible = false
            background = TriangleDrawable(false, agc_label_tr_bg)
        }
        val upperIndexLP = LayoutParams(indexWidth, indexHeight).apply {
            startToStart = progressBackground.id
            endToEnd = progressBackground.id
            bottomToTop = maskView.id
        }
        addView(upperIndexView, upperIndexLP)

        lowerIndexView = View(context).apply {
            isVisible = false
            background = TriangleDrawable(true, agc_label_tr_bg)
        }
        val lowerIndexLP = LayoutParams(indexWidth, indexHeight).apply {
            startToStart = progressBackground.id
            endToEnd = progressBackground.id
            topToBottom = maskView.id
        }
        addView(lowerIndexView, lowerIndexLP)
    }

    private fun resetPxPerUnit() {
        //val px = dp2px()
        val diff = maxEnvTemp - minEnvTemp
        pxPerUnit = seekBarHeight / diff
    }

    private fun getLegalTop(): IntRange {
        val tempDiffSub = if (lowerAgcTemp < minEnvTemp) {//AGC温度下限低于环境最低温
            if (minEnvTemp - lowerAgcTemp > minTempDiff) {
                0f
            } else {
                minTempDiff - (minEnvTemp - lowerAgcTemp)
            }
        } else {//AGC温度下限高于环境最低温
            if (lowerAgcTemp > maxEnvTemp - minTempDiff) {
                0f
            } else {
                minTempDiff
            }
        }

        val total = seekBarHeight + dp2px(2)
        val minHeight = tempDiffSub * pxPerUnit
        val bottom = (pseudoColorBar.layoutParams as LayoutParams).bottomMargin
        val legalTop = total - minHeight - bottom
        return IntRange(dp2px(1), legalTop.toInt())
    }

    private fun getLegalBottom(): IntRange {
        val tempDiffSub = if (upperAgcTemp > maxEnvTemp) {//AGC温度上限高于环境最低温
            if (upperAgcTemp - maxEnvTemp > minTempDiff) {
                0f
            } else {
                minTempDiff - (upperAgcTemp - maxEnvTemp)
            }
        } else {//AGC温度上限高于环境最低温
            if (upperAgcTemp < minEnvTemp + minTempDiff) {
                0f
            } else {
                minTempDiff
            }
        }

        val total = seekBarHeight + dp2px(2)
        val minHeight = tempDiffSub * pxPerUnit
        val top = (pseudoColorBar.layoutParams as LayoutParams).topMargin
        val legalBottom = total - minHeight - top
        return IntRange(dp2px(1), legalBottom.toInt())
    }

    @Deprecated("精度有点问题")
    private fun formatTempOld(temp: Float): String {
        val format = DecimalFormat("0.0")
        format.roundingMode = RoundingMode.HALF_UP
        return format.format(temp)
    }

    private fun formatTemp(temp: Float): String {
        return BigDecimal(temp.toString()).setScale(1, RoundingMode.HALF_UP).toString()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        if (seekBarHeight == 0) {
            val height = progressBackground.measuredHeight
            //Log.d(TAG, "height: $height")
            seekBarHeight = height - dp2px(2)
            resetPxPerUnit()
        }
    }

    /**
     * 设置环境最低温，最高温，并刷新视图
     */
    fun setEnvTemp(
        maxTemp: Float,
        minTemp: Float,
        maxTempChar: Char,
        minTempChar: Char,
        tempUnit: Int = 1,
        tmpLevelCode: Int,
        moduleType: ModuleType
    ) {
        if (refreshLocked) return
        //Log.d("EVN_TEMP", "tempUnit: ${this.tempUnit}   $tempUnit")
        if (this.tempUnit != tempUnit) {
            val upper = getUpperAgcTemp()
            val lower = getLowerAgcTemp()
            this.tempUnit = tempUnit
            Log.d(TAG, "lower: $lower   upper: $upper")
            convertAgcTempOnUnitChanged(upper, lower)
        }
        //
        val maxTempFixed = TmpAccuracyHelper.getTmpShowFix(maxTemp, tmpLevelCode, moduleType)
        val minTempFixed = TmpAccuracyHelper.getTmpShowFix(minTemp, tmpLevelCode, moduleType)

        val convertedMaxTemp = tempConvert(maxTempFixed)
        val convertedMinTemp = tempConvert(minTempFixed)

        tempDifferConvert()

        //Log.v(TAG, "minTemp: $minTemp   maxTemp: $maxTemp")
        setMaxEnvTemp(convertedMaxTemp)
        setMinEnvTemp(convertedMinTemp)

        //http://defect.hikvision.com.cn/approve/document?flowInstId=264654082
        //上限手动，下限自动，拉低上限值。照射高温场景（修复下限比上限高的情况）
        //上限自动，下限手动，拉高下限值。照射低温场景（修复下限比上限高的情况）
        //setHalfManuCompat()

        maxEnvTempLabel.text = if (maxTempChar == '+') {
            formatTemp(maxEnvTemp)
        } else {
            "$maxTempChar${formatTemp(maxEnvTemp)}"
        }
        if (isVisibleTemp) {
            maxEnvTempLabel.visibility = VISIBLE
        }
        upperAgcTempLock.visibility = VISIBLE

        minEnvTempLabel.text = if (minTempChar == '+') {
            formatTemp(minEnvTemp)
        } else {
            "$minTempChar${formatTemp(minEnvTemp)}"
        }
        if (isVisibleTemp) {
            minEnvTempLabel.visibility = VISIBLE
        }
        lowerAgcTempLock.visibility = VISIBLE
        setPseudoColorBarMargin()
    }

    private fun convertAgcTempOnUnitChanged(upper: Float, lower: Float) {
        val convertedUpper = tempConvert(upper)
        if (upperAgcTemp == convertedUpper) return
        upperAgcTemp = convertedUpper
        /*if (convertedUpper - lowerAgcTemp >= tempDiff) {
            upperAgcTemp = convertedUpper
            Log.d(TAG, "setUpperAgcTemp: Success")
        } else {
            upperAgcTemp = lowerAgcTemp + tempDiff
            Log.d(TAG, "setUpperAgcTemp: Fail")
        }*/
        upperAgcTempLabel.text = formatTemp(upperAgcTemp)
        upperAgcTempLabelV.text = formatTemp(upperAgcTemp)

        val convertedLower = tempConvert(lower)
        if (lowerAgcTemp == convertedLower) return
        lowerAgcTemp = convertedLower
        /*if (upperAgcTemp - convertedLower >= tempDiff) {
            lowerAgcTemp = convertedLower
            Log.d(TAG, "setLowerAgcTemp: Success")
        } else {
            lowerAgcTemp = upperAgcTemp - tempDiff
            Log.d(TAG, "setLowerAgcTemp: Fail : $lowerAgcTemp")
        }*/
        lowerAgcTempLabel.text = formatTemp(lowerAgcTemp)
        lowerAgcTempLabelV.text = formatTemp(lowerAgcTemp)
    }

    /**
     * 设置AGC温度范围拖动条的位置
     */
    private fun setPseudoColorBarMargin() {
        val layoutParams = pseudoColorBar.layoutParams as LayoutParams

        if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_UPPER) {//高温手动AGC
            var topMargin = (maxEnvTemp - upperAgcTemp) * pxPerUnit
            if (topMargin <= 0) {
                topMargin = 0f
            } else if (topMargin >= seekBarHeight) {
                topMargin = seekBarHeight.toFloat()
            }
            pseudoColorBarMarginTop = topMargin.toInt() + dp2px(1)
            layoutParams.topMargin = pseudoColorBarMarginTop
//            Log.d(TAG, "pseudoColorBarMarginTop1: $pseudoColorBarMarginTop")
        } else {//高温自动AGC
            pseudoColorBarMarginTop = dp2px(1)
            layoutParams.topMargin = pseudoColorBarMarginTop
//            Log.d(TAG, "pseudoColorBarMarginTop2: $pseudoColorBarMarginTop")
        }

        if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_LOWER) {//低温手动AGC
            var bottomMargin = (lowerAgcTemp - minEnvTemp) * pxPerUnit
            if (bottomMargin <= 0) {
                bottomMargin = 0f
            } else if (bottomMargin >= seekBarHeight) {
                bottomMargin = seekBarHeight.toFloat()
            }

            pseudoColorBarMarginBottom = bottomMargin.toInt() + dp2px(1)
            layoutParams.bottomMargin = pseudoColorBarMarginBottom
//            Log.d(TAG, "pseudoColorBarMarginBottom1: $pseudoColorBarMarginBottom")
        } else {//低温自动AGC
            pseudoColorBarMarginBottom = dp2px(1)
            layoutParams.bottomMargin = pseudoColorBarMarginBottom
//            Log.d(TAG, "pseudoColorBarMarginBottom2: $pseudoColorBarMarginBottom")
        }
        pseudoColorBar.layoutParams = layoutParams
    }

    /**
     *  设置AGC上限温度进度条位置(标签位置)，并回调
     */
    private fun setUpperTempLabel() {
        val layoutParams = pseudoColorBar.layoutParams as LayoutParams
        val pixel = layoutParams.topMargin - dp2px(1)
        val temp = maxEnvTemp - pixel / pxPerUnit
        //Log.d(TAG, "temp: $temp")
        val formattedTemp = formatTemp(temp)
        //Log.d(TAG, "setUpperTempLabel: $formattedTemp")
        if (formattedTemp == upperAgcTempLabel.text) return
        if (formattedTemp == upperAgcTempLabelV.text) return

        upperAgcTemp = formattedTemp.toFloat()
        upperAgcTempLabel.text = formattedTemp
        upperAgcTempLabelV.text = formattedTemp
    }

    /**
     *  设置AGC下限温度进度条位置(标签位置)，并回调
     */
    private fun setLowerTempLabel() {
        val layoutParams = pseudoColorBar.layoutParams as LayoutParams
        val pixel = layoutParams.bottomMargin - dp2px(1)
        val temp = minEnvTemp + pixel / pxPerUnit
        val formattedTemp = formatTemp(temp)
        if (formattedTemp == lowerAgcTempLabel.text) return
        if (formattedTemp == lowerAgcTempLabelV.text) return

        lowerAgcTemp = formattedTemp.toFloat()
        lowerAgcTempLabel.text = formattedTemp
        lowerAgcTempLabelV.text = formattedTemp
    }

    //上限标签是否可往下划动
    private fun canSeekBarTopMoveDown(): Boolean {
        when (mode) {
            MODE_AUTO -> return false
            MODE_MANUAL_LOWER -> return false
            MODE_MANUAL_UPPER -> {
                return upperAgcTemp - minEnvTemp > minTempDiff
            }

            MODE_MANUAL_BOTH -> {
                Log.d(
                    TAG,
                    "${upperAgcTemp - lowerAgcTemp > minTempDiff}: ${upperAgcTemp - minEnvTemp > minTempDiff}"
                )
                return upperAgcTemp - lowerAgcTemp > minTempDiff && upperAgcTemp - minEnvTemp > minTempDiff && maxEnvTemp - lowerAgcTemp > minTempDiff
            }
        }
        return false
    }

    private fun canSeekBarTopMoveUp(): Boolean {
        when (mode) {
            MODE_AUTO -> return false
            MODE_MANUAL_LOWER -> return false
            MODE_MANUAL_UPPER -> {
                return upperAgcTemp < maxEnvTemp
            }

            MODE_MANUAL_BOTH -> {
                return upperAgcTemp < maxEnvTemp
            }
        }
        return false
    }

    private fun canSeekBarBottomMoveDown(): Boolean {
        when (mode) {
            MODE_AUTO -> return false
            MODE_MANUAL_LOWER -> {
                return lowerAgcTemp > minEnvTemp
            }

            MODE_MANUAL_UPPER -> {
                return false
            }

            MODE_MANUAL_BOTH -> {
                return lowerAgcTemp > minEnvTemp
            }
        }
        return false
    }

    private fun canSeekBarBottomMoveUp(): Boolean {
        when (mode) {
            MODE_AUTO -> return false

            MODE_MANUAL_LOWER -> {
                return maxEnvTemp - lowerAgcTemp > minTempDiff
            }

            MODE_MANUAL_UPPER -> {
                return false
            }

            MODE_MANUAL_BOTH -> {
                return maxEnvTemp - lowerAgcTemp > minTempDiff && upperAgcTemp - lowerAgcTemp > minTempDiff && upperAgcTemp - minEnvTemp > minTempDiff
            }
        }
        return false
    }

    private fun dealWithUpperMove(dy: Int) {
        Log.d(TAG, "UpperMove: $dy")
        if (dy == 0) return
        if (dy > 0) {
            if (!canSeekBarTopMoveDown()) return
        } else {
            if (!canSeekBarTopMoveUp()) return
        }

        lastAdjust = ADJUST_TYPE_UP

        val nextMarginTop = pseudoColorBarMarginTop + dy
        val legalTopRange = getLegalTop()
        pseudoColorBarMarginTop = if (nextMarginTop in legalTopRange) {
            nextMarginTop
        } else {
            if (nextMarginTop < legalTopRange.first) {
                legalTopRange.first
            } else {
                legalTopRange.last
            }
        }

        val layoutParams = pseudoColorBar.layoutParams as LayoutParams
        layoutParams.topMargin = pseudoColorBarMarginTop
        pseudoColorBar.layoutParams = layoutParams
        setUpperTempLabel()
    }

    private fun dealWithLowerMove(dy: Int) {
        Log.d(TAG, "LowerMove: $dy")
        if (dy == 0) return
        if (dy > 0) {
            if (!canSeekBarBottomMoveDown()) return
        } else {
            if (!canSeekBarBottomMoveUp()) return
        }
        lastAdjust = ADJUST_TYPE_DOWN

        val nextMarginBottom = pseudoColorBarMarginBottom - dy
        val legalBottomRange = getLegalBottom()
        pseudoColorBarMarginBottom = if (nextMarginBottom in legalBottomRange) {
            nextMarginBottom
        } else {
            if (nextMarginBottom < legalBottomRange.first) {
                legalBottomRange.first
            } else {
                legalBottomRange.last
            }
        }
        Log.d(TAG, "pseudoColorBarMarginBottom4: $pseudoColorBarMarginBottom")
        val layoutParams = pseudoColorBar.layoutParams as LayoutParams
        layoutParams.bottomMargin = pseudoColorBarMarginBottom
        pseudoColorBar.layoutParams = layoutParams
        setLowerTempLabel()
    }

    private fun dealWithTotalMove(dy: Int) {
        if (dy == 0) return
        /*if (dy > 0) {
            if (!canSeekBarTopMoveUp()) return
        } else {
            if (!canSeekBarBottomMoveDown()) return
        }*/
        lastAdjust = ADJUST_TYPE_CENTER
        val layoutParams = pseudoColorBar.layoutParams as LayoutParams

        val nextMarginTop = pseudoColorBarMarginTop + dy
        val nextMarginBottom = pseudoColorBarMarginBottom - dy

        Log.d(TAG, "marginBottom: $pseudoColorBarMarginBottom  ->  $nextMarginBottom")
        Log.d(TAG, "marginTop: $pseudoColorBarMarginTop  ->  $nextMarginTop")
        if (dy > 0 && nextMarginBottom >= dp2px(1)) {
            Log.d(TAG, "整体向下移动 $dy")
            pseudoColorBarMarginBottom = nextMarginBottom
            pseudoColorBarMarginTop = nextMarginTop
            layoutParams.bottomMargin = pseudoColorBarMarginBottom
            layoutParams.topMargin = pseudoColorBarMarginTop
        }
        if (dy < 0 && nextMarginTop >= dp2px(1)) {
            Log.d(TAG, "整体向上移动 $dy")
            pseudoColorBarMarginBottom = nextMarginBottom
            pseudoColorBarMarginTop = nextMarginTop
            layoutParams.bottomMargin = pseudoColorBarMarginBottom
            layoutParams.topMargin = pseudoColorBarMarginTop
        }
        pseudoColorBar.layoutParams = layoutParams
        setLowerTempLabel()
        setUpperTempLabel()

        //整体拖动时，上下温差可能会出现0.1的误差，多次拖动会造成很大的误差，再次规避
        val lower = upperAgcTemp - currentTempDiff
        setLowerAgcTemp(tempRestore(lower))
    }

    private fun dp2px(dpValue: Int): Int {
        val resources = context.resources
        val displayMetrics = resources.displayMetrics
        val scale = displayMetrics.density
        val symbol = if (dpValue > 0) 1 else -1
        return (dpValue * scale + symbol * 0.5f).toInt()
    }

    /**
     * AGC状态发生变化，模式或温度上下限
     *
     * Boolean  是否是用户操作
     */
    private var onAgcStatusChangedListener: ((Int, Boolean, Float, Float, Float, Float) -> Unit)? =
        null

    fun setOnStatusChangedListener(listener: ((Int, Boolean, Float, Float, Float, Float) -> Unit)?) {
        onAgcStatusChangedListener = listener
    }

    /**
     * manual true 手点设置
     * manual false 代码设置
     */
    private fun invokeAgcStatusChanged(manual: Boolean) {
        val maxEnvTemp = tempRestore(maxEnvTemp)
        val minEnvTemp = tempRestore(minEnvTemp)
        val upperAgcTemp = tempRestore(upperAgcTemp)
        val lowerAgcTemp = tempRestore(lowerAgcTemp)
        //Log.d(TAG, "mode: $mode")
        //Log.d(TAG, "maxEnvTemp: $maxEnvTemp")
        //Log.d(TAG, "minEnvTemp: $minEnvTemp")
        //Log.d(TAG, "upperAgcTemp: $upperAgcTemp")
        //Log.d(TAG, "lowerAgcTemp: $lowerAgcTemp")
        onAgcStatusChangedListener?.invoke(
            mode,
            manual,
            maxEnvTemp,
            minEnvTemp,
            upperAgcTemp,
            lowerAgcTemp
        )
    }

    private fun setUpperLabelByOrientation() {
        if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_UPPER) {
            if (orientation == 0 || orientation == 180) {
                upperAgcTempLabel.visibility = VISIBLE
                upperAgcTempLabelV.visibility = INVISIBLE
            } else {
                upperAgcTempLabel.visibility = INVISIBLE
                upperAgcTempLabelV.visibility = VISIBLE
            }
        } else {
            upperAgcTempLabel.visibility = INVISIBLE
            upperAgcTempLabelV.visibility = INVISIBLE
        }
    }

    private fun setLowerLabelByOrientation() {
        if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_LOWER) {
            if (orientation == 0 || orientation == 180) {
                lowerAgcTempLabel.visibility = VISIBLE
                lowerAgcTempLabelV.visibility = INVISIBLE
            } else {
                lowerAgcTempLabel.visibility = INVISIBLE
                lowerAgcTempLabelV.visibility = VISIBLE
            }
        } else {
            lowerAgcTempLabel.visibility = INVISIBLE
            lowerAgcTempLabelV.visibility = INVISIBLE
        }
    }

    private var orientation = 0
    fun sightRotate(degree: Int) {
        val endFinal = when (degree) {
            0, 180 -> degree
            90 -> 270
            else -> 90
        }
        //Log.d(TAG, "endFinal: $endFinal")
       /* upperAgcTempLock.sightRotate(degree)
        lowerAgcTempLock.sightRotate(degree)*/

        val alphaAnimator = ValueAnimator.ofFloat(1f, 0f).apply {
            duration = 300
            interpolator = LinearInterpolator()
            addUpdateListener(object : ValueAnimator.AnimatorUpdateListener {
                var changed = false

                override fun onAnimationUpdate(animation: ValueAnimator) {
                    val value = animation?.animatedValue as Float
                    //0,90,180,270
                    if (endFinal == 0 || endFinal == 180) {//竖直
                        upperAgcTempLabel.alpha = 1 - value
                        lowerAgcTempLabel.alpha = 1 - value

                        upperAgcTempLabelV.alpha = value
                        lowerAgcTempLabelV.alpha = value
                    } else {//横屏
                        upperAgcTempLabel.alpha = value
                        lowerAgcTempLabel.alpha = value

                        upperAgcTempLabelV.alpha = 1 - value
                        lowerAgcTempLabelV.alpha = 1 - value

                        if (value < 0.5 && !changed) {
                            changed = true
                            upperAgcTempLabelV.rotation = endFinal.toFloat()
                            lowerAgcTempLabelV.rotation = endFinal.toFloat()

                            if (endFinal == 90) {
                                upperAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_left_top)
                                lowerAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_right_top)
                            } else {
                                upperAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_right_bottom)
                                lowerAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_left_bottom)
                            }
                        }
                    }
                }
            })

            /*addUpdateListener(object : ValueAnimator.AnimatorUpdateListener {
                var changed = false

                override fun onAnimationUpdate(animation: ValueAnimator?) {
                    val value = animation?.animatedValue as Float
                    //0,90,180,270
                    if (endFinal == 0) {//竖直
                        upperAgcTempLabel.alpha = 1 - value
                        lowerAgcTempLabel.alpha = 1 - value
                        upperAgcTempLabelV.alpha = value
                        lowerAgcTempLabelV.alpha = value

                        if (value < 0.5 && !changed) {
                            changed = true

                            upperAgcTempLabel.rotation = endFinal.toFloat()
                            lowerAgcTempLabel.rotation = endFinal.toFloat()

                        }

                    } else if (endFinal == 180) {
                        upperAgcTempLabel.alpha = 1 - value
                        lowerAgcTempLabel.alpha = 1 - value
                        upperAgcTempLabelV.alpha = value
                        lowerAgcTempLabelV.alpha = value

                        if (value < 0.5 && !changed) {
                            changed = true

                            upperAgcTempLabel.rotation = endFinal.toFloat()
                            lowerAgcTempLabel.rotation = endFinal.toFloat()
                            upperAgcTempLabel.setBackgroundResource(R.drawable.agc_label_left_top)
                            lowerAgcTempLabel.setBackgroundResource(R.drawable.agc_label_right_top)


                        }
                    } else {//横屏
                        upperAgcTempLabel.alpha = value
                        lowerAgcTempLabel.alpha = value

                        upperAgcTempLabelV.alpha = 1 - value
                        lowerAgcTempLabelV.alpha = 1 - value

                        if (value < 0.5 && !changed) {
                            changed = true
                            upperAgcTempLabelV.rotation = endFinal.toFloat()
                            lowerAgcTempLabelV.rotation = endFinal.toFloat()

                            if (endFinal == 90) {
                                upperAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_left_top)
                                lowerAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_right_top)
                            } else {
                                upperAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_right_bottom)
                                lowerAgcTempLabelV.setBackgroundResource(R.drawable.agc_label_left_bottom)
                            }
                        }
                    }
                }
            })*/

            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationStart(animation: Animator) {
                    super.onAnimationStart(animation)
                    if (orientation == 0 || orientation == 180) {
                        if (endFinal == 90 || endFinal == 270) {
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_UPPER) {
                                upperAgcTempLabel.visibility = VISIBLE
                                upperAgcTempLabelV.visibility = VISIBLE
                            } else {
                                upperAgcTempLabel.visibility = INVISIBLE
                                upperAgcTempLabelV.visibility = INVISIBLE
                            }
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_LOWER) {
                                lowerAgcTempLabel.visibility = VISIBLE
                                lowerAgcTempLabelV.visibility = VISIBLE
                            } else {
                                lowerAgcTempLabel.visibility = INVISIBLE
                                lowerAgcTempLabelV.visibility = INVISIBLE
                            }
                        } else {
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_UPPER) {
                                upperAgcTempLabel.visibility = VISIBLE
                                upperAgcTempLabelV.visibility = INVISIBLE
                            } else {
                                upperAgcTempLabel.visibility = INVISIBLE
                                upperAgcTempLabelV.visibility = INVISIBLE
                            }
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_LOWER) {
                                lowerAgcTempLabel.visibility = VISIBLE
                                lowerAgcTempLabelV.visibility = INVISIBLE
                            } else {
                                lowerAgcTempLabel.visibility = INVISIBLE
                                lowerAgcTempLabelV.visibility = INVISIBLE
                            }
                        }
                    } else if (orientation == 90 || orientation == 270) {
                        if (endFinal == 90 || endFinal == 270) {
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_UPPER) {
                                upperAgcTempLabelV.visibility = VISIBLE
                            } else {
                                upperAgcTempLabelV.visibility = INVISIBLE
                            }
                        } else {
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_UPPER) {
                                upperAgcTempLabel.visibility = VISIBLE
                                upperAgcTempLabelV.visibility = VISIBLE
                            } else {
                                upperAgcTempLabel.visibility = INVISIBLE
                                upperAgcTempLabelV.visibility = INVISIBLE
                            }
                            if (mode == MODE_MANUAL_BOTH || mode == MODE_MANUAL_LOWER) {
                                lowerAgcTempLabel.visibility = VISIBLE
                                lowerAgcTempLabelV.visibility = VISIBLE
                            } else {
                                lowerAgcTempLabel.visibility = INVISIBLE
                                lowerAgcTempLabelV.visibility = INVISIBLE
                            }
                        }
                    }
                }

                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    setUpperLabelByOrientation()
                    setLowerLabelByOrientation()
                }
            })
        }
        alphaAnimator.start()
        orientation = endFinal
    }

    fun setPseudoColorBar(pseudoColorBarRes: Int, rounding: Boolean=false) {
        if (pseudoColorBarRes <= 0) {
            return
        }
        val drawable = ResourcesCompat.getDrawable(resources, pseudoColorBarRes, null)
        this.pseudoColorBar.background = drawable
        //
        configRounding(pseudoColorBar, rounding)
    }

    fun setPseudoColorBarDrawable(drawable: Drawable, rounding: Boolean) {
        this.pseudoColorBar.background = drawable
        //
        configRounding(pseudoColorBar, rounding)
    }

    private fun tempConvert(temp_C: Float): Float {
        //TEMP_UNIT_CELSIUS(0),
        //TEMP_UNIT_FAHRENHEIT(1),
        //TEMP_UNIT_KELVIN(2),
        return when (tempUnit) {
            1 -> {
                //华氏度 = 32+ 摄氏度 × 1.8
                temp_C * 1.8f + 32
            }

            2 -> {
                temp_C + 273.15f
            }

            else -> {
                temp_C
            }
        }
    }

    private fun tempDifferConvert() {
        minTempDiff = if (tempUnit == 1) {
            DEFAULT_AGC_TEMP_DIFF * 1.8f
        } else {
            DEFAULT_AGC_TEMP_DIFF
        }
    }

    private fun tempRestore(temp: Float): Float {
        //温度单位:1-摄氏温度   2-华氏温度   3-开尔文温度
        val temp_C = when (tempUnit) {
            1 -> {
                //华氏度 = 32+ 摄氏度 × 1.8
                (temp - 32) / 1.8f
            }

            2 -> {
                temp - 273.15f
            }

            else -> {
                temp
            }
        }
        return temp_C
    }

    private fun refreshUIData() {
        val height = progressBackground.measuredHeight
        Log.d(TAG, "refreshUIData:height $height")
        seekBarHeight = height - dp2px(2)
        Log.d(TAG, "refreshUIData:seekBarHeight $seekBarHeight")
        resetPxPerUnit()
        //
        setPseudoColorBarMargin()
    }

    private fun setHalfManuCompat() {
        if (mode == MODE_MANUAL_UPPER && upperAgcTemp - minEnvTemp < 2) {
            Log.d(TAG, "setHalfManuCompat 上限: $upperAgcTemp   最低温: $minEnvTemp")

            val convertedTemp = minEnvTemp + minTempDiff
            upperAgcTemp = convertedTemp
            upperAgcTempLabel.text = formatTemp(upperAgcTemp)
            upperAgcTempLabelV.text = formatTemp(upperAgcTemp)

            invokeAgcStatusChanged(false)
        }

        if (mode == MODE_MANUAL_LOWER && maxEnvTemp - lowerAgcTemp < 2) {
            Log.d(TAG, "setHalfManuCompat 下限: $lowerAgcTemp   最高温: $maxEnvTemp")

            val convertedTemp = maxEnvTemp - minTempDiff
            lowerAgcTemp = convertedTemp
            lowerAgcTempLabel.text = formatTemp(lowerAgcTemp)
            lowerAgcTempLabelV.text = formatTemp(lowerAgcTemp)

            invokeAgcStatusChanged(false)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w != oldw || h != oldh) {
            refreshUIData()
//            Log.e(TAG, "onSizeChanged:w, h, oldw, oldh= $w, $h, $oldw, $oldh")
        }
    }

    private fun configRounding(view: View, rounding: Boolean) {
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View?, outline: Outline?) {
                view?.let {
                    outline?.setRoundRect(0, 0, it.width, it.height, 1.0F * it.width / 2)
                }
            }

        }
        view.setClipToOutline(rounding)
    }

    fun setPseudoColorBarSize(size: Size) {
        pseudoColorBar.layoutParams.width = size.width
        pseudoColorBar.layoutParams.height = size.height
    }

    fun setPseudoColorBarBgSize(size: Size) {
        progressBackground.layoutParams.width = size.width
        progressBackground.layoutParams.height = size.height
    }

    fun setEnvTempBtnSize(size: Size) {
        maxEnvTempLabel.layoutParams.width = size.width
        maxEnvTempLabel.layoutParams.height = size.height

        minEnvTempLabel.layoutParams.width = size.width
        minEnvTempLabel.layoutParams.height = size.height
    }

    fun setEnvTempTextSize(textSize: Float) {
        val autoSizeMaxTextSize = textSize.toInt()
        //
        val autoSizeMinTextSize = if (autoSizeMaxTextSize > 6) {
            autoSizeMaxTextSize - 6
        } else {
            autoSizeMaxTextSize
        }
        //---------------------------------
        //环境最高温标签
        maxEnvTempLabel.textSize = textSize
        //
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            maxEnvTempLabel,
            autoSizeMinTextSize,
            autoSizeMaxTextSize,
            1,
            TypedValue.COMPLEX_UNIT_SP
        )
        //环境最低温标签
        minEnvTempLabel.textSize = textSize
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            minEnvTempLabel,
            autoSizeMinTextSize,
            autoSizeMaxTextSize,
            1,
            TypedValue.COMPLEX_UNIT_SP
        )
    }

    fun setAgcTempLockSize(size: Size) {
        //AGC上限锁
        upperAgcTempLock.layoutParams.width = size.width
        upperAgcTempLock.layoutParams.height = size.height

        //AGC下限锁
        lowerAgcTempLock.layoutParams.width = size.width
        lowerAgcTempLock.layoutParams.height = size.height
    }

    //wifi模组不显示上下行温度
    fun setNotVisibleTemp(){
        isVisibleTemp = false
    }

    /**
     * wifi模组可见光模式下，不可点击手动/智能
     * @param isHandleEnable 是否处于可见光 true表示不是可见光
     * @param handleMode 非可见光模式，记录的上下限状态
     * @param pseudoColorValue 非可见光模式，记录的伪彩值
     */
    fun setHandleEnable(isHandleEnable: Boolean, handleMode: Int, pseudoColorValue: Int, rounding : Boolean = false) {
        if (isHandleEnable) {
            upperAgcTempLock.isEnabled = true
            lowerAgcTempLock.isEnabled = true
            setMode(handleMode,false, isNotListener = true)
            setPseudoColorBar(pseudoColorValue,rounding)
        } else {
            upperAgcTempLock.isEnabled = false
            lowerAgcTempLock.isEnabled = false
            setMode(MODE_AUTO,false, isNotListener = true)
            //可见光模式下要置为白色
            setPseudoColorBar(R.drawable.weicai_light_grey,rounding)
        }
    }

    //wifi模组需要遮挡设备端显示的伪彩条
    fun setAdaptSize(view : View) {

        val width = dp2px(SEEK_BAR_WIDTH + 2)
        val layoutParamsProgress = LayoutParams(width, (view.height * 0.531).toInt() + dp2px(1)).apply {
            endToEnd = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            topMargin = (view.height * 0.226).toInt()
            marginEnd = (view.width * 0.087).toInt() - dp2px(2)
        }
        //addView(progressBackground, layoutParams1)
        progressBackground.layoutParams = layoutParamsProgress


        val layoutParamsUpperAgc = LayoutParams(dp2px(36), dp2px(36)).apply {
            bottomToTop = progressBackground.id
            endToEnd = progressBackground.id
            startToStart = progressBackground.id
            bottomMargin = (view.height * 0.083).toInt()
            //marginEnd = (view.width * 0.087).toInt() - dp2px(9)
        }
        //addView(upperAgcTempLock, layoutParams)
        upperAgcTempLock.layoutParams = layoutParamsUpperAgc

        val layoutParamsLowerAgc = LayoutParams(dp2px(36), dp2px(36)).apply {
            topToBottom = progressBackground.id
            endToEnd = progressBackground.id
            startToStart = progressBackground.id
            topMargin = (view.height * 0.083).toInt()
        }
        //addView(lowerAgcTempLock, layoutParamsLowerAgc)
        lowerAgcTempLock.layoutParams = layoutParamsLowerAgc
    }

    fun setTempUnit(tempUnit: Int) {
        this.tempUnit = tempUnit
    }
}