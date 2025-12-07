package com.example.wordcards.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// ==================== DATA MODELS ====================
data class RegisterRequest(val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class AuthResponse(val token: String, val userId: Long, val email: String)

data class CategoryRequest(val name: String)
data class CategoryResponse(
    val id: Long,
    val name: String,
    val wordsCount: Int,
    val progress: Int,
    val createdAt: String
)
data class CategoryUpdateRequest(val name: String)

data class WordManualRequest(
    val word: String,
    val translation: String,
    val transcription: String?,
    val imageUrl: String?,
    val audioUrl: String?,
    val categoryId: Long
)

data class WordResponse(
    val id: Long,
    val word: String,
    val translation: String,
    val transcription: String?,
    val imageUrl: String?,
    val audioUrl: String?,
    val isLearned: Boolean,
    val progress: Int,
    val categoryId: Long,
    val createdAt: String
)

data class WordUpdateRequest(
    val translation: String? = null,
    val transcription: String? = null,
    val imageUrl: String? = null,
    val isLearned: Boolean? = null,
    val progress: Int? = null
)

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?
)

// ==================== RETROFIT INTERFACE ====================
interface WordCardsApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>

    @GET("api/categories")
    suspend fun getCategories(@Header("User-Id") userId: Long): ApiResponse<List<CategoryResponse>>

    @POST("api/categories")
    suspend fun createCategory(
        @Header("User-Id") userId: Long,
        @Body request: CategoryRequest
    ): ApiResponse<CategoryResponse>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Header("User-Id") userId: Long,
        @Path("id") categoryId: Long,
        @Body request: CategoryUpdateRequest
    ): ApiResponse<CategoryResponse>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(
        @Header("User-Id") userId: Long,
        @Path("id") categoryId: Long
    ): ApiResponse<Unit>

    @GET("api/words/category/{categoryId}")
    suspend fun getCategoryWords(
        @Header("User-Id") userId: Long,
        @Path("categoryId") categoryId: Long
    ): ApiResponse<List<WordResponse>>

    @GET("api/words/learned")
    suspend fun getLearnedWords(@Header("User-Id") userId: Long): ApiResponse<List<WordResponse>>

    @POST("api/words")
    suspend fun createWord(
        @Header("User-Id") userId: Long,
        @Body request: WordManualRequest
    ): ApiResponse<WordResponse>

    @PUT("api/words/{id}")
    suspend fun updateWord(
        @Header("User-Id") userId: Long,
        @Path("id") wordId: Long,
        @Body request: WordUpdateRequest
    ): ApiResponse<WordResponse>

    @DELETE("api/words/{id}")
    suspend fun deleteWord(
        @Header("User-Id") userId: Long,
        @Path("id") wordId: Long
    ): ApiResponse<Unit>
}

// ==================== API CLIENT ====================
object ApiClient {

    // Автоматично визначає, де ти запускаєш додаток
    private val BASE_URL: String by lazy {
        when {
            // Якщо запускаєш на емуляторі — використовуємо 10.0.2.2
            android.os.Build.FINGERPRINT.contains("generic") ||
                    android.os.Build.FINGERPRINT.contains("emulator") ||
                    android.os.Build.MODEL.contains("Emulator") ||
                    android.os.Build.MANUFACTURER.contains("Genymotion") -> {
                "http://10.0.2.2:8080/"
            }
            // Якщо на реальному телефоні — використовуємо IP комп'ютера
            else -> {
                "" // ← ТУТ IP
            }
        }
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: WordCardsApi by lazy {
        retrofit.create(WordCardsApi::class.java)
    }
}
