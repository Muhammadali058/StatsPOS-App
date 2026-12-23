package com.graphees.statspos.presentation.ui.screens.accounts.entries

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.presentation.ui.components.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayoutScrollable
import com.graphees.statspos.presentation.ui.components.TopAppBar
import com.graphees.statspos.presentation.ui.screens.accounts.entries.expense.ExpenseEntriesScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.expense.NewExpenseEntryScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.journal.JournalEntriesScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.journal.NewJournalEntryScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.payment.NewPaymentEntryScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.payment.PaymentEntriesScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.receipt.NewReceiptEntryScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.receipt.ReceiptEntriesScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.stock.NewStockEntryScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.stock.StockEntriesScreen
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.expense.ExpenseEntriesViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.journal.JournalEntriesViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.payment.PaymentEntriesViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.receipt.ReceiptEntriesViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.stock.StockEntriesViewModel
import kotlinx.serialization.Serializable

private sealed class Routes : NavKey {
    @Serializable
    data object Home : Routes()

    @Serializable
    data object Receipt : Routes()

    @Serializable
    data object Payment : Routes()

    @Serializable
    data object Expense : Routes()

    @Serializable
    data object Journal : Routes()

    @Serializable
    data object Stock : Routes()

    @Serializable
    data class Voucher(val entryId: Long) : Routes()
}

@Composable
fun EntriesScreen(
    sharedViewModel: SharedViewModel,
    onBack: () -> Unit,
) {
    val backStack = rememberNavBackStack(Routes.Home)
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Routes.Home> {
                Home(
                    sharedViewModel = sharedViewModel,
                    onReceiptEntryClick = {
                        navigate(Routes.Receipt)
                    },
                    onPaymentEntryClick = {
                        navigate(Routes.Payment)
                    },
                    onExpenseEntryClick = {
                        navigate(Routes.Expense)
                    },
                    onJournalEntryClick = {
                        navigate(Routes.Journal)
                    },
                    onStockEntryClick = {
                        navigate(Routes.Stock)
                    },
                    onVoucherClick = { entryId ->
                        navigate(Routes.Voucher(entryId))
                    },
                    onBack = {
                        onBack()
                    },
                )
            }
            entry<Routes.Receipt> {
                NewReceiptEntryScreen (
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.Payment> {
                NewPaymentEntryScreen (
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.Expense> {
                NewExpenseEntryScreen (
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.Journal> {
                NewJournalEntryScreen (
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.Stock> {
                NewStockEntryScreen (
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.Voucher> { key->
                EntryVoucherScreen (
                    sharedViewModel = sharedViewModel,
                    entryId = key.entryId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}

@Composable
private fun Home(
    sharedViewModel: SharedViewModel,
    onReceiptEntryClick:() ->Unit,
    onPaymentEntryClick:() ->Unit,
    onExpenseEntryClick:() ->Unit,
    onJournalEntryClick:() ->Unit,
    onStockEntryClick:() ->Unit,
    onVoucherClick:(Long) ->Unit,
    onBack: () -> Unit,
) {
    val receiptEntriesViewModel = hiltViewModel<ReceiptEntriesViewModel>()
    val paymentEntriesViewModel = hiltViewModel<PaymentEntriesViewModel>()
    val expenseEntriesViewModel = hiltViewModel<ExpenseEntriesViewModel>()
    val journalEntriesViewModel = hiltViewModel<JournalEntriesViewModel>()
    val stockEntriesViewModel = hiltViewModel<StockEntriesViewModel>()

    val receiptEntriesState by receiptEntriesViewModel.state.collectAsStateWithLifecycle()
    val paymentEntriesState by paymentEntriesViewModel.state.collectAsStateWithLifecycle()
    val expenseEntriesState by expenseEntriesViewModel.state.collectAsStateWithLifecycle()
    val journalEntriesState by journalEntriesViewModel.state.collectAsStateWithLifecycle()
    val stockEntriesState by stockEntriesViewModel.state.collectAsStateWithLifecycle()

    val tabs = listOf("Receipts", "Payments", "Expenses", "Journal", "Stock")

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabs.size }
    )

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        },
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Entries",
                subTitle = when (pagerState.currentPage) {
                    0 -> {
                        "Receipt Entries: ${receiptEntriesState.totalEntries}"
                    }
                    1 -> {
                        "Payment Entries: ${paymentEntriesState.totalEntries}"
                    }
                    2 -> {
                        "Expense Entries: ${expenseEntriesState.totalEntries}"
                    }
                    3 -> {
                        "Journal Entries: ${journalEntriesState.totalEntries}"
                    }
                    4 -> {
                        "Stock Entries: ${stockEntriesState.totalEntries}"
                    }
                    else -> {
                        ""
                    }
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SegmentedTabsLayoutScrollable(
                pagerState = pagerState,
                tabs = tabs,
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize(),
            ) { page ->
                when (page) {
                    0 ->
                        ReceiptEntriesScreen(
                            sharedViewModel  = sharedViewModel,
                            viewModel = receiptEntriesViewModel,
                            onEntryButtonClick = onReceiptEntryClick,
                            onVoucherClick = onVoucherClick,
                        )
                    1 ->
                        PaymentEntriesScreen (
                            sharedViewModel  = sharedViewModel,
                            viewModel = paymentEntriesViewModel,
                            onEntryButtonClick = onPaymentEntryClick,
                            onVoucherClick = onVoucherClick,
                        )
                    2 ->
                        ExpenseEntriesScreen (
                            sharedViewModel  = sharedViewModel,
                            viewModel = expenseEntriesViewModel,
                            onEntryButtonClick = onExpenseEntryClick,
                        )
                    3 ->
                        JournalEntriesScreen (
                            sharedViewModel  = sharedViewModel,
                            viewModel = journalEntriesViewModel,
                            onEntryButtonClick = onJournalEntryClick,
                        )
                    4 ->
                        StockEntriesScreen (
                            sharedViewModel = sharedViewModel,
                            viewModel = stockEntriesViewModel,
                            onEntryButtonClick = onStockEntryClick,
                        )

                }
            }
        }
    }
}
