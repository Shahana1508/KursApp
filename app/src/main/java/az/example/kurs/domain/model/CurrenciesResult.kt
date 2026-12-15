package az.example.kurs.domain.model

sealed interface CurrenciesResult {

    data class Success(
        val currencies: List<Currency>
    ) : CurrenciesResult

    data class Failed(
        val error: RatesError
    ) : CurrenciesResult
}