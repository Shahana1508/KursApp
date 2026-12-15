package az.example.kurs.domain.model

import kotlinx.serialization.Serializable

data class CurrencyPair(
    val base: Currency,
    val quote: Currency
)