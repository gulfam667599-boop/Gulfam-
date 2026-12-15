package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.data.model.AsrJuristic
import com.example.data.model.CalculationMethod
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.siratDataStore: DataStore<Preferences> by preferencesDataStore(name = "sirat_preferences")

data class LocalSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val calculationMethod: CalculationMethod = CalculationMethod.MWL,
    val asrJuristic: AsrJuristic = AsrJuristic.SHAFI,
    val arabicFontSizeSp: Int = 30,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val tasbeehTotalCount: Int = 0,
    val analyticsOptOut: Boolean = false,
    val prayerNotificationsEnabled: Boolean = false,
    val cityName: String = "Makkah",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val timeZoneId: String = "Asia/Riyadh",
    val localBookmarks: List<LocalBookmarkRecord> = emptyList()
)

data class LocalBookmarkRecord(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val arabicText: String,
    val translationText: String,
    val reference: String,
    val surahNumber: Int,
    val ayahNumber: Int
)

class LocalPreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME = stringPreferencesKey("theme_pref")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_JURISTIC = stringPreferencesKey("asr_juristic")
        val ARABIC_FONT_SP = intPreferencesKey("arabic_font_sp")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val TASBEEH_TOTAL = intPreferencesKey("tasbeeh_total")
        val ANALYTICS_OPT_OUT = booleanPreferencesKey("analytics_opt_out")
        val PRAYER_NOTIF = booleanPreferencesKey("prayer_notif")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val LOCAL_BOOKMARKS_JSON = stringPreferencesKey("local_bookmarks_json")
    }

    val settingsFlow: Flow<LocalSettings> = context.siratDataStore.data.map { prefs ->
        LocalSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themePreference = ThemePreference.fromName(prefs[Keys.THEME]),
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD]),
            asrJuristic = AsrJuristic.fromId(prefs[Keys.ASR_JURISTIC]),
            arabicFontSizeSp = (prefs[Keys.ARABIC_FONT_SP] ?: 30).coerceIn(22, 46),
            lastSurahNumber = (prefs[Keys.LAST_SURAH] ?: 1).coerceIn(1, 114),
            lastAyahNumber = (prefs[Keys.LAST_AYAH] ?: 1).coerceIn(1, 286),
            tasbeehTotalCount = (prefs[Keys.TASBEEH_TOTAL] ?: 0).coerceAtLeast(0),
            analyticsOptOut = prefs[Keys.ANALYTICS_OPT_OUT] ?: false,
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIF] ?: false,
            cityName = prefs[Keys.CITY_NAME] ?: "Makkah",
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: "Asia/Riyadh",
            localBookmarks = decodeBookmarks(prefs[Keys.LOCAL_BOOKMARKS_JSON])
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.siratDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.siratDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.siratDataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setAsrJuristic(asr: AsrJuristic) {
        context.siratDataStore.edit { it[Keys.ASR_JURISTIC] = asr.id }
    }

    suspend fun setArabicFontSize(sp: Int) {
        context.siratDataStore.edit { it[Keys.ARABIC_FONT_SP] = sp.coerceIn(22, 46) }
    }

    suspend fun setReadingProgress(surah: Int, ayah: Int) {
        context.siratDataStore.edit {
            it[Keys.LAST_SURAH] = surah.coerceIn(1, 114)
            it[Keys.LAST_AYAH] = ayah.coerceIn(1, 286)
        }
    }

    suspend fun setTasbeehTotal(total: Int) {
        context.siratDataStore.edit { it[Keys.TASBEEH_TOTAL] = total.coerceAtLeast(0) }
    }

    suspend fun setAnalyticsOptOut(optOut: Boolean) {
        context.siratDataStore.edit { it[Keys.ANALYTICS_OPT_OUT] = optOut }
    }

    suspend fun setPrayerNotificationsEnabled(enabled: Boolean) {
        context.siratDataStore.edit { it[Keys.PRAYER_NOTIF] = enabled }
    }

    suspend fun setLocation(cityName: String, latitude: Double, longitude: Double, timeZoneId: String) {
        context.siratDataStore.edit {
            it[Keys.CITY_NAME] = cityName
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
            it[Keys.TIMEZONE_ID] = timeZoneId
        }
    }

    suspend fun toggleLocalBookmark(record: LocalBookmarkRecord) {
        context.siratDataStore.edit { prefs ->
            val current = decodeBookmarks(prefs[Keys.LOCAL_BOOKMARKS_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == record.id }
            if (idx >= 0) {
                current.removeAt(idx)
            } else {
                current.add(0, record)
            }
            prefs[Keys.LOCAL_BOOKMARKS_JSON] = encodeBookmarks(current)
        }
    }

    suspend fun clearAll() {
        context.siratDataStore.edit { it.clear() }
    }

    private fun decodeBookmarks(raw: String?): List<LocalBookmarkRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                LocalBookmarkRecord(
                    id = obj.optString("id"),
                    type = obj.optString("type", "QURAN"),
                    title = obj.optString("title"),
                    subtitle = obj.optString("subtitle"),
                    arabicText = obj.optString("arabicText"),
                    translationText = obj.optString("translationText"),
                    reference = obj.optString("reference"),
                    surahNumber = obj.optInt("surahNumber", 0),
                    ayahNumber = obj.optInt("ayahNumber", 0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeBookmarks(list: List<LocalBookmarkRecord>): String {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id)
                put("type", b.type)
                put("title", b.title)
                put("subtitle", b.subtitle)
                put("arabicText", b.arabicText)
                put("translationText", b.translationText)
                put("reference", b.reference)
                put("surahNumber", b.surahNumber)
                put("ayahNumber", b.ayahNumber)
            })
        }
        return arr.toString()
    }
}
