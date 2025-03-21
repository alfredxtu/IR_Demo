package com.hik.viewer.ui.colorful

import android.graphics.RectF

/**
 * Created by zhufangquan on 2024/3/6.
 */
data class ColorfulBean(
    var rowIndex: Int = 0,
    var colIndex: Int = 0,
    var rectF: RectF = RectF(),
    var colorData: Int = 0,
)