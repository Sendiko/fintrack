package id.my.sendiko.fintrack

import android.app.Application
import id.my.sendiko.fintrack.core.di.initKoin
import org.koin.android.ext.koin.androidContext

class FinTrackApp : Application() {

    override fun onCreate() {
        super.onCreate()
        try {
            com.google.android.gms.security.ProviderInstaller.installIfNeeded(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        initKoin {
            androidContext(this@FinTrackApp)
        }
    }

}