package com.hik.viewercommon.data.device.api

import android.util.Log
import com.hik.f1module.F1UsbModuleHelper
import com.hik.f1module.OnAlarmListener
import com.hik.f1module.UsbSDK
import com.hik.library.LibraryProvider
import com.hik.library.data.ApiResult
import com.hik.library.tool.SPTool
import com.hik.modulelib.StreamCallback
import com.hik.modulelib.UsbModuleApi
import com.hik.modulelib.UsbModuleCallback
import com.hik.modulelib.UsbModuleInfo
import com.hik.modulelib.bean.ImageEnhancementBean
import com.hik.modulelib.bean.ImageEnhancementExBean
import com.hik.modulelib.bean.ImageVideoAdjustBean
import com.hik.modulelib.bean.SystemHardwareServerBean
import com.hik.modulelib.bean.ThermometryBasicBean
import com.hik.modulelib.bean.ThermometryRegionBean
import com.hik.modulelib.bean.ThermometryRegionExpertBean
import com.hik.modulelib.helper.UsbDeviceHelper

class F1UsbModuleApi : UsbModuleApi {
    companion object {
        private const val TAG = "F1UsbModuleApi"
    }

    private var callback: UsbModuleCallback? = null
    private val onAlarmListener = object : OnAlarmListener {
        override fun onDeviceInfoReady() {
            //子线程
            //可以提前开始测温 防止“人体测温”进入后还得等待
//  !!!          ThermalSDK.startTmpMeasure()
            //
//            getUsbModuleInfo()
            //
            /*    Handler(Looper.getMainLooper()).post {
                    //
                    Toast.makeText(
                        AppApplication.instance,
                        "设备信息获取成功：${deviceInfo?.serialNo}",
                        Toast.LENGTH_SHORT
                    ).show()

                    //
                }*/
            /* Handler(Looper.getMainLooper()).post {
                 //
                 Toast.makeText(
                     AppApplication.instance,
                     "F1设备就绪",
                     Toast.LENGTH_SHORT
                 ).show()
             }*/
            callback?.onUsbModuleInfoReady()
            Log.e(TAG, "onUsbModuleInfoReady: ")
        }

        override fun onOfflinePicReady(picData: ByteArray) {
            callback?.onOfflinePicReady(picData)
        }

        override fun onTmpAlarm() {
            Log.e(TAG, "onTempAlarm: ")
            callback?.onTempAlarm()
        }

        override fun onVideoFreeze(isFreeze: Boolean) {
            callback?.onFreezeLoading(isFreeze)
            Log.e(TAG, "onFreezeLoading: $isFreeze")
        }

        override fun onVideoLost() {
            Log.e(TAG, "onVideoLost: ")
        }

        override fun onVideoReEnable() {
            Log.e(TAG, "onVideoReEnable: ")
        }

        override fun onVideoStart() {
            Log.e(TAG, "onVideoStart: ")
        }


    }

    init {
        //
        UsbSDK.init(LibraryProvider.getAppContext())
        F1UsbModuleHelper.setOnAlarmListener(onAlarmListener)
        /* ThermalSDK.setFramePreviewListener { frameData ->
             callback?.onFrameDataChanged(frameData)
         }*/
    }

    override fun init(_callback: UsbModuleCallback?) {
        callback = _callback
    }




    override fun openUsbModule(): ApiResult<String> {
        Log.e(TAG, " openUsbModule")
        /*      if (!UsbSDK.isUsbReady()) {
                  Log.e(TAG, "USB3 checkPermission: ")
                  //ToastHelper.showDebug("UsbSDK.checkPermission")
                  // check -> openUsb
                  UsbSDK.checkPermission()
              }*/
        val context = LibraryProvider.getAppContext()
        val usbModule = UsbDeviceHelper.getUsbDevice(context)
        if (usbModule != null) {
            Log.e(TAG, " openUsbModule usbModule")
            F1UsbModuleHelper.openUsbDevice(context, usbModule)
            return ApiResult(1, "", "")
        }
        return ApiResult(0, "", "openUsbModule failed")
    }

    override fun rebootUsbModule(): ApiResult<String> {
        return ApiResult(0, "", "")
    }

    override fun resetUsbModule(): ApiResult<String> {
        val isIndustryType = true
        //伪彩 13 IronRed2
        val imageEnhancement = ImageEnhancementBean(paletteMode = 13)
        this.setImageEnhancementEx(ImageEnhancementExBean(imageEnhancement))
        //测温点框 fixme
        this.setThermometryRegionExpertList(mutableListOf())
        //测温基本参数、报警
        val thermometryBasic = ThermometryBasicBean(
            enableCenterTem = false,
            enableHighTem = true,
            enableLowTem = false,
            enableAvgTem = false,
            temperatureRange = -1,
            temperatureUnit = 0,
            emissivity = if (isIndustryType) {
                "0.97"
            } else {
                "0.98"
            },
            distance = if (isIndustryType) {
                "1.50"
            } else {
                "1.00"
            },
            alert = "37.00",
            alarm = if (isIndustryType) {
                "55.00"
            } else {
                "37.50"
            },
            alarmEnable = false
        )
        this.setThermometryBasic(thermometryBasic)
        //人体补偿
        F1UsbModuleHelper.USB_SetBodyTemperatureCompensation(false, isIndustryType)
        //
//       SPTool.putString(LibConst.alarmkey, "false")
        return ApiResult(1, "", "")
    }

