package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.universitymanagementsystem.data.dao.AttendanceDao

class StudentAttendanceVMFactory(
    private val attendanceDao: AttendanceDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentAttendanceViewModel::class.java)) {
            return StudentAttendanceViewModel(attendanceDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
