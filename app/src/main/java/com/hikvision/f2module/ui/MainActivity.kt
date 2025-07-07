package com.hikvision.f2module.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Point
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.hardware.usb.UsbManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.util.Size
import android.view.MotionEvent
import android.view.SurfaceView
import android.view.TextureView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.graphics.toPoint
import androidx.core.view.isVisible
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModelProvider
import com.hik.f2module.F2UsbModuleHelper
import com.hik.library.LibraryProvider
import com.hik.library.tool.LESTool
import com.hik.library.tool.SPTool
import com.hik.library.tool.ScreenTool
import com.hik.library.tool.ToastTool
import com.hik.modulelib.UsbModuleCallback
import com.hik.modulelib.bean.ImageEnhancementBean
import com.hik.modulelib.bean.ImageEnhancementExBean
import com.hik.modulelib.bean.ImageVideoAdjustBean
import com.hik.modulelib.bean.ThermometryBasicBean
import com.hik.modulelib.bean.ThermometryRegionExpertBean
import com.hik.modulelib.manager.UsbActionManager
import com.hik.modulelib.manager.UsbPermissionManager
import com.hik.viewercommon.data.device.api.callback.F2ModuleStreamCallback
import com.hikmicro.analyzer.sdk.Analyzer
import com.hikvision.f2module.Const
import com.hikvision.f2module.Const.dealParam
import com.hikvision.f2module.R
import com.hikvision.f2module.UpgradeDialog
import com.hikvision.f2module.UsbPreviewManager
import com.hikvision.f2module.UsbPreviewManager.Companion
import com.hikvision.f2module.VisibleLightManager
import com.hikvision.f2module.agc.AgcControllerView
import com.hikvision.f2module.databinding.ActivityMainBinding
import com.hikvision.f2module.region.BatDrawView
import com.hikvision.f2module.region.RegionShowLayout
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_BOX
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_DOT
import com.hikvision.f2module.region.RegionShowLayout.Companion.REGION_TYPE_LINE
import com.hikvision.f2module.utils.PointHelper
import com.hikvision.f2module.utils.RegionExpertHelper
import com.hikvision.f2module.utils.SResult
import com.hikvision.f2module.utils.TempHelper
import com.hikvision.f2module.utils.TmpAccuracyHelper
import com.louisgeek.jstructlib.StructException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.io.IOException
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.div
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.text.toInt
import kotlin.times


class MainActivity : AppCompatActivity() {

    companion object {
        const val TAG = "MainActivity1"

        private const val VISIBLE_ENABLE = "VISIBLE_ENABLE"
    }


    private lateinit var binding:ActivityMainBinding

    /**
     * USB热成像预览管理类：视频流数据的回调函数，
     * 视频流数据的梳理，预览画面的更新，
     * 抓图，录像，温度回调，打挡片回调
     */
    private val usbPreviewManager: UsbPreviewManager by lazy {
        UsbPreviewManager(this)
    }

    /**
     * 可见光管理类，此功能与SDK无关，可通过自己的方式实现
     * 可见光的展示用手机摄像头实现
     */
    private lateinit var visibleLightManager: VisibleLightManager


    /**
     * 图像增强相关信息：伪彩
     */
    private lateinit var imageEnhancementBean: ImageEnhancementBean

    /**
     * 视频预览相关信息：镜像种类，十字分划
     */
    private lateinit var imageVideoAdjustBean: ImageVideoAdjustBean



    private val pseudoList: MutableList<TextView> = mutableListOf()


    private var isVisibleOpen=false


    /**
     * 固件升级弹窗
     */
    private lateinit var upgradeDialog: UpgradeDialog

    /**
     * 是否正在录制视频
     */
    private var isRecording = false



    private val usbModuleViewModel:UsbModuleViewModel by lazy {
        ViewModelProvider(this).get(UsbModuleViewModel::class.java)
    }


    private val usbPermissionManager=object : UsbPermissionManager(this@MainActivity){
        override fun onDeniedAndNeedGoToSettings(usesPermission: String) {
            Log.d(TAG, "onDeniedAndNeedGoToSettings: ")
        }

        override fun onDeniedAndShouldShowTips(usesPermission: String) {
            Log.d(TAG, "onDeniedAndShouldShowTips: ")
        }

        override fun onUsbDeviceAction(action: String) {
            Log.d(TAG, "onUsbDeviceAction: ")
            when (action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    Log.d(TAG, "USB设备插入")
                    requestCameraPermission()
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    Log.d(TAG, "USB设备拔出")
                    usbModuleViewModel.closeUsbModule(Const.lastUsbModuleType)
                    usbModuleViewModel.isConnect.set(false)
                }
            }
        }

        override fun onUsbLifecycleCreated() {
            Log.d(TAG, "onUsbLifecycleCreated: ")
        }

        override fun usbPermissionDenied(manual: Boolean) {
            Log.d(TAG, "usbPermissionDenied: ")
        }

