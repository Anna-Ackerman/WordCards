package com.example.wordcards.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WordData(
    val word: String,
    val translation: String,
    val transcription: String,
    val audioUrl: String,
    val imageUrl: String
)

object ApiService {

    // Pexels API Key
    private const val PEXELS_API_KEY = "" //Тут Pexels API Key

    /**
     * Отримує всі дані для слова: переклад, транскрипцію, аудіо та зображення
     */
    suspend fun fetchWordData(word: String, fromLang: String = "en", toLang: String = "uk"): WordData? {
        return withContext(Dispatchers.IO) {
            try {
                // Отримуємо переклад
                val translation = getTranslation(word, fromLang, toLang) ?: word

                // Отримуємо транскрипцію та аудіо
                val dictionaryData = getDictionaryData(word)
                val transcription = dictionaryData.first
                val audioUrl = dictionaryData.second

                // Отримуємо зображення через Pexels
                val imageUrl = getImageFromPexels(word)

                WordData(
                    word = word,
                    translation = translation,
                    transcription = transcription,
                    audioUrl = audioUrl,
                    imageUrl = imageUrl
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    /**
     * MyMemory Translation API - безкоштовний переклад
     */
    private suspend fun getTranslation(text: String, fromLang: String, toLang: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val encodedText = URLEncoder.encode(text, "UTF-8")
                val urlString = "https://api.mymemory.translated.net/get?q=$encodedText&langpair=$fromLang|$toLang"

                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val translatedText = json.getJSONObject("responseData").getString("translatedText")
                    connection.disconnect()
                    translatedText
                } else {
                    connection.disconnect()
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    /**
     * Free Dictionary API - безкоштовна транскрипція та аудіо
     */
    private suspend fun getDictionaryData(word: String): Pair<String, String> {
        return withContext(Dispatchers.IO) {
            try {
                val urlString = "https://api.dictionaryapi.dev/api/v2/entries/en/$word"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonArray = JSONArray(response)

                    if (jsonArray.length() > 0) {
                        val firstEntry = jsonArray.getJSONObject(0)

                        // Отримуємо транскрипцію
                        var transcription = ""
                        if (firstEntry.has("phonetic") && !firstEntry.isNull("phonetic")) {
                            transcription = firstEntry.getString("phonetic")
                        } else if (firstEntry.has("phonetics")) {
                            val phonetics = firstEntry.getJSONArray("phonetics")
                            for (i in 0 until phonetics.length()) {
                                val phonetic = phonetics.getJSONObject(i)
                                if (phonetic.has("text") && !phonetic.isNull("text")) {
                                    transcription = phonetic.getString("text")
                                    break
                                }
                            }
                        }

                        // Отримуємо аудіо URL
                        var audioUrl = ""
                        if (firstEntry.has("phonetics")) {
                            val phonetics = firstEntry.getJSONArray("phonetics")
                            for (i in 0 until phonetics.length()) {
                                val phonetic = phonetics.getJSONObject(i)
                                if (phonetic.has("audio") && !phonetic.isNull("audio")) {
                                    val audio = phonetic.getString("audio")
                                    if (audio.isNotEmpty()) {
                                        audioUrl = audio
                                        break
                                    }
                                }
                            }
                        }

                        connection.disconnect()
                        return@withContext Pair(
                            if (transcription.isNotEmpty()) transcription else "[...]",
                            audioUrl
                        )
                    }
                }
                connection.disconnect()
                Pair("[...]", "")
            } catch (e: Exception) {
                e.printStackTrace()
                Pair("[...]", "")
            }
        }
    }

    /**
     * Pexels API - зображення за запитом
     * Безкоштовний API з 200 запитами/годину
     */
    private suspend fun getImageFromPexels(query: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val encodedQuery = URLEncoder.encode(query, "UTF-8")
                val urlString = "https://api.pexels.com/v1/search?query=$encodedQuery&per_page=1&orientation=landscape"

                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", PEXELS_API_KEY)
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val photos = json.getJSONArray("photos")

                    if (photos.length() > 0) {
                        val photo = photos.getJSONObject(0)
                        val src = photo.getJSONObject("src")
                        // Отримуємо medium розмір (оптимально для мобільних)
                        val imageUrl = src.getString("medium")
                        connection.disconnect()
                        return@withContext imageUrl
                    }
                }
                connection.disconnect()

                // Якщо не знайшли - fallback до placeholder
                getFallbackImage(query)
            } catch (e: Exception) {
                e.printStackTrace()
                getFallbackImage(query)
            }
        }
    }

    /**
     * Fallback зображення, якщо Pexels не знайшов
     */
    private fun getFallbackImage(query: String): String {
        return try {
            "https://via.placeholder.com/400x300/6C63FF/FFFFFF?text=${URLEncoder.encode(query, "UTF-8")}"
        } catch (e: Exception) {
            "https://via.placeholder.com/400x300/6C63FF/FFFFFF?text=Image"
        }
    }
}

/**
 * Кеш для збереження отриманих даних
 */
object WordDataCache {
    private val cache = mutableMapOf<String, WordData>()

    fun get(word: String): WordData? = cache[word.lowercase()]

    fun put(word: String, data: WordData) {
        cache[word.lowercase()] = data
    }

    fun clear() {
        cache.clear()
    }
}