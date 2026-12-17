package com.example.aplikasirestoran

import android.os.Bundle
import com.example.aplikasirestoran.screen.AppUtama
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.aplikasirestoran.network.ApiClient
import com.example.aplikasirestoran.screen.LoginScreen
import com.example.aplikasirestoran.screen.MenuScreen
import com.example.aplikasirestoran.ui.theme.AplikasiRestoranTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AplikasiRestoranTheme {
                var sudahMasuk by remember { mutableStateOf(false) }
                Surface(Modifier.fillMaxSize().systemBarsPadding()) {
                    if (!sudahMasuk) {
                        LoginScreen { u, p ->
                            ApiClient.username = u
                            ApiClient.password = p
                            sudahMasuk = true
                        }
                    } else {
                        AppUtama()
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AplikasiRestoranTheme {
        Greeting("Android")
    }
}