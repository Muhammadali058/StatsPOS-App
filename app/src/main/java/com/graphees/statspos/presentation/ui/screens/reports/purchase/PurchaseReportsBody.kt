package com.graphees.statspos.presentation.ui.screens.reports.purchase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.reports.SummaryReport
import com.graphees.statspos.domain.models.reports.TotalReport
import com.graphees.statspos.domain.models.reports.purchase.PurchaseBillWiseReport
import com.graphees.statspos.domain.models.reports.purchase.PurchaseItemsReport
import com.graphees.statspos.presentation.ui.components.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.BarcodeScannerDialog
import com.graphees.statspos.presentation.ui.components.BottomSheet
import com.graphees.statspos.presentation.ui.components.ComboBox
import com.graphees.statspos.presentation.ui.components.Dropdown
import com.graphees.statspos.presentation.ui.components.ErrorDialog
import com.graphees.statspos.presentation.ui.components.PlaceHolder
import com.graphees.statspos.presentation.ui.components.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.ReportCard
import com.graphees.statspos.presentation.ui.components.ShowReportIcon
import com.graphees.statspos.presentation.ui.components.SubDropdown
import com.graphees.statspos.presentation.ui.components.TrendChart
import com.graphees.statspos.presentation.ui.screens.reports.ReportButtons
import com.graphees.statspos.presentation.ui.screens.reports.ReportsDateBox
import com.graphees.statspos.presentation.ui.screens.reports.ReportsItemnameBox
import com.graphees.statspos.presentation.ui.screens.reports.TodayPurchase
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.reports.PurchaseReportsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseReportsBody(
    sharedViewModel: SharedViewModel,
    onSearchItemClick: () -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val viewModel = hiltViewModel<PurchaseReportsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var showBottomSheet by remember { mutableStateOf(false) }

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

    // For search item
    val sharedViewModelState by sharedViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(sharedViewModelState.dataChanged) {
        if (sharedViewModelState.dataChanged) {
            val item = sharedViewModelState.item
            item?.run {
                viewModel.onItemnameChange(itemname!!)
                viewModel.getItem(itemname!!)
                sharedViewModel.consumeDataChanged()
            }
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

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = {
                showBarcodeScanner = false
            },
            onScanned = {
                viewModel.onItemnameChange(it)
                viewModel.getItem(it)

                showBarcodeScanner = false
            }
        )
    }

    fun showBillWiseReport(
        purchaseBillWiseReport: List<PurchaseBillWiseReport>,
        totalReport: TotalReport
    ) {
        val file = purchaseBillWiseReport(
            context = context,
            fromDate = HP.getFormatedDate(state.fromDate),
            toDate = HP.getFormatedDate(state.toDate),
            billWiseReport = purchaseBillWiseReport,
            totalReport = totalReport,
        )

        openPdf(context, file)
    }

    fun showItemsReport(
        purchaseItemsReport: List<PurchaseItemsReport>,
        totalReport: TotalReport
    ) {
        if (state.sum) {
            val file = purchaseItemsSumReport(
                context = context,
                fromDate = HP.getFormatedDate(state.fromDate),
                toDate = HP.getFormatedDate(state.toDate),
                itemsReport = purchaseItemsReport,
                totalReport = totalReport,
            )

            openPdf(context, file)
        } else {
            val file = purchaseItemsReport(
                context = context,
                fromDate = HP.getFormatedDate(state.fromDate),
                toDate = HP.getFormatedDate(state.toDate),
                itemsReport = purchaseItemsReport,
                totalReport = totalReport,
            )

            openPdf(context, file)
        }
    }

    fun showSummaryReport(
        summaryReport: List<SummaryReport>,
        totalReport: TotalReport
    ) {
        val file = purchaseSummaryReport(
            context = context,
            fromDate = HP.getFormatedDate(state.fromDate),
            toDate = HP.getFormatedDate(state.toDate),
            summaryReport = summaryReport,
            totalReport = totalReport,
        )

        openPdf(context, file)
    }

    Scaffold(
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        },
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
                },
            ) {
                ComboBox(
                    modifier = Modifier
                        .fillMaxWidth(),
                    items = HP.purchaseType,
                    selectedItem = state.purchaseType,
                    onItemSelected = { item ->
                        viewModel.onPurchaseTypeChange(item)
                    },
                    label = {
                        Text(text = "Purchase Type")
                    },
                    addNone = true,
                    noneText = "Both",
                    outlined = true,
                )
                ComboBox(
                    modifier = Modifier
                        .fillMaxWidth(),
                    items = HP.purchaseOn,
                    selectedItem = state.purchaseOn,
                    onItemSelected = { item ->
                        viewModel.onPurchaseOnChange(item)
                    },
                    label = {
                        Text(text = "Purchase On")
                    },
                    addNone = true,
                    noneText = "Both",
                    outlined = true,
                )
                ComboBox(
                    modifier = Modifier
                        .fillMaxWidth(),
                    items = HP.mop,
                    selectedItem = state.mop,
                    onItemSelected = { item ->
                        viewModel.onMOPChange(item)
                    },
                    label = {
                        Text(text = "M.O.P")
                    },
                    addNone = true,
                    noneText = "Both",
                    outlined = true,
                )

                Button(onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showBottomSheet = false
                        }
                    }
                }) {
                    Text("OK")
                }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                ReportsDateBox(
                    fromDate = state.fromDate,
                    toDate = state.toDate,
                    onFromDateChange = viewModel::onFromDateChange,
                    onToDateChange = viewModel::onToDateChange,
                    onFilterClick = {
                        showBottomSheet = true
                    },
                )

                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(ConstantPaddings.BODY_HORIZONTAL)
                        .imePadding(),
                ) {
//                    Spacer(Modifier.height(12.dp))
//                    TodayPurchase(
//                        cashPurchase = state.mainReport.cashPurchase,
//                        creditPurchase = state.mainReport.creditPurchase,
//                        purchaseReturns = state.mainReport.purchaseReturns,
//                        totalPurchase = state.mainReport.totalPurchase,
//                        totalPurchaseBills = state.mainReport.totalPurchaseBills,
//                    )
                    Spacer(Modifier.height(12.dp))
                    TrendChart(
                        chartFor = "Purchase",
                        chartReport = state.chartReport,
                        chartDuration = state.chartDuration,
                        onChartDurationChange = viewModel::onChartDurationChange
                    )
                    Spacer(Modifier.height(12.dp))
                    ReportCard(
                        heading = "Detailed Reports",
                        subHeading = "Save & share pdf reports",
                        content = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp)
                            ) {
                                ReportButtons(
                                    onTotalBillsClick = {
                                        viewModel.onTotalBillsClick(
                                            onSuccess = { purchaseBillWiseReport, totalReport ->
                                                showBillWiseReport(purchaseBillWiseReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onTotalItemsClick = {
                                        viewModel.onTotalItemsClick { salesItemsReport, totalReport ->
                                            showItemsReport(salesItemsReport, totalReport)
                                        }
                                    },
                                    onFilterReportClick = {
                                        viewModel.onFilterClick { salesItemsReport, totalReport ->
                                            showItemsReport(salesItemsReport, totalReport)
                                        }
                                    },
                                )
                                Spacer(Modifier.height(6.dp))
                                Dropdowns(
                                    categoryName = state.categoryName,
                                    subCategoryName = state.subCategoryName,
                                    categoryId = state.categoryId,
                                    vendorName = state.vendorName,
                                    accountCategoryName = state.accountCategoryName,
                                    warehouseName = state.warehouseName,
                                    supplierName = state.supplierName,
                                    username = state.username,
                                    onCategoryNameChange = viewModel::onCategoryNameChange,
                                    onSubCategoryNameChange = viewModel::onSubCategoryNameChange,
                                    onVendorNameChange = viewModel::onVendorNameChange,
                                    onAccountCategoryNameChange = viewModel::onAccountCategoryNameChange,
                                    onWarehouseNameChange = viewModel::onWarehouseNameChange,
                                    onSupplierNameChange = viewModel::onSupplierNameChange,
                                    onUsernameChange = viewModel::onUsernameChange,
                                    onCategoryIdChange = viewModel::onCategoryIdChange,
                                    onSubCategoryIdChange = viewModel::onSubCategoryIdChange,
                                    onVendorIdChange = viewModel::onVendorIdChange,
                                    onAccountCategoryIdChange = viewModel::onAccountCategoryIdChange,
                                    onWarehouseIdChange = viewModel::onWarehouseIdChange,
                                    onSupplierIdChange = viewModel::onSupplierIdChange,
                                    onUserIdChange = viewModel::onUserIdChange,
                                    onCategoryClick = {
                                        viewModel.onCategoryClick(
                                            onSuccess = { purchaseItemsReport, totalReport ->
                                                showItemsReport(purchaseItemsReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onSubCategoryClick = {
                                        viewModel.onSubCategoryClick (
                                            onSuccess = { purchaseItemsReport, totalReport ->
                                                showItemsReport(purchaseItemsReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onVendorClick = {
                                        viewModel.onVendorClick(
                                            onSuccess = { purchaseBillWiseReport, totalReport ->
                                                showBillWiseReport(purchaseBillWiseReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onAccountCategoryClick = {
                                        viewModel.onAccountCategoryClick (
                                            onSuccess = { purchaseBillWiseReport, totalReport ->
                                                showBillWiseReport(purchaseBillWiseReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onWarehouseClick = {
                                        viewModel.onWarehouseClick(
                                            onSuccess = { purchaseBillWiseReport, totalReport ->
                                                showBillWiseReport(purchaseBillWiseReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onSupplierClick = {
                                        viewModel.onSupplierClick(
                                            onSuccess = { purchaseBillWiseReport, totalReport ->
                                                showBillWiseReport(purchaseBillWiseReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onUserClick = {
                                        viewModel.onUserClick(
                                            onSuccess = { purchaseBillWiseReport, totalReport ->
                                                showBillWiseReport(purchaseBillWiseReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                )
                                ReportsItemnameBox(
                                    value = state.itemname,
                                    onValueChange = viewModel::onItemnameChange,
                                    onItemSelected = {
                                        viewModel.getItem(it)
                                        keyboardController?.hide()
                                    },
                                    onSearchClick = {
                                        viewModel.getItem(it)
                                        keyboardController?.hide()
                                    },
                                    onEndIconClick = {
//                                        viewModel.onItemnameChange("")
                                        viewModel.onItemClick(
                                            onSuccess = { purchaseItemsReport, totalReport ->
                                                showItemsReport(purchaseItemsReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    onBarcodeClick = {
                                        showBarcodeScanner = true
                                    },
                                    onSearchItemClick = onSearchItemClick,
                                    onItemClick = {
                                        viewModel.onItemClick(
                                            onSuccess = { purchaseItemsReport, totalReport ->
                                                showItemsReport(purchaseItemsReport, totalReport)
                                            },
                                            onSummary = { summaryReport, totalReport ->
                                                showSummaryReport(summaryReport, totalReport)
                                            }
                                        )
                                    },
                                    sum = state.sum,
                                    onSumChange = viewModel::onSumChange,
                                    summary = state.summary,
                                    onSummaryChange = viewModel::onSummaryChange,
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }

            if (state.isLoading) {
                ProgressBarLayout()
            }
        }
    }
}

@Composable
private fun Dropdowns(
    categoryName: String,
    subCategoryName: String,
    categoryId: Long,
    vendorName: String,
    accountCategoryName: String,
    warehouseName: String,
    supplierName: String,
    username: String,
    onCategoryNameChange: (String) -> Unit,
    onSubCategoryNameChange: (String) -> Unit,
    onVendorNameChange: (String) -> Unit,
    onAccountCategoryNameChange: (String) -> Unit,
    onWarehouseNameChange: (String) -> Unit,
    onSupplierNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onCategoryIdChange: (Long) -> Unit,
    onSubCategoryIdChange: (Long) -> Unit,
    onVendorIdChange: (Long) -> Unit,
    onAccountCategoryIdChange: (Long) -> Unit,
    onWarehouseIdChange: (Long) -> Unit,
    onSupplierIdChange: (Long) -> Unit,
    onUserIdChange: (Long) -> Unit,
    onCategoryClick: () -> Unit,
    onSubCategoryClick: () -> Unit,
    onVendorClick: () -> Unit,
    onAccountCategoryClick: () -> Unit,
    onWarehouseClick: () -> Unit,
    onSupplierClick: () -> Unit,
    onUserClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Dropdown(
            value = categoryName,
            onValueChange = onCategoryNameChange,
            items = HP.categories,
            onItemSelected = { dropdownItem ->
                onCategoryIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Category")
            },
            placeholder = {
                PlaceHolder(text = "Category")
            },
            trailingIcon = {
                ShowReportIcon {
                    onCategoryClick()
                }
            },
            changeIdOnEmpty = true,
        )
        SubDropdown(
            value = subCategoryName,
            onValueChange = onSubCategoryNameChange,
            items = HP.subCategories,
            mainId = categoryId,
            onItemSelected = { dropdownItem ->
                onSubCategoryIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Sub-Category")
            },
            placeholder = {
                PlaceHolder(text = "Sub-Category")
            },
            trailingIcon = {
                ShowReportIcon {
                    onSubCategoryClick()
                }
            },
            changeIdOnEmpty = true,
        )
        Dropdown(
            value = vendorName,
            onValueChange = onVendorNameChange,
            items = HP.vendors,
            onItemSelected = { dropdownItem ->
                onVendorIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Vendor")
            },
            placeholder = {
                PlaceHolder(text = "Vendor")
            },
            trailingIcon = {
                ShowReportIcon {
                    onVendorClick()
                }
            },
            changeIdOnEmpty = true,
        )
        Dropdown(
            value = accountCategoryName,
            onValueChange = onAccountCategoryNameChange,
            items = HP.accountCategories,
            onItemSelected = { dropdownItem ->
                onAccountCategoryIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Vendor Category")
            },
            placeholder = {
                PlaceHolder(text = "Vendor Category")
            },
            trailingIcon = {
                ShowReportIcon {
                    onAccountCategoryClick()
                }
            },
            changeIdOnEmpty = true,
        )
        Dropdown(
            value = warehouseName,
            onValueChange = onWarehouseNameChange,
            items = HP.warehouses,
            onItemSelected = { dropdownItem ->
                onWarehouseIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Warehouse")
            },
            placeholder = {
                PlaceHolder(text = "Warehouse")
            },
            trailingIcon = {
                ShowReportIcon {
                    onWarehouseClick()
                }
            },
            changeIdOnEmpty = true,
        )
        Dropdown(
            value = supplierName,
            onValueChange = onSupplierNameChange,
            items = HP.suppliers,
            onItemSelected = { dropdownItem ->
                onSupplierIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Supplier")
            },
            placeholder = {
                PlaceHolder(text = "Supplier")
            },
            trailingIcon = {
                ShowReportIcon {
                    onSupplierClick()
                }
            },
            changeIdOnEmpty = true,
        )
        Dropdown(
            value = username,
            onValueChange = onUsernameChange,
            items = HP.users,
            onItemSelected = { dropdownItem ->
                onUserIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "User")
            },
            placeholder = {
                PlaceHolder(text = "User")
            },
            trailingIcon = {
                ShowReportIcon {
                    onUserClick()
                }
            },
            changeIdOnEmpty = true,
        )
    }
}
