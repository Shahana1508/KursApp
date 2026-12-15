package az.example.kurs.domain.model

sealed interface RatesError {

    data object Network : RatesError

    data class Http(
        val code: Int
    ) : RatesError

    data object Serialization : RatesError

    data object Unknown : RatesError
}