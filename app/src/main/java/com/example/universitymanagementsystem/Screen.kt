package com.example.universitymanagementsystem

import android.net.Uri

sealed class Screen(val route: String) {

    /* ---------- HOME ---------- */
    object Home : Screen("home")

    /* ---------- AUTH ---------- */
    object Signup : Screen("signup")
    object Login : Screen("login")

    /* ---------- SIGNUP ---------- */
    object AdminSignup : Screen("admin_signup")
    object FacultySignup : Screen("faculty_signup")
    object StudentSignup : Screen("student_signup")

    /* ---------- LOGIN ---------- */
    object AdminLogin : Screen("admin_login")
    object FacultyLogin : Screen("faculty_login")
    object StudentLogin : Screen("student_login")

    object StudentHome : Screen("student_home/{name}/{roll}/{department}") {
        fun createRoute(name: String, roll: String, department: String): String {
            return "student_home/${Uri.encode(name)}/${Uri.encode(roll)}/${Uri.encode(department)}"
        }
    }

    object FacultyBiometricAttendanceList : Screen(
        "faculty_bio_list/{date}/{semester}/{classType}/{department}/{subject}"
    ) {
        fun createRoute(date: String, semester: String, classType: String, department: String, subject: String) =
            "faculty_bio_list/${Uri.encode(date)}/${Uri.encode(semester)}/${Uri.encode(classType)}/${Uri.encode(department)}/${Uri.encode(subject)}"
    }

    object StudentBiometricAttendance : Screen(
        "student_bio_attendance/{roll}/{department}"
    ) {
        fun createRoute(roll: String, department: String) =
            "student_bio_attendance/${Uri.encode(roll)}/${Uri.encode(department)}"
    }

    object FaceRegister : Screen(
        "face_register/{roll}/{name}/{email}/{department}/{course}/{yearSem}/{password}"
    ) {
        fun createRoute(
            roll: String, name: String, email: String, department: String,
            course: String, yearSem: String, password: String
        ): String {
            return "face_register/${Uri.encode(roll)}/${Uri.encode(name)}/${Uri.encode(email)}/${Uri.encode(department)}/${Uri.encode(course)}/${Uri.encode(yearSem)}/${Uri.encode(password)}"
        }
    }

    /* ---------- ADMIN ---------- */
    object AdminTimetable : Screen("admin_timetable/{department}") {
        fun createRoute(department: String) = "admin_timetable/${Uri.encode(department)}"
    }

    /* ---------- TIMETABLE (EDIT) ---------- */
    object TimetableWebView : Screen(
        "timetable/{semester}/{classType}/{room}/{department}"
    ) {
        fun createRoute(semester: String, classType: String, room: String, department: String): String {
            return "timetable/${Uri.encode(semester)}/${Uri.encode(classType)}/${Uri.encode(room)}/${Uri.encode(department)}"
        }
    }

    /* ---------- ASSIGN FACULTY ---------- */
    object AssignFaculty : Screen(
        "assignFaculty/{semester}/{classType}/{room}/{department}"
    ) {
        fun createRoute(semester: String, classType: String, room: String, department: String): String {
            return "assignFaculty/${Uri.encode(semester)}/${Uri.encode(classType)}/${Uri.encode(room)}/${Uri.encode(department)}"
        }
    }

    /* ---------- VIEW TIMETABLE (READ-ONLY) ---------- */
    object ViewTimetable : Screen(
        "view_timetable/{semester}/{classType}/{room}/{department}"
    ) {
        fun createRoute(semester: String, classType: String, room: String, department: String): String {
            return "view_timetable/${Uri.encode(semester)}/${Uri.encode(classType)}/${Uri.encode(room)}/${Uri.encode(department)}"
        }
    }

    object StudentTimetableSelect : Screen("student_timetable_select/{department}") {
        fun createRoute(department: String) = "student_timetable_select/${Uri.encode(department)}"
    }

    /* ---------- STUDENTS ---------- */
    object StudentList : Screen("students/{semester}/{classType}/{room}/{department}") {
        fun createRoute(semester: String, classType: String, room: String, department: String): String {
            return "students/${Uri.encode(semester)}/${Uri.encode(classType)}/${Uri.encode(room)}/${Uri.encode(department)}"
        }
    }

    /* ---------- FACULTY ---------- */
    object FacultyHome : Screen("faculty_home")

    object FacultyTimetable : Screen("faculty_timetable/{facultyName}") {
        fun createRoute(facultyName: String) = "faculty_timetable/${Uri.encode(facultyName)}"
    }

    object FacultyAttendance : Screen("faculty_attendance/{facultyName}/{department}") {
        fun createRoute(facultyName: String, department: String) = "faculty_attendance/${Uri.encode(facultyName)}/${Uri.encode(department)}"
    }

    object AttendanceMarking : Screen(
        "attendance_marking/{faculty}/{classType}/{semester}/{date}/{subject}/{room}/{department}"
    ) {
        fun createRoute(
            faculty: String, classType: String, semester: String, date: String,
            subject: String, room: String, department: String
        ): String {
            return "attendance_marking/${Uri.encode(faculty)}/${Uri.encode(classType)}/${Uri.encode(semester)}/${Uri.encode(date)}/${Uri.encode(subject)}/${Uri.encode(room)}/${Uri.encode(department)}"
        }
    }

    object Biometric : Screen("faculty_biometric/{facultyName}/{department}") {
        fun createRoute(facultyName: String, department: String) = "faculty_biometric/${Uri.encode(facultyName)}/${Uri.encode(department)}"
    }

    object BiometricCamera : Screen(
        "biometric_camera/{facultyName}/{classType}/{semester}/{date}/{room}/{department}/{subject}"
    ) {
        fun createRoute(
            facultyName: String, classType: String, semester: String, date: String,
            room: String, department: String, subject: String
        ) = "biometric_camera/${Uri.encode(facultyName)}/${Uri.encode(classType)}/${Uri.encode(semester)}/${Uri.encode(date)}/${Uri.encode(room)}/${Uri.encode(department)}/${Uri.encode(subject)}"
    }

    object StudentAttendance : Screen("student_attendance/{roll}/{department}") {
        fun createRoute(roll: String, department: String): String {
            return "student_attendance/${Uri.encode(roll)}/${Uri.encode(department)}"
        }
    }
}
