package com.hikvision.f2module.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.Log
import android.util.Size
import com.hik.library.tool.ByteArrayTools
import com.hikvision.f2module.Const
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import kotlin.experimental.inv
import kotlin.math.sqrt

/**
 * Created by zhufangquan on 2021/10/9.
 */
object BitmapTool {
    private const val TAG = "BitmapTool"

    //待验证 maybe use get rgba32PicBytes
    fun bitmapToByteArray2(bitmap: Bitmap): ByteArray {
        val byteBuffer = ByteBuffer.allocate(bitmap.byteCount)
        bitmap.copyPixelsToBuffer(byteBuffer)
        return byteBuffer.array()
    }

    //待验证
    fun byteArrayToBitmap2(srcByteArray: ByteArray, size: Size): Bitmap {
        val byteArray = ByteArray(srcByteArray.size * 4)
        for (i in byteArray.indices) {
            byteArray[i * 4 + 2] = srcByteArray[i].inv()
            byteArray[i * 4 + 1] = byteArray[i * 4 + 2]
            byteArray[i * 4] = byteArray[i * 4 + 1]
            //alpha
            byteArray[i * 4 + 3] = 0xff.toByte()
        }
        val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        val byteBuffer = ByteArrayTools.bytesToByteBuffer(byteArray)
//        byteBuffer.rewind()
        bitmap.copyPixelsFromBuffer(byteBuffer)
        return bitmap
    }

    //Android does not support grayscale bitmaps.
    @Deprecated("")
    fun byteArrayToBitmap2Old(byteArray: ByteArray, size: Size): Bitmap {
        val byteBuffer = ByteArrayTools.bytesToByteBuffer(byteArray)
        val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        byteBuffer.rewind()
        bitmap.copyPixelsFromBuffer(byteBuffer)
        return bitmap
    }

    //JPEG -> RGB
    @JvmStatic
    fun byteArrayToBitmap(byteArray: ByteArray): Bitmap {
        //可能有内存溢出风险
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
    }

    //RGB -> JPEG
    @JvmStatic
    fun bitmapToByteArray(
        bitmap: Bitmap,
        bitmapCompressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 100
    ): ByteArray {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(bitmapCompressFormat, quality, byteArrayOutputStream)
        return byteArrayOutputStream.toByteArray()
    }

    @JvmStatic
    fun bitmapToByteArrayWithZoom(
        bitmap: Bitmap,
        bitmapCompressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 100,
        //256K (ps:tomcat 默认最大限制 post 的大小是 2M;intent The Binder transaction buffer has a limited fixed size, currently 1Mb)
        maxSize: Long = 256 * 1024
    ): ByteArray {
        // 首先进行常规的大压缩
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(bitmapCompressFormat, quality, byteArrayOutputStream)
        //
        val zoom = sqrt((maxSize / byteArrayOutputStream.toByteArray().size.toFloat()).toDouble())
            .toFloat() //获取缩放比例
        byteArrayOutputStream.reset()
        //
        var resultBitmap = scale(bitmap, zoom, zoom)
        //
        resultBitmap.compress(bitmapCompressFormat, quality, byteArrayOutputStream)
        // 如果进行了上面的压缩后，依旧大于 最大值，就进行小范围的微调压缩
        while (byteArrayOutputStream.toByteArray().size > maxSize) {
            //每次缩到原来的 9/10
            resultBitmap = scale(
                resultBitmap,
                0.9F * resultBitmap.width,
                0.9F * resultBitmap.height
            )
            byteArrayOutputStream.reset()
            //
            resultBitmap.compress(bitmapCompressFormat, quality, byteArrayOutputStream)
        }
        return byteArrayOutputStream.toByteArray()
    }

    @JvmStatic
    fun bitmapToArgbPixels(bitmap: Bitmap): IntArray {
        val argbPixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(argbPixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return argbPixels
    }

    @JvmStatic
    fun argbPixelsToBitmap(width: Int, height: Int, argbPixels: IntArray): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(argbPixels, 0, width, 0, 0, width, height)
        return bitmap
    }

    @JvmStatic
    fun scale(bitmap: Bitmap, dstScaleWidth: Float, dstScaleHeight: Float): Bitmap {
        val scaleW = dstScaleWidth / bitmap.width
        val scaleH = dstScaleHeight / bitmap.height
        // 设置矩阵数据
        val matrix = Matrix()
        matrix.setScale(scaleW, scaleH)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    @JvmStatic
    fun rotate(bitmap: Bitmap, rotateDegrees: Float): Bitmap {
        // 设置矩阵数据
        val matrix = Matrix()
        matrix.setRotate(rotateDegrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    @JvmStatic
    fun crop(
        bitmap: Bitmap,
        offsetX: Int,
        offsetY: Int,
        dstCropWidth: Int,
        dstCropHeight: Int
    ): Bitmap {
        var cropOffsetX = offsetX
        var cropOffsetY = offsetY
        var cropWidth = dstCropWidth
        var cropHeight = dstCropHeight
        //X
        if (cropOffsetX < 0 || cropOffsetX > bitmap.width) {
            Log.i(TAG, "crop: cropOffsetX fixed $cropOffsetX  ${bitmap.width}")
            cropOffsetX = 0
        }
        if (cropWidth <= 0) {
            Log.i(TAG, "crop: cropWidth <= 0 $cropWidth ${bitmap.width}")
            cropWidth = bitmap.width
        }
        if ((cropOffsetX + cropWidth) > bitmap.width) {
            cropWidth = bitmap.width - cropOffsetX
            //14793  -7608  7185
            Log.i(TAG, "crop: width fixed $cropOffsetX $cropWidth ${bitmap.width}")
        }
        //Y
        if (cropOffsetY < 0 || cropOffsetY > bitmap.height) {
            Log.i(TAG, "crop: cropOffsetY fixed $cropOffsetY ${bitmap.height}")
            cropOffsetY = 0
        }
        if (cropHeight <= 0) {
            Log.i(TAG, "crop: cropHeight <= 0 $cropHeight ${bitmap.height}")
            cropHeight = bitmap.height
        }
        if ((cropOffsetY + cropHeight) > bitmap.height) {
            cropHeight = bitmap.height - cropOffsetY
            Log.i(TAG, "crop: height fixed $cropOffsetY $cropHeight ${bitmap.height}")
        }
        return Bitmap.createBitmap(bitmap, cropOffsetX, cropOffsetY, cropWidth, cropHeight)
    }

    fun drawableToBitmap(drawable: Drawable): Bitmap {
        val width = drawable.intrinsicWidth
        val height = drawable.intrinsicHeight
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        //
        val canvas = Canvas()
        canvas.setBitmap(bitmap)
        drawable.setBounds(0, 0, width, height)
        drawable.draw(canvas)
        return bitmap
    }

    fun saveByteArray(byteArray: ByteArray,filePath: String){
        try {
            Log.e(TAG, "saveByteArray: $filePath")
            val file= File(filePath)
            if (!file.exists()){
                val result=file.createNewFile()
                Log.d(TAG, "saveByteArray:创建 $result")
            }
            val fos= FileOutputStream(file)
            fos.write(byteArray)
            fos.close()
        }catch (e:Exception){
            Log.e(TAG, "saveByteArray: $e")
        }
    }

}