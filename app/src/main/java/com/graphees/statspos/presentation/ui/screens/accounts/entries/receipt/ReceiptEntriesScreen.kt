package com.graphees.statspos.presentation.ui.screens.accounts.entries.receipt

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.domain.models.accounts.Entries
import com.graphees.statspos.domain.models.accounts.EntryVoucher
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.presentation.ui.components.AppFloatingActionButton
import com.graphees.statspos.presentation.ui.components.ArrowIconButton
import com.graphees.statspos.presentation.ui.components.BottomHeading
import com.graphees.statspos.presentation.ui.components.ComboBox
import com.graphees.statspos.presentation.ui.components.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.DateTextbox
import com.graphees.statspos.presentation.ui.components.DeleteIconButton
import com.graphees.statspos.presentation.ui.components.ErrorDialog
import com.graphees.statspos.presentation.ui.components.ListCard
import com.graphees.statspos.presentation.ui.components.ListHeading
import com.graphees.statspos.presentation.ui.components.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.ListImageView
import com.graphees.statspos.presentation.ui.components.ListLabel
import com.graphees.statspos.presentation.ui.components.PasswordDialog
import com.graphees.statspos.presentation.ui.components.PlaceHolder
import com.graphees.statspos.presentation.ui.components.PrintIconButton
import com.graphees.statspos.presentation.ui.components.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.SearchBox
import com.graphees.statspos.presentation.ui.components.SearchTextbox
import com.graphees.statspos.presentation.ui.components.WhatsappIcon
import com.graphees.statspos.presentation.ui.screens.accounts.entries.vouchers.entryVoucher
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.pdfToImage
import com.graphees.statspos.presentation.ui.utils.openPdf
import com.graphees.statspos.presentation.ui.utils.shareFileToWhatsApp
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.receipt.ReceiptEntriesViewModel
import com.graphees.statspos.utils.EntryType
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import java.time.LocalDate

@Composable
fun ReceiptEntriesScreen(
    sharedViewModel: SharedViewModel,
    onEntryButtonClick:() ->Unit,
    onVoucherClick:(Long) ->Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val viewModel = hiltViewModel<ReceiptEntriesViewModel>()
    val snackbarHostState = remember { SnackbarHostState() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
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
            viewModel.loadEntries()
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
            text = "Are you sure to delete this entry",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteEntry(selectedId) {
                    selectedId = 0L
                    context.showToast("Entry deleted successfully")
                }
            }
        )
    }

    if (showPasswordDialog) {
        PasswordDialog(
            passwordFor = PasswordFor.DELETE_ENTRY,
            onDismiss = {
                showPasswordDialog = false
            },
            onConfirm = {
                showPasswordDialog = false
                viewModel.deleteEntry(selectedId) {
                    selectedId = 0L
                    context.showToast("Entry deleted successfully")
                }
            }
        )
    }

    fun showVoucher(
        entryVoucher: EntryVoucher,
        ledger: List<AccountReport>?,
        share: Boolean = false,
        entry: Entries,
        ) {
        val file = entryVoucher(
            context = context,
            entryType = EntryType.RECEIPT,
            entry = entryVoucher,
            ledger = ledger,
        )

        if (share) {
            val image = pdfToImage(context, file)
            shareFileToWhatsApp(context, image, entry.contact!!)
        } else
            openPdf(context, file)
    }

    Scaffold(
        floatingActionButton = {
            AppFloatingActionButton(
                modifier = Modifier
                    .navigationBarsPadding()
            ){
                onEntryButtonClick()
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
                            value = state.search,
                            fromDate = state.fromDate,
                            toDate = state.toDate,
                            selectedMOP = state.selectedMOP,
                            onValueChange = viewModel::onSearchChange,
                            onFromDateChange = { date ->
                                viewModel.onFromDateChange(date)
                                viewModel.loadEntries()
                            },
                            onToDateChange = { date ->
                                viewModel.onToDateChange(date)
                                viewModel.loadEntries()
                            },
                            onSelectedMOPChange = { mop ->
                                viewModel.onSelectedMOPChange(mop)
                                viewModel.loadEntries()
                            },
                            onSearchClick = {
                                viewModel.loadEntries()
                                keyboardController?.hide()
                            },
                        )
                    }
                    BodyList(
                        modifier = Modifier
                            .weight(1f)
                            .padding(ConstantPaddings.BODY_HORIZONTAL),
                        isRefreshing = state.isLoading,
                        onRefresh = {
                            viewModel.loadEntries()
                        },
                        items = state.list,
                        onItemClick = { entry ->
                            onVoucherClick(entry.id!!)
                        },
                        onDeleteClick = { entry ->
                            selectedId = entry.id!!

                            if (HP.passwords.useDeleteAccount == true) {
                                showPasswordDialog = true
                            } else {
                                showDeleteDialog = true
                            }
                        },
                        onPrintClick = { entry, share ->
                            viewModel.getEntry(
                                entryId = entry.id!!,
                                onSuccess = { entryVoucher, ledger ->
                                    showVoucher(entryVoucher, ledger, share, entry)
                                }
                            )
                        },
                    )
                }

                BottomHeading(
                    modifier = Modifier
                        .navigationBarsPadding()
//                    .windowInsetsPadding(
//                        WindowInsets.navigationBars
//                            .union(WindowInsets.ime)
//                    )
                    ,
                    text = "Total Entries: ",
                    value = state.totalEntries.toString()
                )
            }
        }
    }
}

