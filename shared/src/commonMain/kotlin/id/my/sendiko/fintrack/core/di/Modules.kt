package id.my.sendiko.fintrack.core.di

import id.my.sendiko.fintrack.analysis.data.AnalysisRepositoryImpl
import id.my.sendiko.fintrack.analysis.data.datasource.AnalysisDataSource
import id.my.sendiko.fintrack.analysis.data.datasource.AnalysisDataSourceImpl
import id.my.sendiko.fintrack.analysis.domain.AnalysisRepository
import id.my.sendiko.fintrack.analysis.presentation.AnalysisViewModel
import id.my.sendiko.fintrack.auth.changepassword.data.ChangePasswordRepositoryImpl
import id.my.sendiko.fintrack.auth.changepassword.domain.ChangePasswordRepository
import id.my.sendiko.fintrack.auth.changepassword.presentation.ChangePasswordViewModel
import id.my.sendiko.fintrack.auth.core.data.datasource.AuthRemoteDataSource
import id.my.sendiko.fintrack.auth.core.data.datasource.AuthRemoteDataSourceImpl
import id.my.sendiko.fintrack.auth.login.data.LoginRepositoryImpl
import id.my.sendiko.fintrack.auth.login.domain.LoginRepository
import id.my.sendiko.fintrack.auth.login.presentation.LoginViewModel
import id.my.sendiko.fintrack.auth.register.data.RegisterRepositoryImpl
import id.my.sendiko.fintrack.auth.register.domain.RegisterRepository
import id.my.sendiko.fintrack.auth.register.presentation.RegisterViewModel
import id.my.sendiko.fintrack.budget.core.data.BudgetRepositoryImpl
import id.my.sendiko.fintrack.budget.core.data.datasource.BudgetRemoteDataSource
import id.my.sendiko.fintrack.budget.core.data.datasource.BudgetRemoteDataSourceImpl
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.budget.detail.presentation.DetailBudgetViewModel
import id.my.sendiko.fintrack.budget.form.presentation.FormBudgetViewModel
import id.my.sendiko.fintrack.budget.list.presentation.ListBudgetViewModel
import id.my.sendiko.fintrack.category.core.data.CategoryRepositoryImpl
import id.my.sendiko.fintrack.category.core.data.datasource.CategoryDataSource
import id.my.sendiko.fintrack.category.core.data.datasource.CategoryDataSourceImpl
import id.my.sendiko.fintrack.category.core.domain.CategoryRepository
import id.my.sendiko.fintrack.category.form.presentation.FormCategoryViewModel
import id.my.sendiko.fintrack.category.list.presentation.ListCategoryViewModel
import id.my.sendiko.fintrack.core.database.FinTrackDatabase
import id.my.sendiko.fintrack.core.database.getRoomDatabase
import id.my.sendiko.fintrack.core.network.HttpClientFactory
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import id.my.sendiko.fintrack.core.notification.data.datasource.NotificationDataSource
import id.my.sendiko.fintrack.core.notification.data.datasource.NotificationDataSourceImpl
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.preferences.PreferencesRepositoryImpl
import id.my.sendiko.fintrack.core.sync.SyncManager
import id.my.sendiko.fintrack.dashboard.data.DashboardRepositoryImpl
import id.my.sendiko.fintrack.dashboard.domain.DashboardRepository
import id.my.sendiko.fintrack.dashboard.presentation.DashboardViewModel
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingViewModel
import id.my.sendiko.fintrack.profile.data.ProfileRepositoryImpl
import id.my.sendiko.fintrack.profile.data.datasource.ProfileDataSource
import id.my.sendiko.fintrack.profile.data.datasource.ProfileDataSourceImpl
import id.my.sendiko.fintrack.profile.domain.ProfileRepository
import id.my.sendiko.fintrack.profile.presentation.ProfileViewModel
import id.my.sendiko.fintrack.splash.data.SplashRepositoryImpl
import id.my.sendiko.fintrack.splash.domain.SplashRepository
import id.my.sendiko.fintrack.splash.presentation.SplashViewModel
import id.my.sendiko.fintrack.transaction.core.data.ReceiptParserImpl
import id.my.sendiko.fintrack.transaction.core.data.TransactionRepositoryImpl
import id.my.sendiko.fintrack.transaction.core.data.datasource.TransactionDataSource
import id.my.sendiko.fintrack.transaction.core.data.datasource.TransactionDataSourceImpl
import id.my.sendiko.fintrack.transaction.core.domain.ReceiptParser
import id.my.sendiko.fintrack.transaction.core.domain.TransactionRepository
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionViewModel
import id.my.sendiko.fintrack.transaction.list.presentation.ListTransactionViewModel
import id.my.sendiko.fintrack.wallet.core.data.WalletRepositoryImpl
import id.my.sendiko.fintrack.wallet.core.data.datasource.WalletDataSource
import id.my.sendiko.fintrack.wallet.core.data.datasource.WalletDataSourceImpl
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import id.my.sendiko.fintrack.wallet.form.presentation.FormWalletViewModel
import id.my.sendiko.fintrack.wallet.list.presentation.ListWalletViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformModule: Module

