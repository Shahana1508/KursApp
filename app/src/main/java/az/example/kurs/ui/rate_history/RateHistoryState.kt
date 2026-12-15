package az.example.kurs.ui.rate_history

import az.example.kurs.domain.model.RatePoint

data class RateHistoryState(
    val currentRate: String = "—",
    val minRate: String = "—",
    val maxRate: String = "—",
    val percentageChange: String = "—",
    val lastUpdated: String = "",
    val rates: List<RatePoint> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)