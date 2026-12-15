package az.example.kurs.domain.model

import java.math.BigDecimal

sealed interface ConversionResult {
    data class Success(
        val amount: BigDecimal?
    ) : ConversionResult

    data class Failed(
        val error: RatesError
    ) : ConversionResult
}