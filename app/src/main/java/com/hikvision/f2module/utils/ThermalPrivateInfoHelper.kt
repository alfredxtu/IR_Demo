package com.hikvision.f2module.utils

import android.graphics.Point
import android.util.Log
import com.hik.f1module.hcusbcamerasdk.jna.HCUSBCameraSDKBy
import com.hik.f2module.IFR_INFO
import com.hik.modulelib.bean.ThermometryRegionExpertBean
import com.hik.modulelib.tool.TemperatureTool
import com.hikvision.f2module.Const
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Created by zhufangquan on 2022/10/10.
 */
object ThermalPrivateInfoHelper {
    private const val TAG = "ThermalPrivateInfoHelper"

    //红蓝绿 //黄  //白框-红光标/蓝光标   //白点-红光标/蓝光标
    private val alarmRGB = setRGB(0xff, 0x00, 0x00)

    private val redRGB = setRGB(0xff, 0x68, 0x73)
    private val blueRGB = setRGB(0x30, 0xD4, 0xC5)
    private val greenRGB = setRGB(0x0E, 0xff, 0x00)
    private val whiteRGB = setRGB(0xff, 0xff, 0xff)
    private val yellowRGB = setRGB(0xff, 0xE0, 0x13)
    private val blackRGB = setRGB(0x00, 0x00, 0x00)

    private val leftMaxInfoRGB = setRGB(0xF2, 0xF2, 0xF2)
    private val leftMinInfoRGB = setRGB(0xF2, 0xF2, 0xF2)
    private val leftCenInfoRGB = setRGB(0xF2, 0xF2, 0xF2)

    //屏幕左上侧 K1/R1、K2/R2 温度文字颜色 UI本意是 #F2F2F2
    private val leftROrLInfoRGB = setRGB(0xF2, 0xF2, 0xF2)

    //温度信息字体大小
    private val leftTopInfoTextSize: Int
        //        get() = (1.0F * Const.showFirSize.width / 1080 * 54).toInt()
//        get() = (1.0F * Const.showFirSize.height / 1440 * 54).toInt()
        get() = (1.0F * Const.showFirSize.height / 1440 * 46).toInt()

    private val leftTextSize2: Int
        //        get() = (1.0F * Const.showFirSize.width / 1080 * 24).toInt()
        get() = (1.0F * Const.showFirSize.height / 1440 * 24).toInt()

    //温度信息字体大小
    private val rOrLInfoTextSize: Int
        //        get() = (1.0F * Const.showFirSize.width / 1080 * 36).toInt()
//        get() = (1.0F * Const.showFirSize.height / 1440 * 36).toInt()
        get() = (1.0F * Const.showFirSize.height / 1440 * 46).toInt()

    private val cursorSize: Int
        //        get() = (1.0F * Const.showFirSize.width / 1080 * 4.00 * 100).toInt()
        get() = (1.0F * Const.showFirSize.height / 1440 * 4.00 * 100).toInt()

    private val cursorDistance1: Int
        //        get() = (1.0F * Const.showFirSize.width / 1080 * 3.80 * 100).toInt()
        get() = (1.0F * Const.showFirSize.height / 1440 * 3.80 * 100).toInt()

    private val cursorDistance2: Int
        //        get() = (1.0F * Const.showFirSize.width / 1080 * 13.80 * 100).toInt()
        get() = (1.0F * Const.showFirSize.height / 1440 * 13.80 * 100).toInt()

    fun getPrivateInfo(
        uploadInfo: IFR_INFO.IFR_REALTIME_TM_OUTCOME_UPLOAD_INFO,
        eCenterTem: Boolean,
        eHighTem: Boolean,
        eLowTem: Boolean,
        thermometryRegionExperts: List<ThermometryRegionExpertBean>,
        isIndustryType: Boolean,
        alarmTempStatus: Int,
        alarmTempHighC: String,
        alarmTempLowC: String,
        tempAlarmCount: Int,
        tmpLevelCode: Int,
        moduleType: ModuleType,
        previewRotateDegree: Int
    ): HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO {
        /* if (Constants.THREE_PERVENTION_PHONE) {
             tempTextSize = 28
             leftTextSize = 28
             pseudoFontSize = 26
         }*/
        /**
         * 注意部分背景规则（左上的背景和跟随 K1/R1、K2/R2 的背景等等）可能错乱了（需要和播放库核对），目前未启用
         */
        val privateInfo = HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO()
        //================ 1  privateInfo_header 私有数据头 ====================
        configPrivateInfoHeader(privateInfo)
        //================ 2  temp_Info 温度数据 ====================
        configTempInfo(
            privateInfo,
            uploadInfo,
            isIndustryType,
            tmpLevelCode,
            moduleType,
            previewRotateDegree
        )
        //================ 3  temp_show 温度数据显示样式 ====================
        configTempShow(
            privateInfo,
            uploadInfo,
            eCenterTem,
            eHighTem,
            eLowTem,
            thermometryRegionExperts,
            isIndustryType,
            alarmTempStatus,
            alarmTempHighC,
            alarmTempLowC,
            tempAlarmCount,
            tmpLevelCode,
            moduleType
        )
        //-----------------------框测温规则------------------------
        /*      val shapeShowControl = HCUSBCameraSDKBy.SHAPE_SHOW_CONTROL()
              shapeShowControl.bShow = 1
              shapeShowControl.colorRGBA = setRGB(0xff, 0xff, 0xff)
              shapeShowControl.size = 3//v1.9.0修改 加粗框*/
//        shapeShowControl.
//       globleTempShowControl.Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC.region.ruleSC = shapeShowControl
        /*    for (i in globleTempShowControl.Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC.indices) {
                globleTempShowControl.Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC[i] =
                    HCUSBCameraSDKBy.IFR_OUTCOME_INFO_SHOW_CONTROL()
                globleTempShowControl.Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC[i].ruleSC =
                    shapeShowControl
            }*/
        //框的温度值显示

        //-----------------------左上角显示-----------------------------
        /*     globleTempShowControl.leftTopList.startPos.x = 12
             globleTempShowControl.leftTopList.startPos.y = 66
             if (Constants.THREE_PERVENTION_PHONE) {
                 globleTempShowControl.leftTopList.regionHeight = 230
             } else {
                 globleTempShowControl.leftTopList.regionHeight = 168
             }

             if (Constants.THREE_PERVENTION_PHONE) {
                 globleTempShowControl.leftTopList.globleHeight = 160
             } else {
                 //左上角 2021.04.01增加    11.2字体加大由之前的160 增加到200
                 globleTempShowControl.leftTopList.globleHeight = 200
             }*/

        //工业
        //框规则里的最高温坐标
        if (isIndustryType) {
            /*   val maxTempShapeShowControl = HCUSBCameraSDKBy.SHAPE_SHOW_CONTROL()
               maxTempShapeShowControl.bShow = 1
               maxTempShapeShowControl.colorRGBA = setRGB(0xff, 0x68, 0x73)
               maxTempShapeShowControl.size = 1
   //                  globleTempShowControl.region.cursorSC[0] = maxShapeShowControl
               //框规则里的最低温坐标
               val mixTempShapeShowControl = HCUSBCameraSDKBy.SHAPE_SHOW_CONTROL()
               mixTempShapeShowControl.bShow = 1
               mixTempShapeShowControl.colorRGBA = setRGB(0x30, 0xD4, 0xC5)
               mixTempShapeShowControl.size = 1*/
//                  globleTempShowControl.region.cursorSC[1] = mixTempShapeShowControl
            //框的温度显示
//                  globleTempShowControl.region.tempListSC.lefTopSC.bShow = 1

            //框的名称（如 K1/R1、K2/R2）在屏幕左上角
//                  globleTempShowControl.region.tempListSC.lefTopSC.nameSC.bShow = 1
//                  globleTempShowControl.region.tempListSC.lefTopSC.nameSC.colorRGBA =
//                      setRGB(0xff, 0xE0, 0x13)
//                  globleTempShowControl.region.tempListSC.lefTopSC.nameSC.fontSize = textsize

            /* val maxTempFontShowControl = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
             maxTempFontShowControl.bShow = 1
             maxTempFontShowControl.colorRGBA = setRGB(0xff, 0xE0, 0x13)
             maxTempFontShowControl.fontSize = textsize


             val mixTempFontShowControl = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
             mixTempFontShowControl.bShow = 1
             mixTempFontShowControl.colorRGBA = setRGB(0xff, 0xE0, 0x13)
             mixTempFontShowControl.fontSize = textsize
             val minFontPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
             minFontPreBuf.len = 3
             System.arraycopy("Min".toByteArray(), 0, minFontPreBuf.buf, 0, 3)
             mixTempFontShowControl.preBuf = minFontPreBuf

             val avgTempFontShowControl = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
             avgTempFontShowControl.bShow = 1
             avgTempFontShowControl.colorRGBA = setRGB(0xff, 0xE0, 0x13)
             avgTempFontShowControl.fontSize = textsize

             val avgFontPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
             avgFontPreBuf.len = 3
             System.arraycopy("Avg".toByteArray(), 0, avgFontPreBuf.buf, 0, 3)
             avgTempFontShowControl.preBuf = avgFontPreBuf*/

//                  globleTempShowControl.region.tempListSC.lefTopSC.tempSC[1] = maxTempFontShowControl

//                  globleTempShowControl.region.tempListSC.lefTopSC.tempSC[2] = mixTempFontShowControl

//                  globleTempShowControl.region.tempListSC.lefTopSC.tempSC[3] = avgTempFontShowControl


            //框的名称（如 K1/R1、K2/R2）围绕规则显示
//                  globleTempShowControl.region.tempListSC.ruleAroundSC.bShow = 1
//                  globleTempShowControl.region.tempListSC.ruleAroundSC.nameSC.bShow = 1
//                  globleTempShowControl.region.tempListSC.ruleAroundSC.nameSC.preBuf.len = 3
//                  globleTempShowControl.region.tempListSC.ruleAroundSC.nameSC.colorRGBA =
//                      setRGB(0xff, 0xff, 0xff)
//                  globleTempShowControl.region.tempListSC.ruleAroundSC.nameSC.fontSize = textsize

            //2021.04.01新增
            //半透明背景，如果后期播放库左上叠加的策略变化修改这个值
//            for (i in 1..3) {
//                      globleTempShowControl.region.tempListSC.lefTopSC.tempSC[i].background.bShow = 0
//                      globleTempShowControl.region.tempListSC.lefTopSC.tempSC[i].background.colorRGBA =
//                          3549736
//                      globleTempShowControl.region.tempListSC.lefTopSC.tempSC[i].background.fAlpha = 0.5F
//            }
        } else {
            //人体
            //温度是否显示在规则周边
            /*  globleTempShowControl.region.tempListSC.ruleAroundSC.bShow = 1

              //温度值显示（仅显示最高温）
              val pointTempShowControl = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
              pointTempShowControl.bShow = 1
              pointTempShowControl.colorRGBA = setRGB(0xff, 0x68, 0x73)
              pointTempShowControl.fontSize = textsize
              globleTempShowControl.region.tempListSC.ruleAroundSC.tempSC[1] = pointTempShowControl
              for (i in 1..1) {
                  globleTempShowControl.region.tempListSC.ruleAroundSC.tempSC[i].background.bShow = 0
                  globleTempShowControl.region.tempListSC.ruleAroundSC.tempSC[i].background.colorRGBA =
                      3549736
                  globleTempShowControl.region.tempListSC.ruleAroundSC.tempSC[i].background.fAlpha =
                      0.4f
              }*/
        }

        //-----------------------点测温规则-----------------
        /* @@@     globleTempShowControl.point.ruleSC.bShow = 1
              globleTempShowControl.point.ruleSC.colorRGBA = setRGB(0xff, 0xff, 0xff)
              globleTempShowControl.point.ruleSC.size = 1
              //温度是否显示在规则周边
              globleTempShowControl.point.tempListSC.ruleAroundSC.bShow = 1
              //点的温度值显示（点没有最高最低温，仅设置最高温即可)
              val pointTempFontShowControl = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
              pointTempFontShowControl.bShow = 1
              pointTempFontShowControl.colorRGBA = setRGB(0xff, 0xff, 0xff)
              pointTempFontShowControl.fontSize = textsize
              globleTempShowControl.point.tempListSC.ruleAroundSC.tempSC[1] = pointTempFontShowControl
              globleTempShowControl.write()

              struConfig.type = 12
              struConfig.len = 3640
              struConfig.devInfo = globleTempShowControl.pointer
              struConfig.write()*/
        //

        //======================================================================
//        val privateInfo = HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO()

        //3 temp_show
//        privateInfo.temp_show = globleTempShowControl
        //
        return privateInfo
    }


