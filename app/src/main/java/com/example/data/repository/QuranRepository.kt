package com.example.data.repository

import com.example.core.AppLanguage
import com.example.data.local.QuranMetadataCatalog
import com.example.data.model.AyahItem
import com.example.data.model.SurahDetail
import com.example.data.remote.QuranApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class QuranRepository {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val api: QuranApiService = Retrofit.Builder()
        .baseUrl("https://api.alquran.cloud/v1/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(QuranApiService::class.java)

    private val cache = ConcurrentHashMap<String, SurahDetail>()

    suspend fun getSurahDetail(surahNumber: Int, language: AppLanguage): Result<SurahDetail> {
        val meta = QuranMetadataCatalog.allSurahs.firstOrNull { it.number == surahNumber }
            ?: return Result.failure(IllegalArgumentException("Invalid Surah number: $surahNumber"))

        val edition = language.quranEditionId
        val cacheKey = "${surahNumber}_$edition"
        cache[cacheKey]?.let { return Result.success(it) }

        val audioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/$surahNumber.mp3"

        return try {
            val response = api.getSurahWithTranslation(surahNumber, edition)
            val arabicDto = response.data.getOrNull(0)
            val translationDto = response.data.getOrNull(1)
            if (arabicDto == null || translationDto == null || arabicDto.ayahs.isEmpty()) {
                throw IllegalStateException("Incomplete Surah response from AlQuran Cloud.")
            }

            val ayahs = arabicDto.ayahs.mapIndexed { index, arAyah ->
                val trText = translationDto.ayahs.getOrNull(index)?.text.orEmpty()
                AyahItem(
                    numberInSurah = arAyah.numberInSurah,
                    arabicText = arAyah.text,
                    translationText = trText
                )
            }

            val detail = SurahDetail(
                meta = meta,
                ayahs = ayahs,
                editionName = language.quranTranslationName,
                isVerifiedTranslation = language.isScholarlyTranslation,
                audioUrl = audioUrl
            )
            cache[cacheKey] = detail
            Result.success(detail)
        } catch (e: Exception) {
            val offlineAyahs = QuranMetadataCatalog.offlineAyahsFor(surahNumber)
            if (offlineAyahs != null) {
                val fallback = SurahDetail(
                    meta = meta,
                    ayahs = offlineAyahs,
                    editionName = "Sahih International (Offline Verified Bundle)",
                    isVerifiedTranslation = true,
                    audioUrl = audioUrl
                )
                Result.success(fallback)
            } else {
                Result.failure(e)
            }
        }
    }
}
