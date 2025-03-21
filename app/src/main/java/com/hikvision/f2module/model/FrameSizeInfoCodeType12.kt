package com.hikvision.f2module.model

import android.util.Log
import com.hikvision.f2module.Const.F0_MODULE_VIDEO_CODING_TYPE_12_SIZE
import com.hikvision.f2module.Const.F0_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF
import com.hikvision.f2module.Const.F23_MODULE_VIDEO_CODING_TYPE_12_SIZE
import com.hikvision.f2module.Const.F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE
import com.hikvision.f2module.Const.F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF

class FrameSizeInfoCodeType12(
    private val width: Int,
    private val height: Int,
    private val frameLength: Int
) : FrameSizeInfo(width, height, frameLength) {
    override fun getHeadSize(): Int {
        when(frameLength){
            F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE, F23_MODULE_VIDEO_CODING_TYPE_12_SIZE , F0_MODULE_VIDEO_CODING_TYPE_12_SIZE->{
                isOfflineHeader=false
                return 27592
            }
            F2_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF, F23_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF, F0_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF, F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF ->{
                isOfflineHeader=true
                return 7368
            }
        }

        return 27592
    }

    override fun getYuvStart(): Int {
        Log.d(TAG, "getYuvStart: frameLength $frameLength")
        when(frameLength){
            400584,183496,203720,61384,41160->{
                return getRawAppendEnd()
            }
            else->{
                return getHeadSize()
            }
        }
    }

    override fun getYUVSize(): Int {
        return (width*height*1.5).toInt()
    }



}