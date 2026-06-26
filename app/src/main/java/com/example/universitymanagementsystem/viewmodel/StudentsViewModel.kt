package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.StudentsEntity
import kotlinx.coroutines.launch
import com.example.universitymanagementsystem.data.repository.StudentsRepository

class StudentsViewModel(application: Application) : AndroidViewModel(application) {

    private val studentsDao =
        AppDatabase.getDatabase(application).studentsDao()

    /* ================= SAVED FROM DB ================= */

    private val _students = mutableStateListOf<StudentsEntity>()
    val students: List<StudentsEntity> = _students

    /* ================= TEMP (UI ONLY) ================= */

    private val _tempStudents = mutableStateListOf<StudentsEntity>()
    val tempStudents: List<StudentsEntity> = _tempStudents
    private val repository = StudentsRepository(studentsDao)

    /* ================= LOAD FROM DB ================= */

    fun loadStudents(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        viewModelScope.launch {

            // 🔥 Firebase → Room
            repository.syncFromFirebase(
                semester, classType, room, department
            )

            // 🔁 Room → UI
            _students.clear()
            _students.addAll(
                studentsDao.getStudents(
                    semester, classType, room, department
                )
            )

            _tempStudents.clear()
            _tempStudents.addAll(_students)
        }
    }

    /* ================= ADD (TEMP ONLY) ================= */

    fun addTempStudent(
        name: String,
        roll: String,
        semester: String,
        classType: String,
        room: String,
        department: String,
        onError: (String) -> Unit
    ) {
        if (name.isBlank() || roll.isBlank()) {
            onError("Name and Roll are required")
            return
        }

        // 🔴 Max 60 students (TEMP list)
        if (_tempStudents.size >= 60) {
            onError("Class Full (Maximum 60 students)")
            return
        }

        // 🔴 Duplicate roll (TEMP list)
        if (_tempStudents.any { it.roll == roll }) {
            onError("Duplicate Roll Number")
            return
        }

        _tempStudents.add(
            StudentsEntity(
                name = name,
                roll = roll,
                semester = semester,
                classType = classType,
                room = room,
                department = department
            )
        )
    }

    /* ================= DELETE (TEMP ONLY) ================= */

    fun deleteTempStudent(roll: String) {
        _tempStudents.removeIf { it.roll == roll }
    }

    /* ================= SAVE TO DB ================= */

    fun saveStudents(
        semester: String,
        classType: String,
        room: String,
        department: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {

            // 🧹 Clear Room
            studentsDao.clearStudents(
                semester, classType, room, department
            )

            // 💾 Room + Firebase
            repository.saveStudents(_tempStudents)

            // 🔁 Reload
            loadStudents(semester, classType, room, department)

            onDone()
        }
    }

}
