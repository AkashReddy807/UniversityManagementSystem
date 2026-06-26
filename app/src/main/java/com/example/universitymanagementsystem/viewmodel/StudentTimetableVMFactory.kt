package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.universitymanagementsystem.data.dao.TimetableLogDao

class StudentTimetableVMFactory(
    private val timetableLogDao: TimetableLogDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentTimetableViewModel::class.java)) {
            return StudentTimetableViewModel(timetableLogDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
