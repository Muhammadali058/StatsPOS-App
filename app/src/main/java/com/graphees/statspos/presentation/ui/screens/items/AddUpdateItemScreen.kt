package com.graphees.statspos.presentation.ui.screens.items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.barcode.BarcodeScannerDialog
import com.graphees.statspos.presentation.ui.components.images.UploadImageView
import com.graphees.statspos.presentation.ui.components.others.AddIcon
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppIconButton
import com.graphees.statspos.presentation.ui.components.others.AppSaveButton
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.AppSwitch
import com.graphees.statspos.presentation.ui.components.others.AppText
import com.graphees.statspos.presentation.ui.components.others.CalculatorTB
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.DateTextbox
import com.graphees.statspos.presentation.ui.components.others.DiscountTextbox
import com.graphees.statspos.presentation.ui.components.others.Dropdown
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ExpandableSection
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.PlaceHolder
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.SmallButton
import com.graphees.statspos.presentation.ui.components.others.SubDropdown
import com.graphees.statspos.presentation.ui.components.others.TextboxOutlined
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.accounts.vendors.AddUpdateVendorScreen
import com.graphees.statspos.presentation.ui.screens.items.categories.AddUpdateCategoryScreen
import com.graphees.statspos.presentation.ui.screens.items.categories.AddUpdateSubCategoryScreen
import com.graphees.statspos.presentation.ui.screens.items.linked_items.AddUpdateLinkedItemScreen
import com.graphees.statspos.presentation.ui.screens.items.linked_items.LinkedItemsScreen
import com.graphees.statspos.presentation.ui.screens.items.sub_barcodes.AddUpdateSubBarcodeScreen
import com.graphees.statspos.presentation.ui.screens.items.sub_barcodes.SubBarcodesScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.HelpScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.PaymentScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.UpgradeToPremiumBottomSheet
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.items.AddUpdateItemViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import java.time.LocalDate

private sealed class Routes : NavKey {
    @Serializable
    data object Home : Routes()

    @Serializable
    data class LinkedItems(val itemId: Long, val crtnSize: Int) : Routes()

    @Serializable
    data class AddUpdateLinkedItem(
        val updateId: Long,
        val isUpdate: Boolean,
        val itemId: Long,
        val crtnSize: Int
    ) :
        Routes()

    @Serializable
    data class SubBarcodes(val itemId: Long) : Routes()

    @Serializable
    data class AddUpdateSubBarcode(val updateId: Long, val isUpdate: Boolean, val itemId: Long) :
        Routes()

    @Serializable
    data object AddCategory : Routes()

    @Serializable
    data class AddSubCategory(val categoryId: Long) : Routes()

    @Serializable
    data object AddVendor : Routes()

    @Serializable
    data object SearchItem : Routes()

    @Serializable
    data object Payment : Routes()

    @Serializable
    data object Help : Routes()

}

