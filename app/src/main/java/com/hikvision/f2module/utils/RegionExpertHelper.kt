package com.hikvision.f2module.utils

import android.graphics.Point
import android.graphics.PointF
import android.util.Size

/**
 * Created by zhufangquan on 2023/6/2.
 */
object RegionExpertHelper {
    private const val TAG = "RegionExpertHelper"

    fun realPointToRatio(realPoint: Point, showSize: Size): Point {
        return Point(realPoint.x * 1000 / showSize.width, realPoint.y * 1000 / showSize.height)
    }

    fun realPointToRatio(realPoint: PointF, showSize: Size): PointF {
        return PointF(realPoint.x * 1000 / showSize.width, realPoint.y * 1000 / showSize.height)
    }

    fun ratioPointToReal(ratioPoint: PointF, showSize: Size): PointF {
        return PointF(ratioPoint.x * showSize.width / 1000, ratioPoint.y * showSize.height / 1000)
    }

    fun ratioPointToReal(ratioPoint: Point, showSize: Size): Point {
        return Point(ratioPoint.x * showSize.width / 1000, ratioPoint.y * showSize.height / 1000)
    }
}