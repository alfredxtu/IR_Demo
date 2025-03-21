package com.hik.viewercommon.data.device.api

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hcusbsdk.Interface.JavaInterface
import com.hcusbsdk.jna.HCUSBSDKByJNA
import com.hik.f2module.F2UsbModuleHelper
import com.hik.f2module.UsbConst
import com.hik.library.LibraryProvider
import com.hik.library.data.ApiResult
import com.hik.library.tool.SPTool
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
import com.hik.viewercommon.data.device.api.callback.F2ModuleStreamCallback
import com.hikvision.f2module.Const
import com.hikvision.f2module.model.UsbModuleConst
import com.hikvision.f2module.utils.ExceptionHelper
import com.hikvision.f2module.utils.TempHelper
import java.io.File

/**
 * Created by zhufangquan on 2022/7/25.
 */
class F2UsbModuleApi : UsbModuleApi {
    companion object {
        private const val TAG = "F2UsbModuleApi"
    }

    private var callback: UsbModuleCallback? = null
    override fun init(_callback: UsbModuleCallback?) {
        callback = _callback

    }



    override fun openUsbModule(): ApiResult<String> {
        var success = false
        val retryCount = 5
        var retryIndex = 0
        Log.d(TAG, "openUsbModule:USB_GetSDKVersion  ${F2UsbModuleHelper.USB_GetSDKVersion()}")
        Log.e(TAG, "openUsbModule:start retryIndex=$retryIndex")
        do {
            success = F2UsbModuleHelper.openUsbDevice(LibraryProvider.getAppContext())
            Log.e(TAG, "openUsbModule:do retryIndex=$retryIndex success=$success")
            if (!success) {
                retryIndex++
                //500+1000+1500+2000+2500 = 7500 milliseconds --- retry 5
                try {
                    Thread.sleep((retryIndex * 500).toLong())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } while (!success && retryIndex < retryCount)
        Log.e(TAG, "openUsbModule:end retryIndex=$retryIndex success=$success")
        //
        if (success) {
            val logFileDirPath = Const.f2ModuleSdkLogDirPath
            val logFileDirFile = File(logFileDirPath)
            if (!logFileDirFile.exists()) {
                logFileDirFile.mkdirs()
            }
            //打开日志记录 logLevel CLOSE_LEVEL=0 ERROR_LEVEL=1   DEBUG_LEVEL=2   INFO_LEVEL=3
            //autoDel true 最多同时创建 10 个日志文件，文件循环覆盖   false 不限制日志文件个数，保留所有日志
            F2UsbModuleHelper.USB_SetLogToFile(logFileDirPath, JavaInterface.INFO_LEVEL, true)
            //
            callback?.onUsbModuleInfoReady() //打开后可以去获取设备信息
            return ApiResult(1, "", "")
        }
        return ApiResult(1, "", "")
    }

    override fun rebootUsbModule(): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            val success = F2UsbModuleHelper.USB_SetSystemReboot()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageEnhancement: commandState end")
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                commandState
            }
            //先延用原来的提示
            if (success) {
                return ApiResult(1, "", "")
            }
            return ApiResult(0, "", "rebootUsbModule failed")
        }
    }

    override fun resetUsbModule(): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            val success = F2UsbModuleHelper.USB_SetSystemReset()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageEnhancement: commandState end")
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                commandState
            }
            //先延用原来的提示
            if (success) {
                return ApiResult(1, "", "")
            }
            return ApiResult(0, "", "resetUsbModule failed")
        }
    }

    override fun closeUsbModule(): ApiResult<String> {
        Log.e(TAG, "close1UsbModule: 正常登出 start")
        val success = F2UsbModuleHelper.USB_Logout()
        //F2UsbModuleHelper.USB_Cleanup()
        Log.e(TAG, "close1UsbModule: 正常登出 end")
        if (success) {
            return ApiResult(1, "", "")
        }
        return ApiResult(0, "", "closeUsbModule failed")
    }

    override fun getUsbModuleInfo(): ApiResult<UsbModuleInfo> {
        synchronized(F2UsbModuleApi::class.java) {
            val usbModuleInfo = F2UsbModuleHelper.USB_GetSystemDeviceInfo()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageEnhancement: commandState end")
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                commandState
            }
            //先延用原来的提示
            if (usbModuleInfo != null) {
                return ApiResult(1, usbModuleInfo, "")
            }
            return ApiResult(code, UsbModuleInfo(), "getUsbModuleInfo failed")
        }
    }

    override fun startStreamPreview(streamCallback: StreamCallback): ApiResult<String> {
        val fStreamCallBack = (streamCallback as F2ModuleStreamCallback).fStreamCallBack
        if (fStreamCallBack != null) {
            //
            val streamingNew = Const.moduleConfig.isStreamingNew
            val frameRate = Const.moduleConfig.f2ModuleFrameRate
            val videoCodingType = Const.moduleConfig.f2ModuleVideoCodingType
            val previewSDKSize = Const.moduleConfig.modulePreviewSDKSize
            //先执行！！！
            Log.e(
                TAG,
                "startStreamPreview: 进行一次 stopStreamPreview ---start--- streamingNew=$streamingNew"
            )
            val context = LibraryProvider.getAppContext()
            val resultCodeStop = F2UsbModuleHelper.stopStreamPreview(context, streamingNew)
            Log.e(
                TAG,
                "startStreamPreview: 进行一次 stopStreamPreview ---end--- resultCodeStop=$resultCodeStop"
            )
            val resultCode = F2UsbModuleHelper.startStreamPreview(
                fStreamCallBack, previewSDKSize, frameRate, videoCodingType,
                JavaInterface.USB_STREAM_YUY2, streamingNew
            )
            /*   var commandState: Int
               do {
                   commandState = F2UsbModuleHelper.USB_GetCommandState()
                   Log.e(
                       TAG,
                       "setImageEnhancement: commandState=$commandState"
                   )
                   if (commandState == 1) {
                       Thread.sleep(100)
                   }
               } while (commandState == 1) //
               Log.e(TAG, "setImageEnhancement: commandState end")
               val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                   1 //1代表成功
               } else {
                   commandState
               }*/
            Log.e(
                TAG,
                "startStreamPreview: streamingNew=$streamingNew frameRate=$frameRate videoCodingType=$videoCodingType"
            )
            Log.e(
                TAG,
                "startStreamPreview: resultCode=$resultCode previewSDKSize=${previewSDKSize}"
            )
            return if (resultCode == 1) {
                ApiResult(1, "", "")
            } else {
                ApiResult(0, "", "startStreamPreview error $resultCode")
            }
        }
        return ApiResult(0, "", "startStreamPreview error")
    }

    override fun stopStreamPreview(): ApiResult<String> {
        val context = LibraryProvider.getAppContext()
        val streamingNew = Const.moduleConfig.isStreamingNew
        val resultCode = F2UsbModuleHelper.stopStreamPreview(context, streamingNew)
        Log.e(TAG, "stopStreamPreview:resultCode= $resultCode")
        return ApiResult(1, "", "")
    }

    override fun setManualAdjust(): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            val resultCode = F2UsbModuleHelper.USB_SetImageManualCorrect()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageEnhancement: commandState end")
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                commandState
            }
            /* if (!ShareDataManager.isResponseConfig) {
              val msg = LibraryProvider.getAppContext().getString(R.string.ViewerConfigSettingFailed)
            return ApiResult(0, "", msg)
        }*/
            return ApiResult(code, "", "")
        }
    }

    override fun setImageEnhancementEx(imageEnhancementEx: ImageEnhancementExBean): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            val imageEnhancement = imageEnhancementEx.imageEnhancement
            var pseudoColor = 0
            var birdWatchingMode = 0
            var highLightMode = 0
            if (imageEnhancement.paletteMode == UsbModuleConst.WC_GN) {
                //观鸟(特殊的白热)
                pseudoColor = 1 //1-白热
                birdWatchingMode = 1 //开启观鸟
                highLightMode = 0 //关闭红热凸显
            } else if (imageEnhancement.paletteMode == UsbModuleConst.WC_HRTX) {
                //红热凸显(特殊的白热)
                pseudoColor = 1 //1-白热
                birdWatchingMode = 0 //关闭观鸟
                highLightMode = 1 //开启红热凸显
            } else {
                pseudoColor = imageEnhancement.paletteMode
                birdWatchingMode = 0 //关闭观鸟
                highLightMode = 0 //关闭红热凸显
            }
            //覆盖值
            imageEnhancement.paletteMode = pseudoColor
            imageEnhancement.birdWatchingMode = birdWatchingMode
            imageEnhancement.highLightMode = highLightMode
            //
            val resultCode = F2UsbModuleHelper.USB_SetImageEnhancementV20(imageEnhancementEx)
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageEnhancement: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }

            return ApiResult(code, "", "")
        }
    }


    override fun setThermometryBasic(thermometryBasic: ThermometryBasicBean): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            //add 2022-10-18
            //1-不叠加  2-叠加
            thermometryBasic.thermometryStreamOverlay = if (true) 1 else 2
            //add 2022-10-18
            //fixme
            //仅供 F2ThermalViewer 内读取使用
            Const.thermometryBasic4Temp = thermometryBasic
            Const.alarmTempEnable4Temp = thermometryBasic.alarmEnable
            Const.alarmTemp4Temp = thermometryBasic.alarm //80℃
            Const.tmpLevelCode4Temp = thermometryBasic.temperatureRange //温度级别
            //
            //====================== Copy ======== 为了修改值后不影响原业务，如：set接口后未get情况下======================
            val thermometryBasicJson = Gson().toJson(thermometryBasic)
            val thermometryBasicForApi =
                Gson().fromJson(thermometryBasicJson, ThermometryBasicBean::class.java)
            //thermometryBasicForApi 改动只针对接口，不影响原业务
            //add 2023-4-24 温度单位 Code 转换
            val tempUnitCode = thermometryBasicForApi.temperatureUnit
            thermometryBasicForApi.temperatureUnit = getF2TempUnitCode(tempUnitCode) //F2 API 使用
            Log.e(
                TAG,
                "setThermometryBasic:tempUnitCode $tempUnitCode->${thermometryBasicForApi.temperatureUnit}"
            )
            //F2 需要转化数值
            //80℃
            val alarmTemp_C = thermometryBasicForApi.alarm
            //1800
            thermometryBasicForApi.alarm = TempHelper.getF2AlarmTemp(alarmTemp_C) //F2 API 使用
            //0.97 -> 97
            thermometryBasicForApi.emissivity =
                TempHelper.getF2Emissivity(thermometryBasicForApi.emissivity) //F2 API 使用
            thermometryBasicForApi.distance =
                TempHelper.getF2Distance(thermometryBasicForApi.distance) //F2 API 使用
            Log.e(
                TAG,
                "$tempUnitCode 下发 setThermometryBasic: ${thermometryBasicForApi.temperatureUnit} ${thermometryBasicForApi.alarm}"
            )
            //
            if (!Const.moduleConfig.moduleIsImproveFirmware) {
                //旧版本固件报警兼容
                Log.e(TAG, "setThermometryBasic: 旧版本固件报警兼容")
                oldFirmwareThermometryBasicForApi(thermometryBasicForApi)
            }
            val resultCode = F2UsbModuleHelper.USB_SetThermometryBasicParam(thermometryBasicForApi)
            Log.e(TAG, "setThermometryBasic: resultCode=$resultCode")
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setThermometryBasic: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setThermometryBasic: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, "", "")
        }
    }


    override fun setThermometryMode(mode: Int): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            //测温模式: 1-普通; 2-专家
            var resultCode = F2UsbModuleHelper.USB_SetThermometryMode(mode)
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setThermometryMode: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setThermometryMode: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            //        val msg = LibraryProvider.getAppContext().getString(R.string.ViewerConfigSettingFailed)
            return ApiResult(code, "", "")
        }
    }

    override fun setThermometryRegionList(thermometryRegionList: List<ThermometryRegionBean>): ApiResult<String> {
        //TODO  synchronized
        val resultCode = F2UsbModuleHelper.USB_SetThermometryRegions(thermometryRegionList)
        return ApiResult(1, "", "")
    }

    /**
     * 专家测温
     * */
    override fun setThermometryRegionExpertList(thermometryRegionExpertList: List<ThermometryRegionExpertBean>): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            //TODO F2 临时
            //仅供 F2ThermalViewer 内读取使用
            Const.thermometryRegionExperts4Temp = thermometryRegionExpertList
            //====================== Copy ======== 为了修改值后不影响原业务，如：set接口后未get情况下======================
            val thermometryRegionExpertListJson = Gson().toJson(thermometryRegionExpertList)
            val type = object : TypeToken<List<ThermometryRegionExpertBean>>() {}.type
            val thermometryRegionExpertListForApi: List<ThermometryRegionExpertBean> =
                Gson().fromJson(thermometryRegionExpertListJson, type)
            //thermometryBasicForApi 改动只针对接口，不影响原业务
            thermometryRegionExpertListForApi.forEach { thermometryBasicForApi ->
                thermometryBasicForApi.reflectiveTemp = "1100"
                //格式化
                thermometryBasicForApi.alarm =
                    thermometryBasicForApi.alarm.toFloat().toInt().toString()
                //
                thermometryBasicForApi.emissivity =
                    TempHelper.getF2Emissivity(thermometryBasicForApi.emissivity)
                thermometryBasicForApi.distance =
                    TempHelper.getF2Distance(thermometryBasicForApi.distance)
            }
            //测温模式: 1-普通; 2-专家
            /*  val mode = if (thermometryRegionExpertList.isNotEmpty()) {
              2
          } else {
              1
          }*/
            //2022-10-21 固定写死 专家 2023-12-11 考虑改到预览页下发一次即可
