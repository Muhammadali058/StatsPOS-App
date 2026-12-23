package com.graphees.statspos.presentation.ui.screens.purchase.main_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.graphees.statspos.domain.models.purchase.PurchaseBills
import com.graphees.statspos.presentation.ui.components.AccessDeniedBox
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayout
import com.graphees.statspos.presentation.ui.components.TabLayout
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.main_screen.PurchasePendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.main_screen.PurchasePostedBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPostedBillsViewModel
import com.graphees.statspos.utils.HP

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
    val tabs = listOf("Pending Bills", "Posted Bills")
//    val pagerState = rememberPagerState(
//        initialPage = 0,
//        pageCount = { tabs.size }
//    )

    if (HP.userRights.purchase == true) {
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
                                onAddUpdateButtonClick(invoiceId, false, isPostedBill, purchaseBill)
                            },
                        )
                }
            }
        }
    } else {
        AccessDeniedBox()
    }
}
