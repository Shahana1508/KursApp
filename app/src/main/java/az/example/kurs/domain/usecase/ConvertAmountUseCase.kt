package az.example.kurs.domain.usecase

import az.example.kurs.domain.model.ConversionResult
import az.example.kurs.domain.model.Currency
import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.model.RateResult
import az.example.kurs.domain.model.RatesError
import az.example.kurs.domain.repository.RateRepository
import java.math.BigDecimal
import java.math.RoundingMode

class ConvertAmountUseCase(private val rateRepository: RateRepository){
    class Params(
        val amount: BigDecimal?,
        val base: Currency?,
        val quote: Currency?
    )
    suspend operator fun invoke(params: Params): ConversionResult{
        // Validate
        if (params.base == null || params.quote == null) return ConversionResult.Failed(RatesError.Unknown)
        if (params.base.code == params.quote.code) return ConversionResult.Success(params.amount)

        // Request
        val result = rateRepository.getRate(pair = CurrencyPair(params.base, params.quote))

        when(result){
            is RateResult.Failed -> {
                return ConversionResult.Failed(result.error)
            }
            is RateResult.Success -> {
                val convertedAmount = params.amount
                    ?.multiply(result.rate.rate)
                    ?.setScale(2, RoundingMode.HALF_EVEN)

                return ConversionResult.Success(convertedAmount)
            }
        }
    }
}