//            this.setThermometryMode(2)
            //
            val result =
                F2UsbModuleHelper.USB_SetThermometryExpertRegions(thermometryRegionExpertListForApi)
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setThermometryRegionExpertList: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setThermometryRegionExpertList: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, "", "")
        }
    }


    override fun getThermometryBasic(): ApiResult<ThermometryBasicBean> {
        synchronized(F2UsbModuleApi::class.java) {
            val thermometryBasic = F2UsbModuleHelper.USB_GetThermometryBasicParam()
            if (!Const.moduleConfig.moduleIsImproveFirmware) {
                //旧固件兼容
                Log.e(TAG, "getThermometryBasic: 旧版本固件报警兼容")
                oldFirmwareThermometryBasic(thermometryBasic)
            }
            //add 2023-4-24 温度单位 Code 转换
            val f2TempUnitCode = thermometryBasic.temperatureUnit
            //手持和 F1 模组接口的温度单位定义是从 0 开始
            thermometryBasic.temperatureUnit = getTempUnitCode(f2TempUnitCode) //对外使用
            val f2AlarmTemp = thermometryBasic.alarm //1800
            ///F2 需要转化数值 80℃
            thermometryBasic.alarm = TempHelper.getAlarmTemp(f2AlarmTemp) //对外使用 80℃
            val f2Emissivity = thermometryBasic.emissivity //97
            //0.97
            thermometryBasic.emissivity = TempHelper.getEmissivity(f2Emissivity) //对外使用
            val f2Distance = thermometryBasic.distance
            thermometryBasic.distance = TempHelper.getDistance(f2Distance) //对外使用
            Log.e(
                TAG,
                "获取 getThermometryBasic: ${thermometryBasic.temperatureUnit} ${thermometryBasic.alarm}"
            )
            //add 2022-10-18
            //fixme
            //仅供 F2ThermalViewer 内读取使用
            Const.thermometryBasic4Temp = thermometryBasic
            Const.alarmTempEnable4Temp = thermometryBasic.alarmEnable
            Const.alarmTemp4Temp = thermometryBasic.alarm //37.5℃  80℃
            Const.tmpLevelCode4Temp = thermometryBasic.temperatureRange //温度级别
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "getThermometryBasic: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "getThermometryBasic: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, thermometryBasic, "")
        }
    }

    override fun getThermometryMode(): ApiResult<Int> {
        synchronized(F2UsbModuleApi::class.java) {
            val thermometryMode = F2UsbModuleHelper.USB_GetThermometryMode()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "getThermometryMode: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "getThermometryMode: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, thermometryMode, "")
        }
    }

    override fun getThermometryRegionExpertList(): ApiResult<List<ThermometryRegionExpertBean>> {
        synchronized(F2UsbModuleApi::class.java) {
            val thermometryRegionExpertList = F2UsbModuleHelper.USB_GetThermometryExpertRegions()
            if (thermometryRegionExpertList == null) {
                return ApiResult(0, mutableListOf(), "专家规则获取有误")
            }
            //仅供 F2ThermalViewer 内读取使用
            Const.thermometryRegionExperts4Temp = thermometryRegionExpertList
            //
            thermometryRegionExpertList.forEach { thermometryRegionExpert ->
                if (thermometryRegionExpert.enable) {
                    for ((index, point) in thermometryRegionExpert.pointList.withIndex()) {
                        Log.e(
                            TAG,
                            "getThermometryRegionExpertList: index=$index point=${point.x} ${point.y}"
                        )
                    }
                }
            }
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "getThermometryRegionExpertList: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "getThermometryRegionExpertList: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, thermometryRegionExpertList, "")
        }
    }

    override fun getThermometryRegionList(): ApiResult<List<ThermometryRegionBean>> {
        //TODO  synchronized
        val result = F2UsbModuleHelper.USB_GetThermometryRegions()
        return ApiResult(1, result, "")
    }

    override fun getImageEnhancementEx(): ApiResult<ImageEnhancementExBean> {
        synchronized(F2UsbModuleApi::class.java) {
            val imageEnhancementEx = F2UsbModuleHelper.USB_GetImageEnhancementV20()
            val imageEnhancement = imageEnhancementEx.imageEnhancement
            if (imageEnhancement.highLightMode == 1) {//红热凸显
                imageEnhancement.paletteMode = UsbModuleConst.WC_HRTX
            } else if (imageEnhancement.birdWatchingMode == 1) {
                imageEnhancement.paletteMode = UsbModuleConst.WC_GN
            }
            /*    val serialNo = ShareDataManager.UsbModuleInfo.serialNumber
            //默认 14-铁红2
            val pseudoColor = SPTool.getInt(USBDeviceConst.GET_PSEUDO_COLOR_ + serialNo, 14)*/
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "getImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "getImageEnhancement: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, imageEnhancementEx, "")
        }
    }

    override fun setImageBrightNess(brightness: Int): ApiResult<String> {
        val resultCode = F2UsbModuleHelper.USB_SetImageBrightNess(brightness)
        //
        var commandState: Int
        do {
            commandState = F2UsbModuleHelper.USB_GetCommandState()
            Log.e(
                TAG,
                "setImageVideoAdjust: commandState=$commandState"
            )
            if (commandState == 1) {
                Thread.sleep(100)
            }
        } while (commandState == 1) //
        Log.e(TAG, "setImageVideoAdjust: commandState end")
        var msg = ""
        val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
            1 //1代表成功
        } else {
            msg = ExceptionHelper.getMsg(commandState)
            commandState
        }
        return ApiResult(code, "", "")
    }

    override fun getImageBrightNess(): ApiResult<Int> {
        val brightness = F2UsbModuleHelper.USB_GetImageBrightNess()
        //
        var commandState: Int
        do {
            commandState = F2UsbModuleHelper.USB_GetCommandState()
            Log.e(
                TAG,
                "getImageBrightNess: commandState=$commandState"
            )
            if (commandState == 1) {
                Thread.sleep(100)
            }
        } while (commandState == 1) //
        Log.e(TAG, "getImageBrightNess: commandState end")
        var msg = ""
        val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
            1 //1代表成功
        } else {
            msg = ExceptionHelper.getMsg(commandState)
            commandState
        }
        return ApiResult(code, brightness, "")
    }

    override fun setImageContrast(contrast: Int): ApiResult<String> {
        val resultCode = F2UsbModuleHelper.USB_SetImageContrast(contrast)
        //
        var commandState: Int
        do {
            commandState = F2UsbModuleHelper.USB_GetCommandState()
            Log.e(
                TAG,
                "setImageVideoAdjust: commandState=$commandState"
            )
            if (commandState == 1) {
                Thread.sleep(100)
            }
        } while (commandState == 1) //
        Log.e(TAG, "setImageVideoAdjust: commandState end")
        var msg = ""
        val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
            1 //1代表成功
        } else {
            msg = ExceptionHelper.getMsg(commandState)
            commandState
        }
        return ApiResult(code, "", "")
    }

    override fun getImageContrast(): ApiResult<Int> {
        val contrast = F2UsbModuleHelper.USB_GetImageContrast()
        //
        var commandState: Int
        do {
            commandState = F2UsbModuleHelper.USB_GetCommandState()
            Log.e(
                TAG,
                "getImageContrast: commandState=$commandState"
            )
            if (commandState == 1) {
                Thread.sleep(100)
            }
        } while (commandState == 1) //
        Log.e(TAG, "getImageContrast: commandState end")
        var msg = ""
        val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
            1 //1代表成功
        } else {
            msg = ExceptionHelper.getMsg(commandState)
            commandState
        }
        return ApiResult(code, contrast, "")
    }

    override fun getImageVideoAdjust(): ApiResult<ImageVideoAdjustBean> {
        synchronized(F2UsbModuleApi::class.java) {
            val imageVideoAdjust = F2UsbModuleHelper.USB_GetImageVideoAdjust()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "getImageVideoAdjust: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "getImageVideoAdjust: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, imageVideoAdjust, "")
        }
    }

    override fun getSystemHardwareServer(): ApiResult<SystemHardwareServerBean> {
        synchronized(F2UsbModuleApi::class.java) {
            val systemHardwareServer = F2UsbModuleHelper.USB_GetSystemHardwareServer()
            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageEnhancement: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageEnhancement: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, systemHardwareServer, "")
        }
    }

    //
    override fun setImageVideoAdjust(imageVideoAdjust: ImageVideoAdjustBean): ApiResult<String> {
        synchronized(F2UsbModuleApi::class.java) {
            //附加逻辑============== start ===============
            //由于F2镜头是横屏的，为了规避，硬件默认设置1 为了统一 也改成默认 1
            imageVideoAdjust.corridor = 1
            //附加逻辑============== end ===============
            val resultCode = F2UsbModuleHelper.USB_SetImageVideoAdjust(imageVideoAdjust)

            //
            var commandState: Int
            do {
                commandState = F2UsbModuleHelper.USB_GetCommandState()
                Log.e(
                    TAG,
                    "setImageVideoAdjust: commandState=$commandState"
                )
                if (commandState == 1) {
                    Thread.sleep(100)
                }
            } while (commandState == 1) //
            Log.e(TAG, "setImageVideoAdjust: commandState end")
            var msg = ""
            val code = if (commandState == UsbConst.Api.USB_ERROR_NO_ERROR) {
                1 //1代表成功
            } else {
                msg = ExceptionHelper.getMsg(commandState)
                commandState
            }
            return ApiResult(code, "", "")
        }
    }






    private fun oldFirmwareThermometryBasicForApi(thermometryBasicForApi: ThermometryBasicBean) {
        if (thermometryBasicForApi.alarmEnable) {
            //app 端设置了报警打开
//                thermometryBasicForApi.alarm = thermometryBasicForApi.alarm //就是原值
        } else {
            //app 端设置了报警关闭
            //保存真实值到本地
            val ALARM_REAL_KEY = Const.usbModuleInfo.serialNumber + "_alarm"
//            val ALARM_REAL_KEY = ShareDataManager.usbModuleInfo.serialNumber + "_alarmReal"
            SPTool.putString(ALARM_REAL_KEY, thermometryBasicForApi.alarm)
            Log.e(TAG, "test_alarm saveAlarmReal: ${thermometryBasicForApi.alarm}")
            //更新 alarm 设置 极限值代表关闭------------------ 只有这里会赋值 4600 ！！！
            thermometryBasicForApi.alarm = Const.MAX_ALARM_TEMP_TY
        }
    }

    private fun oldFirmwareThermometryBasic(thermometryBasic: ThermometryBasicBean) {
        //极限值代表关闭------------------
        val closeAlarm =
            thermometryBasic.alarm == Const.MAX_ALARM_TEMP || thermometryBasic.alarm == Const.MAX_ALARM_TEMP_20221118 || thermometryBasic.alarm == Const.MAX_ALARM_TEMP_TY
        val alarmTempEnable = !closeAlarm
        if (alarmTempEnable) {
            //硬件报警状态是打开
            thermometryBasic.alarmEnable = true
//          thermometryBasic.alarm = thermometryBasic.alarm //就是原值
        } else {
            //硬件报警状态是关闭
            thermometryBasic.alarmEnable = false
            //覆盖 alarm
            val ALARM_REAL_KEY = Const.usbModuleInfo.serialNumber + "_alarm"
//            val ALARM_REAL_KEY = ShareDataManager.usbModuleInfo.serialNumber + "_alarmReal"
            val alarmReal = SPTool.getString(ALARM_REAL_KEY, Const.DEFAULT_ALARM_TEMP)
            thermometryBasic.alarm = alarmReal
        }
    }

    fun getTempUnitCode(f2TempUnitCode: Int): Int {
        //手持和 F1 模组接口的温度单位定义是从 0 开始 ，而 F2 模组接口的温度单位是从 1 开始
        val tempUnitCode = when (f2TempUnitCode) {
            1 -> 0
            2 -> 1
            3 -> 2
            else -> 0
        }
        return tempUnitCode
    }

    fun getF2TempUnitCode(tempUnitCode: Int): Int {
        //手持和 F1 模组接口的温度单位定义是从 0 开始 ，而 F2 模组接口的温度单位是从 1 开始
        val f2TempUnitCode = when (tempUnitCode) {
            0 -> 1
            1 -> 2
            2 -> 3
            else -> 1
        }
        return f2TempUnitCode
    }
}