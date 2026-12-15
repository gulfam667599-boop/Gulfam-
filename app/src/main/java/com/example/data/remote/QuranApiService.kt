package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class AlQuranEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranSurahEditionDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AlQuranAyahDto>,
    val edition: AlQuranEditionInfoDto? = null
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int? = null,
    val page: Int? = null
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionInfoDto(
    val identifier: String,
    val language: String,
    val name: String,
    val englishName: String
)

interface QuranApiService {
    @GET("surah/{surahNumber}/editions/quran-uthmani,{translationEdition}")
    suspend fun getSurahWithTranslation(
        @Path("surahNumber") surahNumber: Int,
        @Path("translationEdition") translationEdition: String
    ): AlQuranEditionsResponse
}
