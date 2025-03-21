package com.hikvision.f2module

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.hardware.camera2.*
import android.hardware.camera2.CameraCaptureSession.CaptureCallback
import android.hardware.camera2.CameraCaptureSession.StateCallback
import android.util.Log
import android.util.Range
import android.view.Surface
import android.view.TextureView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * @Author:   Wu Youliang
 * @Create:   2022/10/17  10:13
 * @Company:  Hangzhou HikVision CO.,LTD.
 */

class VisibleLightManager(
    private val activity: FragmentActivity
) {

    companion object {
        const val TAG = "VisibleLightManager"
    }

    private val camera2LifecycleObserver = object : DefaultLifecycleObserver {

        override fun onCreate(owner: LifecycleOwner) {
            super.onCreate(owner)
            Log.d(TAG, "onCreate")
        }

        override fun onResume(owner: LifecycleOwner) {
            super.onResume(owner)
            Log.d(TAG, "onResume")

        }

        override fun onPause(owner: LifecycleOwner) {
            super.onPause(owner)
            Log.d(TAG, "onPause")
        }

        override fun onDestroy(owner: LifecycleOwner) {
            super.onDestroy(owner)
            Log.d(TAG, "onDestroy")
            closeCamera()
        }
    }

    private lateinit var permissionARLauncher: ActivityResultLauncher<String>
    private lateinit var cameraManager: CameraManager
    private lateinit var surfaceView: TextureView

    private lateinit var cameraId: String
    private  var cameraDevice: CameraDevice?=null
    private lateinit var session: CameraCaptureSession
    private lateinit var request: CaptureRequest

    @SuppressLint("MissingPermission")
    fun init(surfaceView: TextureView, cameraId: String = "0") {
        this.surfaceView = surfaceView
        this.cameraId = cameraId
        this.cameraManager = activity.getSystemService(CameraManager::class.java)
        permissionARLauncher = activity.registerForActivityResult(RequestPermission()) {
            if (it) {
                Log.d(TAG, "授权成功,打开相机")
                cameraManager.openCamera(cameraId, cameraDeviceStateCallback, null)
            } else {
                Log.d(TAG, "相机权限被拒绝")
            }
        }
        activity.lifecycle.addObserver(camera2LifecycleObserver)
    }

    fun openCamera() {
        if (ActivityCompat.checkSelfPermission(
                activity,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "相机权限已授权,打开相机")
            cameraManager.openCamera(cameraId, cameraDeviceStateCallback, null)
        } else {
            Log.d(TAG, "相机权限未授权,申请权限")
            permissionARLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    //相机状态回调
    private val cameraDeviceStateCallback = object : CameraDevice.StateCallback() {
        override fun onOpened(cameraDevice: CameraDevice) {
            Log.d(TAG, "onOpened： 打开摄像头")
            this@VisibleLightManager.cameraDevice = cameraDevice
            val outputs = mutableListOf<Surface>()
            //添加 视频流数据的 输出对象 outputs
            outputs.add(Surface(surfaceView.surfaceTexture))

            //创建拍摄会话
            cameraDevice.createCaptureSession(outputs, cameraCaptureSessionStateCallback, null)
        }

        override fun onDisconnected(p0: CameraDevice) {
            Log.d(TAG, "onDisconnected")
        }

        override fun onError(p0: CameraDevice, p1: Int) {
            Log.d(TAG, "onError: ")
        }
    }

    //相机拍摄会话的状态回调
    private val cameraCaptureSessionStateCallback = object : StateCallback() {
        override fun onConfigured(session: CameraCaptureSession) {
            Log.d(TAG, "onConfigured： 会话配置成功")
            this@VisibleLightManager.session = session

            //创建拍摄请求
            val builder = cameraDevice?.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            builder?.let {
                // 自动对焦
                builder.set(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE
                )
                // 自动曝光
                builder.set(
                    CaptureRequest.CONTROL_AE_MODE,
                    CaptureRequest.CONTROL_AE_MODE_ON_AUTO_FLASH
                )
                // fps:具体要看摄像头支持哪些fps范围
                builder.set(
                    CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
                    Range.create(60, 60)
                )
                // 裁剪
                /*builder.set(
                    CaptureRequest.SCALER_CROP_REGION,
                    Rect(0, 0, 2000, 3000)
                )*/
                builder.addTarget(Surface(surfaceView.surfaceTexture))
                request = builder.build()

                //发送 重复的（预览，需要连续不断的数据） 请求
                session.setRepeatingRequest(request, cameraCaptureSessionCaptureCallback, null)
            }

        }

        override fun onConfigureFailed(p0: CameraCaptureSession) {
            Log.d(TAG, "onConfigureFailed： 会话请求失败")
        }
    }

    //拍摄回调
    private val cameraCaptureSessionCaptureCallback = object : CaptureCallback() {
        override fun onCaptureCompleted(
            session: CameraCaptureSession,
            request: CaptureRequest,
            result: TotalCaptureResult
        ) {
            super.onCaptureCompleted(session, request, result)
            Log.d(TAG, "完成可见光一帧拍摄: ${this@VisibleLightManager.request == request}")
        }
    }

    fun closeCamera() {
        cameraDevice?.close()

    }
}