package com.aprop.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

@Suppress("UNCHECKED_CAST")
class ProfessionalsViewModelFactory(private val app: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfessionalsViewModel::class.java)) {
            return ProfessionalsViewModel(app) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
