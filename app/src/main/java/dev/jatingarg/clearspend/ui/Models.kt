package dev.jatingarg.clearspend.ui

import androidx.compose.ui.graphics.Color
import dev.jatingarg.clearspend.ui.theme.ClearBlue
import dev.jatingarg.clearspend.ui.theme.ClearCoral
import dev.jatingarg.clearspend.ui.theme.ClearGold
import dev.jatingarg.clearspend.ui.theme.ClearGreen

data class SpendTransaction(
    val id: Int,
    val merchant: String,
    val category: String,
    val date: String,
    val amount: Double,
    val icon: String,
    val recurring: Boolean = false,
    val note: String,
)

data class BudgetCategory(
    val id: Int,
    val name: String,
    val spent: Float,
    val limit: Float,
    val color: Color,
    val icon: String,
)

data class SubscriptionItem(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val renewal: String,
    val icon: String,
    val changed: Boolean = false,
    val cancelled: Boolean = false,
)

data class SavingsGoal(
    val id: Int,
    val name: String,
    val target: Int,
    val saved: Int,
    val projected: String,
    val icon: String,
    val color: Color,
)

object ClearSpendData {
    val transactions = listOf(
        SpendTransaction(1, "Harris Farm", "Groceries", "Today · 09:18", -68.40, "basket.fill", false, "Weekly groceries · Newtown"),
        SpendTransaction(2, "Atlassian", "Income", "Today · 08:00", 4250.00, "briefcase.fill", true, "Monthly salary"),
        SpendTransaction(3, "Opal Travel", "Transport", "Yesterday · 18:42", -21.65, "tram.fill", false, "Auto top-up"),
        SpendTransaction(4, "Spotify", "Subscriptions", "Yesterday · 07:15", -13.99, "music.note", true, "Individual plan · Renews monthly"),
        SpendTransaction(5, "Single O", "Dining", "22 Jul · 12:36", -18.50, "cup.and.saucer.fill", false, "Lunch · Surry Hills"),
        SpendTransaction(6, "Adobe", "Subscriptions", "21 Jul · 09:00", -32.99, "wand.and.stars", true, "Photography plan"),
        SpendTransaction(7, "Energy Australia", "Utilities", "20 Jul · 14:22", -124.18, "bolt.fill", true, "Quarterly electricity"),
        SpendTransaction(8, "Booktopia", "Shopping", "19 Jul · 17:11", -44.90, "book.closed.fill", false, "Two books"),
    )

    val budgets = listOf(
        BudgetCategory(1, "Groceries", 486f, 650f, ClearGreen, "basket.fill"),
        BudgetCategory(2, "Dining", 372f, 400f, ClearGold, "fork.knife"),
        BudgetCategory(3, "Transport", 184f, 280f, ClearBlue, "tram.fill"),
        BudgetCategory(4, "Shopping", 338f, 300f, ClearCoral, "bag.fill"),
    )

    val subscriptions = listOf(
        SubscriptionItem(1, "Adobe Creative Cloud", "Creative", 32.99, "28 Jul", "wand.and.stars", true),
        SubscriptionItem(2, "Spotify", "Music", 13.99, "29 Jul", "music.note"),
        SubscriptionItem(3, "iCloud+", "Storage", 4.49, "02 Aug", "externaldrive.fill"),
        SubscriptionItem(4, "The Guardian", "News", 14.00, "08 Aug", "newspaper.fill"),
        SubscriptionItem(5, "Strava", "Fitness", 11.99, "14 Aug", "figure.run"),
    )

    val goals = listOf(
        SavingsGoal(1, "Emergency fund", 18000, 12640, "December 2026", "shield.checkered", ClearGreen),
        SavingsGoal(2, "Japan journey", 6500, 4180, "October 2026", "airplane", ClearBlue),
        SavingsGoal(3, "New MacBook", 3400, 1180, "February 2027", "laptopcomputer", ClearGold),
    )
}
