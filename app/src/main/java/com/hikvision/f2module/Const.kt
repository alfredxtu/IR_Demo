package com.hikvision.f2module

import android.util.Log
import android.util.Size
import com.hik.library.LibraryProvider
import com.hik.library.tool.BIOTool
import com.hik.library.tool.LESTool
import com.hik.modulelib.UsbModuleInfo
import com.hik.modulelib.bean.ThermometryBasicBean
import com.hik.modulelib.bean.ThermometryRegionExpertBean
import com.hik.modulelib.helper.UsbDeviceHelper
import com.hikvision.f2module.model.UsbModuleType
import com.hikvision.f2module.ui.FirstActivity
import com.hikvision.f2module.ui.FirstActivity.Companion
import com.hikvision.f2module.ui.MainActivity
import com.hikvision.f2module.utils.ModuleType
import com.hikvision.f2module.utils.UsbTools.convertUsbModuleVersion
import java.io.File
import java.io.FileOutputStream


/**
 * @Author:   Wu Youliang
 * @Create:   2022/10/13  14:49
 * @Company:  Hangzhou HikVision CO.,LTD.
 */

object Const {
    private const val TAG = "Const"

    const val PREVIEW_DUAL_SCALE = 1
    var moduleConfig:ModuleConfig=ModuleConfig()


    //F2
    const val F2_MODULE_PREVIEW_WIDTH = 192
    const val F2_MODULE_PREVIEW_HEIGHT = 256
    const val F2_MODULE_PREVIEW_HEIGHT_SDK = 520

    //F23
    const val F23_MODULE_PREVIEW_WIDTH = 288
    const val F23_MODULE_PREVIEW_HEIGHT = 384
    const val F23_MODULE_PREVIEW_HEIGHT_SDK = 776

    //F2V2
    const val F2V2_MODULE_PREVIEW_WIDTH = 192
    const val F2V2_MODULE_PREVIEW_HEIGHT = 256
    const val F2V2_MODULE_PREVIEW_HEIGHT_SDK = 344


    //==========================================================
    const val F2_MODULE_FRAMERATE_25 = 25
    const val F2_MODULE_FRAMERATE_50 = 50

    //码流
    const val F2_MODULE_VIDEO_CODING_TYPE_8 = 8
    const val F2_MODULE_VIDEO_CODING_TYPE_11 = 11
    const val F2_MODULE_VIDEO_CODING_TYPE_12 = 12


    //码流8
    const val F2_MODULE_VIDEO_CODING_TYPE_8_SIZE = 201248
    const val F23_MODULE_VIDEO_CODING_TYPE_8_SIZE = 391712


    const val F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_TJ32 = 176672

    //截断的码流8
    const val F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_CUT = 102944

    //码流11
    const val F2_MODULE_VIDEO_CODING_TYPE_11_SIZE = 206392
    const val F23_MODULE_VIDEO_CODING_TYPE_11_SIZE = 453688

    //截断的码流11
    const val F2_MODULE_VIDEO_CODING_TYPE_11_SIZE_CUT = 105016
    const val F2_V2_MODULE_VIDEO_CODING_TYPE_8_SIZE = F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_TJ32

    //------------------  F2V2 -------------------------------------------------
    const val F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE = 203720

    const val F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF = 183496

    //------------------ F0 ---------------------------------------------
    //F0 码流12
    const val F0_MODULE_VIDEO_CODING_TYPE_12_SIZE = 61384

    const val F0_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF = 41160

    //F23 码流12
    const val F23_MODULE_VIDEO_CODING_TYPE_12_SIZE = 193480

    //F2 码流12
    const val F2_MODULE_VIDEO_CODING_TYPE_12_SIZE = 101320



    //F2
    private val F2_MODULE_PREVIEW_SIZE = Size(192, 256)

    //F0
    val F0_MODULE_PREVIEW_SIZE = Size(96, 96)

    //(256 + 4) * 2
    val F2_MODULE_PREVIEW_SDK_SIZE = Size(192, 520)

    //热成像是256*192横图 w*h*(1.5+2)+w*4*2*2 = w * sdkH * 2  sdkH=344
    val F2_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12 = Size(256, 344)

    //
    val F2_MODULE_PREVIEW_RAWDATA_SIZE = Size(192, 256)
    val F2_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12 = Size(256, 192)

    //F23
    val F23_MODULE_PREVIEW_SIZE = Size(288, 384)

    //(384 + 4) * 2
    val F23_MODULE_PREVIEW_SDK_SIZE = Size(288, 776)

