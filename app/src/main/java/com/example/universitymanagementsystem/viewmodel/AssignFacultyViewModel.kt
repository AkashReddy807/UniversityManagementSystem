package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.FacultyAssignmentEntity
import com.example.universitymanagementsystem.data.repository.FacultyAssignmentRepository
import kotlinx.coroutines.launch
class AssignFacultyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)

    private val subjectDao = db.subjectDao()
    private val facultyDao = db.facultyDao()
    private val assignmentDao = db.facultyAssignmentDao()

    private val repository = FacultyAssignmentRepository(assignmentDao)

    /* ---------------- LOAD SUBJECTS ---------------- */
    suspend fun loadSubjects(
        department: String,
        classType: String,
        semester: String,
        room: String
    ): List<String> {
        return subjectDao.getSubjects(
            semester = semester,
            classType = classType,
            room = room,
            department = department
        )
    }

    /* ---------------- LOAD FACULTY ---------------- */
    suspend fun loadFaculty(): List<String> {
        return facultyDao.getFacultyNames()
    }

    /* ---------------- LOAD EXISTING ASSIGNMENTS ---------------- */
    suspend fun loadAssignments(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<FacultyAssignmentEntity> {
        return assignmentDao.getAssignments(
            semester, classType, room, department
        )
    }

    /* ---------------- SAVE (Room + Firebase) ---------------- */
    fun saveAssignments(
        assignments: List<FacultyAssignmentEntity>,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveAssignments(assignments)
            onDone()
        }
    }

    /* ---------------- SYNC Firebase → Room ---------------- */
    fun syncFromFirebase(
        department: String,
        semester: String,
        classType: String,
        room: String
    ) {
        viewModelScope.launch {
            repository.syncFromFirebase(
                department = department,
                semester = semester,
                classType = classType,
                room = room
            )
        }
    }
}
