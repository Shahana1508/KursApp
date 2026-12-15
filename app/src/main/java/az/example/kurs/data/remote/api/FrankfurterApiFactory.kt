package az.example.kurs.data.remote.api

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object FrankfurterApiFactory {
    private const val BASE_URL = "https://api.frankfurter.dev/v2/"

    val json = Json {
        ignoreUnknownKeys = true // if response coming from backend changes f.ex additional field added serialization will fail,
        // ignore unknown field
        explicitNulls = false
    }

    fun create(okHttpClient: OkHttpClient): FrankfurterApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
            .create(FrankfurterApi::class.java)
    }
}