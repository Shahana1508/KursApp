package az.example.kurs.domain.repository

import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.model.RateResult
import az.example.kurs.domain.model.RateTrendResult
import java.time.LocalDate


interface RateRepository {

    suspend fun getRate(
        pair: CurrencyPair
    ): RateResult
    suspend fun getRateTrend(
        pair: CurrencyPair,
        from: LocalDate,
        to: LocalDate
    ): RateTrendResult

}