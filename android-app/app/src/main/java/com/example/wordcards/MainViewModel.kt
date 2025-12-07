package com.example.wordcards

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcards.api.*
import kotlinx.coroutines.launch

// ==================== LOCAL DATA MODELS ====================
data class Word(
    val id: Long,
    val word: String,
    val translation: String,
    val transcription: String,
    val imageUrl: String,
    val audioUrl: String,
    val categoryId: Long,
    val isLearned: Boolean,
    val progress: Int
)

data class Category(
    val id: Long,
    val name: String,
    val wordsCount: Int,
    val progress: Int
)

data class User(
    val id: Long,
    val email: String,
    val token: String
)

// ==================== VIEWMODEL ====================
class MainViewModel : ViewModel() {
    var currentUser by mutableStateOf<User?>(null)
    var isAuthenticated by mutableStateOf(false)
    var categories by mutableStateOf<List<Category>>(emptyList())
    var currentCategory by mutableStateOf<Category?>(null)
    var words by mutableStateOf<List<Word>>(emptyList())
    var learnedWords by mutableStateOf<List<Word>>(emptyList())
    var currentScreen by mutableStateOf("login")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf("")

    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                isLoading = true
                val response = ApiClient.api.login(LoginRequest(email, password))

                if (response.success && response.data != null) {
                    currentUser = User(
                        id = response.data.userId,
                        email = response.data.email,
                        token = response.data.token
                    )
                    isAuthenticated = true
                    currentScreen = "categories"
                    loadCategories()
                    onSuccess()
                } else {
                    onError(response.message ?: "Помилка входу")
                }
            } catch (e: Exception) {
                onError("Помилка з'єднання: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                isLoading = true
                val response = ApiClient.api.register(RegisterRequest(email, password))

                if (response.success && response.data != null) {
                    currentUser = User(
                        id = response.data.userId,
                        email = response.data.email,
                        token = response.data.token
                    )
                    isAuthenticated = true
                    currentScreen = "categories"
                    loadCategories()
                    onSuccess()
                } else {
                    onError(response.message ?: "Помилка реєстрації")
                }
            } catch (e: Exception) {
                onError("Помилка з'єднання: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun logout() {
        currentUser = null
        isAuthenticated = false
        categories = emptyList()
        words = emptyList()
        learnedWords = emptyList()
        currentScreen = "login"
    }

    fun loadCategories() {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.getCategories(userId)

                if (response.success && response.data != null) {
                    categories = response.data.map { it.toLocal() }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка завантаження розділів: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.createCategory(userId, CategoryRequest(name))

                if (response.success && response.data != null) {
                    loadCategories()
                }
            } catch (e: Exception) {
                errorMessage = "Помилка створення розділу: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateCategory(categoryId: Long, newName: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.updateCategory(
                    userId,
                    categoryId,
                    CategoryUpdateRequest(newName)
                )

                if (response.success) {
                    loadCategories()
                }
            } catch (e: Exception) {
                errorMessage = "Помилка оновлення розділу: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.deleteCategory(userId, categoryId)

                if (response.success) {
                    loadCategories()
                    if (currentCategory?.id == categoryId) {
                        currentScreen = "categories"
                        currentCategory = null
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка видалення розділу: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadWords(categoryId: Long) {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.getCategoryWords(userId, categoryId)

                if (response.success && response.data != null) {
                    words = response.data.map { it.toLocal() }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка завантаження слів: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadLearnedWords() {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.getLearnedWords(userId)

                if (response.success && response.data != null) {
                    learnedWords = response.data.map { it.toLocal() }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка завантаження вивчених слів: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun addWord(categoryId: Long, englishWord: String) {
        try {
            isLoading = true
            val userId = currentUser?.id ?: return

            // Отримуємо дані слова з API
            var wordData = WordDataCache.get(englishWord)
            if (wordData == null) {
                wordData = ApiService.fetchWordData(englishWord, "en", "uk")
            }

            if (wordData != null) {
                WordDataCache.put(englishWord, wordData)

                val request = WordManualRequest(
                    word = wordData.word,
                    translation = wordData.translation,
                    transcription = wordData.transcription,
                    imageUrl = wordData.imageUrl,
                    audioUrl = wordData.audioUrl,
                    categoryId = categoryId
                )

                val response = ApiClient.api.createWord(userId, request)

                if (response.success) {
                    loadWords(categoryId)
                }
            }
        } catch (e: Exception) {
            errorMessage = "Помилка додавання слова: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    fun updateWordData(
        wordId: Long,
        translation: String? = null,
        transcription: String? = null,
        imageUrl: String? = null
    ) {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val request = WordUpdateRequest(
                    translation = translation,
                    transcription = transcription,
                    imageUrl = imageUrl
                )

                val response = ApiClient.api.updateWord(userId, wordId, request)

                if (response.success) {
                    currentCategory?.id?.let { loadWords(it) }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка оновлення слова: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun toggleLearnedStatus(word: Word) {
        viewModelScope.launch {
            try {
                val userId = currentUser?.id ?: return@launch
                val request = WordUpdateRequest(isLearned = !word.isLearned)

                val response = ApiClient.api.updateWord(userId, word.id, request)

                if (response.success) {
                    currentCategory?.id?.let { loadWords(it) }
                    if (currentScreen == "learned") {
                        loadLearnedWords()
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка оновлення статусу: ${e.message}"
            }
        }
    }

    fun deleteWord(wordId: Long) {
        viewModelScope.launch {
            try {
                isLoading = true
                val userId = currentUser?.id ?: return@launch
                val response = ApiClient.api.deleteWord(userId, wordId)

                if (response.success) {
                    currentCategory?.id?.let { loadWords(it) }
                }
            } catch (e: Exception) {
                errorMessage = "Помилка видалення слова: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Converter methods
    private fun CategoryResponse.toLocal() = Category(
        id = id,
        name = name,
        wordsCount = wordsCount,
        progress = progress
    )

    private fun WordResponse.toLocal() = Word(
        id = id,
        word = word,
        translation = translation,
        transcription = transcription ?: "",
        imageUrl = imageUrl ?: "",
        audioUrl = audioUrl ?: "",
        categoryId = categoryId,
        isLearned = isLearned,
        progress = progress
    )
}