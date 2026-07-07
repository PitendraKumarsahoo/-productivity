package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_activities")
data class RecentActivity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "SCAN", "PDF", "EXPENSE", "TASK"
    val extraInfo: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
