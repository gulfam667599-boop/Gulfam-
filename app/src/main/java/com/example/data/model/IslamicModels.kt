package com.example.data.model

enum class ThemePreference(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light (Ivory & Emerald)"),
    DARK("Dark (Obsidian & Gold)");

    companion object {
        fun fromName(name: String?): ThemePreference =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

enum class CalculationMethod(
    val id: String,
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutesAfterMaghrib: Int? = null
) {
    MWL("MWL", "Muslim World League", 18.0, 17.0),
    ISNA("ISNA", "ISNA (North America)", 15.0, 15.0),
    EGYPT("EGYPT", "Egyptian General Authority", 19.5, 17.5),
    MAKKAH("MAKKAH", "Umm al-Qura (Makkah)", 18.5, 0.0, ishaFixedMinutesAfterMaghrib = 90),
    KARACHI("KARACHI", "Univ. of Islamic Sciences, Karachi", 18.0, 18.0),
    TEHRAN("TEHRAN", "Inst. of Geophysics, Tehran", 17.7, 14.0);

    companion object {
        fun fromId(id: String?): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: MWL
    }
}

enum class AsrJuristic(val id: String, val displayName: String, val shadowFactor: Int) {
    SHAFI("SHAFI", "Standard (Shafi'i, Maliki, Hanbali)", 1),
    HANAFI("HANAFI", "Hanafi", 2);

    companion object {
        fun fromId(id: String?): AsrJuristic =
            entries.firstOrNull { it.id == id } ?: SHAFI
    }
}

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val ayahCount: Int,
    val revelationType: String
)

data class AyahItem(
    val numberInSurah: Int,
    val arabicText: String,
    val translationText: String,
    val sajda: Boolean = false
)

data class SurahDetail(
    val meta: SurahMeta,
    val ayahs: List<AyahItem>,
    val editionName: String,
    val isVerifiedTranslation: Boolean,
    val audioUrl: String
)

data class HadithItem(
    val id: String,
    val collection: String,
    val hadithNumber: String,
    val narrator: String,
    val topic: String,
    val arabicText: String,
    val englishText: String,
    val grade: String
)

data class DuaItem(
    val id: String,
    val category: DuaCategory,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val translation: String,
    val reference: String
)

enum class DuaCategory(val title: String) {
    MORNING("Morning Adhkar"),
    EVENING("Evening Adhkar"),
    PRAYER("Salah & Wudu"),
    DAILY("Daily & Protection"),
    QURANIC("Quranic Rabbana Duas")
}

data class PrayerTimeEntry(
    val name: String,
    val arabicName: String,
    val timeFormatted: String,
    val minutesFromMidnight: Int,
    val isNext: Boolean = false
)

data class CityPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class HijriDateInfo(
    val day: Int,
    val monthNumber: Int,
    val monthNameEnglish: String,
    val monthNameArabic: String,
    val year: Int,
    val gregorianFormatted: String,
    val upcomingEvents: List<IslamicEvent>
)

data class IslamicEvent(
    val hijriMonth: Int,
    val hijriDay: Int,
    val title: String,
    val description: String
)

data class EducationTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val steps: List<EducationStep>
)

data class EducationStep(
    val title: String,
    val detail: String,
    val arabicQuote: String? = null,
    val reference: String? = null
)

data class ShoppingLinkItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val retailer: String,
    val searchUrl: String
)

data class VideoChannelItem(
    val id: String,
    val title: String,
    val speakerOrOrg: String,
    val topic: String,
    val description: String,
    val url: String
)
