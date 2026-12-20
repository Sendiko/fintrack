package id.my.sendiko.fintrack.core.database.mapper

import id.my.sendiko.fintrack.budget.core.data.dto.BudgetsDto
import id.my.sendiko.fintrack.budget.core.data.dto.SummaryItem
import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.category.core.data.dto.CategoryDto
import id.my.sendiko.fintrack.category.core.data.dto.CategoryDtoWithTransactions
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.database.entity.BudgetEntity
import id.my.sendiko.fintrack.core.database.entity.CategoryEntity
import id.my.sendiko.fintrack.core.database.entity.TodaySummaryEntity
import id.my.sendiko.fintrack.core.database.entity.TransactionEntity
import id.my.sendiko.fintrack.core.database.entity.WalletEntity
import id.my.sendiko.fintrack.core.presentation.convertStringToDateTime
import id.my.sendiko.fintrack.core.presentation.toComposeColor
import id.my.sendiko.fintrack.core.presentation.toHexString
import id.my.sendiko.fintrack.transaction.core.data.dto.TransactionsDto
import id.my.sendiko.fintrack.transaction.core.data.dto.TransactionsDtoWithWallet
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.data.dto.WalletDto
import id.my.sendiko.fintrack.wallet.core.data.dto.WalletDtoWithTransaction
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

fun WalletEntity.toDomain(): Wallet = Wallet(
    id = id,
    name = name,
    purpose = purpose,
    type = type,
    amount = amount,
    number = number,
)

fun Wallet.toEntity(): WalletEntity = WalletEntity(
    id = id,
    name = name,
    purpose = purpose,
    type = type,
    amount = amount,
    number = number,
)

fun WalletDto.toEntity(): WalletEntity = WalletEntity(
    id = id,
    name = name,
    purpose = purpose,
    type = type,
    amount = balance.toDouble(),
    number = "",
)

fun WalletDtoWithTransaction.toEntity(): WalletEntity = WalletEntity(
    id = id,
    name = name,
    purpose = purpose,
    type = type,
    amount = balance.toDouble(),
    number = walletNumber ?: "",
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    icon = icon,
    color = colorHex.toComposeColor(),
    description = description,
    budget = budget,
)

fun CategoryEntity.toDomainWithTransactions(
    transactions: List<Transaction>,
): CategoryWithTransactions = CategoryWithTransactions(
    id = id,
    name = name,
    icon = icon,
    color = colorHex.toComposeColor(),
    transactions = transactions,
    description = description,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    icon = icon,
    colorHex = color.toHexString(),
    description = description,
    budget = budget,
)

fun CategoryDto.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    icon = icon,
    colorHex = color,
    description = description.orEmpty(),
    budget = budget,
)

fun CategoryDtoWithTransactions.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    icon = icon,
    colorHex = color,
    description = description.orEmpty(),
    budget = budget,
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    merchant = merchant,
    description = description,
    amount = amount,
    type = runCatching { TransactionType.valueOf(type.uppercase()) }
        .getOrDefault(TransactionType.EXPENSE),
    categoryId = categoryId,
    userId = userId,
    walletId = walletId,
    createdAt = convertStringToDateTime(createdAt),
    isTransfer = isTransfer,
    transferId = transferId,
)

fun TransactionEntity.toDomainWithCategoryAndWallet(
    category: Category,
    wallet: Wallet,
): TransactionWithCategoryAndWallet = TransactionWithCategoryAndWallet(
    id = id,
    merchant = merchant,
    description = description,
    amount = amount,
    type = runCatching { TransactionType.valueOf(type.uppercase()) }
        .getOrDefault(TransactionType.EXPENSE),
    categoryId = categoryId,
    userId = userId,
    walletId = walletId,
    createdAt = convertStringToDateTime(createdAt),
    category = category,
    wallet = wallet,
    isTransfer = isTransfer,
    transferId = transferId,
)

fun Transaction.toEntity(createdAtIso: String? = null): TransactionEntity = TransactionEntity(
    id = id,
    merchant = merchant,
    description = description,
    amount = amount,
    type = type.name.lowercase(),
    categoryId = categoryId,
    userId = userId,
    walletId = walletId,
    createdAt = createdAtIso ?: createdAt.toInstant(TimeZone.currentSystemDefault()).toString(),
    isTransfer = isTransfer,
    transferId = transferId,
)