    private fun configPrivateInfoHeader(privateInfo: HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO) {
        //
        privateInfo.apply {
            privateInfo_header.private_data_info_head = 1346652488
            privateInfo_header.private_data_type = 0
            privateInfo_header.private_data_version = 0
            privateInfo_header.has_ext = 0
            privateInfo_header.total_len = 27592
            privateInfo_header.lib_version = 0
            //st_temp_param_info 测温信息
            privateInfo_header.st_temp_param_info.private_line_data_len = 8764
            privateInfo_header.st_temp_param_info.private_line_data_offset = 120
            privateInfo_header.st_temp_param_info.private_line_data_type = 1
            //st_temp_show_control 测温信息显示控制
            privateInfo_header.st_temp_show_control.private_line_data_len = 18708
            privateInfo_header.st_temp_show_control.private_line_data_offset = 8884
            privateInfo_header.st_temp_show_control.private_line_data_type = 2
            //
            privateInfo_header.dsp_std_stamp = 1760
        }
    }

    private fun configTempInfo(
        privateInfo: HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO,
        uploadInfo: IFR_INFO.IFR_REALTIME_TM_OUTCOME_UPLOAD_INFO,
        isIndustryType: Boolean,
        tmpLevelCode: Int,
        moduleType: ModuleType,
        previewRotateDegree: Int
    ) {
        //----------------------------------------------------------------
        val enumTempUnit = uploadInfo.enumTempUnit
        Log.e(TAG, "configTempInfo: enumTempUnit=$enumTempUnit fMaxTmp=${uploadInfo.fMaxTmp}")
        //播放库tempUnit里 0摄氏度 1华氏度 2开尔文
        val tempUnit = getPlayerTempUnit(enumTempUnit, moduleType)
        //----------------------------------------------------------------
        //GlobalInfo 全屏温度信息
        privateInfo.temp_Info.apply {
            GlobalInfo.tempUnit = tempUnit
            GlobalInfo.refTempkey = uploadInfo.byRefTempkey
            GlobalInfo.u8maxTmpStat = 0
            GlobalInfo.u8minTmpStat = 0
            GlobalInfo.u8avrTmpStat = 0
            GlobalInfo.u8cenTmpStat = 0
            GlobalInfo.f32Distance = uploadInfo.fDistance
            GlobalInfo.refTemp = uploadInfo.fRefTemp
            GlobalInfo.emissionRate = uploadInfo.fEmissionRate
            //Log.e(TAG, "configTempInfo: fRefTemp=${uploadInfo.fRefTemp} fEmissionRate=${uploadInfo.fEmissionRate} fDistance=${uploadInfo.fDistance}",)
            //中心温临时存在 fAvrTmp 字段里
            GlobalInfo.centerTmp = getPlayerTempFromC(
                TmpAccuracyHelper.getTmpShowFix(
                    uploadInfo.fAvrTmp,
                    tmpLevelCode,
                    moduleType
                ), tempUnit
            )
            //GlobalInfo.centerTmp GlobalInfo.maxTmp GlobalInfo.minTmp 存放的都是对应温度单位下的数值
            //uploadInfo.fMaxTmp  uploadInfo.fMinTmp 存放的都是摄氏度单位下的数值
            GlobalInfo.maxTmp = getPlayerTempFromC(
                TmpAccuracyHelper.getTmpShowFix(
                    uploadInfo.fMaxTmp,
                    tmpLevelCode,
                    moduleType
                ), tempUnit
            )
            GlobalInfo.minTmp = getPlayerTempFromC(
                TmpAccuracyHelper.getTmpShowFix(
                    uploadInfo.fMinTmp,
                    tmpLevelCode,
                    moduleType
                ), tempUnit
            )
//         GlobalInfo.avrTmp = uploadInfo.fAvrTmp
            GlobalInfo.diffTmp = 0F
            /* Log.d(
                 TAG,
                 "configTempInfo:maxTmp ${ GlobalInfo.maxTmp} minTmp ${ GlobalInfo.minTmp} f32Distance ${ GlobalInfo.f32Distance} emissionRate ${ GlobalInfo.emissionRate} " +
                         "fMaxTmp ${uploadInfo.fMaxTmp} fMinTmp ${uploadInfo.fMinTmp}"
             )*/
//        if ( GlobalInfo.points.size > 1 && uploadInfo.ifrPointArr.size > 1) {
            //GlobalInfo-points 全屏最高温、最低温坐标
            //0-最高温，1-最低温    //ifrPointArr 0-最高温, 1-最低温, 2-平均温
            for (i in GlobalInfo.points.indices) {
                GlobalInfo.points[i] = HCUSBCameraSDKBy.IFR_POINT()
            }
            //只需要且只有最高最低温
            val maxIfrPoint = uploadInfo.ifrPointArr[0] //0-最高温
            if (maxIfrPoint != null) {
                val pointStream = Point(maxIfrPoint.x, maxIfrPoint.y)
//                GlobalInfo.points[0].x = point.x
//                GlobalInfo.points[0].y = point.y
                //从FPGA头信息获取
                val pointView =
                    PointHelper.convertPointView(pointStream, previewRotateDegree)
                GlobalInfo.points[0].x = pointView.x
                GlobalInfo.points[0].y = pointView.y
//                Log.e(
//                    TAG,
//                    "configTempInfo: GlobalInfo.points[0]=${GlobalInfo.points[0].x} ${GlobalInfo.points[0].y}"
//                )
            }
            val minIfrPoint = uploadInfo.ifrPointArr[1] //1-最低温
            if (minIfrPoint != null) {
                val pointStream = Point(minIfrPoint.x, minIfrPoint.y)
//                GlobalInfo.points[1].x = point.x
//                GlobalInfo.points[1].y = point.y
                //从FPGA头信息获取
                val pointView =
                    PointHelper.convertPointView(pointStream, previewRotateDegree)
                GlobalInfo.points[1].x = pointView.x
                GlobalInfo.points[1].y = pointView.y
//                Log.e(
//                    TAG,
//                    "configTempInfo: GlobalInfo.points[1]=${GlobalInfo.points[1].x} ${GlobalInfo.points[1].y}"
//                )
            }
            /*   Log.e(
                   TAG,
                   "configTempInfo:最高 ${ GlobalInfo.points[0].x} ${ GlobalInfo.points[0].y}"
               )
               Log.e(
                   TAG,
                   "configTempInfo:最低 ${ GlobalInfo.points[1].x} ${ GlobalInfo.points[1].y}"
               )*/

        }

        //----------------------------------------------------------------
        //----------------------------------------------------------------
        //Upload 专家测温规则温度上传信息
        privateInfo.temp_Info.apply {
            Upload.bFreez = 0
            Upload.update_enable = 0
            Upload.u8TMInfoPosition = 0 //0-跟随规则(默认值)，1-左上角显示
            Upload.bShowMaxTemp = 1
            Upload.bShowMinTemp = 1
            Upload.bShowAvgTemp = 0
            Upload.tmProssMode = 0
            Upload.fontSize = rOrLInfoTextSize.toByte()
            Upload.version = 0
            Upload.normalRGB = greenRGB.toShort()
            Upload.preAlarmRGB = redRGB.toShort()
            Upload.alarmRGB = alarmRGB.toShort()
            Upload.presetId = 0
            Upload.zoomRatio = 1 //热成像一路光学变倍倍率值.默认设置为1
            Upload.digitalZoomRatio = 1 * 100 //热成像一路数字变倍的倍率*100;默认为100
            Upload.tempUnit = tempUnit
            //Upload-ptzInfo
//         Upload.ptzInfo
            //Upload-ifrOutcomeList 温度结果列表
            //Upload-ifrOutcomeList-regionNum
            Upload.ifrOutcomeList.regionNum.pointNum = uploadInfo.pointNum
            Upload.ifrOutcomeList.regionNum.boxNum = uploadInfo.boxNum
            Upload.ifrOutcomeList.regionNum.lineNum = uploadInfo.lineNum
            Upload.ifrOutcomeList.regionNum.total = uploadInfo.total
            //Upload-ifrOutcomeList-ifrOutcome
            for (i in Upload.ifrOutcomeList.ifrOutcome.indices) {
                Upload.ifrOutcomeList.ifrOutcome[i] = HCUSBCameraSDKBy.IFR_OUTCOME_INFO()
                /* 测试数据    Upload.ifrOutcomeList.ifrOutcome[i].enable = 1
                 Upload.ifrOutcomeList.ifrOutcome[i].regionId = 1
                 Upload.ifrOutcomeList.ifrOutcome[i].u8maxTmpStat = 0
                 Upload.ifrOutcomeList.ifrOutcome[i].u8minTmpStat = 0
                 Upload.ifrOutcomeList.ifrOutcome[i].u8avgTmpStat = 0
                 Upload.ifrOutcomeList.ifrOutcome[i].regiontype = 1
                 Upload.ifrOutcomeList.ifrOutcome[i].name = 1
                 Upload.ifrOutcomeList.ifrOutcome[i].emissionRate = 1
                 Upload.ifrOutcomeList.ifrOutcome[i].minTmp = 11F
                 Upload.ifrOutcomeList.ifrOutcome[i].maxTmp = 12F
                 Upload.ifrOutcomeList.ifrOutcome[i].avrTmp = 14F
                 Upload.ifrOutcomeList.ifrOutcome[i].diffTmp = 0F*/
                //Upload-ifrOutcomeList-ifrOutcome-points
                for (j in Upload.ifrOutcomeList.ifrOutcome[i].points.indices) {
                    Upload.ifrOutcomeList.ifrOutcome[i].points[j] = HCUSBCameraSDKBy.IFR_POINT()
                }
                //0-最高温，1-最低温
                /*测试数据     Upload.ifrOutcomeList.ifrOutcome[i].points[0].x =
                    Random.nextInt(55, 466)
                 Upload.ifrOutcomeList.ifrOutcome[i].points[0].y =
                    Random.nextInt(99, 499)
                 Upload.ifrOutcomeList.ifrOutcome[i].points[1].x =
                    Random.nextInt(66, 466)
                 Upload.ifrOutcomeList.ifrOutcome[i].points[1].y =
                    Random.nextInt(99, 409)
                //Upload-ifrOutcomeList-ifrOutcome-polygon
    //             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointNum = 4*/
                //Upload-ifrOutcomeList-ifrOutcome-polygon-pointList
                for (j in Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList.indices) {
                    Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[j] =
                        HCUSBCameraSDKBy.IFR_POINT()
                }
                //0左上 1右上 2右下 3左下
                /* 测试数据  Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[0].x = 166
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[0].y = 199
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[1].x = 266
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[1].y = 199
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[2].x = 266
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[2].y = 299
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[3].x = 166
             Upload.ifrOutcomeList.ifrOutcome[i].polygon.pointList[3].y = 299*/
            }
            //
//        val listOutcomeInfoArr = uploadInfo.ifrOutcomeInfoArr.filter { it.enable == 1.toByte() }
            val listOutcomeInfoArr = uploadInfo.ifrOutcomeInfoArr
            val listOutcomePlayerArr = privateInfo.temp_Info.Upload.ifrOutcomeList.ifrOutcome
            var kId = 0
            var lId = 0
            var pId = 0
            for (i in listOutcomeInfoArr.indices) {
                val outcomeInfo = listOutcomeInfoArr[i]
                if (outcomeInfo == null) {
                    continue
                }
                val outcomePlayer = listOutcomePlayerArr[i]
                if (outcomePlayer == null) {
                    continue
                }
                outcomePlayer.enable = outcomeInfo.enable
                outcomePlayer.regionId = outcomeInfo.regionld
                outcomePlayer.u8maxTmpStat = outcomeInfo.u8maxTmpStat
                outcomePlayer.u8minTmpStat = outcomeInfo.u8minTmpStat
                outcomePlayer.u8avgTmpStat = outcomeInfo.u8avgTmpStat
                outcomePlayer.regiontype = outcomeInfo.regiontype
//            outcome.regiontype = getNewRegionType(outcomeInfo.regiontype)
                //F2头信息里regiontype是 1-框 2-线 3-点
                val isEnable_GZ = outcomeInfo.enable == 1.toByte()
                val isR_GZ = outcomeInfo.regiontype == 1
                val isL_GZ = outcomeInfo.regiontype == 2
                val isP_GZ = outcomeInfo.regiontype == 3
                val name = when (outcomeInfo.regiontype) {
                    //F2头信息里regiontype是 1-框 2-线 3-点
                    1 -> {
                        kId++
//                        "K${kId}"
                        "R${kId}"
                    }

                    2 -> {
                        lId++
                        "L${lId}"
                    }

                    3 -> {
                        pId++
                        "P${pId}"
                    }

                    else -> {
                        "K0"
                    }
                }
                System.arraycopy(name.toByteArray(), 0, outcomeInfo.name, 0, 2)
                outcomePlayer.name = outcomeInfo.name
                outcomePlayer.emissionRate = outcomeInfo.emissionRate
                outcomePlayer.minTmp = getPlayerTempFromC(
                    TmpAccuracyHelper.getTmpShowFix(
                        outcomeInfo.minTmp,
                        tmpLevelCode,
                        moduleType
                    ), tempUnit
                )
                //如果是点，温度存在 minTmp 里
                val theTmp = if (isP_GZ) outcomeInfo.minTmp else outcomeInfo.maxTmp
                outcomePlayer.maxTmp = getPlayerTempFromC(
                    TmpAccuracyHelper.getTmpShowFix(theTmp, tmpLevelCode, moduleType),
                    tempUnit
                )
                outcomePlayer.avrTmp = getPlayerTempFromC(
                    TmpAccuracyHelper.getTmpShowFix(
                        outcomeInfo.avrTmp,
                        tmpLevelCode,
                        moduleType
                    ), tempUnit
                )
//            outcome.diffTmp = outcomeInfo.diffTmp
                //规则标记温度的光标（点其实不需要这个光标），points-最高最低温的坐标、也就是光标位置    //0-最高温，1-最低温
                /* 2023-9-25 修改旋转光标
                outcome.points[0].x = outcomeInfo.points[0].x
                outcome.points[0].y = outcomeInfo.points[0].y
                outcome.points[1].x = outcomeInfo.points[1].x
                outcome.points[1].y = outcomeInfo.points[1].y*/
                val outcomeInfoPointMax = outcomeInfo.points[0]  //0-最高温
                if (outcomeInfoPointMax != null) {
                    val pointStream = Point(outcomeInfoPointMax.x, outcomeInfoPointMax.y)
//                    outcome.points[0].x = pointStream.x
//                    outcome.points[0].y = pointStream.y
                    //从FPGA头信息获取
                    val pointView =
                        PointHelper.convertPointViewForUploadPoint(pointStream, previewRotateDegree)
                    outcomePlayer.points[0].x = pointView.x
                    outcomePlayer.points[0].y = pointView.y
//                    Log.e(
//                        TAG,
//                        "getPointViewFromPointStream: max 画面坐标 $pointStream -->视图坐标 $pointView"
//                    )
                }
                val outcomeInfoPointMin = outcomeInfo.points[1]  //1-最低温
                if (outcomeInfoPointMin != null) {
                    val pointStream = Point(outcomeInfoPointMin.x, outcomeInfoPointMin.y)
//                    outcome.points[1].x = pointStream.x
//                    outcome.points[1].y = pointStream.y
                    //从FPGA头信息获取
                    val pointView =
                        PointHelper.convertPointViewForUploadPoint(pointStream, previewRotateDegree)
                    outcomePlayer.points[1].x = pointView.x
                    outcomePlayer.points[1].y = pointView.y
                }

//                Log.e(
//                    TAG,
//                    "configTempInfoZUIGAO: ${outcome.enable} ${outcome.regiontype} ${outcome.points[0].x} ${outcome.points[0].y}"
//                )
//                Log.e(
//                    TAG,
//                    "configTempInfoZUIDI: ${outcome.enable} ${outcome.regiontype} ${outcome.points[1].x} ${outcome.points[1].y}"
//                )
                //polygon 规则绘制 比如框的线
                outcomePlayer.polygon.pointNum = outcomeInfo.pointNum
                for (index in 0 until outcomeInfo.pointNum) {
                    if (index >= outcomeInfo.recod.size) {
                        break
                    }
                    val reco = outcomeInfo.recod[index]
                    val pointStream = Point(reco.x, reco.y)
//                    outcome.polygon.pointList[index].x = pointStream.x
//                    outcome.polygon.pointList[index].y = pointStream.y
                    //从FPGA头信息获取
                    val pointView =
                        PointHelper.convertPointViewForUpload(pointStream, previewRotateDegree)
                    outcomePlayer.polygon.pointList[index].x = pointView.x
                    outcomePlayer.polygon.pointList[index].y = pointView.y
//                    Log.e(
//                        TAG,
//                        "getPointViewFromPointStream: 框点 $index 画面坐标 $pointStream -->视图坐标 $pointView"
//                    )
                }

                if (Const.moduleConfig.f2ModuleVideoCodingType == 12) {
                    //2024-5-14 附加逻辑--兼容IOS手机下发的数据
                    if (outcomePlayer.regiontype == 1) {
                        //框 修正
                        if (outcomePlayer.polygon.pointList.size >= 4) {
                            //框的四个点
                            val point_0 = outcomePlayer.polygon.pointList[0] //init
                            var minX = point_0.x //init
                            var minY = point_0.y //init
                            var maxX = point_0.x //init
                            var maxY = point_0.y //init
                            for (index in 0 until 4) {
                                val point = outcomePlayer.polygon.pointList[index]
                                minX = min(point.x, minX)
                                minY = min(point.y, minY)
                                //
                                maxX = max(point.x, maxX)
                                maxY = max(point.y, maxY)
                            }
                            //覆写4个点
                            outcomePlayer.polygon.pointList[0].x = minX
                            outcomePlayer.polygon.pointList[0].y = minY
                            outcomePlayer.polygon.pointList[1].x = maxX
                            outcomePlayer.polygon.pointList[1].y = minY
                            outcomePlayer.polygon.pointList[2].x = maxX
                            outcomePlayer.polygon.pointList[2].y = maxY
                            outcomePlayer.polygon.pointList[3].x = minX
                            outcomePlayer.polygon.pointList[3].y = maxY
                        }
                    }
                }
            }
            //
            //Upload-alarmOutcome 单区域报警结果
            /*  for (i in Upload.alarmOutcome.indices) {
               Upload.alarmOutcome[i] = HCUSBCameraSDKBy.IFR_ALARM_INFO()
               Upload.alarmOutcome[i].polygon = HCUSBCameraSDKBy.IFR_POLYGON()
              for (j in   Upload.alarmOutcome[i].polygon.pointList.indices) {
                   Upload.alarmOutcome[i].polygon.pointList[j] = HCUSBCameraSDKBy.IFR_POINT()
              }
              for (j in   Upload.alarmOutcome[i].points.indices) {
                  privateInfo.temp_Info.Upload.alarmOutcome[i].points[j] = HCUSBCameraSDKBy.IFR_POINT()
              }
          }*/
        }
        //Upload-alarmDiffOutcome 区域间温差报警结果
        //Upload-normaInfo 线测温温度趋势归一化信息

        //----------------------------------------------------------------
        //----------------------------------------------------------------
        //enable 屏幕左上侧温度信息显示 0中心温、1最高温、2最低温
        privateInfo.temp_Info.enable[0] = 1
        privateInfo.temp_Info.enable[1] = 0 // FIXME:
        privateInfo.temp_Info.enable[2] = 1
        //中心、最高、最低信息使能的个数
        privateInfo.temp_Info.enableCnt = 2

    }

