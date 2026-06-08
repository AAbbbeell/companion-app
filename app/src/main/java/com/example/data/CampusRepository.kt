package com.example.data

import kotlinx.coroutines.flow.Flow

class CampusRepository(private val campusDao: CampusDao) {

    val classSchedules: Flow<List<ClassSchedule>> = campusDao.getAllClassSchedules()
    val announcements: Flow<List<Announcement>> = campusDao.getAllAnnouncements()

    fun getClassSchedulesByDay(dayOfWeek: Int): Flow<List<ClassSchedule>> {
        return campusDao.getClassSchedulesByDay(dayOfWeek)
    }

    fun searchAnnouncements(query: String): Flow<List<Announcement>> {
        return if (query.isBlank()) {
            campusDao.getAllAnnouncements()
        } else {
            campusDao.searchAnnouncements(query)
        }
    }

    suspend fun insertClassSchedule(schedule: ClassSchedule) {
        campusDao.insertClassSchedule(schedule)
    }

    suspend fun updateClassSchedule(schedule: ClassSchedule) {
        campusDao.updateClassSchedule(schedule)
    }

    suspend fun deleteClassSchedule(id: Int) {
        campusDao.deleteClassScheduleById(id)
    }

    suspend fun insertAnnouncement(announcement: Announcement) {
        campusDao.insertAnnouncement(announcement)
    }

    suspend fun updateAnnouncement(announcement: Announcement) {
        campusDao.updateAnnouncement(announcement)
    }

    suspend fun deleteAnnouncement(id: Int) {
        campusDao.deleteAnnouncementById(id)
    }

    suspend fun insertUser(user: User) {
        campusDao.insertUser(user)
    }

    suspend fun getUserByUsername(username: String): User? {
        return campusDao.getUserByUsername(username)
    }

    suspend fun updateUser(user: User) {
        campusDao.updateUser(user)
    }

    suspend fun clearAllData() {
        campusDao.clearAllSchedules()
        campusDao.clearAllAnnouncements()
        campusDao.clearAllUsers()
    }
}
