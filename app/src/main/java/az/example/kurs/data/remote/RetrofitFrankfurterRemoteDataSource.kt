package az.example.kurs.data.remote


import az.example.kurs.data.remote.api.FrankfurterApi

class RetrofitFrankfurterRemoteDataSource(private val api: FrankfurterApi) : FrankfurterRemoteDataSource {
    override suspend fun getCurrencies() = safeApiCall { api.getCurrencies() }

    override suspend fun getRate(
        base: String,
        quote: String
    ) = safeApiCall { api.getRate(base,quote) }

    override suspend fun getRates(
        base: String,
        quote: String,
        from: String,
        to: String
    ) = safeApiCall { api.getRates(base, quote, from, to) }

}