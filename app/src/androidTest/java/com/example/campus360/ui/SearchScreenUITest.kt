package com.example.campus360.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.example.campus360.ui.theme.Campus360Theme
import com.example.campus360.domain.model.Room

@RunWith(AndroidJUnit4::class)
class SearchScreenUITest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun searchScreen_rendersSuccessfully() {
        // Given
        val testRooms = listOf(
            Room("H320", "Computer Lab", "H", 3, "lab", ""),
            Room("H321", "Physics Lab", "H", 3, "lab", "")
        )
        
        composeTestRule.setContent {
            Campus360Theme {
                SearchScreen(
                    rooms = testRooms
                )
            }
        }

        composeTestRule.waitForIdle()
    }
}
