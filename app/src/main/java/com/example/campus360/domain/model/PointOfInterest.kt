package com.example.campus360.domain.model

data class PointOfInterest(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val building: String,
    val floor: Int = 1,
    val icon: String = "📍",
    val distance: String = "",
    val roomId: String? = null
)