    //w*h*(1.5+2)+w*4*2*2 = w * sdkH * 2   sdkH=176
    val F0_MODULE_PREVIEW_SDK_SIZE = Size(96, 176)

    //热成像是384*288横图
    val F23_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12 = Size(384, 512)

    //
    val F23_MODULE_PREVIEW_RAWDATA_SIZE = Size(288, 384)
    val F23_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12 = Size(384, 288)


    //高温报警默认值
    const val DEFAULT_ALARM_TEMP = "1800"

    //高温报警极限值--20221118以前的旧固件
    const val MAX_ALARM_TEMP = "4500"

    //高温报警极限值--20221118的旧固件
    const val MAX_ALARM_TEMP_20221118 = "5000"

    //高温报警极限值--统一
    const val MAX_ALARM_TEMP_TY = "4600"



    var isSight=false


    var usbModuleInfo = UsbModuleInfo()
    var f2ModuleSdkLogDirPath:String=""


    var thermometryRegionExperts4Temp: List<ThermometryRegionExpertBean> = mutableListOf()
    var thermometryBasic4Temp = ThermometryBasicBean()
    var alarmTempEnable4Temp = false
    var alarmTemp4Temp = "80" //80℃
    var tmpLevelCode4Temp = 0

    var isPhoneUIReversePortrait:Boolean=false

    var logoIsUp=false

    val showKTmpLineSizeList: MutableList<Int> = mutableListOf()

    var showFirSize:Size=Size(0,0)

    @Deprecated("")
    var usbModuleType: UsbModuleType = UsbModuleType.NONE
    var lastUsbModuleType: UsbModuleType = UsbModuleType.NONE
    fun checkUsbModuleType(needOverwrite: Boolean = true): UsbModuleType {
        var type: UsbModuleType = UsbModuleType.NONE
        //
        val usbDevice = UsbDeviceHelper.getUsbDevice(LibraryProvider.getAppContext())
        if (usbDevice != null) {
            if (usbDevice.vendorId == UsbDeviceHelper.USB_DEVICE_VID) {
                if (usbDevice.productId == UsbDeviceHelper.USB_DEVICE_PID_F1) {
                    type = UsbModuleType.F1
//                } else if (usbDevice.productId == UsbDeviceHelper.USB_DEVICE_PID_F2) {
                    //兼容老 factory
                } else if (usbDevice.productId == UsbDeviceHelper.USB_DEVICE_PID_F2 || usbDevice.productId == 257) {
                    type = UsbModuleType.F2
                }
            } else if (usbDevice.vendorId == 8367) { //0x20AF
                type = UsbModuleType.F2
            }
        }
        if (needOverwrite) {
            //记录
            usbModuleType = type
            lastUsbModuleType = type
        }
        return type
    }

    fun setF2V2Param(videoCodeType: Int=F2_MODULE_VIDEO_CODING_TYPE_8){
        if (videoCodeType==F2_MODULE_VIDEO_CODING_TYPE_8){
            moduleConfig=ModuleConfig(
                modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_8,
                f2ModuleVideoCodingTypeSize = F2_V2_MODULE_VIDEO_CODING_TYPE_8_SIZE,
                moduleIsImproveFirmware=true,
                moduleStatusInitializedFromHead=true,
                isStreamingNew=true,
                moduleType = ModuleType.F2ModuleType.F2V2,
            )
        }else{
            moduleConfig=ModuleConfig(
                modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_12,
                f2ModuleVideoCodingTypeSize = F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE,
                moduleIsImproveFirmware=true,
                moduleStatusInitializedFromHead=true,
                isStreamingNew=true,
                moduleType = ModuleType.F2ModuleType.F2V2,
            )
        }
    }

    fun setF0Param(){
        moduleConfig=ModuleConfig(
            modulePreviewSize=F0_MODULE_PREVIEW_SIZE,
            modulePreviewSDKSize=F0_MODULE_PREVIEW_SDK_SIZE,
            modulePreviewRawdataSize=F0_MODULE_PREVIEW_SDK_SIZE,

            f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,

            f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_12,
            f2ModuleVideoCodingTypeSize = F0_MODULE_VIDEO_CODING_TYPE_12_SIZE,
            moduleIsImproveFirmware=true,
            moduleStatusInitializedFromHead=true,
            isStreamingNew=true,
            moduleType = ModuleType.F2ModuleType.F0,
        )
    }


