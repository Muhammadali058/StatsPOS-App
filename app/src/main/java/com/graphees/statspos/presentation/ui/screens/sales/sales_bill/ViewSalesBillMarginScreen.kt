package com.graphees.statspos.presentation.ui.screens.sales.sales_bill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.sales.SalesBillItems
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.PullToRefreshList
import com.graphees.statspos.presentation.ui.components.others.SalesProfitItemCard
import com.graphees.statspos.presentation.ui.components.others.SearchBoxNew
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.components.others.profitBackground
import com.graphees.statspos.presentation.ui.components.others.profitHeading
import com.graphees.statspos.presentation.ui.components.others.profitTextColor
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.sales.sales_bill.SalesItemsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import kotlin.math.abs

@Composable
fun ViewSalesBillMarginScreen(
    invoiceId: Long,
    isPostedBill: Boolean,
    totalDisc: Double,
    onBack: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val viewModel = hiltViewModel<SalesItemsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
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

    fun loadData() {
        viewModel.loadData({ a, b -> }) {

        }
    }

    // Edit data when update
    var hasLoadedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasLoadedOnce) {
            viewModel.updateInitialState(invoiceId, isPostedBill)
            loadData()
            hasLoadedOnce = true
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
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Bill Profit",
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                            viewModel.onSearchChange(it, {a, b->})
                        },
                        onSearchClick = {
                            loadData()
                            keyboardController?.hide()
                        },
                    )
                    BodyList(
                        modifier = Modifier
                            .weight(1f)
                            .padding(ConstantPaddings.BODY_HORIZONTAL),
                        isRefreshing = state.isLoading,
                        onRefresh = {
                            loadData()
                        },
                        items = state.list,
                        onItemClick = { salesBillItem ->

                        }
                    )
                }

                ProfitBottomPanel(
                    totalBill = state.totalBill,
                    totalCost = state.totalCost,
                    grossProfit = state.totalProfit,
                    billDiscount = totalDisc,
                )
            }
        }
    }
}

@Composable
private fun ProfitBottomPanel(
    totalBill: Double,
    totalCost: Double,
    grossProfit: Double,
    billDiscount: Double,
) {
    val totalProfit = grossProfit - billDiscount

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            SummaryAmount("Total Bill", totalBill, Modifier.weight(1f))
            Spacer(Modifier.width(24.dp))
            SummaryAmount("Total Cost", totalCost, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            SummaryAmount("Gross Profit", grossProfit, Modifier.weight(1f))
            Spacer(Modifier.width(24.dp))
            SummaryAmount("Bill Discount", billDiscount, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(profitBackground(totalProfit), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Total ${profitHeading(totalProfit)}",
                color = profitTextColor(totalProfit),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .weight(1f),
            )
            Text(
                text = "Rs. ${HP.formatDecimal(abs(totalProfit), addComma = true)}",
                color = profitTextColor(totalProfit),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// Heading on the left, amount on the right
@Composable
private fun SummaryAmount(
    heading: String,
    amount: Double,
    modifier: Modifier = Modifier,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = modifier,
    ) {
        Text(
            text = heading,
            color = textColor.copy(0.65f),
            fontSize = 13.sp,
            modifier = Modifier
                .weight(1f),
        )
        Text(
            text = HP.formatDecimal(amount, addComma = true),
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    items: List<SalesBillItems>,
    onItemClick: (SalesBillItems) -> Unit,
) {
    PullToRefreshList(
        modifier = modifier,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
    ) {
        item{
            Spacer(Modifier.height(4.dp))
        }
        items(items) { item ->
            SalesProfitItemCard(
                item = item,
                onClick = {
                    onItemClick(item)
                },
            )
        }
    }
}
