package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.AttendanceDao
import com.example.universitymanagementsystem.data.entity.AttendanceEntity
import com.example.universitymanagementsystem.data.model.AttendanceFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class AttendanceRepository(
    private val dao: AttendanceDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("attendance")

    /* ================= SAVE (ROOM + FIREBASE, SAFE) ================= */
    suspend fun saveAttendance(
        list: List<AttendanceEntity>,
        room: String
    ) {
        if (list.isEmpty()) return

        val first = list.first()

        // 🔥 Clear existing local attendance for this session
        dao.clearForSession(
            faculty = first.faculty,
            semester = first.semester,
            classType = first.classType,
            subject = first.subject,
            date = first.date
        )

        list.forEach { entity ->

            // ROOM
            dao.insertAttendance(entity)

            // FIREBASE (idempotent via docId)
            val docId =
                "${entity.semester}_${entity.classType}_${room}_" +
                        "${entity.subject}_${entity.date}_${entity.roll_no}"

            collection.document(docId)
                .set(
                    AttendanceFirebaseModel(
                        student_name = entity.student_name,
                        roll_no = entity.roll_no,
                        attendance_status = entity.attendance_status,
                        date = entity.date,
                        subject = entity.subject,
                        faculty = entity.faculty,
                        semester = entity.semester,
                        classType = entity.classType,
                        room = room
                    )
                )
                .await()
        }
    }

    /* ================= SYNC FIREBASE → ROOM (REFRESH) ================= */
    suspend fun syncFromFirebase(
        faculty: String,
        semester: String,
        classType: String,
        subject: String,
        date: String,
        room: String
    ) {
        // 🔥 Clear local cache for this session first
        dao.clearForSession(faculty, semester, classType, subject, date)

        val snapshot = collection
            .whereEqualTo("faculty", faculty)
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("subject", subject)
            .whereEqualTo("date", date)
            .whereEqualTo("room", room)
            .get()
            .await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(AttendanceFirebaseModel::class.java)
                ?: return@forEach

            dao.insertAttendance(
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
    }
}
