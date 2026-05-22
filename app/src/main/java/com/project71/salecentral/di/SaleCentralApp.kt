package com.project71.salecentral.di

import android.app.Application
import android.util.Log
import com.project71.salecentral.BuildConfig
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class SaleCentralApp : Application() {

    override fun onCreate() {
        super.onCreate()
        plantLogging()
        startKoin {
            androidContext(this@SaleCentralApp)
            modules(dataModule, domainModule, presentationModule)
        }
    }

    private fun plantLogging() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(ReleaseTree())
        }
    }
}

private class ReleaseTree : Timber.Tree() {
    override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Log.WARN

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // para um caso de implementar o crashlytics em uma aplicação real, aqui estaria onde mandaria pra la, mas como é um teste deixei sem
    }
}