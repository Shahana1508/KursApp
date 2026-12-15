package az.example.kurs.domain.model

import java.math.BigDecimal

data class ExchangeRate(
    val pair: CurrencyPair,
    val rate: BigDecimal
)