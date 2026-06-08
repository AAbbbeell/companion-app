package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class BottomTab {
    HOME, MAP, SCHEDULE, ANNOUNCEMENTS, MORE
}

class CampusViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CampusRepository

    // Navigation and Filtering States
    private val _activeTab = MutableStateFlow(BottomTab.SCHEDULE) // Start on Schedule as default for convenience, or Splash can transition
    val activeTab: StateFlow<BottomTab> = _activeTab

    // For Calendar Strip: Tuesday 13 is selected by default (Index 1)
    private val _selectedDayIndex = MutableStateFlow(1) 
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex

    private val _announcementSearchQuery = MutableStateFlow("")
    val announcementSearchQuery: StateFlow<String> = _announcementSearchQuery

    private val _selectedAnnouncementCategory = MutableStateFlow("All")
    val selectedAnnouncementCategory: StateFlow<String> = _selectedAnnouncementCategory

    // Map Selections
    private val _mapSearchQuery = MutableStateFlow("")
    val mapSearchQuery: StateFlow<String> = _mapSearchQuery

    private val _selectedMapBuilding = MutableStateFlow<String?>(null)
    val selectedMapBuilding: StateFlow<String?> = _selectedMapBuilding

    // User Profile Information and Session Keys
    private val sharedPrefs = application.getSharedPreferences("campus_companion_prefs", Context.MODE_PRIVATE)

    val isSupabaseConfigured: Boolean by lazy {
        val url = com.example.BuildConfig.SUPABASE_URL
        val key = com.example.BuildConfig.SUPABASE_ANON_KEY
        url.isNotBlank() && 
        !url.contains("your-project") && 
        key.isNotBlank() && 
        !key.contains("your_supabase")
    }

    private val _isSupabaseConnected = MutableStateFlow(isSupabaseConfigured)
    val isSupabaseConnected: StateFlow<Boolean> = _isSupabaseConnected.asStateFlow()

    private var supabaseToken: String? = sharedPrefs.getString("supabase_token", null)

    private val _loggedInUser = MutableStateFlow<User?>(null)
    val loggedInUser: StateFlow<User?> = _loggedInUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _signupError = MutableStateFlow<String?>(null)
    val signupError: StateFlow<String?> = _signupError.asStateFlow()

    private val _userInitials = MutableStateFlow("JD")
    val userInitials: StateFlow<String> = _userInitials

    private val _userName = MutableStateFlow("Jane Doe")
    val userName: StateFlow<String> = _userName

    private val _studentId = MutableStateFlow("EE-20512")
    val studentId: StateFlow<String> = _studentId

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CampusRepository(database.campusDao())

        // Load existing session if saved in SharedPreferences
        viewModelScope.launch {
            val savedUsername = sharedPrefs.getString("logged_in_username", null)
            val savedToken = sharedPrefs.getString("supabase_token", null)
            if (savedUsername != null) {
                val user = repository.getUserByUsername(savedUsername)
                if (user != null) {
                    _loggedInUser.value = user
                    _userInitials.value = user.initials
                    _userName.value = user.fullName
                    _studentId.value = user.studentId
                    supabaseToken = savedToken
                    _activeTab.value = BottomTab.HOME // Transition to Home for active users!
                }
            }
        }

        // Check if database needs seeding
        viewModelScope.launch {
            repository.classSchedules.first().let { schedules ->
                if (schedules.isEmpty()) {
                    seedDefaultData()
                }
            }
        }
    }

    // Exposed Flows from Room
    val allClassSchedules: StateFlow<List<ClassSchedule>> = repository.classSchedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<Announcement>> = repository.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Class Schedules for selectedDayIndex
    val activeClassSchedules: StateFlow<List<ClassSchedule>> = combine(
        allClassSchedules,
        _selectedDayIndex
    ) { schedules, dayIndex ->
        schedules.filter { it.dayOfWeek == dayIndex }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Announcements
    val filteredAnnouncements: StateFlow<List<Announcement>> = combine(
        allAnnouncements,
        _selectedAnnouncementCategory,
        _announcementSearchQuery
    ) { announcements, category, query ->
        announcements.filter { announcement ->
            val matchCategory = category == "All" || announcement.category.equals(category, ignoreCase = true)
            val matchQuery = query.isBlank() || 
                    announcement.title.contains(query, ignoreCase = true) || 
                    announcement.content.contains(query, ignoreCase = true)
            matchCategory && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setActiveTab(tab: BottomTab) {
        _activeTab.value = tab
    }

    fun setSelectedDayIndex(index: Int) {
        _selectedDayIndex.value = index
    }

    fun setAnnouncementSearchQuery(query: String) {
        _announcementSearchQuery.value = query
    }

    fun setSelectedAnnouncementCategory(category: String) {
        _selectedAnnouncementCategory.value = category
    }

    fun setMapSearchQuery(query: String) {
        _mapSearchQuery.value = query
        if (query.isNotBlank()) {
            val matched = campusBuildings.firstOrNull { it.contains(query, ignoreCase = true) }
            _selectedMapBuilding.value = matched
        } else {
            _selectedMapBuilding.value = null
        }
    }

    fun selectMapBuilding(building: String?) {
        _selectedMapBuilding.value = building
        _mapSearchQuery.value = building ?: ""
    }

    fun updateUserProfile(initials: String, name: String, id: String) {
        val current = _loggedInUser.value
        val newInitials = initials.uppercase().take(2)
        _userInitials.value = newInitials
        _userName.value = name
        _studentId.value = id
        if (current != null) {
            val updatedUser = current.copy(
                initials = newInitials,
                fullName = name,
                studentId = id
            )
            _loggedInUser.value = updatedUser
            viewModelScope.launch {
                repository.updateUser(updatedUser)
                
                if (isSupabaseConfigured && !supabaseToken.isNullOrBlank()) {
                    try {
                        val api = SupabaseClient.getApi(com.example.BuildConfig.SUPABASE_URL)
                        api.updateProfile(
                            apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                            token = "Bearer $supabaseToken",
                            usernameQuery = "username=eq.${current.username}",
                            updates = mapOf(
                                "full_name" to name,
                                "student_id" to id,
                                "initials" to newInitials
                            )
                        )
                    } catch (dbEx: Exception) {
                        android.util.Log.e("Supabase", "Failed to update profile remote: ${dbEx.localizedMessage}")
                    }
                }
            }
        }
    }

    // Signup / Register Functionality
    fun signup(username: String, passwordRaw: String, fullName: String, studentId: String, onResult: (Boolean) -> Unit) {
        if (username.isBlank() || passwordRaw.isBlank() || fullName.isBlank() || studentId.isBlank()) {
            _signupError.value = "All fields are required"
            onResult(false)
            return
        }
        viewModelScope.launch {
            val initials = fullName.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .map { it.first().uppercase() }
                .joinToString("")
                .ifEmpty { "U" }

            val newUser = User(
                username = username.trim(),
                passwordHash = passwordRaw,
                fullName = fullName.trim(),
                studentId = studentId.trim(),
                initials = initials
            )

            if (isSupabaseConfigured) {
                try {
                    val api = SupabaseClient.getApi(com.example.BuildConfig.SUPABASE_URL)
                    val email = if (username.contains("@")) username.trim() else "${username.trim()}@campuscompanion.local"
                    
                    // 1. SignUp via Supabase Auth
                    val authResponse = api.signUp(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        request = SupabaseSignUpRequest(
                            email = email,
                            password = passwordRaw,
                            data = mapOf(
                                "full_name" to fullName.trim(),
                                "student_id" to studentId.trim(),
                                "initials" to initials
                            )
                        )
                    )

                    supabaseToken = authResponse.accessToken
                    sharedPrefs.edit()
                        .putString("supabase_token", authResponse.accessToken)
                        .putString("logged_in_username", username.trim())
                        .apply()

                    // 2. Try inserting Profile database row
                    try {
                        api.insertProfile(
                            apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                            token = "Bearer ${authResponse.accessToken}",
                            profile = SupabaseProfile(
                                username = username.trim(),
                                fullName = fullName.trim(),
                                studentId = studentId.trim(),
                                initials = initials
                            )
                        )
                    } catch (dbEx: Exception) {
                        android.util.Log.e("Supabase", "Profiles table sync info: ${dbEx.localizedMessage}")
                    }

                    // Save locally in Room
                    repository.insertUser(newUser)
                    _signupError.value = null
                    
                    _loggedInUser.value = newUser
                    _userInitials.value = newUser.initials
                    _userName.value = newUser.fullName
                    _studentId.value = newUser.studentId
                    _isSupabaseConnected.value = true
                    onResult(true)
                } catch (e: Exception) {
                    val errorMsg = if (e is retrofit2.HttpException) {
                        try {
                            val errBody = e.response()?.errorBody()?.string() ?: ""
                            if (errBody.contains("message")) {
                                val json = org.json.JSONObject(errBody)
                                json.optString("msg", json.optString("error_description", json.optString("message", e.localizedMessage)))
                            } else {
                                e.localizedMessage
                            }
                        } catch (pe: Exception) {
                            e.localizedMessage
                        }
                    } else {
                        e.localizedMessage
                    }
                    _signupError.value = "Supabase SignUp Failed: $errorMsg"
                    onResult(false)
                }
            } else {
                try {
                    val existing = repository.getUserByUsername(username.trim())
                    if (existing != null) {
                        _signupError.value = "Username already exists"
                        onResult(false)
                        return@launch
                    }

                    repository.insertUser(newUser)
                    _signupError.value = null
                    
                    loginAfterAuth(newUser)
                    onResult(true)
                } catch (e: Exception) {
                    _signupError.value = "Registration failed: ${e.localizedMessage}"
                    onResult(false)
                }
            }
        }
    }

    // Login Functionality
    fun login(username: String, passwordRaw: String, onResult: (Boolean) -> Unit) {
        if (username.isBlank() || passwordRaw.isBlank()) {
            _loginError.value = "Please fill in all fields"
            onResult(false)
            return
        }
        viewModelScope.launch {
            if (isSupabaseConfigured) {
                try {
                    val api = SupabaseClient.getApi(com.example.BuildConfig.SUPABASE_URL)
                    val email = if (username.contains("@")) username.trim() else "${username.trim()}@campuscompanion.local"

                    // Authenticate via Supabase Auth
                    val authResponse = api.signIn(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        request = SupabaseLoginRequest(email, passwordRaw)
                    )

                    supabaseToken = authResponse.accessToken
                    sharedPrefs.edit()
                        .putString("supabase_token", authResponse.accessToken)
                        .putString("logged_in_username", username.trim())
                        .apply()

                    var initials = authResponse.user.userMetadata?.initials ?: "U"
                    var fullName = authResponse.user.userMetadata?.fullName ?: username
                    var studentId = authResponse.user.userMetadata?.studentId ?: "EE-00000"

                    try {
                        val profiles = api.getProfile(
                            apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                            token = "Bearer ${authResponse.accessToken}",
                            usernameQuery = "username=eq.${username.trim()}"
                        )
                        if (profiles.isNotEmpty()) {
                            val prof = profiles.first()
                            initials = prof.initials
                            fullName = prof.fullName
                            studentId = prof.studentId
                        }
                    } catch (dbEx: Exception) {
                        android.util.Log.e("Supabase", "Failed to fetch profile: ${dbEx.localizedMessage}")
                    }

                    val userObj = User(
                        username = username.trim(),
                        passwordHash = passwordRaw,
                        fullName = fullName,
                        studentId = studentId,
                        initials = initials
                    )

                    // Sync into local Room
                    repository.insertUser(userObj)

                    // Sync Class Schedules from Supabase Db
                    try {
                        val remoteSchedules = api.getClassSchedules(
                            apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                            token = "Bearer ${authResponse.accessToken}",
                            usernameQuery = "username=eq.${username.trim()}"
                        )
                        if (remoteSchedules.isNotEmpty()) {
                            repository.clearAllData() // Clear sandbox/old data to refresh from Cloud DB
                            remoteSchedules.forEach { rem ->
                                repository.insertClassSchedule(
                                    ClassSchedule(
                                        id = rem.id ?: 0,
                                        courseCode = rem.courseCode,
                                        courseName = rem.courseName,
                                        professor = rem.professor,
                                        timeSlot = rem.timeSlot,
                                        location = rem.location,
                                        dayOfWeek = rem.dayOfWeek,
                                        status = rem.status,
                                        progress = rem.progress
                                    )
                                )
                            }
                        }
                    } catch (dbEx: Exception) {
                        android.util.Log.e("Supabase", "Schedules syncing info: ${dbEx.localizedMessage}")
                    }

                    _loginError.value = null
                    _loggedInUser.value = userObj
                    _userInitials.value = userObj.initials
                    _userName.value = userObj.fullName
                    _studentId.value = userObj.studentId
                    _isSupabaseConnected.value = true
                    onResult(true)
                } catch (e: Exception) {
                    val errorMsg = if (e is retrofit2.HttpException) {
                        try {
                            val errBody = e.response()?.errorBody()?.string() ?: ""
                            if (errBody.contains("message")) {
                                val json = org.json.JSONObject(errBody)
                                json.optString("msg", json.optString("error_description", json.optString("message", e.localizedMessage)))
                            } else {
                                e.localizedMessage
                            }
                        } catch (pe: Exception) {
                            e.localizedMessage
                        }
                    } else {
                        e.localizedMessage
                    }
                    _loginError.value = "Supabase SignIn Failed: $errorMsg"
                    onResult(false)
                }
            } else {
                val user = repository.getUserByUsername(username.trim())
                if (user == null || user.passwordHash != passwordRaw) {
                    _loginError.value = "Invalid username or password"
                    onResult(false)
                } else {
                    _loginError.value = null
                    loginAfterAuth(user)
                    onResult(true)
                }
            }
        }
    }

    private fun loginAfterAuth(user: User) {
        _loggedInUser.value = user
        _userInitials.value = user.initials
        _userName.value = user.fullName
        _studentId.value = user.studentId
        sharedPrefs.edit().putString("logged_in_username", user.username).apply()
    }

    // Logout Functionality
    fun logout() {
        _loggedInUser.value = null
        supabaseToken = null
        sharedPrefs.edit()
            .remove("logged_in_username")
            .remove("supabase_token")
            .apply()
        // Reset defaults
        _userInitials.value = "JD"
        _userName.value = "Jane Doe"
        _studentId.value = "EE-20512"
        _activeTab.value = BottomTab.SCHEDULE // Reset tab
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun clearSignupError() {
        _signupError.value = null
    }

    fun addClassSchedule(
        code: String,
        name: String,
        professor: String,
        timeSlot: String,
        location: String,
        dayOfWeek: Int,
        status: String
    ) {
        viewModelScope.launch {
            val progressVal = if (status == "IN PROGRESS") 0.5f else 0.0f
            val newClass = ClassSchedule(
                courseCode = code,
                courseName = name,
                professor = professor,
                timeSlot = timeSlot,
                location = location,
                dayOfWeek = dayOfWeek,
                status = status,
                progress = progressVal
            )
            repository.insertClassSchedule(newClass)

            val current = _loggedInUser.value
            if (isSupabaseConfigured && !supabaseToken.isNullOrBlank() && current != null) {
                try {
                    val api = SupabaseClient.getApi(com.example.BuildConfig.SUPABASE_URL)
                    api.insertClassSchedule(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        token = "Bearer $supabaseToken",
                        schedule = SupabaseSchedule(
                            courseCode = code,
                            courseName = name,
                            professor = professor,
                            timeSlot = timeSlot,
                            location = location,
                            dayOfWeek = dayOfWeek,
                            status = status,
                            progress = progressVal,
                            username = current.username
                        )
                    )
                } catch (dbEx: Exception) {
                    android.util.Log.e("Supabase", "Failed to sync schedule add: ${dbEx.localizedMessage}")
                }
            }
        }
    }

    fun updateClassStatus(schedule: ClassSchedule, newStatus: String) {
        viewModelScope.launch {
            val progressVal = when (newStatus) {
                "DONE" -> 1.0f
                "IN PROGRESS" -> 0.45f
                else -> 0.0f
            }
            val updated = schedule.copy(
                status = newStatus,
                progress = progressVal
            )
            repository.updateClassSchedule(updated)

            val current = _loggedInUser.value
            if (isSupabaseConfigured && !supabaseToken.isNullOrBlank() && current != null) {
                try {
                    val api = SupabaseClient.getApi(com.example.BuildConfig.SUPABASE_URL)
                    api.updateClassSchedule(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        token = "Bearer $supabaseToken",
                        idQuery = "course_code=eq.${schedule.courseCode}&username=eq.${current.username}",
                        updates = mapOf(
                            "status" to newStatus,
                            "progress" to progressVal
                        )
                    )
                } catch (dbEx: Exception) {
                    android.util.Log.e("Supabase", "Failed to sync schedule update: ${dbEx.localizedMessage}")
                }
            }
        }
    }

    fun removeClassSchedule(id: Int) {
        viewModelScope.launch {
            val schedules = allClassSchedules.value
            val targetSchedule = schedules.firstOrNull { it.id == id }
            
            repository.deleteClassSchedule(id)

            val current = _loggedInUser.value
            if (isSupabaseConfigured && !supabaseToken.isNullOrBlank() && targetSchedule != null && current != null) {
                try {
                    val api = SupabaseClient.getApi(com.example.BuildConfig.SUPABASE_URL)
                    api.deleteClassSchedule(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        token = "Bearer $supabaseToken",
                        idQuery = "course_code=eq.${targetSchedule.courseCode}&username=eq.${current.username}"
                    )
                } catch (dbEx: Exception) {
                    android.util.Log.e("Supabase", "Failed to sync schedule delete: ${dbEx.localizedMessage}")
                }
            }
        }
    }

    fun addAnnouncement(
        category: String,
        title: String,
        content: String,
        timestampText: String,
        imageUrl: String? = null,
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            val newAnnouncement = Announcement(
                category = category,
                title = title,
                content = content,
                timestampText = timestampText,
                imageUrl = imageUrl,
                isPinned = isPinned
            )
            repository.insertAnnouncement(newAnnouncement)
        }
    }

    fun deleteAnnouncement(id: Int) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id)
        }
    }

    fun resetDatabase() {
        viewModelScope.launch {
            repository.clearAllData()
            seedDefaultData()
        }
    }

    private suspend fun seedDefaultData() {
        // Class Schedules
        // Tuesday (Index 1) Classes from user screenshots
        val schedules = listOf(
            ClassSchedule(
                courseCode = "CS302",
                courseName = "Mobile App Development",
                professor = "Prof. Smith",
                timeSlot = "09:00 - 10:30",
                location = "Lab 3",
                dayOfWeek = 1, // Tuesday
                status = "DONE",
                progress = 1.0f
            ),
            ClassSchedule(
                courseCode = "CS305",
                courseName = "Human Computer Interaction",
                professor = "Prof. Adams",
                timeSlot = "10:30 - 12:00",
                location = "Room 402",
                dayOfWeek = 1, // Tuesday
                status = "IN PROGRESS",
                progress = 0.65f
            ),
            ClassSchedule(
                courseCode = "CS310",
                courseName = "Algorithm Design",
                professor = "Prof. Lee",
                timeSlot = "14:00 - 15:30",
                location = "Lecture Hall B",
                dayOfWeek = 1, // Tuesday
                status = "UPCOMING",
                progress = 0.0f
            ),

            // Monday (Index 0) Classes
            ClassSchedule(
                courseCode = "CS301",
                courseName = "Web Technologies",
                professor = "Prof. Miller",
                timeSlot = "09:00 - 11:00",
                location = "Room 301",
                dayOfWeek = 0,
                status = "DONE",
                progress = 1.0f
            ),
            ClassSchedule(
                courseCode = "CS308",
                courseName = "Database Management Systems",
                professor = "Prof. Davis",
                timeSlot = "11:30 - 13:00",
                location = "Lab 2",
                dayOfWeek = 0,
                status = "DONE",
                progress = 1.0f
            ),

            // Wednesday (Index 2) Classes
            ClassSchedule(
                courseCode = "MATH320",
                courseName = "Discrete Mathematics",
                professor = "Prof. Jones",
                timeSlot = "10:00 - 11:30",
                location = "Lecture Hall B",
                dayOfWeek = 2,
                status = "UPCOMING",
                progress = 0.0f
            ),
            ClassSchedule(
                courseCode = "CS302",
                courseName = "Mobile App Development",
                professor = "Prof. Smith",
                timeSlot = "12:00 - 13:30",
                location = "Lab 1",
                dayOfWeek = 2,
                status = "UPCOMING",
                progress = 0.0f
            ),

            // Thursday (Index 3) Classes
            ClassSchedule(
                courseCode = "CS305",
                courseName = "Human Computer Interaction",
                professor = "Prof. Adams",
                timeSlot = "09:00 - 10:30",
                location = "Room 402",
                dayOfWeek = 3,
                status = "UPCOMING",
                progress = 0.0f
            ),

            // Friday (Index 4) Classes
            ClassSchedule(
                courseCode = "CS399",
                courseName = "Senior Capstone Project",
                professor = "Prof. Taylor",
                timeSlot = "14:00 - 17:00",
                location = "Lab 3",
                dayOfWeek = 4,
                status = "UPCOMING",
                progress = 0.0f
            )
        )

        schedules.forEach { repository.insertClassSchedule(it) }

        // Announcements based on screens
        val announcements = listOf(
            Announcement(
                category = "URGENT",
                title = "Mid-term results released for CS302",
                content = "Please check the official student portal for your detailed performance breakdown and grading curve.",
                timestampText = "Just now",
                isPinned = true
            ),
            Announcement(
                category = "EVENTS",
                title = "University Gala Night",
                content = "Next Friday at 7 PM in the Grand Hall",
                timestampText = "2h ago",
                imageUrl = "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?w=600&auto=format&fit=crop",
                isPinned = false
            ),
            Announcement(
                category = "ACADEMIC",
                title = "Library Renovation",
                content = "Level 2 will be closed for maintenance. Quiet study areas relocated to Building B.",
                timestampText = "Yesterday",
                isPinned = false
            ),
            Announcement(
                category = "GENERAL",
                title = "New Shuttle Schedule",
                content = "Starting Monday, campus shuttles will run every 15 minutes during peak hours.",
                timestampText = "2 days ago",
                isPinned = false
            ),
            Announcement(
                category = "ACADEMIC",
                title = "Lab Safety Seminar",
                content = "Mandatory for all freshman science students. Room 402, 3:00 PM.",
                timestampText = "Oct 24",
                imageUrl = "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=600&auto=format&fit=crop",
                isPinned = false
            )
        )

        announcements.forEach { repository.insertAnnouncement(it) }
    }

    companion object {
        val campusBuildings = listOf(
            "Lab 3",
            "Room 402",
            "Lecture Hall B",
            "Grand Hall",
            "Library",
            "Lab 1",
            "Room 301",
            "Lab 2",
            "Building B",
            "Student Union"
        )
    }
}
