package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val preferredLanguage: String = "en",
    val calculationMethod: String = "MWL",
    val asrJuristic: String = "SHAFI",
    val arabicFontSizeSp: Int = 26,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val tasbeehTotalCount: Int = 0,
    val analyticsOptOut: Boolean = false,
    val prayerNotificationsEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.take(100),
        "preferredLanguage" to preferredLanguage,
        "calculationMethod" to calculationMethod,
        "asrJuristic" to asrJuristic,
        "arabicFontSizeSp" to arabicFontSizeSp.coerceIn(18, 44),
        "lastSurahNumber" to lastSurahNumber.coerceIn(1, 114),
        "lastAyahNumber" to lastAyahNumber.coerceIn(1, 286),
        "tasbeehTotalCount" to tasbeehTotalCount.coerceIn(0, 10_000_000),
        "analyticsOptOut" to analyticsOptOut,
        "prayerNotificationsEnabled" to prayerNotificationsEnabled,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
