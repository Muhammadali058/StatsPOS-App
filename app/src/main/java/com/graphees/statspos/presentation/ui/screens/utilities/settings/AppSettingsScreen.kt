package com.graphees.statspos.presentation.ui.screens.utilities.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.AppSwitch
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ExpandableSection
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.AppSaveButton
import com.graphees.statspos.presentation.ui.components.others.TextboxOutlined
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.utilities.settings.AppSettingsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent

@Composable
fun AppSettingsScreen(
    sharedViewModel: SharedViewModel,
    onBack: () -> Unit,
) {
    fun goBackWithResult() {
//        sharedViewModel.notifyDataChanged()
        onBack()
    }

    val viewModel = hiltViewModel<AppSettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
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
            viewModel.editData()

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
                title = "App Settings",
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 8.dp)
        ) {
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
                    Spacer(Modifier.height(12.dp))
                    Body(
                        instantSearch = state.instantSearch,
                        onInstantSearchChange = viewModel::onInstantSearchChange,
                        innerItemSearch = state.innerItemSearch,
                        onInnerItemSearchChange = viewModel::onInnerItemSearchChange,
                        itemSuggestions = state.itemSuggestions,
                        onItemSuggestionsChange = viewModel::onItemSuggestionsChange,
                        onlinePrints = state.onlinePrints,
                        onOnlinePrintsChange = viewModel::onOnlinePrintsChange,
                        defaultPrintOn = state.defaultPrintOn,
                        onDefaultPrintOnChange = viewModel::onDefaultPrintOnChange,
                        fastSales = state.fastSales,
                        onFastSalesChange = viewModel::onFastSalesChange,
                        userWiseCustomers = state.userWiseCustomers,
                        onUserWiseCustomersChange = viewModel::onUserWiseCustomersChange
                    )
                    Spacer(Modifier.height(12.dp))
                    ShoppingApp(
                        deliveryCharges = state.deliveryCharges,
                        onDeliveryChargesChange = viewModel::onDeliveryChargesChange,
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
                ) {
                    if (state.isSaving) {
                        AppCircularProgressIndicator()
                    } else {
                        AppSaveButton {
                            viewModel.updateAppSettings {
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
    instantSearch: Boolean,
    onInstantSearchChange: (Boolean) -> Unit,
    innerItemSearch: Boolean,
    onInnerItemSearchChange: (Boolean) -> Unit,
    itemSuggestions: Boolean,
    onItemSuggestionsChange: (Boolean) -> Unit,
    onlinePrints: Boolean,
    onOnlinePrintsChange: (Boolean) -> Unit,
    defaultPrintOn: Boolean,
    onDefaultPrintOnChange: (Boolean) -> Unit,
    fastSales: Boolean,
    onFastSalesChange: (Boolean) -> Unit,
    userWiseCustomers: Boolean,
    onUserWiseCustomersChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(ConstantPaddings.BODY_HORIZONTAL)
    ) {
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = instantSearch,
                onCheckedChange = onInstantSearchChange,
                label = "Instant Search"
            )
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = innerItemSearch,
                onCheckedChange = onInnerItemSearchChange,
                label = "Inner Item Search"
            )
        }
        Spacer(Modifier.height(24.dp))
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = itemSuggestions,
                onCheckedChange = onItemSuggestionsChange,
                label = "Item Suggestions"
            )
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = onlinePrints,
                onCheckedChange = onOnlinePrintsChange,
                label = "Online Prints"
            )
        }
        Spacer(Modifier.height(24.dp))
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = defaultPrintOn,
                onCheckedChange = onDefaultPrintOnChange,
                label = "Default Print On"
            )
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = fastSales,
                onCheckedChange = onFastSalesChange,
                label = "Fast Sales"
            )
        }
        Spacer(Modifier.height(24.dp))
        Row {
            AppSwitch(
                modifier = Modifier.weight(1f),
                checked = userWiseCustomers,
                onCheckedChange = onUserWiseCustomersChange,
                label = "User wise Customers"
            )
        }
    }
}

@Composable
private fun ShoppingApp(
    deliveryCharges: String,
    onDeliveryChargesChange: (String) -> Unit,
) {
    if(HP.client.hasShoppingApp == true) {
        ExpandableSection(
            title = "Shopping App",
            icon = R.drawable.shopping,
        ) {
            TextboxOutlined(
                value = deliveryCharges,
                onValueChange = onDeliveryChargesChange,
                modifier = Modifier
                    .fillMaxWidth(),
                label = {
                    Text("Delivery charges")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )
        }
    }
}
