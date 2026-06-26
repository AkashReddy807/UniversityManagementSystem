package com.example.universitymanagementsystem.ui.timetable

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.model.FacultyTimetableEntry
import com.example.universitymanagementsystem.data.repository.TtRepository
import kotlinx.coroutines.launch

class FacultyTimetableViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.timetableDao()
    private val repository = TtRepository(dao)

    val days = listOf(
        "Monday", "Tuesday", "Wednesday",
        "Thursday", "Friday", "Saturday"
    )

    val timeSlots = listOf(
        "10:00 AM - 11:30 AM",
        "11:30 AM - 1:00 PM",
        "2:00 PM - 3:30 PM",
        "3:30 PM - 5:00 PM"
    )

    var timetable by mutableStateOf<List<FacultyTimetableEntry>>(emptyList())
        private set

    fun loadFacultyTimetable(facultyName: String) {
        viewModelScope.launch {
            // 🔄 Sync all timetables from Firebase to Room first
            // This ensures faculty can see their schedule even if Admin created it on another device
            repository.syncAllFromFirebase()
            
            // 📦 Then load filtered data for this specific faculty
            timetable = dao.getFacultyTimetable(facultyName)
        }
    }
}
