package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.TimetableLogDao
import com.example.universitymanagementsystem.data.entity.TimetableLogEntity
import com.example.universitymanagementsystem.data.model.TimetableLogFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TimetableRepository(
    private val dao: TimetableLogDao
) {

    private val firestore = FirebaseFirestore.getInstance()

    /* ---------------- SAFE CHECKS (Room → Firebase) ---------------- */

    suspend fun exactMatchSafe(
        semester: String,
        classType: String,
        room: String
    ): TimetableLogEntity? {

        val local = dao.exactMatch(semester, classType, room)
        if (local != null) return local

        syncFromFirebase()
        return dao.exactMatch(semester, classType, room)
    }

    suspend fun roomConflictSafe(
        semester: String,
        classType: String,
        room: String
    ): TimetableLogEntity? {

        val local = dao.roomConflict(semester, classType, room)
        if (local != null) return local

        syncFromFirebase()
        return dao.roomConflict(semester, classType, room)
    }

    suspend fun semClassConflictSafe(
        semester: String,
        classType: String,
        room: String
    ): TimetableLogEntity? {

        val local = dao.semClassConflict(semester, classType, room)
        if (local != null) return local

        syncFromFirebase()
        return dao.semClassConflict(semester, classType, room)
    }

    /* ---------------- INSERT (ROOM + FIREBASE) ---------------- */

    suspend fun insertTimetable(log: TimetableLogEntity) {

        // 1️⃣ Save OFFLINE
        dao.insertLog(log)

        // 2️⃣ Save ONLINE
        val firebaseModel = TimetableLogFirebaseModel(
            semester = log.semester,
            classType = log.classType,
            room = log.room,
            department = log.department
        )

        firestore
            .collection("timetable_logs")
            .add(firebaseModel)
            .await()
    }

    /* ---------------- SYNC FROM FIREBASE ---------------- */

    suspend fun syncFromFirebase() {

        val snapshot = firestore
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
            dao.insertLog(log)
        }
    }
}
