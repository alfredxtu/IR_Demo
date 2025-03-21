package com.hikvision.f2module.utils

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Created by zhufangquan on 2022/11/3.
 *  高温超出量程 2%~5% 以内时，在温度前显示“~”，超出量程 5% 以上时，在温度前显示“>”，并且温度不再变化。 其中，高温超出量程值计算时，在计算结果基础上，选择最近的且是 5 的倍数的值
 * 低温超出量程 5~10℃ 以内时，在温度前显示“~”，超出量程 10℃ 以上时，在温度前显示“<”，并且温度不再变化。
 *
 *        highFivePercentLimitTemp =  highTemp + getUpToFive(temp: highTemp * 0.05)
 *    highTwoPercentLimitTemp = highTemp + getUpToFive(temp: highTemp * 0.02)
 *        lowFiveDegreesLimitTemp = lowTemp - 5
 *    lowTenDegreesLimitTemp = lowTemp - 10
 *
 *        如果  t >  highFivePercentLimitTemp ，那么 ts = “> highFivePercentLimitTemp”;
 *        如果  highTwoPercentLimitTemp <  t  <=  highFivePercentLimitTemp ，那么 ts = “~ t”;
 *        如果  lowFiveDegreesLimitTemp <=  t <=  highTwoPercentLimitTemp ，那么 ts = “ t”;
 *        如果  lowTenDegreesLimitTemp <=  t <  lowFiveDegreesLimitTemp ，那么 ts = “~ t”;
 *        如果    t < lowTenDegreesLimitTemp ，那么 ts = “< lowTenDegreesLimitTemp”;
 *
 */
object TmpAccuracyHelper {

    /**
     * 传入 tmp 都是摄氏度℃的温度值
     */
    fun getAccuracyChar(tmp: Float, tmpLevelCode: Int, moduleType: ModuleType): Char {
        val isF23 = moduleType == ModuleType.F2ModuleType.F23
        val isF2V2 = moduleType == ModuleType.F2ModuleType.F2V2
        val isF0 = moduleType == ModuleType.F2ModuleType.F0
        //
        var accuracy = '+'
        if (tmpLevelCode == 2) {
            //一档 -20～150
            accuracy = when {
                tmp < -25 && tmp >= -30 -> '~'
                tmp < -30 -> '<'
                tmp > 153 && tmp <= 160 -> '~'
                tmp > 160 -> '>'
                else -> '+'
            }
        } else if (tmpLevelCode == 3) {
            //F2 二档 100～350
            //============= add 2023-9-13 =============
            //F23 二档 100～650
            if (isF23) {
                return when {
                    tmp < 95 && tmp >= -30 -> '~'
                    tmp < -30 -> '<'
                    tmp > 663 && tmp <= 685 -> '~'
                    tmp > 685 -> '>'
                    else -> '+'
                }
            }
            //============= add 2023-9-13 =============
            //============= add 2024-6-4 =============
            //F2V2 isF0 二档 100～400
            if (isF2V2 || isF0) {
                return when {
                    tmp < 95 && tmp >= -30 -> '~'
                    tmp < -30 -> '<'
                    tmp > 408 && tmp <= 420 -> '~'
                    tmp > 420 -> '>'
                    else -> '+'
                }
            }
            //============= add 2024-6-4 =============
            accuracy = when {
                tmp < 95 && tmp >= -30 -> '~'
                tmp < -30 -> '<'
                tmp > 357 && tmp <= 370 -> '~'
                tmp > 370 -> '>'
                else -> '+'
            }
        }
        return accuracy
    }


    /**
     * 传入 tmp 都是摄氏度℃的温度值
     */
    fun getAccuracy(tmp: Float, tmpLevelCode: Int, moduleType: ModuleType): Byte {
        return getAccuracyChar(tmp, tmpLevelCode, moduleType).code.toByte()
    }

    /**
     * 传入 tmp 都是摄氏度℃的温度值
     */
    fun getTmpShowFix(tmp: Float, tmpLevelCode: Int, moduleType: ModuleType): Float {
        val isF23 = moduleType == ModuleType.F2ModuleType.F23
        val isF2V2 = moduleType == ModuleType.F2ModuleType.F2V2
        val isF0 = moduleType == ModuleType.F2ModuleType.F0
        //
        var newTmp = tmp
        if (tmpLevelCode == 2) {
            //一档 -20～150
            newTmp = when {
                tmp < -25 && tmp >= -30 -> tmp
                tmp < -30 -> -30F
                tmp > 153 && tmp <= 160 -> tmp
                tmp > 160 -> 160F
                else -> tmp
            }
        } else if (tmpLevelCode == 3) {
            //F2 二档 100～350
            //============= add 2023-9-13 =============
            //F23 二档 100～650
            if (isF23) {
                return when {
                    tmp < 95 && tmp >= -30 -> tmp
                    tmp < -30 -> -30F
                    tmp > 663 && tmp <= 685 -> tmp
                    tmp > 685 -> 685F
                    else -> tmp
                }
            }
            //============= add 2023-9-13 =============
            //============= add 2024-6-4 =============
            //F2V2 F0 二档 100～400
            if (isF2V2 || isF0) {
                return when {
                    tmp < 95 && tmp >= -30 -> tmp
                    tmp < -30 -> -30F
                    tmp > 408 && tmp <= 420 -> tmp
                    tmp > 420 -> 420F
                    else -> tmp
                }
            }
            //============= add 2024-6-4 =============
            newTmp = when {
                tmp < 95 && tmp >= -30 -> tmp
                tmp < -30 -> -30F
                tmp > 357 && tmp <= 370 -> tmp
                tmp > 370 -> 370F
                else -> tmp
            }
        }
        return newTmp
    }

