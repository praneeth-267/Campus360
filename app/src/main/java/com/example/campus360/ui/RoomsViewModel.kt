package com.example.campus360.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campus360.data.Room
import com.example.campus360.data.RoomsRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RoomsViewModel(private val repo: RoomsRepositoryImpl) : ViewModel() {
    private val _rooms = MutableStateFlow<List<Room>>(emptyList())
    val rooms: StateFlow<List<Room>> = _rooms

    fun loadAllRooms() {
        viewModelScope.launch {
            _rooms.value = repo.getAllRooms()
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            _rooms.value = repo.searchRooms(query)
        }
    }

    fun filterByType(type: String) {
        viewModelScope.launch {
            if (type.lowercase() == "all") _rooms.value = repo.getAllRooms()
            else _rooms.value = repo.getAllRooms().filter { it.type.equals(type, ignoreCase = true) }
        }
    }
}