package az.example.kurs.di
import az.example.kurs.BuildConfig
import az.example.kurs.data.remote.FrankfurterRemoteDataSource
import az.example.kurs.data.remote.MockFrankfurterRemoteDataSource
import az.example.kurs.data.remote.RetrofitFrankfurterRemoteDataSource
import az.example.kurs.data.remote.api.FrankfurterApi
import az.example.kurs.data.remote.api.FrankfurterApiFactory
import az.example.kurs.data.remote.interceptor.NetworkLogInterceptor
import az.example.kurs.data.repository.CurrencyRepositoryImpl
import az.example.kurs.data.repository.RateRepositoryImpl
import az.example.kurs.domain.repository.CurrencyRepository
import az.example.kurs.domain.repository.RateRepository
import az.example.kurs.domain.usecase.ConvertAmountUseCase
import az.example.kurs.domain.usecase.GetCurrenciesUseCase
import okhttp3.OkHttpClient
import android.annotation.SuppressLint
import az.example.kurs.domain.usecase.GetRateTrendUseCase
import az.example.kurs.domain.usecase.ParseAmountUseCase
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class AppContainer {
    fun OkHttpClient.Builder.addMockSslFactory() : OkHttpClient.Builder {
        return if (BuildConfig.DEBUG) {
            val trustAll = @SuppressLint("CustomX509TrustManager")
            object : X509TrustManager {
                @SuppressLint("TrustAllX509TrustManager")
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
                @SuppressLint("TrustAllX509TrustManager")
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            }
            val sslContext = SSLContext.getInstance("TLS").apply {
                init(null, arrayOf<TrustManager>(trustAll), SecureRandom())
            }
            sslSocketFactory(sslContext.socketFactory, trustAll)
        } else this
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(NetworkLogInterceptor())
            .addMockSslFactory()
            .hostnameVerifier { string, session -> true } // Don't verify
            .build()
    }

    val frankfurterApi: FrankfurterApi by lazy {
        FrankfurterApiFactory.create(okHttpClient)
    }

    private val frankfurterRemoteDataSource: FrankfurterRemoteDataSource by lazy {
        RetrofitFrankfurterRemoteDataSource(frankfurterApi)
    }

    private val currencyRepository: CurrencyRepository by lazy {
        CurrencyRepositoryImpl(frankfurterRemoteDataSource)
    }
    val rateRepository: RateRepository by lazy {
        RateRepositoryImpl(frankfurterRemoteDataSource)
    }
    val getCurrenciesUseCase: GetCurrenciesUseCase by lazy {
        GetCurrenciesUseCase(currencyRepository)
    }
    val convertAmountUseCase: ConvertAmountUseCase by lazy {
        ConvertAmountUseCase(rateRepository)
    }
    val getRateTrendUseCase: GetRateTrendUseCase by lazy {
        GetRateTrendUseCase(rateRepository)
    }
    val parseAmountUseCase: ParseAmountUseCase by lazy {
        ParseAmountUseCase()
    }
}