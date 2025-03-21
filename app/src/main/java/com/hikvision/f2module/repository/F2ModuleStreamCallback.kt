package com.hik.viewercommon.data.device.api.callback

import com.hcusbsdk.Interface.FStreamCallBack
import com.hcusbsdk.jna.HCUSBSDKByJNA
import com.hik.modulelib.StreamCallback

/**
 * Created by zhufangquan on 2022/4/22.
 */
class F2ModuleStreamCallback(
    var fStreamCallBackJNA: HCUSBSDKByJNA.FStreamCallBack?,
    var fStreamCallBack: FStreamCallBack?
) : StreamCallback