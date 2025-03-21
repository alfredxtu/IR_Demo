package com.hikvision.f2module.utils

import android.util.Log
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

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
