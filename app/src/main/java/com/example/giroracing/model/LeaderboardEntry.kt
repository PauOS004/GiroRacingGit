package com.example.giroracing.model

data class LeaderboardEntry(
    val uid: String = "",
    val displayName: String = "",
    val score: Long = 0L,
    val carModel: String = "F1",
    val timestamp: Long = 0L
)
