package az.example.kurs.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Converter

@Serializable
data class CurrencyPicker(
    val side: CurrencySide
)

@Serializable
data class RateHistory(
    val fromCode: String,
    val fromSymbol: String,
    val fromName: String,
    val toName: String,
    val toSymbol: String,
    val toCode: String
)

@Serializable
enum class CurrencySide {
    FROM,
    TO
}