package com.example.campus360.domain.usecase

import com.example.campus360.domain.model.Room
import com.example.campus360.domain.repository.RoomsRepository

class SearchRoomsUseCase(private val repository: RoomsRepository) {
    operator fun invoke(query: String): List<Room> = repository.searchRooms(query)
}
