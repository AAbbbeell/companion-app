package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "URGENT", "ACADEMIC", "EVENTS", "GENERAL"
    val title: String,
    val content: String,
    val timestampText: String, // e.g., "Just now", "2h ago", "Yesterday"
    val imageUrl: String? = null,
    val isPinned: Boolean = false
)
