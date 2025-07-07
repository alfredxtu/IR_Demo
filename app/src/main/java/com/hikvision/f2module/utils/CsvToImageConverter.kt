package com.hikvision.f2module.utils
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.FileReader

class CsvToGrayImageConverter {

    private val TAG = "CsvConverter"

    fun convertCsvToBitmap(csvFile: File): Bitmap? {
        // 1. 解析CSV文件并获取数据矩阵
        val (data, minVal, maxVal) = parseCsv(csvFile) ?: return null
        if (data.isEmpty()) return null

        // 2. 确定图像尺寸
        val height = data.size
        val width = data[0].size

        Log.d(TAG, "Creating bitmap: $width x $height | Min: $minVal, Max: $maxVal")

        // 3. 创建Bitmap
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        // 4. 填充像素
        for (row in 0 until height) {
            for (col in 0 until width) {
                val value = data[row][col]
                val gray = normalizeToGray(value, minVal, maxVal)
                val color = Color.rgb(gray, gray, gray)
                bitmap.setPixel(col, row, color)
            }
        }

        return bitmap
    }




    // 解析CSV文件，返回数据矩阵和最小/最大值
    private fun parseCsv(file: File): Triple<Array<DoubleArray>, Double, Double>? {
        return try {
            BufferedReader(FileReader(file)).use { reader ->
                val data = mutableListOf<DoubleArray>()
                var minVal = Double.MAX_VALUE
                var maxVal = Double.MIN_VALUE
                var lineCount = 0

                // 跳过标题行（如果有）
                reader.readLine()

                // 读取数据行
                reader.lineSequence().forEach { line ->
                    if (line.isNotBlank()) {
                        val values = line.split(",").mapNotNull { it.toDoubleOrNull() }
                        if (values.isNotEmpty()) {
                            // 更新最小值和最大值
                            val rowMin = values.minOrNull() ?: 0.0
                            val rowMax = values.maxOrNull() ?: 0.0
                            minVal = minOf(minVal, rowMin)
                            maxVal = maxOf(maxVal, rowMax)

                            data.add(values.toDoubleArray())
                            lineCount++
                        }
                    }
                }

                if (lineCount == 0) {
                    Log.e(TAG, "CSV文件为空或格式不正确")
                    null
                } else {
                    // 转换为二维数组
                    val dataArray = Array(lineCount) { i -> data[i] }
                    Triple(dataArray, minVal, maxVal)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "解析CSV时出错: ${e.message}")
            null
        }
    }

    // 将值归一化到0-255灰度范围
    private fun normalizeToGray(value: Double, minVal: Double, maxVal: Double): Int {
        return if (maxVal - minVal < 1e-10) {
            128 // 所有值相同时返回中灰色
        } else {
            val normalized = (value - minVal) / (maxVal - minVal)
            (normalized * 255).toInt().coerceIn(0, 255)
        }
    }
}
