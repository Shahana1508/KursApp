package az.example.kurs.data.remote.api

import az.example.kurs.data.model.CurrencyDto
import az.example.kurs.data.model.RateDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FrankfurterApi {
    @GET("currencies")
    suspend fun getCurrencies(): List<CurrencyDto>

    @GET("rate/{base}/{quote}")
    suspend fun getRate(
        @Path("base") base: String,
        @Path("quote") quote: String,
    ): RateDto

    @GET("rates")
    suspend fun getRates(
        @Query("base") base: String,
        @Query("quotes") quote: String,
        @Query("from") from: String,
        @Query("to") to: String,
    ): List<RateDto>
}