    /**
     * 传入 tmp 都是摄氏度℃的温度值
     */
    private fun getAccuracyAuto(isIndustryType: Boolean, tmp: Float): Byte {
        var accuracy = '+'
        if (isIndustryType) {
            /**
             * 工业型号（-20~350）
            1、用户打开最高温、最低温测温。
            2、预览界面左上角显示当前测量温度。
            3、温度在-25~360℃：温度正常显示
            温度在-30~-25℃：温度值前加~，如“~-27.0℃”
            温度在小于-30℃：温度值显示为“<-30.0℃”
            温度在360~370℃：温度值前加~，如“~363.0℃”
            温度在大于370℃：温度值显示为“>370.0℃”
             */
            accuracy = when {
                tmp < -25 && tmp >= -30 -> '~'
                tmp < -30 -> '<'
                tmp > 360 && tmp <= 370 -> '~'
                tmp > 370 -> '>'
                else -> '+'
            }
        } else {
            /**
             * 人体的的话0-100之间没有符号；0~-5或100~105，显示~；小于-5显示<；大于105显示>
             */
            accuracy = when {
                tmp < 0 && tmp >= -5 -> '~'
                tmp < -5 -> '<'
                tmp > 100 && tmp <= 105 -> '~'
                tmp > 105 -> '>'
                else -> '+'
            }
        }

        return accuracy.code.toByte()
    }

    /**
     * 传入 tmp 都是摄氏度℃的温度值
     */
    private fun getTmpShowFixAuto(isIndustryType: Boolean, tmp: Float): Float {
        var newTmp = tmp
        if (isIndustryType) {
            /**
             * 工业型号（-20~350）
            1、用户打开最高温、最低温测温。
            2、预览界面左上角显示当前测量温度。
            3、温度在-25~360℃：温度正常显示
            温度在-30~-25℃：温度值前加~，如“~-27.0℃”
            温度在小于-30℃：温度值显示为“<-30.0℃”
            温度在360~370℃：温度值前加~，如“~363.0℃”
            温度在大于370℃：温度值显示为“>370.0℃”
             */
            newTmp = when {
                tmp < -25 && tmp >= -30 -> tmp
                tmp < -30 -> -30F
                tmp > 360 && tmp <= 370 -> tmp
                tmp > 370 -> 370F
                else -> tmp
            }
        } else {
            /**
             * 人体的的话0-100之间没有符号；0~-5或100~105，显示~；小于-5显示<；大于105显示>
             */
            newTmp = when {
                tmp < 0 && tmp >= -5 -> tmp
                tmp < -5 -> -5F
                tmp > 100 && tmp <= 105 -> tmp
                tmp > 105 -> 105F
                else -> tmp
            }
        }

        return newTmp
    }


    /**
     * 传入 tmp 摄氏度℃转其他温度
     */
    fun tempConvert(tmp: Float, tempUnit: Int): Float {
        //温度单位:1-摄氏温度   2-华氏温度   3-开尔文温度
        return when (tempUnit) {
            1 -> {
                //华氏度 = 32+ 摄氏度 × 1.8
                tmp * 1.8f + 32
            }

            2 -> {
                tmp + 273.15f
            }

            else -> {
                tmp
            }
        }
    }

    /**
     * 其他温度恢复到摄氏度
     */
    fun tempRestore(temp: Float, tempUnit: Int): Float {
        //温度单位:1-摄氏温度   2-华氏温度   3-开尔文温度
        return when (tempUnit) {
            1 -> {
                //华氏度 = 32+ 摄氏度 × 1.8
                (temp - 32) / 1.8f
            }

            2 -> {
                temp - 273.15f
            }

            else -> {
                temp
            }
        }
    }

    fun formatTemp(temp: Float): String {
        return BigDecimal(temp.toString()).setScale(1, RoundingMode.HALF_UP).toString()
    }
}