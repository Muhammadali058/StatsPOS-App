package com.graphees.statspos.presentation.ui.screens.main.main.home.reports

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.HomeReportCard
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.screens.reports.TodayBox
import com.graphees.statspos.presentation.viewmodels.reports.ReportsViewModel
import com.graphees.statspos.utils.HP

@Composable
fun StockReportCard(
    reportsViewModel: ReportsViewModel,
    isRefreshing: Boolean,
    afterRefresh: () -> Unit,
) {
    val reportsState by reportsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(isRefreshing) {
        if(isRefreshing) {
            reportsViewModel.loadMainReports{
                afterRefresh()
            }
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
                heading = "Stock",
                subHeading = "Value of current stock",
                icon = R.drawable.stock_report,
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
                            text = "Stock at Retail",
                            value = "Rs.${HP.formatDecimal(reportsState.mainReport.stockAtRetail, numberOfDecimals = 0, addComma = true)}",
                        )
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Stock at Wholesale",
                            value = "Rs.${HP.formatDecimal(reportsState.mainReport.stockAtWholesale, numberOfDecimals = 0, addComma = true)}",
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                    ) {
                        TodayBox(
                            modifier = Modifier
                                .weight(1f),
                            text = "Stock at Cost",
                            value = "Rs.${HP.formatDecimal(reportsState.mainReport.stockAtCost, numberOfDecimals = 0, addComma = true)}",
                        )
                    }
                }
                // endregion
            }
        }

        if (isRefreshing) {
            ProgressBarLayout()
        }
    }
}