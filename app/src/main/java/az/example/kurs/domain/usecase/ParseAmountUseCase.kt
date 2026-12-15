package az.example.kurs.domain.usecase

import java.math.BigDecimal


class ParseAmountUseCase {
    fun parse(text: String): AmountParseResult {
        val input = text.trim().take(20)
        val normalized = input.replace(',', '.')
        val amount = normalized.toBigDecimalOrNull()

        val errorMessage = when{

            input.isEmpty() -> null
            amount == null -> "Invalid entry"

            amount < BigDecimal.ZERO -> "Invalid entry"

            amount > BigDecimal("1000000000") -> "Amount is too large"
            else -> { null }
        }
        return AmountParseResult(value = input, amount = amount, errorMessage = errorMessage)
    }
}

data class AmountParseResult(
    val value: String,
    val amount: BigDecimal?,
    val errorMessage: String? = null
)