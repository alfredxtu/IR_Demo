package com.hikvision.f2module.model

import android.util.Log
import androidx.annotation.Keep

@Keep
abstract class FrameSizeInfo(
    private val width:Int,
    private val height:Int,
    private val frameLength:Int
){
    companion object{
        const val TAG = "FrameSizeInfo"

        private const val TYPE_12=12
        private const val TYPE_11=11
        private const val TYPE_8=8


        const val headSizeType12Off=7368
        const val headSizeType12=27592
        const val headSizeType11=4640
        const val headSizeType8=4636


        //码流8
        private const val F2_MODULE_VIDEO_CODING_TYPE_8_SIZE = 201248
        private const val F23_MODULE_VIDEO_CODING_TYPE_8_SIZE = 447008

        //截断的码流8
        private const val F2_MODULE_VIDEO_CODING_TYPE_8_SIZE_CUT = 102944


        //F2 码流12
        private const val F2_MODULE_VIDEO_CODING_TYPE_12_SIZE = 101320
        const val F2_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF = 183496


        //F2 V2 码流12
        private const val F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE = 203720
        private const val F2_V2_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF = 183496

        //F23 码流12
        private const val F23_MODULE_VIDEO_CODING_TYPE_12_SIZE = 193480
        const val F23_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF = 400584

        //F0 码流12
        private const val F0_MODULE_VIDEO_CODING_TYPE_12_SIZE_OFF = 41160

    }

    private fun getMax():Int{
        return if (width>height){
            width
        }else{
            height
        }
    }

    //是否是抓图流，码流12的抓图流的头和预览流头不一样
    open var isOfflineHeader=false



    abstract fun getHeadSize():Int

    abstract fun getYuvStart():Int

    fun getYuvEnd():Int{
        return getYuvStart()+getYUVSize()
    }

    abstract fun getYUVSize():Int


    fun getRawDataLength():Int{
        return width*height*2
    }

    open fun getRawDataStart():Int{
        return getHeadSize()
    }

    fun getRawDataEnd():Int{
        return getRawDataStart()+getRawDataLength()
    }


    fun getRawAppendLength():Int{
        return getMax()*2*4
    }

    fun getRawAppendStart():Int{
        return getRawDataEnd()
    }

    fun getRawAppendEnd():Int{
        return getRawAppendStart()+getRawAppendLength()
    }



    fun getYuvAppendStart():Int{
        return getYuvEnd()
    }

    fun getYuvAppendSize():Int{
        return getMax()*2*4
    }

    fun getYuvAppendEnd():Int{
        if (getYuvAppendStart()+getYuvAppendSize()>frameLength){
            return frameLength
        }
        return getYuvAppendStart()+getYuvAppendSize()
    }


}
