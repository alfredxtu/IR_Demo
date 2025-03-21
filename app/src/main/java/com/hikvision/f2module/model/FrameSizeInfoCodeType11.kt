package com.hikvision.f2module.model

import com.hikvision.f2module.Const.F23_MODULE_VIDEO_CODING_TYPE_11_SIZE
import com.hikvision.f2module.Const.F2_MODULE_VIDEO_CODING_TYPE_11_SIZE

class FrameSizeInfoCodeType11(
    private val width: Int,
    private val height: Int,
    private val frameLength: Int
) : FrameSizeInfo(width, height, frameLength) {

    override var isOfflineHeader: Boolean = true

    override fun getHeadSize(): Int {
        return 4640
    }

    override fun getYUVSize(): Int {
        return width*height*2
    }

    override fun getYuvStart(): Int {
        return getHeadSize()+getMeasureConfigSize()+getRawDataLength()+getRawAppendLength()
    }

    fun getMeasureConfigSize():Int{
        return 2072
    }

    override fun getRawDataStart(): Int {
        return getHeadSize()+getMeasureConfigSize()
    }
}