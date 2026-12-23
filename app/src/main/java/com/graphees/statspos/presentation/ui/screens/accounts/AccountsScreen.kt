package com.graphees.statspos.presentation.ui.screens.accounts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.R
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.presentation.ui.components.AppDropdownMenu
import com.graphees.statspos.presentation.ui.components.AppIcon
import com.graphees.statspos.presentation.ui.components.DropdownItem
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayout
import com.graphees.statspos.presentation.ui.components.TopAppBar
import com.graphees.statspos.presentation.ui.screens.BottomRoutes
import com.graphees.statspos.presentation.ui.screens.accounts.account_categories.AccountCategoriesScreen
import com.graphees.statspos.presentation.ui.screens.accounts.banks.AddUpdateBankScreen
import com.graphees.statspos.presentation.ui.screens.accounts.banks.BankStatementScreen
import com.graphees.statspos.presentation.ui.screens.accounts.banks.BanksScreen
import com.graphees.statspos.presentation.ui.screens.accounts.customers.AddUpdateCustomerScreen
import com.graphees.statspos.presentation.ui.screens.accounts.customers.CustomersScreen
import com.graphees.statspos.presentation.ui.screens.accounts.entries.LedgerScreen
import com.graphees.statspos.presentation.ui.screens.accounts.suppliers.AddUpdateSupplierScreen
import com.graphees.statspos.presentation.ui.screens.accounts.suppliers.SuppliersScreen
import com.graphees.statspos.presentation.ui.screens.accounts.vendors.AddUpdateVendorScreen
import com.graphees.statspos.presentation.ui.screens.accounts.vendors.VendorsScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.HelpScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.PaymentScreen
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.banks.BanksViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.customers.CustomersViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.suppliers.SuppliersViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.vendors.VendorsViewModel
import com.graphees.statspos.utils.HP
import kotlinx.serialization.Serializable

private sealed class Routes : NavKey {
    @Serializable
    data object Home : Routes()

    @Serializable
    data class AddUpdateCustomer(val updateId: Long, val isUpdate: Boolean) : Routes()

    @Serializable
    data class AddUpdateVendor(val updateId: Long, val isUpdate: Boolean) : Routes()

    @Serializable
    data class AddUpdateSupplier(val updateId: Long, val isUpdate: Boolean) : Routes()

    @Serializable
    data class AddUpdateBank(val updateId: Long, val isUpdate: Boolean) : Routes()

    @Serializable
    data class Ledger(val account: Accounts) : Routes()

    @Serializable
    data class BankStatement(val account: Accounts) : Routes()

    @Serializable
    data object AccountCategories : Routes()
    @Serializable
    data object Payment : Routes()

    @Serializable
    data object Help : Routes()


}

