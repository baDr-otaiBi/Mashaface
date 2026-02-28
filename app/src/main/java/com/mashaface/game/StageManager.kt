package com.mashaface.game

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages stage definitions, progress tracking, and completion logic.
 * Supports 3 stages (easily expandable) with real requirements.
 */
class StageManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("masha_stages", Context.MODE_PRIVATE)

    data class Stage(
        val id: Int,
        val titleRes: Int,
        val descriptionRes: Int,
        val requiredTools: Set<MakeupTool>,
        val minStrokes: Int,
        val iconEmoji: String
    )

    companion object {
        val STAGES = listOf(
            Stage(
                id = 1,
                titleRes = R.string.stage_1_title,
                descriptionRes = R.string.stage_1_desc,
                requiredTools = setOf(MakeupTool.LIPSTICK, MakeupTool.BLUSH),
                minStrokes = 5,
                iconEmoji = "lips"
            ),
            Stage(
                id = 2,
                titleRes = R.string.stage_2_title,
                descriptionRes = R.string.stage_2_desc,
                requiredTools = setOf(MakeupTool.EYESHADOW, MakeupTool.EYELINER),
                minStrokes = 8,
                iconEmoji = "eyes"
            ),
            Stage(
                id = 3,
                titleRes = R.string.stage_3_title,
                descriptionRes = R.string.stage_3_desc,
                requiredTools = setOf(
                    MakeupTool.LIPSTICK, MakeupTool.BLUSH,
                    MakeupTool.EYESHADOW, MakeupTool.EYELINER,
                    MakeupTool.STICKERS
                ),
                minStrokes = 15,
                iconEmoji = "star"
            )
        )
    }

    fun isStageUnlocked(stageId: Int): Boolean {
        if (stageId == 1) return true
        return isStageCompleted(stageId - 1)
    }

    fun isStageCompleted(stageId: Int): Boolean {
        return prefs.getBoolean("stage_${stageId}_completed", false)
    }

    fun getStageStars(stageId: Int): Int {
        return prefs.getInt("stage_${stageId}_stars", 0)
    }

    fun completeStage(stageId: Int, stars: Int) {
        val currentStars = getStageStars(stageId)
        prefs.edit()
            .putBoolean("stage_${stageId}_completed", true)
            .putInt("stage_${stageId}_stars", maxOf(currentStars, stars))
            .apply()
    }

    /**
     * Check if stage requirements are met based on tool usage.
     * Returns number of stars earned (0 = not complete, 1-3 = completed with rating).
     */
    fun checkCompletion(stageId: Int, toolUsage: Map<MakeupTool, Int>, totalStrokes: Int): Int {
        val stage = STAGES.find { it.id == stageId } ?: return 0

        // Check all required tools are used
        val allToolsUsed = stage.requiredTools.all { tool ->
            (toolUsage[tool] ?: 0) > 0
        }
        if (!allToolsUsed) return 0

        // Check minimum strokes met
        if (totalStrokes < stage.minStrokes) return 0

        // Calculate stars based on thoroughness
        val toolCoverage = stage.requiredTools.count { tool ->
            (toolUsage[tool] ?: 0) >= 2
        }.toFloat() / stage.requiredTools.size

        val strokeRatio = totalStrokes.toFloat() / (stage.minStrokes * 2)

        return when {
            toolCoverage >= 0.8f && strokeRatio >= 1.0f -> 3
            toolCoverage >= 0.5f || strokeRatio >= 0.7f -> 2
            else -> 1
        }
    }

    fun resetProgress() {
        prefs.edit().clear().apply()
    }
}
