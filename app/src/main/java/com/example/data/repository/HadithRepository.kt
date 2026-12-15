package com.example.data.repository

import com.example.data.local.AuthenticIslamicCatalog
import com.example.data.model.HadithItem
import com.example.data.remote.HadithApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

enum class HadithCollectionSource(
    val title: String,
    val editionId: String,
    val defaultSection: Int
) {
    VERIFIED_CLASSICS("Verified Classics (Offline)", "offline", 1),
    BUKHARI("Sahih al-Bukhari · Book 1", "eng-bukhari", 1),
    MUSLIM("Sahih Muslim · Book 1", "eng-muslim", 1),
    ABU_DAWUD("Sunan Abi Dawud · Book 1", "eng-abudawud", 1),
    TIRMIDHI("Jami' at-Tirmidhi · Book 1", "eng-tirmidhi", 1)
}

class HadithRepository {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val api: HadithApiService = Retrofit.Builder()
        .baseUrl("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(HadithApiService::class.java)

    suspend fun loadCollection(source: HadithCollectionSource): Result<List<HadithItem>> {
        if (source == HadithCollectionSource.VERIFIED_CLASSICS) {
            return Result.success(AuthenticIslamicCatalog.verifiedHadiths)
        }
        return try {
            val response = api.getSection(source.editionId, source.defaultSection)
            val items = response.hadiths
                .filter { !it.text.isNullOrBlank() }
                .take(40)
                .mapIndexed { idx, dto ->
                    val num = dto.hadithnumber?.let {
                        if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                    } ?: (idx + 1).toString()
                    HadithItem(
                        id = "${source.editionId}_$num",
                        collection = source.title.substringBefore(" ·"),
                        hadithNumber = num,
                        narrator = "Recorded in ${source.title.substringBefore(" ·")}",
                        topic = source.title,
                        arabicText = "",
                        englishText = dto.text.orEmpty().trim(),
                        grade = "Referenced Collection"
                    )
                }
            if (items.isEmpty()) {
                Result.failure(IllegalStateException("No hadith entries returned for this section."))
            } else {
                Result.success(items)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
