package com.example.campus360.data

import java.io.Serializable

data class Room(
    val id: String,
    val name: String,
    val building: String,
    val floor: Int,
    val type: String,
    val description: String
) : Serializable