@Composable
fun AddUpdateItemScreen(
    sharedViewModel: SharedViewModel,
    updateId: Long = 0,
    isUpdate: Boolean = false,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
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
                    updateId = updateId,
                    isUpdate = isUpdate,
                    onBack = {
                        onBack()
                    },
                    onLinkedItemsClick = { crtnSize ->
                        navigate(Routes.LinkedItems(itemId = updateId, crtnSize = crtnSize))
                    },
                    onSubBarcodesClick = {
                        navigate(Routes.SubBarcodes(itemId = updateId))
                    },
                    onAddCategoryClick = {
                        navigate(Routes.AddCategory)
                    },
                    onAddSubCategoryClick = { categoryId ->
                        navigate(Routes.AddSubCategory(categoryId))
                    },
                    onAddVendorClick = {
                        navigate(Routes.AddVendor)
                    },
                    onUpgradeClick = {
                        navigate(Routes.Payment)
                    },
                    onHelpClick = {
                        navigate(Routes.Help)
                    },
                )
            }
            entry<Routes.LinkedItems> { key ->
                LinkedItemsScreen(
                    sharedViewModel = sharedViewModel,
                    itemId = key.itemId,
                    crtnSize = key.crtnSize,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    onAddButtonClick = { updateId, isUpdate, itemId, crtnSize ->
                        navigate(Routes.AddUpdateLinkedItem(updateId, isUpdate, itemId, crtnSize))
                    }
                )
            }
            entry<Routes.AddUpdateLinkedItem> { key ->
                AddUpdateLinkedItemScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    itemId = key.itemId,
                    crtnSize = key.crtnSize,
                    onSearchItemClick = {
                        navigate(Routes.SearchItem)
                    },
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.SubBarcodes> { key ->
                SubBarcodesScreen(
                    sharedViewModel = sharedViewModel,
                    itemId = key.itemId,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    onAddButtonClick = { updateId, isUpdate, itemId ->
                        navigate(Routes.AddUpdateSubBarcode(updateId, isUpdate, itemId))
                    }
                )
            }
            entry<Routes.AddUpdateSubBarcode> { key ->
                AddUpdateSubBarcodeScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    itemId = key.itemId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.AddCategory> { key ->
                AddUpdateCategoryScreen (
                    sharedViewModel = sharedViewModel,
                    updateId = 0L,
                    isUpdate = false,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.AddSubCategory> { key ->
                AddUpdateSubCategoryScreen (
                    sharedViewModel = sharedViewModel,
                    updateId = 0L,
                    isUpdate = false,
                    categoryId = key.categoryId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.AddVendor> { key ->
                AddUpdateVendorScreen (
                    sharedViewModel = sharedViewModel,
                    updateId = 0L,
                    isUpdate = false,
                    onUpgradeClick = {
                        navigate(Routes.Payment)
                    },
                    onHelpClick = {
                        navigate(Routes.Help)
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
            entry<Routes.Payment> {
                PaymentScreen(
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.Help> {
                HelpScreen(
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
        }
    )
}

@Composable
private fun Home(
    sharedViewModel: SharedViewModel,
    updateId: Long,
    isUpdate: Boolean,
    onBack: () -> Unit,
    onLinkedItemsClick: (Int) -> Unit,
    onSubBarcodesClick: () -> Unit,
    onAddCategoryClick: () -> Unit,
    onAddSubCategoryClick: (Long) -> Unit,
    onAddVendorClick: () -> Unit,
    onUpgradeClick: () -> Unit,
    onHelpClick: () -> Unit,
) {
    val context = LocalContext.current

    fun goBackWithResult() {
        sharedViewModel.notifyDataChanged()
        onBack()
    }

    val viewModel = hiltViewModel<AddUpdateItemViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    val itemnameFocusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()
    var showUpgradeToPremiumSheet by remember { mutableStateOf(false) }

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
                isUpdate = isUpdate,
                updateId = updateId
            )

            if (isUpdate) {
                viewModel.editData(updateId)
            }

            viewModel.setHasLoadedOnce(true)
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

    if (showDeleteDialog) {
        ConfirmDialog(
            text = "Are you sure to delete this item",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteData(updateId) {
                    context.showToast("Item deleted successfully")
                    goBackWithResult()
                }
            }
        )
    }

    if (showPasswordDialog) {
        PasswordDialog(
            passwordFor = PasswordFor.DELETE_ITEM,
            onDismiss = {
                showPasswordDialog = false
            },
            onConfirm = {
                showPasswordDialog = false
                viewModel.deleteData(updateId) {
                    context.showToast("Item deleted successfully")
                    goBackWithResult()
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

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                title = if (isUpdate) "Update Item" else "Add Item",
                actions = {
                    Row {
                        if (isUpdate) {
//                            if (HP.userRights.deleteAnything == true) {
//                                IconButton(onClick = {
//                                    if (HP.passwords.useDeleteItem == true) {
//                                        showPasswordDialog = true
//                                    } else {
//                                        showDeleteDialog = true
//                                    }
//                                }) {
//                                    AppIcon(
//                                        icon = Icons.Default.Delete,
//                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                                    )
//                                }
//                            }

                            IconButton(
                                onClick = {
                                    onLinkedItemsClick(HP.getIntValue(state.crtnSize))
                                }
                            ) {
                                AppIcon(
                                    icon = R.drawable.linked,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    size = 20.dp,
                                )
                            }

                            IconButton(
                                onClick = {
                                    onSubBarcodesClick()
                                }
                            ) {
                                AppIcon(
                                    icon = R.drawable.sub,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    size = 20.dp,
                                )
                            }

//                            IconButton(
//                                onClick = {
//                                    menuExpanded = true
//                                }
//                            ) {
//                                AppIcon(
//                                    icon = Icons.Default.MoreVert,
//                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                                )
//                            }
//
//                            AppDropdownMenu(
//                                expanded = menuExpanded,
//                                onDismissRequest = { menuExpanded = false },
//                                modifier = Modifier
//                                    .width(200.dp),
//                            ) {
//                                DropdownItem(
//                                    text = "Linked Items",
//                                    icon = {
//                                        AppIcon(R.drawable.linked, size = 20.dp)
//                                    },
//                                    onClick = {
//                                        menuExpanded = false
//                                        onLinkedItemsClick(HP.getIntValue(state.crtnSize))
//                                    }
//                                )
//                                DropdownItem(
//                                    text = "Sub Barcodes",
//                                    icon = {
//                                        AppIcon(R.drawable.sub, size = 20.dp)
//                                    },
//                                    onClick = {
//                                        menuExpanded = false
//                                        onSubBarcodesClick()
//                                    }
//                                )
//                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surface)
//                .padding(ConstantPaddings.BODY_HORIZONTAL)
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .imePadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(12.dp))
                    Basic(
                        itemnameFocusRequester = itemnameFocusRequester,
                        barcode = state.barcode,
                        itemname = state.itemname,
                        urduname = state.urduname,
                        cost = state.cost,
                        retail = state.retail,
                        wholesale = state.wholesale,
                        rate3 = state.rate3,
                        rate4 = state.rate4,
                        crtnRate = state.crtnRate,
                        crtnSize = state.crtnSize,

                        onBarcodeChange = viewModel::onBarcodeChange,
                        onItemnameChange = viewModel::onItemnameChange,
                        onUrdunameChange = viewModel::onUrdunameChange,
                        onCostChange = viewModel::onCostChange,
                        onRetailChange = viewModel::onRetailChange,
                        onWholesaleChange = viewModel::onWholesaleChange,
                        onRate3Change = viewModel::onRate3Change,
                        onRate4Change = viewModel::onRate4Change,
                        onCrtnRateChange = viewModel::onCrtnRateChange,
                        onCrtnSizeChange = viewModel::onCrtnSizeChange,
                        onGenerateBarcode = {
                            viewModel.getBarcode { barcode ->
                                viewModel.onBarcodeChange(barcode)
                                itemnameFocusRequester.requestFocus()
                            }
                        },
                        onGenerateUrduname = {
                            viewModel.getUrduname { urduname ->
                                viewModel.onUrdunameChange(urduname)
                            }
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                    RefCodeAndMP(
                        refCode = state.refCode,
                        marketPrice = state.marketPrice,
                        onRefCodeChange = viewModel::onRefCodeChange,
                        onMarketPriceChange = viewModel::onMarketPriceChange,
                    )
                    Spacer(Modifier.height(12.dp))
                    CategoryAndVendor(
                        categoryName = state.categoryName,
                        subCategoryName = state.subCategoryName,
                        vendorName = state.vendorName,
                        categoryId = state.categoryId,
                        onCategoryNameChange = viewModel::onCategoryNameChange,
                        onSubCategoryNameChange = viewModel::onSubCategoryNameChange,
                        onVendorNameChange = viewModel::onVendorNameChange,
                        onCategoryIdChange = viewModel::onCategoryIdChange,
                        onSubCategoryIdChange = viewModel::onSubCategoryIdChange,
                        onVendorIdChange = viewModel::onVendorIdChange,
                        onAddCategoryClick = onAddCategoryClick,
                        onAddSubCategoryClick = {
                            if (state.categoryId == 0L) {
                                viewModel.onEvent(UiEvent.ShowSnackbar("Please select category"))
                            } else {
                                onAddSubCategoryClick(state.categoryId)
                            }
                        },
                        onAddVendorClick = onAddVendorClick,
                    )
                    Spacer(Modifier.height(12.dp))
                    Stock(
                        stockWarningMin = state.stockWarningMin,
                        stockWarningMax = state.stockWarningMax,
                        maxSalePcs = state.maxSalePcs,
                        maxSaleCrtn = state.maxSaleCrtn,
                        openingStockPcs = state.openingStockPcs,
                        openingStockCrtn = state.openingStockCrtn,
                        currentStockPcs = state.currentStockPcs,
                        currentStockCrtn = state.currentStockCrtn,

                        onStockWarningMinChange = viewModel::onStockWarningMinChange,
                        onStockWarningMaxChange = viewModel::onStockWarningMaxChange,
                        onMaxSalePcsChange = viewModel::onMaxSalePcsChange,
                        onMaxSaleCrtnChange = viewModel::onMaxSaleCrtnChange,
                        onOpeningStockPcsChange = viewModel::onOpeningStockPcsChange,
                        onOpeningStockCrtnChange = viewModel::onOpeningStockCrtnChange,
                        onCurrentStockPcsChange = viewModel::onCurrentStockPcsChange,
                        onCurrentStockCrtnChange = viewModel::onCurrentStockCrtnChange,

                        openingStockPcsTBEnabled = state.openingStockPcsTBEnabled,
                        openingStockCrtnTBEnabled = state.openingStockCrtnTBEnabled,
                    )
                    Spacer(Modifier.height(12.dp))
                    DiscountExpiry(
                        expirable = state.expirable,
                        expiry = state.expiry,
                        expiryWarningDays = state.expiryWarningDays,
                        disc = state.disc,
                        isDiscRsPer = state.isDiscRsPer,
                        packing = state.packing,
                        location = state.location,

                        onExpirableChange = viewModel::onExpirableChange,
                        onExpiryChange = viewModel::onExpiryChange,
                        onDiscChange = viewModel::onDiscChange,
                        onIsDiscRsPerChange = viewModel::onIsDiscRsPerChange,
                        onPackingChange = viewModel::onPackingChange,
                        onLocationChange = viewModel::onLocationChange,
                        onExpiryWarningDaysChange = viewModel::onExpiryWarningDaysChange,
                    )
                    Spacer(Modifier.height(12.dp))
                    Others(
                        changeable = state.changeable,
                        repeatable = state.repeatable,
                        lockPcs = state.lockPcs,
                        lockCrtn = state.lockCrtn,
                        button = state.button,
                        searchable = state.searchable,
                        saleUnderStock = state.saleUnderStock,

                        onChangeableChange = viewModel::onChangeableChange,
                        onRepeatableChange = viewModel::onRepeatableChange,
                        onLockPcsChange = viewModel::onLockPcsChange,
                        onLockCrtnChange = viewModel::onLockCrtnChange,
                        onButtonChange = viewModel::onButtonChange,
                        onSearchAbleChange = viewModel::onSearchableChange,
                        onSaleUnderStockChange = viewModel::onSaleUnderStockChange,
                    )
                    Spacer(Modifier.height(12.dp))
                    ImageExpandable(
                        isUploadingImage = state.isUploadingImage,
                        imageUrl = state.imageUrl,
                        onImageUrlChange = {
                            viewModel.uploadImage(it)
                        },
                        onClear = viewModel::deleteImage,
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Box(
                    modifier = Modifier
                        .windowInsetsPadding(
                            WindowInsets.navigationBars
                                .union(WindowInsets.ime)
                        )
                        .padding(ConstantPaddings.BODY_HORIZONTAL)
                        .padding(bottom = 8.dp)
                ) {
                    if (state.isSaving) {
                        AppCircularProgressIndicator()
                    } else {
                        AppSaveButton {
                            viewModel.insertOrUpdateData {
                                goBackWithResult()
                            }
                        }
                    }
                }
            }

            if (state.isLoading) {
                ProgressBarLayout()
            }
        }

    }
}

@Composable
private fun Basic(
    itemnameFocusRequester: FocusRequester? = null,
    barcode: String,
    itemname: String,
    urduname: String,
    cost: String,
    retail: String,
    wholesale: String,
    rate3: String,
    rate4: String,
    crtnRate: String,
    crtnSize: String,

    onBarcodeChange: (String) -> Unit,
    onItemnameChange: (String) -> Unit,
    onUrdunameChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onRetailChange: (String) -> Unit,
    onWholesaleChange: (String) -> Unit,
    onRate3Change: (String) -> Unit,
    onRate4Change: (String) -> Unit,
    onCrtnRateChange: (String) -> Unit,
    onCrtnSizeChange: (String) -> Unit,
    onGenerateBarcode: () -> Unit,
    onGenerateUrduname: () -> Unit,
) {
    var showBarcodeScanner by remember { mutableStateOf(false) }
    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = {
                showBarcodeScanner = false
            },
            onScanned = { barcode ->
                onBarcodeChange(barcode)
                showBarcodeScanner = false
            }
        )
    }

    Column(
        modifier = Modifier
            .padding(ConstantPaddings.BODY_HORIZONTAL)
    ) {
        TextboxOutlined(
            value = barcode,
            onValueChange = onBarcodeChange,
            modifier = Modifier
                .fillMaxWidth(),
            trailingIcon = {
                AppIconButton(
                    icon = R.drawable.update,
                    onClick = {
                        onGenerateBarcode()
                    },
                    size = 18.dp,
                    buttonSize = 30.dp,
                )
            },
            leadingIcon = {
                AppIconButton(
                    icon = R.drawable.ic_barcode,
                    onClick = { showBarcodeScanner = true },
                )
            },
            label = {
                Text("Barcode")
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
//            keyboardActions = KeyboardActions(
//                onGo = {
//                    onGenerateBarcode()
//                }
//            )
        )
        TextboxOutlined(
            value = itemname,
            onValueChange = onItemnameChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Itemname")
            },
            focusRequester = itemnameFocusRequester,
        )
        TextboxOutlined(
            value = urduname,
            onValueChange = onUrdunameChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Urduname")
            },
            textStyle = TextStyle(
                textDirection = TextDirection.Rtl
            ),
            leadingIcon = {
                AppIconButton(
                    icon = R.drawable.update,
                    onClick = {
                        onGenerateUrduname()
                    },
                    size = 18.dp,
                    buttonSize = 30.dp,
                )
            }
        )

        // Cost & Market Price
        Row {
            CalculatorTB(
                value = cost,
                onValueChange = onCostChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text("Cost")
                },
            )
        }

        // Retail & Wholesale
        Row {
            if (HP.settings.fourRateSystem == true) {
                CalculatorTB(
                    value = retail,
                    onValueChange = onRetailChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(
                            text = if (HP.settings.fourRateSystem == true) "Rate 1" else "Retail"
                        )
                    }
                )
                Spacer(Modifier.width(8.dp))
                CalculatorTB(
                    value = wholesale,
                    onValueChange = onWholesaleChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(
                            text = if (HP.settings.fourRateSystem == true) "Rate 2" else "Wholesale"
                        )
                    }
                )
            } else {
                if (HP.settings.businessType == 3 || HP.settings.businessType == 1) {
                    CalculatorTB(
                        value = retail,
                        onValueChange = onRetailChange,
                        modifier = Modifier.weight(1f),
                        label = {
                            Text(
                                text = "Retail"
                            )
                        }
                    )
                }
                if (HP.settings.businessType == 3) {
                    Spacer(Modifier.width(8.dp))
                }
                if (HP.settings.businessType == 3 || HP.settings.businessType == 2) {
                    CalculatorTB(
                        value = wholesale,
                        onValueChange = onWholesaleChange,
                        modifier = Modifier.weight(1f),
                        label = {
                            Text(
                                text = "Wholesale"
                            )
                        }
                    )
                }
            }
        }

        // Rate3 & Rate4
        if (HP.settings.fourRateSystem == true) {
            Row {
                CalculatorTB(
                    value = rate3,
                    onValueChange = onRate3Change,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Rate 3")
                    }
                )
                Spacer(Modifier.width(8.dp))
                CalculatorTB(
                    value = rate4,
                    onValueChange = onRate4Change,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Rate 3")
                    }
                )
            }
        }

        // Carton Rate & PCS in Carton
        if (HP.settings.saleCartons == true) {
            Row {
                CalculatorTB(
                    value = crtnRate,
                    onValueChange = onCrtnRateChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Crtn Rate")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                )
                Spacer(Modifier.width(8.dp))
                TextboxOutlined(
                    value = crtnSize,
                    onValueChange = onCrtnSizeChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("PCS in Carton")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                )
            }
        }
    }
}

@Composable
private fun RefCodeAndMP(
    refCode: String,
    marketPrice: String,

    onRefCodeChange: (String) -> Unit,
    onMarketPriceChange: (String) -> Unit,
) {
    ExpandableSection(
        title = "Ref. & MP",
        icon = R.drawable.others,
        initiallyExpanded = false,
    ) {
        TextboxOutlined(
            value = refCode,
            onValueChange = onRefCodeChange,
            modifier = Modifier
                .fillMaxWidth(),
            label = {
                Text("Ref #")
            }
        )
        CalculatorTB(
            value = marketPrice,
            onValueChange = onMarketPriceChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Market Price")
            }
        )
    }
}

@Composable
private fun CategoryAndVendor(
    categoryName: String,
    subCategoryName: String,
    vendorName: String,
    categoryId: Long,
    onCategoryNameChange: (String) -> Unit,
    onSubCategoryNameChange: (String) -> Unit,
    onVendorNameChange: (String) -> Unit,
    onCategoryIdChange: (Long) -> Unit,
    onSubCategoryIdChange: (Long) -> Unit,
    onVendorIdChange: (Long) -> Unit,
    onAddCategoryClick: () -> Unit,
    onAddSubCategoryClick: () -> Unit,
    onAddVendorClick: () -> Unit,
) {
    ExpandableSection(
        title = "Category & Vendor",
        icon = R.drawable.categories1,
        initiallyExpanded = false,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f),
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
                    outlined = true,
                )
            }
            Spacer(Modifier.width(8.dp))
            AddIcon {
                onAddCategoryClick()
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f),
            ) {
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
                    outlined = true,
                )
            }
            Spacer(Modifier.width(8.dp))
            AddIcon {
                onAddSubCategoryClick()
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f),
            ) {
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
                    outlined = true,
                )
            }
            Spacer(Modifier.width(8.dp))
            AddIcon {
                onAddVendorClick()
            }
        }
    }
}

