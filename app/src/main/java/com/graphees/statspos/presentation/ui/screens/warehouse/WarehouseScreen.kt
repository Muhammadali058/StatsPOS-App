package com.graphees.statspos.presentation.ui.screens.warehouse

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayout
import com.graphees.statspos.presentation.ui.components.TopAppBar
import com.graphees.statspos.presentation.ui.screens.warehouse.gatepass.AddUpdateGatepassScreen
import com.graphees.statspos.presentation.ui.screens.warehouse.gatepass.GatepassItemsScreen
import com.graphees.statspos.presentation.ui.screens.warehouse.gatepass.GatepassScreen
import com.graphees.statspos.presentation.ui.screens.warehouse.stock_transfer.AddUpdateStockTransferItemScreen
import com.graphees.statspos.presentation.ui.screens.warehouse.stock_transfer.StockTransferScreen
import com.graphees.statspos.presentation.ui.screens.warehouse.stock_transfer.WarehouseEntryItemsBody
import com.graphees.statspos.presentation.ui.screens.warehouse.warehouse.AddUpdateWarehouseScreen
import com.graphees.statspos.presentation.ui.screens.warehouse.warehouse.WarehousesScreen
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.receipt.ReceiptEntriesViewModel
import com.graphees.statspos.presentation.viewmodels.warehouse.gatepass.GatepassViewModel
import com.graphees.statspos.presentation.viewmodels.warehouse.warehouse.WarehousesViewModel
import kotlinx.serialization.Serializable

private sealed class Routes : NavKey {
    @Serializable
    data object Home : Routes()

    @Serializable
    data class AddUpdateWarehouse(val updateId: Long, val isUpdate: Boolean) : Routes()
    @Serializable
    data class AddUpdateStockTransferItem(
        val updateId: Long,
        val isUpdate: Boolean,
        val warehouseId: Long
    ) : Routes()
    @Serializable
    data class WarehouseEntryItems(val warehouseEntryId: Long) : Routes()

    @Serializable
    data class AddUpdateGatepass(
        val updateId: Long,
        val isUpdate: Boolean,
        val warehouseId: Long,
        val date: String
    ) : Routes()

    @Serializable
    data class GatepassItems(val gatepassId: Long) : Routes()

}

@Composable
fun WarehouseScreen(
    sharedViewModel: SharedViewModel,
    onBack: () -> Unit,
) {
    val backStack = rememberNavBackStack(Routes.Home)
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Routes.Home> {
                Home(
                    sharedViewModel = sharedViewModel,
                    onAddWarehouseClick = { updateId, isUpdate ->
                        navigate(Routes.AddUpdateWarehouse(updateId, isUpdate))
                    },
                    onAddStockTransferItemClick = { updateId, isUpdate, warehouseId ->
                        navigate(Routes.AddUpdateStockTransferItem(updateId, isUpdate, warehouseId))
                    },
                    onWarehouseEntryClick =  { warehouseEntryId ->
                        navigate(Routes.WarehouseEntryItems(warehouseEntryId))
                    },
                    onAddGatepassClick = { updateId, isUpdate, warehouseId, date ->
                        navigate(Routes.AddUpdateGatepass(updateId, isUpdate, warehouseId, date))
                    },
                    onGatepassItemsClick = { gatepassId->
                        navigate(Routes.GatepassItems(gatepassId))
                    },
                    onBack = {
                        onBack()
                    },
                )
            }
            entry<Routes.AddUpdateWarehouse> { key ->
                AddUpdateWarehouseScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.AddUpdateStockTransferItem> { key ->
                AddUpdateStockTransferItemScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    warehouseId = key.warehouseId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.WarehouseEntryItems> { key ->
                WarehouseEntryItemsBody(
                    warehouseEntryId = key.warehouseEntryId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.AddUpdateGatepass> { key ->
                AddUpdateGatepassScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    date = key.date,
                    warehouseId = key.warehouseId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.GatepassItems> { key ->
                GatepassItemsScreen (
                    sharedViewModel = sharedViewModel,
                    gatepassId = key.gatepassId,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}

@Composable
private fun Home(
    sharedViewModel: SharedViewModel,
    onAddWarehouseClick: (Long, Boolean) -> Unit,
    onAddStockTransferItemClick: (Long, Boolean, Long) -> Unit,
    onWarehouseEntryClick: (Long) -> Unit,
    onAddGatepassClick: (Long, Boolean, Long, String) -> Unit,
    onGatepassItemsClick: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val warehousesViewModel = hiltViewModel<WarehousesViewModel>()
    val gatepassViewModel = hiltViewModel<GatepassViewModel>()

    val warehousesState by warehousesViewModel.state.collectAsStateWithLifecycle()
    val gatepassState by gatepassViewModel.state.collectAsStateWithLifecycle()

    val tabs = listOf("Warehouses", "Transfer", "Gatepass")

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabs.size }
    )

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Warehouse",
                subTitle = when (pagerState.currentPage) {
                    0 -> {
                        "Total Warehouse: ${warehousesState.totalWarehouses}"
                    }
                    1 -> {
                        ""
                    }
                    2 -> {
                        "Total Gatepass: ${gatepassState.totalGatepasses}"
                    }
                    else -> {
                        ""
                    }
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                        WarehousesScreen(
                            sharedViewModel = sharedViewModel,
                            viewModel = warehousesViewModel,
                            onAddButtonClick = onAddWarehouseClick,
                        )
                    1 ->
                        StockTransferScreen(
                            sharedViewModel = sharedViewModel,
                            onAddButtonClick = onAddStockTransferItemClick,
                            onWarehouseEntryClick = onWarehouseEntryClick,
                        )
                    2 ->
                        GatepassScreen (
                            sharedViewModel = sharedViewModel,
                            viewModel = gatepassViewModel,
                            onAddButtonClick = onAddGatepassClick,
                            onGatepassItemsClick = onGatepassItemsClick,
                        )

                }
            }
        }
    }
}
