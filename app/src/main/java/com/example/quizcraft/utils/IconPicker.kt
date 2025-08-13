package com.example.quizcraft.utils

import com.example.quizcraft.R

object IconPicker {
    val icons = arrayOf(
        R.drawable.icon_1,
        R.drawable.icon_2,
        R.drawable.icon_3,
        R.drawable.icon_4,
        R.drawable.icon_5,
        R.drawable.icon_6,
        R.drawable.icon_7,
        R.drawable.icon_8,
        R.drawable.icon_9,
        R.drawable.icon_10)

    var iconIndex = 0
    fun getIcon(): Int {
        iconIndex = (iconIndex + 1) % icons.size
        return icons[iconIndex]
    }
}