package com.graphees.statspos.presentation.ui.screens.accounts.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.R
import com.graphees.statspos.domain.models.accounts.EntryVoucher
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.DateTextbox
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ListColorIcon
import com.graphees.statspos.presentation.ui.components.others.ListHeading
import com.graphees.statspos.presentation.ui.components.others.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.others.ListLabel
import com.graphees.statspos.presentation.ui.components.others.ListMainHeading
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.reports.accounts.expensesReport
import com.graphees.statspos.presentation.ui.theme.blue
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.LedgerViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.expenses.ExpenseReportViewModel
import com.graphees.statspos.utils.EntryType
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.getEntryType
import kotlinx.serialization.Serializable
import java.time.LocalDate
import kotlin.math.abs

private sealed class ExpenseRoutes : NavKey {
    @Serializable
    data object Home : ExpenseRoutes()

    @Serializable
    data class Voucher(val entryVoucher: EntryVoucher) : ExpenseRoutes()
}
@Composable
fun ExpensesLedgerScreen(
    expenseId: Long,
    subExpenseId: Long,
    onBack: () -> Unit,
){
    val sharedViewModel = hiltViewModel<SharedViewModel>()
    val ledgerViewModel = hiltViewModel<LedgerViewModel>()

    val backStack = rememberNavBackStack(ExpenseRoutes.Home)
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
            entry<ExpenseRoutes.Home> {
                Home(
                    sharedViewModel = sharedViewModel,
                    ledgerViewModel = ledgerViewModel,
                    expenseId = expenseId,
                    subExpenseId = subExpenseId,
                    onVoucherClick = { entryVoucher ->
                        navigate(ExpenseRoutes.Voucher(entryVoucher))
                    },
                    onBack = onBack,
                )
            }
            entry<ExpenseRoutes.Voucher> { key->
                ExpenseEntryVoucherScreen (
                    sharedViewModel = sharedViewModel,
                    viewModel = ledgerViewModel,
                    entry  = key.entryVoucher,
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
    ledgerViewModel: LedgerViewModel,
    expenseId: Long,
    subExpenseId: Long,
    onVoucherClick: (EntryVoucher) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel = hiltViewModel<ExpenseReportViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = viewModel::onEvent,
            onError = {
                showErrorDialog = true
            }
        )
    }

    // Edit data when update
    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            viewModel.updateInitialState(
                expenseId = expenseId,
                subExpenseId = subExpenseId,
            )

            viewModel.loadExpenses()

            viewModel.setHasLoadedOnce(true)
        }
    }

    if (showErrorDialog) {
        ErrorDialog(
            error = state.error,
            onDismiss = {
                showErrorDialog = false
            },
        )
    }

    val sharedViewModelState by sharedViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(sharedViewModelState.dataChanged) {
        if (sharedViewModelState.dataChanged) {
            viewModel.loadExpenses()
            sharedViewModel.consumeDataChanged()
        }
    }

    fun showLedger(
        send:Boolean = false,
    ) {
        if(state.accountReport.isNotEmpty()) {
            val file = expensesReport(
                context = context,
                fromDate = HP.getFormatedDate(state.fromDate),
                toDate = HP.getFormatedDate(state.toDate),
                accountReport = state.accountReport,
                totalReport = state.totalReport,
            )

            openPdf(context,file)
        }
    }

    Scaffold(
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
                title = "Expenses Report",
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f),
                ) {
                    // region Account
                    Card(
                        modifier = Modifier
                            .padding(16.dp),
                        shape = RoundedCornerShape(DEFAULT_RADIUS),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                            ) {
                                Text(
                                    modifier = Modifier,
                                    text = state.totalReport.accountName.toString(),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    state.totalReport.grandTotal?.let {
                                        Text(
                                            modifier = Modifier,
                                            text = "Rs.${HP.formatDecimal(abs(it), 1, addComma = true)}",
                                            color = red,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                state.totalReport.grandTotal?.let {
                                    ListLabel(
                                        text = "Expenses"
                                    )
                                }
                            }

                            Spacer(Modifier.width(8.dp))
                            Column(
                                verticalArrangement = Arrangement.Top,
                            ) {
                                ListColorIcon(
                                    icon = R.drawable.report,
                                    color = blue,
                                    onClick = {
                                        showLedger()
                                    }
                                )
                            }
                        }
                    }
                    // endregion

                    // region Date
                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(ConstantPaddings.BODY_HORIZONTAL)
                            .padding(vertical = 8.dp)
                    ) {
                        DateBox(
                            fromDate = state.fromDate,
                            toDate = state.toDate,
                            onFromDateChange = viewModel::onFromDateChange,
                            onToDateChange = viewModel::onToDateChange,
                        )
                    }
                    // endregion

                    // region In/Out
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(ConstantPaddings.BODY_HORIZONTAL)
                            .padding(vertical = 8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1.5f),
                        ) {

                        }

                        Row(
                            modifier = Modifier
                                .weight(1f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                ListMainHeading("Amount")
                            }
                        }
                    }
                    // endregion

                    // region Body
                    if (state.isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            AppCircularProgressIndicator()
                        }
                    } else {
                        BodyList(
                            modifier = Modifier
                                .weight(1f),
                            items = state.accountReport,
                            onClick = { entryId->
                                ledgerViewModel.getEntry(
                                    entryId = entryId,
                                    onSuccess = { entryVoucher, ledger ->
                                        onVoucherClick(entryVoucher)
                                    }
                                )
                            }
                        )
                    }
                    // endregion
                }
            }
        }
    }
}

@Composable
private fun DateBox(
    fromDate: LocalDate,
    toDate: LocalDate,
    onFromDateChange: (LocalDate) -> Unit,
    onToDateChange: (LocalDate) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        DateTextbox(
            modifier = Modifier
                .weight(1f),
            date = fromDate,
            onDateChange = onFromDateChange,
            label = "From Date"
        )
        Spacer(Modifier.width(8.dp))
        DateTextbox(
            modifier = Modifier
                .weight(1f),
            date = toDate,
            onDateChange = onToDateChange,
            label = "To Date"
        )
    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    items: List<AccountReport>,
    onClick:(Long)->Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        items(items) { item ->
            ListCard(
                item = item,
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun ListCard(
    modifier: Modifier = Modifier,
    item: AccountReport,
    onClick:(Long)->Unit,
) {
    val primaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f)
    val secondaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.6f)

    Card(
        modifier = modifier,
        shape = RectangleShape,
        onClick = {
            if(item.entryType == getEntryType(EntryType.EXPENSE)){
                onClick(item.entryId!!)
            }
        },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    )
    {
        Column(
            modifier = Modifier,
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConstantPaddings.BODY_HORIZONTAL),
//                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.5f),
                ) {
                    ListHeading(item.naration.toString())
                    Spacer(Modifier.height(8.dp))
                    Row {
                        ListHeading("Date: ", color = primaryColor)
                        ListLabel(item.date.toString(), color = secondaryColor)
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ListHeading(
                            text = HP.formatDecimal(item.amount, 1),
                            color = red,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            ListHorizontalDivider()
        }
    }
}