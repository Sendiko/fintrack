package id.my.sendiko.fintrack.wallet.list.presentation

import id.my.sendiko.fintrack.wallet.core.domain.Wallet

data class WalletAssetAllocation(
    val bankPercentage: Int = 0,
    val eWalletPercentage: Int = 0,
    val otherPercentage: Int = 0,
    val bankFraction: Float = 0f,
    val eWalletFraction: Float = 0f,
    val otherFraction: Float = 0f,
)

data class ListWalletState(
    val token: String = "",
    val isLoading: Boolean = false,
    val message: String = "",
    val userId: String = "",
    val walletId: String = "",
    val showDeleteDialog: Boolean = false,
    val wallets: List<Wallet> = emptyList(),
    val balanceVisible: Boolean = true,
    val totalBalance: Double = 0.0,
    val monthlyChangePercentage: Double? = null,
    val assetAllocation: WalletAssetAllocation = WalletAssetAllocation(),
)
