package com.example.ui.screens

sealed class AppDestination(val name: String) {
    data object Home : AppDestination("home")
    data object Games : AppDestination("games")
    data object Wallet : AppDestination("wallet")
    data object Profile : AppDestination("profile")
    data class MiniGame(val gameType: MiniGameType) : AppDestination("game_${gameType.name.lowercase()}")
    data object Quiz : AppDestination("quiz")
    data object Tasks : AppDestination("tasks")
    data object Referral : AppDestination("referral")
    data object Redeem : AppDestination("redeem")
    data object Withdraw : AppDestination("withdraw")
    data object Transactions : AppDestination("transactions")
    data object Support : AppDestination("support")
    data object Privacy : AppDestination("privacy")
    data object Terms : AppDestination("terms")
    data object Admin : AppDestination("admin")
}
