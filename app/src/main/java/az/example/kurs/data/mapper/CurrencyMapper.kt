package az.example.kurs.data.mapper

import az.example.kurs.data.model.CurrencyDto
import az.example.kurs.domain.model.Currency

fun CurrencyDto.toDomain(): Currency {
    return Currency(
        code = requireNotNull(isoCode),
        name = requireNotNull(name),
        symbol = symbol
    )
}