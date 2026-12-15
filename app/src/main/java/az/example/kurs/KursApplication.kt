package az.example.kurs

import android.app.Application
import az.example.kurs.di.AppContainer

class KursApplication : Application() {

    lateinit var appContainer: AppContainer
        private set // the key principle is only application class owns app container's lifecycle and any
                      // other class should not have this responsibility

    override fun onCreate() {
        super.onCreate()

        appContainer = AppContainer()
    }
}