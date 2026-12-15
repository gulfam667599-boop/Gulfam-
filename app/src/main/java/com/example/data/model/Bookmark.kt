package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BookmarkType {
    QURAN, HADITH, DUA;

    companion object {
        fun fromRaw(raw: String?): BookmarkType =
            entries.firstOrNull { it.name == raw } ?: QURAN
    }
}

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = BookmarkType.QURAN.name,
    val title: String = "",
    val subtitle: String = "",
    val arabicText: String = "",
    val translationText: String = "",
    val reference: String = "",
    val surahNumber: Int = 0,
    val ayahNumber: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun safeType(): BookmarkType = BookmarkType.fromRaw(type)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "type" to safeType().name,
        "title" to title.ifBlank { "Saved Item" }.take(160),
        "subtitle" to subtitle.take(200),
        "arabicText" to arabicText.take(2500),
        "translationText" to translationText.take(2500),
        "reference" to reference.ifBlank { "SIRAT" }.take(120),
        "surahNumber" to surahNumber.coerceIn(0, 114),
        "ayahNumber" to ayahNumber.coerceIn(0, 286),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
