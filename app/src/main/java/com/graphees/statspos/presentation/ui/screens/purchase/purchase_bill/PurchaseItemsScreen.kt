package com.graphees.statspos.presentation.ui.screens.purchase.purchase_bill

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.graphees.statspos.domain.models.purchase.Purchase
import com.graphees.statspos.domain.models.purchase.PurchaseBillItems
import com.graphees.statspos.domain.models.purchase.PurchaseBills
import com.graphees.statspos.presentation.ui.components.others.AppAddButton
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.BottomSheet
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.others.PurchaseBillItemCard
import com.graphees.statspos.presentation.ui.components.others.SearchBoxNew
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.items.SearchItemsScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.UpgradeToPremiumBottomSheet
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.purchase_bill.AddUpdatePurchaseViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.purchase_bill.PurchaseItemsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.SocketManager
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import kotlinx.serialization.Serializable
import kotlin.text.ifEmpty

private sealed class Routes : NavKey {
    @Serializable
    data object Home : Routes()

    @Serializable
    data class AddUpdatePurchaseItem(
        val updateId: Long,
        val isUpdate: Boolean,
        val purchase: Purchase
    ) :
        Routes()

    @Serializable
    data object SearchItem : Routes()

}

@Composable
fun PurchaseItemsScreen(
    sharedViewModel: SharedViewModel,
    invoiceId: Long = 0L,
    isPendingBill: Boolean = false,
    isPostedBill: Boolean = false,
    purchaseBill: PurchaseBills?,
    onBack: () -> Unit,
) {
    val purchaseViewModel = hiltViewModel<AddUpdatePurchaseViewModel>()
    val purchaseItemsViewModel = hiltViewModel<PurchaseItemsViewModel>()
    fun goBackWithResult() {
        onBack()
    }

    val backStack = rememberNavBackStack(Routes.Home)
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    // Edit data when update
    var hasLoadedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasLoadedOnce) {
            purchaseViewModel.updateInitialState(
                invoiceId = invoiceId,
                isPendingBill = isPendingBill,
                isPostedBill = isPostedBill,
                purchaseBill = purchaseBill,
            )

            purchaseItemsViewModel.updateInitialState(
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
                    purchaseViewModel = purchaseViewModel,
                    purchaseItemsViewModel = purchaseItemsViewModel,
                    invoiceId = invoiceId,
                    isPostedBill = isPostedBill,
                    onAddUpdatePurchaseItem = { updateId, isUpdate, purchase ->
                        navigate(Routes.AddUpdatePurchaseItem(updateId, isUpdate, purchase))
                    },
                    onBack = onBack,
                    goBackWithResult = {
                        goBackWithResult()
                    },
                )
            }
            entry<Routes.AddUpdatePurchaseItem> { key ->
                AddUpdatePurchaseItemScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    purchase = key.purchase,
                    onSearchItemClick = {
                        navigate(Routes.SearchItem)
                    },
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
    purchaseViewModel: AddUpdatePurchaseViewModel,
    purchaseItemsViewModel: PurchaseItemsViewModel,
    invoiceId: Long = 0L,
    isPostedBill: Boolean = false,
    onAddUpdatePurchaseItem: (Long, Boolean, Purchase) -> Unit,
    onBack: () -> Unit,
    goBackWithResult: () -> Unit,
) {
    val context = LocalContext.current
    val purchaseState by purchaseViewModel.state.collectAsStateWithLifecycle()
    val purchaseItemsState by purchaseItemsViewModel.state.collectAsStateWithLifecycle()
    val event by purchaseViewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showUpgradeToPremiumSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = purchaseViewModel::onEvent,
            onError = {
                showErrorDialog = true
            }
        )
    }

    // Edit data when update
    LaunchedEffect(Unit) {
        if (!purchaseState.hasLoadedOnce) {
            purchaseViewModel.editData(invoiceId) {
                purchaseViewModel.setHasLoadedOnce(true)
            }
        }
    }

    if (showErrorDialog) {
        ErrorDialog(
            error = purchaseState.error,
            onDismiss = {
                showErrorDialog = false

                if (purchaseState.error!!.contains("upgrade to premium", ignoreCase = true))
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
                purchaseViewModel.deleteData(invoiceId) {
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
            passwordFor = PasswordFor.DELETE_PURCHASE_BILL,
            onDismiss = {
                showPasswordDialog = false
            },
            onConfirm = {
                showPasswordDialog = false
                purchaseViewModel.deleteData(invoiceId) {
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

    fun printBill(id: Long) {
        if (HP.appSettings.onlinePrints == true && purchaseState.print) {
            SocketManager.printPurchaseBill(
                invoiceId = id,
                isPendingBill = false,
                billType = 1
            )
        }
    }

    if (showUpgradeToPremiumSheet) {
        UpgradeToPremiumBottomSheet(
            onDismiss = {
                showUpgradeToPremiumSheet = false
            },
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
//                title = "Total: ${HP.formatDecimal(purchaseState.total, mustDecimals = 1)}",
                title = purchaseState.vendorName.ifEmpty { "Vendor not selected" },
                subTitle = "Total items: ${purchaseItemsState.totalItems}",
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
                PurchaseVendorBottomSheet(
                    purchaseViewModel = purchaseViewModel,
                    onClick = {
                        showBottomSheet = false
                        purchaseViewModel.tempClose {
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
                if (purchaseState.hasLoadedOnce) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        PurchaseBillItemsBody(
                            sharedViewModel = sharedViewModel,
                            purchaseViewModel = purchaseViewModel,
                            purchaseItemsViewModel = purchaseItemsViewModel,
                            snackbarHostState = snackbarHostState,
                            onAddButtonClick = { updateId, isUpdated, sales ->
                                onAddUpdatePurchaseItem(updateId, isUpdated, sales)
                            },
                        )
                    }
                }

                // Summary, Total, Save & Post Buttons
                if (purchaseState.hasLoadedOnce) {
                    PurchaseBottomPanel(
                        totalItems = purchaseItemsState.totalItems,
                        totalQty = purchaseItemsState.totalQty,
                        totalCrtn = purchaseItemsState.totalCrtn,
                        total = purchaseState.total,
                        showTempClose = !isPostedBill,
                        showPost = purchaseItemsState.list.isNotEmpty(),
                        isSaving = purchaseState.isSaving,
                        isPosting = purchaseState.isPosting,
                        onTempClose = {
                            purchaseViewModel.tempClose {
                                sharedViewModel.notifyBillSaved()
                                onBack()
                            }
                        },
                        onPost = {
                            purchaseViewModel.postBill { id ->
                                sharedViewModel.notifyBillPosted()
                                sharedViewModel.refreshHomeScreen()
                                onBack()
                            }
                        },
                    )
                }
            }

            if (purchaseState.isLoading) {
                ProgressBarLayout()
            }
        }
    }
}


@Composable
private fun PurchaseBillItemsBody(
    sharedViewModel: SharedViewModel,
    purchaseViewModel: AddUpdatePurchaseViewModel,
    purchaseItemsViewModel: PurchaseItemsViewModel,
    snackbarHostState: SnackbarHostState,
    onAddButtonClick: (Long, Boolean, Purchase) -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val salesState by purchaseViewModel.state.collectAsStateWithLifecycle()
    val state by purchaseItemsViewModel.state.collectAsStateWithLifecycle()
    val event by purchaseItemsViewModel.event.collectAsState(UiEvent.Idle)
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedId by remember { mutableLongStateOf(0L) }
    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = purchaseItemsViewModel::onEvent,
            onError = {
                showErrorDialog = true
            }
        )
    }

    fun getPurchaseObject(): Purchase {
        val purchase = purchaseViewModel.getFormData()
        purchase.id = salesState.invoiceId
        purchase.isPostedBill = salesState.isPostedBill
        purchase.invoiceNo = salesState.invoiceNo
        purchase.totalItems = state.list.size
        return purchase
    }

    // Edit data when update
    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            purchaseItemsViewModel.loadData(purchaseViewModel::updateTotal) {
                if (purchaseItemsViewModel.state.value.list.isEmpty()) {
                    onAddButtonClick(0L, false, getPurchaseObject())
                }
            }
            purchaseItemsViewModel.setHasLoadedOnce(true)
        }
    }

    val sharedViewModelState by sharedViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(sharedViewModelState.dataChanged) {
        if (sharedViewModelState.dataChanged) {
            purchaseItemsViewModel.loadData(purchaseViewModel::updateTotal)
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
                purchaseItemsViewModel.deleteData(selectedId) {
                    purchaseItemsViewModel.loadData(purchaseViewModel::updateTotal)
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
                        purchaseItemsViewModel.onSearchChange(
                            it,
                            purchaseViewModel::updateTotal
                        )
                    },
                    onSearchClick = {
                        purchaseItemsViewModel.loadData(purchaseViewModel::updateTotal)
                        keyboardController?.hide()
                    },
                )
                BodyList(
                    modifier = Modifier
                        .weight(1f)
                        .padding(ConstantPaddings.BODY_HORIZONTAL),
                    isRefreshing = state.isLoading,
                    onRefresh = {
                        purchaseItemsViewModel.loadData(purchaseViewModel::updateTotal)
                    },
                    items = state.list,
                    onItemClick = { purchaseBillItem ->
                        onAddButtonClick(purchaseBillItem.id!!, true, getPurchaseObject())
                    },
                    onDeleteClick = { purchaseBillItem ->
                        selectedId = purchaseBillItem.id!!
                        showDeleteDialog = true
                    },
                )
            }

            AppAddButton(
                text = "Add Item",
            ) {
                onAddButtonClick(0L, false, getPurchaseObject())
            }
        }
    }
}

@Composable
private fun PurchaseBottomPanel(
    totalItems: Int,
    totalQty: Double,
    totalCrtn: Int,
    total: Double,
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
            // Summary
            BillSummary(
                modifier = Modifier
                    .fillMaxWidth(),
                totalItems = totalItems,
                totalQty = totalQty,
                totalCrtn = totalCrtn,
            )

            Spacer(Modifier.height(10.dp))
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

@Composable
private fun BillSummary(
    modifier: Modifier = Modifier,
    totalItems: Int,
    totalQty: Double,
    totalCrtn: Int,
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
    items: List<PurchaseBillItems>,
    onItemClick: (PurchaseBillItems) -> Unit,
    onDeleteClick: (PurchaseBillItems) -> Unit,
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
            PurchaseBillItemCard(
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
