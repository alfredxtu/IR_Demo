package com.hikvision.f2module.model

import com.hikvision.f2module.Const.F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_CUT

class FrameSizeInfoCodeType8(
    private val width: Int,
    private val height: Int,
    private val frameLength: Int
) : FrameSizeInfo(width, height, frameLength) {
    override fun getHeadSize(): Int {
        return 4640
    }

    override fun getYUVSize(): Int {
        when(frameLength){
            F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_CUT->{
                return 98308
            }
            else->{
                return 103448
            }
        }

    }

    override fun getYuvStart(): Int {
        when(frameLength){
            F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_CUT->{
                return getHeadSize()
            }
            else->{
                return 4636+98308
            }
        }
    }


}