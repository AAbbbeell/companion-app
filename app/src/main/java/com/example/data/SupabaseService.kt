package com.example.data

import com.squareup.moshi.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// Supabase Auth Models
data class SupabaseSignUpRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password:  String,
    @Json(name = "data") val data: Map<String, String>
)

data class SupabaseLoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

data class SupabaseUserMetadata(
    @Json(name = "full_name") val fullName: String?,
    @Json(name = "student_id") val studentId: String?,
    @Json(name = "initials") val initials: String?
)

data class SupabaseUser(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String?,
    @Json(name = "user_metadata") val userMetadata: SupabaseUserMetadata?
)

data class SupabaseAuthResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "user") val user: SupabaseUser
)

// Supabase Database Models (Mirroring local models for simple mapping)
data class SupabaseSchedule(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "course_code") val courseCode: String,
    @Json(name = "course_name") val courseName: String,
    @Json(name = "professor") val professor: String,
    @Json(name = "time_slot") val timeSlot: String,
    @Json(name = "location") val location: String,
    @Json(name = "day_of_week") val dayOfWeek: Int,
    @Json(name = "status") val status: String,
    @Json(name = "progress") val progress: Float,
    @Json(name = "username") val username: String
)

data class SupabaseAnnouncement(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "title") val title: String,
    @Json(name = "category") val category: String,
    @Json(name = "date") val date: String,
    @Json(name = "content") val content: String,
    @Json(name = "author") val author: String,
    @Json(name = "read_count") val readCount: Int,
    @Json(name = "likes") val likes: Int
)

data class SupabaseProfile(
    @Json(name = "username") val username: String,
    @Json(name = "full_name") val fullName: String,
    @Json(name = "student_id") val studentId: String,
    @Json(name = "initials") val initials: String
)

interface SupabaseApi {
    // AUTH Service
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseSignUpRequest
    ): SupabaseAuthResponse

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseLoginRequest
    ): SupabaseAuthResponse

    // DATABASE Service (Postgrest Profiles Table)
    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("username") usernameQuery: String
    ): List<SupabaseProfile>

    @POST("rest/v1/profiles")
    suspend fun insertProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Body profile: SupabaseProfile
    )

    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("username") usernameQuery: String,
        @Body updates: Map<String, String>
    )

    // DATABASE Service (Postgrest Schedules Table)
    @GET("rest/v1/class_schedules")
    suspend fun getClassSchedules(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("username") usernameQuery: String
    ): List<SupabaseSchedule>

    @POST("rest/v1/class_schedules")
    suspend fun insertClassSchedule(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Body schedule: SupabaseSchedule
    ): List<SupabaseSchedule>

    @PATCH("rest/v1/class_schedules")
    suspend fun updateClassSchedule(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("id") idQuery: String,
        @Body updates: Map<String, Any>
    )

    @DELETE("rest/v1/class_schedules")
    suspend fun deleteClassSchedule(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Query("id") idQuery: String
    )

    // DATABASE Service (Postgrest Announcements Table)
    @GET("rest/v1/announcements")
    suspend fun getAnnouncements(
        @Header("apikey") apiKey: String
    ): List<SupabaseAnnouncement>

    @POST("rest/v1/announcements")
    suspend fun insertAnnouncement(
        @Header("apikey") apiKey: String,
        @Header("Authorization") token: String,
        @Body announcement: SupabaseAnnouncement
    ): List<SupabaseAnnouncement>
}

object SupabaseClient {
    private var apiService: SupabaseApi? = null
    private var currentUrl: String? = null

    fun getApi(baseUrl: String): SupabaseApi {
        if (apiService == null || currentUrl != baseUrl) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val moshi = com.squareup.moshi.Moshi.Builder()
                .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            apiService = retrofit.create(SupabaseApi::class.java)
            currentUrl = baseUrl
        }
        return apiService!!
    }
}
