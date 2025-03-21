package com.hik.viewer.ui.colorful

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.util.Log
import java.util.Locale


/**
 * Created by zhufangquan on 2024/3/13.
 */
object RGBHelper {
    private const val TAG = "RGBHelper"
    private const val COLOR_MAX_INT = 256
    fun getBmpFromRgbPoint(
        pointNumArr: Array<Int>,
        rgbArr: Array<Int>,
        bmpHeight: Int,
        degrees: Float = 0F
    ): Pair<Bitmap?, Array<String>?> {
        //            val rgb1 = Color.rgb(0, 0, 100)
//            val rgb2 = Color.rgb(230, 255, 8)
//            val rgb3 = Color.rgb(0, 255, 255)
//            Log.e(TAG, "onCreate----mmm---java: Math.round(0.5)=${Math.round(0.5)}")
//            Log.e(TAG, "onCreate----mmm---java: Math.round(176.5)=${Math.round(176.5)}")
//            Log.e(TAG, "onCreate----mmm---java: Math.rint(0.5)=${Math.rint(0.5)}")
//            Log.e(TAG, "onCreate----mmm---java: Math.rint(176.5)=${Math.rint(176.5)}")
//            Log.e(TAG, "onCreate----mmm---kotlin: 0.5.roundToInt()=${0.5.roundToInt()}")
//            Log.e(TAG, "onCreate----mmm---kotlin: 176.5.roundToInt()=${176.5.roundToInt()}")
//            Log.e(TAG, "onCreate----mmm---kotlin: 0.5.toInt()=${0.5.toInt()}")
//            Log.e(TAG, "onCreate----mmm---kotlin: 176.5.toInt()=${176.5.toInt()}")
//            Log.e(TAG, "onCreate----mmm---kotlin: round(0.5)}=${round(0.5)}")
//            Log.e(TAG, "onCreate----mmm---kotlin: round(176.5)=${round(176.5)}")
//            var bd01 =  BigDecimal("0.5").setScale(0, RoundingMode.HALF_EVEN)
//            var bd02 =  BigDecimal("176.5").setScale(0, RoundingMode.HALF_EVEN)
//            Log.e(TAG, "onCreate----mmm---java: BigDecimal(\"0.5\") HALF_EVEN=${bd01}")
//            Log.e(TAG, "onCreate----mmm---java: BigDecimal(\"176.5\") HALF_EVEN=${bd02}")
//             bd01 =  BigDecimal("0.5").setScale(0, RoundingMode.HALF_UP)
//             bd02 =  BigDecimal("176.5").setScale(0, RoundingMode.HALF_UP)
//            Log.e(TAG, "onCreate----mmm---java: BigDecimal(\"0.5\") HALF_UP=${bd01}")
//            Log.e(TAG, "onCreate----mmm---java: BigDecimal(\"176.5\") HALF_UP=${bd02}")
//             bd01 =  BigDecimal("0.5").setScale(0, RoundingMode.HALF_DOWN)
//             bd02 =  BigDecimal("176.5").setScale(0, RoundingMode.HALF_DOWN)
//            Log.e(TAG, "onCreate----mmm---java: BigDecimal(\"0.5\") HALF_DOWN=${bd01}")
//            Log.e(TAG, "onCreate----mmm---java: BigDecimal(\"176.5\") HALF_DOWN=${bd02}")

//            val pointNumArr = arrayOf(256) //一段
//        val pointNumArr = arrayOf(150, 106) //二段
//            val pointNumArr = arrayOf(50,98,108) //三段

//            val rgb1 = arrayOf(0, 0, 100)
//            val rgb2 = arrayOf(230, 255, 8)
//            val rgb3 = arrayOf(0, 255, 255)
//        val rgb1 = Color.rgb(0, 0, 100)
//        val rgb2 = Color.rgb(230, 255, 8)
//        val rgb3 = Color.rgb(0, 255, 255)
//            val rgb4 = Color.rgb(0, 255, 255)

//            val rgbArr = arrayOf(rgb1,rgb2)  //一段
//        val rgbArr = arrayOf(rgb1, rgb2, rgb3) //二段
//            val rgbArr = arrayOf(rgb1,rgb2,rgb3,rgb4) //三段

        Log.e(TAG, "getBmpFromRgbPoint: ============================")
        for (i in pointNumArr.indices) {
            val pointNum = pointNumArr[i]
            Log.e(TAG, "getBmpFromRgbPoint: i=$i pointNum=$pointNum")
        }
        for (i in rgbArr.indices) {
            val rgb = rgbArr[i]
            Log.e(TAG, "getBmpFromRgbPoint: i=$i rgb=$rgb")
        }

        if (pointNumArr.size != rgbArr.size - 1) {
            return Pair(null, null)
        }

        var redArr = IntArray(0)
        var greenArr = IntArray(0)
        var blueArr = IntArray(0)
        for (i in pointNumArr.indices) {
            val rgbStart = rgbArr[i]
            val rgbEnd = rgbArr[i + 1]
            Log.e(TAG, "onCreate:sss i=$i rgbStart=$rgbStart rgbEnd=$rgbEnd")
            //
            val pointNum = pointNumArr[i]
            val rgbArrTriple = createRgbBarByTwoPoint(rgbStart, rgbEnd, pointNum)
            //
            val redArray = rgbArrTriple.first
            val greenArray = rgbArrTriple.second
            val blueArray = rgbArrTriple.third
            redArr += redArray
            greenArr += greenArray
            blueArr += blueArray
        }
        //
//            val rgbArrTriple1 = createRgbBarByTwoPoint(rgb1.toIntArray(), rgb2.toIntArray(), 150)
//            val redArray1 = rgbArrTriple1.first
//            val greenArray1 = rgbArrTriple1.second
//            val blueArray1 = rgbArrTriple1.third
//
//            val rgbArrTriple2 = createRgbBarByTwoPoint(rgb2.toIntArray(), rgb3.toIntArray(), 106)
//            val redArray2 = rgbArrTriple2.first
//            val greenArray2 = rgbArrTriple2.second
//            val blueArray2 = rgbArrTriple2.third
//
//            val redArray = redArray1 + redArray2
//            val greenArray = greenArray1 + greenArray2
//            val blueArray = blueArray1 + blueArray2

        val width = COLOR_MAX_INT
//        val height = 50
        val height = bmpHeight


        val rgbCC = IntArray(width)
        for (i in 0 until width) {
            val redData = redArr[i]
            val greenData = greenArr[i]
            val blueData = blueArr[i]
            rgbCC[i] = Color.rgb(redData, greenData, blueData)
        }

        var argbPixelsArr = IntArray(0)
        for (i in 0 until width) {
            argbPixelsArr += rgbCC

        }
        Log.e(
            TAG,
            "onCreate:sss width*height=${width * height} argbPixelsArr.size=${argbPixelsArr.size}"
        )
        var bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(argbPixelsArr, 0, width, 0, 0, width, height)
        //
        val matrix = Matrix()
        matrix.preRotate(degrees)
        bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, false);

//        val imageView: ImageView = findViewById(R.id.iv)
//        imageView.setImageBitmap(bitmap)


//            val argbPixelsArr = IntArray(width*height)
//            bitmap.getPixels(argbPixelsArr,0,width,0,0,width, height)

//            val colour: Int = bitmap.getPixel(x, y)
////            val colour: Color = bitmap.getColor(x, y)
//
//
//            val red = Color.red(colour)
//            val green = Color.green(colour)
//            val blue = Color.blue(colour)
//            val alpha = Color.alpha(colour)


