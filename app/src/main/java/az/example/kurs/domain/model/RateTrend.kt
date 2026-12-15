package az.example.kurs.domain.model

data class RateTrend(
    val pair: CurrencyPair,
    val points: List<RatePoint>
)