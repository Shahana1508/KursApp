package az.example.kurs.domain.repository

import az.example.kurs.domain.model.CurrenciesResult

interface CurrencyRepository {
    suspend fun getCurrencies(): CurrenciesResult
}