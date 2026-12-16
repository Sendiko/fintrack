package id.my.sendiko.fintrack.wallet.core.domain

enum class WalletType(name: String) {
    CARD("card"),
    E_MONEY("e-money"),
    CASH("cash");

    companion object {
        fun fromRaw(raw: String): WalletType {
            return entries.find {
                it.name.equals(raw, ignoreCase = true) ||
                    it.name.replace("_", "-").equals(raw, ignoreCase = true)
            } ?: CARD
        }

        fun toRaw(name: WalletType) : String {
            return name.name.lowercase().replace("_" ,"-")
        }
    }
}
