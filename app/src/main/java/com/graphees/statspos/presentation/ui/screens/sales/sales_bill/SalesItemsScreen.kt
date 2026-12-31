package com.graphees.statspos.presentation.ui.screens.sales.sales_bill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.graphees.statspos.domain.models.sales.Sales
import com.graphees.statspos.domain.models.sales.SalesBill
import com.graphees.statspos.domain.models.sales.SalesBillItems
import com.graphees.statspos.domain.models.sales.SalesBills
import com.graphees.statspos.presentation.ui.components.others.AppAddButton
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppDropdownMenu
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.BottomSheet
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.DropdownItem
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.others.SalesBillItemCard
import com.graphees.statspos.presentation.ui.components.others.SearchBoxNew
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.items.SearchItemsScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.UpgradeToPremiumBottomSheet
import com.graphees.statspos.presentation.ui.screens.sales.invoices.salesBillA4
import com.graphees.statspos.presentation.ui.screens.sales.invoices.salesBillThermal
import com.graphees.statspos.presentation.ui.screens.sales.main_screen.PrintSizesList
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.ui.utils.shareFileToWhatsApp
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.sales.sales_bill.AddUpdateSalesViewModel
import com.graphees.statspos.presentation.viewmodels.sales.sales_bill.SalesItemsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.SocketManager
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import kotlinx.serialization.Serializable

private sealed class Routes : NavKey {
    @Serializable
    data object Home : Routes()

    @Serializable
    data class AddUpdateSalesItem(val updateId: Long, val isUpdate: Boolean, val sales: Sales) :
        Routes()

    @Serializable
    data class ViewBillMargin(
        val invoiceId: Long,
        val isPostedBill: Boolean,
        val totalDisc: Double
    ) : Routes()

    @Serializable
    data object SearchItem : Routes()

}

