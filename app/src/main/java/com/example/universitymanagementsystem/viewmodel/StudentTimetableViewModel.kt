package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.dao.TimetableLogDao
import com.example.universitymanagementsystem.data.entity.TimetableLogEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class StudentTimetableViewModel(
    private val timetableLogDao: TimetableLogDao
) : ViewModel() {

    private val _room = MutableStateFlow<String?>(null)
    val room: StateFlow<String?> = _room

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun fetchRoom(
        semester: String,
        classType: String,
        department: String
    ) {
        viewModelScope.launch {
            _loading.value = true
            
            // 🔄 1. Sync timetable logs from Firebase so we have the latest room assignments
            try {
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("timetable_logs")
                    .get()
                    .await()

                snapshot.documents.forEach { doc ->
                    val log = TimetableLogEntity(
                        semester = doc.getString("semester") ?: "",
                        classType = doc.getString("classType") ?: "",
                        room = doc.getString("room") ?: "",
                        department = doc.getString("department") ?: ""
                    )
                    timetableLogDao.insertLog(log)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 2. Fetch from Room
            _room.value = timetableLogDao.getRoom(
                semester = semester,
                classType = classType,
                department = department
            )
            _loading.value = false
        }
    }
}
