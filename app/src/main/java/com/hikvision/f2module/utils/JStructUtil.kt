package com.hikvision.f2module.utils

import android.util.Log
import com.louisgeek.jstructlib.JavaStruct
import com.louisgeek.jstructlib.StructException
import java.nio.ByteOrder

/**
 * Created by zhufangquan on 2022/9/17.
 */
object JStructUtil {
    private const val TAG = "JStructUtil"
    fun bufferToBean(
        beanObject: Any,
        buffer: ByteArray,
        byteOrder: ByteOrder = ByteOrder.LITTLE_ENDIAN
    ) {
        try {
            JavaStruct.unpack(beanObject, buffer, byteOrder)
        } catch (e: StructException) {
            e.printStackTrace()
            Log.d(TAG, "bufferToBean: " + e.message)
        }
    }

    fun beanToBuffer(beanObject: Any, byteOrder: ByteOrder = ByteOrder.LITTLE_ENDIAN): ByteArray? {
        try {
            return JavaStruct.pack(beanObject, byteOrder)
        } catch (e: StructException) {
            e.printStackTrace()
            Log.d(TAG, "beanToBuffer: " + e.message)
        }
        return null
    }
}