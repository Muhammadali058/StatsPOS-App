package com.graphees.statspos.presentation.ui.screens.accounts.banks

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
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.domain.models.accounts.EntryVoucher
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.presentation.ui.components.others.AppButton
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.DateTextbox
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ListColorIcon
import com.graphees.statspos.presentation.ui.components.others.ListHeading
import com.graphees.statspos.presentation.ui.components.others.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.others.ListLabel
import com.graphees.statspos.presentation.ui.components.others.ListMainHeading
import com.graphees.statspos.presentation.ui.components.others.ListMainLabel
import com.graphees.statspos.presentation.ui.components.others.ListWhatsappIcon
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.reports.accounts.ledgerReport
import com.graphees.statspos.presentation.ui.theme.blue
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.ui.utils.shareFileToWhatsApp
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.LedgerViewModel
import com.graphees.statspos.utils.EntryType
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.getEntryType
import kotlinx.serialization.Serializable
import java.time.LocalDate
import kotlin.math.abs

private sealed class BankStatementRoutes : NavKey {
    @Serializable
    data object Home : BankStatementRoutes()

    @Serializable
    data class Entry(val entryType: EntryType) : BankStatementRoutes()

    @Serializable
    data class Voucher(val entryVoucher: EntryVoucher, val ledger:List<AccountReport>?) : BankStatementRoutes()
}

@Composable
fun BankStatementScreen(
    account: Accounts,
    onBack: () -> Unit,
) {
    val sharedViewModel = hiltViewModel<SharedViewModel>()
    val ledgerViewModel = hiltViewModel<LedgerViewModel>()

    val backStack = rememberNavBackStack(BankStatementRoutes.Home)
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
            entry<BankStatementRoutes.Home> {
                Home(
                    sharedViewModel = sharedViewModel,
                    viewModel = ledgerViewModel,
                    account = account,
                    onEntryClick = { entryType ->
                        navigate(BankStatementRoutes.Entry(entryType))
                    },
                    onVoucherClick = { entryVoucher, ledger->
                        navigate(BankStatementRoutes.Voucher(entryVoucher, ledger))
                    },
                    onBack = onBack,
                )
            }
            entry<BankStatementRoutes.Entry> { key->
                BankEntryScreen(
                    sharedViewModel = sharedViewModel,
                    account = account,
                    entryType = key.entryType,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<BankStatementRoutes.Voucher> { key->
                BankEntryVoucherScreen (
                    sharedViewModel = sharedViewModel,
                    viewModel = ledgerViewModel,
                    entry  = key.entryVoucher,
                    ledger = key.ledger,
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
    viewModel: LedgerViewModel,
    account: Accounts,
    onEntryClick: (EntryType) -> Unit,
    onVoucherClick: (EntryVoucher, List<AccountReport>?) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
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
                account = account,
            )

            viewModel.loadLedger()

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
            viewModel.loadLedger()
            sharedViewModel.consumeDataChanged()
        }
    }

    fun showLedger(
        send:Boolean = false,
    ) {
        if(state.accountReport.isNotEmpty()) {
            val file = ledgerReport(
                context = context,
                fromDate = HP.getFormatedDate(state.fromDate),
                toDate = HP.getFormatedDate(state.toDate),
                accountReport = state.accountReport,
                totalReport = state.totalReport,
            )

            if(send)
                shareFileToWhatsApp(context, file, account.contact!!)
            else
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
                title = "Ledger",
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
                                    text = state.account.accountName.toString(),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    state.totalReport.newBalance?.let {
                                        Text(
                                            modifier = Modifier,
                                            text = "Rs.${HP.formatDecimal(abs(it), 1, addComma = true)}",
                                            color = if (it >= 0) green else red,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                state.totalReport.newBalance?.let {
                                    ListLabel(
                                        text = if (it >= 0) "Debit" else "Credit"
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
                                if(account.contact!!.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    ListWhatsappIcon {
                                        showLedger(true)
                                    }
                                }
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
                                .weight(1f),
                        ) {
                            ListMainHeading("Old: ")
                            if (state.totalReport.oldBalance != null) {
                                ListMainLabel(
                                    text = "${HP.formatDecimal(abs(state.totalReport.oldBalance!!))} ",
                                    color = if (state.totalReport.oldBalance!! >= 0) green else red,
                                )
                                ListMainLabel(
                                    text = if (state.totalReport.oldBalance!! >= 0) "Dr" else "Cr",
                                    color = if (state.totalReport.oldBalance!! >= 0) green else red,
                                )
                            } else {
                                ListMainLabel(
                                    text = "Rs.0 Dr",
                                    color = green,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                ListMainHeading("Out")
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                ListMainHeading("In")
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
                                viewModel.getEntry(
                                    entryId = entryId,
                                    onSuccess = { entryVoucher, ledger ->
                                        onVoucherClick(entryVoucher, ledger)
                                    }
                                )
                            }
                        )
                    }
                    // endregion
                }

                // region Buttons
                if (HP.userRights.entry == true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(ConstantPaddings.BODY_HORIZONTAL)
                            .padding(vertical = 8.dp),
                    ) {
                        AppButton(
                            modifier = Modifier
                                .weight(1f),
                            text = "Out",
                            backgroundColor = red,
                            onClick = {
                                onEntryClick(EntryType.RECEIPT)
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        AppButton(
                            modifier = Modifier
                                .weight(1f),
                            text = "In",
                            backgroundColor = green,
                            onClick = {
                                onEntryClick(EntryType.PAYMENT)
                            }
                        )
                    }
                }
                // endregion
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
        items(items.reversed()) { item ->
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
            if(item.entryType == getEntryType(EntryType.RECEIPT) || item.entryType == getEntryType(EntryType.PAYMENT)){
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
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f),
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
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ListHeading(
                            text = HP.formatDecimal(item.credit, 1),
                            color = red,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ListHeading(
                            text = HP.formatDecimal(item.debit, 1),
                            color = green,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            ListHorizontalDivider()
        }
    }
}