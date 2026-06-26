package com.example.universitymanagementsystem

import androidx.compose.ui.graphics.Color

object AppColors {
    // Exact requested palette for the premium redesign
    val background = Color(0xFFF5F5F5)     // Premium off-white
    val cards = Color(0xFFFFFFFF)
    val primaryGray = Color(0xFF9A9A9A)    // Updated to #9A9A9A
    val darkText = Color(0xFF222222)       // Updated to #222222
    val lightBorder = Color(0xFFD9D9D9)    // Updated to #D9D9D9 (Borders)

    // Aliases for compatibility with existing screens
    val appBackground = background
    val gray = primaryGray
    val grayDark = Color(0xFF555555)
    val grayMedium = primaryGray
    val grayLight = lightBorder
    val black = darkText
    val white = cards
    
    // Theme colors
    val primaryDark = darkText
    val primaryLight = lightBorder
    val accent = primaryGray
    
    val success = Color(0xFF4CAF50)
    val error = Color(0xFFD32F2F)
}
