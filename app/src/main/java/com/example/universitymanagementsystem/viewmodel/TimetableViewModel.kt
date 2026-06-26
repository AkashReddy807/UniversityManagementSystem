package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.SemesterEntity
import com.example.universitymanagementsystem.data.entity.TimetableEntity
import com.example.universitymanagementsystem.data.repository.SemesterRepository
import com.example.universitymanagementsystem.data.repository.TtRepository
import com.example.universitymanagementsystem.ui.timetable.TimetableSlot
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimetableViewModel(application: Application) : AndroidViewModel(application) {

    /* ---------------- STATIC DATA ---------------- */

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

    /* ---------------- TIMETABLE STATE ---------------- */

    private val _timetable = mutableStateListOf<TimetableSlot>()
    val timetable: List<TimetableSlot> = _timetable

    init {
        resetUITimetable()
    }

    private fun resetUITimetable() {
        _timetable.clear()
        days.forEach { day ->
            timeSlots.forEach { time ->
                _timetable.add(
                    TimetableSlot(
                        day = day,
                        time = time,
                        subject = "Select Subject",
                        twoSections = false,
                        disabled = false
                    )
                )
            }
        }
    }

    fun getTimetableEntry(day: String, time: String): TimetableSlot? {
        return _timetable.firstOrNull { it.day == day && it.time == time }
    }

    /* ---------------- DATABASE ---------------- */

    private val db = AppDatabase.getDatabase(application)
    private val semesterDao = db.semesterDao()
    private val subjectDao = db.subjectDao()
    private val facultyDao = db.facultyAssignmentDao()
    private val timetableDao = db.timetableDao()

    private val repository = TtRepository(timetableDao)
    private val semesterRepository = SemesterRepository(semesterDao)

    /* =================================================
       =============== SEMESTER LOGIC ==================
       ================================================= */
    fun saveTimetable(
        semester: String,
        classType: String,
        room: String,
        department: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                timetableDao.clearTimetable(semester, classType, room, department)

                val entities = mutableListOf<TimetableEntity>()

                for (slot in timetable) {
                    if (slot.subject == "Select Subject") continue
                    if (slot.disabled) continue

                    val assignment = facultyDao
                        .getAssignments(semester, classType, room, department)
                        .find { it.subject == slot.subject }
                        ?: throw Exception("Faculty not assigned for ${slot.subject}")

                    val faculty = listOfNotNull(
                        assignment.faculty1,
                        assignment.faculty2
                    ).joinToString(",")

                    entities.add(
                        TimetableEntity(
                            day = slot.day,
                            timeSlot = slot.time,
                            subject = slot.subject,
                            faculty = faculty,
                            twoSections = slot.twoSections,
                            semester = semester,
                            classType = classType,
                            room = room,
                            department = department
                        )
                    )

                    if (slot.twoSections) {
                        val secondTime = when (slot.time) {
                            "10:00 AM - 11:30 AM" -> "11:30 AM - 1:00 PM"
                            "2:00 PM - 3:30 PM" -> "3:30 PM - 5:00 PM"
                            else -> null
                        }

                        secondTime?.let {
                            entities.add(
                                TimetableEntity(
                                    day = slot.day,
                                    timeSlot = it,
                                    subject = slot.subject,
                                    faculty = faculty,
                                    twoSections = true,
                                    semester = semester,
                                    classType = classType,
                                    room = room,
                                    department = department
                                )
                            )
                        }
                    }
                }

                repository.saveTimetable(entities)
                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Failed to save timetable")
            }
        }
    }

    fun startSemester(
        semester: String,
        classType: String,
        room: String,
        department: String,
        onDone: (String) -> Unit
    ) {
        viewModelScope.launch {

            val today = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(Date())

            semesterRepository.saveSemester(
                SemesterEntity(
                    semester = semester,
                    classType = classType,
                    room = room,
                    department = department,
                    startDate = today,
                    endDate = null
                )
            )

            onDone(today)
        }
    }

    fun endSemester(
        semester: String,
        classType: String,
        room: String,
        department: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {

            semesterRepository.deleteSemester(
                semester, classType, room, department
            )

            subjectDao.deleteSubjects(semester, classType, room, department)
            facultyDao.clearAssignments(semester, classType, room, department)
            timetableDao.clearTimetable(semester, classType, room, department)

            onDone()
        }
    }

    fun syncSemesterFromFirebase(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        viewModelScope.launch {
            semesterRepository.syncFromFirebase(
                semester, classType, room, department
            )
        }
    }

    fun loadSemesterStartDate(
        semester: String,
        classType: String,
        room: String,
        department: String,
        onResult: (String?) -> Unit
    ) {
        viewModelScope.launch {

            var local = semesterDao.getStartDate(
                semester, classType, room, department
            )

            if (local != null) {
                onResult(local)
                return@launch
            }

            semesterRepository.syncFromFirebase(
                semester, classType, room, department
            )

            local = semesterDao.getStartDate(
                semester, classType, room, department
            )

            onResult(local)
        }
    }

    /* =================================================
       =============== UI TIMETABLE ====================
       ================================================= */

    fun updateTimetableEntry(day: String, time: String, subject: String) {
        val index = _timetable.indexOfFirst {
            it.day == day && it.time == time
        }
        if (index != -1 && !_timetable[index].disabled) {
            _timetable[index] = _timetable[index].copy(subject = subject)
        }
    }

    private fun isFirstSlot(time: String): Boolean {
        return time == "10:00 AM - 11:30 AM" ||
                time == "2:00 PM - 3:30 PM"
    }

    fun toggleTwoSections(day: String, time: String, value: Boolean) {

        if (!isFirstSlot(time)) return

        val secondTime = when (time) {
            "10:00 AM - 11:30 AM" -> "11:30 AM - 1:00 PM"
            "2:00 PM - 3:30 PM" -> "3:30 PM - 5:00 PM"
            else -> return
        }

        val firstIndex = _timetable.indexOfFirst {
            it.day == day && it.time == time
        }

        val secondIndex = _timetable.indexOfFirst {
            it.day == day && it.time == secondTime
        }

        if (firstIndex == -1 || secondIndex == -1) return

        if (value) {
            val subject = _timetable[firstIndex].subject

            _timetable[firstIndex] =
                _timetable[firstIndex].copy(twoSections = true)

            _timetable[secondIndex] =
                _timetable[secondIndex].copy(
                    subject = subject,
                    disabled = true,
                    twoSections = true
                )
        } else {
            _timetable[firstIndex] =
                _timetable[firstIndex].copy(twoSections = false)

            _timetable[secondIndex] =
                _timetable[secondIndex].copy(
                    subject = "Select Subject",
                    disabled = false,
                    twoSections = false
                )
        }
    }

    fun applySavedTimetableToUI(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        viewModelScope.launch {

            repository.syncFromFirebase(
                semester, classType, room, department
            )

            val saved = timetableDao.getTimetable(
                semester, classType, room, department
            )

            resetUITimetable()

            saved.forEach { entry ->
                val index = _timetable.indexOfFirst {
                    it.day == entry.day && it.time == entry.timeSlot
                }

                if (index != -1) {
                    _timetable[index] =
                        _timetable[index].copy(
                            subject = entry.subject,
                            twoSections = entry.twoSections,
                            disabled = false
                        )
                }
            }

            _timetable.forEach { slot ->
                if (slot.twoSections && isFirstSlot(slot.time)) {

                    val secondTime = when (slot.time) {
                        "10:00 AM - 11:30 AM" -> "11:30 AM - 1:00 PM"
                        "2:00 PM - 3:30 PM" -> "3:30 PM - 5:00 PM"
                        else -> null
                    }

                    secondTime?.let {
                        val secondIndex = _timetable.indexOfFirst { s ->
                            s.day == slot.day && s.time == it
                        }

                        if (secondIndex != -1) {
                            _timetable[secondIndex] =
                                _timetable[secondIndex].copy(
                                    subject = slot.subject,
                                    disabled = true,
                                    twoSections = true
                                )
                        }
                    }
                }
            }
        }
    }

    fun clearTimetable() {
        _timetable.replaceAll {
            it.copy(
                subject = "Select Subject",
                twoSections = false,
                disabled = false
            )
        }
    }
    
    suspend fun getSavedTimetable(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<TimetableEntity> {
        // ✅ Sync from Firebase first so students get latest data
        repository.syncFromFirebase(semester, classType, room, department)
        
        return timetableDao.getTimetable(
            semester, classType, room, department
        )
    }

}
