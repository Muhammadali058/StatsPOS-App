package com.graphees.statspos.presentation.ui.screens.sales.sales_bill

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.domain.models.sales.SalesBill
import com.graphees.statspos.domain.models.sales.SalesBillItems
import com.graphees.statspos.domain.models.sales.SalesBills
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.HeadingMedium
import com.graphees.statspos.presentation.ui.components.others.LabelMedium
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.others.SalesBillItemCard
import com.graphees.statspos.presentation.ui.components.others.SearchBox
import com.graphees.statspos.presentation.ui.components.others.SearchBoxNew
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.sales.invoices.salesBillA4
import com.graphees.statspos.presentation.ui.screens.sales.invoices.salesBillThermal
import com.graphees.statspos.presentation.ui.screens.sales.main_screen.PrintSizesList
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.ui.utils.shareFileToWhatsApp
import com.graphees.statspos.presentation.viewmodels.sales.sales_bill.SalesItemsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.SocketManager
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent

@Composable
fun ViewSalesBillItemsScreen(
    salesBill: SalesBills,
    isPostedBill: Boolean,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val viewModel = hiltViewModel<SalesItemsViewModel>()
//    val salesViewModel = hiltViewModel<SalesPostedBillsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var shareBill by remember { mutableStateOf(false) }
    var showPrintPasswordDialog by remember { mutableStateOf(false) }
    var bill by remember { mutableStateOf<List<SalesBill>?>(null) }
    var ledger by remember { mutableStateOf<List<AccountReport>?>(null) }
    var printSize by remember { mutableIntStateOf(HP.printSettings.defaultPrintSize!!) }
    var showPrintSizes by remember { mutableStateOf(false) }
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

    fun loadData() {
        viewModel.loadData({ _, _ -> }) {

        }
    }

    // Edit data when update
    var hasLoadedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasLoadedOnce) {
            viewModel.updateInitialState(salesBill.id!!, isPostedBill)
            loadData()
            hasLoadedOnce = true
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

    fun shareBill() {
        salesBill.run {
            viewModel.getBill(
                invoiceId = id!!,
                billType = if (isPostedBill) 1 else 3,
                isPendingBill = !isPostedBill,
            ) { bill, ledger ->
                val file = salesBillA4(
                    context = context,
                    bill = bill,
                    ledger = ledger,
                )

                shareFileToWhatsApp(context, file, salesBill.contact!!)
            }
        }
    }

    fun printBill() {
        salesBill.run {
            if (HP.appSettings.onlinePrints == true && HP.userRights.onlinePrints == true) {
                SocketManager.printSalesBill(
                    invoiceId = id!!,
                    isPendingBill = !isPostedBill,
                    billType = if (isPostedBill) 2 else 3
                )
            } else {
                viewModel.getBill(
                    invoiceId = id!!,
                    billType = if (isPostedBill) 1 else 3,
                    isPendingBill = !isPostedBill,
                ) { bill, ledger ->
                    if (printSize == 1) {
                        val file = salesBillThermal(
                            context = context,
                            bill = bill,
                            ledger = ledger,
                        )

                        openPdf(context, file)
                    } else if (printSize == 2) {
                        val file = salesBillA4(
                            context = context,
                            bill = bill,
                            ledger = ledger,
                        )

                        openPdf(context, file)
                    }
                }
            }
        }
    }

    fun printBillCommand(){
        if (HP.printSettings.defaultPrintSize == 3) {
            showPrintSizes = true
        } else {
            printBill()
        }
    }

    if (showPrintSizes) {
        PrintSizesList(
            onDismiss = {
                showPrintSizes = false
            },
            onClick = { size ->
                showPrintSizes = false

                printSize = size
                printBill()
            }
        )
    }

    if (showPrintPasswordDialog) {
        PasswordDialog(
            passwordFor = PasswordFor.PRINT_DUPLICATES,
            onDismiss = {
                showPrintPasswordDialog = false
            },
            onConfirm = {
                showPrintPasswordDialog = false

                if(shareBill)
                    shareBill()
                else
                    printBillCommand()
            }
        )
    }


    Scaffold(
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Total: ${HP.formatDecimal(state.totalBill, mustDecimals = 1)}",
                actions = {
                    Row {
                        if (HP.userRights.printDuplicates == true) {
                            IconButton(onClick = {
                                if (HP.adminPasswords.usePrintDuplicates == true) {
                                    shareBill = false
                                    showPrintPasswordDialog = true
                                } else {
                                    shareBill = false
                                    printBillCommand()
                                }
                            }) {
                                AppIcon(
                                    icon = Icons.Default.Print,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = {
                                if (HP.adminPasswords.usePrintDuplicates == true) {
                                    shareBill = true
                                    showPrintPasswordDialog = true
                                } else {
                                    shareBill = true
                                    shareBill()
                                }
                            }) {
                                AppIcon(
                                    icon = Icons.Default.Whatsapp,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                        }
                    }
                },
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
                        .weight(1f)
                ) {
                    SearchBoxNew(
                        value = state.search,
                        onValueChange = {
                            viewModel.onSearchChange(it) { _, _ -> }
                        },
                        onSearchClick = {
                            loadData()
                            keyboardController?.hide()
                        },
                    )
                    BodyList(
                        modifier = Modifier
                            .weight(1f)
                            .padding(ConstantPaddings.BODY_HORIZONTAL),
                        isRefreshing = state.isLoading,
                        onRefresh = {
                            loadData()
                        },
                        items = state.list,
                        onItemClick = { _ ->

                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(8.dp)
                ) {
                    HeadingMedium(text = "Items: ")
                    LabelMedium(text = state.totalItems.toString())
                    Spacer(Modifier.width(8.dp))
                    HeadingMedium(text = "Qty: ")
                    LabelMedium(text = HP.formatDecimal(state.totalQty))
                    if (HP.settings.saleCartons == true) {
                        Spacer(Modifier.width(8.dp))
                        HeadingMedium(text = "Crtn: ")
                        LabelMedium(text = state.totalCrtn.toString())
                    }
                    Spacer(Modifier.width(8.dp))
                    HeadingMedium(text = "Disc: ")
                    LabelMedium(text = HP.formatDecimal(state.totalItemDisc))
                }
            }
        }
    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    items: List<SalesBillItems>,
    onItemClick: (SalesBillItems) -> Unit,
) {
    PullToRefreshList(
        modifier = modifier,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
    ) {
        item {
            Spacer(Modifier.height(4.dp))
        }
        items(items) { item ->
            SalesBillItemCard(
                item = item,
                onClick = {
                    onItemClick(item)
                },
            )
        }
    }
}
