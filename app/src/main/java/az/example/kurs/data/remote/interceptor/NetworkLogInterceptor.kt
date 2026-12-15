package az.example.kurs.data.remote.interceptor
import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class NetworkLogInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()

        Log.d(
            "Network",
            "Request: ${request.method} ${request.url}"
        )

        return try {
            val response = chain.proceed(request)

            val duration = (System.nanoTime() - startTime) / 1_000_000

            Log.d(
                "Network",
                "Response: ${response.code} | ${duration}ms"
            )

            response
        } catch (exception: IOException) {
            Log.e(
                "Network",
                "Request failed: ${request.url}",
                exception
            )
            throw exception
        }
    }
}