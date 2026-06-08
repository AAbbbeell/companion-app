package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {
    // Class Schedule Operations
    @Query("SELECT * FROM class_schedules ORDER BY dayOfWeek ASC, timeSlot ASC")
    fun getAllClassSchedules(): Flow<List<ClassSchedule>>

    @Query("SELECT * FROM class_schedules WHERE dayOfWeek = :dayOfWeek ORDER BY timeSlot ASC")
    fun getClassSchedulesByDay(dayOfWeek: Int): Flow<List<ClassSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassSchedule(schedule: ClassSchedule)

    @Update
    suspend fun updateClassSchedule(schedule: ClassSchedule)

    @Query("DELETE FROM class_schedules WHERE id = :id")
    suspend fun deleteClassScheduleById(id: Int)

    // Announcement Operations
    @Query("SELECT * FROM announcements ORDER BY isPinned DESC, id DESC")
    fun getAllAnnouncements(): Flow<List<Announcement>>

    @Query("SELECT * FROM announcements WHERE category = :category ORDER BY id DESC")
    fun getAnnouncementsByCategory(category: String): Flow<List<Announcement>>

    @Query("SELECT * FROM announcements WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY isPinned DESC, id DESC")
    fun searchAnnouncements(query: String): Flow<List<Announcement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: Announcement)

    @Update
    suspend fun updateAnnouncement(announcement: Announcement)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncementById(id: Int)

    @Query("DELETE FROM class_schedules")
    suspend fun clearAllSchedules()

    @Query("DELETE FROM announcements")
    suspend fun clearAllAnnouncements()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users")
    suspend fun clearAllUsers()
}
