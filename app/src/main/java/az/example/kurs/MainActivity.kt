package az.example.kurs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import az.example.kurs.di.AppContainer
import az.example.kurs.ui.converter.ConverterScreen
import az.example.kurs.ui.converter.ConverterViewModel
import az.example.kurs.ui.navigation.KursNavHost
import az.example.kurs.ui.theme.KursTheme

class MainActivity : ComponentActivity() {
    private val appContainer: AppContainer
        get() = (application as KursApplication).appContainer
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KursNavHost(appContainer = appContainer)
        }
    }
}

