package com.hikvision.f2module.model

/**
 * Created by zhufangquan on 2022/5/7.
 */
sealed class UsbModuleType {
    object NONE : UsbModuleType()
    object F1 : UsbModuleType()
    object F2 : UsbModuleType()
}