fun TransactionsDto.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    merchant = merchant,
    description = description ?: "",
    amount = amount.toFloat(),
    type = type.lowercase(),
    categoryId = categoryId,
    userId = userId,
    walletId = walletId,
    createdAt = createdAt,
    isTransfer = isTransfer,
    transferId = transferId,
)

fun TransactionsDtoWithWallet.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    merchant = merchant,
    description = description ?: "",
    amount = amount.toFloat(),
    type = type.lowercase(),
    categoryId = categoryId,
    userId = userId,
    walletId = walletId,
    createdAt = createdAt,
    isTransfer = isTransfer,
    transferId = transferId,
)

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    amount = amount,
    startDate = startDate,
    endDate = endDate,
    summary = Summary(
        totalAmount = totalAmount,
        remainingAmount = remainingAmount,
        spent = spent,
        remainingDays = remainingDays,
        spentToday = spentToday,
        remainingToday = remainingToday,
        isActive = isActive,
        todayBudget = todayBudget,
        dailyPercentageUsed = dailyPercentageUsed,
        totalPercentageUsed = totalPercentageUsed,
    ),
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    amount = amount,
    startDate = startDate,
    endDate = endDate,
    totalAmount = summary.totalAmount,
    remainingAmount = summary.remainingAmount,
    spent = summary.spent,
    remainingDays = summary.remainingDays,
    spentToday = summary.spentToday,
    remainingToday = summary.remainingToday,
    isActive = summary.isActive,
    todayBudget = summary.todayBudget,
    dailyPercentageUsed = summary.dailyPercentageUsed,
    totalPercentageUsed = summary.totalPercentageUsed,
)

fun BudgetsDto.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    amount = amount,
    startDate = startDate,
    endDate = endDate,
    totalAmount = summaryItem?.totalAmount ?: amount,
    remainingAmount = summaryItem?.remainingAmount ?: amount,
    spent = summaryItem?.spent ?: 0,
    remainingDays = summaryItem?.remainingDays ?: 0,
    spentToday = summaryItem?.spentToday ?: 0,
    remainingToday = summaryItem?.remainingToday ?: 0.0,
    isActive = summaryItem?.isActive ?: false,
    todayBudget = summaryItem?.todayBudget ?: 0.0,
    dailyPercentageUsed = summaryItem?.dailyPercentageUsed ?: 0,
    totalPercentageUsed = summaryItem?.totalPercentageUsed ?: 0,
)

fun TodaySummaryEntity.toDomain(): Summary = Summary(
    totalAmount = totalAmount,
    remainingAmount = remainingAmount,
    spent = spent,
    remainingDays = remainingDays,
    spentToday = spentToday,
    remainingToday = remainingToday,
    isActive = isActive,
    todayBudget = todayBudget,
    dailyPercentageUsed = dailyPercentageUsed,
    totalPercentageUsed = totalPercentageUsed,
)

fun Summary.toTodaySummaryEntity(): TodaySummaryEntity = TodaySummaryEntity(
    id = TodaySummaryEntity.SINGLETON_ID,
    totalAmount = totalAmount,
    remainingAmount = remainingAmount,
    spent = spent,
    remainingDays = remainingDays,
    spentToday = spentToday,
    remainingToday = remainingToday,
    isActive = isActive,
    todayBudget = todayBudget,
    dailyPercentageUsed = dailyPercentageUsed,
    totalPercentageUsed = totalPercentageUsed,
)

fun SummaryItem.toTodaySummaryEntity(): TodaySummaryEntity = TodaySummaryEntity(
    id = TodaySummaryEntity.SINGLETON_ID,
    totalAmount = totalAmount,
    remainingAmount = remainingAmount,
    spent = spent,
    remainingDays = remainingDays,
    spentToday = spentToday,
    remainingToday = remainingToday,
    isActive = isActive,
    todayBudget = todayBudget,
    dailyPercentageUsed = dailyPercentageUsed,
    totalPercentageUsed = totalPercentageUsed,
)
