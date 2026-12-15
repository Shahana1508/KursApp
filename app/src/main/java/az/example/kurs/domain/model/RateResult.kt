package az.example.kurs.domain.model

sealed interface RateResult {

    data class Success(
        val rate: ExchangeRate
    ) : RateResult

    data class Failed(
        val error: RatesError
    ) : RateResult
}