        override fun usbPermissionGranted() {
            Log.d(TAG, "usbPermissionGranted: ")
            usbModuleViewModel.openUsbModule()
        }

    }
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>

    private fun requestCameraPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            // 没有权限，请求权限
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            // 已有权限，可以使用相机
            startCamera()
        }
    }

    private fun startCamera(){
        usbPermissionManager.checkAttachedDevice()
    }

    private val usbModuleCallback=object : UsbModuleCallback {
        override fun onFrameDataChanged(frameData: ByteArray) {
        }

        override fun onFreezeLoading(loading: Boolean) {
        }

        override fun onOfflinePicReady(picData: ByteArray) {
        }

        override fun onTempAlarm() {
        }

        override fun onUsbModuleInfoReady() {
            usbModuleViewModel.getUsbModuleInfo()
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate nativeOrder=${ByteOrder.nativeOrder()}")
        //初始化键值对存储

        binding=ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.item=usbModuleViewModel
        binding.lifecycleOwner=this
        binding.firstLayout.item=usbModuleViewModel
        binding.firstLayout.lifecycleOwner=this

        usbModuleViewModel.setUsbModuleCallback(usbModuleCallback)

        requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // 权限获取成功，可以使用相机
                startCamera()
            } else {
                // 权限获取失败，提示用户
                Toast.makeText(this, "Camera permission is required to use this app", Toast.LENGTH_SHORT).show()
            }
        }
        requestCameraPermission()


        //获取模组数据，模组掉电后，重新上电，初始化完成大致是在打完第一次挡片
        initView()

        initObserver()


        initTSRModel()

        //保存固件。固件需要保存值本地，升级时传入固件的路径
        saveUpgradePackage()

        UsbActionManager(this.lifecycle) { usbDeviceAction ->
            when (usbDeviceAction) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    /* no-op */
                }

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    usbModuleViewModel.isPreview.set(false)
                    recreate()
                }
            }
        }


    }


    override fun onStop() {
        super.onStop()
        binding.agc.setOnStatusChangedListener(null)
    }

    override fun onDestroy() {
        super.onDestroy()

    }

    private fun hideRLoading(){

    }

    private fun initTSRModel(){
        CoroutineScope(Dispatchers.IO).launch {
            val tsrRealtimeModelPathF0 = Const.copyTSRModel(Const.TSR_REALTIME_MODEL_NAME_F0)
            Const.tsrRealtimeModelPathF0 = tsrRealtimeModelPathF0
            withContext(Dispatchers.Main){
                Toast.makeText(this@MainActivity, "F0 TSR初始化完成  ${Const.tsrRealtimeModelPathF0}", Toast.LENGTH_SHORT).show()
            }
        }


    }

    private fun initObserver(){
        usbModuleViewModel.getUsbModuleInfo.observe(this){
            Log.d(TAG, "initObserver: $it")
            when(it){
                is SResult.Success->{
                    dealParam(it.data)
                    usbModuleViewModel.isConnect.set(true)
                    preview()
                }
                is SResult.Error->{
                    usbModuleViewModel.isConnect.set(false)
                }
                is SResult.Loading->{}
                SResult.Unauthorized -> {}
            }
        }

        usbModuleViewModel.openUsbModule.observe(this){
            Log.d(TAG, "initObserver: $it")
        }

        usbModuleViewModel.setThermometryBasic.observe(this) { result ->
            Log.e(TAG, "initObserver:setThermometryBasic  $result", )
            when (result) {
                is SResult.Success -> {
                    val model = result.data
                    Log.d(TAG, "setThermometryBasic: viewer back: $model")
                    //这里：手持和 F1 模组接口的温度单位定义是从 0 开始，F2也转过来了
                    val temperatureUnit = usbModuleViewModel.thermometryBasic.temperatureUnit
                    Log.d(
                        TAG,
                        "setThermometryBasic: viewer back: temperatureUnit: $temperatureUnit"
                    )

                }

                is SResult.Error -> {
                    Log.e(TAG, "initObserver: $result", )
                    Toast.makeText(this, "${result.msg}", Toast.LENGTH_SHORT).show()
                }

                else -> {

                }
            }
        }

        usbModuleViewModel.getImageEnhancementEx.observe(this){
            when(it){
                is SResult.Success->{
                    imageEnhancementBean=it.data.imageEnhancement
                    getImageEnhancement()

                    val upper = imageEnhancementBean.wideTemperatureUp / 10f - 100
                    val lower = imageEnhancementBean.wideTemperatureDown / 10f - 100

                    Log.d(TAG, "AGC温度恢复3：保存UP $upper")
                    Log.d(TAG, "AGC温度恢复3：保存DOWN $lower")

                    //模式恢复
                    var agcModeX = 0
                    //binding.firMenuView.setAgc(imageEnhancement.wideTemperatureEnable)
                    if (imageEnhancementBean.wideTemperatureEnable) {
                        val defMode = AgcControllerView.MODE_MANUAL_BOTH
// 2024-6-12 注释        val mode = SPTool.getInt(AGC_MODE, defMode)
                        var wideTemperatureWork = imageEnhancementBean.wideTemperatureWork
                        when (wideTemperatureWork) {
//                            AgcControllerView.MODE_AUTO -> {
                            //不需要
//                                agcModeX = 1 //AGCModeAuto
//                            }
                            AgcControllerView.MODE_MANUAL_BOTH -> {
                                agcModeX = 2//AGCModeManual
                                binding.agc.setUpperAgcTemp(upper)
                                binding.agc.setLowerAgcTemp(lower)
                            }

                            AgcControllerView.MODE_MANUAL_UPPER -> {
                                agcModeX = 4//AGCModeDownLimitAuto
                                val lowerCompat = if (upper - lower >= 2f) {
                                    lower
                                } else {
                                    lower - 2
                                }
                                binding.agc.setUpperAgcTemp(upper)
                                binding.agc.setLowerAgcTemp(lowerCompat)
                            }

                            AgcControllerView.MODE_MANUAL_LOWER -> {
                                agcModeX = 3//AGCModeUpLimitAuto
                                val upperCompat = if (upper - lower >= 2f) {
                                    upper
                                } else {
                                    lower + 2
                                }
                                binding.agc.setUpperAgcTemp(upperCompat)
                                binding.agc.setLowerAgcTemp(lower)
                            }

                            else -> {
                                //默认双向手动
                                agcModeX = 2//AGCModeManual
                                binding.agc.setUpperAgcTemp(upper)
                                binding.agc.setLowerAgcTemp(lower)
                                //over!!!
                                wideTemperatureWork = defMode
                            }
                        }
                        binding.agc.setMode(wideTemperatureWork, false)
                    } else {
                        agcModeX = 1 //AGCModeAuto
                        binding.agc.setUpperAgcTemp(upper)
                        binding.agc.setLowerAgcTemp(lower)
                        binding.agc.setMode(AgcControllerView.MODE_AUTO, false)
                    }
                    //
                    usbPreviewManager.setAgcModeAndWideTemp(agcModeX, upper, lower)
                }
                is SResult.Error->{

                }
                is SResult.Loading->{

                }

                SResult.Unauthorized ->{}
            }
        }

        usbModuleViewModel.getImageVideoAdjust.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    //赋值保存
                    val model = result.data
                    //赋值保存
                    usbModuleViewModel.imageVideoAdjust = model
                    imageVideoAdjustBean=model
                    val point = imageVideoAdjustBean.sightCursorBean.point
                    val x = point.x / 1000f * binding.viewerSurfaceView.width
                    val y = point.y / 1000f * binding.viewerSurfaceView.height
                    Log.d(TAG, "分划中心点的坐标是（$x,$y）")
                    binding.reticlePoint.text = String.format("当前分划坐标:(%d,%d)", x.toInt(), y.toInt())

                    //十字分划功能是否开启
                    if (imageVideoAdjustBean.sightCursorBean.enableCursor == 1) {
                        binding.reticle.text = "分划已开启"
                        binding.reticle.setTextColor(Color.GREEN)
                        binding.setReticle.isVisible = true
                        binding.reticlePoint.isVisible = true
                    } else {
                        binding.reticle.text = "分划已关闭"
                        binding.reticle.setTextColor(Color.RED)
                        binding.setReticle.isVisible = false
                        binding.reticlePoint.isVisible = false
                    }

                    //镜像模式：0-关闭; 1-中心; 2- 左右 3-上下  此demo中镜像是指中心镜像
                    if (imageVideoAdjustBean.imageFlipStyle == 1) {
                        binding.mirror.text = "镜像已开启"
                        Log.d(TAG, "镜像已开启")
                        binding.mirror.setTextColor(Color.GREEN)
                    } else {
                        binding.mirror.text = "镜像已关闭"
                        Log.d(TAG, "镜像已关闭")
                        binding.mirror.setTextColor(Color.RED)
                    }
                }

                is SResult.Error -> {

                }

                else -> {

                }
            }
        }

        usbModuleViewModel.getImageContrast.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    val contrast = result.data
                    Log.d(TAG, "contrast: $contrast")
                    binding.contrastTip.text = String.format("对比度:%d", contrast)
                    binding.contrast.progress = contrast
                    binding.contrast.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar?, p1: Int, p2: Boolean) {
                            //TODO("Not yet implemented")
                            //模组性能有限，尽量在抬起时处理事件
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {
                            //TODO("Not yet implemented")
                            //模组性能有限，尽量在抬起时处理事件
                        }

                        override fun onStopTrackingTouch(seekBar: SeekBar?) {
                            //TODO("Not yet implemented")
                            //模组性能有限，尽量在抬起时处理事件
                            seekBar?.progress?.let {
                                binding.contrastTip.text = String.format("对比度:%d", it)
                                Log.d(TAG, "对比度调整: $it")
                                usbModuleViewModel.setImageContrast(it)
                            }
                        }
                    })
                }

                is SResult.Error -> {
                }

                else -> {

                }
            }
        }

        usbModuleViewModel.getImageBrightNess.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    val brightness = result.data
                    binding.brightnessTip.text = String.format("亮度:%d", brightness)
                    binding.brightness.progress = brightness
                    binding.brightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar?, p1: Int, p2: Boolean) {
                            //TODO("Not yet implemented")
                            //模组性能有限，尽量在抬起时处理事件
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {
                            //TODO("Not yet implemented")
                            //模组性能有限，尽量在抬起时处理事件
                        }

                        override fun onStopTrackingTouch(seekBar: SeekBar?) {
                            //TODO("Not yet implemented")
                            //模组性能有限，尽量在抬起时处理事件
                            seekBar?.progress?.let {
                                binding.brightnessTip.text = String.format("亮度:%d", it)
                                Log.d(TAG, "亮度调整: $it")
                                usbModuleViewModel.setImageBrightNess(it)
                            }
                        }
                    })
                }

                is SResult.Error -> {
//                    f2PreviewToast(result.msg)
                }

                else -> {

                }
            }
        }

        usbModuleViewModel.getThermometryBasic.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    val model = result.data
                    //赋值保存
                    usbModuleViewModel.thermometryBasic = model



                    val enableHighTem = usbModuleViewModel.thermometryBasic.enableHighTem
                    val enableCenterTem = usbModuleViewModel.thermometryBasic.enableCenterTem
                    val enableLowTem = usbModuleViewModel.thermometryBasic.enableLowTem
                    val enableAvgTem = usbModuleViewModel.thermometryBasic.enableAvgTem
                    Log.d(TAG, "高温: $enableHighTem")
                    Log.d(TAG, "中心温: $enableCenterTem")
                    Log.d(TAG, "低温: $enableLowTem")
                    Log.d(TAG, "平均温: $enableAvgTem")

                    if (usbModuleViewModel.thermometryBasic.enableHighTem
                        || usbModuleViewModel.thermometryBasic.enableCenterTem
                        || usbModuleViewModel.thermometryBasic.enableLowTem
                        || usbModuleViewModel.thermometryBasic.enableAvgTem
                    ) {
                        binding.measure.text = "测温已开启"
                        binding.measure.setTextColor(Color.GREEN)
                    } else {
                        binding.measure.text = "测温已关闭"
                        binding.measure.setTextColor(Color.RED)
                    }


                }

                is SResult.Error -> {
                }

                else -> {

                }
            }
        }

        usbModuleViewModel.setImageEnhancementEx.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    val model = result.data
                    //设置AGC参数比较耗时
//                    statusDialog.dismiss()
                    hideRLoading()
                }

                is SResult.Error -> {
                    //f2PreviewToast(result.msg)
                    //设置AGC参数比较耗时
//                    statusDialog.dismiss()
                    hideRLoading()
                }

                else -> {

                }
            }
        }
        usbModuleViewModel.setThermometryRegionExpertList.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    val model = result.data
                    Log.d(TAG, "setThermometryRegionExpertList:恢复规则View $model")