@Composable
private fun Stock(
    stockWarningMin: String,
    stockWarningMax: String,
    maxSalePcs: String,
    maxSaleCrtn: String,
    openingStockPcs: String,
    openingStockCrtn: String,
    currentStockPcs: String,
    currentStockCrtn: String,

    onStockWarningMinChange: (String) -> Unit,
    onStockWarningMaxChange: (String) -> Unit,
    onMaxSalePcsChange: (String) -> Unit,
    onMaxSaleCrtnChange: (String) -> Unit,
    onOpeningStockPcsChange: (String) -> Unit,
    onOpeningStockCrtnChange: (String) -> Unit,
    onCurrentStockPcsChange: (String) -> Unit,
    onCurrentStockCrtnChange: (String) -> Unit,

    openingStockPcsTBEnabled: Boolean,
    openingStockCrtnTBEnabled: Boolean,
) {
    ExpandableSection(
        title = "Stock & Inventory",
        icon = R.drawable.inventory1,
        initiallyExpanded = false,
    ) {
        // Stock Warning Min & Max
        AppText(
            text = "Stock Warning",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Row {
            TextboxOutlined(
                value = stockWarningMin,
                onValueChange = onStockWarningMinChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text("Min")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )
            Spacer(Modifier.width(8.dp))
            TextboxOutlined(
                value = stockWarningMax,
                onValueChange = onStockWarningMaxChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text("Max")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )
        }
        // Max Sale Stock PCS & Crtn
        AppText(
            text = "Max Sale Stock",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Row {
            TextboxOutlined(
                value = maxSalePcs,
                onValueChange = onMaxSalePcsChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text("PCS")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )
            if (HP.settings.saleCartons == true) {
                Spacer(Modifier.width(8.dp))
                TextboxOutlined(
                    value = maxSaleCrtn,
                    onValueChange = onMaxSaleCrtnChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Crtn")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )
            }
        }
        // Opening Stock
        AppText(
            text = "Opening Stock",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Row {
            TextboxOutlined(
                value = openingStockPcs,
                onValueChange = onOpeningStockPcsChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text("PCS")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                enabled = openingStockPcsTBEnabled,
            )
            if (HP.settings.saleCartons == true) {
                Spacer(Modifier.width(8.dp))
                TextboxOutlined(
                    value = openingStockCrtn,
                    onValueChange = onOpeningStockCrtnChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Crtn")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    enabled = openingStockCrtnTBEnabled,
                )
            }
        }
        // Current Stock
        AppText(
            text = "Current Stock",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Row {
            TextboxOutlined(
                value = currentStockPcs,
                onValueChange = onCurrentStockPcsChange,
                modifier = Modifier.weight(1f),
                label = {
                    Text("PCS")
                },
                readOnly = true,
            )
            if (HP.settings.saleCartons == true) {
                Spacer(Modifier.width(8.dp))
                TextboxOutlined(
                    value = currentStockCrtn,
                    onValueChange = onCurrentStockCrtnChange,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text("Crtn")
                    },
                    readOnly = true,
                )
            }
        }
    }
}

@Composable
private fun DiscountExpiry(
    expirable: Boolean,
    expiry: LocalDate,
    expiryWarningDays: String,
    disc: String,
    isDiscRsPer: Boolean,
    packing: String,
    location: String,

    onExpirableChange: (Boolean) -> Unit,
    onExpiryChange: (LocalDate) -> Unit,
    onDiscChange: (String) -> Unit,
    onIsDiscRsPerChange: (Boolean) -> Unit,
    onPackingChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onExpiryWarningDaysChange: (String) -> Unit,
) {
    ExpandableSection(
        title = "Discount, Expiry, Location",
        icon = R.drawable.discount,
        initiallyExpanded = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppSwitch(
                    modifier = Modifier,
                    checked = expirable,
                    onCheckedChange = onExpirableChange,
                    label = "Expirable"
                )
                Row {
                    SmallButton(
                        "1"
                    ) {
                        val date = LocalDate.now().plusMonths(1)
                        onExpiryChange(date)
                    }
                    Spacer(Modifier.width(8.dp))
                    SmallButton(
                        "3"
                    ) {
                        val date = LocalDate.now().plusMonths(3)
                        onExpiryChange(date)
                    }
                    Spacer(Modifier.width(8.dp))
                    SmallButton(
                        "6"
                    ) {
                        val date = LocalDate.now().plusMonths(6)
                        onExpiryChange(date)
                    }
                    Spacer(Modifier.width(8.dp))
                    SmallButton(
                        "12"
                    ) {
                        val date = LocalDate.now().plusMonths(12)
                        onExpiryChange(date)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            DateTextbox(
                modifier = Modifier
                    .fillMaxWidth(),
                date = expiry,
                onDateChange = onExpiryChange,
                label = "Expiry"
            )
            if (expirable) {
                TextboxOutlined(
                    value = expiryWarningDays,
                    onValueChange = onExpiryWarningDaysChange,
                    modifier = Modifier
                        .fillMaxWidth(),
                    label = {
                        Text("Expiry Warning Days")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                )
            }
            DiscountTextbox(
                value = disc,
                onValueChange = onDiscChange,
                isDiscRsPer = isDiscRsPer,
                onIsDiscRsPerChange = onIsDiscRsPerChange,
                modifier = Modifier
                    .fillMaxWidth(),
            )
            TextboxOutlined(
                value = packing,
                onValueChange = onPackingChange,
                modifier = Modifier
                    .fillMaxWidth(),
                label = {
                    Text("Packing")
                },
            )
            TextboxOutlined(
                value = location,
                onValueChange = onLocationChange,
                modifier = Modifier
                    .fillMaxWidth(),
                label = {
                    Text("Location")
                },
            )
        }
    }
}

@Composable
private fun Others(
    changeable: Boolean,
    repeatable: Boolean,
    lockPcs: Boolean,
    lockCrtn: Boolean,
    button: Boolean,
    searchable: Boolean,
    saleUnderStock: Boolean,

    onChangeableChange: (Boolean) -> Unit,
    onRepeatableChange: (Boolean) -> Unit,
    onLockPcsChange: (Boolean) -> Unit,
    onLockCrtnChange: (Boolean) -> Unit,
    onButtonChange: (Boolean) -> Unit,
    onSearchAbleChange: (Boolean) -> Unit,
    onSaleUnderStockChange: (Boolean) -> Unit,
) {
    ExpandableSection(
        title = "Lock & Others",
        icon = R.drawable.others,
        initiallyExpanded = false,
    ) {
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = changeable,
                onCheckedChange = onChangeableChange,
                label = "Changeable"
            )
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = repeatable,
                onCheckedChange = onRepeatableChange,
                label = "Repeatable"
            )
        }
        Spacer(Modifier.height(16.dp))
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = lockPcs,
                onCheckedChange = onLockPcsChange,
                label = "Lock PCS"
            )
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = lockCrtn,
                onCheckedChange = onLockCrtnChange,
                label = "Lock CRTN"
            )
        }
        Spacer(Modifier.height(16.dp))
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = button,
                onCheckedChange = onButtonChange,
                label = "Button"
            )
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = searchable,
                onCheckedChange = onSearchAbleChange,
                label = "Searchable"
            )
        }
        Spacer(Modifier.height(16.dp))
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = saleUnderStock,
                onCheckedChange = onSaleUnderStockChange,
                label = "Sale Under Stock"
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ImageExpandable(
    isUploadingImage: Boolean,
    imageUrl: String,
    onImageUrlChange: (MultipartBody.Part) -> Unit,
    onClear: (String) -> Unit,
) {
    ExpandableSection(
        title = "Image",
        icon = R.drawable.image,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isUploadingImage) {
                AppCircularProgressIndicator()
            } else {
                UploadImageView(
                    imageUrl = imageUrl,
                    onImageUrlChange = onImageUrlChange,
                    onClear = onClear,
                )
            }
        }
    }
}