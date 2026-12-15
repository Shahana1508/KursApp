package az.example.kurs.data.model

import az.example.kurs.domain.model.RatesError

sealed interface ApiResult<out T> {
    data class Ok<T>(
        val value: T
    ) : ApiResult<T>

    data class Failed(
        val reason: RatesError
    ) : ApiResult<Nothing>
}