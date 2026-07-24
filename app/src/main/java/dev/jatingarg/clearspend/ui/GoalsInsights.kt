package dev.jatingarg.clearspend.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.jatingarg.clearspend.ui.theme.ClearBlue
import dev.jatingarg.clearspend.ui.theme.ClearCoral
import dev.jatingarg.clearspend.ui.theme.ClearGold
import dev.jatingarg.clearspend.ui.theme.ClearGreen
import dev.jatingarg.clearspend.ui.theme.ClearInk
import dev.jatingarg.clearspend.ui.theme.ClearLime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(store: ClearSpendStore) {
    var selectedGoal by remember { mutableStateOf<SavingsGoal?>(null) }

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
            ClearHeader(
                title = "Savings goals",
                subtitle = "${money(store.goals.sumOf { it.saved }.toDouble())} saved across ${store.goals.size} goals",
                onReset = store::reset,
            )
        }

        item {
            GoalMomentum(store)
        }

        item { SectionHeading("Your goals", "By priority") }

        items(store.goals) { goal ->
            GoalCard(
                goal = goal,
                saved = goal.saved,
                onContribute = { selectedGoal = goal },
            )
        }
    }

    if (selectedGoal != null) {
        val goal = selectedGoal!!
        var contribution by remember(goal.name) { mutableFloatStateOf(250f) }
        ModalBottomSheet(onDismissRequest = { selectedGoal = null }) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text("Add to ${goal.name.lowercase()}", style = MaterialTheme.typography.headlineSmall)
                Text(money(contribution.toDouble()), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Slider(
                    value = contribution,
                    onValueChange = { contribution = it },
                    valueRange = 50f..1000f,
                    steps = 18,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$50", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$1,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.size(10.dp))
                        Text(
                            "This moves your projected finish forward by 9 days.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                Button(
                    onClick = {
                        store.addGoalContribution(goal.id, contribution.toInt())
                        selectedGoal = null
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Add contribution")
                }
            }
        }
    }
}

