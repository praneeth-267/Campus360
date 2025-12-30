package com.example.campus360.domain.usecase

import com.example.campus360.domain.model.Room
import com.example.campus360.domain.repository.RoomsRepository


class FetchAllRoomsUseCase(private val repository: RoomsRepository) {
    operator fun invoke(): List<Room> = repository.getAllRooms()
}