        val sssSB = StringBuilder()
        //
        val yCbCrHexStrArr = Array(width) { "" }
        for (i in yCbCrHexStrArr.indices) {
            val redData = redArr[i]
            val greenData = greenArr[i]
            val blueData = blueArr[i]
            Log.e(TAG, "onCreate----sss: ($redData,$greenData,$blueData)")
            val yCbCrArray = rgb2YCbCr(redData, greenData, blueData)
            var yInt = Math.round(yCbCrArray[0]).toInt()
            var cbInt = Math.round(yCbCrArray[1]).toInt()
            var crInt = Math.round(yCbCrArray[2]).toInt()
            //修正
            if (yInt >= 256) {
                yInt = 255
            }
            if (cbInt >= 256) {
                cbInt = 255
            }
            if (crInt >= 256) {
                crInt = 255
            }
//                val crInt2 = yCbCrArray[2].toFloat().roundToInt()
//                val crInt3 = Math.round(yCbCrArray[2].toFloat())

//                val yBytes =  Integer.toHexString(yInt).toUpperCase(Locale.getDefault()).toByteArray()
//                val cbBytes =  Integer.toHexString(cbInt).toUpperCase(Locale.getDefault()).toByteArray()
//                val crBytes =  Integer.toHexString(crInt).toUpperCase(Locale.getDefault()).toByteArray()
//                val y = ByteArrayTool.bytesToInt(yBytes, ByteOrder.LITTLE_ENDIAN)
//                val cb = ByteArrayTool.bytesToInt(yBytes, ByteOrder.LITTLE_ENDIAN)
//                val cr = ByteArrayTool.bytesToInt(yBytes, ByteOrder.LITTLE_ENDIAN)
//                val yBytes = ByteArrayTool.intToBytes(yInt)
//                val cbBytes = ByteArrayTool.intToBytes(cbInt)
//                val crBytes = ByteArrayTool.intToBytes(crInt)
//                val yBd =  BigDecimal(yCbCrArray[0].toString()).setScale(1, BigDecimal.ROUND_HALF_UP).toFloat()
//                val cbBd =  BigDecimal(yCbCrArray[1].toString()).setScale(1, BigDecimal.ROUND_HALF_UP).toFloat()
//                val crBd =  BigDecimal(yCbCrArray[2].toString()).setScale(1, BigDecimal.ROUND_HALF_UP).toFloat()
//                val yS = yCbCrArray[0].toString()
//                val cbS = yCbCrArray[1].toString()
//                val crS = yCbCrArray[2].toString()
//                Log.e(TAG, "onCreateeee----eee: yS=$yS cbS=$cbS crS=$crS")
//                val yBd =  BigDecimal(yS).setScale(0, RoundingMode.HALF_EVEN)
//                val cbBd =  BigDecimal(cbS).setScale(0, RoundingMode.HALF_EVEN)
//                val crBd =  BigDecimal(crS).setScale(0, RoundingMode.HALF_EVEN)
//                Log.e(TAG, "onCreateeee----eee: yBd=$yBd cbBd=$cbBd crBd=$crBd")
//                val yInt = yBd.toInt()
//                val cbInt = cbBd.toInt()
//                val crInt = crBd.toInt()
            Log.e(TAG, "onCreateeee----eee: yInt=$yInt cbInt=$cbInt crInt=$crInt")

            var y = Integer.toHexString(yInt).toUpperCase(Locale.getDefault())
            var cb = Integer.toHexString(cbInt).toUpperCase(Locale.getDefault())
            var cr = Integer.toHexString(crInt).toUpperCase(Locale.getDefault())
            if (y.length == 1) {
                y = "0$y"
            }
            if (cb.length == 1) {
                cb = "0$cb"
            }
            if (cr.length == 1) {
                cr = "0$cr"
            }
            val hexStr = "0x$cb$y$cr$y"
            Log.e(TAG, "onCreate----eee: y=$y cb=$cb cr=$cr hexStr=$hexStr")
//            yCbCrHexArr[i] = Integer.decode(hexStr)
//            yCbCrHexArr[i] = java.lang.Long.parseLong(hexStr, 16).toInt()
//            yCbCrHexArr[i] = BigInteger(hexStr, 16)
//            yCbCrHexArr[i] = Integer.parseInt("0x$cb$y$cr$y",16) //0xA40A7A0A
            yCbCrHexStrArr[i] = hexStr
            sssSB.append("${hexStr},")
            if ((i + 1) % 64 == 0) {
                sssSB.append("\r\n")
            }

        }
        val result = sssSB.toString()
        Log.e(TAG, "onCreate----result=${result}")

