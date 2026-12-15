package az.example.kurs.domain.usecase

import az.example.kurs.domain.model.CurrenciesResult
import az.example.kurs.domain.repository.CurrencyRepository

class GetCurrenciesUseCase(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(): CurrenciesResult {
        return repository.getCurrencies()
    }
}