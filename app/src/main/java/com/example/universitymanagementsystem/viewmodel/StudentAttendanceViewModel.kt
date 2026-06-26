package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.dao.AttendanceDao
import com.example.universitymanagementsystem.data.entity.AttendanceEntity
import com.example.universitymanagementsystem.data.model.AttendanceDetail
import com.example.universitymanagementsystem.data.model.AttendanceFirebaseModel
import com.example.universitymanagementsystem.data.model.AttendanceSummary
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class StudentAttendanceViewModel(
    private val attendanceDao: AttendanceDao
) : ViewModel() {

    private val _summary =
        MutableStateFlow<List<AttendanceSummary>>(emptyList())
    val summary: StateFlow<List<AttendanceSummary>> = _summary

    private val _details =
        MutableStateFlow<List<AttendanceDetail>>(emptyList())
    val details: StateFlow<List<AttendanceDetail>> = _details

    /* -------- FETCH SUMMARY (Pulls from Firebase first) -------- */
    fun loadAttendance(roll: String) {
        viewModelScope.launch {
            try {
                // 1. Sync from Firebase to Room for this student
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("attendance")
                    .whereEqualTo("roll_no", roll)
                    .get()
                    .await()

                // Optional: Clear existing local data for this student before re-inserting
                // attendanceDao.clearAllForStudent(roll) // If you add this DAO method

                snapshot.documents.forEach { doc ->
                    val model = doc.toObject(AttendanceFirebaseModel::class.java) ?: return@forEach
                    attendanceDao.insertAttendance(
                        AttendanceEntity(
                            student_name = model.student_name,
                            roll_no = model.roll_no,
                            attendance_status = model.attendance_status,
                            date = model.date,
                            subject = model.subject,
                            faculty = model.faculty,
                            semester = model.semester,
                            classType = model.classType
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 2. Load summary from Room
            _summary.value = attendanceDao.getAttendanceSummary(roll)
        }
    }

    /* -------- FETCH DETAILS -------- */
    fun loadDetails(
        roll: String,
        subject: String,
        faculty: String
    ) {
        viewModelScope.launch {
            _details.value =
                attendanceDao.getAttendanceDetails(
                    roll,
                    subject,
                    faculty
                )
        }
    }
}