    override fun closeUsbModule(): ApiResult<String> {
        F1UsbModuleHelper.closeUsbDevice()
        F1UsbModuleHelper.USB_SetDevDetach()
        return ApiResult(1, "", "")
    }

    /*F1获取设备信息*/
    override fun getUsbModuleInfo(): ApiResult<UsbModuleInfo> {
        val usbModuleInfo = F1UsbModuleHelper.USB_GetUsbDeviceInfo()
        Log.e(
            TAG,
            "F1 getDeviceData: ${usbModuleInfo?.deviceName} ${usbModuleInfo?.serialNumber} ${usbModuleInfo?.devType}"
        )
        if (usbModuleInfo != null) {
            return ApiResult(1, usbModuleInfo, "")
        }
        return ApiResult(0, UsbModuleInfo(), "")
    }

    override fun startStreamPreview(streamCallback: StreamCallback): ApiResult<String> {

        return ApiResult(0, "", "startStreamPreview error")
    }

    override fun stopStreamPreview(): ApiResult<String> {
        F1UsbModuleHelper.stopStreamPreview()
        return ApiResult(0, "", "")
    }

    override fun setManualAdjust(): ApiResult<String> {
        val result = F1UsbModuleHelper.USB_SetAdjust()
        val resultCode = if (result) 1 else 0
        return ApiResult(resultCode, "", "")
    }

    override fun setImageEnhancementEx(imageEnhancementEx: ImageEnhancementExBean): ApiResult<String> {
        return ApiResult(0, "", "")
    }

    override fun getImageEnhancementEx(): ApiResult<ImageEnhancementExBean> {
        var imageEnhancement = ImageEnhancementBean()

        return ApiResult(1, ImageEnhancementExBean(imageEnhancement), "")
    }

    override fun setThermometryBasic(thermometryBasic: ThermometryBasicBean): ApiResult<String> {

        return ApiResult(1, "", "")
    }

    override fun setThermometryMode(mode: Int): ApiResult<String> {

        return ApiResult(1, "", "")
    }

    /*专家测温*/
    override fun setThermometryRegionExpertList(thermometryRegionExpertList: List<ThermometryRegionExpertBean>): ApiResult<String> {

        return ApiResult(1, "", "")
    }

    override fun setThermometryRegionList(thermometryRegionList: List<ThermometryRegionBean>): ApiResult<String> {
        return ApiResult(-1, "", "")
    }


    override fun getThermometryBasic(): ApiResult<ThermometryBasicBean> {
        var switchThermometryInfo = ThermometryBasicBean()

        Log.e(TAG, "getThermometryBasic: 获取上一次 " + switchThermometryInfo.emissivity)
        return ApiResult(1, switchThermometryInfo, "")
    }

    override fun getThermometryMode(): ApiResult<Int> {
        return ApiResult(0, 0, "")
    }

    override fun getThermometryRegionExpertList(): ApiResult<List<ThermometryRegionExpertBean>> {

        return ApiResult(1, mutableListOf(), "")
    }

    override fun getThermometryRegionList(): ApiResult<List<ThermometryRegionBean>> {

        return ApiResult(1, mutableListOf(), "")
    }

    override fun setImageBrightNess(brightness: Int): ApiResult<String> {

        return ApiResult(1, "", "")
    }

    override fun getImageBrightNess(): ApiResult<Int> {
        return ApiResult(0, 0, "")
    }

    override fun setImageContrast(contrast: Int): ApiResult<String> {

        return ApiResult(1, "", "")
    }

    override fun getImageVideoAdjust(): ApiResult<ImageVideoAdjustBean> {
        return ApiResult(0, ImageVideoAdjustBean(), "")
    }

    override fun getSystemHardwareServer(): ApiResult<SystemHardwareServerBean> {
        return ApiResult(0, SystemHardwareServerBean(), "")
    }

    override fun getImageContrast(): ApiResult<Int> {
        return ApiResult(0, 0, "")
    }

    override fun setImageVideoAdjust(imageVideoAdjustBean: ImageVideoAdjustBean): ApiResult<String> {
        return ApiResult(0, "", "")
    }

    //当前是 viewer


    //当前是 viewer


    private fun getStr(resId: Int, vararg arg: Any): String {
        return LibraryProvider.getAppContext().getString(resId, *arg)//*!!!
    }
}