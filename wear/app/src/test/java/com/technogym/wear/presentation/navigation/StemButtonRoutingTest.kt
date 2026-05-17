package com.technogym.wear.presentation.navigation

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StemButtonRoutingTest {

    @Test
    fun ignores_non_stem_key_events() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_ENTER,
            hasActiveRest = false,
            exerciseType = "strength",
        )

        assertNull(action)
    }

    @Test
    fun ignores_non_key_up_events() {
        val action = resolveStemButtonAction(
            isKeyUp = false,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = false,
            exerciseType = "strength",
        )

        assertNull(action)
    }

    @Test
    fun prioritizes_skipping_rest_when_rest_is_active() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = true,
            exerciseType = "strength",
        )

        assertEquals(StemButtonAction.SKIP_REST, action)
    }

    @Test
    fun prioritizes_rest_over_isometric_action() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = true,
            exerciseType = "isometric",
        )

        assertEquals(StemButtonAction.SKIP_REST, action)
    }

    @Test
    fun completes_strength_set_for_strength_exercise() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = false,
            exerciseType = "strength",
        )

        assertEquals(StemButtonAction.COMPLETE_STRENGTH_SET, action)
    }

    @Test
    fun supports_case_insensitive_strength_type() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = false,
            exerciseType = "STRENGTH",
        )

        assertEquals(StemButtonAction.COMPLETE_STRENGTH_SET, action)
    }

    @Test
    fun triggers_isometric_primary_action_for_isometric_exercise() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = false,
            exerciseType = "isometric",
        )

        assertEquals(StemButtonAction.HANDLE_ISOMETRIC_PRIMARY_ACTION, action)
    }

    @Test
    fun finishes_exercise_for_other_exercise_types() {
        val action = resolveStemButtonAction(
            isKeyUp = true,
            keyCode = KeyEvent.KEYCODE_STEM_1,
            hasActiveRest = false,
            exerciseType = "cardio",
        )

        assertEquals(StemButtonAction.FINISH_EXERCISE, action)
    }
}