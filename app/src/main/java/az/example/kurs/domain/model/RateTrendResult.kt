package az.example.kurs.domain.model

sealed interface RateTrendResult {

    data class Success(
        val trend: RateTrend
    ) : RateTrendResult

    data class Failed(
        val error: RatesError
    ) : RateTrendResult
}