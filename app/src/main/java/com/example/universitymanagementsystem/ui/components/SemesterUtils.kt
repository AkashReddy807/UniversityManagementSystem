package com.example.universitymanagementsystem.ui.components

fun getSemesterOptions(classType: String): List<String> {
    val years = if (classType == "IDP") 5 else 4
    return (1..years).flatMap { year ->
        listOf("$year-1", "$year-2")
    }
}
