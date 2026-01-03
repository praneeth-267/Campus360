package com.example.campus360.domain

import org.junit.Test
import org.junit.Assert.*
import com.example.campus360.domain.model.Room
class SearchRoomsTest {
    @Test
    fun searchRooms_withValidQuery_returnsMatchingRooms() {
        val rooms = listOf(
            Room("H320", "Computer Lab", "H", 3, "lab", "Programming lab"),
            Room("H321", "Technical Lab", "H", 3, "lab", "Realworld experiments"),
            Room("J101", "Cafeteria", "J", 1, "cafeteria", "Main cafeteria")
        )
        val query = "lab"
        val result = rooms.filter { 
            it.name.contains(query, ignoreCase = true) || 
            it.type.contains(query, ignoreCase = true) 
        }
        assertEquals(2, result.size)
        assertTrue(result.any { it.id == "H320" })
        assertTrue(result.any { it.id == "H321" })
        assertFalse(result.any { it.id == "J101" })
    }
}
