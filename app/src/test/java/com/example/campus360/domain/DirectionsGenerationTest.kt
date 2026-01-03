package com.example.campus360.domain

import org.junit.Test
import org.junit.Assert.*
import com.example.campus360.domain.usecase.FindPathUseCase

class DirectionsGenerationTest {
    
    @Test
    fun generateDirections_convertsPathToHumanReadableSteps() {
        // Given
        val useCase = FindPathUseCase()
        val path = listOf("H320", "H321", "H_STAIR", "H230")
        val roomNames = mapOf(
            "H320" to "Computer Lab 320",
            "H321" to "Lab Corridor",
            "H230" to "Room 230"
        )
        
        // When
        val directions = useCase.generateDirections(path, roomNames)
        
        // Then
        assertFalse(directions.isEmpty())
        assertTrue(directions[0].contains("Start at"))
        assertTrue(directions.any { it.contains("stairs") || it.contains("Stair") })
        assertTrue(directions.last().contains("arrived"))
        assertTrue(directions.size >= 2)
    }
}
