package com.graphees.statspos.presentation.ui.screens.main.main.home.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppIconButton
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.SegmentedTabsLayoutScrollable
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.viewmodels.reports.ReportsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent

@Composable
fun HomeReportsCard(
    reportsViewModel: ReportsViewModel,
    modifier: Modifier,
) {
    val state by reportsViewModel.state.collectAsStateWithLifecycle()
    val event by reportsViewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var isRefreshing by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = reportsViewModel::onEvent,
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


    if (HP.userRights.reports == true) {
        val tabs = buildList {
            if (HP.userRights.salesReport == true) add("Sales")
            if (HP.userRights.purchaseReport == true) add("Purchase")
            if (HP.userRights.profitReport == true) add("Profit")
            if (HP.userRights.stockReport == true) add("Stock")
            if (HP.userRights.accountsReport == true) add("Accounts")
            if (HP.userRights.accountsReport == true) add("Cash")
        }

        val pagerState = rememberPagerState(
            initialPage = 0,
            pageCount = { tabs.size }
        )

        Column(
            modifier = modifier
                .fillMaxWidth(),
        ) {
            // region Header
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(top = 12.dp, bottom = 4.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DEFAULT_RADIUS))
                            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            modifier = Modifier
                                .padding(10.dp),
                            icon = R.drawable.reports,
                            size = 20.dp,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    Spacer(Modifier.width(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Daily Summary",
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                AppIconButton(
                    icon = R.drawable.ic_refresh,
                    onClick = {
                        isRefreshing = true
                    }
                )
                Spacer(Modifier.width(12.dp))
            }
            // endregion

            SegmentedTabsLayoutScrollable(
                pagerState = pagerState,
                tabs = tabs,
                showDivider = false,
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth(),
            ) { page ->
                when (tabs[page]) {
                    "Sales" ->
                        SalesReportCard(
                            reportsViewModel = reportsViewModel,
                            isRefreshing = isRefreshing,
                            afterRefresh = {
                                isRefreshing = false
                            }
                        )

                    "Purchase" ->
                        PurchaseReportCard(
                            reportsViewModel = reportsViewModel,
                            isRefreshing = isRefreshing,
                            afterRefresh = {
                                isRefreshing = false
                            }
                        )

                    "Profit" ->
                        ProfitReportCard(
                            reportsViewModel = reportsViewModel,
                            isRefreshing = isRefreshing,
                            afterRefresh = {
                                isRefreshing = false
                            }
                        )

                    "Stock" ->
                        StockReportCard(
                            reportsViewModel = reportsViewModel,
                            isRefreshing = isRefreshing,
                            afterRefresh = {
                                isRefreshing = false
                            }
                        )

                    "Accounts" ->
                        AccountsReportCard(
                            reportsViewModel = reportsViewModel,
                            isRefreshing = isRefreshing,
                            afterRefresh = {
                                isRefreshing = false
                            }
                        )

                    "Cash" ->
                        CashReportCard(
                            reportsViewModel = reportsViewModel,
                            isRefreshing = isRefreshing,
                            afterRefresh = {
                                isRefreshing = false
                            }
                        )
                }
            }
        }
    }
}