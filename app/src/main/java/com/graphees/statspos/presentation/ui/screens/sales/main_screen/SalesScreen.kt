package com.graphees.statspos.presentation.ui.screens.sales.main_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.graphees.statspos.domain.models.sales.SalesBills
import com.graphees.statspos.presentation.ui.components.AccessDeniedBox
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayout
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPostedBillsViewModel
import com.graphees.statspos.utils.HP

@Composable
fun SalesScreen(
    sharedViewModel: SharedViewModel,
    salesPendingBillsViewModel:SalesPendingBillsViewModel,
    salesPostedBillsViewModel:SalesPostedBillsViewModel,
    pagerState: PagerState,
    onViewClick: (SalesBills) -> Unit,
    onAddUpdateButtonClick: (Long, Boolean, Boolean, SalesBills?) -> Unit,
    onUpgradeClick: () -> Unit,
    onHelpClick: () -> Unit,
) {
    val tabs = listOf("Pending Bills", "Posted Bills")
//    val pagerState = rememberPagerState(
//        initialPage = 0,
//        pageCount = { tabs.size }
//    )

    if (HP.userRights.sales == true) {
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
                        SalesPendingBillsBody(
                            sharedViewModel = sharedViewModel,
                            viewModel = salesPendingBillsViewModel,
                            onAddUpdateButtonClick = { invoiceId, isPendingBill, salesBills ->
                                onAddUpdateButtonClick(invoiceId, isPendingBill, false, salesBills)
                            },
                            onUpgradeClick = onUpgradeClick,
                            onHelpClick = onHelpClick,
                        )

                    1 ->
                        SalesPostedBillsBody(
                            sharedViewModel = sharedViewModel,
                            viewModel = salesPostedBillsViewModel,
                            onViewClick = onViewClick,
                            onAddUpdateButtonClick = { invoiceId, isPostedBill, salesBills ->
                                onAddUpdateButtonClick(invoiceId, false, isPostedBill, salesBills)
                            },
                        )
                }
            }
        }
    } else {
        AccessDeniedBox()
    }
}
