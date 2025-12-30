package com.example.campus360.domain.usecase

import com.example.campus360.domain.model.Room
import com.example.campus360.domain.repository.RoomsRepository

class FetchRoomByIdUseCase(private val repository: RoomsRepository) {
    operator fun invoke(id: String): Room? = repository.getRoomById(id)
}
