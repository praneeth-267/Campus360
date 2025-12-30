package com.example.campus360.domain.model

data class Room(
    val id: String,
    val name: String,
    val building: String,
    val floor: Int,
    val type: String,
    val description: String,
    val directions: String = ""
)