val sharedModule = module {
    single { getRoomDatabase(get()) }
    single { get<FinTrackDatabase>().walletDao() }
    single { get<FinTrackDatabase>().categoryDao() }
    single { get<FinTrackDatabase>().transactionDao() }
    single { get<FinTrackDatabase>().budgetDao() }
    single { get<FinTrackDatabase>().pendingSyncDao() }
    single { HttpClientFactory.create(get(), get()) }
    single<ReceiptParser> { ReceiptParserImpl() }
    singleOf(::PreferencesRepositoryImpl).bind<PreferenceRepository>()
    singleOf(::PushNotificationManager)
    singleOf(::NotificationDataSourceImpl).bind<NotificationDataSource>()
    singleOf(::SyncManager)
    singleOf(::SplashRepositoryImpl).bind<SplashRepository>()
    singleOf(::AuthRemoteDataSourceImpl).bind<AuthRemoteDataSource>()
    singleOf(::RegisterRepositoryImpl).bind<RegisterRepository>()
    singleOf(::LoginRepositoryImpl).bind<LoginRepository>()
    singleOf(::ChangePasswordRepositoryImpl).bind<ChangePasswordRepository>()
    singleOf(::DashboardRepositoryImpl).bind<DashboardRepository>()
    singleOf(::ProfileDataSourceImpl).bind<ProfileDataSource>()
    singleOf(::ProfileRepositoryImpl).bind<ProfileRepository>()
    singleOf(::WalletDataSourceImpl).bind<WalletDataSource>()
    singleOf(::WalletRepositoryImpl).bind<WalletRepository>()
    singleOf(::CategoryDataSourceImpl).bind<CategoryDataSource>()
    singleOf(::CategoryRepositoryImpl).bind<CategoryRepository>()
    singleOf(::TransactionDataSourceImpl).bind<TransactionDataSource>()
    singleOf(::TransactionRepositoryImpl).bind<TransactionRepository>()
    singleOf(::BudgetRemoteDataSourceImpl).bind<BudgetRemoteDataSource>()
    singleOf(::BudgetRepositoryImpl).bind<BudgetRepository>()
    singleOf(::AnalysisDataSourceImpl).bind<AnalysisDataSource>()
    singleOf(::AnalysisRepositoryImpl).bind<AnalysisRepository>()

    factory { FormTransactionViewModel(get(), get(), get(), get(), get()) }
    factory { SplashViewModel(get()) }
    factory { RegisterViewModel(get(), get(), get(), get()) }
    factory { LoginViewModel(get(), get(), get()) }
    factory { OnboardingViewModel(get(), get(), get(), get()) }
    factory { ChangePasswordViewModel(get()) }
    factory { DashboardViewModel(get()) }
    factory { ProfileViewModel(get(), get(), get()) }
    factory { ListCategoryViewModel(get()) }
    factory { FormCategoryViewModel(get()) }
    factory { FormWalletViewModel(get()) }
    factory { ListWalletViewModel(get(), get()) }
    factory { ListTransactionViewModel(get(), get()) }
    factory { FormBudgetViewModel(get(), get()) }
    factory { ListBudgetViewModel(get()) }
    factory { DetailBudgetViewModel(get()) }
    factory { AnalysisViewModel(get()) }
}