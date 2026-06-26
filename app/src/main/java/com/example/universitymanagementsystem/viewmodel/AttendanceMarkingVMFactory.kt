package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class AttendanceMarkingVMFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceMarkingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceMarkingViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
