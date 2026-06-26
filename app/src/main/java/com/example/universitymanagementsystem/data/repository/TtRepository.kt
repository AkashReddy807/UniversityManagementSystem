package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.TimetableDao
import com.example.universitymanagementsystem.data.entity.TimetableEntity
import com.example.universitymanagementsystem.data.model.TimetableFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TtRepository(
    private val timetableDao: TimetableDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("timetables")

    /* ---------------- SAVE (Room + Firebase) ---------------- */
    suspend fun saveTimetable(
        entities: List<TimetableEntity>
    ) {
        if (entities.isEmpty()) return

        val first = entities.first()

        // 🔥 Clear local timetable for this class
        timetableDao.clearTimetable(
            semester = first.semester,
            classType = first.classType,
            room = first.room,
            department = first.department
        )

        // 🔹 Save to Room
        entities.forEach {
            timetableDao.insertTimetable(it)
        }

        // 🔹 Save to Firebase (idempotent via docId)
        entities.forEach { entity ->
            val docId =
                "${entity.department}_${entity.classType}_${entity.semester}_${entity.room}_${entity.day}_${entity.timeSlot}"

            collection.document(docId)
                .set(
                    TimetableFirebaseModel(
                        day = entity.day,
                        timeSlot = entity.timeSlot,
                        subject = entity.subject,
                        faculty = entity.faculty,
                        twoSections = entity.twoSections,
                        semester = entity.semester,
                        classType = entity.classType,
                        room = entity.room,
                        department = entity.department
                    )
                )
                .await()
        }
    }

    /* ---------------- SYNC Firebase → Room (Specific Class) ---------------- */
    suspend fun syncFromFirebase(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        // 🔥 Clear local cache first
        timetableDao.clearTimetable(
            semester = semester,
            classType = classType,
            room = room,
            department = department
        )

        val snapshot = collection
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .whereEqualTo("department", department)
            .get()
            .await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(TimetableFirebaseModel::class.java)
                ?: return@forEach

            timetableDao.insertTimetable(
                TimetableEntity(
                    day = model.day,
                    timeSlot = model.timeSlot,
                    subject = model.subject,
                    faculty = model.faculty,
                    twoSections = model.twoSections,
                    semester = model.semester,
                    classType = model.classType,
                    room = model.room,
                    department = model.department
                )
            )
        }
    }

    /* ---------------- SYNC ALL (For Faculty Timetable View) ---------------- */
    suspend fun syncAllFromFirebase() {
        try {
            val snapshot = collection.get().await()
            snapshot.documents.forEach { doc ->
                val model = doc.toObject(TimetableFirebaseModel::class.java) ?: return@forEach
                timetableDao.insertTimetable(
                    TimetableEntity(
                        day = model.day,
                        timeSlot = model.timeSlot,
                        subject = model.subject,
                        faculty = model.faculty,
                        twoSections = model.twoSections,
                        semester = model.semester,
                        classType = model.classType,
                        room = model.room,
                        department = model.department
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /* ---------------- DELETE (END SEMESTER) ---------------- */
    suspend fun deleteFromFirebase(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        val snapshot = collection
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .whereEqualTo("department", department)
            .get()
            .await()

        snapshot.documents.forEach {
            it.reference.delete().await()
        }
    }
}
