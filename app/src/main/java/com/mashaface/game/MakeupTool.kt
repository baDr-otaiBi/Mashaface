package com.mashaface.game

import android.graphics.Color

enum class MakeupTool(
    val displayName: String,
    val iconRes: Int,
    val brushSize: Float,
    val brushAlpha: Int,
    val blurRadius: Float
) {
    LIPSTICK("Lipstick", R.drawable.ic_lipstick, 10f, 180, 3f),
    BLUSH("Blush", R.drawable.ic_blush, 30f, 50, 25f),
    EYESHADOW("Eyeshadow", R.drawable.ic_eyeshadow, 14f, 90, 10f),
    EYELINER("Eyeliner", R.drawable.ic_eyeliner, 3f, 255, 0f),
    STICKERS("Stickers", R.drawable.ic_stickers, 24f, 255, 0f),
    ERASER("Eraser", R.drawable.ic_eraser, 20f, 255, 0f);

    companion object {
        val MAKEUP_COLORS = intArrayOf(
            Color.parseColor("#FF0000"),     // Red
            Color.parseColor("#FF69B4"),     // Pink
            Color.parseColor("#FF8C00"),     // Orange
            Color.parseColor("#9370DB"),     // Purple
            Color.parseColor("#4169E1"),     // Blue
            Color.parseColor("#32CD32"),     // Green
            Color.parseColor("#FFD700"),     // Gold
            Color.parseColor("#FF00FF"),     // Magenta
            Color.parseColor("#8B4513"),     // Brown
            Color.parseColor("#1A1A1A")      // Black
        )
    }
}
