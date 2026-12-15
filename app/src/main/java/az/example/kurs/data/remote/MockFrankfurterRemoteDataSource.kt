package az.example.kurs.data.remote

import az.example.kurs.data.model.ApiResult
import az.example.kurs.data.model.CurrencyDto
import az.example.kurs.data.model.RateDto
import java.math.BigDecimal

class MockFrankfurterRemoteDataSource : FrankfurterRemoteDataSource {
    override suspend fun getCurrencies(): ApiResult<List<CurrencyDto>> {
        return ApiResult.Ok(
            value = listOf(
                CurrencyDto(
                    isoCode = "USD",
                    isoNumeric = "840",
                    name = "United States Dollar",
                    symbol = "$",
                    type = "currency"
                ),
                CurrencyDto(
                    isoCode = "EUR",
                    isoNumeric = "978",
                    name = "Euro",
                    symbol = "€",
                    type = "currency"
                ),
                CurrencyDto(
                    isoCode = "GBP",
                    isoNumeric = "826",
                    name = "British Pound",
                    symbol = "£",
                    type = "currency"
                ),
                CurrencyDto(
                    isoCode = "AZN",
                    isoNumeric = "944",
                    name = "Azerbaijani Manat",
                    symbol = "₼",
                    type = "currency"
                ),
                CurrencyDto(
                    isoCode = "TRY",
                    isoNumeric = "949",
                    name = "Turkish Lira",
                    symbol = "₺",
                    type = "currency"
                ),
                CurrencyDto(
                    isoCode = "JPY",
                    isoNumeric = "392",
                    name = "Japanese Yen",
                    symbol = "¥",
                    type = "currency"
                )
            )
        )
    }

    override suspend fun getRate(
        base: String,
        quote: String
    ): ApiResult<RateDto> {
        var rate: String?=null
        when (base to quote) {
            "USD" to "EUR" -> rate = "0.92"
            "EUR" to "USD" -> rate = "1.09"

            "USD" to "GBP" -> rate = "0.79"
            "GBP" to "USD" -> rate = "1.27"

            "USD" to "AZN" -> rate = "1.70"
            "AZN" to "USD" -> rate = "0.59"

            "USD" to "TRY" -> rate = "42.50"
            "TRY" to "USD" -> rate = "0.024"

            "USD" to "JPY" -> rate = "150.00"
            "JPY" to "USD" -> rate = "0.0067"

            "EUR" to "GBP" -> rate = "0.86"
            "GBP" to "EUR" -> rate = "1.16"

            "EUR" to "AZN" -> rate = "1.85"
            "AZN" to "EUR" -> rate = "0.54"

            "EUR" to "TRY" -> rate = "46.00"
            "TRY" to "EUR" -> rate = "0.0217"

            "EUR" to "JPY" -> rate = "163.00"
            "JPY" to "EUR" -> rate = "0.0061"

            "GBP" to "AZN" -> rate = "2.15"
            "AZN" to "GBP" -> rate = "0.47"

            "GBP" to "TRY" -> rate = "53.75"
            "TRY" to "GBP" -> rate = "0.0186"

            "GBP" to "JPY" -> rate = "190.00"
            "JPY" to "GBP" -> rate = "0.0053"

            "AZN" to "TRY" -> rate = "25.00"
            "TRY" to "AZN" -> rate = "0.04"

            "AZN" to "JPY" -> rate = "88.24"
            "JPY" to "AZN" -> rate = "0.0113"

            "TRY" to "JPY" -> rate = "3.53"
            "JPY" to "TRY" -> rate = "0.283"

            else -> rate = null
        }
        return ApiResult.Ok(RateDto(base=base,quote=quote,rate=rate!!.toDouble(),date = "2026-12-04"))
    }

    override suspend fun getRates(
        base: String,
        quote: String,
        from: String,
        to: String
    ): ApiResult<List<RateDto>> {
        TODO("Not yet implemented")
    }
}