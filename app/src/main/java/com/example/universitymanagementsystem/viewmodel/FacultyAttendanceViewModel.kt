package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.repository.TtRepository
import kotlinx.coroutines.launch

data class AttendanceContext(
    val subject: String,
    val room: String,
    val twoSections: Boolean,
    val semesterStartDate: String?,
    val department: String
)

class FacultyAttendanceViewModel(application: Application) :
    AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val timetableDao = db.timetableDao()
    private val ttRepository = TtRepository(timetableDao)

    /**
     * ✅ Pulls data from Firebase before showing subject list to Faculty.
     * Ensures Faculty sees assigned subjects even on a new device.
     */
    fun fetchSubjectsForAttendance(
        faculty: String,
        semester: String,
        classType: String,
        department: String,
        onResult: (List<AttendanceContext>) -> Unit
    ) {
        viewModelScope.launch {
            // 🔄 Step 1: Sync all timetable assignments from cloud
            try {
                ttRepository.syncAllFromFirebase()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 📦 Step 2: Fetch filtered data from local SQLite
            val entries = timetableDao.getFacultyTimetable(faculty)
                .filter {
                    it.semester == semester &&
                    it.classType == classType &&
                    (department.isEmpty() || it.department == department)
                }

            val contexts = entries.map {
                AttendanceContext(
                    subject = it.subject,
                    room = it.room,
                    twoSections = it.twoSections,
                    semesterStartDate = null,
                    department = it.department
                )
            }.distinctBy { it.subject }

            onResult(contexts)
        }
    }
}
