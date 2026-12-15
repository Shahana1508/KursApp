package az.example.kurs.data.repository

import az.example.kurs.data.mapper.toDomain
import az.example.kurs.data.model.ApiResult
import az.example.kurs.data.remote.FrankfurterRemoteDataSource
import az.example.kurs.domain.model.CurrenciesResult
import az.example.kurs.domain.repository.CurrencyRepository

class CurrencyRepositoryImpl(private val remoteDataSource: FrankfurterRemoteDataSource) : CurrencyRepository{
    override suspend fun getCurrencies(): CurrenciesResult {
        val result = remoteDataSource.getCurrencies()
        when(result){
            is ApiResult.Failed -> {
                return CurrenciesResult.Failed(result.reason)

            }
            is ApiResult.Ok -> {
                val currencies = result.value.filter { it.type=="currency" }.map { it.toDomain() }
                return CurrenciesResult.Success(currencies)
            }
        }
    }

}