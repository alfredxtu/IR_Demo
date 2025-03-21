package com.hikvision.f2module.model

/**
 * Created by zhufangquan on 2022/9/2.
 */
object UsbModuleConst {
    const val WC_GN = 9999
    const val WC_HRTX = 9888
    const val WC_CUSTOM = 9777

    const val IMAGE_ENHANCEMENT_ = "IMAGE_ENHANCEMENT_"
    const val THERMOMETRY_BASIC_ = "THERMOMETRY_BASIC_"
    const val TEMP_CTRL_INFO_ = "TEMP_CTRL_INFO_"
    const val IMAGE_BRIGHT_NESS_ = "IMAGE_BRIGHT_NESS_"
    const val IMAGE_CONTRAST_ = "IMAGE_CONTRAST_"
    const val IMAGE_VIDEO_ADJUST_ = "IMAGE_VIDEO_ADJUST_"
    const val THERMOMETRY_REGION_EXPERT_LIST_ = "THERMOMETRY_REGION_EXPERT_LIST_"

    const val TEMP_COMPENSATE_ = "TEMP_COMPENSATE_"

    /*   val serialNo = ShareDataManager.usbModuleInfo.serialNumber
       val tempCtrlInfoJson = Gson().toJson(tempCtrlInfo)
       SPTool.putString(F1_TEMP_CTRL_INFO_ + serialNo, tempCtrlInfoJson)*/
}