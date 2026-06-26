package com.example.universitymanagementsystem.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.universitymanagementsystem.data.model.Student

class StudentViewModel : ViewModel() {

    private val _students = mutableStateListOf<Student>()
    val students: List<Student> = _students

    private val MAX_STUDENTS = 60

    fun loadStudents(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        // 🔹 Replace with API call later
        _students.clear()

        // TEMP SAMPLE (same as attendance.php)
        repeat(10) {
            _students.add(
                Student(
                    name = "Student ${it + 1}",
                    roll = "22011P05${it + 1}"
                )
            )
        }
    }

    fun addStudent(name: String, roll: String): String? {
        if (name.isBlank() || roll.isBlank()) {
            return "All fields are required"
        }

        if (_students.any { it.roll == roll }) {
            return "Duplicate roll number"
        }

        if (_students.size >= MAX_STUDENTS) {
            return "Class Full: Maximum 60 students"
        }

        _students.add(Student(name, roll))
        sortAndRenumber()
        return null
    }

    fun deleteStudent(roll: String) {
        _students.removeAll { it.roll == roll }
        sortAndRenumber()
    }

    private fun sortAndRenumber() {
        val sorted = _students.sortedBy { it.roll }
        _students.clear()
        _students.addAll(sorted)
    }

    fun isClassFull(): Boolean = _students.size >= MAX_STUDENTS
}
