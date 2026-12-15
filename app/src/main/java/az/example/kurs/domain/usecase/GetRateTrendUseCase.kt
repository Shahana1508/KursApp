package az.example.kurs.domain.usecase

import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.model.RateTrendResult
import az.example.kurs.domain.repository.RateRepository
import java.time.LocalDate

class GetRateTrendUseCase(private val rateRepository: RateRepository) {
    suspend operator fun invoke(pair: CurrencyPair, from: LocalDate, to: LocalDate):RateTrendResult{
       return rateRepository.getRateTrend(pair, from, to)
    }
}