@Composable
private fun GoalMomentum(store: ClearSpendStore) {
    val momentum = 1240 + store.addedContributions
    val overallProgress = if (store.goals.isEmpty()) 0f else {
        store.goals.sumOf { it.saved }.toFloat() / store.goals.sumOf { it.target }.toFloat()
    }
    Surface(
        color = ClearInk,
        contentColor = Color.White,
        shape = RoundedCornerShape(26.dp),
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("SAVINGS MOMENTUM", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                Text(money(momentum.toDouble()), style = MaterialTheme.typography.headlineLarge)
                Text("added in the last 30 days", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.68f))
                Spacer(Modifier.height(5.dp))
                DeltaPill("+18% vs plan")
            }
            Box(
                modifier = Modifier.size(84.dp).background(Color.White.copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(66.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(8.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = ClearLime,
                        startAngle = -90f,
                        sweepAngle = 360f * overallProgress.coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(8.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                Text("${(overallProgress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: SavingsGoal,
    saved: Int,
    onContribute: () -> Unit,
) {
    val progress = (saved.toFloat() / goal.target).coerceAtMost(1f)
    val goalIcon = when (goal.icon) {
        "airplane" -> Icons.Filled.Flight
        "laptopcomputer" -> Icons.Filled.LaptopMac
        else -> Icons.Filled.Shield
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(21.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(46.dp).background(goal.color.copy(alpha = 0.12f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(goalIcon, null, tint = goal.color)
                }
                Spacer(Modifier.size(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium)
                    Text("Projected ${goal.projected}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(money(saved.toDouble()), style = MaterialTheme.typography.headlineSmall)
                Text(
                    " of ${money(goal.target.toDouble())}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
                Spacer(Modifier.weight(1f))
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = goal.color)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = goal.color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${money((goal.target - saved).coerceAtLeast(0).toDouble())} to go",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    onClick = onContribute,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Add, null, Modifier.size(15.dp))
                        Spacer(Modifier.size(5.dp))
                        Text("Contribute", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun InsightsScreen(store: ClearSpendStore) {
    var period by remember { mutableStateOf("6 months") }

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
            ClearHeader(title = "Insights", subtitle = "Patterns worth knowing", onReset = store::reset)
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Spending trend", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.weight(1f))
                AssistChip(
                    onClick = { period = if (period == "6 months") "12 months" else "6 months" },
                    label = { Text(period) },
                    trailingIcon = { Icon(Icons.Filled.ExpandMore, null, Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = null,
                )
            }
        }

        item { TrendCard(store) }

        item {
            SectionHeading("Where it went", "July")
        }

        item { CategoryComposition(store) }

        item {
            SectionHeading("Clear observations", "3 new")
        }

        item {
            InsightCard(
                icon = Icons.Filled.CheckCircle,
                color = ClearGreen,
                title = "Dining is settling",
                text = "You spent 14% less on dining than your 3-month average.",
                action = "See category",
            )
        }
        item {
            InsightCard(
                icon = Icons.Filled.Repeat,
                color = ClearGold,
                title = "Recurring costs rose",
                text = "${store.activeSubscriptions.size} active services now cost ${money(store.monthlySubscriptionCost)} each month.",
                action = "Review services",
            )
        }
        item {
            InsightCard(
                icon = Icons.Filled.Savings,
                color = ClearBlue,
                title = "August forecast",
                text = "At this pace, ${money(store.monthlyForecast.coerceAtLeast(0.0))} remains after spending and contributions.",
                action = "View forecast",
            )
        }
    }
}

@Composable
private fun TrendCard(store: ClearSpendStore) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("AVERAGE / MONTH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(store.monthlySpending), style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(Modifier.weight(1f))
                DeltaPill("−6.4% in July")
            }

            MonthlyBars(
                values = listOf(
                    0.72f,
                    0.63f,
                    0.82f,
                    0.68f,
                    0.91f,
                    (store.monthlySpending / 5200.0).toFloat().coerceIn(0.25f, 0.98f),
                ),
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("FEB", "MAR", "APR", "MAY", "JUN", "JUL").forEach {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MonthlyBars(values: List<Float>, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.primaryContainer
    val line = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier) {
        val gap = 13.dp.toPx()
        val barWidth = (size.width - gap * (values.size - 1)) / values.size
        repeat(4) { index ->
            val y = (size.height / 3f) * index
            drawLine(line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        values.forEachIndexed { index, value ->
            val height = size.height * value
            drawRoundRect(
                color = if (index == values.lastIndex) primary else muted,
                topLeft = Offset(index * (barWidth + gap), size.height - height),
                size = Size(barWidth, height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
            )
        }
    }
}

@Composable
private fun CategoryComposition(store: ClearSpendStore) {
    val totals = store.categoryTotals()
    val all = totals.values.sum().coerceAtLeast(1.0)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(19.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DonutChart(
                modifier = Modifier.size(142.dp),
                centerTitle = "TOTAL",
                centerValue = money(store.monthlySpending).substringBefore("."),
            )
            Spacer(Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                CategoryLegend(ClearGreen, "Home & food", percent(totals.getValue("Home & food"), all))
                CategoryLegend(ClearGold, "Dining", percent(totals.getValue("Dining"), all))
                CategoryLegend(ClearBlue, "Transport", percent(totals.getValue("Transport"), all))
                CategoryLegend(ClearCoral, "Shopping", percent(totals.getValue("Shopping"), all))
                CategoryLegend(Color(0xFF7B61C9), "Other", percent(totals.getValue("Other"), all))
            }
        }
    }
}

private fun percent(value: Double, total: Double): String = "${((value / total) * 100).toInt()}%"

@Composable
private fun CategoryLegend(color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Spacer(Modifier.size(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InsightCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    text: String,
    action: String,
) {
    var reviewed by remember { mutableStateOf(false) }
    Surface(
        onClick = { reviewed = !reviewed },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(17.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                Modifier.size(42.dp).background(color.copy(alpha = 0.12f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.size(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (reviewed) "Added to your plan" else action,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
