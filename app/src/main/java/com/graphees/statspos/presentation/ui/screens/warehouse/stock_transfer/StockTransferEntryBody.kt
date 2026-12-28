package com.graphees.statspos.presentation.ui.screens.warehouse.stock_transfer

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.warehouse.StockEntries
import com.graphees.statspos.presentation.ui.components.others.AppFloatingActionButton
import com.graphees.statspos.presentation.ui.components.others.ComboBox
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.DeleteIconButton
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.HeadingMedium
import com.graphees.statspos.presentation.ui.components.others.LabelMedium
import com.graphees.statspos.presentation.ui.components.others.ListCard
import com.graphees.statspos.presentation.ui.components.others.ListHeading
import com.graphees.statspos.presentation.ui.components.others.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.images.ListImageView
import com.graphees.statspos.presentation.ui.components.others.ListLabel
import com.graphees.statspos.presentation.ui.components.others.PlaceHolder
import com.graphees.statspos.presentation.ui.components.others.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.others.AppSaveButton
import com.graphees.statspos.presentation.ui.components.others.SearchBox
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.warehouse.stock_transfer.StockTransferEntriesViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@Composable
fun StockTransferEntryBody(
    mainSharedViewModel: SharedViewModel,
    snackbarHostState: SnackbarHostState,
    onAddButtonClick: (Long, Boolean, Long) -> Unit,
) {
    val context = LocalContext.current
    val viewModel = hiltViewModel<StockTransferEntriesViewModel>()
    val sharedViewModel = hiltViewModel<SharedViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedId by remember { mutableLongStateOf(0L) }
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

    val sharedViewModelState by mainSharedViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(sharedViewModelState.dataChanged) {
        if (sharedViewModelState.dataChanged) {
            viewModel.loadData()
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
                viewModel.deleteData(selectedId) {
                    selectedId = 0L
                    context.showToast("Item deleted successfully")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            AppFloatingActionButton {
                if (state.warehouse.id == 0L) {
                    viewModel.onEvent(UiEvent.ShowSnackbar("Please select warehouse"))
                } else {
                    onAddButtonClick(0L, false, state.warehouse.id)
                }
            }
        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding))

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
                    SearchBox {
                        SearchBox(
                            warehouse = state.warehouse,
                            onWaerhouseSelected = { warehouse ->
                                viewModel.onWarehouseSelected(warehouse)
                                viewModel.loadData()
                            },
                        )
                    }
                    BodyList(
                        modifier = Modifier
                            .weight(1f)
                            .padding(ConstantPaddings.BODY_HORIZONTAL),
                        isRefreshing = state.isLoading,
                        onRefresh = {
                            viewModel.loadData()
                        },
                        items = state.list,
                        onItemClick = { stockEntry ->
                            onAddButtonClick(stockEntry.id!!, true, state.warehouse.id)
                        },
                        onDeleteClick = { stockEntry ->
                            selectedId = stockEntry.id!!
                            showDeleteDialog = true
                        },
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        HeadingMedium(
                            text = "Total Items: ",
                        )
                        LabelMedium(
                            text = state.totalStockEntries.toString(),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    AppSaveButton(
                        modifier = Modifier
                            .fillMaxWidth(0.7f),
                        text = "Transfer to Warehouse"
                    ) {
                        viewModel.transferStock {
                            sharedViewModel.notifyDataChanged()
                            mainSharedViewModel.notifyDataChanged()
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    AppSaveButton(
                        modifier = Modifier
                            .fillMaxWidth(0.7f),
                        text = "Receive from Warehouse"
                    ) {
                        viewModel.receiveStock {
                            sharedViewModel.notifyDataChanged()
                            mainSharedViewModel.notifyDataChanged()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBox(
    modifier: Modifier = Modifier,
    warehouse: DropdownItem?,
    onWaerhouseSelected: (DropdownItem) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        ComboBox(
            modifier = Modifier
                .fillMaxWidth(),
            selectedItem = warehouse,
            items = HP.warehouses,
            onItemSelected = onWaerhouseSelected,
            label = {
                Text("Warehouse")
            },
            placeholder = {
                PlaceHolder(text = "Warehouse")
            },
            addNone = true,
        )
    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    items: List<StockEntries>,
    onItemClick: (StockEntries) -> Unit,
    onDeleteClick: (StockEntries) -> Unit,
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
            )
        }
    }
}

@Composable
private fun ListCard(
    modifier: Modifier = Modifier,
    item: StockEntries,
    onItemClick: (StockEntries) -> Unit,
    onDeleteClick: (StockEntries) -> Unit,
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
                // region Name
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f),
                    ) {
                        Text(
                            modifier = modifier,
                            text = item.itemname.toString(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (HP.userRights.deleteAnything == true) {
                        Spacer(Modifier.width(8.dp))
                        DeleteIconButton {
                            onDeleteClick(item)
                        }
                    }
                }
                // endregion

                Spacer(Modifier.height(4.dp))
                ListHorizontalDivider()
                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    ListHeading("Qty: ", color = primaryColor)
                    ListLabel(HP.formatDecimal(item.qty), color = secondaryColor)

                    if (HP.settings.saleCartons == true) {
                        Spacer(Modifier.width(8.dp))
                        ListHeading("Crtn: ", color = primaryColor)
                        ListLabel(item.crtn.toString(), color = secondaryColor)
                    }
                }

            }
        }
    }
}

