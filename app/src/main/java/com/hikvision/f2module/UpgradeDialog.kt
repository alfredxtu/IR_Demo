package com.hikvision.f2module

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment

/**
 * @Author:   Wu Youliang
 * @Create:   2022/10/18  10:05
 * @Company:  Hangzhou HikVision CO.,LTD.
 */

class UpgradeDialog : DialogFragment() {

    private lateinit var progress: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.dialog_upgrade, container, false)
        progress = view.findViewById(R.id.progress)
        isCancelable = false
        return view
    }

    fun updateProgress(progress: Int) {
        this.progress.text = String.format("正在更新%d", progress)
    }

    fun success(msg: String) {
        this.progress.text = "更新成功"
        this.progress.postDelayed(
            { dismiss() }, 600
        )
    }

    fun fail(msg: String) {
        this.progress.text = String.format("更新失败: %s", msg)
        this.progress.postDelayed(
            { dismiss() }, 600
        )
    }
}