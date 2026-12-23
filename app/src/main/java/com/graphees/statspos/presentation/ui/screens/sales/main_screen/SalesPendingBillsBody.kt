package com.graphees.statspos.presentation.ui.screens.sales.main_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.sales.SalesBills
import com.graphees.statspos.presentation.ui.components.AppAddButton
import com.graphees.statspos.presentation.ui.components.AppFloatingActionButton
import com.graphees.statspos.presentation.ui.components.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.BottomHeading
import com.graphees.statspos.presentation.ui.components.BottomSheet
import com.graphees.statspos.presentation.ui.components.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.DeleteIconButton
import com.graphees.statspos.presentation.ui.components.ErrorDialog
import com.graphees.statspos.presentation.ui.components.ListCard
import com.graphees.statspos.presentation.ui.components.ListHeading
import com.graphees.statspos.presentation.ui.components.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.ListImageView
import com.graphees.statspos.presentation.ui.components.ListLabel
import com.graphees.statspos.presentation.ui.components.PasswordDialog
import com.graphees.statspos.presentation.ui.components.PrintIconButton
import com.graphees.statspos.presentation.ui.components.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.SearchBox
import com.graphees.statspos.presentation.ui.components.UpgradeToPremiumBottomSheet
import com.graphees.statspos.presentation.ui.screens.sales.invoices.salesBillA4
import com.graphees.statspos.presentation.ui.screens.sales.invoices.salesBillThermal
import com.graphees.statspos.presentation.ui.screens.sales.sales_bill.SalesCustomerBottomSheet
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.cropPdf
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.sales_bill.AddUpdateSalesViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.SocketManager
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesPendingBillsBody(
    sharedViewModel: SharedViewModel,
    viewModel:SalesPendingBillsViewModel,
    onAddUpdateButtonClick: (Long, Boolean, SalesBills?) -> Unit,
    onUpgradeClick: () -> Unit,
    onHelpClick: () -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }

    val salesViewModel = hiltViewModel<AddUpdateSalesViewModel>()
