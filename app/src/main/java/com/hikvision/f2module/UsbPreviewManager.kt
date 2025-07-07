package com.hikvision.f2module

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import android.util.Log
import android.util.Size
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hcusbsdk.Interface.FStreamCallBack
import com.hcusbsdk.Interface.USB_FRAME_INFO
import com.hik.f1module.hcusbcamerasdk.jna.HCUSBCameraSDKBy
import com.hik.f1module.helper.ThermalInfoHelper
import com.hik.f2module.IFR_INFO
import com.hik.library.LibraryProvider
import com.hik.library.player.PicDataBean
import com.hik.library.tool.ByteArrayTool
import com.hik.library.tool.HexStringTool
import com.hik.library.tool.SPTool
import com.hik.thermalplayer.ThermalPlayer
import com.hik.tsr.TSRHelper
import com.hik.viewer.ui.colorful.ColorfulMoveBean
import com.hik.viewer.ui.colorful.ColorfulMoveView
import com.hik.viewer.ui.colorful.RGBHelper
import com.hikmicro.analyzer.sdk.Analyzer
import com.hikmicro.analyzer.sdk.bean.PaletteBean
import com.hikvision.f2module.Const.thermometryBasic4Temp
import com.hikvision.f2module.Const.thermometryRegionExperts4Temp
import com.hikvision.f2module.model.FrameSizeInfoFactory
import com.hikvision.f2module.utils.ArrayHelper
import com.hikvision.f2module.utils.BitmapTool.saveByteArray
import com.hikvision.f2module.utils.CsvToGrayImageConverter
import com.hikvision.f2module.utils.GYUVTool
import com.hikvision.f2module.utils.JStructUtil
import com.hikvision.f2module.utils.ModuleType
import com.hikvision.f2module.utils.ThermalPrivateInfoHelper
import com.hikvision.f2module.utils.saveBitmap
import com.hikvision.f2module.utils.writeBytesToCsv
import com.louisgeek.gyuv.GYUV
import java.io.File
import java.nio.ByteOrder
import java.util.Stack
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit


/**
 * @Author:   Wu Youliang
 * @Create:   2022/10/13  15:13
 * @Company:  Hangzhou HikVision CO.,LTD.
 */

