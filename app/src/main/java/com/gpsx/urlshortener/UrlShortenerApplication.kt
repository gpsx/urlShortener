package com.gpsx.urlshortener

import android.app.Application
import com.gpsx.urlshortener.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class UrlShortenerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@UrlShortenerApplication)
            modules(appModules)
        }
    }
}

