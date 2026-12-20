package id.my.sendiko.fintrack.core.di

import androidx.room.RoomDatabase
import id.my.sendiko.fintrack.core.auth.IosSocialAuthService
import id.my.sendiko.fintrack.core.auth.SocialAuthService
import id.my.sendiko.fintrack.core.database.FinTrackDatabase
import id.my.sendiko.fintrack.core.database.getDatabaseBuilder
import id.my.sendiko.fintrack.core.media.IosProfilePhotoPicker
import id.my.sendiko.fintrack.core.media.ProfilePhotoPicker
import id.my.sendiko.fintrack.core.notification.IosNotificationPermissionController
import id.my.sendiko.fintrack.core.notification.IosPushNotificationService
import id.my.sendiko.fintrack.core.notification.NotificationPermissionController
import id.my.sendiko.fintrack.core.notification.PushNotificationService
import id.my.sendiko.fintrack.core.preferences.createDataStore
import id.my.sendiko.fintrack.transaction.core.domain.OcrEngine
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single { createDataStore() }
        single<RoomDatabase.Builder<FinTrackDatabase>> { getDatabaseBuilder() }
        single { OcrEngine() }
        single<HttpClientEngine> { Darwin.create() }
        single<PushNotificationService> { IosPushNotificationService() }
        single<NotificationPermissionController> { IosNotificationPermissionController() }
        single<ProfilePhotoPicker> { IosProfilePhotoPicker() }
        single<SocialAuthService> { IosSocialAuthService() }
    }