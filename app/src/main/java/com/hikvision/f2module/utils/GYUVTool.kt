package com.hikvision.f2module.utils

import android.graphics.Bitmap
import android.util.Log
import android.util.Size
import com.hik.library.LibraryProvider
import com.hik.library.tool.YuvImageTool
import com.louisgeek.gyuv.GYUV

/**
 * Created by zhufangquan on 2022/6/13.
 */
object GYUVTool {
    private const val TAG = "GYUVTool"
    fun yuvYUY2ToNV12(yuy2: ByteArray, yuvSize: Size): ByteArray {
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvYUY2ToI420(yuy2, yuvSize.width, yuvSize.height, i420, 0)
        val nv12 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(i420, yuvSize.width, yuvSize.height, nv12)
        return nv12
    }

    fun yuvNV12ToYUY2(nv12: ByteArray, yuvSize: Size): ByteArray {
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420)
        //2024-1-12
        val yuy2 = ByteArray(yuvSize.width * yuvSize.height * 2)
        GYUV.gyuvI420ToYUY2(i420, yuvSize.width, yuvSize.height, yuy2, 0)
        return yuy2
    }

    fun yuvNV12ToNV21(nv12: ByteArray, yuvSize: Size): ByteArray {
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420)
        val nv21 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvI420ToNV21(i420, yuvSize.width, yuvSize.height, nv21)
        return nv21
    }

    fun yuvNV16ToNV21(nv16: ByteArray, yuvSize: Size): ByteArray {
        val nv12 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV16ToNV12(nv16, yuvSize.width, yuvSize.height, nv12)
        return yuvNV12ToNV21(nv12, yuvSize)
    }

    fun yuvI420ToNV16(i420: ByteArray, yuvSize: Size): ByteArray {
        val yuv422p = ByteArray(yuvSize.width * yuvSize.height * 2)
        //I420(YU12) is 420p
        GYUV.gyuv420pTo422p(i420, yuvSize.width, yuvSize.height, yuv422p)
        val nv16 = ByteArray(yuvSize.width * yuvSize.height * 2)
        //NV16 is 422sp
        GYUV.gyuv422pToNV16(yuv422p, yuvSize.width, yuvSize.height, nv16)
        return nv16
    }

    fun yuvNV12Scale(nv12: ByteArray, yuvSize: Size, yuvScaledSize: Size): ByteArray {
        //nv12 -> i420
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420)
        //i420Scale
        val i420Scale = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420Scale(
            i420,
            yuvSize.width,
            yuvSize.height,
            i420Scale,
            yuvScaledSize.width,
            yuvScaledSize.height,
            3
        )
        //i420 -> nv12
        val nv12Scaled = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(i420Scale, yuvScaledSize.width, yuvScaledSize.height, nv12Scaled)
        return nv12Scaled
    }

    fun yuvNV12ScaleAndRotate(
        nv12: ByteArray,
        yuvSize: Size,
        yuvScaledSize: Size,
        degree: Int,
        isMirror: Boolean = false
    ): ByteArray {
        //nv12 -> i420
        var i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420)
        //
        if (isMirror) {
            val i420Mirrored = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
            GYUV.gyuvI420Mirror(i420, yuvSize.width, -yuvSize.height, i420Mirrored)
            Log.e(TAG, "yuvNV12ScaleAndRotate: i420Mirrored=$i420Mirrored")
            i420 = i420Mirrored
        }
        //i420Scale
        val i420Scale = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420Scale(
            i420,
            yuvSize.width,
            yuvSize.height,
            i420Scale,
            yuvScaledSize.width,
            yuvScaledSize.height,
            3
        )
        //i420 Scaled Rotate
        val yuvScaledRotateSize = Size(yuvScaledSize.height, yuvScaledSize.width)  //交换宽高？
        val i420ScaledRotate =
            ByteArray(yuvScaledRotateSize.width * yuvScaledRotateSize.height * 3 / 2)
        GYUV.gyuvI420Rotate(
            i420Scale,
            yuvScaledSize.width,
            yuvScaledSize.height,
            i420ScaledRotate,
            degree
        )
        //i420 -> nv12
        val nv12ScaledRotated =
            ByteArray(yuvScaledRotateSize.width * yuvScaledRotateSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(
            i420ScaledRotate,
            yuvScaledRotateSize.width,
            yuvScaledRotateSize.height,
            nv12ScaledRotated
        )
        return nv12ScaledRotated
    }

    fun yuvNV12Rotate(
        nv12: ByteArray,
        yuvSize: Size,
        yuvRotateSize: Size,
        degree: Int
    ): ByteArray {
        //nv12 -> i420
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420)
        //i420 Rotate
        val yuvRotateSize = Size(yuvRotateSize.height, yuvRotateSize.width) //交换宽高？
        val i420Rotate = ByteArray(yuvRotateSize.width * yuvRotateSize.height * 3 / 2)
        GYUV.gyuvI420Rotate(
            i420,
            yuvRotateSize.width,
            yuvRotateSize.height,
            i420Rotate,
            degree
        )
        //i420 -> nv12
        val nv12Rotated = ByteArray(yuvRotateSize.width * yuvRotateSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(
            i420Rotate,
            yuvRotateSize.width,
            yuvRotateSize.height,
            nv12Rotated
        )
        return nv12Rotated
    }

    fun yuvNV21Scale(nv21: ByteArray, yuvSize: Size, yuvScaledSize: Size): ByteArray {
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV21ToI420(nv21, yuvSize.width, yuvSize.height, i420)
        //i420Scale
        val i420Scale = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420Scale(
            i420,
            yuvSize.width,
            yuvSize.height,
            i420Scale,
            yuvScaledSize.width,
            yuvScaledSize.height,
            3
        )
        //i420 -> nv21
        val nv21Scaled = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420ToNV21(i420Scale, yuvScaledSize.width, yuvScaledSize.height, nv21Scaled)
        return nv21Scaled
    }

    fun yuvNV21Rotate(nv21: ByteArray, yuvSize: Size, yuvRotateSize: Size, degree: Int): ByteArray {
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV21ToI420(nv21, yuvSize.width, yuvSize.height, i420)
        //原图旋转
        val visI420Rotate = ByteArray(yuvRotateSize.width * yuvRotateSize.height * 3 / 2)
        GYUV.gyuvI420Rotate(i420, yuvSize.width, yuvSize.height, visI420Rotate, degree)
        val nv21Rotated = ByteArray(yuvRotateSize.width * yuvRotateSize.height * 3 / 2)
        GYUV.gyuvI420ToNV21(visI420Rotate, yuvRotateSize.width, yuvRotateSize.height, nv21Rotated)
        return nv21Rotated
    }


    fun yuvNV12ToBitmap(nv12: ByteArray, yuvSize: Size): Bitmap {
        val nv21 = yuvNV12ToNV21(nv12, yuvSize)
        //val bitmap = YuvImageTool.yuvImageToBitmap(nv21, yuvSize)
        val context = LibraryProvider.getAppContext()
        val bitmap =
            YuvImageTool.yuvNV21ToBitmap(context, nv21, yuvSize)
        return bitmap
    }

    fun yuvI420ToBitmap(i420: ByteArray, yuvSize: Size): Bitmap {
        val nv21 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvI420ToNV21(i420, yuvSize.width, yuvSize.height, nv21)
        //val bitmap = YuvImageTool.yuvImageToBitmap(nv21, yuvSize)
        val context = LibraryProvider.getAppContext()
        val bitmap =
            YuvImageTool.yuvNV21ToBitmap(context, nv21, yuvSize)
        return bitmap
    }

//    fun yuvARGBToNV21(argb: ByteArray, yuvSize: Size): ByteArray {
//        val nv21 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
////        val nv21 = ByteArray(yuvSize.width * yuvSize.height * 2)
//        GYUV.gyuvARGBToNV21(argb, yuvSize.width, yuvSize.height,nv21)
//        return nv21
//    }
//
//    fun yuvARGBToNV16(argb: ByteArray, yuvSize: Size): ByteArray {
//        val nv21 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
////        val nv21 = ByteArray(yuvSize.width * yuvSize.height * 2)
//        GYUV.gyuvARGBToNV21(argb, yuvSize.width, yuvSize.height,nv21)
//        //nv21 -> i420
//        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
//        GYUV.gyuvNV21ToI420(nv21,yuvSize.width,yuvSize.height,i420)
//        //i420 -> nv16
//        val nv16 = yuvI420ToNV16(i420,yuvSize)
//        return nv16
//    }

}