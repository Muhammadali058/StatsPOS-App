package com.graphees.statspos.presentation.ui.screens.accounts.vendors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.images.UploadImageView
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppSaveButton
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.AppSwitch
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.DiscountTextbox
import com.graphees.statspos.presentation.ui.components.others.Dropdown
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ExpandableSection
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.TextboxOutlined
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.screens.main.main.premium.UpgradeToPremiumBottomSheet
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.vendors.AddUpdateVendorViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import okhttp3.MultipartBody

@Composable
fun AddUpdateVendorScreen(
    sharedViewModel: SharedViewModel,
    updateId: Long = 0,
    isUpdate: Boolean = false,
    onUpgradeClick: () -> Unit,
    onHelpClick: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    fun goBackWithResult() {
        sharedViewModel.notifyDataChanged()
        onBack()
    }

    val viewModel = hiltViewModel<AddUpdateVendorViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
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
            viewModel.updateInitialState(isUpdate = isUpdate, updateId = updateId)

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

                if(state.error!!.contains("upgrade to premium", ignoreCase = true))
                    showUpgradeToPremiumSheet = true
            },
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            text = "Are you sure to delete this vendor",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteData(updateId) {
                    context.showToast("Vendor deleted successfully")
                    goBackWithResult()
                }
            }
        )
    }

    if (showPasswordDialog) {
        PasswordDialog(
            passwordFor = PasswordFor.DELETE_ACCOUNT,
            onDismiss = {
                showPasswordDialog = false
            },
            onConfirm = {
                showPasswordDialog = false
                viewModel.deleteData(updateId) {
                    context.showToast("Vendor deleted successfully")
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
                title = if (isUpdate) "Update Vendor" else "Add Vendor",
//                actions = {
//                    Row {
//                        if (isUpdate) {
//                            if (HP.userRights.deleteAnything == true) {
//                                IconButton(onClick = {
//                                    if (HP.passwords.useDeleteAccount == true) {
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
//                        }
//                    }
//                }
            )
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surface)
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
                        accountName = state.accountName,
                        contact = state.contact,
                        city = state.city,
                        address = state.address,
                        openingBalance = state.openingBalance,
                        showOpeningBalance = !isUpdate,

                        onAccountNameChange = viewModel::onAccountNameChange,
                        onContactChange = viewModel::onContactChange,
                        onCityChange = viewModel::onCityChange,
                        onAddressChange = viewModel::onAddressChange,
                        onOpeningBalanceChange = viewModel::onOpeningBalanceChange,
                    )

                    Tax(
                        ntn = state.ntn,
                        stn = state.stn,
                        onNtnChange = viewModel::onNtnChange,
                        onStnChange = viewModel::onStnChange,
                    )

                    CategoryAndDiscount(
                        categoryName = state.categoryName,
                        disc = state.disc,
                        isDiscRsPer = state.isDiscRsPer,
                        onCategoryNameChange = viewModel::onCategoryNameChange,
                        onCategoryIdChange = viewModel::onCategoryIdChange,
                        onDiscChange = viewModel::onDiscChange,
                        onIsDiscRsPerChange = viewModel::onIsDiscRsPerChange,
                    )

                    Others(
                        remarks = state.remarks,
                        isCredit = state.isCredit,
                        onRemarksChange = viewModel::onRemarksChange,
                        onIsCreditChange = viewModel::onIsCreditChange,
                    )

                    ImageExpandable(
                        isUploadingImage = state.isUploadingImage,
                        imageUrl = state.imageUrl,
                        onImageUrlChange = {
                            viewModel.uploadImage(it)
                        },
                        onClear = viewModel::deleteImage,
                    )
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
    accountName: String,
    contact: String,
    city: String,
    address: String,
    openingBalance: String,
    showOpeningBalance: Boolean,

    onAccountNameChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onOpeningBalanceChange: (String) -> Unit,
) {
    Column (
        modifier = Modifier
            .padding(ConstantPaddings.BODY_HORIZONTAL)
    ) {
        TextboxOutlined(
            value = accountName,
            onValueChange = onAccountNameChange,
            modifier = Modifier
                .fillMaxWidth(),
            label = {
                Text("Vendor Name")
            }
        )
        TextboxOutlined(
            value = contact,
            onValueChange = onContactChange,
            modifier = Modifier
                .fillMaxWidth(),
            label = {
                Text("Contact")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
        )
        TextboxOutlined(
            value = city,
            onValueChange = onCityChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("City")
            }
        )
        TextboxOutlined(
            value = address,
            onValueChange = onAddressChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            label = {
                Text("Address")
            },
            singleLine = false,
        )
        if(showOpeningBalance) {
            TextboxOutlined(
                value = openingBalance,
                onValueChange = onOpeningBalanceChange,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Opening Balance")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )
        }
    }
}

@Composable
private fun Tax(
    ntn: String,
    stn: String,

    onNtnChange: (String) -> Unit,
    onStnChange: (String) -> Unit,
) {
    ExpandableSection(
        title = "NTN & STN",
        icon = R.drawable.cnic,
        initiallyExpanded = false,
    ) {
        TextboxOutlined(
            value = ntn,
            onValueChange = onNtnChange,
            modifier = Modifier
                .fillMaxWidth(),
            label = {
                Text("NTN")
            }
        )
        TextboxOutlined(
            value = stn,
            onValueChange = onStnChange,
            modifier = Modifier
                .fillMaxWidth(),
            label = {
                Text("STN")
            }
        )
    }
}

@Composable
private fun CategoryAndDiscount(
    categoryName: String,
    disc: String,
    isDiscRsPer: Boolean,
    onCategoryNameChange: (String) -> Unit,
    onCategoryIdChange: (Long) -> Unit,
    onDiscChange: (String) -> Unit,
    onIsDiscRsPerChange: (Boolean) -> Unit,
) {
    ExpandableSection(
        title = "Category & Discount",
        icon = R.drawable.categories1,
        initiallyExpanded = false,
    ) {
        Dropdown(
            value = categoryName,
            onValueChange = onCategoryNameChange,
            items = HP.accountCategories,
            onItemSelected = { dropdownItem ->
                onCategoryIdChange(dropdownItem.id)
            },
            label = {
                Text(text = "Category")
            },
            outlined = true,
        )
        DiscountTextbox(
            value = disc,
            onValueChange = onDiscChange,
            isDiscRsPer = isDiscRsPer,
            onIsDiscRsPerChange = onIsDiscRsPerChange,
            modifier = Modifier
                .fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Others(
    remarks: String,
    isCredit: Boolean,

    onRemarksChange: (String) -> Unit,
    onIsCreditChange: (Boolean) -> Unit,
) {
    ExpandableSection(
        title = "Others",
        icon = R.drawable.others,
        initiallyExpanded = false,
    ) {
        TextboxOutlined(
            value = remarks,
            onValueChange = onRemarksChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            label = {
                Text("Remarks")
            },
            singleLine = false,
        )
        Spacer(Modifier.height(8.dp))
        AppSwitch(
            checked = isCredit,
            onCheckedChange = onIsCreditChange,
            label = "Credit Vendor"
        )
        Spacer(Modifier.height(8.dp))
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