class UsbPreviewManager(
    private val activity: FragmentActivity,
) {

    companion object {
        const val TAG = "UsbPreviewManager"
        private const val TSR_INIT_SUCCESS = 0x00000000
        private const val TSR_ERR_AFFINITY_POLICY = 0x86201172
    }

    private lateinit var firSize: Size

    private val defaultLifecycleObserver = object : DefaultLifecycleObserver {

        override fun onCreate(owner: LifecycleOwner) {
            super.onCreate(owner)
            Log.d(TAG, "onCreate: ")
        }

        override fun onResume(owner: LifecycleOwner) {
            super.onResume(owner)
            Log.d(TAG, "onResume: ")
        }

        override fun onPause(owner: LifecycleOwner) {
            super.onPause(owner)
            Log.d(TAG, "onPause: ")
        }

        override fun onDestroy(owner: LifecycleOwner) {
            super.onDestroy(owner)
            Analyzer.getInstance().release()
            stopTimer()
            Log.d(TAG, "onDestroy: ")
        }
    }

    private val surfaceHolderCallback = object : SurfaceHolder.Callback {

        override fun surfaceCreated(holder: SurfaceHolder) {
            Log.d(TAG, "surfaceCreated")
            //播放器开始播放
            thermalPlayer.start()
        }

        override fun surfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            Log.e(TAG, "surfaceChanged")
        }

        override fun surfaceDestroyed(holder: SurfaceHolder) {
            Log.d(TAG, "surfaceDestroyed")
            //播放器停止播放
            thermalPlayer.stop()
        }
    }

    //播放画面
    private lateinit var previewSurfaceView: SurfaceView

    //温度信息回调方法
    private lateinit var onTempCallback: (Float, Float, Float) -> Unit

    //打挡片回调方法
    private lateinit var onAdjustCallback: (Boolean) -> Unit

    //播放器
    lateinit var thermalPlayer: ThermalPlayer

    //上一帧数据是否在打挡片
    private var isAdjustOnLastFrame = false

    //打挡片的次数
    private var adjustCounter = 0

    var testR = 90
    var testM = 1
    private var ceWenData = byteArrayOf()
    fun getRawData(): ByteArray {
        return ceWenData
    }

    private var tsrRate=-1

    fun setSuperIR(){
        isSuperIR=!isSuperIR
    }

    fun stopPlay(){
        thermalPlayer.stop()
    }

    fun init(
        previewSurfaceView: SurfaceView,
        onTempCallback: (Float, Float, Float) -> Unit,
        onAdjustCallback: (Boolean) -> Unit
    ) {
        this.previewSurfaceView = previewSurfaceView
        this.onTempCallback = onTempCallback
        this.onAdjustCallback = onAdjustCallback

        //视频流的宽高

        //创建播放器实例
        thermalPlayer = ThermalPlayer(previewSurfaceView.context, previewSurfaceView.holder)
        firSize = Const.moduleConfig.modulePreviewSize
        Log.d(TAG, "firSize: $firSize")

        initTSR()
        thermalPlayer.start()

        //添加surfaceHolderCallback
        previewSurfaceView.holder.addCallback(surfaceHolderCallback)

        //添加生命周期观察这
        activity.lifecycle.addObserver(defaultLifecycleObserver)
        startTimer()

    }


    @Volatile
    private var tsrRateIsRelease = false

    private fun initTSR(){
        if (Const.moduleConfig.moduleType==ModuleType.F2ModuleType.F0){
            val modelFilePath = Const.tsrRealtimeModelPathF0
            Log.e(TAG, "initTSR: $modelFilePath")
            val width_in = 96
            val height_in = 96

            val threadNumMax = 2
            val affinityPolicy = 2 //0绑定大核 1绑定小核 2不指定
            //
            TSRHelper.tsrRelease()
            var result =
                TSRHelper.tsrInit(modelFilePath, width_in, height_in, threadNumMax, affinityPolicy)
            Log.e(TAG, "init: hiktsr tsrInit result=$result")
            if (result == TSR_ERR_AFFINITY_POLICY.toInt()) {
                Log.e(TAG, "init: hiktsr tsrInit 初始化错误")
                result = TSRHelper.tsrInit(modelFilePath, width_in, height_in, 1, affinityPolicy)
                Log.e(TAG, "init: hiktsr tsrInit 初始化错误后再次尝试 result=$result")
            }
            val aiSuperInitSuccess = result == TSR_INIT_SUCCESS
            Log.e(TAG, "init: hiktsr tsrInit aiSuperInitSuccess=$aiSuperInitSuccess ")
            if (aiSuperInitSuccess) {
                tsrRateIsRelease = false
            }
        }
    }



    private var syEnable=false

    @Volatile
    private var lastFrameInfoDataOff = ByteArray(0)
    private var lastFrameInfoData = ByteArray(0)

    private var scheduledExecutorService: ScheduledExecutorService? = null

    private fun startTimer() {
        stopTimer()
        //
        if (scheduledExecutorService == null) {
            scheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
        }
        scheduledExecutorService?.scheduleAtFixedRate({
            try {
                //off 优先
                if (lastFrameInfoDataOff.isNotEmpty()) {
                    val frameInfoDataOff = lastFrameInfoDataOff
                    dealF2FrameInfo(frameInfoDataOff)
                    //clear!!!
                    lastFrameInfoDataOff = ByteArray(0)
                    //
                    return@scheduleAtFixedRate
                }
                Log.e(TAG, "startTimer: scheduleAtFixedRate lastFrameInfoData=$lastFrameInfoData")
                if (lastFrameInfoData.isNotEmpty()) {
                    dealF2FrameInfo(lastFrameInfoData)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, 0, 20, TimeUnit.MILLISECONDS)
    }

    @Volatile
    private var isSaveTempMat=false

    private fun saveTempMat(byteArray: ByteArray){
        if (isSaveTempMat){
            isSaveTempMat=false
            Thread{
                if (Const.moduleConfig.isVideoCode8()){
                    val path="${LibraryProvider.getAppContext().externalCacheDir?.absolutePath}/temp.csv"
                    writeBytesToCsv(byteArray, Const.moduleConfig.modulePreviewSize.height, Const.moduleConfig.modulePreviewSize.width,path)
                    val bitmap=CsvToGrayImageConverter().convertCsvToBitmap(File(path))

                    bitmap?.let {
                        saveBitmap(it,"${LibraryProvider.getAppContext().externalCacheDir?.absolutePath}/temp.png")
                    }

                }
            }.start()
        }
    }

    fun saveTempMat(){
        isSaveTempMat=true
    }

    private fun dealF2FrameInfo(byteArray: ByteArray){
        var yuv: ByteArray
        var thermalHeader:ByteArray

        var paletteBean:PaletteBean=PaletteBean()
        var byteArrYuvAppendData:ByteArray= ByteArray(0)
        var byteArrRawData:ByteArray= ByteArray(0)

        FrameSizeInfoFactory().createFrameSizeInfo(Const.moduleConfig).also {
            Log.d(TAG, "invoke: getYuvStart ${it.getYuvStart()} getYuvEnd  ${it.getYuvEnd()}")
            yuv=byteArray.copyOfRange(it.getYuvStart(),it.getYuvEnd())
            thermalHeader=byteArray.copyOfRange(0,it.getHeadSize())
            Log.d(TAG, "invoke:getRawAppendStart ${it.getRawAppendStart()}  getRawAppendEnd ${it.getRawAppendEnd()}")
            if (Const.moduleConfig.isSupportPaletteColorModule()){
                byteArrYuvAppendData=byteArray.copyOfRange(it.getYuvAppendStart(),it.getYuvAppendEnd())
                Log.d(TAG, "invoke:getRawDataStart ${it.getRawDataStart()}  getRawDataEnd ${it.getRawDataEnd()}")
                byteArrRawData=byteArray.copyOfRange(it.getRawDataStart(),it.getRawDataEnd())
            }else{
                byteArrRawData=byteArray.copyOfRange(it.getRawDataStart(),it.getRawDataEnd())
            }

            saveTempMat(byteArrRawData)

            if (Const.moduleConfig.isVideoCode8()){
                val tempYuvInfo = IFR_INFO.USB_THERMAL_STREAM_TEMP_YUV()
                JStructUtil.bufferToBean(tempYuvInfo, thermalHeader)
                tempYuvInfo.ifrRealtimeTmOutcomeUploadInfo.apply {
                    paletteBean = buildPaletteBean(byteArrYuvAppendData, fMaxTmp, fMinTmp)
                    onTempCallback.invoke(fMinTmp, fAvrTmp, fMaxTmp)
                }

                val privateInfo = ThermalPrivateInfoHelper.getPrivateInfo(
                    tempYuvInfo.ifrRealtimeTmOutcomeUploadInfo,
                    thermometryBasic4Temp.enableCenterTem,
                    thermometryBasic4Temp.enableHighTem,
                    thermometryBasic4Temp.enableLowTem,
                    thermometryRegionExperts4Temp,
                    true,
                    0,
                    "80",
                    "80",
                    0,
                    0,
                    Const.moduleConfig.moduleType,
                    testR
                )

                thermalHeader =JStructUtil.beanToBuffer(privateInfo)?:ByteArray(0)

                updateFrameData(testR,testM==0,yuv,thermalHeader, paletteBean,byteArrRawData)
                return
            }
            val privateInfo:HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO
            if (it.isOfflineHeader){
                val tempYuvInfo = IFR_INFO.USB_THERMAL_STREAM_TEMP_YUV_OFFLINE_LITE()
                JStructUtil.bufferToBean(tempYuvInfo, thermalHeader)
                tempYuvInfo.ifrRealtimeTmOutcomeUploadInfo.apply {
                    Log.d(TAG, "invoke:fAvrTmp $fAvrTmp,fMaxTmp $fMaxTmp fMinTmp $fMinTmp")
                    onTempCallback.invoke(fMinTmp, fAvrTmp, fMaxTmp)
                    paletteBean=buildPaletteBean(byteArrYuvAppendData,fMaxTmp, fMinTmp)
                }
            }else{
                privateInfo = HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO()
                JStructUtil.bufferToBean(privateInfo, thermalHeader)
                privateInfo.temp_Info.GlobalInfo.apply {
                    Log.d(TAG, "invoke:fAvrTmp $avrTmp,fMaxTmp $maxTmp fMinTmp $minTmp ")
                    Log.d(TAG, "dealF2FrameInfo:byteArrYuvAppendData  ${byteArrYuvAppendData.size}")
                    onTempCallback.invoke(minTmp, avrTmp, maxTmp)
                    paletteBean=buildPaletteBean(byteArrYuvAppendData,maxTmp, minTmp)
                }

                val thermalPrivateInfo = ThermalPrivateInfoHelper.getThermalPrivateInfo(
                    privateInfo,
                    true,
                    2,
                    "12",
                    "11",
                    1,
                    testR
                )

                thermalHeader =JStructUtil.beanToBuffer(thermalPrivateInfo)?:ByteArray(0)
            }
        }

        Log.e(TAG, "yuvYUY2ToNV12: testR=$testR  $testM")


        updateFrameData(testR,testM==0,yuv,thermalHeader,paletteBean,byteArrRawData)
    }




    private fun stopTimer() {
        scheduledExecutorService?.shutdownNow()
        scheduledExecutorService = null
    }

    //热成像视频数据流回调函数
    var fStreamCallBack = object : FStreamCallBack {

        private var frameCounter = 0

        override fun invoke(p0: Int, pFrameInfo: USB_FRAME_INFO?) {
            if (pFrameInfo == null) return
            Log.d(TAG, "第${++frameCounter}帧数据回调")

            //数据拷贝
            val byteArray = pFrameInfo.pBuf.copyOf(pFrameInfo.dwBufSize)
            Log.e(TAG, "invoke: size ${byteArray.size}")
            if (byteArray.size != Const.moduleConfig.f2ModuleVideoCodingTypeSize) {
                //直接返回，错误的内容可能导致触发自动校准
                Log.d(TAG, "invoke: 长度不对 ${byteArray.size}")
                return
            }
            lastFrameInfoData=byteArray

        }
    }

    private fun processRawData(byteArrRawData:ByteArray):ByteArray{
        if (byteArrRawData.isEmpty()){
            return ByteArray(0)
        }
        //byteArrRawData->shortArr
        val shortArr = ShortArray(byteArrRawData.size / 2) //384*288*2=221184
        for (i in 0..shortArr.size) { //110592
            val from = 2 * i   //0  2  4  221182 221184
            val to = from + 2  //2  4  6  221184 221186
            if (to <= byteArrRawData.size) {
                val twoByteArr = byteArrRawData.copyOfRange(from, to)
                shortArr[i] = ByteArrayTool.bytesToShort(twoByteArr)
            }
        }
        val rowSize = firSize.width //192   288
        val colSize = firSize.height //256   384
        //shortArr->array2D
        val array2D = Array(rowSize) { ShortArray(colSize) }
        for (row in array2D.indices) {
            val colData = array2D[row]
            for (col in colData.indices) {
                val index = row * colData.size + col
                //System.out.print("($row，$col)=${index} ")
                array2D[row][col] = shortArr[index]
            }
        }
        //array2D->array2DHoz
        val array2DHoz = ArrayHelper.getArray2DHoz(array2D)
        //array2DHoz->shortArrHoz
        val shortArrHoz = ShortArray(byteArrRawData.size / 2)
        for (row in array2DHoz.indices) {
            val colData = array2DHoz[row]
            for (col in colData.indices) {
                val index = row * colData.size + col
                shortArrHoz[index] = array2DHoz[row][col]
            }
        }
        //shortArrHoz->byteArrRawDataHoz
        val byteArrRawDataHoz = ByteArray(byteArrRawData.size)
        for (i in 0..shortArrHoz.size) { //110592
            val from = 2 * i   //0  2  4  221182 221184
            val to = from + 2  //2  4  6  221184 221186
            if (to <= byteArrRawData.size) {
                val twoByteArr = ByteArrayTool.shortToBytes(shortArrHoz[i])
                twoByteArr?.copyInto(byteArrRawDataHoz, from)
            }
        }
        return byteArrRawDataHoz
    }


    var isSuperIR=false

    private fun paletteColor(nv12:ByteArray,paletteBean: PaletteBean,byteArrRawData: ByteArray):ByteArray{
        val tsr_rate = if (isSuperIR&&Const.moduleConfig.moduleType==ModuleType.F2ModuleType.F0) 2 else 1
        if (tsr_rate!=tsrRate){
            Analyzer.getInstance().initMicroPalette(firSize.width, firSize.height, tsr_rate, syEnable)
            tsrRate=tsr_rate
        }
        if (isSuperIR&&Const.moduleConfig.moduleType==ModuleType.F2ModuleType.F0){
            var width_in = 96
            var height_in = 96
            val width_out = width_in * tsr_rate
            val height_out = height_in * tsr_rate
            val yDataSize = width_in * height_in

            val yData = nv12.copyOfRange(0, yDataSize)
            val yDataOut = ByteArray(width_out * height_out)
            if (!tsrRateIsRelease) {
                var cftime = System.currentTimeMillis()
                //tsrProcess 里会取y分量
                TSRHelper.tsrProcess(nv12, width_in, height_in, yDataOut)
                var cfDiff = System.currentTimeMillis() - cftime
                Log.e(TAG, "invoke: 超分耗时：$cfDiff")
            }
            val nv16 = ByteArray(width_out * height_out * 2)
            Analyzer.getInstance().processMicroPaletteY(
                yData,//yData
                yDataOut,//yDataScaled
                tsr_rate,
                byteArrRawData,
                width_in,
                height_in,
                paletteBean,
                nv16,
                syEnable
            )
            firSize = Size(width_out, height_out)

            val newNv12 = ByteArray(firSize.width * firSize.height * 3 / 2)
            GYUV.gyuvNV16ToNV12(nv16, firSize.width, firSize.height, newNv12)

            return newNv12
        }


        Log.d(TAG, "paletteColor:width ${firSize.width}  height ${firSize.height}")
        val nv16 = ByteArray(firSize.width * firSize.height * 2)
        Analyzer.getInstance().processMicroPalette(
            nv12,//yuvData
            nv12,//yuvDataScaled
            tsr_rate,
            processRawData(byteArrRawData),
            firSize.width,
            firSize.height,
            paletteBean,
            nv16,
            syEnable
        )

        val newNv12 = ByteArray(firSize.width * firSize.height * 3 / 2)
        GYUV.gyuvNV16ToNV12(nv16, firSize.width, firSize.height, newNv12)
        return newNv12
    }

    private fun updateFrameData(degree:Int, isMirror:Boolean, yuv:ByteArray, thermalHeader:ByteArray,paletteBean: PaletteBean,byteArrRawData: ByteArray){
        firSize = Const.moduleConfig.modulePreviewSize
        val nv12:ByteArray
        val yuvSize:Size
        if (Const.moduleConfig.f2ModuleVideoCodingType==11){
            nv12=GYUVTool.yuvYUY2ToNV12(yuv,Const.moduleConfig.modulePreviewSize)
            yuvSize=firSize
        }else{
            yuvSize=Size(firSize.height,firSize.width)
            nv12=yuv
        }


        if (isSuperIR&&Const.moduleConfig.moduleType==ModuleType.F2ModuleType.F0){

            val paletteYUV=paletteColor(nv12,paletteBean,byteArrRawData)
            val nv12Rotate=rotateYuv(paletteYUV,firSize,degree,isMirror)

            val infoDataSize = if (Const.moduleConfig.moduleType==ModuleType.F2ModuleType.F0) 27640 else 0
            val frameDataNew = ThermalInfoHelper.getThermalDataInfo(
                thermalHeader,
                nv12Rotate,
                firSize,
                infoDataSize
            )

            saveByteArray(nv12Rotate, "${LibraryProvider.getAppContext().externalCacheDir?.absolutePath}/nv12222.yuv")
            if (frameDataNew != null) {
                thermalPlayer.updateFrameData(frameDataNew)
            }
            return
        }


        val yuvRotateSize = getRotateSize(degree,yuvSize)

        val nv12Rotate=rotateYuv(nv12,yuvSize,degree,isMirror)

        var newYUV:ByteArray=nv12Rotate

        var newSize:Size=yuvRotateSize

        if (Const.moduleConfig.isSupportPaletteColorModule()){
            if (degree==180||degree==0){
                val nv12Scaled=GYUVTool.yuvNV12Rotate(nv12Rotate, yuvSize, firSize, 90)

                newYUV=paletteColor(nv12Scaled,paletteBean,byteArrRawData)
                newYUV=GYUVTool.yuvNV12Rotate(newYUV, firSize, yuvSize, 270)
                newSize=yuvSize
            }else{

                newYUV=paletteColor(nv12Rotate,paletteBean,byteArrRawData)
                newSize=yuvRotateSize
            }
        }



        val infoDataSize = if (Const.moduleConfig.moduleType==ModuleType.F2ModuleType.F0) 27640 else 0
        val frameDataNew = ThermalInfoHelper.getThermalDataInfo(
            thermalHeader,
            newYUV,
            newSize,
            infoDataSize
        )

        saveByteArray(newYUV, "${LibraryProvider.getAppContext().externalCacheDir?.absolutePath}/nv12111.yuv")
        if (frameDataNew != null) {
            thermalPlayer.updateFrameData(frameDataNew)
        }

    }



    private fun rotateYuv(nv12:ByteArray,yuvSize: Size,degree: Int,isMirror:Boolean):ByteArray {
        //YUY2 -> I420
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420,)
        val tempByteArray:ByteArray
        if (isMirror){
            tempByteArray = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
            GYUV.gyuvI420Mirror(i420, yuvSize.width, yuvSize.height, tempByteArray)
        }else{
            tempByteArray=i420
        }
        //I420 -> NV12
        val yuvRotateSize = getRotateSize(degree,yuvSize)
        val i420Rotate = ByteArray(yuvRotateSize.width * yuvRotateSize.height * 3 / 2)
        GYUV.gyuvI420Rotate(
            tempByteArray,
            yuvSize.width,
            yuvSize.height,
            i420Rotate,
            degree
        )
        Log.e(TAG, "updateFrameData: degree $degree", )

        Log.e(TAG, "updateFrameData:firSize width ${firSize.width}  height ${firSize.height}")
        Log.e(TAG, "updateFrameData:yuvSize width ${yuvSize.width}  height ${yuvSize.height}")

        //I420 -> NV12
        val nv12Rotate = ByteArray(yuvRotateSize.width * yuvRotateSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(
            i420Rotate,
            yuvRotateSize.width,
            yuvRotateSize.height,
            nv12Rotate
        )
        return nv12Rotate
    }


    private fun getRotateSize(degree: Int,yuvSize: Size):Size{
        return when(degree){
            90,270->Size(yuvSize.height,yuvSize.width)
            else->yuvSize
        }
    }

    //YUV数据缩放
    fun yuvNV12Scale(nv12: ByteArray, yuvSize: Size, yuvScaledSize: Size): ByteArray {
        //nv12 -> i420
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvNV12ToI420(nv12, yuvSize.width, yuvSize.height, i420)
        //i420Scale
        val i420Scale = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420Scale(
            i420,
            yuvSize.width,
            yuvSize.height,
            i420Scale,
            yuvScaledSize.width,
            yuvScaledSize.height,
            3
        )
        //i420 -> nv12
        val nv12Scaled = ByteArray(yuvScaledSize.width * yuvScaledSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(i420Scale, yuvScaledSize.width, yuvScaledSize.height, nv12Scaled)
        return nv12Scaled
    }


    fun yuvYUY2ToNV12Old(yuy2: ByteArray, yuvSize: Size): ByteArray {
        val i420 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvYUY2ToI420(yuy2, yuvSize.width, yuvSize.height, i420, 0)
        val nv12 = ByteArray(yuvSize.width * yuvSize.height * 3 / 2)
        GYUV.gyuvI420ToNV12(i420, yuvSize.width, yuvSize.height, nv12)
        return nv12
    }

    fun takePhoto(): PicDataBean {
        //size 指的是大小
        if (testR == 90) {
            return thermalPlayer.takePhoto(Size(960, 720))
        } else if (testR == 180) {
            return thermalPlayer.takePhoto(Size(720, 960))
        }
        return thermalPlayer.takePhoto(Size(720, 960))
    }

    fun stopRecord(): Boolean {
        return thermalPlayer.stopRecord()
    }

    private var pseudoColor = 1
    private var ispMode = 2 //agc工作模式 1-线性（凸显高温） 2-直方图（均匀细节）
    private var agcModeX = 1 //1 2 3 4
    private var upper = 0F //45.30F
    private var lower = 0F //35.5F

    fun setPseudoColor(pseudoColor: Int) {
        this.pseudoColor = pseudoColor
    }

    fun setIspMode(ispMode: Int) {
        this.ispMode = ispMode
    }

    fun setAgcModeAndWideTemp(agcModeX: Int, upper: Float, lower: Float) {
        this.agcModeX = agcModeX
        this.upper = upper
        this.lower = lower
    }


    fun buildPaletteBean(
        byteArrYuvAppendData: ByteArray,
        maxTmp: Float,
        minTmp: Float
    ): PaletteBean {

        val customPseudoColorEnable = false
        //
        val paletteBean = PaletteBean()

        if (Const.moduleConfig.isVideoCode8()){
            paletteBean.paletteMode = 1 //1标准伪彩 2自定义伪彩
            paletteBean.pseudoColor = pseudoColor
            paletteBean.maxTmp = maxTmp
            paletteBean.minTmp = minTmp
            paletteBean.ispMode = ispMode
            paletteBean.agcMode = agcModeX
            paletteBean.wideTempUpThreshold = upper
            paletteBean.wideTempDownThreshold = lower
            return paletteBean
        }
        if (byteArrYuvAppendData.isEmpty()){
            Log.d(TAG, "buildPaletteBean: isEmpty")
            return paletteBean
        }
        if (customPseudoColorEnable) {
            paletteBean.paletteMode = 2//1标准伪彩 2自定义伪彩
            //
            val testJson_movLists = SPTool.getString("testJson_movLists")
            val movList: Stack<ColorfulMoveBean> = Stack()
            if (testJson_movLists.isEmpty()) {
//                        movList.add(MovBean(0F, RectF(), Color.RED, true, false))
//                        movList.add(MovBean(0.50F, RectF(), Color.GREEN, false, true))
//                        movList.add(MovBean(0.77F, RectF(), Color.BLUE, false, true))
//                        movList.add(MovBean(1F, RectF(), Color.YELLOW, false, false))
                //默认 14-铁红2
                //            val ironbow2ColorMin = Color.rgb(16, 16, 16)
//            val ironbow2ColorMax = Color.rgb(234, 235, 229)
                val ironbow2ColorMin = Color.rgb(255, 10, 10)
                val ironbow2ColorMax = ColorUtils.HSLToColor(floatArrayOf(215F, 1.0F, 0.6F))
                movList.add(ColorfulMoveBean(0F, RectF(), ironbow2ColorMin, true, false))
                movList.add(ColorfulMoveBean(1F, RectF(), ironbow2ColorMax, false, false))
            } else {
                val movLists: Stack<ColorfulMoveBean> =
                    Gson().fromJson(
                        testJson_movLists,
                        object : TypeToken<Stack<ColorfulMoveBean>>() {}.type
                    )
                movList.addAll(movLists)
            }
            val pair = dealData(movList)
//                val bmpRgbPoint = pair.first
            val customPseudoColorHexArr = pair.second
//                customPseudoColorHexArr?.forEach {
//                    Log.e(TAG, "customPseudoColorArr: Col=$it" )
//                }
            paletteBean.customPseudoColorHexArr = customPseudoColorHexArr
            paletteBean.customPseudoColorHexArrSize = customPseudoColorHexArr?.size ?: 0
        } else {
            paletteBean.paletteMode = 1 //1标准伪彩 2自定义伪彩
            paletteBean.pseudoColor = pseudoColor
        }
        val ffffIndex = 0 //第1、2个像素
        val ffffBytes = byteArrYuvAppendData.copyOfRange(ffffIndex, ffffIndex + 2)
        val eeeeIndex = 2
        val eeeeBytes = byteArrYuvAppendData.copyOfRange(eeeeIndex, eeeeIndex + 2)
        val ffff01 = ByteArrayTool.bytesToShort(ffffBytes).toInt()
        val eeee01 = ByteArrayTool.bytesToShort(eeeeBytes).toInt()
        Log.v(TAG, "invoke=-=-=------------:00 ffff01=$ffff01 eeee01=$eeee01")
        Log.v(
            TAG,
            "invoke=-=-=------------:00 ffff01=${HexStringTool.bytesToHexString(ffffBytes)} ffff01=${
                HexStringTool.intToHexString(ffff01)
            }"
        )
        Log.v(
            TAG,
            "invoke=-=-=------------:00 eeee01=${HexStringTool.bytesToHexString(eeeeBytes)} eeee01=${
                HexStringTool.intToHexString(eeee01)
            }"
        )
        //YUV附加行第一行 数据索引从0开始
        //
        val colorAlarmMaxIndex = 22 //第11个数据索引
        val colorAlarmMaxBytes =
            byteArrYuvAppendData.copyOfRange(colorAlarmMaxIndex, colorAlarmMaxIndex + 2)
        val colorAlarmMinIndex = 24 //第12个数据索引
        val colorAlarmMinBytes =
            byteArrYuvAppendData.copyOfRange(colorAlarmMinIndex, colorAlarmMinIndex + 2)
        val agcGrayMaxIndex = 26 //第13个数据索引
        val agcGrayMaxBytes =
            byteArrYuvAppendData.copyOfRange(agcGrayMaxIndex, agcGrayMaxIndex + 2)
        val agcGrayMinIndex = 28 //第14个数据索引
        val agcGrayMinBytes =
            byteArrYuvAppendData.copyOfRange(agcGrayMinIndex, agcGrayMinIndex + 2)
        val rawGrayMaxIndex = 30 //第15个数据索引
        val rawGrayMaxBytes =
            byteArrYuvAppendData.copyOfRange(rawGrayMaxIndex, rawGrayMaxIndex + 2)
        val rawGrayMinIndex = 32 //第16个数据索引
        val rawGrayMinBytes =
            byteArrYuvAppendData.copyOfRange(rawGrayMinIndex, rawGrayMinIndex + 2)
        val colorAlarm14bitMaxIndex = 34 //第17个数据索引
        val colorAlarm14bitMaxBytes =
            byteArrYuvAppendData.copyOfRange(
                colorAlarm14bitMaxIndex,
                colorAlarm14bitMaxIndex + 2
            )
        val colorAlarm14bitMinIndex = 36 //第18个数据索引
        val colorAlarm14bitMinBytes =
            byteArrYuvAppendData.copyOfRange(
                colorAlarm14bitMinIndex,
                colorAlarm14bitMinIndex + 2
            )

        paletteBean.maxTmp = maxTmp
        paletteBean.minTmp = minTmp
        paletteBean.ispMode = ispMode
        paletteBean.agcMode = agcModeX
        paletteBean.wideTempUpThreshold = upper
        paletteBean.wideTempDownThreshold = lower
        //小端
        paletteBean.rawGrayMax =
            ByteArrayTool.bytesToShort(rawGrayMaxBytes, ByteOrder.LITTLE_ENDIAN).toInt()
        paletteBean.rawGrayMin =
            ByteArrayTool.bytesToShort(rawGrayMinBytes, ByteOrder.LITTLE_ENDIAN).toInt()
        paletteBean.agcGrayMax =
            ByteArrayTool.bytesToShort(agcGrayMaxBytes, ByteOrder.LITTLE_ENDIAN).toInt()
        paletteBean.agcGrayMin =
            ByteArrayTool.bytesToShort(agcGrayMinBytes, ByteOrder.LITTLE_ENDIAN).toInt()
        paletteBean.colorAlarmMax =
            ByteArrayTool.bytesToShort(colorAlarmMaxBytes, ByteOrder.LITTLE_ENDIAN).toInt()
        paletteBean.colorAlarmMin =
            ByteArrayTool.bytesToShort(colorAlarmMinBytes, ByteOrder.LITTLE_ENDIAN).toInt()
        paletteBean.colorAlarm14bitMax =
            ByteArrayTool.bytesToShort(colorAlarm14bitMaxBytes, ByteOrder.LITTLE_ENDIAN)
                .toInt()
        paletteBean.colorAlarm14bitMin =
            ByteArrayTool.bytesToShort(colorAlarm14bitMinBytes, ByteOrder.LITTLE_ENDIAN)
                .toInt()
//                paletteBean.rawGrayMax = 5818
//                paletteBean.rawGrayMin = 4825
//                paletteBean.agcGrayMax = 252
//                paletteBean.agcGrayMin = 40
//                paletteBean.colorAlarmMax = 5555
//                paletteBean.colorAlarmMin = 5074
//                paletteBean.colorAlarm14bitMax = ss
//                paletteBean.colorAlarm14bitMin = ss

        Log.d(TAG, "buildPaletteBean: $paletteBean")
        return paletteBean
    }

    private fun dealData(movList: Stack<ColorfulMoveBean>): Pair<Bitmap?, Array<String>?> {
        movList.sortBy { it.ratio } //重新按比例排序 !!!!
        //    val pointNumArr = arrayOf(150, 106) //二段
        var count = 0
        val pointNumArr: Array<Int> = Array(movList.size - 1) { 0 }
        for (i in pointNumArr.indices) {
            val disP = movList[i + 1].ratio - movList[i].ratio
            val disZ = (disP * ColorfulMoveView.COLOR_MAX_INT).toInt()
            pointNumArr[i] = disZ
            //
            count += disZ
        }
        if (count != ColorfulMoveView.COLOR_MAX_INT) {
            //修正
            val lastPointNum = pointNumArr[pointNumArr.size - 1]
            pointNumArr[pointNumArr.size - 1] =
                lastPointNum - (count - ColorfulMoveView.COLOR_MAX_INT)
        }
        //
//    val rgb1 = Color.rgb(0, 0, 100)
//    val rgb2 = Color.rgb(230, 255, 8)
//    val rgb3 = Color.rgb(0, 255, 255)
//    val rgbArr = arrayOf(rgb1, rgb2, rgb3) //二段
        val rgbArr: Array<Int> = Array(movList.size) { 0 }
        movList.forEachIndexed { index, movBean ->
            rgbArr[index] = movBean.colorData
        }
        val pair = RGBHelper.getBmpFromRgbPoint(pointNumArr, rgbArr, 50)
        return pair
    }


    fun startRecord(filePath: String): ByteArray? {
        //size 指的是大小
        val success = thermalPlayer.startRecord(filePath, Size(720, 960), 1)
        if (success) {
            //缩略图
            return takePhoto().picData
        }
        return null
    }


    private fun getHeaderTemp(){

    }
}