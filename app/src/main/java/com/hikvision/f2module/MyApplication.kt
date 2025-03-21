package com.hikvision.f2module

import android.app.Application
import android.util.Log
import com.hik.library.LibraryProvider
import com.hik.modulelib.helper.UsbDeviceHelper

class MyApplication :Application(){
    companion object{
        private const val TAG = "MyApplication"
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: ")
        LibraryProvider.init(this)
        UsbDeviceHelper.usbDeviceVendorIds =
            arrayOf(UsbDeviceHelper.USB_DEVICE_VID, 8367)
        UsbDeviceHelper.usbDeviceProductIds =
            arrayOf(UsbDeviceHelper.USB_DEVICE_PID_F1, UsbDeviceHelper.USB_DEVICE_PID_F2, 257)



    }
}