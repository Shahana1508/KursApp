package az.example.kurs.data.repository

import az.example.kurs.data.model.ApiResult
import az.example.kurs.data.remote.FrankfurterRemoteDataSource
import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.model.ExchangeRate
import az.example.kurs.domain.model.RatePoint
import az.example.kurs.domain.model.RateResult
import az.example.kurs.domain.model.RateTrend
import az.example.kurs.domain.model.RateTrendResult
import az.example.kurs.domain.model.RatesError
import az.example.kurs.domain.repository.RateRepository
import az.example.shlogging.Logger
import java.math.BigDecimal
import java.time.LocalDate

class RateRepositoryImpl(
    private val remoteDataSource: FrankfurterRemoteDataSource
) : RateRepository {

    override suspend fun getRate(
        pair: CurrencyPair
    ): RateResult {
        Logger.debug("Slm")
        return when (
            val result = remoteDataSource.getRate(
                base = pair.base.code,
                quote = pair.quote.code
            )
        ) {

            is ApiResult.Ok -> {
                val rate = result.value.rate

                if (rate == null) {
                    RateResult.Failed(RatesError.Unknown)
                } else {
                    RateResult.Success(
                        ExchangeRate(
                            pair = pair,
                            rate = BigDecimal(rate)
                        )
                    )
                }
            }

            is ApiResult.Failed -> {
                RateResult.Failed(result.reason)
            }
        }
    }

    override suspend fun getRateTrend(
        pair: CurrencyPair,
        from: LocalDate,
        to: LocalDate
    ): RateTrendResult {

        return when (
            val result = remoteDataSource.getRates(
                base = pair.base.code,
                quote = pair.quote.code,
                from = from.toString(),
                to = to.toString()
            )
        ) {

            is ApiResult.Ok -> {
                val points = result.value.mapNotNull { dto ->

                    val date = dto.date?.let {
                        runCatching { LocalDate.parse(it) }.getOrNull()
                    }

                    val rate = dto.rate?.let {
                        BigDecimal.valueOf(it)
                    }

                    if (date != null && rate != null) {
                        RatePoint(
                            date = date,
                            rate = rate
                        )
                    } else {
                        null
                    }
                }.sortedBy { it.date }

                RateTrendResult.Success(
                    RateTrend(
                        pair = pair,
                        points = points
                    )
                )
            }

            is ApiResult.Failed -> {
                RateTrendResult.Failed(result.reason)
            }
        }
    }
}