@Composable
fun SalesItemsScreen(
    sharedViewModel: SharedViewModel,
    invoiceId: Long = 0L,
    isPendingBill: Boolean = false,
    isPostedBill: Boolean = false,
    salesBill: SalesBills?,
    onBack: () -> Unit,
) {
    fun goBackWithResult() {
        onBack()
    }

    val backStack = rememberNavBackStack(Routes.Home)
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    val salesViewModel = hiltViewModel<AddUpdateSalesViewModel>()
    val salesItemsViewModel = hiltViewModel<SalesItemsViewModel>()

    // Edit data when update
    var hasLoadedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasLoadedOnce) {
            salesViewModel.updateInitialState(
                invoiceId = invoiceId,
                isPendingBill = isPendingBill,
                isPostedBill = isPostedBill,
                salesBill = salesBill,
            )

            salesItemsViewModel.updateInitialState(
                invoiceId = invoiceId,
                isPostedBill = isPostedBill,
            )

            hasLoadedOnce = true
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
                    salesViewModel = salesViewModel,
                    salesItemsViewModel = salesItemsViewModel,
                    invoiceId = invoiceId,
                    isPendingBill = isPendingBill,
                    isPostedBill = isPostedBill,
                    onAddUpdateSalesItem = { updateId, isUpdate, sales ->
                        navigate(Routes.AddUpdateSalesItem(updateId, isUpdate, sales))
                    },
                    onMarginClick = { totalDisc ->
                        navigate(Routes.ViewBillMargin(invoiceId, isPostedBill, totalDisc))
                    },
                    onBack = onBack,
                    goBackWithResult = {
                        goBackWithResult()
                    },
                )
            }
            entry<Routes.AddUpdateSalesItem> { key ->
                AddUpdateSalesItemScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    sales = key.sales,
                    onSearchItemClick = {
                        navigate(Routes.SearchItem)
                    },
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.ViewBillMargin> { key ->
                ViewSalesBillMarginScreen(
                    invoiceId = key.invoiceId,
                    isPostedBill = key.isPostedBill,
                    totalDisc = key.totalDisc,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.SearchItem> { key ->
                SearchItemsScreen(
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Home(
    sharedViewModel: SharedViewModel,
    salesViewModel: AddUpdateSalesViewModel,
    salesItemsViewModel: SalesItemsViewModel,
    invoiceId: Long = 0L,
    isPendingBill: Boolean = false,
    isPostedBill: Boolean = false,
    onAddUpdateSalesItem: (Long, Boolean, Sales) -> Unit,
    onMarginClick: (Double) -> Unit,
    onBack: () -> Unit,
    goBackWithResult: () -> Unit,
) {
    val context = LocalContext.current
    val salesState by salesViewModel.state.collectAsStateWithLifecycle()
    val salesItemsState by salesItemsViewModel.state.collectAsStateWithLifecycle()
    val event by salesViewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showUpgradeToPremiumSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    var bill by remember { mutableStateOf<List<SalesBill>?>(null) }
    var ledger by remember { mutableStateOf<List<AccountReport>?>(null) }
    var printSize by remember { mutableIntStateOf(HP.printSettings.defaultPrintSize!!) }
    var showPrintSizes by remember { mutableStateOf(false) }

    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = salesViewModel::onEvent,
            onError = {
                showErrorDialog = true
            }
        )
    }

    // Edit data when update
    LaunchedEffect(Unit) {
        if (!salesState.hasLoadedOnce) {
            salesViewModel.editData(invoiceId) {
                salesViewModel.setHasLoadedOnce(true)
            }
        }
    }

    if (showErrorDialog) {
        ErrorDialog(
            error = salesState.error,
            onDismiss = {
                showErrorDialog = false

                if (salesState.error!!.contains("upgrade to premium", ignoreCase = true))
                    showUpgradeToPremiumSheet = true
            },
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
                salesViewModel.deleteData(invoiceId) {
                    context.showToast("Bill deleted successfully")
                    if (isPostedBill) {
                        sharedViewModel.notifyBillPosted()
                        onBack()
                    } else {
                        sharedViewModel.notifyBillSaved()
                        onBack()
                    }
                }
            }
        )
    }

    if (showPasswordDialog) {
        PasswordDialog(
            passwordFor = PasswordFor.DELETE_SALES_BILL,
            onDismiss = {
                showPasswordDialog = false
            },
            onConfirm = {
                showPasswordDialog = false
                salesViewModel.deleteData(invoiceId) {
                    context.showToast("Bill deleted successfully")
                    if (isPostedBill) {
                        sharedViewModel.notifyBillPosted()
                        onBack()
                    } else {
                        sharedViewModel.notifyBillSaved()
                        onBack()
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
        )
    }

    fun printBill(bill: List<SalesBill>, ledger: List<AccountReport>?) {
        if (HP.appSettings.onlinePrints == true && HP.userRights.onlinePrints == true) {
            SocketManager.printSalesBill(
                invoiceId = bill[0].id!!,
                isPendingBill = false,
                billType = 1
            )
        } else {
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

        sharedViewModel.notifyBillPosted()
        sharedViewModel.refreshHomeScreen()
        onBack()
    }

    if (showPrintSizes) {
        PrintSizesList(
            onDismiss = {
                showPrintSizes = false
            },
            onClick = { size ->
                showPrintSizes = false

                printSize = size

                bill?.let {
                    printBill(it, ledger)
                }
            }
        )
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
                    goBackWithResult()
                },
//                title = "Total: ${HP.formatDecimal(salesState.total, mustDecimals = 1)}",
                title = salesState.customerName.ifEmpty { "Walk-in Customer" },
                subTitle = "Total items: ${salesItemsState.totalItems}",
                actions = {
                    Row {
                        IconButton(
                            onClick = {
                                showBottomSheet = true
                            }
                        ) {
                            AppIcon(
                                icon = R.drawable.ic_user,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (HP.userRights.seeMargin == true) {
                            IconButton(
                                onClick = {
                                    menuExpanded = true
                                }
                            ) {
                                AppIcon(
                                    icon = Icons.Default.MoreVert,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AppDropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                modifier = Modifier
                                    .width(200.dp),
                            ) {
                                DropdownItem(
                                    text = "Margin",
                                    icon = {
                                        AppIcon(R.drawable.margin, size = 14.dp)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onMarginClick(salesState.totalDisc)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        // Bottom Sheet
        if (showBottomSheet) {
            BottomSheet(
                modifier = Modifier
                    .fillMaxWidth(),
                sheetState = sheetState,
                onDismissRequest = {
                    showBottomSheet = false
                },
            ) {
                SalesCustomerBottomSheet(
                    salesViewModel = salesViewModel,
                    onRetailChange = { value ->
                        salesViewModel.onIsRetailChange(value)
                        if (isPendingBill || isPostedBill) {
                            salesViewModel.changeBillType(value) {
                                salesItemsViewModel.loadData(salesViewModel::updateTotal)

                                if (isPendingBill) {
                                    salesViewModel.tempClose {
                                        sharedViewModel.notifyBillSaved()
                                    }
                                }

                                if (isPostedBill) {
                                    salesViewModel.postBill { bill, ledger ->
                                        sharedViewModel.notifyBillPosted()
                                    }
                                }
                            }
                        }
                    },
                    onClick = {
                        showBottomSheet = false
                        salesViewModel.tempClose {
                            sharedViewModel.notifyBillSaved()
                        }
                    },
                )
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (salesState.hasLoadedOnce) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        SalesBillItemsBody(
                            sharedViewModel = sharedViewModel,
                            salesViewModel = salesViewModel,
                            salesItemsViewModel = salesItemsViewModel,
                            snackbarHostState = snackbarHostState,
                            onAddButtonClick = { updateId, isUpdated, sales ->
                                onAddUpdateSalesItem(updateId, isUpdated, sales)
                            },
                        )
                    }
                }

                // Summary, Total, Save & Post Buttons
                if (salesState.hasLoadedOnce) {
                    SalesBottomPanel(
                        totalItems = salesItemsState.totalItems,
                        totalQty = salesItemsState.totalQty,
                        totalCrtn = salesItemsState.totalCrtn,
                        totalItemDisc = salesItemsState.totalItemDisc,
                        total = salesState.total,
                        print = salesState.print,
                        onPrintChange = salesViewModel::onPrintChange,
                        showTempClose = !isPostedBill,
                        showPost = salesItemsState.list.isNotEmpty(),
                        isSaving = salesState.isSaving,
                        isPosting = salesState.isPosting,
                        onTempClose = {
                            salesViewModel.tempClose {
                                sharedViewModel.notifyBillSaved()
                                onBack()
                            }
                        },
                        onPost = {
                            salesViewModel.postBill { newBill, newLedger ->
                                if (salesState.print) {
                                    bill = newBill
                                    ledger = newLedger

                                    if (HP.appSettings.onlinePrints == true && HP.userRights.onlinePrints == true) {
                                        printBill(newBill, newLedger)
                                    } else {
                                        if (HP.printSettings.defaultPrintSize == 3) {
                                            showPrintSizes = true
                                        } else {
                                            printBill(newBill, newLedger)
                                        }
                                    }
                                } else {
                                    sharedViewModel.notifyBillPosted()
                                    sharedViewModel.refreshHomeScreen()
                                    onBack()
                                }
                            }
                        },
                    )
                }
            }

            if (salesState.isLoading) {
                ProgressBarLayout()
            }
        }
    }
}

@Composable
private fun SalesBillItemsBody(
    sharedViewModel: SharedViewModel,
    salesViewModel: AddUpdateSalesViewModel,
    salesItemsViewModel: SalesItemsViewModel,
    snackbarHostState: SnackbarHostState,
    onAddButtonClick: (Long, Boolean, Sales) -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val salesState by salesViewModel.state.collectAsStateWithLifecycle()
    val state by salesItemsViewModel.state.collectAsStateWithLifecycle()
    val event by salesItemsViewModel.event.collectAsState(UiEvent.Idle)
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedId by remember { mutableLongStateOf(0L) }
    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = salesItemsViewModel::onEvent,
            onError = {
                showErrorDialog = true
            }
        )
    }

    fun getSalesObject(): Sales {
        val sales = salesViewModel.getFormData()
        sales.id = salesState.invoiceId
        sales.isPostedBill = salesState.isPostedBill
        sales.invoiceNo = salesState.invoiceNo
        sales.totalItems = state.list.size
        return sales
    }

    // Edit data when update
    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            salesItemsViewModel.loadData(salesViewModel::updateTotal) {
                if (salesItemsViewModel.state.value.list.isEmpty()) {
                    onAddButtonClick(0L, false, getSalesObject())
                }
            }
            salesItemsViewModel.setHasLoadedOnce(true)
        }
    }

    val sharedViewModelState by sharedViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(sharedViewModelState.dataChanged) {
        if (sharedViewModelState.dataChanged) {
            salesItemsViewModel.loadData(salesViewModel::updateTotal)
            sharedViewModel.consumeDataChanged()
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

    if (showDeleteDialog) {
        ConfirmDialog(
            text = "Are you sure to delete this item",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                salesItemsViewModel.deleteData(selectedId) {
                    salesItemsViewModel.loadData(salesViewModel::updateTotal)
                    context.showToast("Item deleted successfully")
                }
            }
        )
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
                SearchBoxNew(
                    value = state.search,
                    onValueChange = {
                        salesItemsViewModel.onSearchChange(it, salesViewModel::updateTotal)
                    },
                    onSearchClick = {
                        salesItemsViewModel.loadData(salesViewModel::updateTotal)
                        keyboardController?.hide()
                    },
                )
                BodyList(
                    modifier = Modifier
                        .weight(1f)
                        .padding(ConstantPaddings.BODY_HORIZONTAL),
                    isRefreshing = state.isLoading,
                    onRefresh = {
                        salesItemsViewModel.loadData(salesViewModel::updateTotal)
                    },
                    items = state.list,
                    onItemClick = { salesBillItem ->
                        onAddButtonClick(salesBillItem.id!!, true, getSalesObject())
                    },
                    onDeleteClick = { salesBillItem ->
                        selectedId = salesBillItem.id!!
                        showDeleteDialog = true
                    },
                )
            }

            AppAddButton(
                text = "Add Item",
            ) {
                onAddButtonClick(0L, false, getSalesObject())
            }
        }
    }
}

@Composable
private fun SalesBottomPanel(
    totalItems: Int,
    totalQty: Double,
    totalCrtn: Int,
    totalItemDisc: Double,
    total: Double,
    print: Boolean,
    onPrintChange: (Boolean) -> Unit,
    showTempClose: Boolean,
    showPost: Boolean,
    isSaving: Boolean,
    isPosting: Boolean,
    onTempClose: () -> Unit,
    onPost: () -> Unit,
) {
    val buttonShape = RoundedCornerShape(12.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ConstantPaddings.BODY_HORIZONTAL)
                .padding(vertical = 12.dp)
        ) {
            // Summary & Print
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BillSummary(
                    modifier = Modifier
                        .weight(1f),
                    totalItems = totalItems,
                    totalQty = totalQty,
                    totalCrtn = totalCrtn,
                    totalItemDisc = totalItemDisc,
                )

//                if (HP.appSettings.onlinePrints == true && HP.userRights.onlinePrints == true) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Print bill",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.width(4.dp))
                Switch(
                    checked = print,
                    onCheckedChange = onPrintChange,
                    modifier = Modifier
                        .scale(.75f)
                        .size(width = 44.dp, height = 32.dp),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surface,
                        uncheckedBorderColor = MaterialTheme.colorScheme.onSurface,
                    )
                )
//                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceDim.copy(0.6f))
            Spacer(Modifier.height(10.dp))

            // Total
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    modifier = Modifier
                        .weight(1f),
                    text = "Rs. ${HP.formatDecimal(total, addComma = true)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showTempClose) {
                    Box(
                        modifier = Modifier
                            .weight(0.36f)
                            .height(52.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSaving) {
                            AppCircularProgressIndicator()
                        } else {
                            OutlinedButton(
                                modifier = Modifier
                                    .fillMaxSize(),
                                onClick = onTempClose,
                                shape = buttonShape,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) {
                                Text(
                                    text = "Temp Close",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                if (showPost) {
                    Box(
                        modifier = Modifier
                            .weight(0.64f)
                            .height(52.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isPosting) {
                            AppCircularProgressIndicator()
                        } else {
                            Button(
                                modifier = Modifier
                                    .fillMaxSize(),
                                onClick = onPost,
                                shape = buttonShape,
                            ) {
                                Text(
                                    text = "Post Bill",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Wraps to a second line when the values do not fit beside the print switch
@Composable
private fun BillSummary(
    modifier: Modifier = Modifier,
    totalItems: Int,
    totalQty: Double,
    totalCrtn: Int,
    totalItemDisc: Double,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
//        SummaryValue(label = "Items: ", value = totalItems.toString())
        SummaryValue(label = "Qty: ", value = HP.formatDecimal(totalQty))
        if (HP.settings.saleCartons == true) {
            SummaryValue(label = "Crtn: ", value = totalCrtn.toString())
        }
        SummaryValue(label = "Disc: ", value = HP.formatDecimal(totalItemDisc))
    }
}

@Composable
private fun SummaryValue(label: String, value: String) {
    Row {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface.copy(0.6f),
            fontSize = 13.sp,
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    items: List<SalesBillItems>,
    onItemClick: (SalesBillItems) -> Unit,
    onDeleteClick: (SalesBillItems) -> Unit,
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
                onDeleteClick = {
                    onDeleteClick(item)
                },
            )
        }
    }
}
