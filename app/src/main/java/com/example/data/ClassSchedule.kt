package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_schedules")
data class ClassSchedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseCode: String,
    val courseName: String,
    val professor: String,
    val timeSlot: String,
    val location: String,
    val dayOfWeek: Int, // 0 = Mon, 1 = Tue, 2 = Wed, 3 = Thu, 4 = Fri, 5 = Sat, 6 = Sun
    val status: String, // "DONE", "IN PROGRESS", "UPCOMING"
    val progress: Float = 0.0f // Only relevant if "IN PROGRESS" (e.g. 0.4f for 40% complete)
)
