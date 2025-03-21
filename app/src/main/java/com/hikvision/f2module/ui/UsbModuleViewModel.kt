package com.hikvision.f2module.ui

import android.util.Log
import android.util.Size
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hik.f2module.F2UsbModuleHelper
import com.hik.library.LibraryProvider
import com.hik.library.data.SingleMutableLiveData
import com.hik.library.tool.SPTool
import com.hik.modulelib.StreamCallback
import com.hik.modulelib.UsbModuleCallback
import com.hik.modulelib.UsbModuleInfo
import com.hik.modulelib.bean.ImageEnhancementBean
import com.hik.modulelib.bean.ImageEnhancementExBean
import com.hik.modulelib.bean.ImageVideoAdjustBean
import com.hik.modulelib.bean.SystemHardwareServerBean
import com.hik.modulelib.bean.ThermometryBasicBean
import com.hik.modulelib.bean.ThermometryRegionBean
import com.hik.modulelib.bean.ThermometryRegionExpertBean
import com.hikvision.f2module.Const
import com.hikvision.f2module.model.UsbModuleType
import com.hikvision.f2module.repository.UsbModuleRepository
import com.hikvision.f2module.utils.SResult
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class UsbModuleViewModel(private val repository: UsbModuleRepository=UsbModuleRepository()) : ViewModel() {
    companion object {
        private const val TAG = "UsbModuleViewModel"

        const val AGC_RESET = "AGC_RESET"
    }


    var isPreview= ObservableBoolean(false)
    var isConnect=ObservableBoolean(false)

    //f2
    var imageVideoAdjust = ImageVideoAdjustBean()
    var thermometryBasic = ThermometryBasicBean()
    var imageEnhancement = ImageEnhancementBean()
    var imageEnhancementEx = ImageEnhancementExBean()
//    var usbModuleInfo = UsbModuleInfo()
    var thermometryRegionExpertList: List<ThermometryRegionExpertBean> = mutableListOf()

    //为了解决多次获取参数导致的同步问题
//    var thermometryRegionExpertList: CopyOnWriteArrayList<ThermometryRegionExpertBean> = CopyOnWriteArrayList()
    private val _tmpLevelSettingLoading: MutableLiveData<String> = MutableLiveData()
    val tmpLevelSettingLoading: LiveData<String> = _tmpLevelSettingLoading

    //
    val tempLevelLiveData = MutableLiveData<Int>()

    //
    private val _loading: MutableLiveData<String> = MutableLiveData()
    val loading: LiveData<String> = _loading


    fun setUsbModuleCallback(usbModuleCallback: UsbModuleCallback){
        repository.setUsbModuleCallback(usbModuleCallback)
    }

    //    private val _getUsbModuleInfo: MutableLiveData<SResult<UsbModuleInfo>> = MutableLiveData()
    private val _getUsbModuleInfo: MutableLiveData<SResult<UsbModuleInfo>> = SingleMutableLiveData()
    val getUsbModuleInfo: LiveData<SResult<UsbModuleInfo>> = _getUsbModuleInfo
    fun getUsbModuleInfo() =
        viewModelScope.launch {
            repository.getUsbModuleInfo()
                .onStart {
                    Log.d(TAG, "getUsbModuleInfo:onStart ")
//                    _loading.postValue("设备信息获取中...")
                }
                .catch {
                    Log.d(TAG, "getUsbModuleInfo: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "getUsbModuleInfo: onCompletion ")
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "getUsbModuleInfo: collectLatest ${Gson().toJson(it)}")
                    _getUsbModuleInfo.postValue(it)
                }
        }

    private val _getUsbModuleInfoPreview: MutableLiveData<SResult<UsbModuleInfo>> =
        MutableLiveData()

    //    private val _getUsbModuleInfo: MutableLiveData<SResult<UsbModuleInfo>> = SingleMutableLiveData()
    val getUsbModuleInfoPreview: LiveData<SResult<UsbModuleInfo>> = _getUsbModuleInfoPreview
    fun getUsbModuleInfoPreview() =
        viewModelScope.launch {
            repository.getUsbModuleInfo()
                .onStart {
                    Log.d(TAG, "getUsbModuleInfo:onStart ")
//                    _loading.postValue("设备信息获取中...")
                }
                .catch {
                    Log.d(TAG, "getUsbModuleInfo: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "getUsbModuleInfo: onCompletion ")
//                    _loading.postValue("")
                }
                .collectLatest {
                    //Log.d(TAG, "getUsbModuleInfo: collectLatest ${Gson().toJson(it)}")
                    _getUsbModuleInfoPreview.postValue(it)
                }
        }

    /*设置F2点和框*/
    fun changePresetBox() =
        viewModelScope.launch {
            repository.getUsbModuleInfo()
                .onStart {
                    Log.d(TAG, "getUsbModuleInfo:onStart ")
//                    _loading.postValue("设备信息获取中...")
                }
                .catch {
                    Log.d(TAG, "getUsbModuleInfo: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "getUsbModuleInfo: onCompletion ")
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "getUsbModuleInfo: collectLatest ${Gson().toJson(it)}")
                    _getUsbModuleInfo.postValue(it)
                }
        }


    //    private val _openUsbModule: MutableLiveData<SResult<String>> = MutableLiveData()
    private val _openUsbModule: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val openUsbModule: LiveData<SResult<String>> = _openUsbModule
    fun openUsbModule() =
        viewModelScope.launch {
            repository.openUsbModule()
                .onStart {
                    Log.d(TAG, "openUsbModule:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
                    _loading.postValue("设备连接中")
                }
                .catch {
                    Log.d(TAG, "openUsbModule: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "openUsbModule: onCompletion ")
//                    ProgressDialogEventTool.hide()
                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "openUsbModule: collectLatest ${Gson().toJson(it)}")
                    _openUsbModule.postValue(it)
                }
        }

    //    private val _closeUsbModule: MutableLiveData<SResult<String>> = MutableLiveData()
    private val _closeUsbModule: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val closeUsbModule: LiveData<SResult<String>> = _closeUsbModule
    fun closeUsbModule(lastUsbModuleType: UsbModuleType) =
        viewModelScope.launch {
            repository.closeUsbModule(lastUsbModuleType)
                .onStart {
                    Log.d(TAG, "closeUsbModule:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("断开连接中...")
                }
                .catch {
                    Log.d(TAG, "closeUsbModule: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "closeUsbModule: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "closeUsbModule: collectLatest ${Gson().toJson(it)}")
                    _closeUsbModule.postValue(it)
                }
        }

    //    private val _startStreamPreview: MutableLiveData<SResult<String>> = MutableLiveData()
    private val _startStreamPreview: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val startStreamPreview: LiveData<SResult<String>> = _startStreamPreview
    fun startStreamPreview(streamCallback: StreamCallback) =
        viewModelScope.launch {
            repository.startStreamPreview(streamCallback)
                .onStart {
                    Log.d(TAG, "startStreamPreview:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("预览准备中...")
                    //showPreviewLoading
                }
                .catch {
                    Log.d(TAG, "startStreamPreview: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "startStreamPreview: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "startStreamPreview: collectLatest ${Gson().toJson(it)}")
                    _startStreamPreview.postValue(it)
                }
        }

    //    private val _stopStreamPreview: MutableLiveData<SResult<String>> = MutableLiveData()
    private val _stopStreamPreview: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val stopStreamPreview: LiveData<SResult<String>> = _stopStreamPreview
    fun stopStreamPreview() =
        viewModelScope.launch {
            repository.stopStreamPreview()
                .onStart {
                    Log.d(TAG, "stopStreamPreview:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("停止预览中...")
                }
                .catch {
                    Log.d(TAG, "stopStreamPreview: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "stopStreamPreview: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "stopStreamPreview: collectLatest ${Gson().toJson(it)}")
                    _stopStreamPreview.postValue(it)
                }
        }

    private val _setManualAdjust: MutableLiveData<SResult<String>> = MutableLiveData()
    val setManualAdjust: LiveData<SResult<String>> = _setManualAdjust
    fun setManualAdjust() =
        viewModelScope.launch {
            repository.setManualAdjust()
                .onStart {
                    Log.d(TAG, "setManualAdjust:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("正在校准")
                }
                .catch {
                    Log.d(TAG, "setManualAdjust: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setManualAdjust: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
//                    _loading.postValue("校准成功！！！")
                }
                .collectLatest {
//                    Log.d(TAG, "setManualAdjust: collectLatest ${Gson().toJson(it)}")
                    _setManualAdjust.postValue(it)
                }
        }

    private val _setImageEnhancementEx: MutableLiveData<SResult<String>> = MutableLiveData()
    val setImageEnhancementEx: LiveData<SResult<String>> = _setImageEnhancementEx
    fun setImageEnhancementEx(imageEnhancementEx: ImageEnhancementExBean) =
        viewModelScope.launch {
            repository.setImageEnhancementEx(imageEnhancementEx)
                .onStart {
                    Log.d(TAG, "setImageEnhancementEx:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "setImageEnhancementEx: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setImageEnhancementEx: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "setImageEnhancementEx: collectLatest ${Gson().toJson(it)}")
                    _setImageEnhancementEx.postValue(it)
                }
        }

    private val _getImageEnhancementEx: MutableLiveData<SResult<ImageEnhancementExBean>> =
        SingleMutableLiveData()
    val getImageEnhancementEx: LiveData<SResult<ImageEnhancementExBean>> = _getImageEnhancementEx
    fun getImageEnhancementEx() = viewModelScope.launch {
        repository.getImageEnhancementEx()
            .onStart {
                Log.d(TAG, "getImageEnhancementEx:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩获取中...")
            }
            .catch {
                Log.d(TAG, "getImageEnhancementEx: catch ")
            }
            .onCompletion {
                Log.d(TAG, "getImageEnhancementEx: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                _loading.postValue("")
            }
            .collectLatest {
//                Log.d(TAG, "getImageEnhancementEx: collectLatest ${Gson().toJson(it)}")
                _getImageEnhancementEx.postValue(it)
            }
    }

    private val _setThermometryBasic: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val setThermometryBasic: LiveData<SResult<String>> = _setThermometryBasic
    fun setThermometryBasic(
        thermometryBasic: ThermometryBasicBean, logicTag: String = ""
    ) = viewModelScope.launch {
        repository.setThermometryBasic(thermometryBasic)
            .onStart {
                Log.d(TAG, "setThermometryBasic:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
                if (logicTag == "tmpLevel") {
                    val loadingTip ="操作中"
//                    _tmpLevelSettingLoading.postValue("档位切换中...")
                    _tmpLevelSettingLoading.postValue(loadingTip)
                } else {
//                    _loading.postValue("测温参数下发中...")
                }
            }
            .catch {
                Log.d(TAG, "setThermometryBasic: catch ")
            }
            .onCompletion {
                Log.d(TAG, "setThermometryBasic: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                _loading.postValue("")
                if (logicTag == "tmpLevel") {
                    _tmpLevelSettingLoading.postValue("")
                } else {
//                    _loading.postValue("")
                }
            }
            .collectLatest {
//                Log.d(TAG, "setThermometryBasic: collectLatest ${Gson().toJson(it)}")
                _setThermometryBasic.postValue(it)
            }
    }

    private val _getThermometryBasic: MutableLiveData<SResult<ThermometryBasicBean>> =
        SingleMutableLiveData()
    val getThermometryBasic: LiveData<SResult<ThermometryBasicBean>> = _getThermometryBasic
    fun getThermometryBasic() = viewModelScope.launch {
        repository.getThermometryBasic()
            .onStart {
                Log.d(TAG, "getThermometryBasic:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
            }
            .catch {
                Log.d(TAG, "getThermometryBasic: catch ")
            }
            .onCompletion {
                Log.d(TAG, "getThermometryBasic: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
            }
            .collectLatest {
//                Log.d(TAG, "getThermometryBasic: collectLatest 111 ${Gson().toJson(it)}")
                _getThermometryBasic.postValue(it)
            }
    }

    private val _getThermometryModel: MutableLiveData<SResult<Int>> = SingleMutableLiveData()
    val getThermometryModel: LiveData<SResult<Int>> = _getThermometryModel
    fun getThermometryModel() = viewModelScope.launch {
        repository.getThermometryMode()
            .onStart {
                Log.d(TAG, "getThermometryBasic:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
            }
            .catch {
                Log.d(TAG, "getThermometryBasic: catch ")
            }
            .onCompletion {
                Log.d(TAG, "getThermometryBasic: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
            }
            .collectLatest {
//                Log.d(TAG, "getThermometryBasic: collectLatest 111 ${Gson().toJson(it)}")
                _getThermometryModel.postValue(it)
            }
    }


    private val _setThermometryMode: MutableLiveData<SResult<String>> = MutableLiveData()
    val setThermometryMode: LiveData<SResult<String>> = _setThermometryMode
    fun setThermometryMode(mode: Int) =
        viewModelScope.launch {
            repository.setThermometryMode(mode)
                .onStart {
                    Log.d(TAG, "setThermometryMode:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
                }
                .catch {
                    Log.d(TAG, "setThermometryMode: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setThermometryMode: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "setThermometryMode: collectLatest ${Gson().toJson(it)}")
                    _setThermometryMode.postValue(it)
                }
        }


    private val _setThermometryRegionList: MutableLiveData<SResult<String>> = MutableLiveData()
    val setThermometryRegionList: LiveData<SResult<String>> = _setThermometryRegionList
    fun setThermometryRegionList(thermometryRegionList: List<ThermometryRegionBean>) =
        viewModelScope.launch {
            repository.setThermometryRegionList(thermometryRegionList)
                .onStart {
                    Log.d(TAG, "setThermometryRegionList:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
                }
                .catch {
                    Log.d(TAG, "setThermometryRegionList: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setThermometryRegionList: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "setThermometryRegionList: collectLatest ${Gson().toJson(it)}")
                    _setThermometryBasic.postValue(it)
                }
        }

    private val _getThermometryRegionList: MutableLiveData<SResult<List<ThermometryRegionBean>>> =
        MutableLiveData()
    val getThermometryRegionList: LiveData<SResult<List<ThermometryRegionBean>>> =
        _getThermometryRegionList

    fun getThermometryRegionList() = viewModelScope.launch {
        repository.getThermometryRegionList()
            .onStart {
                Log.d(TAG, "getThermometryRegionList:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
            }
            .catch {
                Log.d(TAG, "getThermometryRegionList: catch ")
            }
            .onCompletion {
                Log.d(TAG, "getThermometryRegionList: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
            }
            .collectLatest {
//                Log.d(TAG, "getThermometryRegionList: collectLatest ${Gson().toJson(it)}")
                _getThermometryRegionList.postValue(it)
            }
    }


    private val _setThermometryRegionExpertList: MutableLiveData<SResult<String>> =
        MutableLiveData()
    val setThermometryRegionExpertList: LiveData<SResult<String>> = _setThermometryRegionExpertList
    fun setThermometryRegionExpertList(thermometryRegionExpertList: List<ThermometryRegionExpertBean>) =
        viewModelScope.launch {
            repository.setThermometryRegionExpertList(thermometryRegionExpertList)
                .onStart {
                    Log.d(
                        TAG,
                        "setThermometryRegionExpertList:onStart ${thermometryRegionExpertList.size}"
                    )
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
                }
                .catch {
                    Log.d(TAG, "setThermometryRegionExpertList: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setThermometryRegionExpertList: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
                    _setThermometryRegionExpertList.postValue(it)
                }
        }

    private val _getThermometryRegionExpertList: MutableLiveData<SResult<List<ThermometryRegionExpertBean>>> =
        SingleMutableLiveData()
    val getThermometryRegionExpertList: LiveData<SResult<List<ThermometryRegionExpertBean>>> =
        _getThermometryRegionExpertList

    fun getThermometryRegionExpertList() = viewModelScope.launch {
        repository.getThermometryRegionExpertList()
            .onStart {
                Log.d(TAG, "getThermometryRegionExpertList:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
            }
            .catch {
                Log.d(TAG, "getThermometryRegionExpertList: catch ")
            }
            .onCompletion {
                Log.d(TAG, "getThermometryRegionExpertList: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
            }
            .collectLatest {
                _getThermometryRegionExpertList.postValue(it)
            }
    }

    private val _getThermometryRegionExpertListRefresh: MutableLiveData<SResult<List<ThermometryRegionExpertBean>>> =
        SingleMutableLiveData()
    val getThermometryRegionExpertListRefresh: LiveData<SResult<List<ThermometryRegionExpertBean>>> =
        _getThermometryRegionExpertListRefresh

    fun getThermometryRegionExpertListRefresh() = viewModelScope.launch {
        repository.getThermometryRegionExpertList()
            .onStart {
                Log.d(TAG, "getThermometryRegionExpertListRefresh:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
            }
            .catch {
                Log.d(TAG, "getThermometryRegionExpertListRefresh: catch ")
            }
            .onCompletion {
                Log.d(TAG, "getThermometryRegionExpertListRefresh: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
            }
            .collectLatest {
                _getThermometryRegionExpertListRefresh.postValue(it)
            }
    }


    private val _setImageBrightNess: MutableLiveData<SResult<String>> = MutableLiveData()
    val setImageBrightNess: LiveData<SResult<String>> = _setImageBrightNess
    fun setImageBrightNess(imageBrightNess: Int) =
        viewModelScope.launch {
            repository.setImageBrightNess(imageBrightNess)
                .onStart {
                    Log.d(TAG, "setImageBrightNess:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "setImageBrightNess: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setImageBrightNess: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "setImageBrightNess: collectLatest ${Gson().toJson(it)}")
                    _setImageBrightNess.postValue(it)
                }
        }

    private val _getImageBrightNess: MutableLiveData<SResult<Int>> = MutableLiveData()
    val getImageBrightNess: LiveData<SResult<Int>> = _getImageBrightNess
    fun getImageBrightNess() =
        viewModelScope.launch {
            repository.getImageBrightNess()
                .onStart {
                    Log.d(TAG, "setImageBrightNess:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "getImageBrightNess: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "getImageBrightNess: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "getImageBrightNess: collectLatest ${Gson().toJson(it)}")
                    _getImageBrightNess.postValue(it)
                }
        }

    private val _setImageContrast: MutableLiveData<SResult<String>> = MutableLiveData()
    val setImageContrast: LiveData<SResult<String>> = _setImageContrast
    fun setImageContrast(cntrast: Int) =
        viewModelScope.launch {
            repository.setImageContrast(cntrast)
                .onStart {
                    Log.d(TAG, "setImageContrast:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("设备连接中...")
                }
                .catch {
                    Log.d(TAG, "setImageContrast: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setImageContrast: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "setImageContrast: collectLatest ${Gson().toJson(it)}")
                    _setImageContrast.postValue(it)
                }
        }

    private val _getImageContrast: MutableLiveData<SResult<Int>> = MutableLiveData()
    val getImageContrast: LiveData<SResult<Int>> = _getImageContrast
    fun getImageContrast() =
        viewModelScope.launch {
            repository.getImageContrast()
                .onStart {
                    Log.d(TAG, "getImageContrast:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "getImageContrast: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "getImageContrast: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "getImageContrast: collectLatest ${Gson().toJson(it)}")
                    _getImageContrast.postValue(it)
                }
        }

    private val _setImageVideoAdjust: MutableLiveData<SResult<String>> = MutableLiveData()
    val setImageVideoAdjust: LiveData<SResult<String>> = _setImageVideoAdjust
    fun setImageVideoAdjust(imageVideoAdjustBean: ImageVideoAdjustBean) =
        viewModelScope.launch {
            repository.setImageVideoAdjust(imageVideoAdjustBean)
                .onStart {
                    Log.d(TAG, "setImageVideoAdjust:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "setImageVideoAdjust: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "setImageVideoAdjust: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "setImageVideoAdjust: collectLatest ${Gson().toJson(it)}")
                    _setImageVideoAdjust.postValue(it)
                }
        }

    private val _getImageVideoAdjust: MutableLiveData<SResult<ImageVideoAdjustBean>> =
        MutableLiveData()
    val getImageVideoAdjust: LiveData<SResult<ImageVideoAdjustBean>> = _getImageVideoAdjust
    fun getImageVideoAdjust() =
        viewModelScope.launch {
            repository.getImageVideoAdjust()
                .onStart {
                    Log.d(TAG, "_getImageVideoAdjust:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "_getImageVideoAdjust: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "_getImageVideoAdjust: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "_getImageVideoAdjust: collectLatest ${Gson().toJson(it)}")
                    _getImageVideoAdjust.postValue(it)
                }
        }

    private val _getSystemHardwareServer: MutableLiveData<SResult<SystemHardwareServerBean>> =
        SingleMutableLiveData()
    val getSystemHardwareServer: LiveData<SResult<SystemHardwareServerBean>> =
        _getSystemHardwareServer

    fun getSystemHardwareServer() =
        viewModelScope.launch {
            repository.getSystemHardwareServer()
                .onStart {
                    Log.d(TAG, "getSystemHardwareServer:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue("伪彩设置中...")
                }
                .catch {
                    Log.d(TAG, "getSystemHardwareServer: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "getSystemHardwareServer: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "_getImageVideoAdjust: collectLatest ${Gson().toJson(it)}")
                    _getSystemHardwareServer.postValue(it)
                }
        }

    private val _resetUSBDevice: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val resetUSBDevice: LiveData<SResult<String>> = _resetUSBDevice
    fun resetUSBDevice() =
        viewModelScope.launch {
            repository.resetUSBDevice()
                .onStart {
                    Log.d(TAG, "resetUSBDevice:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue(loadingTip)
                }
                .catch {
                    Log.d(TAG, "resetUSBDevice: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "resetUSBDevice: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "resetUSBDevice: collectLatest ${Gson().toJson(it)}")
                    _resetUSBDevice.postValue(it)
                }
        }

    private val _rebootUsbModule: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val rebootUsbModule: LiveData<SResult<String>> = _rebootUsbModule
    fun rebootUsbModule() =
        viewModelScope.launch {
            repository.rebootUsbModule()
                .onStart {
                    Log.d(TAG, "rebootUsbModule:onStart ")
//                    ProgressDialogEventTool.show("设备连接中...")
//                    _loading.postValue(loadingTip)
                }
                .catch {
                    Log.d(TAG, "rebootUsbModule: catch ")
                }
                .onCompletion {
                    Log.d(TAG, "rebootUsbModule: onCompletion ")
//                    ProgressDialogEventTool.hide()
//                    _loading.postValue("")
                }
                .collectLatest {
//                    Log.d(TAG, "resetUSBDevice: collectLatest ${Gson().toJson(it)}")
                    _rebootUsbModule.postValue(it)
                }
        }

    fun reset() {
        val isIndustryType = Const.usbModuleInfo.devType == 1
        //先执行
        F2UsbModuleHelper.USB_SetSystemReset()

        //恢复图像增强参数
        resetImageEnhancementEx()
        SPTool.putBoolean(AGC_RESET, true)

        //恢复测温基本参数
        resetThermometryBasicParam(isIndustryType)
//        SPTool.putBoolean(ShareDataManager.usbModuleInfo.serialNumber + "_alarmKey", false)
//        SPTool.putString(LibConst.alarmkey, "false")

        //恢复测温模式
        resetThermometryMode()

        //测温规则参数（人体）
        resetThermometryRegions()

        //全屏测温参数
//        resetP2pParam()

        //专家测温规则
        resetThermometryExpertRegions()
    }


    //恢复图像增强参数
    private fun resetImageEnhancementEx() {
        //F2:14-铁红2
        imageEnhancementEx.imageEnhancement.paletteMode = 14
        imageEnhancementEx.imageEnhancement.highLightMode = 0
        imageEnhancementEx.imageEnhancement.birdWatchingMode = 0

        //false 时候 wideTemperatureWork、wideTemperatureUp、wideTemperatureDown 的值会被忽略
        imageEnhancementEx.imageEnhancement.wideTemperatureEnable = false
        imageEnhancementEx.imageEnhancement.wideTemperatureWork = 0
//        imageEnhancementEx.imageEnhancement.wideTemperatureUp = ((30F + 100) * 10).toInt()
//        imageEnhancementEx.imageEnhancement.wideTemperatureDown = ((35F + 100) * 10).toInt()

        setImageEnhancementEx(imageEnhancementEx)
    }

    //恢复测温基本参数

    @Deprecated("")
    private fun resetThermometryBasicParam(isIndustryType: Boolean) {
        //change 2022-10-22
        thermometryBasic.enableCenterTem = false
//        thermometryBasic.enableCenterTem = true
        thermometryBasic.enableHighTem = true

        thermometryBasic.enableLowTem = false
        thermometryBasic.enableAvgTem = false

        //thermometryBasic.reflectiveTemp = true
        //thermometryBasic.reflectiveEnable = true

        //测温范围: 1- 30~45[人体]  2- -20~150  3- 0~400
        //F2不支持1 ；2是高增益挡位对应F2测温一档；3是低增益挡位对应F2测温二档
        thermometryBasic.temperatureRange = 2 //一档 2 二档 3

        //F2 温度单位: 1 - 摄氏温度;2 - 华氏温度;3 - 开尔文温度
//        thermometryBasic.temperatureUnit = 1

        val defEmissivity = if (isIndustryType) "0.97" else "0.98"
        val emissivity = (defEmissivity.toFloat() * 100).toInt().toString()
        thermometryBasic.emissivity = emissivity

        val defDistance = if (isIndustryType) "1.50" else "1.00"
        val distance = (defDistance.toFloat() * 100).toInt().toString()
        thermometryBasic.distance = distance

        val defAlert = "37.0"
        val alert = (defAlert.toFloat() * 100 + 10).toInt().toString()
        thermometryBasic.alert = alert
        //
        /*var enableCenterTem: Boolean = false,
        var enableHighTem: Boolean = false,
        var enableLowTem: Boolean = false,
        var enableAvgTem: Boolean = false,
        var reflectiveTemp: String = "0.00",
        var reflectiveEnable: Boolean = false,
        //测温范围: 1- 30~45[人体]  2- -20~150  3- 0~400
        var temperatureRange: Int = 0,
        //温度单位: 1 - 摄氏温度;2 - 华氏温度;3 - 开尔文温度
        var temperatureUnit: Int = 1,
        //发射率: 0.01~1(精确到小数点后两位), 传输时实际值 * 100换算成整数
        var emissivity: String = "0.00",
        //距离: 0.3-2m（协议传输中约定以cm作为单位传输, 精确到小数点后1位）
        var distance: String = "0.00",
        //预警温度。实际值范围：[-20,400] °C。成员值= (实际值 + 100) × 10
        var alert: String = "0.00",
        //报警温度。实际值范围：[-20,400] °C。成员值= (实际值 + 100) × 10
        var alarm: String = "0.00",
        var alarmEnable: Boolean = false*/
//        setThermometryBasi(thermometryBasic)
    }

    //恢复测温模式
    private fun resetThermometryMode() {
        //测温模式: 1-普通; 2-专家
//        setThermometryMode(1)
        //2022-10-21 固定写死 专家
        setThermometryMode(2)
    }

    //测温规则参数
    private fun resetThermometryRegions() {
        val list = mutableListOf<ThermometryRegionBean>()
        setThermometryRegionList(list)
    }

    //全屏测温参数
    private fun resetP2pParam() {
        /* no-op */
    }

    //专家测温规则
    private fun resetThermometryExpertRegions() {
        thermometryRegionExpertList.forEach { thermometryRegionExpert ->
            //全部置 false
            thermometryRegionExpert.enable = false
        }
        Log.e(TAG, "setThermometryRegionExpertList: 01 clear")
        setThermometryRegionExpertList(thermometryRegionExpertList)
    }

    private val _saveOfflinePicFileF1: MutableLiveData<SResult<String>> = SingleMutableLiveData()
    val saveOfflinePicFileF1: LiveData<SResult<String>> = _saveOfflinePicFileF1
    fun saveOfflinePicFileF1(
        photoFilePath: String,
        photoThumbnailsFilePath: String,
        offlinePicFirBytes: ByteArray,
        offlinePicVisBytes: ByteArray,
        visSize: Size,
        offlinePicYQKInfoBytes: ByteArray
    ) {
        viewModelScope.launch {
            repository.saveOfflinePicFileF1(
                photoFilePath,
                photoThumbnailsFilePath,
                offlinePicFirBytes,
                offlinePicVisBytes,
                visSize,
                offlinePicYQKInfoBytes
            ).onStart {
//                _loading.postValue(true)
            }.catch {

            }.onCompletion {
//                _loading.postValue(false)
            }.collectLatest {
                _saveOfflinePicFileF1.postValue(it)
            }
        }
    }
}