package id.my.sendiko.fintrack.core.di

import androidx.room.RoomDatabase
import id.my.sendiko.fintrack.core.auth.AndroidSocialAuthService
import id.my.sendiko.fintrack.core.auth.SocialAuthService
import id.my.sendiko.fintrack.core.database.FinTrackDatabase
import id.my.sendiko.fintrack.core.database.getDatabaseBuilder
import id.my.sendiko.fintrack.core.media.AndroidProfilePhotoPicker
import id.my.sendiko.fintrack.core.media.ProfilePhotoPicker
import id.my.sendiko.fintrack.core.notification.AndroidNotificationPermissionController
import id.my.sendiko.fintrack.core.notification.AndroidPushNotificationService
import id.my.sendiko.fintrack.core.notification.NotificationPermissionController
import id.my.sendiko.fintrack.core.notification.PushNotificationService
import id.my.sendiko.fintrack.core.preferences.createDataStore
import id.my.sendiko.fintrack.transaction.core.domain.OcrEngine
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single { createDataStore(androidContext()) }
        single<RoomDatabase.Builder<FinTrackDatabase>> { getDatabaseBuilder(androidContext()) }
        single { OcrEngine() }
        single<HttpClientEngine> { OkHttp.create() }
        single<PushNotificationService> { AndroidPushNotificationService() }
        single<NotificationPermissionController> { AndroidNotificationPermissionController(androidContext()) }
        single<ProfilePhotoPicker> { AndroidProfilePhotoPicker(androidContext()) }
        single<SocialAuthService> { AndroidSocialAuthService(androidContext()) }
    }