//                    statusDialog.dismiss()
                    //恢复规则View
                    restoreRegionView()
                    //
                    if (regionDrawMode == REGION_DRAW_EDIT) {
                        binding.rectangleContainer.setAllRegionViewShow(true)
                    } else {
                        binding.rectangleContainer.setAllRegionViewShow(false)
                    }
                }

                is SResult.Error -> {
                    Log.d(TAG, "initObserve: isDrawable Error NO")
                }

                else -> {

                }
            }
        }

        usbModuleViewModel.getThermometryRegionExpertList.observe(this) { result ->
            when (result) {
                is SResult.Success -> {
                    val regionExpertBeanList = result.data
                    //
                    Log.d(TAG, "getThermometryRegionExpertList:恢复规则View")
                    //转换数据
                    regionMaps.clear()
                    regionExpertBeanList.forEachIndexed { index, regionExpertBean ->
                        val vId = regionExpertBean.regionId
                        regionMaps[vId] = regionExpertBean
                    }
                    //恢复规则View
                    restoreRegionView()
                    //
                    if (regionDrawMode == REGION_DRAW_EDIT) {
                        binding.rectangleContainer.setAllRegionViewShow(true)
                    } else {
                        binding.rectangleContainer.setAllRegionViewShow(false)
                    }
                }

                is SResult.Error -> {
                    Log.i(TAG, "获取数据失败  error -17")
                }

                else -> {

                }
            }
        }
    }

    private fun preview(){
        usbModuleViewModel.isPreview.set(true)

        initUsbPreviewManager()
        usbModuleViewModel.startStreamPreview(F2ModuleStreamCallback(null,usbPreviewManager.fStreamCallBack))
        if (!usbPreviewManager.isSuperIR){
            binding.superIR.text="开超分"
        }else{
            binding.superIR.text="关超分"
        }
        setPreviewSize(usbPreviewManager.testR,Const.moduleConfig.modulePreviewSize)
        binding.root.postDelayed({
            initF2Data()
        }, 300)
    }

    private fun initView() {
        visibleLightManager = VisibleLightManager(this)

        //初始化可见光管理类，传入surfaceView，”0”表示手机摄像头的id
        visibleLightManager.init(binding.visibleSurfaceView, "0")

        binding.visibleSurfaceView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(p0: SurfaceTexture, width: Int, height: Int) {
                Log.d(TAG, "onSurfaceTextureAvailable")
                if (isVisibleOpen) {
                    //打开可见光预览
                    visibleLightManager.openCamera()
                }
            }

            override fun onSurfaceTextureSizeChanged(p0: SurfaceTexture, p1: Int, p2: Int) {
                Log.d(TAG, "onSurfaceTextureSizeChanged")
            }

            override fun onSurfaceTextureDestroyed(p0: SurfaceTexture): Boolean {
                Log.d(TAG, "onSurfaceTextureDestroyed")
                //SurfaceView被销毁时，停止可见光预览
                visibleLightManager.closeCamera()
                return true
            }

            override fun onSurfaceTextureUpdated(p0: SurfaceTexture) {
                //Log.d(TAG, "onSurfaceTextureUpdated")
            }
        }
        binding.firstLayout.preview.setOnClickListener{
            if (usbModuleViewModel.isConnect.get()){
                preview()
            }else{
                Toast.makeText(this, "设备未连接", Toast.LENGTH_SHORT).show()
            }
        }

        binding.firstLayout.tryConnect.setOnClickListener {
            if (usbModuleViewModel.isConnect.get()){
                Toast.makeText(this, "设备已连接", Toast.LENGTH_SHORT).show()
            }else{
                Toast.makeText(this, "搜索设备", Toast.LENGTH_SHORT).show()
                requestCameraPermission()
            }

        }

        initAgc()







        pseudoList.add(binding.pseudoGN)
        pseudoList.add(binding.pseudoRedHot)
        pseudoList.add(binding.pseudoWhiteHot)
        pseudoList.add(binding.pseudoBlackHot)
        pseudoList.add(binding.pseudoRainbow)
        pseudoList.add(binding.pseudoIronRed)
        pseudoList.add(binding.pseudoSh)
        pseudoList.add(binding.pseudoColor1)
        pseudoList.add(binding.pseudoColor2)
        pseudoList.add(binding.pseudoBH)
        pseudoList.add(binding.pseudoR)
        pseudoList.add(binding.pseudoHR)
        pseudoList.add(binding.pseudoLR)
        pseudoList.add(binding.pseudoSL)

        setListener()

        binding.adjust.setOnClickListener {
            //下发打挡片命令
            usbModuleViewModel.setManualAdjust()
        }

        binding.reticle.setOnClickListener {
            if (imageVideoAdjustBean.sightCursorBean.enableCursor == 1) {

                //关闭分划
                imageVideoAdjustBean.sightCursorBean.enableCursor = 0
                F2UsbModuleHelper.USB_SetImageVideoAdjust(imageVideoAdjustBean)

                binding.reticle.text = "分划已关闭"
                binding.reticle.setTextColor(Color.RED)
                binding.setReticle.isVisible = false
                binding.reticlePoint.isVisible = false
            } else {

                //开启分划
                imageVideoAdjustBean.sightCursorBean.enableCursor = 1
                F2UsbModuleHelper.USB_SetImageVideoAdjust(imageVideoAdjustBean)

                binding.reticle.text = "分划已开启"
                binding.reticle.setTextColor(Color.GREEN)
                binding.setReticle.isVisible = true
                binding.reticlePoint.isVisible = true
            }
        }

        binding.setReticle.setOnClickListener {
            //坐标点可自定义，也可自定义拖动控件，松手后下发坐标即可，此处仅演示效果
            val random = Random()
            //坐标必须在视频宽高内 showFirWidth: 1080   showFirHeight: 1440
            val randomX = random.nextInt(binding.viewerSurfaceView.width)
            val randomY = random.nextInt(binding.viewerSurfaceView.height)
            Log.d(TAG, "randomX: $randomX    randomY: $randomY")
            //下面是参数下发前转换规则，照抄即可
            val cursorCX = randomX * 1.0f / binding.viewerSurfaceView.width * 1000
            val cursorCY = randomY * 1.0f / binding.viewerSurfaceView.height * 1000
            val point = Point(cursorCX.toInt(), cursorCY.toInt())

            //下发十字分划坐标
            imageVideoAdjustBean.sightCursorBean.point = point
            val result = usbModuleViewModel.setImageVideoAdjust(imageVideoAdjustBean)
            //实际参数下发的结果应根据result判断
            Log.d(TAG, "result: $result")
            //最好通过接口更新分划坐标信息
            binding.reticlePoint.text = String.format("当前分划坐标:(%d,%d)", randomX, randomY)
        }

        binding.mirror.setOnClickListener {
            if (imageVideoAdjustBean.imageFlipStyle == 0) {
                imageVideoAdjustBean.imageFlipStyle = 1
                binding.mirror.text = "镜像已开启"
                binding.mirror.setTextColor(Color.GREEN)
            } else {
                imageVideoAdjustBean.imageFlipStyle = 0
                binding.mirror.text = "镜像已关闭"
                binding.mirror.setTextColor(Color.RED)
            }

            //下发镜像命令
            usbModuleViewModel.setImageVideoAdjust(imageVideoAdjustBean)
            //实际参数下发的结果应根据result判断
        }

        binding.measure.setOnClickListener {
            if (usbModuleViewModel.thermometryBasic.enableHighTem
                || usbModuleViewModel.thermometryBasic.enableCenterTem
                || usbModuleViewModel.thermometryBasic.enableLowTem
                || usbModuleViewModel.thermometryBasic.enableAvgTem
            ) {
                usbModuleViewModel.thermometryBasic.enableHighTem = false
                usbModuleViewModel.thermometryBasic.enableCenterTem = false
                usbModuleViewModel.thermometryBasic.enableLowTem = false
                usbModuleViewModel.thermometryBasic.enableAvgTem = false
                binding.measure.text = "测温已关闭"
                binding.measure.setTextColor(Color.RED)
            } else {
                usbModuleViewModel.thermometryBasic.enableHighTem = true
                usbModuleViewModel.thermometryBasic.enableCenterTem = true
                usbModuleViewModel.thermometryBasic.enableLowTem = true
                usbModuleViewModel.thermometryBasic.enableAvgTem = true
                binding.measure.text = "测温已开启"
                binding.measure.setTextColor(Color.GREEN)
            }
            //下发测温规则命令
            val result = usbModuleViewModel.setThermometryBasic(usbModuleViewModel.thermometryBasic)
            Log.d(TAG, "result: $result")
        }

        if (isVisibleOpen) {
            binding.visible.text = "可见光已开启"
            binding.visible.setTextColor(Color.GREEN)
        } else {
            binding.visible.text = "可见光已关闭"
            binding.visible.setTextColor(Color.RED)
        }
        binding.visible.setOnClickListener {
            if (isVisibleOpen) {
                binding.visible.text = "可见光已关闭"
                binding.visible.setTextColor(Color.RED)
                binding.visibleSurfaceView.isVisible = false
                visibleLightManager.closeCamera()
                isVisibleOpen=false
            } else {
                binding.visible.text = "可见光已开启"
                binding.visible.setTextColor(Color.GREEN)
                binding.visibleSurfaceView.isVisible = true
                visibleLightManager.openCamera()
                isVisibleOpen=true
            }
        }

        binding.clear.setOnClickListener {
            clearThermometryInfo()
        }

        binding.saveTempMat.setOnClickListener{
            usbPreviewManager.saveTempMat()
        }

        findViewById<Button>(R.id.capture).setOnClickListener {
            //抓图操作
            usbPreviewManager.takePhoto().picData?.let {
                //这里可以对图片做裁剪,保存等处理,此处仅做图片展示
                val bitmap = BitmapFactory.decodeByteArray(it, 0, it.size, null)
                findViewById<ImageView>(R.id.thumbnail).setImageBitmap(bitmap)

//                val fileName = "my_imadge.png"
//                val isSaved = saveBitmapToDownloads(bitmap, fileName)
//                val streamTempYuv = IFR_INFO.USB_THERMAL_STREAM_TEMP_YUV()
                try {
//                    JavaStruct.unpack(streamTempYuv, it, ByteOrder.LITTLE_ENDIAN)
                    val rawData = usbPreviewManager.getRawData()
//                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val downloadsDir =
                        LESTool.getExternalFilesDirPath(LibraryProvider.getAppContext())
                    val imageWidth = 192
                    val imageHeight = 256
                    val file = "raw_datatemp_3.csv"
                    val csvFilePath = File(downloadsDir, file)
//                    Log.d("Niramai", "rawData rowIndexStart: $rowIndexStart")
                    Log.d("Niramai", "rawData imageHeight: $imageHeight")
                    Log.d("Niramai", "rawData size: ${rawData.size}")
                    try {
                        FileWriter(csvFilePath).use { fileWriter ->
                            val rowSize = 256 // Number of columns in each row
                            val columnSize = 192 // Number of rows

//                            var dataIndex = 580 // Start index
                            var dataIndex = 0 // Start index

                            for (rowIndex in 0 until columnSize) {
                                for (columnIndex in 0 until rowSize) {
                                    if (dataIndex + 1 < rawData.size) {
                                        val byteValue1 = rawData[dataIndex]
                                        val byteValue2 = rawData[dataIndex + 1]
                                        val bytesValue = byteArrayOf(byteValue1, byteValue2)

                                        // Combine bytes into a single byte (little-endian)
                                        val combinedByte =
                                            (byteValue2.toInt() shl 8) or (byteValue1.toInt() and 0xFF)

                                        val temperature =
                                            (combinedByte - 1000).toFloat() / 10.0      //客户写的
                                        val temperature2 =
                                            1.0F * combinedByte / 64 - 50               //我写的

                                        Log.e(
                                            TAG,
                                            "initViews:temperature=$temperature temperature2=$temperature2"
                                        )

                                        fileWriter.append(temperature.toString())
                                        if (columnIndex < rowSize - 1) {
                                            fileWriter.append(',')
                                        }

                                        dataIndex += 2 // Move to the next pair of bytes
                                    }
                                }
                                fileWriter.append('\n')
                            }
                        }
                        Log.d("Niramai", "CSV file created successfully at: $csvFilePath")
                    } catch (e: IOException) {
                        e.printStackTrace()
                        Log.d("Niramai", "Error while writing CSV file.")
                    }


                    Log.d("Niramai", "streamTempYuv: " + usbPreviewManager.getRawData().size);
                    Log.d("Niramai", "streamTempYuv: " + rawData.size);

                } catch (e: StructException) {
                    Log.d("Niramai", "bufferToBean: " + e.message)
                }


            }
        }

        binding.record.setOnClickListener {
            if (hasReadWritePermission()) {
                if (isRecording) {
                    //停止视频录制
                    val result = usbPreviewManager.stopRecord()
                    isRecording = false
                    binding.record.text = "开始录像"
                    Toast.makeText(this@MainActivity, "录像成功: $result", Toast.LENGTH_SHORT)
                        .show()
                } else {
                    //不要用冒号,文件创建不了
                    //val sdf = SimpleDateFormat("yyyy:MM:dd_HH:mm:ss", Locale.getDefault())
                    val sdf = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.getDefault())
                    val filename = sdf.format(Date()) + ".mp4"
                    val filepath =
                        "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)}/$filename"
                    Log.d(TAG, "filepath: $filepath")

                    //开始录制视频，同时抓图，作为视频的封面
                    usbPreviewManager.startRecord(filepath)?.let {
                        isRecording = true
                        binding.record.text = "结束录像"
                        //展示视频的缩略图,录像会保存在指定目录下
                        val bitmap = BitmapFactory.decodeByteArray(it, 0, it.size, null)
                        findViewById<ImageView>(R.id.thumbnail).setImageBitmap(bitmap)
                    }
                }
            } else {
                requestReadWritePermission()
            }
        }

        binding.upgrade.setOnClickListener {
            val filePath = getExternalFilesDir("")?.absolutePath + "/UpgradePackage.bin"
            //下发固件升级命令
            F2UsbModuleHelper.USB_Upgrade(filePath)
            if (!::upgradeDialog.isInitialized) {
                upgradeDialog = UpgradeDialog()
            }
            upgradeDialog.show(supportFragmentManager, "UpgradeDialog")
            //更新 固件升级的 进度
            upgradeProgress()
        }


        binding.superIR.setOnClickListener {
            if (usbPreviewManager.isSuperIR){
                binding.superIR.text="开超分"
            }else{
                binding.superIR.text="关超分"
            }
            usbPreviewManager.setSuperIR()
        }

        binding.spinnerOk.setOnClickListener {
            val pos = binding.spinner.selectedItemPosition
            val spinnerArr = resources.getStringArray(R.array.spinnerArr)
            val text = spinnerArr[pos]
            val type = pos
            val vF = binding.etS.text.trim().toString().toFloat()

            if (type<10){
                usbPreviewManager.thermalPlayer.setImagePostProcessParameter(type, vF)
            }else if (type==10){
                usbModuleViewModel.thermometryBasic.emissivity=vF.toString()
                usbModuleViewModel.setThermometryBasic(usbModuleViewModel.thermometryBasic)
                doSetThermometryRegionExpertList(false)
            }else if (type==11){
                usbModuleViewModel.thermometryBasic.distance=vF.toString()
                usbModuleViewModel.setThermometryBasic(usbModuleViewModel.thermometryBasic)
                doSetThermometryRegionExpertList(false)
            }else if (type==12){
                usbModuleViewModel.thermometryBasic.temperatureUnit = vF.toInt()
                usbModuleViewModel.setThermometryBasic(usbModuleViewModel.thermometryBasic)
            }
            //
            ToastTool.show(binding.spinnerOk.context, "下发：$text=$vF ")
            //

        }

        binding.btnR.setOnClickListener {
            if (usbPreviewManager.testR == 0) {
                usbPreviewManager.testR = 90
            } else if (usbPreviewManager.testR == 90) {
                usbPreviewManager.testR = 180
            } else if (usbPreviewManager.testR == 180) {
                usbPreviewManager.testR = 270
            } else if (usbPreviewManager.testR == 270) {
                usbPreviewManager.testR = 0
            }

            setPreviewSize(usbPreviewManager.testR,Const.moduleConfig.modulePreviewSize)
            clearThermometryInfo()
            ToastTool.show(this, "testR切到${usbPreviewManager.testR}")
        }
        binding.btnM.setOnClickListener {
            if (usbPreviewManager.testM == 0) {
                usbPreviewManager.testM = 1
            } else if (usbPreviewManager.testM == 1) {
                usbPreviewManager.testM = 0
            }
            ToastTool.show(this, "testM切到${usbPreviewManager.testM}")
        }


    }

    //单任务线程池（旧版AGC专用）
    private var agcTaskThread: ScheduledExecutorService? = null
    private fun startHalfManualAgcTask() {
        stopHalfManualAgcTask()
        //
        if (agcTaskThread == null) {
            agcTaskThread = Executors.newSingleThreadScheduledExecutor()
        }
        agcTaskThread?.scheduleAtFixedRate(
            {
                //
                usbModuleViewModel.setImageEnhancementEx(usbModuleViewModel.imageEnhancementEx)
            }, 0, 2000, TimeUnit.MILLISECONDS
        )
    }

    private fun stopHalfManualAgcTask() {
        Log.d(TAG, "isShutdown: ${agcTaskThread?.isShutdown}")
        if (agcTaskThread != null && !agcTaskThread?.isShutdown!!) {
            agcTaskThread?.shutdownNow()
            agcTaskThread = null
        }
    }


    private fun initAgc(){
        binding.agc.setOnStatusChangedListener { mode, manual, maxTemp, minTemp, upperTemp, lowerTemp ->
            Log.d(TAG, "setOnStatusChangedListener mode: $mode manual: $manual")
            Log.d(TAG, "setOnStatusChangedListener maxTemp: $maxTemp   minTemp: $minTemp")
            Log.d(TAG, "setOnStatusChangedListener upperTemp: $upperTemp   lowerTemp: $lowerTemp")
            stopHalfManualAgcTask()
            var agcType=""
            var agcModeX = 0
            //恢复手动AGC温度上下限
            when (mode) {
                //自动AGC
                AgcControllerView.MODE_AUTO -> {
                    agcType="Auto"
                    agcModeX = 1//AGCModeAuto
                    //false 时候 wideTemperatureWork、wideTemperatureUp、wideTemperatureDown 的值会被忽略
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureEnable =
                        false
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureWork = 0
                    usbModuleViewModel.setImageEnhancementEx(usbModuleViewModel.imageEnhancementEx)
                }
                //全手动AGC
                AgcControllerView.MODE_MANUAL_BOTH -> {
                    agcType="Manual"
                    agcModeX = 2//AGCModeManual
                    //温宽工作模式: 1-温宽模式上下限均配置 2-温宽模式只配置上限  3-温宽模式只配置下限
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.apply {
                        wideTemperatureEnable = true
                        wideTemperatureWork = 1
                        wideTemperatureDown = ((lowerTemp + 100) * 10).toInt()
                        wideTemperatureUp = ((upperTemp + 100) * 10).toInt()
                    }
                    usbModuleViewModel.setImageEnhancementEx(usbModuleViewModel.imageEnhancementEx)
                    Log.d(TAG, "AGC lower: $lowerTemp")
                    Log.d(TAG, "AGC upper: $upperTemp")
                }
                //高温手动，低温自动
                AgcControllerView.MODE_MANUAL_UPPER -> {
                    agcType="LowerLimit"
                    agcModeX = 4//AGCModeDownLimitAuto
                    Log.d(TAG, "MODE_MANUAL_UPPER : MODE_MANUAL_UPPER")
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureEnable =
                        true
                    //温宽工作模式: 1-温宽模式上下限均配置 2-温宽模式只配置上限  3-温宽模式只配置下限
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureWork = 2
                    val upperTemp = binding.agc.getUpperAgcTemp()
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureUp =
                        ((upperTemp + 100) * 10).toInt()
                    if (!Const.moduleConfig.moduleIsImproveFirmware) {
                        //兼容旧固件
                        val lowerTemp = binding.agc.getMinEnvTemp()
                        usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureDown =
                            ((lowerTemp + 100) * 10).toInt()
                        //启动定时器--内部执行 setImageEnhancement
                        startHalfManualAgcTask()
                    } else {
                        stopHalfManualAgcTask()//可以不要
                        usbModuleViewModel.setImageEnhancementEx(usbModuleViewModel.imageEnhancementEx)
                    }
                }
                //低温手动，高温自动
                AgcControllerView.MODE_MANUAL_LOWER -> {
                    agcType="UpperLimit"
                    agcModeX = 3//AGCModeUpLimitAuto
                    Log.d(TAG, "MODE_MANUAL_LOWER : MODE_MANUAL_LOWER")
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureEnable =
                        true
                    //温宽工作模式: 1-温宽模式上下限均配置 2-温宽模式只配置上限  3-温宽模式只配置下限
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureWork = 3
                    val lowerTemp = binding.agc.getLowerAgcTemp()
                    usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureDown =
                        ((lowerTemp + 100) * 10).toInt()
                    if (!Const.moduleConfig.moduleIsImproveFirmware) {
                        //兼容旧固件
                        val upperTemp = binding.agc.getMaxEnvTemp()
                        usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureUp =
                            ((upperTemp + 100) * 10).toInt()
                        //启动定时器--内部执行 setImageEnhancement
                        startHalfManualAgcTask()
                    } else {
                        stopHalfManualAgcTask()//可以不要
                        usbModuleViewModel.setImageEnhancementEx(usbModuleViewModel.imageEnhancementEx)
                    }
                }
            }

            //
            val upper =
                1.0F * usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureUp / 10 - 100
            val lower =
                1.0F * usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureDown / 10 - 100
            usbPreviewManager.setAgcModeAndWideTemp(agcModeX, upper, lower)

        }

    }

    //获取F2预览相关的数据、
    //获取时机大概是在打完两次挡片之后
    private fun initF2Data() {
        initDefaultData()
    }


    private fun setPreviewSize(degree: Int,firSize:Size){
        val showFirWidth = ScreenTool.screenWidth
        Log.e(TAG, "setPreviewSize: degree $degree")
        Log.e(TAG, "setPreviewSize: firSize width ${firSize.width}  height ${firSize.height}")
        Log.e(TAG, "setPreviewSize showFirWidth: $showFirWidth")
        val showFirHeight =when(degree){
            90,270->{
                (1.0F * showFirWidth * firSize.height / firSize.width).toInt()
            }
            else->{
                (1.0F * showFirWidth * firSize.width / firSize.height).toInt()
            }
        }

        Log.e(TAG, "setPreviewSize showFirHeight: $showFirHeight")
        binding.viewerSurfaceView.layoutParams.width = showFirWidth
        binding.viewerSurfaceView.layoutParams.height = showFirHeight
        binding.layoutPreview.layoutParams.width = showFirWidth
        binding.layoutPreview.layoutParams.height = showFirHeight
        Const.showFirSize=Size(showFirWidth,showFirHeight)

    }


    private fun initDefaultData() {
        //F2 需要延迟获取
        Log.e(TAG, "initDefaultData: getSystemHardwareServer zzz")
        usbModuleViewModel.getImageEnhancementEx()
        //
        usbModuleViewModel.getImageVideoAdjust()
        usbModuleViewModel.getThermometryBasic()
        //
        usbModuleViewModel.getImageBrightNess()
        usbModuleViewModel.getImageContrast()
        //获取点框信息
//        viewModel.getThermometryModel()
        usbModuleViewModel.getThermometryRegionExpertList()
//        viewModel.getUsbModuleInfoPreview()
        //测温模式: 1-普通; 2-专家 2022-10-21 固定写死 专家 2023-12-11 考虑改到预览页下发一次即可
        usbModuleViewModel.setThermometryMode(2)
        //查询缓存


    }



    private fun clearThermometryInfo(){
        regionMaps.clear()
        doSetThermometryRegionExpertList(true)
    }


    private fun refreshRegionMapDataFromView(showLoading: Boolean) {
        if (regionMaps.isEmpty()) {
            Log.e(TAG, "refreshRegionMapDataFromView: 规则为空")
            return
        }
        val previewRotateDegree = usbPreviewManager.testR
        val width = binding.viewerSurfaceView.width
        val height = binding.viewerSurfaceView.height
        val showSize = Size(width, height)
        //
        binding.rectangleContainer.getDotViews().entries.forEach {
            val key = it.key
            val view = it.value
            regionMaps[key]?.also { regionExpertBean ->
                regionExpertBean.pointList.clear()
                val point = view.getDotPoint()
                //从控件获取---归一化
                val pointView = RegionExpertHelper.realPointToRatio(point, showSize)
                val pointStream =
                    PointHelper.getPointStreamFromPointView(pointView, previewRotateDegree)
                regionExpertBean.pointList.add(pointStream)
            }
        }
        binding.rectangleContainer.getLineViews().entries.forEach {
            val key = it.key
            val view = it.value
            regionMaps[key]?.also { regionExpertBean ->
                regionExpertBean.pointList.clear()
                val pair = view.getStartEndPoints()
                val pointStart = pair.first
                val pointEnd = pair.second
                //从控件获取---归一化
                val startPointView = RegionExpertHelper.realPointToRatio(pointStart, showSize)
                val endPointView = RegionExpertHelper.realPointToRatio(pointEnd, showSize)
                val startPointStream =
                    PointHelper.getPointStreamFromPointView(startPointView, previewRotateDegree)
                val endPointStream =
                    PointHelper.getPointStreamFromPointView(endPointView, previewRotateDegree)
                regionExpertBean.pointList.add(startPointStream)
                regionExpertBean.pointList.add(endPointStream)
            }
        }
        binding.rectangleContainer.getBoxViews().entries.forEach {
            val key = it.key
            val view = it.value
            regionMaps[key]?.also { regionExpertBean ->
                regionExpertBean.pointList.clear()
                val pair = view.getStartEndPoints()
                val pointLeftTop = pair.first
                val pointRightBottom = pair.second
                //
                val pointTopRight = Point(pointRightBottom.x, pointLeftTop.y)
                val pointBottomLeft = Point(pointLeftTop.x, pointRightBottom.y)
                //从控件获取---归一化
                val leftTopPointView = RegionExpertHelper.realPointToRatio(pointLeftTop, showSize)
                val topRightPointView = RegionExpertHelper.realPointToRatio(pointTopRight, showSize)
                val rightBottomPointView =
                    RegionExpertHelper.realPointToRatio(pointRightBottom, showSize)
                val bottomLeftPointView =
                    RegionExpertHelper.realPointToRatio(pointBottomLeft, showSize)

                val leftTopPointStream =
                    PointHelper.getPointStreamFromPointView(leftTopPointView, previewRotateDegree)
                val topRightPointStream =
                    PointHelper.getPointStreamFromPointView(topRightPointView, previewRotateDegree)
                val rightBottomPointStream = PointHelper.getPointStreamFromPointView(
                    rightBottomPointView,
                    previewRotateDegree
                )
                val bottomLeftPointStream = PointHelper.getPointStreamFromPointView(
                    bottomLeftPointView,
                    previewRotateDegree
                )
                //!!!
                regionExpertBean.pointList.add(leftTopPointStream)
                regionExpertBean.pointList.add(topRightPointStream)
                regionExpertBean.pointList.add(rightBottomPointStream)
                regionExpertBean.pointList.add(bottomLeftPointStream)
            }
        }

        //从控件中获取后下发
        doSetThermometryRegionExpertList(showLoading)

    }


    private var REGION_DRAW_VIEW = 0 //查看
    private var REGION_DRAW_EDIT = -1 //编辑

    private var regionDrawMode = REGION_DRAW_VIEW


    private fun setListener(){
        binding.dot.setOnClickListener{
            binding.drawView.isVisible=true
            binding.drawView.setDrawMode(RegionShowLayout.REGION_TYPE_DOT)
        }
        binding.line.setOnClickListener{
            binding.drawView.isVisible=true
            binding.drawView.setDrawMode(RegionShowLayout.REGION_TYPE_LINE)
        }
        binding.rect.setOnClickListener{
            binding.drawView.isVisible=true
            binding.drawView.setDrawMode(RegionShowLayout.REGION_TYPE_BOX)
        }

        binding.exit.setOnClickListener {
            binding.drawView.isVisible=false
            binding.drawView.setDrawMode(RegionShowLayout.REGION_TYPE_NONE)
        }

        binding.rectangleContainer.setOnRegionViewClickListener { view ->
            //直接点击规则
            if (regionDrawMode == REGION_DRAW_VIEW) {
                //不在编辑模式 --- 点击进入编辑模式
                regionDrawMode = REGION_DRAW_EDIT
                binding.rectangleContainer.setAllRegionViewShow(true)
            }
            //todo
            if (regionDrawMode == REGION_DRAW_EDIT) {
                binding.rectangleContainer.setRegionViewFocus(view.id)
            }
        }
        binding.rectangleContainer.setOnRegionViewMoveListener { view ->
            //直接移动规则
            //todo
            if (regionDrawMode == REGION_DRAW_EDIT) {
                binding.rectangleContainer.setRegionViewFocus(view.id)
            }
        }



        binding.rectangleContainer.setOnTouchListener { view, event ->
            Log.d(TAG, "setListener: $view $event")
            if (!Const.moduleConfig.isStreamingNew) {
                Log.e(TAG, "C: 低版本专家规则不让用！！！")
                return@setOnTouchListener false
            }
            //点击空白区域
            if (event.action == MotionEvent.ACTION_DOWN) {
                Log.e(TAG, "setOnTouchListener ACTION_DOWN regionDrawMode=$regionDrawMode")
                if (regionDrawMode == REGION_DRAW_EDIT) {
                    //此前在编辑模式 --- 点击后下发规则
                    refreshRegionMapDataFromView(true)
                    //
                    regionDrawMode = REGION_DRAW_VIEW
                    binding.rectangleContainer.setAllRegionViewShow(false)
                } else if (regionDrawMode == REGION_DRAW_VIEW) {
                    //不在编辑模式 --- 点击进入编辑模式
                    regionDrawMode = REGION_DRAW_EDIT
                    binding.rectangleContainer.setAllRegionViewShow(true)
                }
                return@setOnTouchListener false
            }
            return@setOnTouchListener false
        }


        binding.rectangleContainer.setOnRegionOperateViewClickListener { vId, name, type ->
            Log.d(TAG, "setListener: $vId $name $type")
            
        }

        binding.drawView.setOnLocationListener(object :BatDrawView.OnLocationListener{
            override fun locationRect(drawMode: Int, rectF: RectF) {
                Log.d(TAG, "locationRect: $drawMode $rectF")
                var startX = rectF.left
                var startY = rectF.top
                var endX = rectF.right
                var endY = rectF.bottom
                if (drawMode != REGION_TYPE_DOT && (abs(endX - startX) < 10 || abs(endY - startY) < 10)) {
                    Log.e(TAG, "locationRect: 不响应")
                    return
                }
                val width = binding.viewerSurfaceView.width
                val height = binding.viewerSurfaceView.height
                val showSize = Size(width, height)
                //归一化坐标 1000
                var newStartX = 1000 * startX / width
//                var newStartX = RegionExpertHelper.realPointToRatio(startX,showSize)
                var newStartY = 1000 * startY / height
                var newEndX = 1000 * endX / width
                var newEndY = 1000 * endY / height

                val regionExpertBean = ThermometryRegionExpertBean()
                regionExpertBean.enable = true
                regionExpertBean.alarmEnable = true
                regionExpertBean.reflectiveEnable = false
                regionExpertBean.rule = 1
                regionExpertBean.enableHighTmp = true
                regionExpertBean.enableLowTmp = true
                regionExpertBean.enableAvgTmp = true
                val previewRotateDegree=usbPreviewManager.testR
                var vId = 0
                if (drawMode == REGION_TYPE_DOT) {
                    //自定义点
                    vId = (100..200).random()
                    Log.i(TAG, "locationRect: getRegionList  $vId")

                    regionExpertBean.regionId = vId
                    regionExpertBean.type = REGION_TYPE_DOT
                    regionExpertBean.pointNum = 1
                    regionExpertBean.name = "P0"//后面处理
                    //
                    val endPointView = PointF(newEndX, newEndY)
                    val endPointStream = PointHelper.getPointStreamFromPointView(
                        endPointView.toPoint(),
                        previewRotateDegree
                    )
                    regionExpertBean.pointList.add(endPointStream)
                } else if (drawMode ==REGION_TYPE_LINE) {
                    //自定义线
                    vId = (300..500).random()
                    Log.i(TAG, "locationRect: getRegionList  $vId")

                    regionExpertBean.regionId = vId
                    regionExpertBean.type = REGION_TYPE_LINE
                    regionExpertBean.pointNum = 2
                    regionExpertBean.name = "L0" //后面处理
                    //
                    val startPointView = PointF(newStartX, newStartY).toPoint()
                    val endPointView = PointF(newEndX, newEndY).toPoint()
                    val startPointStream =
                        PointHelper.getPointStreamFromPointView(startPointView, previewRotateDegree)
                    val endPointStream =
                        PointHelper.getPointStreamFromPointView(endPointView, previewRotateDegree)
                    regionExpertBean.pointList.add(startPointStream)
                    regionExpertBean.pointList.add(endPointStream)
                } else if (drawMode == REGION_TYPE_BOX) {
                    //自定义框
                    vId = (600..800).random()
                    Log.i(TAG, "locationRect: getRegionList  $vId")

                    regionExpertBean.regionId = vId
                    regionExpertBean.type = REGION_TYPE_BOX
                    regionExpertBean.pointNum = 4
                    regionExpertBean.name = "R0" //后面处理
                    //------------异常处理-------------受项目中控件的限制----------------
                    if (newStartX > newEndX) {
                        val xTemp = newStartX
                        newStartX = newEndX
                        newEndX = xTemp
                    }
                    if (newStartY > newEndY) {
                        val yTemp = newStartY
                        newStartY = newEndY
                        newEndY = yTemp
                    }
                    val leftTopPointView = PointF(newStartX, newStartY).toPoint()
                    val topRightPointView = PointF(newEndX, newStartY).toPoint()
                    val rightBottomPointView = PointF(newEndX, newEndY).toPoint()
                    val bottomLeftPointView = PointF(newStartX, newEndY).toPoint()
                    val leftTopPointStream = PointHelper.getPointStreamFromPointView(
                        leftTopPointView,
                        previewRotateDegree
                    )
                    val topRightPointStream = PointHelper.getPointStreamFromPointView(
                        topRightPointView,
                        previewRotateDegree
                    )
                    val rightBottomPointStream = PointHelper.getPointStreamFromPointView(
                        rightBottomPointView,
                        previewRotateDegree
                    )
                    val bottomLeftPointStream = PointHelper.getPointStreamFromPointView(
                        bottomLeftPointView,
                        previewRotateDegree
                    )
                    regionExpertBean.pointList.add(leftTopPointStream)
                    regionExpertBean.pointList.add(topRightPointStream)
                    regionExpertBean.pointList.add(rightBottomPointStream)
                    regionExpertBean.pointList.add(bottomLeftPointStream)
                    Log.e(
                        TAG,
                        "restoreRegionView:vId=$vId 快速画框 leftTopPointStream=$leftTopPointStream topRightPointStream=$topRightPointStream" +
                                " rightBottomPointStream=$rightBottomPointStream bottomLeftPointStream=$bottomLeftPointStream"
                    )
                }
                if (regionExpertBean.pointList.size >= 4) {
                    //框的四个点
                    val point_0 = regionExpertBean.pointList[0] //init
                    var minX = point_0.x //init
                    var minY = point_0.y //init
                    var maxX = point_0.x //init
                    var maxY = point_0.y //init
                    for (index in 0 until 4) {
                        val point = regionExpertBean.pointList[index]
                        minX = min(point.x, minX)
                        minY = min(point.y, minY)
                        //
                        maxX = max(point.x, maxX)
                        maxY = max(point.y, maxY)
                    }
                    //覆写4个点
                    regionExpertBean.pointList[0].x = minX
                    regionExpertBean.pointList[0].y = minY
                    regionExpertBean.pointList[1].x = maxX
                    regionExpertBean.pointList[1].y = minY
                    regionExpertBean.pointList[2].x = maxX
                    regionExpertBean.pointList[2].y = maxY
                    regionExpertBean.pointList[3].x = minX
                    regionExpertBean.pointList[3].y = maxY
                    Log.e(
                        TAG,
                        "restoreRegionView:vId=$vId  快速画框 修正坐标point0=${regionExpertBean.pointList[0]} point1=${regionExpertBean.pointList[1]} point2=${regionExpertBean.pointList[2]} point3=${regionExpertBean.pointList[3]}"
                    )
                }

                regionMaps[vId] = regionExpertBean
                //TODO  加请求看
//                isDrawableManal = true
                //工业--===-- 点最多三个 框最多三个 线最多一条
                var dotNum = 0
                var lineNum = 0
                var boxNum = 0
                var firstDotThermometryRegion: ThermometryRegionExpertBean? = null
                var firstLineThermometryRegion: ThermometryRegionExpertBean? = null
                var firstBoxThermometryRegion: ThermometryRegionExpertBean? = null
                regionMaps.values.forEachIndexed { index, thermometryRegion ->
                    if (thermometryRegion.type == REGION_TYPE_DOT) {
                        if (dotNum == 0) {
                            firstDotThermometryRegion = thermometryRegion
                        }
                        dotNum++
                    } else if (thermometryRegion.type == REGION_TYPE_LINE) {
                        if (lineNum == 0) {
                            firstLineThermometryRegion = thermometryRegion
                        }
                        lineNum++
                    } else if (thermometryRegion.type == REGION_TYPE_BOX) {
                        if (boxNum == 0) {
                            firstBoxThermometryRegion = thermometryRegion
                        }
                        boxNum++
                    }
                }
                //处理
                if (dotNum > 3) {
                    regionMaps.values.remove(firstDotThermometryRegion)
                } else if (lineNum > 1) {
                    regionMaps.values.remove(firstLineThermometryRegion)
                } else if (boxNum > 3) {
                    regionMaps.values.remove(firstBoxThermometryRegion)
                }
                doSetThermometryRegionExpertList(false)
            }

        })
    }

    private var regionMaps: LinkedHashMap<Int, ThermometryRegionExpertBean> = linkedMapOf()

    //下发专家测温规则
    private fun doSetThermometryRegionExpertList(showLoading: Boolean) {
        //
        var dotSize = 0
        var lineSize = 0
        var boxSize = 0
        regionMaps.values.forEachIndexed { index, regionExpertBean ->
            //over!!!!
            //发射率，距离，需要满足范围，暂时写死,实际需要根据规则计算
            regionExpertBean.emissivity = usbModuleViewModel.thermometryBasic.emissivity
            regionExpertBean.distance = usbModuleViewModel.thermometryBasic.distance
            regionExpertBean.alert = usbModuleViewModel.thermometryBasic.alert
//            regionExpertBean.alarmEnable = true
//            regionExpertBean.reflectiveEnable = false
//            regionExpertBean.rule = 1
            //80℃
            val alarmTemp_C = usbModuleViewModel.thermometryBasic.alarm
            regionExpertBean.alarm = TempHelper.getF2AlarmTemp(alarmTemp_C)
            //目前貌似只作用于流里OSD的叠加的效果  1800
            //
            //over !!!
            if (regionExpertBean.type == REGION_TYPE_DOT) {
                dotSize++
                regionExpertBean.name = "P$dotSize"
            } else if (regionExpertBean.type ==REGION_TYPE_LINE) {
                lineSize++
                regionExpertBean.name = "L$lineSize"
            } else if (regionExpertBean.type == REGION_TYPE_BOX) {
                boxSize++
                regionExpertBean.name = "R$boxSize"
            }
            //
        }

        //
        val regionExpertList = regionMaps.values.toMutableList()
        regionExpertList.sortByDescending { it.type } //降序 3框 2线 1点
        //通过接口下发专家测温规则
        usbModuleViewModel.setThermometryRegionExpertList(regionExpertList)
    }


    private fun restoreRegionView() {
        //
        binding.rectangleContainer.removeAll()
        //
        val previewRotateDegree = usbPreviewManager.testR
        //
        var width = binding.viewerSurfaceView.width
        var height = binding.viewerSurfaceView.height
        val showSize = Size(width, height)
        //
        regionMaps.values.forEach { regionExpertBean ->
            val vId = regionExpertBean.regionId
            val name = regionExpertBean.name
//            it.enable = true
            //
            //type 1-点 2-线 3-框
            when (regionExpertBean.type) {
                1 -> {
                    val pointStream = regionExpertBean.pointList[0]
                    val pointView =
                        PointHelper.getPointViewFromPointStream(pointStream, previewRotateDegree)
                    //从接口恢复---反归一化
                    val point = RegionExpertHelper.ratioPointToReal(pointView, showSize)
                    Log.e(TAG, "restoreRegionView: 恢复点vId=$vId")
                    binding.rectangleContainer.addDotView(vId, point)
//                    pointSize++
                }

                2 -> {
                    if (regionExpertBean.pointNum == 2) {
                        val pointStartStream = regionExpertBean.pointList[0]
                        val pointEndStream = regionExpertBean.pointList[1]
                        val pointStartView = PointHelper.getPointViewFromPointStream(
                            pointStartStream,
                            previewRotateDegree
                        )
                        val pointEndView = PointHelper.getPointViewFromPointStream(
                            pointEndStream,
                            previewRotateDegree
                        )
                        Log.e(
                            TAG,
                            "restoreRegionsss: pointStartStream=$pointStartStream pointEndStream=$pointEndStream"
                        )
                        Log.e(
                            TAG,
                            "restoreRegionsss: pointStartView=$pointStartView pointEndView=$pointEndView"
                        )
                        //从接口恢复---反归一化
                        val pointStart =
                            RegionExpertHelper.ratioPointToReal(pointStartView, showSize)
                        val pointEnd = RegionExpertHelper.ratioPointToReal(pointEndView, showSize)
                        Log.e(TAG, "restoreRegionView: 恢复线vId=$vId")
                        var operateTxt = LibraryProvider.getAppContext().getString(R.string.Edit)

                        binding.rectangleContainer.addLineView(
                            vId,
                            name,
                            pointStart,
                            pointEnd,
                            operateTxt
                        )
                        //add 2023-12-18
//                        thermometryPresetInfo.enableHighTmp = it.enableHighTmp
//                        thermometryPresetInfo.enableLowTmp = it.enableLowTmp
//                        thermometryPresetInfo.enableAvgTmp = it.enableAvgTmp
//                        presetBoxMap[boxViewId] = thermometryPresetInfo
//                        lineSize++
                    }
                }

                3 -> {
                    if (regionExpertBean.pointNum == 4) {
                        Log.e(
                            TAG,
                            "restoreRegionView:vId=$vId 恢复框 point0=${regionExpertBean.pointList[0]} point1=${regionExpertBean.pointList[1]} point2=${regionExpertBean.pointList[2]} point3=${regionExpertBean.pointList[3]}"
                        )
                        val pointStartStream = regionExpertBean.pointList[0] //sx sy
                        val pointEndStream = regionExpertBean.pointList[2] //ex ey
                        val pointStartView = PointHelper.getPointViewFromPointStream(
                            pointStartStream,
                            previewRotateDegree
                        )
                        val pointEndView = PointHelper.getPointViewFromPointStream(
                            pointEndStream,
                            previewRotateDegree
                        )
                        //从接口恢复---反归一化
                        val pointStart =
                            RegionExpertHelper.ratioPointToReal(pointStartView, showSize)
                        val pointEnd = RegionExpertHelper.ratioPointToReal(pointEndView, showSize)
                        Log.e(
                            TAG,
                            "restoreRegion: regionId= ${regionExpertBean.regionId} pointStartStream=$pointStartStream pointEndStream=$pointEndStream"
                        )
                        Log.e(
                            TAG,
                            "restoreRegion: regionId= ${regionExpertBean.regionId} pointStartView=$pointStartView pointEndView=$pointEndView"
                        )
                        var operateTxt = LibraryProvider.getAppContext().getString(R.string.Edit)

                        binding.rectangleContainer.addBoxView(
                            vId,
                            name,
                            pointStart,
                            pointEnd,
                            operateTxt
                        )
                        //add 2023-12-18
//                        thermometryPresetInfo.enableHighTmp = it.enableHighTmp
//                        thermometryPresetInfo.enableLowTmp = it.enableLowTmp
//                        thermometryPresetInfo.enableAvgTmp = it.enableAvgTmp
//                        presetBoxMap[boxViewId] = thermometryPresetInfo
//                        boxSize++
                    }
                }
            }
        }

    }





    private fun getImageEnhancement() {
        //获取图像增强（伪彩）信息并显示:start
        Log.d(TAG, "getImageEnhancement:paletteMode  ${imageEnhancementBean.paletteMode}")

        pseudoList.forEach {
            it.setTextColor(Color.BLACK)
        }

        when(imageEnhancementBean.paletteMode){
            1->pseudoList[0].setTextColor(Color.RED)
            2->pseudoList[1].setTextColor(Color.RED)
            11->pseudoList[2].setTextColor(Color.RED)
            12->pseudoList[3].setTextColor(Color.RED)
            else->pseudoList[imageEnhancementBean.paletteMode-9].setTextColor(Color.RED)
        }


        pseudoList.forEachIndexed { index, textView ->
            textView.setOnClickListener {
                pseudoList.forEach { view ->
                    view.setTextColor(Color.BLACK)
                }
                (it as TextView).setTextColor(Color.RED)
                when(index){
                   0->setImageEnhancement(1)
                   1->setImageEnhancement(2)
                   2->setImageEnhancement(11)
                   3->setImageEnhancement(12)
                   else->setImageEnhancement(index+9)
                }
            }

        }

        setImageEnhancement(imageEnhancementBean.paletteMode)
    }





    private fun setImageEnhancement(paletteMode: Int) {

        imageEnhancementBean.paletteMode = paletteMode
        usbModuleViewModel.imageEnhancementEx.imageEnhancement=imageEnhancementBean
        usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureEnable =
            false
        usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureWork = 0

        usbModuleViewModel.setImageEnhancementEx(usbModuleViewModel.imageEnhancementEx)

        val agcModeX=1
        val upper =
            1.0F * usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureUp / 10 - 100
        val lower =
            1.0F * usbModuleViewModel.imageEnhancementEx.imageEnhancement.wideTemperatureDown / 10 - 100
        usbPreviewManager.setAgcModeAndWideTemp(agcModeX, upper, lower)
        usbPreviewManager.setIspMode(2)
        Log.d(TAG, "setImageEnhancement: ${imageEnhancementBean.paletteMode}")
        usbPreviewManager.setPseudoColor(imageEnhancementBean.paletteMode)


    }

    //判断是否有读写权限
    private fun hasReadWritePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= 30) {//安卓10+的判断方式
            Log.d(TAG, "hasReadWritePermission: ${Environment.isExternalStorageManager()}")
            Environment.isExternalStorageManager()
        } else {//安卓10及以下的判断方式
            checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestReadWritePermission() {
        if (Build.VERSION.SDK_INT >= 30) {
            //安卓10+授权方式
            try {
                //可以跳转到具体某个app下授权
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.addCategory("android.intent.category.DEFAULT")
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                //跳转到app列表，手点击进入去授权
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                startActivity(intent)
            }
        } else {
            //安卓10及以下的授权方式
            val permissions: Array<String> = arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            ActivityCompat.requestPermissions(this, permissions, 0)
        }
    }

    private fun upgradeProgress() {
        findViewById<Button>(R.id.upgrade).postDelayed(
            {
                //获取固件升级的进度，需要在下发固件升级命令后使用
                val upgradeState = F2UsbModuleHelper.USB_GetUpgradeState()
                when (upgradeState.state) {
                    -1, 0 -> {
                        upgradeDialog.fail("升级失败，请拔插设备后重试")
                        Log.d(TAG, "UPGRADE 升级失败，请拔插设备后重试")
                        Toast.makeText(
                            this,
                            "升级失败，请拔插设备后重试",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    1 -> {
                        //更新成功
                        upgradeDialog.success("")
                        //更新成功后需要重启模组
                        usbModuleViewModel.rebootUsbModule()
                        Log.d(TAG, "UPGRADE 更新成功，重启模组")
                        Toast.makeText(
                            this,
                            "UPGRADE 更新成功，重启模组",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    2 -> {
                        //更新升级进度
                        upgradeDialog.updateProgress(upgradeState.progress)
                        Log.d(TAG, "UPGRADE 正在传输升级包: ${upgradeState.progress}")
                        upgradeProgress()
                    }

                    4 -> {
                        upgradeDialog.fail("升级写固件失败，请拔插设备后重试")
                        Log.d(TAG, "UPGRADE 升级写 Flash 失败: ${upgradeState.progress}")
                    }

                    5 -> {
                        upgradeDialog.fail("升级包类型不匹配，请拔插设备后重试")
                        Log.d(TAG, "UPGRADE 升级包类型不匹配: ${upgradeState.progress}")
                    }

                    6 -> {
                        upgradeDialog.fail("正在写固件，请勿断开设备")
                        Log.d(TAG, "UPGRADE 写 Flash: ${upgradeState.progress}")
                        upgradeProgress()
                    }

                    else -> {
                        Toast.makeText(
                            this,
                            "upgradeState $upgradeState  进度 ${upgradeState.progress}",
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.d(TAG, "UPGRADE 进度: ${upgradeState.progress}")
                        upgradeProgress()
                    }
                }
            }, 1000
        )
    }

    //将固件保存至本地
    private fun saveUpgradePackage() {
        //"0953560101" //测温6.9
        //"0953560102" //商用 红色小镜头 商用6.9 E20
        //"0953560103" //商用 红色大镜头 商用9.7 E20Plus
        //"0953560104" //测温XXXX

        val inputStream =
            assets.open("HM-TM42-10RGT_0953560103_UVC_APP_020003_20220922_FPGA_033607_0953560103.bin")

        val file = File(getExternalFilesDir("")?.absolutePath + "/UpgradePackage.bin")
        val fileOutputStream = FileOutputStream(file)

        var len: Int
        val byteArray = ByteArray(1024)

        while (inputStream.read(byteArray).also { len = it } != -1) {
            fileOutputStream.write(byteArray, 0, len)
        }
        fileOutputStream.flush()
        fileOutputStream.close()
        inputStream.close()
    }




    private fun initUsbPreviewManager(){

        //初始化并设置回调函数
        usbPreviewManager.init(
            binding.viewerSurfaceView,
            onTempCallback = { min, cen, max ->
                //温度回调（切换主线程）
                runOnUiThread {
                    val temps = String.format("min: %f   cen: %f   max: %f", min, cen, max)
                    binding.temp.text = temps
                    val maxTempChar = TmpAccuracyHelper.getAccuracyChar(max, 0, Const.moduleConfig.moduleType)
                    val minTempChar =TmpAccuracyHelper.getAccuracyChar(min, 0, Const.moduleConfig.moduleType)

                    Log.d(TAG, "initUsbPreviewManager:agc  $max $min  $maxTempChar  $minTempChar ")
                    binding.agc.setEnvTemp(
                        max,
                        min,
                        maxTempChar,
                        minTempChar,
                        usbModuleViewModel.thermometryBasic.temperatureUnit,
                        0,
                        Const.moduleConfig.moduleType
                    )
                }
            },
            onAdjustCallback = {
                //打挡片回调（切换主线程）
                runOnUiThread {
                    if (it) {
                        Log.d(TAG, "开始打挡片")
                        Toast.makeText(this, "开始打挡片", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.d(TAG, "结束打挡片")
                        Toast.makeText(this, "结束打挡片", Toast.LENGTH_SHORT).show()
                        initF2Data()
                    }
                }
            }
        )
    }
}