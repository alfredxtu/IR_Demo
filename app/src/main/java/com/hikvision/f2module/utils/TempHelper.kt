package com.hikvision.f2module.utils

import android.util.Log
import com.hik.library.LibraryProvider
import com.hikvision.f2module.model.TempUnitCode
import java.math.BigDecimal

/**
 * Created by zhufangquan on 2023/4/23.
 */
object TempHelper {
    private const val TAG = "TempHelper"

    //emissivity --> f2Emissivity
    fun getF2Emissivity(emissivity: String): String {
        val f2Emissivity = (emissivity.toFloat()) * 100
        Log.e(TAG, "emissivity --> f2Emissivity: $emissivity 转成 $f2Emissivity")
        return f2Emissivity.toInt().toString() //API 只支持整形
    }

    //f2Emissivity --> emissivity
    fun getEmissivity(f2Emissivity: String): String {
        val emissivity = f2Emissivity.toFloat() / 100
        Log.e(TAG, "f2Emissivity --> emissivity: $f2Emissivity 转成 $emissivity")
        return emissivity.toString()
    }

    //distance --> f2Distance
    fun getF2Distance(distance: String): String {
        val f2Distance = distance.toFloat() * 100
        Log.e(TAG, "distance --> distanceForApi: $distance 转成 $f2Distance")
        return f2Distance.toInt().toString() //API 只支持整形
    }

    //f2Distance --> distance
    fun getDistance(f2Distance: String): String {
        val distance = f2Distance.toFloat() / 100
        Log.e(TAG, "f2Distance --> distance: $f2Distance 转成 $distance")
        return distance.toString()
    }

    //alarmTemp --> f2AlarmTemp
    fun getF2AlarmTemp(alarmTemp: String): String {
        val f2AlarmTemp = (alarmTemp.toFloat() + 100) * 10
        Log.e(TAG, "alarmTemp --> f2AlarmTemp: $alarmTemp 转成 $f2AlarmTemp")
        return f2AlarmTemp.toInt().toString() //API 只支持整形
    }

    //f2AlarmTemp --> alarmTemp
    fun getAlarmTemp(f2AlarmTemp: String): String {
        var alarmTemp = f2AlarmTemp.toFloat() / 10 - 100
        alarmTemp = BigDecimal(alarmTemp.toString()).setScale(1, BigDecimal.ROUND_HALF_UP).toFloat()
        Log.e(TAG, "f2AlarmTemp --> alarmTemp: $f2AlarmTemp 转成 $alarmTemp")
        return alarmTemp.toString()
    }

    //其他温度单位的温度值 --> 摄氏度的温度值
    fun getAlarmTemp_C(alarmTemp: String, tempUnitCode: Int): String {
        var alarmTemp_C = alarmTemp.toFloat()
        when (tempUnitCode) {
            TempUnitCode.CELSIUS -> {
                alarmTemp_C = alarmTemp_C
            }
            TempUnitCode.FAHRENHEIT -> {
                alarmTemp_C = (alarmTemp_C - 32) / 1.8F
            }
            TempUnitCode.KELVIN -> {
                alarmTemp_C = alarmTemp_C - 273.15F
            }
        }
        Log.e(TAG, "getAlarmTemp_C: $alarmTemp ${getTempUnit(tempUnitCode)} 转成 $alarmTemp_C ℃")
        return alarmTemp_C.toString()
    }

    //摄氏度的温度值 --> 其他温度单位的温度值
    fun getAlarmTemp_U(alarmTemp_C: String, tempUnitCode: Int): String {
        var alarmTemp = alarmTemp_C.toFloat()
        //摄氏度的温度值转成摄氏度的温度值
        when (tempUnitCode) {
            TempUnitCode.CELSIUS -> {
                alarmTemp = alarmTemp
            }
            TempUnitCode.FAHRENHEIT -> {
                alarmTemp = alarmTemp * 1.8F + 32
            }
            TempUnitCode.KELVIN -> {
                alarmTemp = alarmTemp + 273.15F
            }
        }
        Log.e(TAG, "getAlarmTemp: $alarmTemp_C ℃ 转成 $alarmTemp_C ${getTempUnit(tempUnitCode)}")
        alarmTemp = BigDecimal(alarmTemp.toString()).setScale(1, BigDecimal.ROUND_HALF_UP).toFloat()
        return alarmTemp.toString()
    }

    fun getTempUnit(tempUnitCode: Int): String {
        val tempUnit = when (tempUnitCode) {
            TempUnitCode.CELSIUS -> "℃"
            TempUnitCode.FAHRENHEIT -> "°F"
            TempUnitCode.KELVIN -> "K"
            else -> ""
        }
        return tempUnit
    }





}