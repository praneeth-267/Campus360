package com.example.campus360.domain.model

data class Room(
    val id: String,
    val name: String,     
    val code: String,     
    val floor: Int,
    val buildingId: String,
    val capacity: Int,
    val type: RoomType
)

enum class RoomType {
    CLASSROOM, LAB, OFFICE, OTHER
}