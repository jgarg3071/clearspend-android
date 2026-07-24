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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.jatingarg.clearspend.ui.theme.ClearBlue
import dev.jatingarg.clearspend.ui.theme.ClearCoral
import dev.jatingarg.clearspend.ui.theme.ClearGold
import dev.jatingarg.clearspend.ui.theme.ClearGreen
import java.text.NumberFormat
import java.util.Locale

val ScreenPadding = 22.dp

fun money(amount: Double, signed: Boolean = false): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-AU"))
    formatter.maximumFractionDigits = 2
    formatter.minimumFractionDigits = 2
    val formatted = formatter.format(kotlin.math.abs(amount))
    return when {
        signed && amount > 0 -> "+$formatted"
        amount < 0 -> "−$formatted"
        else -> formatted
    }
}

fun moneyWhole(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-AU"))
    formatter.maximumFractionDigits = 0
    formatter.minimumFractionDigits = 0
    return formatter.format(amount)
}

@Composable
fun ClearHeader(
    eyebrow: String = "CLEARSPEND",
    title: String,
    subtitle: String,
    showNotification: Boolean = true,
    onReset: (() -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.8.sp,
            )
            Text(title, style = MaterialTheme.typography.headlineLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showNotification) {
            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .size(44.dp),
                ) {
                    Icon(Icons.Outlined.NotificationsNone, contentDescription = "App menu")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("All caught up") },
                        onClick = { menuOpen = false },
                        enabled = false,
                    )
                    if (onReset != null) {
                        DropdownMenuItem(
                            text = { Text("Reset sample data") },
                            onClick = {
                                menuOpen = false
                                onReset()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeading(
    title: String,
    trailing: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            Text(
                trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun DeltaPill(
    text: String,
    positive: Boolean = true,
) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = if (positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        modifier = Modifier
            .background(
                if (positive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                RoundedCornerShape(100),
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
    )
}

@Composable
fun MerchantMark(
    iconText: String,
    category: String,
    size: Int = 44,
) {
    val tint = when (category) {
        "Income" -> ClearGreen
        "Transport" -> ClearBlue
        "Dining" -> ClearGold
        "Shopping" -> ClearCoral
        "Subscriptions" -> Color(0xFF7B61C9)
        else -> MaterialTheme.colorScheme.primary
    }
    val icon = when {
        category == "Income" -> Icons.Filled.AccountBalance
        category == "Transport" -> Icons.Filled.DirectionsTransit
        category == "Dining" -> Icons.Filled.Restaurant
        category == "Shopping" -> Icons.Filled.ShoppingBag
        category == "Groceries" -> Icons.Filled.ShoppingBasket
        category == "Utilities" -> Icons.Filled.Bolt
        category == "Subscriptions" && iconText.contains("Spotify", ignoreCase = true) -> Icons.Filled.MusicNote
        category == "Subscriptions" && iconText.contains("Adobe", ignoreCase = true) -> Icons.Filled.AutoFixHigh
        category == "Subscriptions" -> Icons.Filled.Subscriptions
        iconText.contains("Book", ignoreCase = true) -> Icons.AutoMirrored.Filled.MenuBook
        else -> Icons.Filled.ShoppingBasket
    }
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(tint.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((size * 0.46f).dp),
        )
    }
}

@Composable
fun CashFlowChart(
    modifier: Modifier = Modifier,
    selectedPoint: Int = 10,
) {
    val income = listOf(0.58f, 0.64f, 0.61f, 0.72f, 0.68f, 0.78f, 0.75f, 0.84f, 0.81f, 0.89f, 0.92f, 0.96f)
    val spend = listOf(0.40f, 0.52f, 0.47f, 0.58f, 0.55f, 0.62f, 0.59f, 0.69f, 0.65f, 0.71f, 0.66f, 0.74f)
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val background = MaterialTheme.colorScheme.primaryContainer
    val surface = MaterialTheme.colorScheme.surface

    Canvas(modifier = modifier) {
        val left = 8.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = size.height - 17.dp.toPx()
        val step = (right - left) / (income.size - 1)

        repeat(4) { index ->
            val y = top + ((bottom - top) / 3f) * index
            drawLine(grid, Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
        }

        val highlightX = left + step * selectedPoint
        drawRoundRect(
            color = background.copy(alpha = 0.55f),
            topLeft = Offset(highlightX - step * 0.43f, top),
            size = Size(step * 0.86f, bottom - top),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx()),
        )

        fun pathFor(values: List<Float>): Path {
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = left + step * index
                val y = bottom - (bottom - top) * value
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            return path
        }

        drawPath(pathFor(income), primary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        drawPath(pathFor(spend), muted.copy(alpha = 0.65f), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

        val selectedY = bottom - (bottom - top) * income[selectedPoint]
        drawCircle(surface, 6.dp.toPx(), Offset(highlightX, selectedY))
        drawCircle(primary, 3.5.dp.toPx(), Offset(highlightX, selectedY))
    }
}

@Composable
fun DonutChart(
    modifier: Modifier = Modifier,
    centerTitle: String,
    centerValue: String,
) {
    val colors = listOf(ClearGreen, ClearGold, ClearBlue, ClearCoral, Color(0xFF7B61C9))
    val values = listOf(0.29f, 0.23f, 0.18f, 0.17f, 0.13f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            var start = -90f
            values.forEachIndexed { index, value ->
                val sweep = value * 360f - 3f
                drawArc(
                    color = colors[index],
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Butt),
                )
                start += value * 360f
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(centerValue, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun MiniMetric(
    label: String,
    value: String,
    detail: String,
    accent: Color = MaterialTheme.colorScheme.primary,
) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(detail, style = MaterialTheme.typography.labelSmall, color = accent)
    }
}

@Composable
fun EmptySearchState() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 38.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("No matching activity", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(5.dp))
            Text(
                "Try a different merchant or category.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
