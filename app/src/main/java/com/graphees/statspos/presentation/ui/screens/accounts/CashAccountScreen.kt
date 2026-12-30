package com.graphees.statspos.presentation.ui.screens.accounts

import androidx.compose.foundation.background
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
import androidx.compose.material3.IconButton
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
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.presentation.ui.components.others.AppButton
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.DateTextbox
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ListHeading
import com.graphees.statspos.presentation.ui.components.others.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.others.ListLabel
import com.graphees.statspos.presentation.ui.components.others.ListMainHeading
import com.graphees.statspos.presentation.ui.components.others.ListMainLabel
import com.graphees.statspos.presentation.ui.components.others.ListReportIcon
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.accounts.fixed_accounts.FixedAccountsScreen
import com.graphees.statspos.presentation.ui.screens.reports.accounts.cashAccountReport
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.CashAccountViewModel
import com.graphees.statspos.utils.EntryType
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import kotlinx.serialization.Serializable
import java.time.LocalDate
import kotlin.math.abs

private sealed class LedgerRoutes : NavKey {
    @Serializable
    data object Home : LedgerRoutes()

    @Serializable
    data class Entry(val entryType: EntryType) : LedgerRoutes()
    @Serializable
    data object FixedAccounts : LedgerRoutes()

}

@Composable
fun CashAccountScreen(
    sharedViewModel: SharedViewModel,
    onBack: () -> Unit,
) {
//    val sharedViewModel = hiltViewModel<SharedViewModel>()
    val cashAccountViewModel = hiltViewModel<CashAccountViewModel>()

    val backStack = rememberNavBackStack(LedgerRoutes.Home)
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
            entry<LedgerRoutes.Home> {
                Home(
                    sharedViewModel = sharedViewModel,
                    viewModel = cashAccountViewModel,
                    onEntryClick = { entryType ->
                        navigate(LedgerRoutes.Entry(entryType))
                    },
                    onFixedAccountsClick = {
                        navigate(LedgerRoutes.FixedAccounts)
                    },
                    onBack = onBack,
                )
            }
            entry<LedgerRoutes.Entry> { key->
                CashEntryScreen(
                    sharedViewModel = sharedViewModel,
                    entryType = key.entryType,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<LedgerRoutes.FixedAccounts> { key->
                FixedAccountsScreen (
                    sharedViewModel = sharedViewModel,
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
    viewModel: CashAccountViewModel,
    onEntryClick: (EntryType) -> Unit,
    onFixedAccountsClick: () -> Unit,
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

    // Edit initial data
    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            viewModel.loadCashAccount()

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
            viewModel.loadCashAccount()
            sharedViewModel.consumeDataChanged()
        }
    }

    fun showLedger() {
        if(state.accountReport.isNotEmpty()) {
            val file = cashAccountReport(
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
                title = "Cash Account",
                actions = {
                    Row {
                        IconButton(
                            onClick = {
                                onFixedAccountsClick()
                            }
                        ) {
                            AppIcon(
                                icon = R.drawable.accounts,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 20.dp
                            )
                        }
                    }
                }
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
                                    text = "Cash",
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
                                        text = if (it >= 0) "Available" else "Minus"
                                    )
                                }
                            }

                            Spacer(Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                ListReportIcon(
                                    buttonSize = 32.dp,
                                    size = 20.dp,
                                ){
                                    showLedger()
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
                                onEntryClick(EntryType.PAYMENT)
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        AppButton(
                            modifier = Modifier
                                .weight(1f),
                            text = "In",
                            backgroundColor = green,
                            onClick = {
                                onEntryClick(EntryType.RECEIPT)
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
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        items(items) { item ->
            ListCard(
                item = item,
            )
        }
    }
}

@Composable
private fun ListCard(
    modifier: Modifier = Modifier,
    item: AccountReport,
) {
    val primaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f)
    val secondaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.6f)

    Card(
        modifier = modifier,
        shape = RectangleShape,
        onClick = {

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