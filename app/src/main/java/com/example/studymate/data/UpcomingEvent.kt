package com.example.studymate.data

import java.time.LocalDate

data class UpcomingEvent(
    val title: String,
    val date: LocalDate,
    val type: String,
    val priority: String
)