@Composable
fun AccountsScreen(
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
                    onAccountCategoriesClick = {
                        navigate(Routes.AccountCategories)
                    },
                    onAddCustomerClick = { updateId, isUpdate ->
                        navigate(Routes.AddUpdateCustomer(updateId, isUpdate))
                    },
                    onAddVendorClick = { updateId, isUpdate ->
                        navigate(Routes.AddUpdateVendor(updateId, isUpdate))
                    },
                    onAddSupplierClick = { updateId, isUpdate ->
                        navigate(Routes.AddUpdateSupplier(updateId, isUpdate))
                    },
                    onAddBankClick = { updateId, isUpdate ->
                        navigate(Routes.AddUpdateBank(updateId, isUpdate))
                    },
                    onLedgerClick = { account ->
                        navigate(Routes.Ledger(account))
                    },
                    onBankStatementClick = { account ->
                        navigate(Routes.BankStatement(account))
                    },
                    onBack = {
                        onBack()
                    },
                )
            }
            entry<Routes.AddUpdateCustomer> { key ->
                AddUpdateCustomerScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    onUpgradeClick = {
                        navigate(Routes.Payment)
                    },
                    onHelpClick = {
                        navigate(Routes.Help)
                    },
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.AddUpdateVendor> { key ->
                AddUpdateVendorScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    onUpgradeClick = {
                        navigate(Routes.Payment)
                    },
                    onHelpClick = {
                        navigate(Routes.Help)
                    },
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.AddUpdateSupplier> { key ->
                AddUpdateSupplierScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.AddUpdateBank> { key ->
                AddUpdateBankScreen(
                    sharedViewModel = sharedViewModel,
                    updateId = key.updateId,
                    isUpdate = key.isUpdate,
                    onBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<Routes.Ledger> { key ->
                LedgerScreen(
                    account = key.account,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.BankStatement> { key ->
                BankStatementScreen(
                    account = key.account,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.AccountCategories> {
                AccountCategoriesScreen (
                    sharedViewModel = sharedViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.Payment> {
                PaymentScreen(
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<Routes.Help> {
                HelpScreen(
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
        }
    )
}

@Composable
private fun Home(
    sharedViewModel: SharedViewModel,
    onAccountCategoriesClick: () -> Unit,
    onAddCustomerClick: (Long, Boolean) -> Unit,
    onAddVendorClick: (Long, Boolean) -> Unit,
    onAddSupplierClick: (Long, Boolean) -> Unit,
    onAddBankClick: (Long, Boolean) -> Unit,
    onLedgerClick: (Accounts) -> Unit,
    onBankStatementClick: (Accounts) -> Unit,
    onBack: () -> Unit,
) {
    val customersViewModel = hiltViewModel<CustomersViewModel>()
    val vendorsViewModel = hiltViewModel<VendorsViewModel>()
    val suppliersViewModel = hiltViewModel<SuppliersViewModel>()
    val banksViewModel = hiltViewModel<BanksViewModel>()

    val customersState by customersViewModel.state.collectAsStateWithLifecycle()
    val vendorsState by vendorsViewModel.state.collectAsStateWithLifecycle()
    val suppliersState by suppliersViewModel.state.collectAsStateWithLifecycle()
    val banksState by banksViewModel.state.collectAsStateWithLifecycle()

    val tabs = buildList {
        if (HP.userRights.customers == true) add("Customers")
        if (HP.userRights.vendors == true) add("Vendors")
        if (HP.userRights.suppliers == true) add("Suppliers")
        if (HP.userRights.banks == true) add("Banks")
    }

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
                title = "Accounts",
                subTitle = when (tabs[pagerState.currentPage]) {
                    "Customers" -> {
                        "Total Customers: ${customersState.totalCustomers}"
                    }
                    "Vendors" -> {
                        "Total Vendors: ${vendorsState.totalVendors}"
                    }
                    "Suppliers" -> {
                        "Total Suppliers: ${suppliersState.totalSuppliers}"
                    }
                    "Banks" -> {
                        "Total Banks: ${banksState.totalBanks}"
                    }
                    else -> {
                        ""
                    }
                },
                actions = {
                    Row {
                        IconButton(
                            onClick = {
                                onAccountCategoriesClick()
                            }
                        ) {
                            AppIcon(
                                icon = R.drawable.account_categories,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 20.dp
                            )
                        }
                    }
                }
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
                when (tabs[page]) {
                    "Customers" ->
                        CustomersScreen(
                            sharedViewModel = sharedViewModel,
                            viewModel = customersViewModel,
                            onAddButtonClick = onAddCustomerClick,
                            onLedgerClick = onLedgerClick,
                        )
                    "Vendors" ->
                        VendorsScreen(
                            sharedViewModel = sharedViewModel,
                            viewModel = vendorsViewModel,
                            onAddButtonClick = onAddVendorClick,
                            onLedgerClick = onLedgerClick,
                        )
                    "Suppliers" ->
                        SuppliersScreen (
                            sharedViewModel = sharedViewModel,
                            viewModel = suppliersViewModel,
                            onAddButtonClick = onAddSupplierClick,
                            onLedgerClick = onLedgerClick,
                        )
                    "Banks" ->
                        BanksScreen (
                            sharedViewModel = sharedViewModel,
                            viewModel = banksViewModel,
                            onAddButtonClick = onAddBankClick,
                            onBankStatementClick = onBankStatementClick,
                        )

                }
            }
        }
    }
}
