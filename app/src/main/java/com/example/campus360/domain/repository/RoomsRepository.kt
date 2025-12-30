package com.example.campus360.domain.repository

import com.example.campus360.domain.model.Room


interface RoomsRepository {
   
    fun getAllRooms(): List<Room>

    
    fun getRoomById(id: String): Room?

    
    fun searchRooms(query: String): List<Room>
}
