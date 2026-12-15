package com.example.ui.viewmodel

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.data.local.QuranMetadataCatalog
import com.example.data.model.SurahDetail
import com.example.data.model.SurahMeta
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SurahDetailUiState {
    data object Loading : SurahDetailUiState
    data class Success(val detail: SurahDetail) : SurahDetailUiState
    data class Error(val message: String) : SurahDetailUiState
}

enum class AudioPlaybackState {
    IDLE, BUFFERING, PLAYING, PAUSED, ERROR
}

class QuranViewModel(
    private val repository: QuranRepository = QuranRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filteredSurahs = MutableStateFlow(QuranMetadataCatalog.allSurahs)
    val filteredSurahs: StateFlow<List<SurahMeta>> = _filteredSurahs.asStateFlow()

    private val _surahState = MutableStateFlow<SurahDetailUiState>(SurahDetailUiState.Loading)
    val surahState: StateFlow<SurahDetailUiState> = _surahState.asStateFlow()

    private val _audioState = MutableStateFlow(AudioPlaybackState.IDLE)
    val audioState: StateFlow<AudioPlaybackState> = _audioState.asStateFlow()

    private val _audioError = MutableStateFlow<String?>(null)
    val audioError: StateFlow<String?> = _audioError.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentLoadedSurah: Int = -1
    private var currentLoadedLang: AppLanguage? = null
    private var currentAudioUrl: String? = null

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        val q = query.trim().lowercase()
        _filteredSurahs.value = if (q.isEmpty()) {
            QuranMetadataCatalog.allSurahs
        } else {
            QuranMetadataCatalog.allSurahs.filter {
                it.englishName.lowercase().contains(q) ||
                    it.englishMeaning.lowercase().contains(q) ||
                    it.arabicName.contains(q) ||
                    it.number.toString() == q
            }
        }
    }

    fun loadSurah(surahNumber: Int, language: AppLanguage, forceReload: Boolean = false) {
        if (!forceReload && currentLoadedSurah == surahNumber && currentLoadedLang == language &&
            _surahState.value is SurahDetailUiState.Success
        ) {
            return
        }
        if (currentLoadedSurah != surahNumber) {
            stopAudio()
        }
        currentLoadedSurah = surahNumber
        currentLoadedLang = language
        _surahState.value = SurahDetailUiState.Loading

        viewModelScope.launch {
            val result = repository.getSurahDetail(surahNumber, language)
            _surahState.value = result.fold(
                onSuccess = { SurahDetailUiState.Success(it) },
                onFailure = {
                    SurahDetailUiState.Error(
                        "Unable to load Surah #$surahNumber (${it.localizedMessage ?: "network unavailable"}). Surahs 1, 112, 113, and 114 remain available offline."
                    )
                }
            )
        }
    }

    fun toggleAudio(audioUrl: String) {
        _audioError.value = null
        when (_audioState.value) {
            AudioPlaybackState.PLAYING -> {
                mediaPlayer?.pause()
                _audioState.value = AudioPlaybackState.PAUSED
            }
            AudioPlaybackState.PAUSED -> {
                if (currentAudioUrl == audioUrl) {
                    mediaPlayer?.start()
                    _audioState.value = AudioPlaybackState.PLAYING
                } else {
                    startAudioStream(audioUrl)
                }
            }
            AudioPlaybackState.BUFFERING -> Unit
            AudioPlaybackState.IDLE, AudioPlaybackState.ERROR -> {
                startAudioStream(audioUrl)
            }
        }
    }

    private fun startAudioStream(audioUrl: String) {
        stopAudio()
        currentAudioUrl = audioUrl
        _audioState.value = AudioPlaybackState.BUFFERING
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener {
                    it.start()
                    _audioState.value = AudioPlaybackState.PLAYING
                }
                setOnCompletionListener {
                    _audioState.value = AudioPlaybackState.IDLE
                }
                setOnErrorListener { _, _, _ ->
                    _audioState.value = AudioPlaybackState.ERROR
                    _audioError.value = "Audio stream unavailable offline or blocked."
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _audioState.value = AudioPlaybackState.ERROR
            _audioError.value = e.localizedMessage ?: "Failed to start audio recitation."
        }
    }

    fun stopAudio() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        currentAudioUrl = null
        _audioState.value = AudioPlaybackState.IDLE
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}
