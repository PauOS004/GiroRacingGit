package com.example.giroracing.model

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val highScore: Long = 0L,
    val totalGamesPlayed: Int = 0,
    val selectedCarColor: Int = 0,
    val selectedCarModel: String = "F1",
    val fcmToken: String = ""
)