    fun setF23Param(buildDate:Int,videoCodeType: Int=F2_MODULE_VIDEO_CODING_TYPE_8){
        when{
            buildDate<= 20231116->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F23_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F23_MODULE_PREVIEW_SDK_SIZE,
                    modulePreviewRawdataSize=F23_MODULE_PREVIEW_RAWDATA_SIZE,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_50,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_11,
                    f2ModuleVideoCodingTypeSize = F23_MODULE_VIDEO_CODING_TYPE_11_SIZE,
                    moduleIsImproveFirmware=true,
                    moduleStatusInitializedFromHead=false,
                    isStreamingNew=false,
                    moduleType = ModuleType.F2ModuleType.F23,
                )
            }
            buildDate<= 20231229->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F23_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F23_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                    modulePreviewRawdataSize=F23_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_50,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_12,
                    f2ModuleVideoCodingTypeSize = F23_MODULE_VIDEO_CODING_TYPE_12_SIZE,
                    moduleIsImproveFirmware=true,
                    moduleStatusInitializedFromHead=false,
                    isStreamingNew=false,
                    moduleType = ModuleType.F2ModuleType.F23,
                )

            }

            else->{

                if (videoCodeType==F2_MODULE_VIDEO_CODING_TYPE_8){
                    moduleConfig=ModuleConfig(
                        modulePreviewSize=F23_MODULE_PREVIEW_SIZE,
                        modulePreviewSDKSize=F23_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                        modulePreviewRawdataSize=F23_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                        f2ModuleFrameRate = F2_MODULE_FRAMERATE_50,
                        f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_8,
                        f2ModuleVideoCodingTypeSize = F23_MODULE_VIDEO_CODING_TYPE_8_SIZE,
                        moduleIsImproveFirmware=true,
                        moduleStatusInitializedFromHead=true,
                        isStreamingNew=true,
                        moduleType = ModuleType.F2ModuleType.F23,
                    )
                }else{
                    moduleConfig=ModuleConfig(
                        modulePreviewSize=F23_MODULE_PREVIEW_SIZE,
                        modulePreviewSDKSize=F23_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                        modulePreviewRawdataSize=F23_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                        f2ModuleFrameRate = F2_MODULE_FRAMERATE_50,
                        f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_12,
                        f2ModuleVideoCodingTypeSize = F23_MODULE_VIDEO_CODING_TYPE_12_SIZE,
                        moduleIsImproveFirmware=true,
                        moduleStatusInitializedFromHead=true,
                        isStreamingNew=true,
                        moduleType = ModuleType.F2ModuleType.F23,
                    )
                }
            }
        }
    }

    fun setF2Param(buildDate:Int){
        Log.d(TAG, "setF2Param:buildDate  $buildDate")
        when{
            buildDate<=20221121->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE,
                    modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_8,
                    f2ModuleVideoCodingTypeSize = F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_CUT,
                    moduleIsImproveFirmware=false,
                    moduleStatusInitializedFromHead=false,
                    isStreamingNew=false,
                    moduleType = ModuleType.F2ModuleType.F2,
                )

            }
            buildDate<= 20231115->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE,
                    modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_11,
                    f2ModuleVideoCodingTypeSize = F2_MODULE_VIDEO_CODING_TYPE_11_SIZE,
                    moduleIsImproveFirmware=true,
                    moduleStatusInitializedFromHead=false,
                    isStreamingNew=false,
                    moduleType = ModuleType.F2ModuleType.F2,
                )

            }
            buildDate<= 20231229->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                    modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_12,
                    f2ModuleVideoCodingTypeSize = F2_MODULE_VIDEO_CODING_TYPE_12_SIZE,
                    moduleIsImproveFirmware=true,
                    moduleStatusInitializedFromHead=false,
                    isStreamingNew=false,
                    moduleType = ModuleType.F2ModuleType.F2,
                )

            }
            buildDate==20240306->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                    modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_8,
                    f2ModuleVideoCodingTypeSize = F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_TJ32,
                    moduleIsImproveFirmware=false,
                    moduleStatusInitializedFromHead=false,
                    isStreamingNew=false,
                    moduleType = ModuleType.F2ModuleType.F2,
                )
            }
            else->{
                moduleConfig=ModuleConfig(
                    modulePreviewSize=F2_MODULE_PREVIEW_SIZE,
                    modulePreviewSDKSize=F2_MODULE_PREVIEW_SDK_SIZE_VideoCodingType12,
                    modulePreviewRawdataSize=F2_MODULE_PREVIEW_RAWDATA_SIZE_VideoCodingType12,

                    f2ModuleFrameRate = F2_MODULE_FRAMERATE_25,
                    f2ModuleVideoCodingType = F2_MODULE_VIDEO_CODING_TYPE_12,
                    f2ModuleVideoCodingTypeSize = F2_MODULE_VIDEO_CODING_TYPE_12_SIZE,
                    moduleIsImproveFirmware=true,
                    moduleStatusInitializedFromHead=true,
                    isStreamingNew=true,
                    moduleType = ModuleType.F2ModuleType.F2,
                )

            }
        }
    }

    val TSR_REALTIME_MODEL_NAME_F0 = "TSR_Realtime_V2.0.0_96_96_Android_build20240823.bin"
    var tsrRealtimeModelPathF0 = ""//FO 预览超分模型
    fun copyTSRModel(modelName: String): String {
        //AI
        val assetsFilePath = modelName
        //  /sdcard/Android/data/<application package>/files/F2Upgrade/Xxx.xx
        val context = LibraryProvider.getAppContext()
        val appFilesDir = LESTool.getExternalFilesDirPath(context)
        val modelFilePath = "$appFilesDir${File.separator}F2Module${File.separator}$modelName"
        try {
            //val success = writeByMediaStoreCompat(context,assetsFilePath, modelFilePath)
            val success = BIOTool.writeAssets(context, assetsFilePath, modelFilePath)
            Log.i(TAG, "copyTSRModel: File success $success $assetsFilePath")
            Log.d(TAG, "copyTSRModel: File modelFilePath $modelFilePath")
        } catch (e: Exception) {
            Log.d(TAG, "copyTSRModel $assetsFilePath 文件不存在，忽略----- ", e)
        }
        return modelFilePath
    }

    private const val F2_FPGA_ID_01 = "0953560101" //测温 P20Max 测温6.9
    private const val F2_FPGA_ID_02 = "0953560102" //商用 E20 红色小镜头 商用6.9
    private const val F2_FPGA_ID_03 = "0953560103" //商用 E20Plus 红色大镜头 商用9.7
    private const val F2_FPGA_ID_04 = "0953560104" //测温 P20
    private const val F2_FPGA_ID_05 = "0953560105" //测温 P20R
    private const val F2_FPGA_ID_06 = "0953560106"  //商用 E20Plus

    private const val F2_FPGA_ID_0601 = "0953060001" //F2V2 兼容IOS  定焦
    private const val F2_FPGA_ID_0602 = "0953060002" //F2V2 兼容IOS  调焦

    private const val F0_VIEWER_00 = "0953080000"   //测温 F0
    private const val F23_VIEWER_00 = "0953510000"   //测温 P30
    private const val F23_SIGHT_00 = "0951710000"    //商用 P30


    private val F2_FPGA_ID_List_Viewer = mutableListOf(
        F2_FPGA_ID_01,
        F2_FPGA_ID_04,
        F2_FPGA_ID_05
    )
    private val F2_FPGA_ID_List_Sight = mutableListOf(
        F2_FPGA_ID_02,
        F2_FPGA_ID_03,
        F2_FPGA_ID_06
    )

    private val F23_FPGA_ID_List_Viewer = mutableListOf(F23_VIEWER_00)
    private val F23_FPGA_ID_List_Sight = mutableListOf(F23_SIGHT_00)

    private val F2V2_FPGA_ID_List_Viewer = mutableListOf(
        F2_FPGA_ID_0601,
        F2_FPGA_ID_0602
    )  //F2V2 兼容IOS
    private val F0_FPGA_ID_List_Viewer = mutableListOf(F0_VIEWER_00)


    fun dealParam(usbModuleInfo: UsbModuleInfo) {
        val usbModuleVersion =
            convertUsbModuleVersion(usbModuleInfo.firmwareVersion, usbModuleInfo.hardwareVersion)
                ?: return
        val buildDate=usbModuleVersion.buildDate.toIntOrNull()?:0
        if (F2_FPGA_ID_List_Sight.contains(usbModuleVersion.moduleId)) {
            Const.setF2Param(buildDate)
        } else if (F2_FPGA_ID_List_Viewer.contains(usbModuleVersion.moduleId)) {
            Const.setF2Param(buildDate)
        }else if (F23_FPGA_ID_List_Sight.contains(usbModuleVersion.moduleId)){
        } else if (F23_FPGA_ID_List_Viewer.contains(usbModuleVersion.moduleId)) {
            Const.setF23Param(buildDate)
        }else if (F2V2_FPGA_ID_List_Viewer.contains(usbModuleVersion.moduleId)){
            Const.setF2V2Param()
        }else if (F0_FPGA_ID_List_Viewer.contains(usbModuleVersion.moduleId)){
            Const.setF0Param()
        }
    }
}