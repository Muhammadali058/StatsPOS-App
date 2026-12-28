package com.graphees.statspos.presentation.ui.screens.accounts.customers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.presentation.ui.components.others.AppAddButton
import com.graphees.statspos.presentation.ui.components.others.ArrowIconButton
import com.graphees.statspos.presentation.ui.components.others.BottomSheet
import com.graphees.statspos.presentation.ui.components.others.ComboBox
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.DeleteIconButton
import com.graphees.statspos.presentation.ui.components.others.Dropdown
import com.graphees.statspos.presentation.ui.components.others.EditIconButton
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ListCallIcon
import com.graphees.statspos.presentation.ui.components.others.ListCard
import com.graphees.statspos.presentation.ui.components.others.ListHeading
import com.graphees.statspos.presentation.ui.components.others.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.images.ListImageView
import com.graphees.statspos.presentation.ui.components.others.ListLabel
import com.graphees.statspos.presentation.ui.components.others.ListWhatsappIcon
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.PlaceHolder
import com.graphees.statspos.presentation.ui.components.others.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.others.SearchBoxNew
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.openCall
import com.graphees.statspos.presentation.ui.utils.openWhatsapp
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.customers.CustomersViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(
    sharedViewModel: SharedViewModel,
    viewModel: CustomersViewModel,
    onAddButtonClick: (Long, Boolean) -> Unit,
    onLedgerClick: (Accounts) -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var showBottomSheet by remember { mutableStateOf(false) }

//    val viewModel = hiltViewModel<CustomersViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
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

    val sharedViewModelState by sharedViewModel.state.collectAsStateWithLifecycle()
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
            text = "Are you sure to delete this customer",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteData(selectedId) {
                    selectedId = 0L
                    context.showToast("Customer deleted successfully")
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
                viewModel.deleteData(selectedId) {
                    selectedId = 0L
                    context.showToast("Customer deleted successfully")
                }
            }
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Bottom Sheet
        if (showBottomSheet) {
            BottomSheet(
                sheetState = sheetState,
                onDismissRequest = {
                    showBottomSheet = false
                },
            ) {
                Dropdown(
                    value = state.categoryName,
                    onValueChange = viewModel::onCategoryNameChange,
                    items = HP.accountCategories,
                    onItemSelected = { dropdownItem ->
                        viewModel.onCategoryIdChange(dropdownItem.id)
                    },
                    label = {
                        Text(text = "Category")
                    },
                    placeholder = {
                        PlaceHolder(text = "Category")
                    },
                    outlined = true,
                )

                ComboBox(
                    modifier = Modifier
                        .fillMaxWidth(),
                    items = listOf(
                        DropdownItem(1, "Retail"),
                        DropdownItem(2, "Wholesale"),
                    ),
                    selectedItem = state.selectedSearchType,
                    onItemSelected = { item ->
                        viewModel.onSelectedSearchTypeChange(item)
                    },
                    label = {
                        Text(text = "Type")
                    },
                    placeholder = {
                        PlaceHolder(text = "Type")
                    },
                    addNone = true,
                    outlined = true,
                )

                Button(onClick = {
                    viewModel.loadData()
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showBottomSheet = false
                        }
                    }
                }) {
                    Text("Apply")
                }
            }
        }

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
                    onValueChange = viewModel::onSearchChange,
                    onSearchClick = {
                        viewModel.loadData()
                        keyboardController?.hide()
                    },
                    showFilterIcon = true,
                    onFilterClick = {
                        showBottomSheet = true
                    }
                )
                BodyList(
                    modifier = Modifier
                        .weight(1f)
                        .padding(ConstantPaddings.BODY_HORIZONTAL),
                    isRefreshing = state.isLoading,
                    onRefresh = {
                        viewModel.loadData()
                    },
                    isLoadingNextPage = state.isLoadingNextPage,
                    endReached = state.endReached,
                    loadNextItems = {
                        viewModel.loadNextItems()
                    },
                    items = state.list,
                    onItemClick = { account ->
                        onLedgerClick(account)
                    },
                    onEditClick = { account ->
                        onAddButtonClick(account.id!!, true)
                    },
                    onDeleteClick = { account ->
                        selectedId = account.id!!

                        if (HP.passwords.useDeleteAccount == true) {
                            showPasswordDialog = true
                        } else {
                            showDeleteDialog = true
                        }
                    },
                )
            }

            AppAddButton(
                text = "Add New Customer",
            ) {
                onAddButtonClick(0L, false)
            }
        }
    }
}


@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    isLoadingNextPage: Boolean,
    endReached: Boolean,
    loadNextItems: () -> Unit,
    items: List<Accounts>,
    onItemClick: (Accounts) -> Unit,
    onEditClick: (Accounts) -> Unit,
    onDeleteClick: (Accounts) -> Unit,
) {
    PullToRefreshList(
        modifier = modifier,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        isLoadingNextPage = isLoadingNextPage,
    ) {
        item {
            Spacer(Modifier.height(4.dp))
        }
        items(items.size) { i ->
            val item = items[i]

            if (
                i == items.lastIndex &&
                !endReached &&
                !isLoadingNextPage
            ) {
                loadNextItems()
            }

            ListCard(
                item = item,
                onItemClick = onItemClick,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun ListCard(
    modifier: Modifier = Modifier,
    item: Accounts,
    onItemClick: (Accounts) -> Unit,
    onEditClick: (Accounts) -> Unit,
    onDeleteClick: (Accounts) -> Unit,
) {
    val context = LocalContext.current
    val primaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f)
    val secondaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.6f)

    ListCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ConstantPaddings.LIST_PADDING_VERTICAL),
        onClick = {
            if (HP.userRights.accountsReport == true) {
                onItemClick(item)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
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
                        Text(
                            modifier = Modifier
                                .weight(1f),
                            text = item.accountName.toString(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (HP.userRights.entry == true) {
                            Spacer(Modifier.width(8.dp))
                            ArrowIconButton {
                                onItemClick(item)
                            }
                        }
                    }
                    // endregion

                    Spacer(Modifier.height(4.dp))
                    ListHorizontalDivider()
                    Spacer(Modifier.height(4.dp))

                    Row {
                        ListHeading("Contact: ", color = primaryColor)
                        ListLabel(item.contact.toString(), color = secondaryColor)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row {
                        ListHeading("Address: ", color = primaryColor)
                        ListLabel(item.address.toString(), color = secondaryColor)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            ListHorizontalDivider()
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = if (item.contact!!.isNotEmpty()) Arrangement.SpaceBetween else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // region WhatsApp & Call
                if (item.contact!!.isNotEmpty()) {
                    Row {
                        ListWhatsappIcon {
                            openWhatsapp(context, item.contact!!)
                        }
                        Spacer(Modifier.width(8.dp))
                        ListCallIcon {
                            openCall(context, item.contact!!)
                        }
                    }
                }
                // endregion

                Row {
                    if (HP.userRights.deleteAnything == true) {
                        Spacer(Modifier.width(8.dp))
                        DeleteIconButton {
                            onDeleteClick(item)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    EditIconButton {
                        onEditClick(item)
                    }
                }
            }
        }
    }
}
