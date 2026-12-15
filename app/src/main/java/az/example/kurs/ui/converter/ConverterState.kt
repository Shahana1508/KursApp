package az.example.kurs.ui.converter

import az.example.kurs.domain.model.Currency
import az.example.kurs.domain.model.RatesError
import java.math.BigDecimal

data class ConverterState(
    val currencies: List<Currency> = emptyList(),

    val fromCurrency: Currency? = null,
    val toCurrency: Currency? = null,
    val amount: BigDecimal? = null,
    val amountText: String = "",
    val convertedAmount: String = "",
    val isLoadingCurrencies: Boolean = false,
    val isConverting: Boolean = false,
    val amountError: String?=null,
    val error: RatesError? = null
){
    val canConvert: Boolean
        get() = amount != null &&
                amountError == null &&
                fromCurrency != null &&
                toCurrency != null &&
                !isConverting
}

enum class AmountError{
    INVALID,
    TOO_LARGE
}