package com.hikvision.f2module

data class UsbModuleVersionBean(
    //020003
    var firmwareVersion: String = "",
    //032101
    var fpgaVersion: String = "",
    //20220824
    var buildDate: String = "",
    //机芯ID 0953560101
    var moduleId: String = "",
)
