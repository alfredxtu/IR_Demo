package com.hikvision.f2module.utils

sealed class SResult<out T> {
    data class Success<out T>(val msg: String, val data: T) : SResult<T>()
    data class Error(val code: Int, val msg: String) : SResult<Nothing>()
    object Loading : SResult<Nothing>()

    //    data class Loading(val isLoading: Boolean) : SResult<Nothing>()
    object Unauthorized : SResult<Nothing>()
//    data class DeviceInited<out T>(val msg: String, val data: T) : SResult<T>()
}