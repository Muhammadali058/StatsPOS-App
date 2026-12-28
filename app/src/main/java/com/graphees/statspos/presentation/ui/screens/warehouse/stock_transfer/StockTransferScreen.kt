package com.graphees.statspos.presentation.ui.screens.warehouse.stock_transfer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.TabLayout
import com.graphees.statspos.presentation.viewmodels.SharedViewModel

@Composable
fun StockTransferScreen(
    sharedViewModel: SharedViewModel,
    onAddButtonClick: (Long, Boolean, Long) -> Unit,
    onWarehouseEntryClick: (Long) -> Unit,
) {
    val tabs = listOf("Transfer Entry", "Posted Entries")
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabs.size }
    )

    val snackbarHostState = remember { SnackbarHostState() }
    Scaffold(
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding))

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            TabLayout(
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
                        StockTransferEntryBody(
                            mainSharedViewModel = sharedViewModel,
                            snackbarHostState = snackbarHostState,
                            onAddButtonClick = { updateId, isUpdated, warehouseId ->
                                onAddButtonClick(updateId, isUpdated, warehouseId)
                            },
                        )

                    1 ->
                        WarehouseEntriesBody(
                            sharedViewModel = sharedViewModel,
                            snackbarHostState = snackbarHostState,
                            onClick = { warehouseEntryId ->
                                onWarehouseEntryClick(warehouseEntryId)
                            },
                        )
                }
            }
        }
    }
}
