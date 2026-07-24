package dev.jatingarg.clearspend.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import dev.jatingarg.clearspend.ui.theme.ClearBlue
import dev.jatingarg.clearspend.ui.theme.ClearCoral
import dev.jatingarg.clearspend.ui.theme.ClearGold
import dev.jatingarg.clearspend.ui.theme.ClearGreen
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

@Stable
class ClearSpendStore(context: Context) {
    private val preferences = context.getSharedPreferences("clearspend_state_v1", Context.MODE_PRIVATE)

    val transactions = mutableStateListOf<SpendTransaction>()
    val budgets = mutableStateListOf<BudgetCategory>()
    val subscriptions = mutableStateListOf<SubscriptionItem>()
    val goals = mutableStateListOf<SavingsGoal>()

    var isLoading by mutableStateOf(true)
    var message by mutableStateOf<String?>(null)

    val monthlyIncome: Double
        get() = 4170.0 + transactions.filter { it.amount > 0 }.sumOf { it.amount }

    val monthlySpending: Double
        get() = 2859.66 + transactions.filter { it.amount < 0 }.sumOf { -it.amount }

    val savingsRate: Double
        get() = (0.284 + addedContributions / monthlyIncome).coerceIn(0.0, 1.0)

    val activeSubscriptions: List<SubscriptionItem>
        get() = subscriptions.filterNot { it.cancelled }

    val monthlySubscriptionCost: Double
        get() = activeSubscriptions.sumOf { it.price }

    val addedContributions: Int
        get() = max(0, goals.sumOf { it.saved } - ClearSpendData.goals.sumOf { it.saved })

    val monthlyForecast: Double
        get() = 1236.18 - addedContributions + (77.46 - monthlySubscriptionCost)

    init {
        load()
    }

    fun changeTransactionCategory(id: Int, category: String) {
        replace(transactions, id) { it.copy(category = category) }
        persist("Transaction moved to $category")
    }

    fun updateBudget(id: Int, limit: Float) {
        replace(budgets, id) { it.copy(limit = limit) }
        persist("Budget limit updated")
    }

    fun addBudget(name: String, limit: Float) {
        val palette = listOf(ClearGreen, ClearGold, ClearBlue, ClearCoral)
        budgets.add(
            BudgetCategory(
                id = (budgets.maxOfOrNull { it.id } ?: 0) + 1,
                name = name,
                spent = 0f,
                limit = limit,
                color = palette[budgets.size % palette.size],
                icon = iconForCategory(name),
            )
        )
        persist("$name budget created")
    }

    fun updateSubscription(id: Int, price: Double, renewal: String) {
        replace(subscriptions, id) { it.copy(price = price, renewal = renewal) }
        persist("Subscription updated")
    }

    fun addSubscription() {
        if (subscriptions.none { it.name == "Calm Premium" }) {
            subscriptions.add(
                SubscriptionItem(
                    id = (subscriptions.maxOfOrNull { it.id } ?: 0) + 1,
                    name = "Calm Premium",
                    category = "Wellbeing",
                    price = 9.99,
                    renewal = "18 Aug",
                    icon = "Wellbeing",
                )
            )
            persist("Calm Premium added")
        } else {
            message = "Calm Premium is already tracked"
        }
    }

    fun cancelSubscription(id: Int) {
        replace(subscriptions, id) { it.copy(cancelled = true) }
        persist("Subscription cancelled")
    }

    fun addGoalContribution(id: Int, amount: Int) {
        replace(goals, id) { goal ->
            val saved = (goal.saved + amount).coerceAtMost(goal.target)
            goal.copy(saved = saved, projected = projectedDate(goal, saved))
        }
        persist("Contribution added")
    }

    fun reset() {
        transactions.clear()
        transactions.addAll(ClearSpendData.transactions)
        budgets.clear()
        budgets.addAll(ClearSpendData.budgets)
        subscriptions.clear()
        subscriptions.addAll(ClearSpendData.subscriptions)
        goals.clear()
        goals.addAll(ClearSpendData.goals)
        persist("Sample data restored")
    }

    fun clearMessage() {
        message = null
    }

    fun categoryTotals(): Map<String, Double> {
        val totals = mutableMapOf(
            "Home & food" to 780.0,
            "Dining" to 620.0,
            "Transport" to 475.0,
            "Shopping" to 420.0,
            "Other" to 564.66,
        )
        transactions.filter { it.amount < 0 }.forEach { transaction ->
            val key = when (transaction.category) {
                "Groceries" -> "Home & food"
                "Dining" -> "Dining"
                "Transport" -> "Transport"
                "Shopping" -> "Shopping"
                else -> "Other"
            }
            totals[key] = totals.getValue(key) + -transaction.amount
        }
        return totals
    }