    private fun configTempShow(
        privateInfo: HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO,
        uploadInfo: IFR_INFO.IFR_REALTIME_TM_OUTCOME_UPLOAD_INFO,
        enableCenterTem: Boolean,
        enableHighTem: Boolean,
        enableLowTem: Boolean,
        thermometryRegionExperts: List<ThermometryRegionExpertBean>,
        isIndustryType: Boolean,
        alarmTempStatus: Int,
        alarmTempHighC: String,
        alarmTempLowC: String,
        tempAlarmCount: Int,
        tmpLevelCode: Int,
        moduleType: ModuleType
    ) {
        //
        var showTmpCount = 0
        if (enableCenterTem) {
            showTmpCount++
        }
        if (enableHighTem) {
            showTmpCount++
        }
        if (enableLowTem) {
            showTmpCount++
        }
        //
        val logoIsUp = Const.logoIsUp
        //val leftTopInfoHeight = 194
        //val rOrLInfoHeight = 166
        val leftTopStartX = 10 + 10
        val leftTopStartY = if (logoIsUp) 66 else (8 + 5)
        var leftTopInfoHeight = 0
        when (showTmpCount) {
            1 -> {
                leftTopInfoHeight = 38
            }

            2 -> {
                leftTopInfoHeight = (37.5 * 2).toInt()
            }

            3 -> {
                leftTopInfoHeight = 37 * 3
            }
        }
        val rOrLInfoLineHeight = 38
        val rOrLInfoHeight = 4 * rOrLInfoLineHeight
        val infoDistance = 6 + 8 + 5

        val isShowTmpOsd = showTmpCount > 0
        //================================================================
        val showCenterTmp: Byte = if (enableCenterTem) 1 else 0
        val showMaxTmp: Byte = if (enableHighTem) 1 else 0
        val showMinTmp: Byte = if (enableLowTem) 1 else 0
        //================================================================
        val tttFontPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
        tttFontPreBuf.len = 3
        System.arraycopy("123".toByteArray(), 0, tttFontPreBuf.buf, 0, 3)

        //----------------------------------------------------------------
        //----------------------------------------------------------------
        privateInfo.temp_show.apply {
            //Global_SC-tempListSC-lefTopSC
            Global_SC.tempListSC.lefTopSC.bShow = 1
            //Global_SC-tempListSC-lefTopSC-nameSC //框的名称（如 K1/R1、K2/R2）在屏幕左上角
            Global_SC.tempListSC.lefTopSC.nameSC.bShow = 1
            //
            Global_SC.tempListSC.lefTopSC.nameSC.temperature_accuracy = 43
            Global_SC.tempListSC.lefTopSC.nameSC.colorRGBA = redRGB
            Global_SC.tempListSC.lefTopSC.nameSC.fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.lefTopSC.nameSC.preBuf = tttFontPreBuf
            //框的名称（如 K1/R1、K2/R2）在屏幕左上角的背景是否显示
            Global_SC.tempListSC.lefTopSC.nameSC.background.bShow = 1
            Global_SC.tempListSC.lefTopSC.nameSC.background.colorRGBA = blackRGB
            Global_SC.tempListSC.lefTopSC.nameSC.background.fAlpha = 0.5F
            //Global_SC-tempListSC-lefTopSC-tempSC
            //0-中心、1-最高、2-最低、3-平均
            for (i in Global_SC.tempListSC.lefTopSC.tempSC.indices) {
                Global_SC.tempListSC.lefTopSC.tempSC[i] = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                Global_SC.tempListSC.lefTopSC.tempSC[i].fontSize = leftTopInfoTextSize
            }
            //全屏测温"Cen"字样
            val cenFontPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
            cenFontPreBuf.len = 4
            System.arraycopy("Cen ".toByteArray(), 0, cenFontPreBuf.buf, 0, 4)//2021.04.01添加
            Global_SC.tempListSC.lefTopSC.tempSC[0].bShow = showCenterTmp
            Global_SC.tempListSC.lefTopSC.tempSC[0].temperature_accuracy =
                    //中心温临时存在 fAvrTmp 字段里
                TmpAccuracyHelper.getAccuracy(uploadInfo.fAvrTmp, tmpLevelCode, moduleType)
            Global_SC.tempListSC.lefTopSC.tempSC[0].colorRGBA = leftCenInfoRGB //"Cen"文字
            Global_SC.tempListSC.lefTopSC.tempSC[0].fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.lefTopSC.tempSC[0].preBuf = cenFontPreBuf
            Global_SC.tempListSC.lefTopSC.tempSC[0].background.bShow = 0 //在屏幕左上角的"Cen"等文字的背景是否显示
            Global_SC.tempListSC.lefTopSC.tempSC[0].background.colorRGBA = blackRGB
            Global_SC.tempListSC.lefTopSC.tempSC[0].background.fAlpha = 0.5F
            //全屏测温"Max"字样
            val maxFontPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
            maxFontPreBuf.len = 4
            System.arraycopy("Max ".toByteArray(), 0, maxFontPreBuf.buf, 0, 4)//2021.04.01添加
            Global_SC.tempListSC.lefTopSC.tempSC[1].bShow = showMaxTmp
            Global_SC.tempListSC.lefTopSC.tempSC[1].temperature_accuracy =
                TmpAccuracyHelper.getAccuracy(uploadInfo.fMaxTmp, tmpLevelCode, moduleType)
            Global_SC.tempListSC.lefTopSC.tempSC[1].colorRGBA = leftMaxInfoRGB //"Max"文字
            Global_SC.tempListSC.lefTopSC.tempSC[1].fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.lefTopSC.tempSC[1].preBuf = maxFontPreBuf
            Global_SC.tempListSC.lefTopSC.tempSC[1].background.bShow = 0 //在屏幕左上角的"Max"等文字的背景是否显示
            Global_SC.tempListSC.lefTopSC.tempSC[1].background.colorRGBA = blackRGB
            Global_SC.tempListSC.lefTopSC.tempSC[1].background.fAlpha = 0.5F
            //全屏测温"Min"字样
            val minFontPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
            minFontPreBuf.len = 4
            System.arraycopy("Min ".toByteArray(), 0, minFontPreBuf.buf, 0, 4)
            Global_SC.tempListSC.lefTopSC.tempSC[2].bShow = showMinTmp
            Global_SC.tempListSC.lefTopSC.tempSC[2].temperature_accuracy =
                TmpAccuracyHelper.getAccuracy(uploadInfo.fMinTmp, tmpLevelCode, moduleType)
            Global_SC.tempListSC.lefTopSC.tempSC[2].colorRGBA = leftMinInfoRGB //"Min"文字
            Global_SC.tempListSC.lefTopSC.tempSC[2].fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.lefTopSC.tempSC[2].preBuf = minFontPreBuf
            Global_SC.tempListSC.lefTopSC.tempSC[2].background.bShow = 0 //在屏幕左上角的"Min"等文字的背景是否显示
            Global_SC.tempListSC.lefTopSC.tempSC[2].background.colorRGBA = blackRGB
            Global_SC.tempListSC.lefTopSC.tempSC[2].background.fAlpha = 0.5F
            ////Global_SC-tempListSC-lefTopSC-pos
            Global_SC.tempListSC.lefTopSC.pos.x = leftTopStartX //"Max"等字样的左上角的坐标x
            Global_SC.tempListSC.lefTopSC.pos.y = leftTopStartY //"Max"等字样的左上角的坐标y
            //Global_SC-tempListSC-ruleAroundSC
            Global_SC.tempListSC.ruleAroundSC.bShow = 1
            //Global_SC-tempListSC-ruleAroundSC-nameSC
            Global_SC.tempListSC.ruleAroundSC.nameSC.bShow = 1 //
            Global_SC.tempListSC.ruleAroundSC.nameSC.temperature_accuracy = 43
            Global_SC.tempListSC.ruleAroundSC.nameSC.colorRGBA = redRGB
            Global_SC.tempListSC.ruleAroundSC.nameSC.fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.ruleAroundSC.nameSC.preBuf = tttFontPreBuf
            Global_SC.tempListSC.ruleAroundSC.nameSC.background.bShow = 0 //？？？
            Global_SC.tempListSC.ruleAroundSC.nameSC.background.colorRGBA = redRGB
            Global_SC.tempListSC.ruleAroundSC.nameSC.background.fAlpha = 0.5F
            //Global_SC-tempListSC-ruleAroundSC-tempSC 全屏测温光标旁边的温度
            //0-中心、1-最高、2-最低、3-平均
            for (i in Global_SC.tempListSC.ruleAroundSC.tempSC.indices) {
                Global_SC.tempListSC.ruleAroundSC.tempSC[i] = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                Global_SC.tempListSC.ruleAroundSC.tempSC[i].fontSize = rOrLInfoTextSize
            }
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].bShow = 0 //中心温 是否显示全屏测温规则光标旁边的温度值
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].temperature_accuracy =
                    //中心温临时存在 fAvrTmp 字段里
                TmpAccuracyHelper.getAccuracy(uploadInfo.fAvrTmp, tmpLevelCode, moduleType)
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].colorRGBA = greenRGB //中心温旁文字
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].preBuf = tttFontPreBuf
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].background.bShow = 0
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].background.colorRGBA = redRGB
            Global_SC.tempListSC.ruleAroundSC.tempSC[0].background.fAlpha = 0.5F
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].bShow = 0 //最高温 是否显示全屏测温规则光标旁边的温度值
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].temperature_accuracy =
                TmpAccuracyHelper.getAccuracy(uploadInfo.fMaxTmp, tmpLevelCode, moduleType)
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].colorRGBA = redRGB //最高温旁文字
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].preBuf = tttFontPreBuf
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].background.bShow = 0
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].background.colorRGBA = redRGB
            Global_SC.tempListSC.ruleAroundSC.tempSC[1].background.fAlpha = 0.5F
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].bShow = 0 //最低温 是否显示全屏测温规则光标旁边的温度值
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].temperature_accuracy =
                TmpAccuracyHelper.getAccuracy(uploadInfo.fMinTmp, tmpLevelCode, moduleType)
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].colorRGBA = blueRGB //最低温旁文字
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].preBuf = tttFontPreBuf
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].background.bShow = 0
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].background.colorRGBA = redRGB
            Global_SC.tempListSC.ruleAroundSC.tempSC[2].background.fAlpha = 0.5F
            //Global_SC-cursorSC 全屏测温十字光标
            //0-中心、1-最高、2-最低
            for (i in Global_SC.cursorSC.indices) {
                Global_SC.cursorSC[i] = HCUSBCameraSDKBy.SHAPE_SHOW_CONTROL()
            }
            Global_SC.cursorSC[0].bShow = showCenterTmp //是否显示全屏测温规则光标
            Global_SC.cursorSC[0].colorRGBA = greenRGB //中心十字光标
            Global_SC.cursorSC[0].type = 1
            Global_SC.cursorSC[0].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
            Global_SC.cursorSC[0].res[0] = cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
            Global_SC.cursorSC[0].res[1] = cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
            Global_SC.cursorSC[1].bShow = showMaxTmp //是否显示全屏测温规则光标
            Global_SC.cursorSC[1].colorRGBA = redRGB
            Global_SC.cursorSC[1].type = 1
            Global_SC.cursorSC[1].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
            Global_SC.cursorSC[1].res[0] = cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
            Global_SC.cursorSC[1].res[1] = cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
            Global_SC.cursorSC[2].bShow = showMinTmp //是否显示全屏测温规则光标
            Global_SC.cursorSC[2].colorRGBA = blueRGB //全屏测温规则光标颜色
            Global_SC.cursorSC[2].type = 1
            Global_SC.cursorSC[2].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
            Global_SC.cursorSC[2].res[0] = cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
            Global_SC.cursorSC[2].res[1] = cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
            //Global_SC-pseudoSC
