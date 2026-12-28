package com.graphees.statspos.presentation.ui.screens.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.graphees.statspos.presentation.ui.components.others.SegmentedTabsLayoutScrollable
import com.graphees.statspos.presentation.ui.screens.reports.accounts.AccountsReportsBody
import com.graphees.statspos.presentation.ui.screens.reports.items.ItemsReportsBody
import com.graphees.statspos.presentation.ui.screens.reports.profit.ProfitReportsBody
import com.graphees.statspos.presentation.ui.screens.reports.purchase.PurchaseReportsBody
import com.graphees.statspos.presentation.ui.screens.reports.sales.SalesReportsBody
import com.graphees.statspos.presentation.ui.screens.reports.stock.StockReportsBody
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.utils.HP

@Composable
fun ReportsBody(
    sharedViewModel: SharedViewModel,
    onSearchItemClick: () -> Unit,
    onManageShiftClick: () -> Unit,
    onManageCashClick: () -> Unit,
) {
    val tabs = buildList {
        if (HP.userRights.salesReport == true) add("Sales")
        if (HP.userRights.purchaseReport == true) add("Purchase")
        if (HP.userRights.profitReport == true) add("Profit")
        if (HP.userRights.stockReport == true) add("Stock")
        if (HP.userRights.accountsReport == true) add("Accounts")
        if (HP.userRights.itemsReport == true) add("Items")
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabs.size }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        SegmentedTabsLayoutScrollable(
            pagerState = pagerState,
            tabs = tabs,
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize(),
        ) { page ->
            when (tabs[page]) {
                "Sales" ->
                    SalesReportsBody(
                        sharedViewModel = sharedViewModel,
                        onSearchItemClick = onSearchItemClick,
                    )
                "Purchase" ->
                    PurchaseReportsBody (
                        sharedViewModel = sharedViewModel,
                        onSearchItemClick = onSearchItemClick,
                    )
                "Profit" ->
                    ProfitReportsBody(
                        sharedViewModel = sharedViewModel,
                        onSearchItemClick = onSearchItemClick,
                    )
                "Stock" ->
                    StockReportsBody (
                        sharedViewModel = sharedViewModel,
                        onSearchItemClick = onSearchItemClick,
                    )
                "Accounts" ->
                    AccountsReportsBody(
                        sharedViewModel = sharedViewModel,
                        onManageShiftClick = onManageShiftClick,
                        onManageCashClick = onManageCashClick,
                    )
                "Items" ->
                    ItemsReportsBody (
                        sharedViewModel = sharedViewModel,
                        onSearchItemClick = onSearchItemClick,
                    )

            }
        }
    }
}
