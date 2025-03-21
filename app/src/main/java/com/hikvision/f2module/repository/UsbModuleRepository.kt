package com.hikvision.f2module.repository

import android.util.Log
import android.util.Size
import com.hik.modulelib.StreamCallback
import com.hik.modulelib.UsbModuleApi
import com.hik.modulelib.UsbModuleCallback
import com.hik.modulelib.bean.ImageEnhancementExBean
import com.hik.modulelib.bean.ImageVideoAdjustBean
import com.hik.modulelib.bean.ThermometryBasicBean
import com.hik.modulelib.bean.ThermometryRegionBean
import com.hik.modulelib.bean.ThermometryRegionExpertBean
import com.hik.viewercommon.data.device.api.F1UsbModuleApi
import com.hik.viewercommon.data.device.api.F2UsbModuleApi
import com.hikvision.f2module.Const
import com.hikvision.f2module.model.UsbModuleType
import com.hikvision.f2module.utils.ExceptionHelper
import com.hikvision.f2module.utils.SResult
import com.hikvision.f2module.utils.saveFile
import com.hikvision.f2module.utils.saveOfflineThumbnailFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class UsbModuleRepository() {
    companion object {
        private const val TAG = "UsbModuleRepository"
    }

    private var usbModuleCallback: UsbModuleCallback?=null

    private val api: UsbModuleApi
        get() = getApi(Const.checkUsbModuleType())

    private fun getApi(usbModuleType: UsbModuleType): UsbModuleApi {
        return when (usbModuleType) {
            UsbModuleType.F1 -> {
                F1UsbModuleApi().also { it.init(usbModuleCallback) }
            }

            UsbModuleType.F2 -> {
                F2UsbModuleApi().also { it.init(usbModuleCallback) }
            }

            else -> {
                Log.e(TAG, "checkUsbModuleType is NoneUsbModuleApi !!!------------------------")
                NoneUsbModuleApi()
            }
        }
    }

    fun setUsbModuleCallback(usbModuleCallback: UsbModuleCallback){
        this.usbModuleCallback=usbModuleCallback
    }

    suspend fun openUsbModule() = flow {
        emit(SResult.Loading)
        try {
            val result = api.openUsbModule()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun closeUsbModule(usbModuleType: UsbModuleType) = flow {
        emit(SResult.Loading)
        try {
//            val result = api.closeUsbModule()
            val result = getApi(usbModuleType).closeUsbModule()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun startStreamPreview(streamCallback: StreamCallback) = flow {
        emit(SResult.Loading)
        try {
            val result = api.startStreamPreview(streamCallback)
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun stopStreamPreview() = flow {
        emit(SResult.Loading)
        try {
            val result = api.stopStreamPreview()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getUsbModuleInfo() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getUsbModuleInfo()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)


    suspend fun setManualAdjust() = flow {
        emit(SResult.Loading)
        try {
            val result = api.setManualAdjust()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)


    suspend fun setImageEnhancementEx(imageEnhancementEx: ImageEnhancementExBean) = flow {
        emit(SResult.Loading)
        try {
            val result = api.setImageEnhancementEx(imageEnhancementEx)
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getImageEnhancementEx() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getImageEnhancementEx()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun setThermometryBasic(thermometryBasic: ThermometryBasicBean) = flow {
        emit(SResult.Loading)
        try {
            val result = api.setThermometryBasic(thermometryBasic)
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getThermometryBasic() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getThermometryBasic()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)


    suspend fun getThermometryMode() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getThermometryMode()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun setThermometryMode(mode: Int) =
        flow {
            emit(SResult.Loading)
            try {
                val result = api.setThermometryMode(mode)
                when (result.code) {
                    1 -> SResult.Success(result.message, result.data)
                    else -> SResult.Error(result.code, result.message)
                }.also {
                    emit(it)
                }
            } catch (e: Exception) {
//            e.printStackTrace()
                val handle = ExceptionHelper.handle(e)
                emit(SResult.Error(handle.first, handle.second))
            }
        }.flowOn(Dispatchers.IO)

    suspend fun setThermometryRegionList(thermometryRegionList: List<ThermometryRegionBean>) =
        flow {
            emit(SResult.Loading)
            try {
                val result = api.setThermometryRegionList(thermometryRegionList)
                when (result.code) {
                    1 -> SResult.Success(result.message, result.data)
                    else -> SResult.Error(result.code, result.message)
                }.also {
                    emit(it)
                }
            } catch (e: Exception) {
//            e.printStackTrace()
                val handle = ExceptionHelper.handle(e)
                emit(SResult.Error(handle.first, handle.second))
            }
        }.flowOn(Dispatchers.IO)

    suspend fun getThermometryRegionList() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getThermometryRegionList()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun setThermometryRegionExpertList(thermometryRegionList: List<ThermometryRegionExpertBean>) =
        flow {
            emit(SResult.Loading)
            try {
                val result = api.setThermometryRegionExpertList(thermometryRegionList)
                when (result.code) {
                    1 -> SResult.Success(result.message, result.data)
                    else -> SResult.Error(result.code, result.message)
                }.also {
                    emit(it)
                }
            } catch (e: Exception) {
//            e.printStackTrace()
                val handle = ExceptionHelper.handle(e)
                emit(SResult.Error(handle.first, handle.second))
            }
        }.flowOn(Dispatchers.IO)

    suspend fun getThermometryRegionExpertList() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getThermometryRegionExpertList()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun setImageBrightNess(brightness: Int) = flow {
        emit(SResult.Loading)
        try {
            val result = api.setImageBrightNess(brightness)
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getImageBrightNess() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getImageBrightNess()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun setImageContrast(contrast: Int) = flow {
        emit(SResult.Loading)
        try {
            val result = api.setImageContrast(contrast)
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getImageContrast() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getImageContrast()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun setImageVideoAdjust(imageVideoAdjustBean: ImageVideoAdjustBean) = flow {
        emit(SResult.Loading)
        try {
            val result = api.setImageVideoAdjust(imageVideoAdjustBean)
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getImageVideoAdjust() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getImageVideoAdjust()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getSystemHardwareServer() = flow {
        emit(SResult.Loading)
        try {
            val result = api.getSystemHardwareServer()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun resetUSBDevice() = flow {
        emit(SResult.Loading)
        try {
            val result = api.resetUsbModule()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun rebootUsbModule() = flow {
        emit(SResult.Loading)
        try {
            val result = api.rebootUsbModule()
            when (result.code) {
                1 -> SResult.Success(result.message, result.data)
                else -> SResult.Error(result.code, result.message)
            }.also {
                emit(it)
            }
        } catch (e: Exception) {
//            e.printStackTrace()
            val handle = ExceptionHelper.handle(e)
            emit(SResult.Error(handle.first, handle.second))
        }
    }.flowOn(Dispatchers.IO)


    suspend fun saveOfflinePicFileF1(
        pictureFilePath: String,
        photoThumbnailsFilePath: String,
        offlinePicFirBytes: ByteArray,
        offlinePicVisBytes: ByteArray,
        visSize: Size,
        offlinePicYQKInfoBytes: ByteArray
    ) = flow {
        try {
            //0 保存热图的缩略图-从热图抓图回调中取
            //直接保存JPG图 jpeg-data -> jpeg-file
            val result = saveOfflineThumbnailFile(
                filePath = photoThumbnailsFilePath,
                offlineThumbnail = offlinePicFirBytes,
                offlineThumbnailLen = offlinePicFirBytes.size
            )
            //offlinePicRE、offlinePicKJG、offlinePicYQKInfo 三个流数据写到一个文件里
            //1 保存热图-热成像图-从热图抓图中取
            //直接保存JPG图 jpeg-data -> jpeg-file
            val result1 = saveFile(
                byteArray = offlinePicFirBytes,
                byteArrayLen = offlinePicFirBytes.size,
                filePath = pictureFilePath,
                isAppend = false
            )
            //2 保存可见光
            var result2 = false
            if (offlinePicVisBytes.isNotEmpty()) {
//                result2=  saveYuvImageToJPEG(
//                    imageByteArray = offlinePicVisBytes,
//                    imageSize = visSize,
//                    filePath = pictureFilePath,
//                    isAppend = true
//                )
                result2 = saveFile(
                    byteArray = offlinePicVisBytes,
                    byteArrayLen = offlinePicVisBytes.size,
                    filePath = pictureFilePath,
                    isAppend = true
                )
            }
            //3 保存引擎库返回信息
            val result3 = saveFile(
                byteArray = offlinePicYQKInfoBytes,
                byteArrayLen = offlinePicYQKInfoBytes.size,
                filePath = pictureFilePath,
                isAppend = true
            )
            if (!result) {
                Log.e(TAG, "saveOfflinePicFileF1: result is false ")
                emit(SResult.Error(-99, "result is false"))
            }
            if (!result1) {
                Log.e(TAG, "saveOfflinePicFileF1: result1 is false ")
                emit(SResult.Error(-1, "result1 is false"))
            }
            if (!result2) {
                Log.e(TAG, "saveOfflinePicFileF1: result2 is false ")
                emit(SResult.Error(-2, "result2 is false"))
            }
            if (!result3) {
                Log.e(TAG, "saveOfflinePicFileF1: result3 is false ")
                emit(SResult.Error(-3, "result3 is false"))
            }
            emit(SResult.Success("saveOfflinePicFileF1 success", pictureFilePath))
        } catch (e: Exception) {
            emit(SResult.Error(-100, e.message ?: ""))
        }
    }.flowOn(Dispatchers.IO)

}