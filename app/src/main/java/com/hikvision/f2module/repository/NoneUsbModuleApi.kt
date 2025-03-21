package com.hikvision.f2module.repository

import android.util.Log
import com.hik.library.data.ApiResult
import com.hik.modulelib.StreamCallback
import com.hik.modulelib.UsbModuleApi
import com.hik.modulelib.UsbModuleCallback
import com.hik.modulelib.UsbModuleInfo
import com.hik.modulelib.bean.ImageEnhancementExBean
import com.hik.modulelib.bean.ImageVideoAdjustBean
import com.hik.modulelib.bean.SystemHardwareServerBean
import com.hik.modulelib.bean.ThermometryBasicBean
import com.hik.modulelib.bean.ThermometryRegionBean
import com.hik.modulelib.bean.ThermometryRegionExpertBean

class NoneUsbModuleApi : UsbModuleApi {
    companion object {
        private const val TAG = "NoneUsbModuleApi"
    }

    override fun closeUsbModule(): ApiResult<String> {
        Log.e(TAG, "closeUsbModule Logic")
        return ApiResult(-1, "", "")
    }

    override fun getImageBrightNess(): ApiResult<Int> {
        Log.e(TAG, "getImageBrightNess Logic")
        return ApiResult(-1, 0, "")
    }

    override fun getImageContrast(): ApiResult<Int> {
        Log.e(TAG, "getImageContrast Logic")
        return ApiResult(-1, 0, "")
    }

    override fun getImageEnhancementEx(): ApiResult<ImageEnhancementExBean> {
        Log.e(TAG, "getImageEnhancementEx Logic")
        return ApiResult(-1, ImageEnhancementExBean(), "")
    }

    override fun getImageVideoAdjust(): ApiResult<ImageVideoAdjustBean> {
        Log.e(TAG, "getImageVideoAdjust Logic")
        return ApiResult(-1, ImageVideoAdjustBean(), "")
    }

    override fun getSystemHardwareServer(): ApiResult<SystemHardwareServerBean> {
        Log.e(TAG, "getSystemHardwareServer Logic")
        return ApiResult(-1, SystemHardwareServerBean(), "")
    }

    override fun getThermometryBasic(): ApiResult<ThermometryBasicBean> {
        Log.e(TAG, "getThermometryBasic Logic")
        return ApiResult(-1, ThermometryBasicBean(), "")
    }

    override fun getThermometryMode(): ApiResult<Int> {
        Log.e(TAG, "getThermometryMode Logic")
        return ApiResult(-1, 0, "")
    }

    override fun getThermometryRegionExpertList(): ApiResult<List<ThermometryRegionExpertBean>> {
        Log.e(TAG, "getThermometryRegionExpertList Logic")
        return ApiResult(-1, arrayListOf(), "")
    }

    override fun getThermometryRegionList(): ApiResult<List<ThermometryRegionBean>> {
        Log.e(TAG, "getThermometryRegionList Logic")
        return ApiResult(-1, arrayListOf(), "")
    }

    override fun getUsbModuleInfo(): ApiResult<UsbModuleInfo> {
        Log.e(TAG, "getUsbModuleInfo Logic")
        return ApiResult(-1, UsbModuleInfo(), "")
    }

    override fun init(callback: UsbModuleCallback?) {
        Log.e(TAG, "init Logic")
    }

    override fun openUsbModule(): ApiResult<String> {
        Log.e(TAG, "openUsbModule Logic")
        return ApiResult(-1, "", "")
    }

    override fun rebootUsbModule(): ApiResult<String> {
        Log.e(TAG, "rebootUsbModule Logic")
        return ApiResult(-1, "", "")
    }

    override fun resetUsbModule(): ApiResult<String> {
        Log.e(TAG, "resetUsbModule Logic")
        return ApiResult(-1, "", "")
    }

    override fun setImageBrightNess(brightness: Int): ApiResult<String> {
        Log.e(TAG, "setImageBrightNess Logic")
        return ApiResult(-1, "", "")
    }

    override fun setImageContrast(contrast: Int): ApiResult<String> {
        Log.e(TAG, "setImageContrast Logic")
        return ApiResult(-1, "", "")
    }

    override fun setImageEnhancementEx(imageEnhancementEx: ImageEnhancementExBean): ApiResult<String> {
        Log.e(TAG, "setImageEnhancementEx Logic")
        return ApiResult(-1, "", "")
    }

    override fun setImageVideoAdjust(imageVideoAdjust: ImageVideoAdjustBean): ApiResult<String> {
        Log.e(TAG, "setImageVideoAdjust Logic")
        return ApiResult(-1, "", "")
    }

    override fun setManualAdjust(): ApiResult<String> {
        Log.e(TAG, "setManualAdjust Logic")
        return ApiResult(-1, "", "")
    }

    override fun setThermometryBasic(thermometryBasic: ThermometryBasicBean): ApiResult<String> {
        Log.e(TAG, "setThermometryBasic Logic")
        return ApiResult(-1, "", "")
    }

    override fun setThermometryMode(mode: Int): ApiResult<String> {
        Log.e(TAG, "setThermometryMode Logic")
        return ApiResult(-1, "", "")
    }

    override fun setThermometryRegionExpertList(thermometryRegionExpertList: List<ThermometryRegionExpertBean>): ApiResult<String> {
        Log.e(TAG, "setThermometryRegionExpertList Logic")
        return ApiResult(-1, "", "")
    }

    override fun setThermometryRegionList(thermometryRegionList: List<ThermometryRegionBean>): ApiResult<String> {
        Log.e(TAG, "setThermometryRegionList Logic")
        return ApiResult(-1, "", "")
    }

    override fun startStreamPreview(streamCallback: StreamCallback): ApiResult<String> {
        Log.e(TAG, "startStreamPreview Logic")
        return ApiResult(-1, "", "")
    }

    override fun stopStreamPreview(): ApiResult<String> {
        Log.e(TAG, "stopStreamPreview Logic")
        return ApiResult(-1, "", "")
    }

}