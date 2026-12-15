package az.example.kurs.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CurrencyDto(
    @SerialName("end_date")
    val endDate: String? = null,
    @SerialName("iso_code")
    val isoCode: String? = null,
    @SerialName("iso_numeric")
    val isoNumeric: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("start_date")
    val startDate: String? = null,
    @SerialName("symbol")
    val symbol: String? = null,
    @SerialName("type")
    val type: String? = null
)