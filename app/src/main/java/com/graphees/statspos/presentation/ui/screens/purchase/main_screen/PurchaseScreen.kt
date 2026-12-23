package com.graphees.statspos.presentation.ui.screens.purchase.main_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.purchase.PurchaseBills
import com.graphees.statspos.presentation.ui.components.AccessDeniedBox
import com.graphees.statspos.presentation.ui.components.AppButton
import com.graphees.statspos.presentation.ui.components.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.AppText
import com.graphees.statspos.presentation.ui.components.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.ErrorDialog
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayout
import com.graphees.statspos.presentation.ui.components.TabLayout
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.main_screen.PurchasePendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.main_screen.PurchasePostedBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPostedBillsViewModel
import com.graphees.statspos.presentation.viewmodels.utilities.shift.ShiftsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent

@Composable
fun PurchaseScreen(
    sharedViewModel: SharedViewModel,
    purchasePendingBillsViewModel: PurchasePendingBillsViewModel,
    purchasePostedBillsViewModel: PurchasePostedBillsViewModel,
    pagerState: PagerState,
    onViewClick: (PurchaseBills) -> Unit,
    onAddUpdateButtonClick: (Long, Boolean, Boolean, PurchaseBills?) -> Unit,
    onUpgradeClick: () -> Unit,
    onHelpClick: () -> Unit,
) {
    val viewModel = hiltViewModel<ShiftsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showShiftOpenDialog by remember { mutableStateOf(false) }
    var shiftOpened by remember { mutableStateOf(HP.user.currentShiftId != 0L) }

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

    if (showErrorDialog) {
        ErrorDialog(
            error = state.error,
            onDismiss = {
                showErrorDialog = false
            },
        )
    }

    if (showShiftOpenDialog) {
        ConfirmDialog(
            title = "Open Shift",
            text = "Continue to open your shift?",
            onDismiss = {
                showShiftOpenDialog = false
            },
            onConfirm = {
                showShiftOpenDialog = false
                viewModel.openCurrentUserShift {
                    shiftOpened = true
                }
            }
        )
    }

    val tabs = listOf("Pending Bills", "Posted Bills")
    Scaffold(
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding))

        if (HP.userRights.purchase == true) {
            if (HP.settings.shiftWisePurchase == true && !shiftOpened) {
                Box(
                    Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        AppText(
                            text = "Open your shift to continue.",
                            style = TextStyle(
                                fontSize = 15.sp,
                            )
                        )
                        Spacer(Modifier.height(12.dp))
                        AppButton(
                            modifier = Modifier,
                            text = "Open Now",
                            onClick = {
                                showShiftOpenDialog = true
                            }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    SegmentedTabsLayout(
                        pagerState = pagerState,
                        tabs = tabs,
                    )

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize(),
                    ) { page ->
                        when (page) {
                            0 ->
                                PurchasePendingBillsBody(
                                    sharedViewModel = sharedViewModel,
                                    viewModel = purchasePendingBillsViewModel,
                                    onAddUpdateButtonClick = { invoiceId, isPendingBill, purchaseBill ->
                                        onAddUpdateButtonClick(
                                            invoiceId,
                                            isPendingBill,
                                            false,
                                            purchaseBill
                                        )
                                    },
                                    onUpgradeClick = onUpgradeClick,
                                    onHelpClick = onHelpClick,
                                )

                            1 ->
                                PurchasePostedBillsBody(
                                    sharedViewModel = sharedViewModel,
                                    viewModel = purchasePostedBillsViewModel,
                                    onViewClick = onViewClick,
                                    onAddUpdateButtonClick = { invoiceId, isPostedBill, purchaseBill ->
                                        onAddUpdateButtonClick(
                                            invoiceId,
                                            false,
                                            isPostedBill,
                                            purchaseBill
                                        )
                                    },
                                )
                        }
                    }
                }
            }
        } else {
            AccessDeniedBox()
        }
    }
}