//    val viewModel = hiltViewModel<SalesPendingBillsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showPrintPasswordDialog by remember { mutableStateOf(false) }
    var bill by remember { mutableStateOf<SalesBills?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUpgradeToPremiumSheet by remember { mutableStateOf(false) }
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

    val sharedViewModelState by sharedViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(sharedViewModelState.billSaved, sharedViewModelState.billPosted) {
        if (sharedViewModelState.billSaved || sharedViewModelState.billPosted) {
            viewModel.loadData()
            sharedViewModel.consumeBillSaved()
        }
    }

    // When branch changed
    LaunchedEffect(sharedViewModelState.refreshSalesScreen) {
        if (sharedViewModelState.refreshSalesScreen) {
            viewModel.loadData()
            sharedViewModel.consumeRefreshSalesScreen()
        }
    }

    fun showBill() {
        bill?.run {
            viewModel.getBill(id!!) { bill, ledger ->
                if (printSize == 1) {
                    val file = salesBillThermal(
                        context = context,
                        bill = bill,
                        ledger = ledger,
                    )

                    openPdf(context, cropPdf(file))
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

    fun printBill() {
        bill?.run {
            if (HP.appSettings.onlinePrints == true && HP.userRights.onlinePrints == true) {
                SocketManager.printSalesBill(
                    invoiceId = id!!,
                    isPendingBill = true,
                    billType = 3
                )
            } else {
                if (HP.printSettings.defaultPrintSize == 3) {
                    showPrintSizes = true
                } else {
                    showBill()
//                    viewModel.getBill(id!!) { bill, ledger ->
//                        showBill(bill, ledger)
//                    }
                }
            }
        }
    }

    if (showErrorDialog) {
        ErrorDialog(
            error = state.error,
            onDismiss = {
                showErrorDialog = false

                if (state.error!!.contains("upgrade to premium", ignoreCase = true))
                    showUpgradeToPremiumSheet = true
            },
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
                printBill()
            }
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            text = "Are you sure to delete this bill",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                bill?.run {
                    viewModel.deleteBill(id!!) {
                        context.showToast("Bill deleted successfully")
                        viewModel.loadData()
                    }
                }
            }
        )
    }

    if (showUpgradeToPremiumSheet) {
        UpgradeToPremiumBottomSheet(
            onDismiss = {
                showUpgradeToPremiumSheet = false
            },
            onUpgradeClick = {
                onUpgradeClick()
            },
            onContactClick = {
                onHelpClick()
            }
        )
    }

    if (showPrintSizes) {
        PrintSizesList(
            onDismiss = {
                showPrintSizes = false
            },
            onClick = { size ->
                showPrintSizes = false

                printSize = size
                showBill()
            }
        )
    }

    fun createNewBill(){
        viewModel.makeNewBill(
            salesViewModel.getFormData()
        ) { invoiceId ->
            sharedViewModel.notifyBillSaved()
            onAddUpdateButtonClick(invoiceId, true, null)
            salesViewModel.clearTextboxes()
        }
    }

    Scaffold(
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        },
//        floatingActionButton = {
//            AppFloatingActionButton {
//                if(HP.appSettings.fastSales == true){
//                    createNewBill()
//                }else{
//                    showBottomSheet = true
//                }
//            }
//        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding))

        // Bottom Sheet
        if (showBottomSheet) {
            BottomSheet(
                modifier = Modifier
                    .fillMaxWidth(),
                sheetState = sheetState,
                onDismissRequest = {
                    showBottomSheet = false
                    salesViewModel.clearTextboxes()
                },
            ) {
                SalesCustomerBottomSheet(
                    isCreatingNewBill = true,
                    salesViewModel = salesViewModel,
                    onRetailChange = { isRetail -> },
                    onClick = {
                        showBottomSheet = false
                        createNewBill()
                    },
                )
            }
        }

        Box(
            Modifier
                .fillMaxSize()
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
                    SearchBox(
                        value = state.search,
                        onValueChange = viewModel::onSearchChange,
                        onSearchClick = {
                            viewModel.loadData()
                            keyboardController?.hide()
                        },
                    )
                    BodyList(
                        modifier = Modifier
                            .weight(1f)
                            .padding(ConstantPaddings.BODY_HORIZONTAL),
                        isRefreshing = state.isLoading,
                        onRefresh = {
                            viewModel.loadData()
                        },
                        items = state.list,
                        onItemClick = { salesBills ->
                            onAddUpdateButtonClick(salesBills.id!!, true, salesBills)
                        },
                        onPrintClick = { salesBill ->
                            if (HP.adminPasswords.usePrintDuplicates == true) {
                                bill = salesBill
                                showPrintPasswordDialog = true
                            } else {
                                bill = salesBill
                                printBill()
                            }
                        },
                        onDeleteClick = { salesBill ->
                            bill = salesBill
                            showDeleteDialog = true
                        },
                    )
                }

//                BottomHeading(
//                    text = "Total Bills: ",
//                    value = state.totalBills.toString()
//                )
                AppAddButton(
                    text = "CREATE NEW BILL",
                ) {
                    if(HP.appSettings.fastSales == true){
                        createNewBill()
                    }else{
                        showBottomSheet = true
                    }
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
    items: List<SalesBills>,
    onItemClick: (SalesBills) -> Unit,
    onDeleteClick: (SalesBills) -> Unit,
    onPrintClick: (SalesBills) -> Unit,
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
            ListCard(
                item = item,
                onItemClick = onItemClick,
                onDeleteClick = onDeleteClick,
                onPrintClick = onPrintClick,
            )
        }
    }
}

@Composable
private fun ListCard(
    modifier: Modifier = Modifier,
    item: SalesBills,
    onItemClick: (SalesBills) -> Unit,
    onDeleteClick: (SalesBills) -> Unit,
    onPrintClick: (SalesBills) -> Unit,
) {
    val primaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f)
    val secondaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.6f)

    ListCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ConstantPaddings.LIST_PADDING_VERTICAL),
        onClick = {
            onItemClick(item)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Image
            ListImageView(
                imageUrl = item.imageUrl,
                modifier = Modifier
                    .size(60.dp),
                showIfNull = true,
            ) {
                Spacer(Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f),
                    ) {
                        Text(
                            modifier = Modifier,
                            text = item.customerName.toString().ifEmpty { "Walk-in Customer" },
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            ListHeading("Total: ")
                            ListLabel(HP.formatDecimal((item.grossTotal!! - item.totalDisc!!)))
                        }
                    }

                    if (HP.userRights.printDuplicates == true) {
                        Spacer(Modifier.width(8.dp))
                        PrintIconButton {
                            onPrintClick(item)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                ListHorizontalDivider()
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    ListHeading(
                        text = "Bill No",
                        Modifier.weight(0.5f),
                        color = primaryColor
                    )
                    ListHeading(
                        text = "User",
                        Modifier.weight(1f),
                        color = primaryColor
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    ListLabel(
                        text = item.id.toString(),
                        Modifier.weight(0.5f),
                        color = secondaryColor
                    )
                    ListLabel(
                        text = item.username.toString(),
                        Modifier.weight(1f),
                        color = secondaryColor
                    )
                }

            }
        }

        Spacer(Modifier.height(8.dp))
        ListHorizontalDivider()
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                ListHeading("Date: ")
                ListLabel(item.date.toString())
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                    ) {
                        ListHeading("On", Modifier.weight(1f), color = primaryColor)
                        ListHeading("Type", Modifier.weight(1f), color = primaryColor)
                        ListHeading("MOP", Modifier.weight(1f), color = primaryColor)
                        ListHeading("R/W", Modifier.weight(1f), color = primaryColor)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                    ) {
                        ListLabel(
                            item.salesOn.toString(),
                            Modifier.weight(1f),
                            color = secondaryColor
                        )
                        ListLabel(
                            item.salesType.toString(),
                            Modifier.weight(1f),
                            color = secondaryColor
                        )
                        ListLabel(
                            item.mop.toString(),
                            Modifier.weight(1f),
                            color = secondaryColor
                        )
                        ListLabel(
                            item.type.toString(),
                            Modifier.weight(1f),
                            color = secondaryColor
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))
                DeleteIconButton {
                    onDeleteClick(item)
                }
            }
        }
    }
}


@Composable
private fun PrintSizesList(
    onClick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val printSizes = listOf(
        DropdownItem(1L, "Thermal"),
        DropdownItem(2L, "A4"),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {

        },
        title = { },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                item {
                    Text(
                        text = "Select Print Size:",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                    )
                }
                items(printSizes) { print ->
                    Card(
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        onClick = {
                            onClick(print.id.toInt())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = print.name,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                maxLines = 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {

        },
        containerColor = MaterialTheme.colorScheme.background,
        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        textContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )

}
