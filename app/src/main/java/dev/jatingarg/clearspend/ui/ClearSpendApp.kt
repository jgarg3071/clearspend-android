package dev.jatingarg.clearspend.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private enum class MainScreen(
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
) {
    Overview("Overview", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    Activity("Activity", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    Budgets("Budgets", Icons.Filled.PieChart, Icons.Outlined.PieChart),
    Goals("Goals", Icons.Filled.Flag, Icons.Outlined.Flag),
    Insights("Insights", Icons.Filled.Insights, Icons.Outlined.Insights),
}

private sealed interface SpendDestination {
    data class Main(val screen: MainScreen) : SpendDestination
    data object Subscriptions : SpendDestination
}

@Composable
fun ClearSpendApp(startScreen: String? = null) {
    val store = rememberClearSpendStore(LocalContext.current)
    val snackbarHostState = remember { SnackbarHostState() }
    val initial = when (startScreen) {
        "transactions" -> SpendDestination.Main(MainScreen.Activity)
        "budgets" -> SpendDestination.Main(MainScreen.Budgets)
        "goals" -> SpendDestination.Main(MainScreen.Goals)
        "insights" -> SpendDestination.Main(MainScreen.Insights)
        "subscriptions" -> SpendDestination.Subscriptions
        else -> SpendDestination.Main(MainScreen.Overview)
    }
    var selectedMain by remember {
        mutableStateOf(
            when (initial) {
                is SpendDestination.Main -> initial.screen
                SpendDestination.Subscriptions -> MainScreen.Overview
            },
        )
    }
    var destination: SpendDestination by remember { mutableStateOf(initial) }

    LaunchedEffect(Unit) {
        delay(350)
        store.isLoading = false
    }

    LaunchedEffect(store.message) {
        store.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            store.clearMessage()
        }
    }

    fun navigate(screen: MainScreen) {
        selectedMain = screen
        destination = SpendDestination.Main(screen)
    }

    BackHandler(enabled = destination is SpendDestination.Subscriptions) {
        destination = SpendDestination.Main(MainScreen.Overview)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (destination is SpendDestination.Main) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    MainScreen.entries.forEach { screen ->
                        val selected = selectedMain == screen
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigate(screen) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.icon,
                                    contentDescription = screen.label,
                                )
                            },
                            label = {
                                Text(screen.label, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedContent(
                targetState = store.isLoading,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = { ContentTransform(fadeIn(), fadeOut()) },
                label = "ClearSpend loading",
            ) { loading ->
                if (loading) {
                    LoadingState()
                } else {
                    AnimatedContent(
                        targetState = destination,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = { ContentTransform(fadeIn(), fadeOut()) },
                        label = "ClearSpend navigation",
                    ) { current ->
                        when (current) {
                            is SpendDestination.Main -> when (current.screen) {
                                MainScreen.Overview -> OverviewScreen(
                                    store = store,
                                    onOpenSubscriptions = { destination = SpendDestination.Subscriptions },
                                    onOpenTransactions = { navigate(MainScreen.Activity) },
                                )
                                MainScreen.Activity -> TransactionsScreen(store)
                                MainScreen.Budgets -> BudgetsScreen(store)
                                MainScreen.Goals -> GoalsScreen(store)
                                MainScreen.Insights -> InsightsScreen(store)
                            }
                            SpendDestination.Subscriptions -> SubscriptionsScreen(
                                store = store,
                                onBack = { destination = SpendDestination.Main(MainScreen.Overview) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.AccountBalance,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            "Preparing your finances",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
