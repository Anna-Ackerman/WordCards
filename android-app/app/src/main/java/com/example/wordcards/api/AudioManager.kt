package com.example.wordcards.api

import android.content.Context
import android.media.MediaPlayer

/**
 * Менеджер для відтворення аудіо
 */
object AudioManager {
    private var mediaPlayer: MediaPlayer? = null

    fun playAudio(context: Context, audioUrl: String, onComplete: () -> Unit = {}) {
        try {
            // Зупиняємо попереднє відтворення
            stopAudio()

            mediaPlayer = MediaPlayer().apply {
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    mp.start()
                }
                setOnCompletionListener {
                    onComplete()
                    stopAudio()
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
    }

    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying ?: false
    }
}