//         Global_SC.pseudoSC
            //
        }
        //----------------------------------------------------------------
        //----------------------- Upload_SC 专家测温  ---------------------
        //val listOutcomeInfoArr = uploadInfo.ifrOutcomeInfoArr.filter { it.enable == 1.toByte() }
        val listOutcomeInfoArr = uploadInfo.ifrOutcomeInfoArr
        val listOutcomePlayerArr = privateInfo.temp_Info.Upload.ifrOutcomeList.ifrOutcome
        //
        privateInfo.temp_show.apply {
            //Upload_SC-ifrOutcomeList_SC
            //有效测温区域数量
            Upload_SC.ifrOutcomeList_SC.regionNum = 3
            //Upload_SC-ifrOutcomeList_SC-ifrOutcome_SC
            var rOrLCount = 0
            for (i in Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC.indices) {
                Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC[i] =
                    HCUSBCameraSDKBy.IFR_OUTCOME_INFO_SHOW_CONTROL()
                //
                val outcomeInfo = listOutcomeInfoArr[i]
                if (outcomeInfo == null) {
                    continue
                }
                val outcomePlayer = listOutcomePlayerArr[i]
                if (outcomePlayer == null) {
                    continue
                }
                //
                var kuang_Name_Line_RGB = whiteRGB
                val name = String(outcomeInfo.name)
//                if (name.contains("K1")) {
                if (name.contains("R1")) {
                    Log.e(
                        TAG,
                        "onTempAlarmCallback _C2: alarmTempStatus=$alarmTempStatus maxTmp=${outcomeInfo.maxTmp} minTmp=${outcomeInfo.minTmp} tempAlarmCount=$tempAlarmCount"
                    )
                    if (alarmTempStatus == 1) {
                        //高温
                        if (outcomeInfo.maxTmp > alarmTempHighC.toFloat() && tempAlarmCount > 1) { //1的目的是和报警声音和震动保持一致，因为报警声音和震动是有3s后退迟的
//                    if (outcomeInfo.maxTmp > alarmTemp.toFloat() && tempAlarmCount > 0) {//0 变红太早
                            kuang_Name_Line_RGB = alarmRGB
                        } else {
                            kuang_Name_Line_RGB = whiteRGB
                        }
                    } else if (alarmTempStatus == 2) {
                        //低温
                        if (outcomeInfo.minTmp < alarmTempLowC.toFloat() && tempAlarmCount > 1) { //1的目的是和报警声音和震动保持一致，因为报警声音和震动是有3s后退迟的
                            kuang_Name_Line_RGB = yellowRGB
                        } else {
                            kuang_Name_Line_RGB = whiteRGB
                        }
                    } else {
                        //关闭
                        kuang_Name_Line_RGB = whiteRGB
                    }
                    //
//                } else if (name.contains("K2")) {
                } else if (name.contains("R2")) {
//                } else if (name.contains("K3")) {
                } else if (name.contains("R3")) {
                }
                //F2头信息里regiontype是 1-框 2-线 3-点
                val isEnable_GZ = outcomeInfo.enable == 1.toByte()
                val isR_GZ = outcomeInfo.regiontype == 1
                val isL_GZ = outcomeInfo.regiontype == 2
                val isP_GZ = outcomeInfo.regiontype == 3
                if (isEnable_GZ && (isR_GZ || isL_GZ)) {
                    rOrLCount++
                }
                //
//                Upload_SC.ifrOutcomeList_SC.apply {
                privateInfo.temp_show.Upload_SC.ifrOutcomeList_SC.apply {
                    //Upload_SC-ifrOutcomeList_SC-ifrOutcome_SC-tempListSC-lefTopSC
                    var enableHighTmp = true
                    var enableLowTmp = true
                    var enableAvgTmp = true
                    if (Const.moduleConfig.f2ModuleVideoCodingType == 12) {
                        //新码流才支持，旧的都是true
                        if (i < thermometryRegionExperts.size) {
                            val thermometryRegionExpert = thermometryRegionExperts[i]
                            if (thermometryRegionExpert.enable) {
                                enableHighTmp = thermometryRegionExpert.enableHighTmp
                                enableLowTmp = thermometryRegionExpert.enableLowTmp
                                enableAvgTmp = thermometryRegionExpert.enableAvgTmp
                            }
                        }
                    }
                    ifrOutcome_SC[i].tempListSC.lefTopSC.bShow = if (isP_GZ) 0 else 1
                    //框/线的名称（如 K1/R1、K2/R2）在屏幕左上角
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.bShow = 1 //好像无效
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.temperature_accuracy = 43
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.colorRGBA = leftROrLInfoRGB
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.fontSize = rOrLInfoTextSize
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.preBuf = tttFontPreBuf
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.background.bShow =
                        0 //屏幕左上侧 K1/R1、K2/R2 文字的背景是否显示
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.background.colorRGBA = blackRGB
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.background.fAlpha = 0.5F
                    for (j in ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC.indices) {
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j] =
                            HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].bShow = 1
                        //屏幕左上侧 K1/R1、K2/R2 温度文字颜色
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].colorRGBA =
                            leftROrLInfoRGB
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].fontSize =
                            rOrLInfoTextSize
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].background.bShow =
                            0 //屏幕左上侧 K1/R1、K2/R2 规则的温度文字背景是否显示
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].background.colorRGBA =
                            blackRGB
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].background.fAlpha = 0.5F
                    }
                    //附加逻辑 覆写bShow
                    //0-中心、1-最高、2-最低、3-平均
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow =
                        if (enableHighTmp) 1 else 0
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow =
                        if (enableLowTmp) 1 else 0
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow =
                        if (enableAvgTmp) 1 else 0
                    //
                    //屏幕左侧框规则的max min avg等信息 0-中心、1-最高、2-最低、3-平均
                    //"Ccc"字样
