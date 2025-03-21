package com.hikvision.f2module.utils

import android.graphics.Point
import com.hikvision.f2module.Const

/**
 * Created by zhufangquan on 2023/10/18.
 */
object PointHelper {
    private const val TAG = "PointHelper"

    /**
     * 顺时针
     * @param needAnticlockwise 是否需要做逆时针的操作。插入式模组需要根据码流类型判断是否需要逆时针。wifi模组不需要逆时针
     */
    fun getPointStreamFromPointView(pointView: Point, streamPreviewRotateDegree: Int, needclockwise : Boolean = true): Point {
        if (Const.moduleConfig.f2ModuleVideoCodingType == 12 && needclockwise) {
            //顺时针--12附加逻辑
            val pointViewTemp = rotateClockwise(pointView, 0)
            //顺时针
            return rotateClockwise(pointViewTemp, streamPreviewRotateDegree)
        }
        //顺时针
        return rotateClockwise(pointView, streamPreviewRotateDegree)
    }

    /**
     * 逆时针
     * @param needAnticlockwise 是否需要做逆时针的操作。插入式模组需要根据码流类型判断是否需要逆时针。wifi模组不需要逆时针
     */
    fun getPointViewFromPointStream(pointStream: Point, streamPreviewRotateDegree: Int, needAnticlockwise : Boolean= true): Point {
        if (Const.moduleConfig.f2ModuleVideoCodingType == 12 && needAnticlockwise) {
            //逆时针--12附加逻辑
            val pointStreamTemp = rotateCounterClockwise(pointStream, 0)
            //逆时针
            return rotateCounterClockwise(pointStreamTemp, streamPreviewRotateDegree)
        }
        //逆时针
        return rotateCounterClockwise(pointStream, streamPreviewRotateDegree)
    }


    fun convertPointView(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        if (Const.moduleConfig.f2ModuleVideoCodingType == 12 ) {
            //逆时针--12附加逻辑
            val pointStreamTemp = rotateCounterClockwise(pointStream, 0)
            if (Const.isPhoneUIReversePortrait){
                val degree=when(streamPreviewRotateDegree){
                    0->180
                    90->270
                    180->0
                    270->90
                    else->streamPreviewRotateDegree
                }
                return rotateCounterClockwise(pointStreamTemp, degree)
            }
            //逆时针
            return rotateCounterClockwise(pointStreamTemp, streamPreviewRotateDegree)
        }
        return rotateCounterClockwise(pointStream, streamPreviewRotateDegree)
    }

    fun convertPointViewForUploadPoint(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        return rotateCounterClockwiseReverse(pointStream,streamPreviewRotateDegree)
    }

    fun convertPointViewForUpload(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        return rotateCounterClockwiseReverse(pointStream,streamPreviewRotateDegree)
    }

    fun convertPointViewForTouch(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        return rotateClockwiseReverse(pointStream,streamPreviewRotateDegree)
    }

    fun convertPointViewForShow(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        return rotateCounterClockwiseReverse(pointStream,streamPreviewRotateDegree)
    }


    fun convertPointViewForInput(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        return rotateClockwiseReverse(pointStream,streamPreviewRotateDegree)
    }

    private fun rotateClockwiseReverse(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        if (Const.moduleConfig.f2ModuleVideoCodingType == 12 ) {
            //逆时针--12附加逻辑
            val pointStreamTemp = rotateClockwise(pointStream, 0)
            if (Const.isPhoneUIReversePortrait){
                val degree=when(streamPreviewRotateDegree){
                    0->180
                    90->270
                    180->0
                    270->90
                    else->streamPreviewRotateDegree
                }
                return rotateClockwise(pointStreamTemp, degree)
            }
            //逆时针
            return rotateClockwise(pointStreamTemp, streamPreviewRotateDegree)
        }
        return rotateClockwise(pointStream, streamPreviewRotateDegree)
    }


    private fun rotateCounterClockwiseReverse(pointStream: Point, streamPreviewRotateDegree: Int):Point{
        if (Const.moduleConfig.f2ModuleVideoCodingType == 12 ) {
            //逆时针--12附加逻辑
            val pointStreamTemp = rotateCounterClockwise(pointStream, 0)
            if (Const.isPhoneUIReversePortrait){
                val degree=when(streamPreviewRotateDegree){
                    0->180
                    90->270
                    180->0
                    270->90
                    else->streamPreviewRotateDegree
                }
                return rotateCounterClockwise(pointStreamTemp, degree)
            }
            //逆时针
            return rotateCounterClockwise(pointStreamTemp, streamPreviewRotateDegree)
        }
        return rotateCounterClockwise(pointStream, streamPreviewRotateDegree)
    }


    //顺时针
    private fun rotateClockwise(pointView: Point, streamPreviewRotateDegree: Int): Point {
        val pointStream = Point()
        when (streamPreviewRotateDegree) {
            0 -> {
                pointStream.x = pointView.x
                pointStream.y = pointView.y
            }

            90 -> {
                pointStream.x = pointView.y
                pointStream.y = 1000 - pointView.x
            }

            180 -> {
                pointStream.x = 1000 - pointView.x
                pointStream.y = 1000 - pointView.y
            }

            270 -> {
                pointStream.x = 1000 - pointView.y
                pointStream.y = pointView.x
            }

            else -> {
                pointStream.x = pointView.x
                pointStream.y = pointView.y
            }
        }
//        Log.v(
//            TAG,
//            "rotateClockwise:  视图坐标 $pointView  -->画面坐标 $pointStream streamPreviewRotateDegree=$streamPreviewRotateDegree"
//        )
        return pointStream
    }


    //逆时针
    fun rotateCounterClockwise(pointStream: Point, streamPreviewRotateDegree: Int): Point {
        val pointView = Point()
        when (streamPreviewRotateDegree) {
            0 -> {
                pointView.x = pointStream.x
                pointView.y = pointStream.y
            }

            90 -> {
                pointView.x = 1000 - pointStream.y
                pointView.y = pointStream.x
            }

            180 -> {
                pointView.x = 1000 - pointStream.x
                pointView.y = 1000 - pointStream.y
            }

            270 -> {
                pointView.x = pointStream.y
                pointView.y = 1000 - pointStream.x
            }

            else -> {
                pointView.x = pointStream.x
                pointView.y = pointStream.y
            }
        }
//        Log.v(
//            TAG,
//            "rotateCounterClockwise:  画面坐标 $pointStream -->视图坐标 $pointView streamPreviewRotateDegree=$streamPreviewRotateDegree"
//        )
        return pointView
    }
}