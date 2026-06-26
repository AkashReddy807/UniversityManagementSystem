package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.SubjectEntity
import com.example.universitymanagementsystem.data.repository.SubjectRepository
import kotlinx.coroutines.launch

class SubjectViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val subjectDao = db.subjectDao()
    private val assignmentDao = db.facultyAssignmentDao()
    private val repository = SubjectRepository(subjectDao)

    /** Assigned subjects (for timetable dropdown) */
    var subjects by mutableStateOf<List<String>>(emptyList())
        private set

    /** All subjects for this class (for AddSubject dialog) */
    var allSubjects by mutableStateOf<List<String>>(emptyList())
        private set

    fun loadAssignedSubjects(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        viewModelScope.launch {
            subjects = assignmentDao.getAssignedSubjects(
                semester, classType, room, department
            )
        }
    }

    fun loadAllSubjects(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        viewModelScope.launch {
            allSubjects = subjectDao.getAllSubjects(
                semester, classType, room, department
            )
        }
    }

    fun syncFromFirebase(
        department: String,
        classType: String,
        semester: String,
        room: String
    ) {
        viewModelScope.launch {
            repository.syncFromFirebase(department, classType, semester, room)
        }
    }

    fun addSubject(
        subjectName: String,
        department: String,
        classType: String,
        semester: String,
        room: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.addSubject(
                SubjectEntity(
                    subjectName = subjectName.trim(),
                    department = department,
                    classType = classType,
                    semester = semester,
                    room = room
                )
            )
            onResult(success)
        }
    }
}
