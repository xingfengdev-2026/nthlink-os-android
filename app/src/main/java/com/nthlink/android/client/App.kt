package com.nthlink.android.client

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.nthlink.android.client.di.appModule
import com.nthlink.android.client.server.ConfigHttpServer
import com.nthlink.android.client.storage.sql.AppDatabase
import com.nthlink.android.core.Root
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class App : Application() {

    companion object {
        const val TAG = "nthlink_app"
    }

    lateinit var db: AppDatabase
        private set

    private var httpServer: ConfigHttpServer? = null

    override fun onCreate() {
        super.onCreate()

        db = AppDatabase.getInstance(this)

        // disable night mod
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        // Initialize the Go Root SDK
        try {
            Root.initialize()
            Log.i(TAG, "Root SDK initialized")
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to initialize Root SDK", e)
        }

        // Start the embedded HTTP server on port 8080
        try {
            httpServer = ConfigHttpServer(8080)
            httpServer?.start()
            Log.i(TAG, "HTTP server started on port 8080")
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to start HTTP server", e)
        }

        // koin
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(appModule)
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        httpServer?.stop()
    }
}
