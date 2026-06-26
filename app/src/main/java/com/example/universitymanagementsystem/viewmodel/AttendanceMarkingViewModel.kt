package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.AttendanceEntity
import com.example.universitymanagementsystem.data.repository.AttendanceRepository
import kotlinx.coroutines.launch

data class StudentAttendanceUI(
    val name: String,
    val roll: String,
    val department: String = "",
    var status: MutableState<String> = mutableStateOf("")
)

class AttendanceMarkingViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val studentsDao = db.studentsDao()
    private val attendanceDao = db.attendanceDao()
    private val repository =
        AttendanceRepository(attendanceDao)

    val students = mutableStateListOf<StudentAttendanceUI>()

    fun loadAttendance(
        faculty: String,
        semester: String,
        classType: String,
        subject: String,
        date: String,
        room: String
    ) {
        viewModelScope.launch {

            // 🔄 SYNC FIREBASE → ROOM
            repository.syncFromFirebase(
                faculty, semester, classType, subject, date, room
            )

            // 1️⃣ LOAD STUDENTS
            val studentList = studentsDao.getStudentsForAttendance(
                semester, classType, room
            )

            students.clear()
            students.addAll(
                studentList.map {
                    StudentAttendanceUI(
                        name = it.name,
                        roll = it.roll,
                        department = it.department
                    )
                }
            )

            // 2️⃣ LOAD SAVED ATTENDANCE FROM ROOM
            val savedAttendance = attendanceDao.getSavedAttendance(
                faculty, semester, classType, subject, date
            )

            savedAttendance.forEach { saved ->
                students.find { it.roll == saved.roll_no }
                    ?.status?.value =
                    if (saved.attendance_status == "present") "P" else "A"
            }
        }
    }

    fun saveAttendance(
        faculty: String,
        semester: String,
        classType: String,
        subject: String,
        date: String,
        room: String,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {

            if (students.any { it.status.value.isEmpty() }) {
                onResult("Please mark all students")
                return@launch
            }

            val entities = students.map {
                AttendanceEntity(
                    student_name = it.name,
                    roll_no = it.roll,
                    attendance_status =
                        if (it.status.value == "P") "present" else "absent",
                    date = date,
                    subject = subject,
                    faculty = faculty,
                    semester = semester,
                    classType = classType
                )
            }

            repository.saveAttendance(entities, room)

            onResult("Attendance saved successfully")
        }
    }
}