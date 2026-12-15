package az.example.kurs.ui.rate_history

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.model.RatePoint
import az.example.kurs.domain.model.RateTrendResult
import az.example.kurs.domain.usecase.GetRateTrendUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

class RateHistoryViewModel(private val getRateTrendUseCase: GetRateTrendUseCase): ViewModel() {
    private var currentPair: CurrencyPair? = null
    private val _state = MutableStateFlow(RateHistoryState())
    val state: StateFlow<RateHistoryState> = _state.asStateFlow()

    val to = LocalDate.now()
    val from = to.minusDays(30)

    fun onAction(action: RateHistoryAction){
        when(action){
            RateHistoryAction.RetryClicked -> retry()
        }
    }
    fun loadRateHistory(pair: CurrencyPair){
        currentPair = pair
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true, error = null
                )
            }
            val from = LocalDate.now().minusDays(30)
            val to = LocalDate.now()

            val result = getRateTrendUseCase(pair, from, to)
            when(result){
                is RateTrendResult.Failed -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.error.toString()
                        )
                    }
                }
                is RateTrendResult.Success -> {
                    val points = result.trend.points
                    _state.update {
                        it.copy(
                            isLoading = false,
                            rates = points,
                            error = null
                        )
                    }
                    calculateStatistics(points)
                }
            }
        }


    }
    fun retry() {
        currentPair?.let { pair ->
            loadRateHistory(pair)
        }
    }
    private fun calculateStatistics(points: List<RatePoint>) {
        Log.d("RateHistory", "calculateStatistics() called")

        Log.d("RateHistory", "Points received: ${points.size}")
        if (points.isEmpty()) return

        val sortedPoints = points.sortedBy { it.date }

        val firstRate = sortedPoints.first().rate
        val lastRate = sortedPoints.last().rate

        val minRate = sortedPoints.minOf { it.rate }
        val maxRate = sortedPoints.maxOf { it.rate }

        val percentageChange = if (firstRate.compareTo(BigDecimal.ZERO) != 0) {
            lastRate
                .subtract(firstRate)
                .divide(firstRate, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
        } else {
            BigDecimal.ZERO
        }
        Log.d("RateHistory", "Points: ${points.size}")
        Log.d("RateHistory", "Current: $lastRate")
        Log.d("RateHistory", "Min: $minRate")
        Log.d("RateHistory", "Max: $maxRate")

        _state.update {
            it.copy(
                currentRate = lastRate.toPlainString(),
                minRate = minRate.toPlainString(),
                maxRate = maxRate.toPlainString(),
                percentageChange = "${percentageChange.setScale(2, RoundingMode.HALF_UP)}%",
                lastUpdated = sortedPoints.last().date.toString()
            )
        }
    }

}

