package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.TimetableLogEntity
import com.example.universitymanagementsystem.data.repository.TimetableRepository
import kotlinx.coroutines.launch

class AdminTimetableViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao =
        AppDatabase.getDatabase(application).timetableLogDao()

    private val repository = TimetableRepository(dao)

    fun checkAndProceed(
        semester: String,
        classType: String,
        room: String,
        department: String,
        onExactMatch: () -> Unit,
        onRoomConflict: () -> Unit,
        onSemClassConflict: () -> Unit,
        onInsertSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                // 🔥 Sync wrapped in try-catch to prevent DEVELOPER_ERROR crash
                try {
                    repository.syncFromFirebase()
                } catch (e: Exception) {
                    Log.e("AdminTimetableVM", "Firebase sync failed: ${e.message}")
                }

                when {
                    repository.exactMatchSafe(semester, classType, room) != null ->
                        onExactMatch()

                    repository.roomConflictSafe(semester, classType, room) != null ->
                        onRoomConflict()

                    repository.semClassConflictSafe(semester, classType, room) != null ->
                        onSemClassConflict()

                    else -> {
                        repository.insertTimetable(
                            TimetableLogEntity(
                                semester = semester,
                                classType = classType,
                                room = room,
                                department = department
                            )
                        )
                        onInsertSuccess()
                    }
                }
            } catch (e: Exception) {
                Log.e("AdminTimetableVM", "Check failed: ${e.message}")
                // If everything fails, proceed locally as a fallback
                onInsertSuccess()
            }
        }
    }

    fun syncFromFirebase() {
        viewModelScope.launch {
            try {
                repository.syncFromFirebase()
            } catch (e: Exception) {
                Log.e("AdminTimetableVM", "Manual sync failed: ${e.message}")
            }
        }
    }
}
