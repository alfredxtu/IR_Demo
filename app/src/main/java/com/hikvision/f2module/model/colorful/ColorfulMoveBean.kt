package com.hik.viewer.ui.colorful

import android.graphics.RectF

/**
 * Created by zhufangquan on 2024/3/7.
 */
data class ColorfulMoveBean(
    var ratio: Float = 0F,
    var rectF: RectF = RectF(),
    var colorData: Int = 0,
    var selected: Boolean = false,
    var canMove: Boolean = true
)