//                    val cccFPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
//                    cccFPreBuf.len = 4
//                    System.arraycopy("Ccc ".toByteArray(), 0, cccFPreBuf.buf, 0, 4)
                    //"Max"字样
                    val maxFPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
                    maxFPreBuf.len = 4
                    System.arraycopy("Max ".toByteArray(), 0, maxFPreBuf.buf, 0, 4)
                    //"Min"字样
                    val minFPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
                    minFPreBuf.len = 4
                    System.arraycopy("Min ".toByteArray(), 0, minFPreBuf.buf, 0, 4)
                    //"Avg"字样
                    val avgFPreBuf = HCUSBCameraSDKBy.FONT_PRE_BUF()
                    avgFPreBuf.len = 4
                    System.arraycopy("Avg ".toByteArray(), 0, avgFPreBuf.buf, 0, 4)
                    //0-中心、1-最高、2-最低、3-平均
//                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[0].temperature_accuracy =
//                        TmpAccuracyHelper.getAccuracy(outcomeInfo.diffTmp, tmpLevelCode, moduleType)
//                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[0].preBuf = cccFPreBuf
                    val max_temp_accuracy =
                        TmpAccuracyHelper.getAccuracy(
                            outcomeInfo.maxTmp,
                            tmpLevelCode,
                            moduleType
                        )
                    val min_temp_accuracy =
                        TmpAccuracyHelper.getAccuracy(
                            outcomeInfo.minTmp,
                            tmpLevelCode,
                            moduleType
                        )
                    val avg_temp_accuracy =
                        TmpAccuracyHelper.getAccuracy(
                            outcomeInfo.avrTmp,
                            tmpLevelCode,
                            moduleType
                        )
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].temperature_accuracy =
                        max_temp_accuracy
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].preBuf = maxFPreBuf
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].temperature_accuracy =
                        min_temp_accuracy
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].preBuf = minFPreBuf
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].temperature_accuracy =
                        avg_temp_accuracy
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].preBuf = avgFPreBuf

                    //屏幕左上侧 K1/R1、K2/R2 等的坐标x
                    ifrOutcome_SC[i].tempListSC.lefTopSC.pos.x = leftTopStartX // 15
                    //屏幕左上侧 K1/R1、K2/R2 等的坐标y
                    ifrOutcome_SC[i].tempListSC.lefTopSC.pos.y =
//                        if (enableCenterTem || enableHighTem || enableLowTem) {
//                            leftTopStartY + leftTopInfoHeight + kuangInfoHeight * (kuangId - 1) //屏幕左上侧 K1/R1、K2/R2 等的坐标y
//                        } else {
//                            leftTopStartY + kuangInfoHeight * (kuangId - 1) //屏幕左上侧 K1/R1、K2/R2 等的坐标y
//                        }
                            //
