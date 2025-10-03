package com.example.cursach_final.ui.dashboard

data class CardItem(
    val id: Int,
    val title: String,
    val description: String,
    val imagePath: String,
    val createdTime: Long = System.currentTimeMillis(),
    val lastWateringTime: Long = 0L,
    val wateringIntervalMinutes: Long = 0L,
    val nextWateringTime: Long = 0L,
    val imagePaths: List<String> = emptyList()
)
