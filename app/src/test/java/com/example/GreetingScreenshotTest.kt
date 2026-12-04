package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextReplacement
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun carController_displaysControlsAndValidatesIp() {
    composeTestRule.setContent { MyApplicationTheme { CarControllerApp() } }

    composeTestRule.onNodeWithText("NodeMCU_Car").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ip_address_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("stop_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dpad_button_F").assertIsDisplayed()
    composeTestRule.onNodeWithTag("speed_slider").assertIsDisplayed()

    composeTestRule.onNodeWithTag("ip_address_input").performTextReplacement("evil.com")
    composeTestRule
      .onNodeWithText("Enter a local IPv4 address (e.g. 192.168.4.1)")
      .assertIsDisplayed()
  }
}
