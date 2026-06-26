package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.dao.BiometricAttendanceDao
import com.example.universitymanagementsystem.data.entity.BiometricAttendanceEntity
import com.example.universitymanagementsystem.data.model.BiometricAttendanceDetail
import com.example.universitymanagementsystem.data.model.BiometricAttendanceFirebaseModel
import com.example.universitymanagementsystem.data.model.BiometricAttendanceSummary
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class StudentBiometricAttendanceViewModel(
    private val dao: BiometricAttendanceDao
) : ViewModel() {

    private val _summary =
        MutableStateFlow<List<BiometricAttendanceSummary>>(emptyList())
    val summary: StateFlow<List<BiometricAttendanceSummary>> = _summary

    private val _details =
        MutableStateFlow<List<BiometricAttendanceDetail>>(emptyList())
    val details: StateFlow<List<BiometricAttendanceDetail>> = _details

    fun loadAttendance(roll: String) = viewModelScope.launch {

        // 🔄 Pull biometric data from Firebase into Room
        dao.clearAllForStudent(roll)

        try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection("biometric_attendance")
                .whereEqualTo("roll", roll)
                .get()
                .await()

            snapshot.documents.forEach { doc ->
                val model = doc.toObject(BiometricAttendanceFirebaseModel::class.java)
                    ?: return@forEach

                dao.insert(
                    BiometricAttendanceEntity(
                        roll = model.roll,
                        studentName = model.studentName,
                        faculty = model.faculty,
                        date = model.date,
                        semester = model.semester,
                        classType = model.classType,
                        subject = model.subject, // ✅ Added subject
                        status = model.status
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 📦 Now read from Room
        val rows = dao.getAllForStudent(roll)

        // ✅ Group by SUBJECT, not classType
        val grouped = rows.groupBy { it.subject }

        val summaries = grouped.map { (subject, list) ->
            val total = list.size
            val attended = list.count { it.status == "P" }
            val percent = if (total == 0) 0 else (attended * 100 / total)
            val faculty = list.firstOrNull()?.faculty ?: ""

            BiometricAttendanceSummary(
                subject = subject,
                attended = attended,
                total = total,
                percentage = percent,
                faculty = faculty
            )
        }

        _summary.value = summaries
    }


    fun loadDetails(roll: String, subject: String) = viewModelScope.launch {
        val rows = dao.getDetailsForStudent(roll, subject)

        _details.value = rows.map {
            BiometricAttendanceDetail(
                date = it.date,
                status = when (it.status) {
                    "P" -> "Present"
                    "ND" -> "Not Detected"
                    else -> "Absent"
                }
            )
        }
    }
}

class StudentBiometricAttendanceVMFactory(
    private val dao: BiometricAttendanceDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StudentBiometricAttendanceViewModel(dao) as T
    }
}
