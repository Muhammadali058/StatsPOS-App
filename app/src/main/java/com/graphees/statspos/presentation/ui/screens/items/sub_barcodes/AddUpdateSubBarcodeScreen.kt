package com.graphees.statspos.presentation.ui.screens.items.sub_barcodes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppIconButton
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.AppSwitch
import com.graphees.statspos.presentation.ui.components.barcode.BarcodeScannerDialog
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.AppSaveButton
import com.graphees.statspos.presentation.ui.components.others.TextboxOutlined
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.items.sub_barcodes.AddUpdateSubBarcodeViewModel
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@Composable
fun AddUpdateSubBarcodeScreen(
    sharedViewModel: SharedViewModel,
    updateId: Long = 0,
    isUpdate: Boolean = false,
    itemId: Long = 0,
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    fun goBackWithResult() {
        sharedViewModel.notifyDataChanged()
        onBack()
    }

    val viewModel = hiltViewModel<AddUpdateSubBarcodeViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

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
                updateId = updateId,
                itemId = itemId,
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
            },
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            text = "Are you sure to delete this barcode",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteData(updateId) {
                    context.showToast("Barcode deleted successfully")
                    goBackWithResult()
                }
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
                title = if (isUpdate) "Update Sub-Barcode" else "Add Sub-Barcode",
//                actions = {
//                    Row {
//                        if (isUpdate && HP.userRights.deleteAnything == true) {
//                            IconButton(onClick = {
//                                showDeleteDialog = true
//                            }) {
//                                AppIcon(
//                                    icon = Icons.Default.Delete,
//                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                                )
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
                .padding(ConstantPaddings.BODY_HORIZONTAL)
                .padding(vertical = 8.dp)
        ){
            Column(
                Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Body(
                        subBarcode = state.subBarcode,
                        isCrtn = state.isCrtn,
                        onSubBarcodeChange = viewModel::onSubBarcodeChange,
                        onIsCrtnChange = viewModel::onIsCrtnChange,
                    )
                }

                Box(
                    modifier = Modifier
                        .windowInsetsPadding(
                            WindowInsets.navigationBars
                                .union(WindowInsets.ime)
                        )
                ){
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
private fun Body(
    subBarcode: String,
    isCrtn: Boolean,
    onSubBarcodeChange: (String) -> Unit,
    onIsCrtnChange: (Boolean) -> Unit,
) {
    var showBarcodeScanner by remember { mutableStateOf(false) }
    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = {
                showBarcodeScanner = false
            },
            onScanned = { barcode ->
                onSubBarcodeChange(barcode)
                showBarcodeScanner = false
            }
        )
    }

    TextboxOutlined(
        value = subBarcode,
        onValueChange = onSubBarcodeChange,
        modifier = Modifier
            .fillMaxWidth(),
        trailingIcon = {
            AppIconButton(
                icon = R.drawable.ic_barcode,
                onClick = { showBarcodeScanner = true },
            )
        },
        label = {
            Text("Barcode")
        }
    )
    Spacer(Modifier.height(8.dp))
    AppSwitch(
        modifier = Modifier,
        checked = isCrtn,
        onCheckedChange = onIsCrtnChange,
        label = "Carton Barcode"
    )
}

@Preview(showBackground = true)
@Composable
private fun Prev() {
    Column(
        Modifier
            .fillMaxSize(),
    ){
        Body(
            subBarcode = "",
            isCrtn = false,
            onSubBarcodeChange = {  },
            onIsCrtnChange = {  },
        )
    }
}