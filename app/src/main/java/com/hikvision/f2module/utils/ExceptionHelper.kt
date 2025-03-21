package com.hikvision.f2module.utils

import android.util.Log
import com.hik.f2module.UsbConst
import com.hik.library.LibraryProvider

object ExceptionHelper {
    private const val TAG = "ExceptionHelper"
    fun handle(e: Exception): Pair<Int, String> {
        Log.e(TAG, "handle: ", e)
        return Pair(1, "")
    }

    fun getMsg(code: Int): String {
        val context = LibraryProvider.getAppContext()
        val msg = when (code) {
//            UsbConst.Api.USB_ERROR_NO_ERROR -> context.getString(R.string.AGC)
            UsbConst.Api.USB_ERROR_NO_ERROR -> "正常"
            UsbConst.Api.USB_ERROR_DEVICE_REQUEST_NOT_COMPLETE -> "设备端尚未完成先前的请求"
            UsbConst.Api.USB_ERROR_DEVICE_WRONG_STATE -> "设备端不允许特定请求的状态"
            UsbConst.Api.USB_ERROR_DEVICE_MODE_ERROR -> "设备端的实际电源模式不足以完成请求"
            UsbConst.Api.USB_ERROR_SET_PARAM_OVERLIMIT -> "SET_CUR 请求设置的参数超出限定范围"
            UsbConst.Api.USB_ERROR_UNITID_NOT_SUPPORT -> "不支持的 Unint ID"
            UsbConst.Api.USB_ERROR_CSID_NOT_SUPPORT -> "不支持的 CS ID"
            UsbConst.Api.USB_ERROR_REQUEST_TYPE_NOT_SUPPORT -> "不支持的请求命令类型"
            UsbConst.Api.USB_ERROR_SET_PARAM_INVALID -> "SET_CUR 请求设置的参数在限定范围，但设置值无效"
            UsbConst.Api.USB_ERROR_SUBFUNCTION_NOT_SUPPORT -> "不支持的子功能"
            UsbConst.Api.USB_ERROR_DEVICE_EXECUTE_EXCEPTION -> "设备端功能执行异常"
            UsbConst.Api.USB_ERROR_DEVICE_PROTOCOL_EXCEPTION -> "设备端内部协议流程异常"
            UsbConst.Api.USB_ERROR_BULK_DATA_EXCEPTION -> "大数据传输流程异常"
            UsbConst.Api.USB_ERROR_UNKNOWN -> "未知错误"
            else -> ""
        }
        Log.e(TAG, "getMsg: code=$code  msg=$msg")
        return msg
    }
}