//                        if (showTmpCount > 0) {
//                            leftTopStartY + leftTopInfoHeight + infoDistance * kuangId + kuangInfoHeight * (kuangId - 1)
//                        } else {
//                            leftTopStartY + infoDistance * (kuangId - 1) + kuangInfoHeight * (kuangId - 1)
//                        }
                        if (showTmpCount > 0) {
                            leftTopStartY + leftTopInfoHeight + infoDistance * rOrLCount + rOrLInfoHeight * (rOrLCount - 1)
                        } else {
                            leftTopStartY + infoDistance * (rOrLCount - 1) + rOrLInfoHeight * (rOrLCount - 1)
                        }
                    //
                    //Upload_SC-ifrOutcomeList_SC-ifrOutcome_SC-tempListSC-ruleAroundSC
                    //框规则跟随的信息是否显示（如名字 K1/R1、K2/R2 贴在框的左上、温度贴在框的左下）
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.bShow = 1
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.bShow = 1
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.temperature_accuracy = 43
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.colorRGBA = kuang_Name_Line_RGB
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.fontSize = rOrLInfoTextSize
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.preBuf = tttFontPreBuf
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.background.bShow = 0 //????
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.background.colorRGBA = whiteRGB
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.background.fAlpha = 0.5F
                    for (j in ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC.indices) {
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j] =
                            HCUSBCameraSDKBy.FONT_SHOW_CONTROL()

                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].bShow =
                            if (isP_GZ) 1 else 0 //点、框规则跟随（点规则贴在点的右下，框规则贴在框的左下）的温度文字是否显示
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].colorRGBA =
                            whiteRGB //点、框规则跟随（点规则贴在点的右下，框规则贴在框的左下）的温度文字颜色
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].fontSize =
                            rOrLInfoTextSize

                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].preBuf = tttFontPreBuf
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].background.bShow =
                            0 //点、框规则跟随（点规则贴在点的右下，框规则贴在框的左下）的温度值的背景是否显示
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].background.colorRGBA =
                            blackRGB //点、框规则跟随（点规则贴在点的右下，框规则贴在框的左下）的温度背景颜色
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].background.fAlpha = 0.5F
                    }
                    //0-中心、1-最高、2-最低、3-平均
//              ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[0].temperature_accuracy = TmpAccuracyHelper.getAccuracy( outcomeInfo.cTmp, tmpLevelCode,f2ModuleType)

                    //如果是点，温度存在 minTmp 里
                    val theTmp = if (isP_GZ) outcomeInfo.minTmp else outcomeInfo.maxTmp
                    val theTmpAccuracy =
                        TmpAccuracyHelper.getAccuracy(theTmp, tmpLevelCode, moduleType)

                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[1].temperature_accuracy =
                        theTmpAccuracy
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[2].temperature_accuracy =
                        TmpAccuracyHelper.getAccuracy(
                            outcomeInfo.minTmp,
                            tmpLevelCode,
                            moduleType
                        )
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[3].temperature_accuracy =
                        TmpAccuracyHelper.getAccuracy(
                            outcomeInfo.avrTmp,
                            tmpLevelCode,
                            moduleType
                        )
                    //
