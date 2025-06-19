package com.hikvision.f2module

import android.util.Size
import com.hikvision.f2module.utils.ModuleType

data class ModuleConfig(
    val modulePreviewSize:Size= Size(192,256),
    val modulePreviewSDKSize:Size= Size(192,344),
    val modulePreviewRawdataSize:Size= Size(256,192),



    val f2ModuleFrameRate:Int = 25,
    val f2ModuleVideoCodingType:Int = 8,
    val f2ModuleVideoCodingTypeSize:Int = 102944,

    //是否是F2新固件
    val f2ModuleIsNewFirmware:Boolean = false,
    //是否是 F2/F23 完善后的固件
    val moduleIsImproveFirmware:Boolean=false,
    //标志位是否从测温头获取
    val moduleStatusInitializedFromHead:Boolean=false,
    //是否是新码流
    val isStreamingNew:Boolean=false,
    val moduleType:ModuleType=ModuleType.F2ModuleType.F2V2
){
    fun isSupportPaletteColorModule():Boolean{
        return moduleType==ModuleType.F2ModuleType.F0||moduleType==ModuleType.F2ModuleType.F2V2
    }

    fun isF2V2(): Boolean{
        return moduleType==ModuleType.F2ModuleType.F2V2
    }

    fun isVideoCode8(): Boolean{
        return f2ModuleVideoCodingType==8
    }

    fun isVideoCode12(): Boolean{
        return f2ModuleVideoCodingType==12
    }
}
