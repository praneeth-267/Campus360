package com.example.campus360.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import com.example.campus360.ui.theme.Campus360Theme

@RunWith(AndroidJUnit4::class)
class HomeScreenUITest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun homeScreen_displaysHomeScreenElements() {
        // Given
        composeTestRule.setContent {
            Campus360Theme {
                HomeScreen()
            }
        }

        composeTestRule
            .onNodeWithText("Campus360")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Quick Access")
            .assertIsDisplayed()
    }
}
