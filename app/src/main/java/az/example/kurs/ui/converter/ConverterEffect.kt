package az.example.kurs.ui.converter

import az.example.kurs.domain.model.CurrencyPair

sealed interface ConverterEffect {
    data class OpenRateHistory(
        val pair: CurrencyPair
    ) : ConverterEffect
}