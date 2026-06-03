package com.gpsx.urlshortener.di

import android.util.Log
import android.content.Context
import com.gpsx.urlshortener.BuildConfig
import com.gpsx.urlshortener.data.api.UrlShortenerApi
import com.gpsx.urlshortener.data.repository.UrlRepositoryImpl
import com.gpsx.urlshortener.domain.repository.UrlRepository
import com.gpsx.urlshortener.domain.usecase.ClearHistoryUseCase
import com.gpsx.urlshortener.domain.usecase.DeleteUrlUseCase
import com.gpsx.urlshortener.domain.usecase.GetHistoryUseCase
import com.gpsx.urlshortener.domain.usecase.ShortenUrlUseCase
import com.gpsx.urlshortener.presentation.shortener.ShortenerViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val networkModule = module {
    single {
        HttpClient(Android) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        explicitNulls = false
                    },
                )
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d(KTOR_LOG_TAG, message)
                    }
                }
                level = if (BuildConfig.DEBUG) LogLevel.HEADERS else LogLevel.NONE
            }
            install(HttpTimeout) {
                requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
                connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
                socketTimeoutMillis = SOCKET_TIMEOUT_MILLIS
            }
            defaultRequest {
                url(BuildConfig.API_BASE_URL)
                headers[HttpHeaders.ContentType] = ContentType.Application.Json.toString()
                headers[HttpHeaders.Accept] = ContentType.Application.Json.toString()
            }
        }
    }

    single { UrlShortenerApi(get()) }
}

val dataModule = module {
    single {
        androidContext().getSharedPreferences(
            SHARED_PREFERENCES_NAME,
            Context.MODE_PRIVATE,
        )
    }
    single<UrlRepository> { UrlRepositoryImpl(api = get(), sharedPreferences = get()) }
}

val domainModule = module {
    factory { ShortenUrlUseCase(repository = get()) }
    factory { GetHistoryUseCase(repository = get()) }
    factory { DeleteUrlUseCase(repository = get()) }
    factory { ClearHistoryUseCase(repository = get()) }
}

val presentationModule = module {
    viewModelOf(::ShortenerViewModel)
}

val appModules = listOf(
    networkModule,
    dataModule,
    domainModule,
    presentationModule,
)

private const val SHARED_PREFERENCES_NAME = "url_shortener_prefs"
private const val REQUEST_TIMEOUT_MILLIS = 15_000L
private const val CONNECT_TIMEOUT_MILLIS = 10_000L
private const val SOCKET_TIMEOUT_MILLIS = 15_000L
private const val KTOR_LOG_TAG = "UrlShortenerHttp"




