package az.example.kurs.data.remote

import az.example.kurs.data.model.ApiResult
import az.example.kurs.data.model.CurrencyDto
import az.example.kurs.data.model.RateDto
import az.example.kurs.domain.model.RatesError
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException
import retrofit2.HttpException

interface FrankfurterRemoteDataSource {
    suspend fun getCurrencies(): ApiResult<List<CurrencyDto>>
    suspend fun getRate(base: String,
                        quote: String): ApiResult<RateDto>
    suspend fun getRates(base: String,
                         quote: String,
                         from: String,
                         to: String): ApiResult<List<RateDto>>
    suspend fun <T> safeApiCall(
        call: suspend () -> T
    ): ApiResult<T> {
        return try {
            ApiResult.Ok(call())
        } catch (e: CancellationException){
            throw e
        } catch (e: IOException) {
            ApiResult.Failed(RatesError.Network)
        } catch (e: HttpException) {
            ApiResult.Failed(RatesError.Http(e.code()))
        } catch (e: SerializationException) {
            ApiResult.Failed(RatesError.Serialization)
        } catch (e: Exception) {
            ApiResult.Failed(RatesError.Unknown)
        }
    }
}