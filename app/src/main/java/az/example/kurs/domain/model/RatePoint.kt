package az.example.kurs.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class RatePoint(
    val date: LocalDate,
    val rate: BigDecimal
)