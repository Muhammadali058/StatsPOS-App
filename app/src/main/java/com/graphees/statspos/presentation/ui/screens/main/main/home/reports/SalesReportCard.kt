package com.graphees.statspos.presentation.ui.screens.main.main.home.reports

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.AppHorizontalDivider
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.HomeReportCard
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.TrendChartNew
import com.graphees.statspos.presentation.ui.screens.reports.TodayBox
import com.graphees.statspos.presentation.viewmodels.reports.ReportsViewModel
import com.graphees.statspos.presentation.viewmodels.reports.SalesReportsViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent

@Composable
fun SalesReportCard(
    reportsViewModel: ReportsViewModel,
    isRefreshing: Boolean,
    afterRefresh: () -> Unit,
) {
    val reportsState by reportsViewModel.state.collectAsStateWithLifecycle()

    val viewModel = hiltViewModel<SalesReportsViewModel>()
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

    if (showErrorDialog) {
        ErrorDialog(
            error = state.error,
            onDismiss = {
                showErrorDialog = false
            },
        )
    }

    LaunchedEffect(isRefreshing) {
        if(isRefreshing) {
            reportsViewModel.loadMainReports{
                viewModel.loadChartReport {
                    afterRefresh()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            viewModel.loadChartReport()
            viewModel.setHasLoadedOnce(true)
        }
    }

    Box(
        Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxSize(),
        ) {
            HomeReportCard(
                heading = "Sales",
                subHeading = "Summary of sales",
                icon = R.drawable.sales_report,
            ) {
                // region Report
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                    ) {
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Cash Sales",
                            value = "Rs.${
                                HP.formatDecimal(
                                    reportsState.mainReport.cashSales,
                                    numberOfDecimals = 0,
                                    addComma = true
                                )
                            }",
                        )
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Credit Sales",
                            value = "Rs.${
                                HP.formatDecimal(
                                    reportsState.mainReport.creditSales,
                                    numberOfDecimals = 0,
                                    addComma = true
                                )
                            }",
                        )
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Returns",
                            value = "Rs.${
                                HP.formatDecimal(
                                    reportsState.mainReport.salesReturns,
                                    numberOfDecimals = 0,
                                    addComma = true
                                )
                            }",
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                    ) {
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Total Sales",
                            value = "Rs.${
                                HP.formatDecimal(
                                    reportsState.mainReport.totalSales,
                                    numberOfDecimals = 0,
                                    addComma = true
                                )
                            }",
                        )
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Total Invoices",
                            value = reportsState.mainReport.totalSalesBills.toString(),
                        )
                    }
                }
                // endregion

                AppHorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    TrendChartNew(
                        chartFor = "Sales",
                        chartReport = state.chartReport,
                        chartDuration = state.chartDuration,
                        onChartDurationChange = viewModel::onChartDurationChange
                    )
                }
            }
        }

        if (isRefreshing) {
            ProgressBarLayout()
        }
    }
}