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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PriceChange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.jatingarg.clearspend.ui.theme.ClearCoral
import dev.jatingarg.clearspend.ui.theme.ClearGold
import dev.jatingarg.clearspend.ui.theme.ClearGreen
import dev.jatingarg.clearspend.ui.theme.ClearInk
import dev.jatingarg.clearspend.ui.theme.ClearLime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(store: ClearSpendStore) {
    var selectedBudget by remember { mutableStateOf<BudgetCategory?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = ScreenPadding,
            end = ScreenPadding,
            top = 18.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            ClearHeader(title = "Budgets", subtitle = "July · 8 days remaining", onReset = store::reset)
        }

        item {
            BudgetSummary(store)
        }

        item {
            SectionHeading("Category plan", "Adjust")
        }

        items(store.budgets) { budget ->
            BudgetRow(
                budget = budget,
                limit = budget.limit,
                onClick = { selectedBudget = budget },
            )
        }

        item {
            OutlinedButton(
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Add budget category")
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(
                    modifier = Modifier.padding(17.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("A useful adjustment", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Moving $40 from Transport to Dining keeps your overall plan unchanged.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (selectedBudget != null) {
        val budget = selectedBudget!!
        var draftLimit by remember(budget.id) { mutableStateOf(budget.limit) }
        ModalBottomSheet(onDismissRequest = { selectedBudget = null }) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text("Adjust ${budget.name.lowercase()}", style = MaterialTheme.typography.headlineSmall)
                Text(
                    money(draftLimit.toDouble()),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Slider(
                    value = draftLimit,
                    onValueChange = { draftLimit = it },
                    valueRange = 100f..1000f,
                    steps = 17,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$100", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$1,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = {
                        store.updateBudget(budget.id, draftLimit)
                        selectedBudget = null
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Update budget")
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var limit by remember { mutableStateOf("500") }
        var validation by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("New budget category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Category name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = limit,
                        onValueChange = { limit = it.filter { char -> char.isDigit() } },
                        label = { Text("Monthly limit") },
                        prefix = { Text("$") },
                        singleLine = true,
                    )
                    validation?.let {
                        Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = limit.toFloatOrNull()
                    if (name.isBlank() || parsed == null || parsed < 50f) {
                        validation = "Enter a name and a limit of at least $50."
                    } else {
                        store.addBudget(name.trim(), parsed)
                        showCreate = false
                    }
                }) {
                    Text("Create budget")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCreate = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun BudgetSummary(store: ClearSpendStore) {
    val plan = store.budgets.sumOf { it.limit.toDouble() }
    val spent = store.budgets.sumOf { it.spent.toDouble() }
    val progress = if (plan == 0.0) 0f else (spent / plan).toFloat()
    Surface(
        color = ClearInk,
        contentColor = Color.White,
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("MONTHLY PLAN", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                    Text(money(plan), style = MaterialTheme.typography.headlineLarge)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("${money((plan - spent).coerceAtLeast(0.0))} left", style = MaterialTheme.typography.titleMedium, color = ClearLime)
                    Text("${(progress * 100).toInt()}% used", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = ClearLime,
                trackColor = Color.White.copy(alpha = 0.13f),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("On pace for July", style = MaterialTheme.typography.labelMedium)
                DeltaPill("$98 below forecast")
            }
        }
    }
}

@Composable
private fun BudgetRow(
    budget: BudgetCategory,
    limit: Float,
    onClick: () -> Unit,
) {
    val progress = budget.spent / limit
    val over = progress > 1f
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MerchantMark(budget.name, budget.name)
                Spacer(Modifier.size(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(budget.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (over) "${money((budget.spent - limit).toDouble())} over limit" else "${money((limit - budget.spent).toDouble())} remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(money(budget.spent.toDouble()), style = MaterialTheme.typography.titleMedium)
                    Text("of ${money(limit.toDouble())}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = if (over) ClearCoral else budget.color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${(progress * 100).toInt()}% used",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(4.dp))
                Text("Adjust limit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionsScreen(
    store: ClearSpendStore,
    onBack: () -> Unit,
) {
    var selected by remember { mutableStateOf<SubscriptionItem?>(null) }
    var reminderEnabled by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = ScreenPadding,
            end = ScreenPadding,
            top = 12.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.size(2.dp))
                Column {
                    Text("Subscriptions", style = MaterialTheme.typography.headlineMedium)
                    Text("${store.activeSubscriptions.size} active services", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = store::addSubscription) {
                    Icon(Icons.Filled.Add, contentDescription = "Add subscription")
                }
            }
        }

        item { SubscriptionSummary(store) }

        item {
            Surface(
                color = ClearGold.copy(alpha = 0.14f),
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(
                    modifier = Modifier.padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.PriceChange, null, tint = ClearGold)
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Price change detected", style = MaterialTheme.typography.titleMedium)
                        Text("Adobe rises by $3.00 next cycle", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item { SectionHeading("Upcoming renewals", "Next 30 days") }

        items(store.subscriptions) { subscription ->
            SubscriptionRow(subscription) { selected = subscription }
        }
    }

    if (selected != null) {
        val item = selected!!
        var draftPrice by remember(item.id) { mutableStateOf(item.price.toString()) }
        var draftRenewal by remember(item.id) { mutableStateOf(item.renewal) }
        var validation by remember(item.id) { mutableStateOf<String?>(null) }
        ModalBottomSheet(onDismissRequest = { selected = null }) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MerchantMark(item.name, "Subscriptions", 54)
                    Spacer(Modifier.size(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.headlineSmall)
                        Text(item.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(money(draftPrice.toDoubleOrNull() ?: item.price), style = MaterialTheme.typography.titleLarge)
                }
                HorizontalDivider()
                OutlinedTextField(
                    value = draftPrice,
                    onValueChange = { draftPrice = it.filter { char -> char.isDigit() || char == '.' } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Monthly cost") },
                    prefix = { Text("$") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = draftRenewal,
                    onValueChange = { draftRenewal = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Renewal date") },
                    leadingIcon = { Icon(Icons.Filled.CalendarMonth, null) },
                    singleLine = true,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cancellation reminder", style = MaterialTheme.typography.titleMedium)
                        Text("Alert 3 days before renewal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                validation?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        val parsed = draftPrice.toDoubleOrNull()
                        if (parsed == null || parsed <= 0 || draftRenewal.isBlank()) {
                            validation = "Enter a valid cost and renewal date."
                        } else {
                            store.updateSubscription(item.id, parsed, draftRenewal.trim())
                            selected = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Save changes")
                }
                OutlinedButton(
                    onClick = {
                        store.cancelSubscription(item.id)
                        selected = null
                    },
                    enabled = !item.cancelled,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(if (item.cancelled) "Cancelled" else "Mark as cancelled")
                }
            }
        }
    }
}

@Composable
private fun SubscriptionSummary(store: ClearSpendStore) {
    Surface(
        color = ClearInk,
        contentColor = Color.White,
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row {
                Column {
                    Text("MONTHLY COST", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                    Text(money(store.monthlySubscriptionCost), style = MaterialTheme.typography.headlineLarge)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(48.dp).background(ClearLime, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Repeat, null, tint = ClearInk)
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.11f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(money(store.monthlySubscriptionCost * 12), style = MaterialTheme.typography.titleMedium)
                    Text("annualised", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${store.activeSubscriptions.take(3).size} renew soon", style = MaterialTheme.typography.titleMedium)
                    Text("next 14 days", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                }
            }
        }
    }
}

@Composable
private fun SubscriptionRow(
    subscription: SubscriptionItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MerchantMark(subscription.name, "Subscriptions")
        Spacer(Modifier.size(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(subscription.name, style = MaterialTheme.typography.titleMedium)
                if (subscription.changed) {
                    Spacer(Modifier.size(7.dp))
                    Text(
                        "PRICE UP",
                        style = MaterialTheme.typography.labelSmall,
                        color = ClearGold,
                        modifier = Modifier.background(ClearGold.copy(alpha = 0.12f), CircleShape).padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
                if (subscription.cancelled) {
                    Spacer(Modifier.size(7.dp))
                    Text(
                        "CANCELLED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Text(
                if (subscription.cancelled) "${subscription.category} · ends ${subscription.renewal}" else "${subscription.category} · renews ${subscription.renewal}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                money(subscription.price),
                style = MaterialTheme.typography.titleMedium,
                color = if (subscription.cancelled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            Text("/ month", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
