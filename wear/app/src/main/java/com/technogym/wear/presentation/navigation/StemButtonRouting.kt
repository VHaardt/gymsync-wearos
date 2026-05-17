package com.technogym.wear.presentation.navigation

import android.view.KeyEvent

internal enum class StemButtonAction {
    SKIP_REST,
    COMPLETE_STRENGTH_SET,
    HANDLE_ISOMETRIC_PRIMARY_ACTION,
    FINISH_EXERCISE,
}

internal fun resolveStemButtonAction(
    isKeyUp: Boolean,
    keyCode: Int,
    hasActiveRest: Boolean,
    exerciseType: String,
): StemButtonAction? {
    if (!isKeyUp || keyCode != KeyEvent.KEYCODE_STEM_1) {
        return null
    }

    val normalizedExerciseType = exerciseType.lowercase()

    return when {
        hasActiveRest -> StemButtonAction.SKIP_REST
        normalizedExerciseType == "strength" -> StemButtonAction.COMPLETE_STRENGTH_SET
        normalizedExerciseType == "isometric" -> StemButtonAction.HANDLE_ISOMETRIC_PRIMARY_ACTION
        else -> StemButtonAction.FINISH_EXERCISE
    }
}