    private fun load() {
        val raw = preferences.getString("state", null)
        if (raw.isNullOrBlank()) {
            reset()
            message = null
            return
        }
        runCatching {
            val root = JSONObject(raw)
            transactions.addAll(root.getJSONArray("transactions").mapObjects { json ->
                SpendTransaction(
                    id = json.getInt("id"),
                    merchant = json.getString("merchant"),
                    category = json.getString("category"),
                    date = json.getString("date"),
                    amount = json.getDouble("amount"),
                    icon = json.getString("icon"),
                    recurring = json.getBoolean("recurring"),
                    note = json.getString("note"),
                )
            })
            budgets.addAll(root.getJSONArray("budgets").mapObjectsIndexed { index, json ->
                BudgetCategory(
                    id = json.getInt("id"),
                    name = json.getString("name"),
                    spent = json.getDouble("spent").toFloat(),
                    limit = json.getDouble("limit").toFloat(),
                    color = budgetColor(index),
                    icon = json.getString("icon"),
                )
            })
            subscriptions.addAll(root.getJSONArray("subscriptions").mapObjects { json ->
                SubscriptionItem(
                    id = json.getInt("id"),
                    name = json.getString("name"),
                    category = json.getString("category"),
                    price = json.getDouble("price"),
                    renewal = json.getString("renewal"),
                    icon = json.getString("icon"),
                    changed = json.optBoolean("changed"),
                    cancelled = json.optBoolean("cancelled"),
                )
            })
            goals.addAll(root.getJSONArray("goals").mapObjectsIndexed { index, json ->
                SavingsGoal(
                    id = json.getInt("id"),
                    name = json.getString("name"),
                    target = json.getInt("target"),
                    saved = json.getInt("saved"),
                    projected = json.getString("projected"),
                    icon = json.getString("icon"),
                    color = budgetColor(index),
                )
            })
        }.onFailure {
            reset()
            message = null
        }
    }

    private fun persist(text: String) {
        val root = JSONObject()
        root.put("transactions", JSONArray().apply {
            transactions.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("merchant", item.merchant)
                    put("category", item.category)
                    put("date", item.date)
                    put("amount", item.amount)
                    put("icon", item.icon)
                    put("recurring", item.recurring)
                    put("note", item.note)
                })
            }
        })
        root.put("budgets", JSONArray().apply {
            budgets.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("spent", item.spent)
                    put("limit", item.limit)
                    put("icon", item.icon)
                })
            }
        })
        root.put("subscriptions", JSONArray().apply {
            subscriptions.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("category", item.category)
                    put("price", item.price)
                    put("renewal", item.renewal)
                    put("icon", item.icon)
                    put("changed", item.changed)
                    put("cancelled", item.cancelled)
                })
            }
        })
        root.put("goals", JSONArray().apply {
            goals.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("target", item.target)
                    put("saved", item.saved)
                    put("projected", item.projected)
                    put("icon", item.icon)
                })
            }
        })
        preferences.edit().putString("state", root.toString()).apply()
        message = text
    }

    private inline fun <T> replace(list: MutableList<T>, id: Int, update: (T) -> T) {
        val index = list.indexOfFirst {
            when (it) {
                is SpendTransaction -> it.id == id
                is BudgetCategory -> it.id == id
                is SubscriptionItem -> it.id == id
                is SavingsGoal -> it.id == id
                else -> false
            }
        }
        if (index >= 0) list[index] = update(list[index])
    }

    private fun projectedDate(goal: SavingsGoal, saved: Int): String {
        val remaining = goal.target - saved
        return when {
            remaining <= 0 -> "Goal reached"
            remaining < goal.target * 0.15 -> "September 2026"
            remaining < goal.target * 0.35 -> "October 2026"
            else -> goal.projected
        }
    }

    private fun iconForCategory(name: String): String = when {
        name.contains("home", true) -> "home"
        name.contains("health", true) -> "health"
        name.contains("travel", true) -> "tram.fill"
        name.contains("dining", true) -> "fork.knife"
        else -> "bag.fill"
    }

    private fun budgetColor(index: Int): Color =
        listOf(ClearGreen, ClearGold, ClearBlue, ClearCoral)[index % 4]
}

@Composable
fun rememberClearSpendStore(context: Context): ClearSpendStore =
    remember(context) { ClearSpendStore(context.applicationContext) }

private inline fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
    List(length()) { index -> transform(getJSONObject(index)) }

private inline fun <T> JSONArray.mapObjectsIndexed(transform: (Int, JSONObject) -> T): List<T> =
    List(length()) { index -> transform(index, getJSONObject(index)) }
