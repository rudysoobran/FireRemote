package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EmberRemoteUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun remoteControls_renderPrimaryButtonsAndDpad() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bluetooth_status_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("power_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_search_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tv_guide_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dpad_up_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dpad_select_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_pause_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("volume_up_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tappingTopBarAndVoice_opensAndClosesSheetsCleanly() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bluetooth_status_pill").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bt_sheet_close_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_search_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("voice_transcript_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_sheet_close_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("keyboard_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("kb_text_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_sheet_close_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pref_haptics_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_sheet_close_button").performClick()
        composeTestRule.waitForIdle()
    }
}
