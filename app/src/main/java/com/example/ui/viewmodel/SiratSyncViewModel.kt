package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.data.local.LocalBookmarkRecord
import com.example.data.local.LocalPreferencesStore
import com.example.data.local.LocalSettings
import com.example.data.model.AsrJuristic
import com.example.data.model.Bookmark
import com.example.data.model.CalculationMethod
import com.example.data.model.ThemePreference
import com.example.data.model.UserProfile
import com.example.data.repository.UserCloudRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppSettingsViewModel(
    private val localStore: LocalPreferencesStore
) : ViewModel() {

    val localSettings: StateFlow<LocalSettings> = localStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = LocalSettings()
        )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { localStore.setLanguage(language) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { localStore.setThemePreference(theme) }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { localStore.setCalculationMethod(method) }
    }

    fun setAsrJuristic(asr: AsrJuristic) {
        viewModelScope.launch { localStore.setAsrJuristic(asr) }
    }

    fun setArabicFontSize(sp: Int) {
        viewModelScope.launch { localStore.setArabicFontSize(sp) }
    }

    fun setReadingProgress(surah: Int, ayah: Int) {
        viewModelScope.launch { localStore.setReadingProgress(surah, ayah) }
    }

    fun setTasbeehTotal(total: Int) {
        viewModelScope.launch { localStore.setTasbeehTotal(total) }
    }

    fun setAnalyticsOptOut(optOut: Boolean) {
        viewModelScope.launch { localStore.setAnalyticsOptOut(optOut) }
    }

    fun setPrayerNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { localStore.setPrayerNotificationsEnabled(enabled) }
    }

    fun setLocation(cityName: String, latitude: Double, longitude: Double, timeZoneId: String) {
        viewModelScope.launch { localStore.setLocation(cityName, latitude, longitude, timeZoneId) }
    }

    fun toggleLocalBookmark(record: LocalBookmarkRecord) {
        viewModelScope.launch { localStore.toggleLocalBookmark(record) }
    }
}

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudSyncViewModel(
    private val repository: UserCloudRepository,
    private val localStore: LocalPreferencesStore,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val profileState: StateFlow<CloudUiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to sync profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    val bookmarksState: StateFlow<CloudUiState<List<Bookmark>>> = repository.observeBookmarks(currentUserId)
        .map<List<Bookmark>, CloudUiState<List<Bookmark>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing bookmarks", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to sync bookmarks"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    init {
        ensureProfileInitialized()
    }

    private fun ensureProfileInitialized() {
        viewModelScope.launch {
            val local = localStore.settingsFlow.first()
            val initial = UserProfile(
                userId = currentUserId,
                displayName = initialDisplayName.ifBlank { "Muslim Believer" },
                preferredLanguage = local.language.code,
                calculationMethod = local.calculationMethod.id,
                asrJuristic = local.asrJuristic.id,
                arabicFontSizeSp = local.arabicFontSizeSp,
                lastSurahNumber = local.lastSurahNumber,
                lastAyahNumber = local.lastAyahNumber,
                tasbeehTotalCount = local.tasbeehTotalCount,
                analyticsOptOut = local.analyticsOptOut,
                prayerNotificationsEnabled = local.prayerNotificationsEnabled
            )
            repository.ensureUserProfile(currentUserId, initial)
        }
    }

    fun syncPreferencesFromLocal() {
        viewModelScope.launch {
            val local = localStore.settingsFlow.first()
            val res = repository.updatePreferences(
                userId = currentUserId,
                displayName = initialDisplayName.ifBlank { "Muslim Believer" },
                preferredLanguage = local.language.code,
                calculationMethod = local.calculationMethod.id,
                asrJuristic = local.asrJuristic.id,
                arabicFontSizeSp = local.arabicFontSizeSp,
                tasbeehTotalCount = local.tasbeehTotalCount,
                analyticsOptOut = local.analyticsOptOut,
                prayerNotificationsEnabled = local.prayerNotificationsEnabled
            )
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to sync preferences"
            }
        }
    }

    fun syncReadingProgress(surah: Int, ayah: Int) {
        viewModelScope.launch {
            localStore.setReadingProgress(surah, ayah)
            repository.updateReadingProgress(currentUserId, surah, ayah)
        }
    }

    fun toggleCloudBookmark(record: LocalBookmarkRecord, currentlySaved: Boolean) {
        viewModelScope.launch {
            val result = if (currentlySaved) {
                repository.deleteBookmark(currentUserId, record.id)
            } else {
                repository.saveBookmark(
                    userId = currentUserId,
                    bookmarkId = record.id,
                    bookmark = Bookmark(
                        userId = currentUserId,
                        type = record.type,
                        title = record.title,
                        subtitle = record.subtitle,
                        arabicText = record.arabicText,
                        translationText = record.translationText,
                        reference = record.reference,
                        surahNumber = record.surahNumber,
                        ayahNumber = record.ayahNumber
                    )
                )
            }
            if (result.isFailure) {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Bookmark sync failed"
            }
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val cloudRes = repository.deleteUserCloudData(currentUserId)
        localStore.clearAll()
        return cloudRes
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private companion object {
        const val TAG = "CloudSyncVM"
    }
}
