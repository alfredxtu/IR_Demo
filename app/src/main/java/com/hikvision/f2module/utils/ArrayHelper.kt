package com.hikvision.f2module.utils

/**
 * Created by zhufangquan on 2023/12/16.
 */
object ArrayHelper {
    fun getArray2DHoz(array2D: Array<ShortArray>): Array<ShortArray> {
        if (array2D.isEmpty()) {
            return array2D
        }
        val rowSize = array2D.size
        val colSize = array2D[0].size
//        System.out.print("-----------------------------------------------\n")
        val array2DHoz = Array(colSize) { ShortArray(rowSize) }
        for (row in array2DHoz.indices) {
            val colData = array2DHoz[row]
            for (col in colData.indices) {
                array2DHoz[row][col] = array2D[colData.size - (col + 1)][row] //90Hoz
//                System.out.print("($row，$col)=${array2DHoz[row][col]} ")
            }
//            System.out.print("\n")
        }
        return array2DHoz
    }
}