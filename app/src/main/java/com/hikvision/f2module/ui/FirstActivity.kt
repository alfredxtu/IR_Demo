package com.hikvision.f2module.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import androidx.databinding.Observable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModelProvider
import com.hik.library.LibraryProvider
import com.hik.library.tool.BIOTool
import com.hik.library.tool.LESTool
import com.hik.modulelib.UsbModuleCallback
import com.hik.modulelib.helper.UsbDeviceHelper
import com.hik.modulelib.manager.UsbPermissionManager
import com.hik.viewercommon.data.device.api.callback.F2ModuleStreamCallback
import com.hikvision.f2module.Const
import com.hikvision.f2module.Const.dealParam
import com.hikvision.f2module.UsbPreviewManager
import com.hikvision.f2module.UsbPreviewManager.Companion
import com.hikvision.f2module.databinding.ActivityFirstBinding
import com.hikvision.f2module.databinding.ActivityMainBinding
import com.hikvision.f2module.ui.MainActivity.Companion.TAG
import com.hikvision.f2module.utils.SResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class FirstActivity:AppCompatActivity() {
    companion object{
        private const val TAG = "FirstActivity"
    }

    private lateinit var binding:ActivityFirstBinding
    private val viewModel:UsbModuleViewModel by lazy {
        ViewModelProvider(this).get(UsbModuleViewModel::class.java)
    }


    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>

    private val usbPermissionManager=object : UsbPermissionManager(this@FirstActivity){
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
                    viewModel.closeUsbModule(Const.lastUsbModuleType)
                    viewModel.isConnect.set(false)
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
            viewModel.openUsbModule()
        }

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
            viewModel.getUsbModuleInfo()
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding= ActivityFirstBinding.inflate(layoutInflater)
        binding.lifecycleOwner=this
        binding.item=viewModel
        setContentView(binding.root)

        initObserver()

        viewModel.setUsbModuleCallback(usbModuleCallback)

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

        binding.preview.setOnClickListener{
            if (viewModel.isConnect.get()){
                preview()
            }else{
                Toast.makeText(this, "设备未连接", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tryConnect.setOnClickListener {
            if (viewModel.isConnect.get()){
                Toast.makeText(this, "设备已连接", Toast.LENGTH_SHORT).show()
            }else{
                Toast.makeText(this, "搜索设备", Toast.LENGTH_SHORT).show()
                requestCameraPermission()
            }

        }

        initTSRModel()


    }
    private fun initTSRModel(){
        CoroutineScope(Dispatchers.IO).launch {
            val tsrRealtimeModelPathF0 = Const.copyTSRModel(Const.TSR_REALTIME_MODEL_NAME_F0)
            Const.tsrRealtimeModelPathF0 = tsrRealtimeModelPathF0
            withContext(Dispatchers.Main){
                Toast.makeText(this@FirstActivity, "F0 TSR初始化完成  ${Const.tsrRealtimeModelPathF0}", Toast.LENGTH_SHORT).show()
            }
        }


    }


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


    private fun initObserver(){
        viewModel.getUsbModuleInfo.observe(this){
            Log.d(TAG, "initObserver: $it")
            when(it){
                is SResult.Success->{
                    dealParam(it.data)
                    viewModel.isConnect.set(true)
                    preview()
                }
                is SResult.Error->{
                    viewModel.isConnect.set(false)
                }
                is SResult.Loading->{}
                SResult.Unauthorized -> {}
            }
        }

        viewModel.openUsbModule.observe(this){
            Log.d(TAG, "initObserver: $it")
        }
    }

    private fun preview(){
        Intent(this,MainActivity::class.java).let {
            startActivity(it)
        }
    }
}