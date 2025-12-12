package com.example.campus360.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.campus360.data.RoomsRepositoryImpl

class RoomsViewModelFactory(private val repo: RoomsRepositoryImpl) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RoomsViewModel(repo) as T
    }
}
