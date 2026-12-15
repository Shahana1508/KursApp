package az.example.kurs.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RateDto(
    @SerialName("base")
    val base: String? = null,
    @SerialName("date")
    val date: String? = null,
    @SerialName("quote")
    val quote: String? = null,
    @SerialName("rate")
    val rate: Double? = null
)