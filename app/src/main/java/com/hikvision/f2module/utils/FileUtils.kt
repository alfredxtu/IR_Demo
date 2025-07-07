package com.hikvision.f2module.utils

import android.graphics.Bitmap
import android.util.Log
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.min

private const val TAG = "FileUtils"

fun saveOfflineThumbnailFile(
    filePath: String,
    offlineThumbnail: ByteArray,
    offlineThumbnailLen: Int
): Boolean {
    val jpegData = JpegData()
    jpegData.jpegBuffer = offlineThumbnail
    jpegData.jpegSize = offlineThumbnailLen
    return createPicture(jpegData, filePath)
}

class JpegData (var jpegBuffer: ByteArray? = null,
                var jpegSize:Int = 0,
                var picWidth:Int = 0,
                var picHeight:Int = 0)


fun createPicture(jpegData: JpegData, filePath: String): Boolean {
    val picFile = createNewFile(filePath) ?: return false
    var fOut: FileOutputStream? = null
    try {
        fOut = FileOutputStream(picFile)
        fOut.write(jpegData.jpegBuffer, 0, jpegData.jpegSize)
        fOut.flush()
    } catch (e: Exception) {
        e.printStackTrace()
        if (!picFile.delete()) {
            Log.d(TAG, "yyrj_deviceconfig_delete picFile failed")
        }
        return false
    } finally {
        try {
            fOut!!.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        fOut = null
    }
    return true
}


fun saveBitmap(bitmap: Bitmap, filePath: String): Boolean {

    val file= File(filePath)
    if (!file.exists()){
        val result=file.createNewFile()
        Log.d(TAG, "writeBytesToCsv:创建 $result")
    }


    return try {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            true
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}


fun writeBytesToCsv(byteArray: ByteArray, width: Int, height: Int, filePath: String) {
    Log.e(TAG, "writeBytesToCsv: $filePath")
    val file = File(filePath)

    // 确保文件存在
    if (!file.exists()) {
        val result = file.createNewFile()
        Log.d(TAG, "writeBytesToCsv:创建 $result")
    }

    // 验证字节数组大小
    require(byteArray.size == width * height * 2) {
        "字节数组大小 ${byteArray.size} 与所需大小 ${width * height * 2} 不匹配"
    }

    // 创建 CSV 内容
    val csvContent = StringBuilder()

    for (row in 0 until height) {
        val rowValues = mutableListOf<String>()

        for (col in 0 until width) {
            // 计算当前像素在字节数组中的位置
            val index = (row * width + col) * 2

            // 将两个字节组合成整数（小端序）
            val lowByte = byteArray[index].toInt() and 0xFF
            val highByte = byteArray[index + 1].toInt() and 0xFF
            val temp = (highByte shl 8) or lowByte
            val realTemp = temp / 64.0 - 50.0  // 使用浮点数保留精度

            // 添加到当前行
            rowValues.add(realTemp.toString())
        }

        // 将整行值连接成 CSV 行
        csvContent.append(rowValues.joinToString(","))

        // 如果不是最后一行，添加换行符
        if (row < height - 1) {
            csvContent.append("\n")
        }
    }

    // 写入文件
    file.writeText(csvContent.toString())
}




/**
 * 创建文件
 *
 * @param filePath
 * @return
 */
private fun createNewFile(filePath: String): File? {
    val file = File(filePath)
    if (!file.exists()) {
        try {
            if (file.path.endsWith("thermal")) {
                Log.d("CaptureBusiness", "wrong path ${file.path}")
//                    return null
            }
            file.createNewFile()
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        }

    }

    return file
}


fun saveFile(
    byteArray: ByteArray,
    byteArrayLen: Int,
    filePath: String,
    isAppend: Boolean
): Boolean {
    var outputStream: FileOutputStream? = null
    var file: File? = null
    try {
        file = File(filePath)
        if (!file.exists()) {
            file.createNewFile()
        }
        outputStream = FileOutputStream(file, isAppend)
        outputStream.write(byteArray, 0, byteArrayLen)
        outputStream.flush()
        return true
    } catch (e: Exception) {
        e.printStackTrace()
        file?.let {
            it.delete()
        }
    } finally {
        outputStream?.close()
        outputStream = null
    }
    return false
}
