package com.gpsx.urlshortener.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gpsx.urlshortener.presentation.shortener.ShortenerScreen
import com.gpsx.urlshortener.presentation.theme.UrlShortenerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrlShortenerTheme {
                ShortenerScreen()
            }
        }
    }
}
