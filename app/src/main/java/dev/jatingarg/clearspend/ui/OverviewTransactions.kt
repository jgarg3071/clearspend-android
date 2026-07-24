package dev.jatingarg.clearspend.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.jatingarg.clearspend.ui.theme.ClearCoral
import dev.jatingarg.clearspend.ui.theme.ClearGreen
import dev.jatingarg.clearspend.ui.theme.ClearInk
import dev.jatingarg.clearspend.ui.theme.ClearLime

@Composable
fun OverviewScreen(
    store: ClearSpendStore,
    onOpenSubscriptions: () -> Unit,
    onOpenTransactions: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = ScreenPadding,
            end = ScreenPadding,
            top = 18.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            ClearHeader(
                title = "Financial overview",
                subtitle = "Thursday, 24 July",
                onReset = store::reset,
            )
        }

        item { BalancePanel(store) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    MiniMetric("INCOME", moneyWhole(store.monthlyIncome), "+4.8% this month", ClearGreen)
                }
                Box(Modifier.weight(1f)) {
                    MiniMetric("SPENDING", moneyWhole(store.monthlySpending), "62% of plan", ClearCoral)
                }
                Box(Modifier.weight(1f)) {
                    MiniMetric("SAVED", "${(store.savingsRate * 100).toInt()}%", "+3.2 pts", ClearGreen)
                }
            }
        }

        item {
            CashFlowPanel(store)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = onOpenSubscriptions,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.Filled.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Subscriptions", style = MaterialTheme.typography.titleMedium)
                        Text("${money(store.monthlySubscriptionCost)} monthly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    onClick = onOpenTransactions,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("All activity", style = MaterialTheme.typography.titleMedium)
                        Text("${store.transactions.size} recent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            SectionHeading("Recent activity", "View all")
        }

        items(store.transactions.take(4)) { transaction ->
            TransactionRow(transaction)
        }
    }
}

@Composable
private fun BalancePanel(store: ClearSpendStore) {
    var combinedBalance by remember { mutableStateOf(true) }
    Surface(
        color = ClearInk,
        contentColor = Color.White,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(19.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("TOTAL BALANCE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                    Spacer(Modifier.height(6.dp))
                    Text(if (combinedBalance) "$24,680.42" else "$18,420.16", style = MaterialTheme.typography.displaySmall)
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { combinedBalance = !combinedBalance },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.09f), CircleShape),
                ) {
                    Icon(Icons.Filled.ExpandMore, contentDescription = "Switch balance view")
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.11f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(ClearLime, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = ClearInk, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.size(11.dp))
                Column {
                    Text(money(store.monthlyForecast, signed = true), style = MaterialTheme.typography.titleMedium)
                    Text("Net cash flow this month", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                }
                Spacer(Modifier.weight(1f))
                DeltaPill("+12.6%")
            }
        }
    }
}

@Composable
private fun CashFlowPanel(store: ClearSpendStore) {
    var period by remember { mutableStateOf("Year") }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Cash flow", style = MaterialTheme.typography.titleLarge)
                    Text("Income and spending · 12 months", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                AssistChip(
                    onClick = { period = if (period == "Year") "6 months" else "Year" },
                    label = { Text(period) },
                    trailingIcon = { Icon(Icons.Filled.ExpandMore, null, Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = null,
                )
            }
            CashFlowChart(Modifier.fillMaxWidth().height(144.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("AUG", "OCT", "DEC", "FEB", "APR", "JUN").forEach {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ChartLegend(MaterialTheme.colorScheme.primary, "Income")
                ChartLegend(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f), "Spending")
                Spacer(Modifier.weight(1f))
                Text("JUL  ${money(store.monthlyForecast, signed = true)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ChartLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(store: ClearSpendStore) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var selectedTransaction by remember { mutableStateOf<SpendTransaction?>(null) }
    val categories = listOf("All", "Groceries", "Dining", "Subscriptions", "Transport")
    val filtered = store.transactions.filter {
        (category == "All" || it.category == category) &&
            (search.isBlank() || it.merchant.contains(search, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = ScreenPadding,
            end = ScreenPadding,
            top = 18.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ClearHeader(
                title = "Transactions",
                subtitle = "${store.transactions.size} activities · July 2026",
                onReset = store::reset,
            )
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search merchants") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(17.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item) },
                        leadingIcon = if (item == "All") {
                            { Icon(Icons.Outlined.FilterList, null, Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = category == item,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                        ),
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("JULY TOTAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(store.monthlySpending), style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(Modifier.weight(1f))
                DeltaPill("−6.4% vs Jun")
            }
        }

        if (filtered.isEmpty()) {
            item { EmptySearchState() }
        } else {
            itemsIndexed(filtered) { index, transaction ->
                TransactionRow(
                    transaction = transaction,
                    onClick = { selectedTransaction = transaction },
                )
                if (index < filtered.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (selectedTransaction != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedTransaction = null },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            TransactionSheet(
                transaction = selectedTransaction!!,
                onCategoryChange = { newCategory ->
                    store.changeTransactionCategory(selectedTransaction!!.id, newCategory)
                    selectedTransaction = store.transactions.first { it.id == selectedTransaction!!.id }
                },
                onDone = { selectedTransaction = null },
            )
        }
    }
}

@Composable
fun TransactionRow(
    transaction: SpendTransaction,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MerchantMark(transaction.merchant, transaction.category)
        Spacer(Modifier.size(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(transaction.merchant, style = MaterialTheme.typography.titleMedium)
                if (transaction.recurring) {
                    Spacer(Modifier.size(6.dp))
                    Icon(
                        Icons.Filled.Repeat,
                        contentDescription = "Recurring",
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(
                "${transaction.category} · ${transaction.date}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            money(transaction.amount, signed = true),
            style = MaterialTheme.typography.titleMedium,
            color = if (transaction.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TransactionSheet(
    transaction: SpendTransaction,
    onCategoryChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MerchantMark(transaction.merchant, transaction.category, 52)
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text(transaction.merchant, style = MaterialTheme.typography.headlineSmall)
                Text(transaction.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                money(transaction.amount, true),
                style = MaterialTheme.typography.headlineSmall,
                color = if (transaction.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        }
        HorizontalDivider()
        DetailLine(Icons.Outlined.CalendarMonth, "Date", transaction.date)
        DetailLine(Icons.Filled.CreditCard, "Account", "Everyday · •• 4821")
        if (transaction.recurring) {
            DetailLine(Icons.Filled.Repeat, "Payment", "Recurring monthly")
        }
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Groceries", "Dining", "Transport", "Shopping", "Subscriptions", "Utilities").forEach { item ->
                    FilterChip(
                        selected = transaction.category == item,
                        onClick = { onCategoryChange(item) },
                        label = { Text(item) },
                    )
                }
            }
        }
        Text(transaction.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(
            onClick = onDone,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "Done",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(vertical = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DetailLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}
