package com.example.moodjournalapplication

import com.google.firebase.Timestamp

data class MoodEntry(
    val id: String = "",
    val emoji: String = "",
    val mood: String = "",
    val note: String = "",
    val timestamp: Timestamp? = null
)