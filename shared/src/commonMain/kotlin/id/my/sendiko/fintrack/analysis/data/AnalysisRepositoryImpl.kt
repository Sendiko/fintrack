package id.my.sendiko.fintrack.analysis.data

import androidx.compose.ui.graphics.Color
import id.my.sendiko.fintrack.analysis.data.datasource.AnalysisDataSource
import id.my.sendiko.fintrack.analysis.domain.AnalysisCalculator
import id.my.sendiko.fintrack.analysis.domain.AnalysisRepository
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisBundle
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.core.database.dao.CategoryDao
import id.my.sendiko.fintrack.core.database.dao.TransactionDao
import id.my.sendiko.fintrack.core.database.dao.WalletDao
import id.my.sendiko.fintrack.core.database.mapper.toDomain
import id.my.sendiko.fintrack.core.database.mapper.toDomainWithCategoryAndWallet
import id.my.sendiko.fintrack.core.database.mapper.toEntity
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.transaction.core.data.datasource.TransactionDataSource
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.data.datasource.WalletDataSource
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class AnalysisRepositoryImpl(
    private val analysisDataSource: AnalysisDataSource,
    private val transactionDataSource: TransactionDataSource,
    private val walletDataSource: WalletDataSource,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val walletDao: WalletDao,
) : AnalysisRepository {

    override suspend fun fetchAnalysis(
        rangeType: AnalysisRangeType,
        customStart: LocalDate?,
        customEnd: LocalDate?,
    ): AnalysisBundle = supervisorScope {
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        val resolvedRange = AnalysisCalculator.resolveDateRange(
            rangeType = rangeType,
            today = today,
            customStart = customStart,
            customEnd = customEnd,
        )
        val startParam = resolvedRange.startDate.toString()
        val endParam = resolvedRange.endDate.toString()

        val spendingDeferred = async {
            analysisDataSource.getSpendingAnalysis(
                range = resolvedRange.type.raw,
                startDate = startParam.takeIf { resolvedRange.type == AnalysisRangeType.CUSTOM },
                endDate = endParam.takeIf { resolvedRange.type == AnalysisRangeType.CUSTOM },
            )
        }
        val transactionsDeferred = async {
            transactionDataSource.getTransactions(
                startDate = startParam,
                endDate = endParam,
            )
        }
        val walletsDeferred = async {
            walletDataSource.getWallets()
        }

        val spendingResult = spendingDeferred.await()
        val transactionsResult = transactionsDeferred.await()
        val walletsResult = walletsDeferred.await()

        val (wallets, walletsFromCache) = when (walletsResult) {
            is Result.Success -> {
                val entities = walletsResult.data.wallets.map { it.toEntity() }
                if (entities.isNotEmpty()) {
                    walletDao.upsertWallets(entities)
                }
                walletsResult.data.wallets.map { it.toDomain() } to false
            }

            is Result.Error -> {
                walletDao.getWallets().map { it.toDomain() } to true
            }
        }

        val transactionsError: DataError.Remote?
        val transactionsFromCache: Boolean
        val transactions: List<TransactionWithCategoryAndWallet> = when (transactionsResult) {
            is Result.Success -> {
                val dtos = transactionsResult.data.transactions
                if (dtos.isNotEmpty()) {
                    // Upsert instead of replaceSynced so older cached months stay intact for offline fallback.
                    categoryDao.upsertCategories(dtos.map { it.category.toEntity() }.distinctBy { it.id })
                    transactionDao.upsertTransactions(dtos.map { it.toEntity() })
                }
                transactionsError = null
                transactionsFromCache = false
                dtos.map { it.toDomainWithCategoryAndWallet() }
            }

            is Result.Error -> {
                transactionsError = transactionsResult.error
                transactionsFromCache = true
                loadCachedTransactions(resolvedRange)
            }
        }

        val spendingError: DataError.Remote?
        val spendingFromCache: Boolean
        val spending = when (spendingResult) {
            is Result.Success -> {
                spendingError = null
                spendingFromCache = false
                spendingResult.data.data.toDomain()
            }

            is Result.Error -> {
                spendingError = spendingResult.error
                spendingFromCache = true
                val cachedTransactions = transactionDao.getTransactions().map { it.toDomain() }
                val cachedCategories = categoryDao.getCategories().map { it.toDomain() }
                if (cachedTransactions.isNotEmpty() || cachedCategories.isNotEmpty()) {
                    AnalysisCalculator.computeLocalSpendingAnalysis(
                        range = resolvedRange,
                        transactions = cachedTransactions,
                        categories = cachedCategories,
                        today = today,
                    )
                } else {
                    null
                }
            }
        }

        AnalysisBundle(
            resolvedRange = spending?.range ?: resolvedRange,
            spending = spending,
            spendingError = spendingError,
            spendingFromCache = spendingFromCache,
            transactions = transactions,
            transactionsError = transactionsError,
            transactionsFromCache = transactionsFromCache,
            wallets = wallets,
            walletsFromCache = walletsFromCache,
        )
    }

    private suspend fun loadCachedTransactions(
        range: AnalysisDateRange,
    ): List<TransactionWithCategoryAndWallet> {
        val categories = categoryDao.getCategories().associate { it.id to it.toDomain() }
        val wallets = walletDao.getWallets().associate { it.id to it.toDomain() }
        val fallbackCategory = Category(
            id = "",
            name = "Uncategorized",
            icon = "category",
            color = Color(0xFF94A3B8),
        )
        val fallbackWallet = Wallet(
            id = "",
            name = "Wallet",
            purpose = "",
            type = "card",
            amount = 0.0,
            number = "",
        )

        return transactionDao.getTransactions()
            .map { entity ->
                entity.toDomainWithCategoryAndWallet(
                    category = categories[entity.categoryId] ?: fallbackCategory,
                    wallet = wallets[entity.walletId] ?: fallbackWallet,
                )
            }
            .filter { tx ->
                val date = tx.createdAt.date
                date >= range.startDate && date <= range.endDate
            }
    }
}