//                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.pos.x = 240
//                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.pos.y = 240
                    //坐标已经在前面转过了
                    if (outcomePlayer.polygon.pointNum == 4) {

                    } else if (outcomePlayer.polygon.pointNum == 2) {
                        Log.e(
                            TAG,
                            "configTempShow: outcomeInfo.pointNum=${outcomePlayer.polygon.pointNum} ------------"
                        )
                        val startP = outcomePlayer.polygon.pointList[0]
                        val endP = outcomePlayer.polygon.pointList[1]
                        val minX = min(startP.x, endP.x)
                        val minY = min(startP.y, endP.y)
                        Log.e(
                            TAG,
                            "configTempShow: recod startP X=${startP.x} Y=${startP.y}} ------------"
                        )
                        Log.e(
                            TAG,
                            "configTempShow: recod endP X=${endP.x} Y=${endP.y}} ------------"
                        )
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.pos.x =
                            minX + abs(endP.x - startP.x) / 2
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.pos.y =
                            minY + abs(endP.y - startP.y) / 2
                    } else if (outcomePlayer.polygon.pointNum == 1) {

                    }
                    //Upload_SC-ifrOutcomeList_SC-ifrOutcome_SC-cursorSC
                    for (j in ifrOutcome_SC[i].cursorSC.indices) {
                        ifrOutcome_SC[i].cursorSC[j] = HCUSBCameraSDKBy.SHAPE_SHOW_CONTROL()
                    }
                    // 0-最高温光标;1-最低温光标
                    ifrOutcome_SC[i].cursorSC[0].bShow = if (!isP_GZ && enableHighTmp) 1 else 0
                    ifrOutcome_SC[i].cursorSC[0].colorRGBA = redRGB //框内的最高温的光标颜色
                    ifrOutcome_SC[i].cursorSC[0].type = 1
                    ifrOutcome_SC[i].cursorSC[0].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
                    ifrOutcome_SC[i].cursorSC[0].res[0] =
                        cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
                    ifrOutcome_SC[i].cursorSC[0].res[1] =
                        cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
                    //规则标记温度的光标（点其实不需要这个光标），点上最低温的光标
                    ifrOutcome_SC[i].cursorSC[1].bShow = if (!isP_GZ && enableLowTmp) 1 else 0
                    ifrOutcome_SC[i].cursorSC[1].colorRGBA = blueRGB //框内的最低温的光标颜色
                    ifrOutcome_SC[i].cursorSC[1].type = 1
                    ifrOutcome_SC[i].cursorSC[1].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
                    ifrOutcome_SC[i].cursorSC[1].res[0] =
                        cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
                    ifrOutcome_SC[i].cursorSC[1].res[1] =
                        cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
                    //Upload_SC-ifrOutcomeList_SC-ifrOutcome_SC-ruleSC
                    ifrOutcome_SC[i].ruleSC.bShow = 1
                    ifrOutcome_SC[i].ruleSC.colorRGBA = kuang_Name_Line_RGB //框线的颜色
                    ifrOutcome_SC[i].ruleSC.type = 1
                    //v1.9.0修改 加粗框*/
                    ifrOutcome_SC[i].ruleSC.size = 3
                }
            }
        }
        //
        val ifrOutcome_SC = privateInfo.temp_show.Upload_SC.ifrOutcomeList_SC.ifrOutcome_SC
        // ==================== over 逻辑 start ================= 2024-6-21 ========
        Const.showKTmpLineSizeList.clear()
        var rOrLInfoY = if (showTmpCount > 0) {
            leftTopStartY + leftTopInfoHeight + infoDistance
        } else {
            leftTopStartY
        }
        //21
        for (i in ifrOutcome_SC.indices) {
            //
            val outcomePlayer = listOutcomePlayerArr[i]
            //F2头信息里regiontype是 1-框 2-线 3-点
            val isEnable_GZ = outcomePlayer.enable == 1.toByte()
            val isR_GZ = outcomePlayer.regiontype == 1
            val isL_GZ = outcomePlayer.regiontype == 2
            val isP_GZ = outcomePlayer.regiontype == 3
            if (isEnable_GZ && (isR_GZ || isL_GZ)) {
                val showTmpList: MutableList<Float> = mutableListOf()
                val showTmpFSCList: MutableList<HCUSBCameraSDKBy.FONT_SHOW_CONTROL> =
                    mutableListOf()
                //0-中心、1-最高、2-最低、3-平均
//                  val cenShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[0].bShow == 1.toByte()
                val maxShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow == 1.toByte()
                val minShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow == 1.toByte()
                val avgShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow == 1.toByte()
                if (maxShow) {
                    showTmpList.add(outcomePlayer.maxTmp)
                    val fontShowControl = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1]
                    showTmpFSCList.add(fontShowControl)
                }
                if (minShow) {
                    showTmpList.add(outcomePlayer.minTmp)
                    val fontShowControl = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2]
                    showTmpFSCList.add(fontShowControl)
                }
                if (avgShow) {
                    showTmpList.add(outcomePlayer.avrTmp)
                    val fontShowControl = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3]
                    showTmpFSCList.add(fontShowControl)
                }
                //reset
                ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1] =
                    HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2] =
                    HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3] =
                    HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                if (showTmpList.size > 0) {
                    outcomePlayer.maxTmp = showTmpList[0]
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1] = showTmpFSCList[0]
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow = 1
                }
                if (showTmpList.size > 1) {
                    outcomePlayer.minTmp = showTmpList[1]
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2] = showTmpFSCList[1]
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow = 1
                }
                if (showTmpList.size > 2) {
                    outcomePlayer.avrTmp = showTmpList[2]
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3] = showTmpFSCList[2]
                    ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow = 1
                }
                //
                Const.showKTmpLineSizeList.add(showTmpList.size)
                //over y
                ifrOutcome_SC[i].tempListSC.lefTopSC.pos.y = rOrLInfoY
                //
                rOrLInfoY += (1 + showTmpList.size) * rOrLInfoLineHeight + infoDistance
            }
        }
        // ==================== over 逻辑 end ==================== 2024-6-21 ========
    }

    private fun setRGB(red: Int, green: Int, blue: Int): Int {
        return red or (green shl 8) or (blue shl 16)
    }

    private fun setRGBA(red: Int, green: Int, blue: Int, alpha: Int): Int {
        return red or (green shl 8) or (blue shl 16) or (alpha shl 24)
//        return alpha or (red shl 8) or (green shl 16) or (blue  shl 24)
//        return Color.parseColor("#261075E4")
    }

    private fun getNewRegionType(regionType: Int): Int {
        //F2接口type里 1-点 2-线 3-框  F2头信息里regiontype是 1-框 2-线 3-点
        return when (regionType) {
            1 -> 3
            2 -> 2
            3 -> 1
            else -> regionType
        }
    }

    /**
     * tempValue 摄氏度
     */
    fun getPlayerTempFromC(
        tempValueC: Float,
        tempUnit: Int
    ): Float {
        //播放库tempUnit里 0摄氏度 1华氏度 2开尔文
        return when (tempUnit) {
            0 -> tempValueC
            1 -> TemperatureTool.celsius2Fahrenheit(tempValueC)
            2 -> TemperatureTool.celsius2Kelvin(tempValueC)
            else -> tempValueC
        }
    }

    fun getCTempFromPlayer(tempValue: Float, tempUnit: Int): Float {
        //播放库tempUnit里 0摄氏度 1华氏度 2开尔文
        return when (tempUnit) {
            0 -> tempValue
            1 -> TemperatureTool.fahrenheit2Celsius(tempValue)
            2 -> TemperatureTool.kelvin2Celsius(tempValue)
            else -> tempValue
        }
    }

    fun getPlayerTempUnit(enumTempUnit: Int, moduleType: ModuleType): Int {
        //===== 兼容逻辑 ================ start =====
        val isF23 = moduleType == ModuleType.F2ModuleType.F23
        if (!isF23 && Const.moduleConfig.f2ModuleVideoCodingType != 12) {
            //旧的 F2 固件头信息里 enumTempUnit 是  1摄氏温度 2华氏温度 3开尔文温度
            return when (enumTempUnit) {
                1 -> 0
                2 -> 1
                3 -> 2
                else -> enumTempUnit
            }
        }
        //===== 兼容逻辑 ================ end =====
        //播放库tempUnit里 0摄氏度 1华氏度 2开尔文
        //F2/F23头信息里enumTempUnit是  0 - 摄氏温度;1 - 华氏温度;2- 开尔文温度
        return enumTempUnit

    }

    fun getThermalPrivateInfo(
        thermalPrivateInfo: HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO,
        osdEnable: Boolean,
        alarmTempStatus: Int,
        alarmTempHighC: String,
        alarmTempLowC: String,
        tempAlarmCount: Int,
        previewRotateDegree: Int
    ): HCUSBCameraSDKBy.THERMAL_PRIVATE_INFO {
        //over------------  2024-6-21 start ----------------
        //
        var showTmpCount = 0
        if (thermalPrivateInfo.temp_show.Global_SC.tempListSC.lefTopSC.tempSC[0].bShow == 1.toByte()) {
            showTmpCount++
        }
        if (thermalPrivateInfo.temp_show.Global_SC.tempListSC.lefTopSC.tempSC[1].bShow == 1.toByte()) {
            showTmpCount++
        }
        if (thermalPrivateInfo.temp_show.Global_SC.tempListSC.lefTopSC.tempSC[2].bShow == 1.toByte()) {
            showTmpCount++
        }
        val leftTopStartY = if (false) 66 else (8 + 5)
        var leftTopInfoHeight = 0
        when (showTmpCount) {
            1 -> {
                leftTopInfoHeight = 38
            }

            2 -> {
                leftTopInfoHeight = (37.5 * 2).toInt()
            }

            3 -> {
                leftTopInfoHeight = 37 * 3
            }
        }
        val rOrLInfoLineHeight = 38
        val rOrLInfoHeight = 4 * rOrLInfoLineHeight
        val infoDistance = 6 + 8 + 5
        //over------------  2024-6-21 end ----------------

        val upload = thermalPrivateInfo.temp_Info.Upload
        val listOutcomePlayerArr = thermalPrivateInfo.temp_Info.Upload.ifrOutcomeList.ifrOutcome
        //
        upload.fontSize = rOrLInfoTextSize.toByte()
        //---------- configTempInfo --------------------
        thermalPrivateInfo.temp_Info.apply {
            //处理坐标
            for (point in GlobalInfo.points) {
//                if (point == null) {
//                    continue
//                }
                val pointStream = Point(point.x, point.y)
                //从FPGA头信息获取
                val pointView =
                    PointHelper.convertPointView(pointStream, previewRotateDegree)
                point.x = pointView.x
                point.y = pointView.y
            }
            //
            var kId = 0
            var lId = 0
            var pId = 0
            for (i in listOutcomePlayerArr.indices) {
                val outcomePlayer = listOutcomePlayerArr[i]
                if (outcomePlayer == null) {
                    continue
                }
                //F2头信息里regiontype是 1-框 2-线 3-点
                val name = when (outcomePlayer.regiontype) {
                    //F2头信息里regiontype是 1-框 2-线 3-点
                    1 -> {
                        kId++
//                        "K${kId}"
                        "R${kId}"
                    }

                    2 -> {
                        lId++
                        "L${lId}"
                    }

                    3 -> {
                        pId++
                        "P${pId}"
                    }

                    else -> {
                        "K0"
                    }
                }
                System.arraycopy(name.toByteArray(), 0, outcomePlayer.name, 0, 2)

                //处理坐标
                val outcomePointMax = outcomePlayer.points[0]  //0-最高温
                if (outcomePointMax != null) {
                    val pointStream = Point(outcomePointMax.x, outcomePointMax.y)
                    //从FPGA头信息获取
                    val pointView =
                        PointHelper.convertPointViewForUploadPoint(pointStream, previewRotateDegree)
                    outcomePointMax.x = pointView.x
                    outcomePointMax.y = pointView.y
//                Log.e(
//                    TAG,
//                    "invoke: ssddss outcomeInfoPointMax=${outcomePointMax.x} ${outcomePointMax.y}"
//                )
                }
                val outcomePointMin = outcomePlayer.points[1]  //1-最低温
                if (outcomePointMin != null) {
                    val pointStream = Point(outcomePointMin.x, outcomePointMin.y)
                    //从FPGA头信息获取
                    val pointView =
                        PointHelper.convertPointViewForUploadPoint(pointStream, previewRotateDegree)
                    outcomePointMin.x = pointView.x
                    outcomePointMin.y = pointView.y
                }
//                            outcome.polygon.pointNum = 0
                for (index in outcomePlayer.polygon.pointList.indices) {
                    if (index >= outcomePlayer.polygon.pointNum) {
                        break
                    }
                    val ifrPoint = outcomePlayer.polygon.pointList[index]
                    val pointStream = Point(ifrPoint.x, ifrPoint.y)
                    //从FPGA头信息获取
                    val pointView =
                        PointHelper.convertPointViewForUpload(pointStream, previewRotateDegree)
                    ifrPoint.x = pointView.x
                    ifrPoint.y = pointView.y
                    //
//                    if (name.contains("L")) {
//                    Log.e(TAG, "getThermalPrivateInfo: xian 送播放 start2222=${ifrPoint.x} ${ifrPoint.y}")
//                    }
//                if (ifrPoint.x==176&&ifrPoint.y==241){
//                    ifrPoint.x = 176
//                    ifrPoint.y = 29
//                }
//                if (ifrPoint.x==220&&ifrPoint.y==29){
//                    ifrPoint.x = 220
//                    ifrPoint.y = 241
//                }
                }

                if (Const.moduleConfig.f2ModuleVideoCodingType == 12) {
                    //2024-5-14 附加逻辑--兼容IOS手机下发的数据
                    if (outcomePlayer.regiontype == 1) {
                        //框 修正
                        if (outcomePlayer.polygon.pointList.size >= 4) {
                            //框的四个点
                            val point_0 = outcomePlayer.polygon.pointList[0] //init
                            var minX = point_0.x //init
                            var minY = point_0.y //init
                            var maxX = point_0.x //init
                            var maxY = point_0.y //init
                            for (index in 0 until 4) {
                                val point = outcomePlayer.polygon.pointList[index]
                                minX = min(point.x, minX)
                                minY = min(point.y, minY)
                                //
                                maxX = max(point.x, maxX)
                                maxY = max(point.y, maxY)
                            }
                            //覆写4个点
                            outcomePlayer.polygon.pointList[0].x = minX
                            outcomePlayer.polygon.pointList[0].y = minY
                            outcomePlayer.polygon.pointList[1].x = maxX
                            outcomePlayer.polygon.pointList[1].y = minY
                            outcomePlayer.polygon.pointList[2].x = maxX
                            outcomePlayer.polygon.pointList[2].y = maxY
                            outcomePlayer.polygon.pointList[3].x = minX
                            outcomePlayer.polygon.pointList[3].y = maxY
                        }
                    }
                }

            }
        }

        //---------- configTempShow --------------------
        thermalPrivateInfo.temp_show.apply {
//            Global_SC.tempListSC.lefTopSC.nameSC = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
            Global_SC.tempListSC.lefTopSC.nameSC.fontSize = leftTopInfoTextSize
            //Global_SC-tempListSC-lefTopSC-tempSC
            //0-中心、1-最高、2-最低、3-平均
            for (i in Global_SC.tempListSC.lefTopSC.tempSC.indices) {
//                Global_SC.tempListSC.lefTopSC.tempSC[i] = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                Global_SC.tempListSC.lefTopSC.tempSC[i].fontSize = leftTopInfoTextSize
            }
            Global_SC.tempListSC.lefTopSC.tempSC[0].fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.lefTopSC.tempSC[1].fontSize = leftTopInfoTextSize
            Global_SC.tempListSC.lefTopSC.tempSC[2].fontSize = leftTopInfoTextSize

            Global_SC.tempListSC.ruleAroundSC.nameSC.fontSize = leftTopInfoTextSize

            //Global_SC-tempListSC-ruleAroundSC-tempSC 全屏测温光标旁边的温度
            //0-中心、1-最高、2-最低、3-平均
            for (i in Global_SC.tempListSC.ruleAroundSC.tempSC.indices) {
//                Global_SC.tempListSC.ruleAroundSC.tempSC[i] = HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                Global_SC.tempListSC.ruleAroundSC.tempSC[i].fontSize = rOrLInfoTextSize
            }
//            for (i in Global_SC.cursorSC.indices) {
//                Global_SC.cursorSC[i] = HCUSBCameraSDKBy.SHAPE_SHOW_CONTROL()
//            }
            Global_SC.cursorSC[0].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
            Global_SC.cursorSC[1].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
            Global_SC.cursorSC[2].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗

            Global_SC.cursorSC[0].res[0] = cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
            Global_SC.cursorSC[0].res[1] = cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
            Global_SC.cursorSC[1].res[0] = cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
            Global_SC.cursorSC[1].res[1] = cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
            Global_SC.cursorSC[2].res[0] = cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
            Global_SC.cursorSC[2].res[1] = cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
            //附加逻辑===================== start =================
            if (!osdEnable) {
                Global_SC.tempListSC.lefTopSC.nameSC.bShow = 0
                Global_SC.tempListSC.lefTopSC.tempSC[0].bShow = 0
                Global_SC.tempListSC.lefTopSC.tempSC[1].bShow = 0
                Global_SC.tempListSC.lefTopSC.tempSC[2].bShow = 0
                Global_SC.tempListSC.ruleAroundSC.bShow = 0
                Global_SC.tempListSC.ruleAroundSC.nameSC.bShow = 0
                Global_SC.cursorSC[0].bShow = 0
                Global_SC.cursorSC[1].bShow = 0
                Global_SC.cursorSC[2].bShow = 0
            }
            //附加逻辑===================== end =================
//            Upload_SC.ifrOutcomeList_SC.apply {
            thermalPrivateInfo.temp_show.Upload_SC.ifrOutcomeList_SC.apply {
                //
                var rOrLCount = 0
                for (i in ifrOutcome_SC.indices) {
                    //21
                    val outcomePlayer = listOutcomePlayerArr[i]
                    if (outcomePlayer == null) {
                        continue
                    }
                    val privateTempInfo = thermalPrivateInfo.temp_Info
                    //播放库tempUnit里 0摄氏度 1华氏度 2开尔文
                    val gTempUnit = privateTempInfo.GlobalInfo.tempUnit
                    val tempUnit = privateTempInfo.Upload.tempUnit
                    //OsdBg
                    val rMax = outcomePlayer.maxTmp
                    val rMin = outcomePlayer.minTmp
                    //温度值恢复成摄氏度的值
                    val rMaxC = getCTempFromPlayer(rMax, gTempUnit)
                    val rMinC = getCTempFromPlayer(rMin, gTempUnit)
                    var kuang_Name_Line_RGB = whiteRGB
                    val name = String(outcomePlayer.name)
                    //F2头信息里regiontype是 1-框 2-线 3-点
                    val isEnable_GZ = outcomePlayer.enable == 1.toByte()
                    val isR_GZ = outcomePlayer.regiontype == 1
                    val isL_GZ = outcomePlayer.regiontype == 2
                    val isP_GZ = outcomePlayer.regiontype == 3
                    //if (name.contains("K1")) {
                    if (name.contains("R1")) {
                        Log.e(
                            TAG,
                            "_C1: alarmTempStatus=$alarmTempStatus rMaxC=${rMaxC} rMinC=${rMinC} tempAlarmCount=$tempAlarmCount"
                        )
                        if (alarmTempStatus == 1) {
                            //高温
                            if (rMaxC > alarmTempHighC.toFloat() && tempAlarmCount > 1) { //1的目的是和报警声音和震动保持一致，因为报警声音和震动是有3s后退迟的
//                    if (rMaxC > alarmTemp.toFloat() && tempAlarmCount > 0) {//0 变红太早
                                kuang_Name_Line_RGB = alarmRGB
                            } else {
                                kuang_Name_Line_RGB = whiteRGB
                            }
                        } else if (alarmTempStatus == 2) {
                            //低温
                            if (rMinC < alarmTempLowC.toFloat() && tempAlarmCount > 1) { //1的目的是和报警声音和震动保持一致，因为报警声音和震动是有3s后退迟的
                                kuang_Name_Line_RGB = yellowRGB
                            } else {
                                kuang_Name_Line_RGB = whiteRGB
                            }
                        } else {
                            //关闭
                            kuang_Name_Line_RGB = whiteRGB
                        }
                    }
                    //========= 视觉展示的优化逻辑：规则标题消失和温度文字同步消失===== start ===========
                    var theBoxGzHasShow = false
                    //0-中心、1-最高、2-最低、3-平均
                    val cenShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[0].bShow == 1.toByte()
                    val maxShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow == 1.toByte()
                    val minShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow == 1.toByte()
                    val avgShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow == 1.toByte()
                    if (cenShow || maxShow || minShow || avgShow) {
                        theBoxGzHasShow = true
                    }
//                    Log.e(
//                        TAG,
//                        "getThermalPrivateInfo: index=$i regiontype=${outcomePlayer.regiontype} isP_GZ=$isP_GZ isEnable_GZ=$isEnable_GZ"
//                    )
//                ifrOutcome_SC[i].tempListSC.lefTopSC.bShow = if (theBoxGzHasShow) 1 else 0
                    //本意是这句代码决定显示隐藏，但是好像不起作用，于是改用上面这句更直接粗暴--2024年2月5日 FPGA已经改好
                    //ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.bShow = if (theBoxGzHasShow) 1 else 0 //好像无效
                    //========= 视觉展示的优化逻辑：规则标题消失和温度文字同步消失===== end ==========
                    ifrOutcome_SC[i].tempListSC.lefTopSC.bShow = if (isP_GZ) 0 else 1 //2024-4-18
                    ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.fontSize = rOrLInfoTextSize
                    //
                    ifrOutcome_SC[i].cursorSC[0].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
                    ifrOutcome_SC[i].cursorSC[1].size = cursorSize //绘制十字光标中心点的大小--光标点粗/光标线粗
                    for (j in ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC.indices) {
                        //
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[j].fontSize =
                            rOrLInfoTextSize
                        //
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[j].fontSize =
                            rOrLInfoTextSize
                    }
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.fontSize = rOrLInfoTextSize
                    ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.colorRGBA = kuang_Name_Line_RGB
                    //
                    // 0-最高温光标;1-最低温光标
                    ifrOutcome_SC[i].cursorSC[0].res[0] =
                        cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
                    ifrOutcome_SC[i].cursorSC[0].res[1] =
                        cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
                    //
                    ifrOutcome_SC[i].cursorSC[1].res[0] =
                        cursorDistance1 //2023-8-10 add 绘制十字光标线离中心点近端距离 临时占用
                    ifrOutcome_SC[i].cursorSC[1].res[1] =
                        cursorDistance2 //2023-8-10 add 绘制十字光标线离中心点远端距离 临时占用
                    ifrOutcome_SC[i].ruleSC.colorRGBA = kuang_Name_Line_RGB //框线的颜色
                    //附加逻辑===================== start =================
                    if (!osdEnable) {
                        ifrOutcome_SC[i].tempListSC.lefTopSC.bShow = 0
                        ifrOutcome_SC[i].tempListSC.lefTopSC.nameSC.bShow = 0 //好像无效
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow = 0
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow = 0
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow = 0
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.bShow = 0
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.nameSC.bShow = 0
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[1].bShow = 0
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[2].bShow = 0
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.tempSC[3].bShow = 0
                        ifrOutcome_SC[i].cursorSC[0].bShow = 0
                        ifrOutcome_SC[i].cursorSC[1].bShow = 0
                        ifrOutcome_SC[i].cursorSC[0].res[0] = 0
                        ifrOutcome_SC[i].cursorSC[0].res[1] = 0
                        ifrOutcome_SC[i].cursorSC[1].res[0] = 0
                        ifrOutcome_SC[i].cursorSC[1].res[1] = 0
                        ifrOutcome_SC[i].ruleSC.bShow = 0 //无效
                        ifrOutcome_SC[i].ruleSC.size = 0
                    }
                    //附加逻辑===================== end =================
                    //
                    if (isEnable_GZ && (isR_GZ || isL_GZ)) {
                        rOrLCount++
                    }
                    //
                    ifrOutcome_SC[i].tempListSC.lefTopSC.pos.y =
//                        if (enableCenterTem || enableHighTem || enableLowTem) {
//                            leftTopStartY + leftTopInfoHeight + kuangInfoHeight * (kuangId - 1) //屏幕左上侧 K1/R1、K2/R2 等的坐标y
//                        } else {
//                            leftTopStartY + kuangInfoHeight * (kuangId - 1) //屏幕左上侧 K1/R1、K2/R2 等的坐标y
//                        }
                            //
//                        if (showTmpCount > 0) {
//                            leftTopStartY + leftTopInfoHeight + infoDistance * kuangId + kuangInfoHeight * (kuangId - 1)
//                        } else {
//                            leftTopStartY + infoDistance * (kuangId - 1) + kuangInfoHeight * (kuangId - 1)
//                        }
                        if (showTmpCount > 0) {
                            leftTopStartY + leftTopInfoHeight + infoDistance * rOrLCount + rOrLInfoHeight * (rOrLCount - 1)
                        } else {
                            leftTopStartY + infoDistance * (rOrLCount - 1) + rOrLInfoHeight * (rOrLCount - 1)
                        }
                    //坐标已经在前面转过了
                    if (outcomePlayer.polygon.pointNum == 4) {

                    } else if (outcomePlayer.polygon.pointNum == 2) {
                        val startP = outcomePlayer.polygon.pointList[0]
                        val endP = outcomePlayer.polygon.pointList[1]
                        val minX = min(startP.x, endP.x)
                        val minY = min(startP.y, endP.y)
                        Log.e(
                            TAG,
                            "getThermalPrivateInfo: 预览坐标 startP X=${startP.x} startP Y=${startP.y}"
                        )
                        Log.e(
                            TAG,
                            "getThermalPrivateInfo: 预览坐标 endP X=${endP.x} endP Y=${endP.y}"
                        )
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.pos.x =
                            minX + abs(endP.x - startP.x) / 2
                        ifrOutcome_SC[i].tempListSC.ruleAroundSC.pos.y =
                            minY + abs(endP.y - startP.y) / 2
                    } else if (outcomePlayer.polygon.pointNum == 1) {

                    }


                }
                // ==================== over 逻辑 start ================= 2024-6-21 ========
                Const.showKTmpLineSizeList.clear()
                var rOrLInfoY = if (showTmpCount > 0) {
                    leftTopStartY + leftTopInfoHeight + infoDistance
                } else {
                    leftTopStartY
                }
                //21
                for (i in ifrOutcome_SC.indices) {
                    //
                    val outcomePlayer = listOutcomePlayerArr[i]
                    //F2头信息里regiontype是 1-框 2-线 3-点
                    val isEnable_GZ = outcomePlayer.enable == 1.toByte()
                    val isR_GZ = outcomePlayer.regiontype == 1
                    val isL_GZ = outcomePlayer.regiontype == 2
                    val isP_GZ = outcomePlayer.regiontype == 3
                    if (isEnable_GZ && (isR_GZ || isL_GZ)) {
                        val showTmpList: MutableList<Float> = mutableListOf()
                        val showTmpFSCList: MutableList<HCUSBCameraSDKBy.FONT_SHOW_CONTROL> =
                            mutableListOf()
                        //0-中心、1-最高、2-最低、3-平均
//                  val cenShow = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[0].bShow == 1.toByte()
                        val maxShow =
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow == 1.toByte()
                        val minShow =
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow == 1.toByte()
                        val avgShow =
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow == 1.toByte()
                        if (maxShow) {
                            showTmpList.add(outcomePlayer.maxTmp)
                            val fontShowControl = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1]
                            showTmpFSCList.add(fontShowControl)
                        }
                        if (minShow) {
                            showTmpList.add(outcomePlayer.minTmp)
                            val fontShowControl = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2]
                            showTmpFSCList.add(fontShowControl)
                        }
                        if (avgShow) {
                            showTmpList.add(outcomePlayer.avrTmp)
                            val fontShowControl = ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3]
                            showTmpFSCList.add(fontShowControl)
                        }
                        //reset
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1] =
                            HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2] =
                            HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                        ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3] =
                            HCUSBCameraSDKBy.FONT_SHOW_CONTROL()
                        if (showTmpList.size > 0) {
                            outcomePlayer.maxTmp = showTmpList[0]
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1] = showTmpFSCList[0]
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[1].bShow = 1
                        }
                        if (showTmpList.size > 1) {
                            outcomePlayer.minTmp = showTmpList[1]
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2] = showTmpFSCList[1]
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[2].bShow = 1
                        }
                        if (showTmpList.size > 2) {
                            outcomePlayer.avrTmp = showTmpList[2]
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3] = showTmpFSCList[2]
                            ifrOutcome_SC[i].tempListSC.lefTopSC.tempSC[3].bShow = 1
                        }
                        //
                        Const.showKTmpLineSizeList.add(showTmpList.size)
                        //over y
                        ifrOutcome_SC[i].tempListSC.lefTopSC.pos.y = rOrLInfoY
                        //
                        rOrLInfoY += (1 + showTmpList.size) * rOrLInfoLineHeight + infoDistance
                    }
                }
                // ==================== over 逻辑 end ==================== 2024-6-21 ========
            }
        }
        return thermalPrivateInfo
    }
}