@Composable
private fun SearchBox(
    modifier: Modifier = Modifier,
    value: String,
    fromDate: LocalDate,
    toDate: LocalDate,
    selectedMOP: DropdownItem?,
    onValueChange: (String) -> Unit,
    onFromDateChange: (LocalDate) -> Unit,
    onToDateChange: (LocalDate) -> Unit,
    onSelectedMOPChange: (DropdownItem) -> Unit,
    onSearchClick: (String) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        SearchTextbox(
            value = value,
            onValueChange = onValueChange,
            onEndIconClick = {
                onValueChange("")
            },
            onSearchClick = onSearchClick,
        )
        ComboBox(
            modifier = Modifier
                .fillMaxWidth(),
            items = listOf(
                DropdownItem(1, "Cash"),
                DropdownItem(2, "Bank"),
            ),
            selectedItem = selectedMOP,
            onItemSelected = onSelectedMOPChange,
            label = {
                Text(text = "M.O.P")
            },
            placeholder = {
                PlaceHolder(text = "M.O.P")
            },
            noneText = "Both",
            addNone = true,
            outlined = true,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            DateTextbox(
                modifier = Modifier
                    .weight(1f),
                date = fromDate,
                onDateChange = onFromDateChange,
                label = "From Date"
            )
            Spacer(Modifier.width(8.dp))
            DateTextbox(
                modifier = Modifier
                    .weight(1f),
                date = toDate,
                onDateChange = onToDateChange,
                label = "To Date"
            )
        }
    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    items: List<Entries>,
    onItemClick: (Entries) -> Unit,
    onDeleteClick: (Entries) -> Unit,
    onPrintClick: (Entries, Boolean) -> Unit,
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
    item: Entries,
    onItemClick: (Entries) -> Unit,
    onDeleteClick: (Entries) -> Unit,
    onPrintClick: (Entries, Boolean) -> Unit,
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
                Text(
                    modifier = Modifier,
                    text = item.accountName.toString(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    ListHeading("Amount: ")
                    ListLabel(HP.formatDecimal((item.amount)))
                }
            }

            Row {
                ArrowIconButton {
                    onItemClick(item)
                }

//                PrintIconButton {
//                    onPrintClick(item, false)
//                }
//                Spacer(Modifier.width(8.dp))
//                WhatsappIcon {
//                    onPrintClick(item, true)
//                }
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
                    .fillMaxWidth(),
            ) {
                ListHeading("User", Modifier.width(120.dp))
                ListHeading("MOP", Modifier.width(50.dp))
                ListHeading("Date", Modifier.weight(1f))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                ListLabel(item.username.toString(),Modifier.width(120.dp))
                ListLabel(item.mop.toString(), Modifier.width(50.dp))
                ListLabel(item.date.toString(), Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(8.dp))
        ListHorizontalDivider()
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f),
            ) {
                ListHeading("Naration: ", color = primaryColor)
                ListLabel(item.naration.toString(), color = secondaryColor)
            }

            if (HP.userRights.deleteAnything == true) {
                DeleteIconButton {
                    onDeleteClick(item)
                }
            }
        }
    }
}

