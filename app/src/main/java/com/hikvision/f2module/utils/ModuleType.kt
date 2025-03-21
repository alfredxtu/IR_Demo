package com.hikvision.f2module.utils

/**
 * Created by zhufangquan on 2023/8/9.
 */
interface ModuleType {
    enum class F1ModuleType : ModuleType {
        F1, F1B //F1工业 F2人体
    }

    enum class F2ModuleType : ModuleType {
        F2, F23, F2V2, F0
    }
}
