package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class HadithApiCollectionResponse(
    val hadiths: List<HadithApiDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class HadithApiDto(
    val hadithnumber: Double? = null,
    val arabicnumber: Double? = null,
    val text: String? = null
)

interface HadithApiService {
    @GET("editions/{edition}/sections/{section}.json")
    suspend fun getSection(
        @Path("edition") edition: String,
        @Path("section") section: Int
    ): HadithApiCollectionResponse
}
