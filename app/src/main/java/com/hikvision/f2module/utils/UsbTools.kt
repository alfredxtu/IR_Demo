package com.hikvision.f2module.utils

import android.util.Log
import com.hikvision.f2module.UsbModuleVersionBean
import com.hikvision.f2module.ui.MainActivity
import com.hikvision.f2module.ui.MainActivity.Companion

object UsbTools {

    fun convertUsbModuleVersion(
        firmwareVersionDesc: String,
        fpgaVersionDesc: String
    ): UsbModuleVersionBean? {
        //APP_020003_20220824
        val firmwareVersionDescList = firmwareVersionDesc.split("_")
        if (firmwareVersionDescList.size < 3) {
            Log.e(MainActivity.TAG, "convertUsbModuleVersion: firmwareVersionDesc 版本号格式有误")
            return null
        }
        //APP
        val firmwarePrefix = firmwareVersionDescList[0]
        //020003
        val firmwareVersion = firmwareVersionDescList[1]
        //20220824
        val buildDate = firmwareVersionDescList[2]
        //
        //FPGA_032101_0953560101
        val fpgaVersionDescList = fpgaVersionDesc.split("_")
        if (fpgaVersionDescList.size < 3) {
            Log.e(MainActivity.TAG, "convertUsbModuleVersion: fpgaVersionDesc 版本号格式有误")
            return null
        }
        //FPGA
        val fpgaPrefix = fpgaVersionDescList[0]
        //032101
        val fpgaVersion = fpgaVersionDescList[1]
        //0953560101
        val moduleId = fpgaVersionDescList[2]
        //
        val usbModuleVersion = UsbModuleVersionBean()
        usbModuleVersion.firmwareVersion = firmwareVersion
        usbModuleVersion.fpgaVersion = fpgaVersion
        usbModuleVersion.buildDate = buildDate
        usbModuleVersion.moduleId = moduleId
        return usbModuleVersion
    }
}