        return Pair(bitmap, yCbCrHexStrArr)
    }

    private fun createRgbBarByTwoPoint(
        rgbStart: Int,
        rgbEnd: Int,
        pointNum: Int
    ): Triple<IntArray, IntArray, IntArray> {
        val redStart = Color.red(rgbStart)
        val redEnd = Color.red(rgbEnd)
        val redArray = if (redEnd == redStart) {
//          arrayR = ones(1,pointNum)*rgbEnd[1];
            IntArray(pointNum) { redStart }
        } else {
//          arrayR = round(rgbStart[1]:((rgbEnd[1]-rgbStart[1])/(pointNum-1)):rgbEnd[1])
            val xl = 1.0F * (redEnd - redStart) / (pointNum - 1)
//            IntArray(pointNum) { (redStart + it * xl).roundToInt() }
            IntArray(pointNum) { Math.round(redStart + it * xl.toDouble()).toInt() }
        }

        val greenStart = Color.green(rgbStart)
        val greenEnd = Color.green(rgbEnd)
        val greenArray = if (greenEnd == greenStart) {
            IntArray(pointNum) { greenStart }
        } else {
            val xl = 1.0F * (greenEnd - greenStart) / (pointNum - 1)
//            IntArray(pointNum) { (greenStart + it * xl).roundToInt() }
            IntArray(pointNum) { Math.round(greenStart + it * xl.toDouble()).toInt() }
        }
        //
        val blueStart = Color.blue(rgbStart)
        val blueEnd = Color.blue(rgbEnd)
        val blueArray = if (blueEnd == blueStart) {
            IntArray(pointNum) { blueStart }
        } else {
            val xl = 1.0F * (blueEnd - blueStart) / (pointNum - 1)
//            IntArray(pointNum) { (blueStart + it * xl).roundToInt() }
            IntArray(pointNum) { Math.round(blueStart + it * xl.toDouble()).toInt() }
        }
        return Triple(redArray, greenArray, blueArray)
    }

    private fun createRgbBarByTwoPointOld(
        rgbStart: IntArray,
        rgbEnd: IntArray,
        pointNum: Int
    ): Triple<IntArray, IntArray, IntArray> {
        val redStart = rgbStart[0]
        val redEnd = rgbEnd[0]
        val redArray = if (redEnd == redStart) {
//          arrayR = ones(1,pointNum)*rgbEnd[1];
            IntArray(pointNum) { redStart }
        } else {
//          arrayR = round(rgbStart[1]:((rgbEnd[1]-rgbStart[1])/(pointNum-1)):rgbEnd[1])
            val xl = 1.0F * (redEnd - redStart) / (pointNum - 1)
//            IntArray(pointNum) { (redStart + it * xl).roundToInt() }
            IntArray(pointNum) { Math.rint(redStart + it * xl.toDouble()).toInt() }
        }

        val greenStart = rgbStart[1]
        val greenEnd = rgbEnd[1]
        val greenArray = if (greenEnd == greenStart) {
            IntArray(pointNum) { greenStart }
        } else {
            val xl = 1.0F * (greenEnd - greenStart) / (pointNum - 1)
//            IntArray(pointNum) { (greenStart + it * xl).roundToInt() }
            IntArray(pointNum) { Math.rint(greenStart + it * xl.toDouble()).toInt() }
        }
        //
        val blueStart = rgbStart[2]
        val blueEnd = rgbEnd[2]
        val blueArray = if (blueEnd == blueStart) {
            IntArray(pointNum) { blueStart }
        } else {
            val xl = 1.0F * (blueEnd - blueStart) / (pointNum - 1)
//            IntArray(pointNum) { (blueStart + it * xl).roundToInt() }
            IntArray(pointNum) { Math.rint(blueStart + it * xl.toDouble()).toInt() }
        }
        return Triple(redArray, greenArray, blueArray)
    }

    private fun createRgbBarByTwoPoint2(rgbStart: Int, rgbEnd: Int, pointNum: Int) {
//        var [arrayR,arrayG,arrayB]
//        val arrayR =  FloatArray(pointNum)
//        val rowSize = 24
////        val colSize = 256
//        val colSize = 26
//        val redArray2D = Array(rowSize) { Array(colSize) {0} }
//        for (row in redArray2D.indices) {
//            val colData = redArray2D[row]
//            for (col in colData.indices) {
//                val index = row * colData.size + col
//                val data = redArray2D[row][col]
//                Log.e(TAG, "createRgbBarByTwoPoint: ($row，$col)=${index}=${data} ")
////                array2D[row][col] = shortArr[index]
//            }
//        }
//        val greenArray2D = Array(rowSize) { Array(colSize) {0} }
//        val blueArray2D = Array(rowSize) { Array(colSize) {0} }
        if (Color.red(rgbEnd) == Color.red(rgbStart)) {
//            arrayR = ones(1,pointNum)*Color.red(rgbEnd)
            val redArray2D = Array(1) { Array(pointNum) { Color.red(rgbEnd) } }
        } else {
            //    10  (20-10)/(5-1)=10/4=2.5   20
            //10 12.5 15 17.5 20
//            arrayR = round(Color.red(rgbStart):((Color.red(rgbEnd)-Color.red(rgbStart))/(pointNum-1)):Color.red(rgbEnd))
            val xl = 1.0F * (Color.red(rgbEnd) - Color.red(rgbStart)) / (pointNum - 1)
            val redArray2D = Array(1) { Array(pointNum) { Color.red(rgbEnd) + it * xl } }
//        val xl = 1.0F*(20-10)/(5-1)
//        Log.e(TAG, "createRgbBarByTwoPoint:xl=$xl ")
//        val redArray2D = Array(1) { FloatArray(5) { index -> 10.0f+index*xl} }
//                for (row in redArray2D.indices) {
//            val colData = redArray2D[row]
//            for (col in colData.indices) {
//                val index = row * colData.size + col
//                val data = redArray2D[row][col]
//                Log.e(TAG, "createRgbBarByTwoPoint: ($row，$col)=${index}=data=$data dataaa=${round(data)} ")
////                array2D[row][col] = shortArr[index]
//            }
//        }
        }
//
//
//        if (Color.green(rgbEnd) == Color.green(rgbStart))
//            arrayG = ones(1,pointNum)*Color.green(rgbEnd);
//        else
//            arrayG = round(Color.green(rgbStart):((Color.green(rgbEnd)-Color.green(rgbStart))/(pointNum-1)):Color.green(rgbEnd));
//        end
//
//        if (Color.blue(rgbEnd)  == Color.blue(rgbStart))
//            arrayB = ones(1,pointNum)*Color.blue(rgbEnd);
//        else
//            arrayB = round(Color.blue(rgbStart):((Color.blue(rgbEnd)-Color.blue(rgbStart))/(pointNum-1)):Color.blue(rgbEnd));
//        end
//        end
    }


    private fun rgb2YCbCr(r: Int, g: Int, b: Int): DoubleArray {
        val y = 0.299 * r + 0.587 * g + 0.114 * b
        val cb = -0.1687 * r - 0.3313 * g + 0.5 * b + 128.0
        val cr = 0.5 * r - 0.4187 * g - 0.0813 * b + 128.0
        val yCbCrArray = DoubleArray(3)
        yCbCrArray[0] = y
        yCbCrArray[1] = cb
        yCbCrArray[2] = cr
        Log.e(
            TAG,
            "rgb2YCbCr:- 0.4187 * g =${-0.4187 * g} - 0.0813 * b=${-0.0813 * b} r=$r g=$g b=$b ---- y=$y cb=$cb cr=$cr"
        )
        return yCbCrArray
    }


    fun redFromColor(color: Int): Int {
        return color shr 16 and 0xFF
    }

}