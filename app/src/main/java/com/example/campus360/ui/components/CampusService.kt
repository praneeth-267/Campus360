package com.example.campus360.domain.model

data class CampusService(
    val id: String,
    val name: String,
    val description: String,
    val serviceType: String,
    val building: String,
    val floor: Int,
    val phone: String,
    val email: String,
    val hours: String,
    val icon: String
)
