package com.example.cursach_final.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class NewCard(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val imagePath: String,
    val createdTime: Long = System.currentTimeMillis(),
    val lastWateringTime: Long = 0L,
    val wateringIntervalMinutes: Long = 0L,
    val nextWateringTime: Long = 0L,
    val imagePaths: List<String>
)
