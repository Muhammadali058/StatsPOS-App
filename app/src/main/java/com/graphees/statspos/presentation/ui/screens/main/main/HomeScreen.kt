package com.graphees.statspos.presentation.ui.screens.main.main

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.R
import com.graphees.statspos.domain.models.main.Branches
import com.graphees.statspos.domain.models.reports.MainReport
import com.graphees.statspos.presentation.ui.components.AppDropdownMenu
import com.graphees.statspos.presentation.ui.components.AppIcon
import com.graphees.statspos.presentation.ui.components.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.AppSwitch
import com.graphees.statspos.presentation.ui.components.AppText
import com.graphees.statspos.presentation.ui.components.BOTTOM_DESTINATIONS
import com.graphees.statspos.presentation.ui.components.BottomBar
import com.graphees.statspos.presentation.ui.components.DropdownItem
import com.graphees.statspos.presentation.ui.components.ErrorDialog
import com.graphees.statspos.presentation.ui.components.ImageView
import com.graphees.statspos.presentation.ui.components.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.PullToRefreshLayout
import com.graphees.statspos.presentation.ui.components.SegmentedTabsLayoutScrollable
import com.graphees.statspos.presentation.ui.components.SubscriptionExpiredBottomSheet
import com.graphees.statspos.presentation.ui.components.TopAppBar
import com.graphees.statspos.presentation.ui.components.TopItem
import com.graphees.statspos.presentation.ui.components.UpgradeToPremiumBottomSheet
import com.graphees.statspos.presentation.ui.screens.BottomRoutes
import com.graphees.statspos.presentation.ui.screens.TopRoutes
import com.graphees.statspos.presentation.ui.screens.items.ItemsScreen
import com.graphees.statspos.presentation.ui.screens.main.main.home.ItemsToExpireCard
import com.graphees.statspos.presentation.ui.screens.main.main.home.LessSellingItemsCard
import com.graphees.statspos.presentation.ui.screens.main.main.home.LowStockItemsCard
import com.graphees.statspos.presentation.ui.screens.main.main.home.MostSellingItemsCard
import com.graphees.statspos.presentation.ui.screens.main.main.home.PendingPaymentsCard
import com.graphees.statspos.presentation.ui.screens.main.main.home.extras.createPaymentReminderImage
import com.graphees.statspos.presentation.ui.screens.purchase.main_screen.PurchaseScreen
import com.graphees.statspos.presentation.ui.screens.reports.ReportsBody
import com.graphees.statspos.presentation.ui.screens.reports.TodayAccounts
import com.graphees.statspos.presentation.ui.screens.reports.TodayCashAccount
import com.graphees.statspos.presentation.ui.screens.reports.TodayProfit
import com.graphees.statspos.presentation.ui.screens.reports.TodayPurchase
import com.graphees.statspos.presentation.ui.screens.reports.TodaySales
import com.graphees.statspos.presentation.ui.screens.reports.TodayStock
import com.graphees.statspos.presentation.ui.screens.sales.main_screen.SalesScreen
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.ui.utils.Navigator
import com.graphees.statspos.presentation.ui.utils.rememberNavigationState
import com.graphees.statspos.presentation.ui.utils.shareFileToWhatsApp
import com.graphees.statspos.presentation.ui.utils.toEntries
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.items.ItemsViewModel
import com.graphees.statspos.presentation.viewmodels.main.LocalDataViewModel
import com.graphees.statspos.presentation.viewmodels.main.MainViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.main_screen.PurchasePendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.purchase.main_screen.PurchasePostedBillsViewModel
import com.graphees.statspos.presentation.viewmodels.reports.ReportsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPendingBillsViewModel
import com.graphees.statspos.presentation.viewmodels.sales.main_screen.SalesPostedBillsViewModel
import com.graphees.statspos.utils.DB
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.ThemeMode
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun HomeScreen(
    sharedViewModel: SharedViewModel,
    onLogout: () -> Unit,
    onTopRouteClick: (NavKey) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val localDataViewModel = hiltViewModel<LocalDataViewModel>()

    // Items
    val itemsViewModel = hiltViewModel<ItemsViewModel>()
    val itemsState by itemsViewModel.state.collectAsStateWithLifecycle()

    // Sales
    val salesTabs = listOf("Pending Bills", "Posted Bills")
    val salesPagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { salesTabs.size }
    )
    val salesPendingBillsViewModel = hiltViewModel<SalesPendingBillsViewModel>()
    val salesPendingBillsState by salesPendingBillsViewModel.state.collectAsStateWithLifecycle()
    val salesPostedBillsViewModel = hiltViewModel<SalesPostedBillsViewModel>()
    val salesPostedBillsState by salesPostedBillsViewModel.state.collectAsStateWithLifecycle()

    // Purchase
    val purchaseTabs = listOf("Pending Bills", "Posted Bills")
    val purchasePagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { purchaseTabs.size }
    )
    val purchasePendingBillsViewModel = hiltViewModel<PurchasePendingBillsViewModel>()
    val purchasePendingBillsState by purchasePendingBillsViewModel.state.collectAsStateWithLifecycle()
    val purchasePostedBillsViewModel = hiltViewModel<PurchasePostedBillsViewModel>()
    val purchasePostedBillsState by purchasePostedBillsViewModel.state.collectAsStateWithLifecycle()

    val viewModel = hiltViewModel<MainViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val activity = LocalActivity.current as Activity
    var branches by remember { mutableStateOf<List<Branches>>(emptyList()) }
    var showBranchesList by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showUpgradeToPremiumSheet by remember { mutableStateOf(false) }
    var showPayNowBottomSheet by remember { mutableStateOf(false) }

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

    // Check App Subscription
    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            if (HP.appSubscription.isActive == true && HP.appSubscription.expiryDays!! <= 0) {
                showPayNowBottomSheet = true
            }

            viewModel.setHasLoadedOnce(true)
        }
    }

    // Navigation
    val navigationState = rememberNavigationState(
        startRoute = BottomRoutes.Home,
        topLevelRoutes = BOTTOM_DESTINATIONS.keys,
        serializersModules = SerializersModule {
            polymorphic(NavKey::class) {
                subclass(BottomRoutes.Home::class, BottomRoutes.Home.serializer())
                subclass(BottomRoutes.Items::class, BottomRoutes.Items.serializer())
                subclass(BottomRoutes.Sales::class, BottomRoutes.Sales.serializer())
                subclass(BottomRoutes.Purchase::class, BottomRoutes.Purchase.serializer())
                subclass(BottomRoutes.Reports::class, BottomRoutes.Reports.serializer())
            }
        }
    )
    val bottomNavigator = remember { Navigator(navigationState) }

    // Only for NavigationDrawer
    BackHandler(drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    if (showUpgradeToPremiumSheet) {
        UpgradeToPremiumBottomSheet(
            onDismiss = {
                showUpgradeToPremiumSheet = false
            },
            onUpgradeClick = {
                onTopRouteClick(TopRoutes.Payment)
            },
            onContactClick = {
                onTopRouteClick(TopRoutes.Help)
            }
        )
    }

    if (showPayNowBottomSheet) {
        SubscriptionExpiredBottomSheet(
            onDismiss = {
                showPayNowBottomSheet = false
            },
            onPayNowClick = {
                onTopRouteClick(TopRoutes.Payment)
            },
            onContactClick = {
                onTopRouteClick(TopRoutes.Help)
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawer(
                viewModel = localDataViewModel,
                onClick = { key ->
                    onTopRouteClick(key)
                    scope.launch { drawerState.close() }
                },
                onUpgradeToPremiumClick = {
                    showUpgradeToPremiumSheet = true
                    scope.launch { drawerState.close() }
                },
                onSubscriptionsClick = {
                    onTopRouteClick(TopRoutes.Subscriptions)
                    scope.launch { drawerState.close() }
                },
            )
        },
    ) {
        Scaffold(
            snackbarHost = {
                AppSnackbarHost(
                    snackbarHostState = snackbarHostState,
                )
            },
            topBar = {
                TopAppBar(
                    navigationIcon = Icons.Default.Menu,
                    onNavigationClick = {
                        scope.launch {
                            drawerState.apply {
                                if (isClosed) open() else close()
                            }
                        }
                    },
                    title = when (navigationState.selectedRoute) {
                        BottomRoutes.Items -> {
                            "Items"
                        }

                        BottomRoutes.Sales -> {
                            "Sales"
                        }

                        BottomRoutes.Purchase -> {
                            "Purchase"
                        }

                        BottomRoutes.Reports -> {
                            "Reports"
                        }

                        else -> {
                            "StatsPOS"
                        }
                    },
                    subTitle = when (navigationState.selectedRoute) {
                        BottomRoutes.Items -> {
                            "Total Items: ${itemsState.totalItems}"
                        }

                        BottomRoutes.Sales -> {
                            when (salesPagerState.currentPage) {
                                0 ->
                                    "Pending Bills: ${salesPendingBillsState.totalBills}"

                                else -> {
                                    "Posted Bills: ${salesPostedBillsState.totalBills}"
                                }
                            }
                        }

                        BottomRoutes.Purchase -> {
                            when (purchasePagerState.currentPage) {
                                0 ->
                                    "Pending Bills: ${purchasePendingBillsState.totalBills}"

                                else -> {
                                    "Posted Bills: ${purchasePostedBillsState.totalBills}"
                                }
                            }
                        }

                        BottomRoutes.Reports -> {
                            ""
                        }

                        else -> {
                            ""
                        }
                    },
                    actions = {
                        Row {
                            if (navigationState.selectedRoute == BottomRoutes.Home) {
                                if (HP.appSubscription.isActive == true) {
                                    IconButton(
                                        onClick = {
                                            onTopRouteClick(TopRoutes.Subscriptions)
                                        }
                                    ) {
                                        AppIcon(
                                            icon = R.drawable.subscription,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            size = 20.dp
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            showUpgradeToPremiumSheet = true
                                        }
                                    ) {
                                        AppIcon(
                                            icon = R.drawable.upgrade_to_premium,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            size = 22.dp
                                        )
                                    }
                                }
                            }

                            if (navigationState.selectedRoute == BottomRoutes.Sales && HP.userRights.settings == true) {
                                IconButton(
                                    onClick = {
                                        onTopRouteClick(TopRoutes.SalesSettings)
                                    }
                                ) {
                                    AppIcon(
                                        icon = Icons.Default.Settings,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        size = 24.dp
                                    )
                                }
                            }

                            if (navigationState.selectedRoute == BottomRoutes.Items) {
                                IconButton(
                                    onClick = {
                                        onTopRouteClick(TopRoutes.Categories)
                                    }
                                ) {
                                    AppIcon(
                                        icon = R.drawable.categories,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        size = 22.dp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onTopRouteClick(TopRoutes.Packages)
                                    }
                                ) {
                                    AppIcon(
                                        icon = R.drawable.packages,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        size = 22.dp
                                    )
                                }
                            }

                            if (navigationState.selectedRoute == BottomRoutes.Purchase) {
                                IconButton(
                                    onClick = {
                                        onTopRouteClick(TopRoutes.PurchaseOrders)
                                    }
                                ) {
                                    AppIcon(
                                        icon = R.drawable.purchase_orders,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        size = 20.dp
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    menuExpanded = true
                                }
                            ) {
                                AppIcon(
                                    icon = Icons.Default.MoreVert,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AppDropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                modifier = Modifier
                                    .width(200.dp),
                            ) {
                                if (HP.user.isMainUser == true) {
                                    DropdownItem(
                                        text = "Update branches",
                                        icon = {
                                            AppIcon(R.drawable.update, size = 20.dp)
                                        },
                                        onClick = {
                                            menuExpanded = false

                                            viewModel.updateBranches {
                                                context.showToast("Branches updated successfully")
                                            }
                                        }
                                    )
                                    DropdownItem(
                                        text = "Change branch",
                                        icon = {
                                            AppIcon(R.drawable.branch, size = 20.dp)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            scope.launch {
                                                branches = localDataViewModel.getBranches().first()
                                                showBranchesList = true
                                            }
                                        }
                                    )
                                }

                                DropdownItem(
                                    text = "Reset",
                                    icon = {
                                        AppIcon(R.drawable.reset, size = 20.dp)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        scope.launch {
                                            localDataViewModel.setClientId(0)
                                            activity.finish()
                                        }
                                    }
                                )

                                DropdownItem(
                                    text = "Logout",
                                    icon = {
                                        AppIcon(R.drawable.logout, size = 20.dp)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onLogout()
                                    }
                                )

                                DropdownItem(
                                    text = "Help",
                                    icon = {
                                        AppIcon(R.drawable.help, size = 20.dp)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onTopRouteClick(TopRoutes.Help)
                                    }
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                BottomBar(
                    items = BOTTOM_DESTINATIONS,
                    selectedKey = navigationState.selectedRoute,
                    onSelectKey = { key ->
                        bottomNavigator.navigate(key)
                    }
                )
            }
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    Modifier
                        .fillMaxSize(),
                ) {
                    NavDisplay(
                        modifier = Modifier
                            .fillMaxSize(),
                        onBack = bottomNavigator::goBack,
                        entries = navigationState.toEntries(
                            entryProvider {
                                entry<BottomRoutes.Home> {
                                    HomeBody(
                                        onTopRouteClick = { key ->
                                            onTopRouteClick(key)
                                        }
                                    )
                                }
                                entry<BottomRoutes.Items> {
                                    ItemsScreen(
                                        sharedViewModel = sharedViewModel,
                                        viewModel = itemsViewModel,
                                        onAddButtonClick = { updateId, isUpdate ->
                                            onTopRouteClick(
                                                TopRoutes.AddUpdateItem(
                                                    updateId,
                                                    isUpdate
                                                )
                                            )
                                        }
                                    )
                                }
                                entry<BottomRoutes.Sales> {
                                    SalesScreen(
                                        sharedViewModel = sharedViewModel,
                                        salesPendingBillsViewModel = salesPendingBillsViewModel,
                                        salesPostedBillsViewModel = salesPostedBillsViewModel,
                                        pagerState = salesPagerState,
                                        onViewClick = { salesBill ->
                                            onTopRouteClick(TopRoutes.ViewSalesBillItems(salesBill))
                                        },
                                        onAddUpdateButtonClick = { updateId, isPendingBill, isPostedBill, salesBill ->
                                            onTopRouteClick(
                                                TopRoutes.AddUpdateSales(
                                                    updateId,
                                                    isPendingBill,
                                                    isPostedBill,
                                                    salesBill
                                                )
                                            )
                                        },
                                        onUpgradeClick = {
                                            onTopRouteClick(TopRoutes.Payment)
                                        },
                                        onHelpClick = {
                                            onTopRouteClick(TopRoutes.Help)
                                        },
                                    )
                                }
                                entry<BottomRoutes.Purchase> {
                                    PurchaseScreen(
                                        sharedViewModel = sharedViewModel,
                                        purchasePendingBillsViewModel = purchasePendingBillsViewModel,
                                        purchasePostedBillsViewModel = purchasePostedBillsViewModel,
                                        pagerState = purchasePagerState,
                                        onViewClick = { purchaseBill ->
                                            onTopRouteClick(
                                                TopRoutes.ViewPurchaseBillItems(
                                                    purchaseBill
                                                )
                                            )
                                        },
                                        onAddUpdateButtonClick = { updateId, isPendingBill, isPostedBill, purchaseBill ->
                                            onTopRouteClick(
                                                TopRoutes.AddUpdatePurchase(
                                                    updateId,
                                                    isPendingBill,
                                                    isPostedBill,
                                                    purchaseBill
                                                )
                                            )
                                        },
                                        onUpgradeClick = {
                                            onTopRouteClick(TopRoutes.Payment)
                                        },
                                        onHelpClick = {
                                            onTopRouteClick(TopRoutes.Help)
                                        },
                                    )
                                }
                                entry<BottomRoutes.Reports> {
                                    ReportsBody(
                                        sharedViewModel = sharedViewModel,
                                        onSearchItemClick = {
                                            onTopRouteClick(TopRoutes.SearchItem)
                                        },
                                        onManageShiftClick = {
                                            onTopRouteClick(TopRoutes.ManageShift)
                                        },
                                        onManageCashClick = {
                                            onTopRouteClick(TopRoutes.ManageCash)
                                        },
                                    )
                                }
                            }
                        )
                    )
                }

                if (showBranchesList) {
                    BranchesList(
                        branches = branches,
                        onDismiss = {
                            showBranchesList = false
                        },
                        onBranchClick = { branch ->
                            showBranchesList = false

                            if (DB.isOnlineMode) {
                                HP.branchId = branch.id!!
                                viewModel.loadMainData {
                                    sharedViewModel.notifyBranchChanged()
                                }
                            } else {
                                localDataViewModel.setBaseUrl(branch.baseUrl.toString())
                                context.showToast("Branch changed restart app")
                                onTopRouteClick(TopRoutes.CloseApp)
                            }
                        }
                    )
                }

                if (state.isLoading) {
                    ProgressBarLayout()
                }
            }
        }
    }
}

@Composable
fun NavigationDrawer(
    viewModel: LocalDataViewModel,
    onClick: (NavKey) -> Unit,
    onUpgradeToPremiumClick: () -> Unit,
    onSubscriptionsClick: () -> Unit,
) {
    var darkModeChecked by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val theme = viewModel.getTheme().first()
        darkModeChecked = when (theme) {
            ThemeMode.DARK -> true
            else -> {
                false
            }
        }
    }

    ModalDrawerSheet(
        modifier = Modifier
            .windowInsetsPadding(
                WindowInsets.systemBars
            )
            .width(280.dp),
        drawerShape = RectangleShape,
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ImageView(
                imageUrl = HP.user.imageUrl,
                showIfNull = true,
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.select_image),
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape),
            )

            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier,
            ) {
                AppText(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = HP.user.username ?: "Name",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                AppText(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = HP.user.userTypeDescription ?: "User Type",
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }

        HorizontalDivider(
            thickness = 1.5.dp,
            color = MaterialTheme.colorScheme.primary,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick(TopRoutes.UpdateUser)
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(R.drawable.profile, size = 18.dp)
            Spacer(Modifier.width(16.dp))
            AppText(
                text = "Profile",
                style = TextStyle(
                    fontSize = 14.sp
                )
            )
        }

        if (HP.userRights.users == true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onClick(TopRoutes.Users)
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(
                    icon = R.drawable.users,
                    size = 22.dp,
                )
                Spacer(Modifier.width(12.dp))
                AppText(
                    text = "Users",
                    style = TextStyle(
                        fontSize = 14.sp
                    )
                )
            }
        }

        if (HP.appSubscription.isActive == true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSubscriptionsClick()
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(
                    icon = R.drawable.subscription,
                    size = 20.dp,
                )
                Spacer(Modifier.width(12.dp))
                AppText(
                    text = "Subscription",
                    style = TextStyle(
                        fontSize = 14.sp
                    )
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onUpgradeToPremiumClick()
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(
                    icon = R.drawable.upgrade_to_premium,
                    size = 22.dp,
                )
                Spacer(Modifier.width(12.dp))
                AppText(
                    text = "Upgrade to Premium",
                    style = TextStyle(
                        fontSize = 14.sp
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row {
                AppIcon(R.drawable.dark_mode, size = 18.dp)
                Spacer(Modifier.width(16.dp))
                AppText(
                    text = "Night mode",
                    style = TextStyle(
                        fontSize = 14.sp
                    )
                )
            }
            AppSwitch(
                label = "",
                checked = darkModeChecked,
                onCheckedChange = {
                    darkModeChecked = it
                    if (darkModeChecked)
                        viewModel.setTheme(ThemeMode.DARK)
                    else
                        viewModel.setTheme(ThemeMode.LIGHT)
                }
            )
        }
    }
}

fun Context.findActivity(): Activity {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    error("Activity not found")
}

@Preview(showBackground = true)
@Composable
private fun HomeBody(
    onTopRouteClick: (TopRoutes) -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    val viewModel = hiltViewModel<ReportsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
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

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            PullToRefreshLayout(
                isRefreshing = state.isLoading,
                onRefresh = {
                    viewModel.loadHomeReport()
                    viewModel.loadDashboardReport()
                },
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        HomeGrid3(
                            modifier = Modifier
                                .padding(ConstantPaddings.BODY_HORIZONTAL),
                            items = listOf(
                                TopItem(
                                    "Accounts",
                                    TopRoutes.Accounts,
                                    R.drawable.accounts,
                                    HP.userRights.accounts == true,
                                    color = Color(0xFF1B44C0),
                                ),
                                TopItem(
                                    "Entries",
                                    TopRoutes.Entries,
                                    R.drawable.transactions,
                                    access = HP.userRights.entry == true,
                                    color = Color(0xFF267A62),
                                ),
                                TopItem(
                                    "Expenses",
                                    TopRoutes.Expenses,
                                    R.drawable.expenses,
                                    HP.userRights.expenses == true,
                                    color = Color(0xFFF07800),
                                ),
                                TopItem(
                                    "Cash",
                                    TopRoutes.CashAccount,
                                    R.drawable.cash,
                                    HP.userRights.accountsReport == true,
                                    color = Color(0xFF298632),
                                ),
                                TopItem(
                                    "Warehouse",
                                    TopRoutes.Warehouse,
                                    R.drawable.warehouses,
                                    HP.userRights.warehouse == true,
                                    color = Color(0xFF01A0B4),
                                ),
                                TopItem(
                                    "Settings",
                                    TopRoutes.Settings,
                                    R.drawable.settings,
                                    HP.userRights.settings == true,
                                    color = Color(0xFF265AE7),
                                ),
                                TopItem(
                                    "App",
                                    TopRoutes.ShoppingApp,
                                    R.drawable.sales_orders,
                                    (HP.user.userType == 1 && HP.client.hasShoppingApp == true)
                                ),
                            ),
                            onClick = onTopRouteClick
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    item {
                        Reports(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface),
                            mainReport = state.mainReport,
                            isRefreshing = state.isLoading,
                            onRefresh = {
                                viewModel.loadDashboardReport()
                            },
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(ConstantPaddings.BODY_HORIZONTAL)
                        ) {
                            if (HP.userRights.accountsReport == true) {
                                Spacer(Modifier.height(12.dp))
                                PendingPaymentsCard(
                                    items = state.duePayments,
                                    grandTotal = state.totalDuePayments,
                                    onCustomerClick = { account ->
                                        onTopRouteClick(TopRoutes.AddUpdateCustomer(account.id!!, true))
                                    },
                                    onWhatsappClick = { account->
                                        scope.launch {
                                            val imageFile = createPaymentReminderImage(
                                                activity = activity,
                                                account = account
                                            )

                                            shareFileToWhatsApp(
                                                context = context,
                                                file = imageFile,
                                                contact = account.contact.toString()
                                            )
                                        }
                                    }
                                )
                                Spacer(Modifier.height(12.dp))
                            }

                            MostSellingItemsCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                items = state.mostSellingItems,
                            )
                            LessSellingItemsCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                items = state.lessSellingItems,
                            )
                            ItemsToExpireCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                items = state.itemsToExpire,
                            )
                            LowStockItemsCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                items = state.lowStockItems,
                            )
                        }

                    }
                }
            }
        }
    }
}

@Composable
fun HomeTitle(
    modifier: Modifier = Modifier,
    title: String,
    subTitle: String = "",
    @DrawableRes icon: Int? = null,
    access: Boolean = true,
    iconColor: Color = MaterialTheme.colorScheme.primary,
) {
    if (access) {
        Row(
            modifier = modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(DEFAULT_RADIUS))
                    .background(iconColor.copy(.1f)),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    AppIcon(
                        modifier = Modifier
                            .padding(10.dp),
                        icon = icon,
                        size = 20.dp,
                        tint = iconColor,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }
    }
}

@Composable
fun HomeGrid3(
    items: List<TopItem>,
    modifier: Modifier = Modifier,
    onClick: (TopRoutes) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 400.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val filteredItems = items.filter { it.access }
        items(filteredItems) { item ->
            Card(
                modifier = Modifier
                    .width(100.dp)
                    .height(112.dp)
                    .padding(vertical = 6.dp),
                onClick = { onClick(item.screen) },
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
//                    Spacer(Modifier.height(12.dp))
                    item.icon?.run {
//                        Box(
//                            modifier = Modifier
//                                .clip(RoundedCornerShape(16.dp))
//                                .background(item.color)
//                                .padding(10.dp),
//                            contentAlignment = Alignment.Center,
//                        ) {
//                            AppIcon(
//                                icon = item.icon,
//                                size = 24.dp,
//                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
//                            )
//                        }
                        Box(
                            modifier = Modifier
//                                .clip(RoundedCornerShape(16.dp))
                                .clip(CircleShape)
                                .background(item.color.copy(.1f))
                                .padding(14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppIcon(
                                icon = item.icon,
                                size = 28.dp,
                                tint = item.color,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.text,
                        style = TextStyle(
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    )
//                    Spacer(Modifier.height(12.dp))
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize(),
//                        verticalArrangement = Arrangement.Center,
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                    ) {
//
//                    }
                }
            }
        }
    }
}

@Composable
fun BranchesList(
    branches: List<Branches>,
    onBranchClick: (Branches) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {

        },
        title = { },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                item {
                    Text(
                        text = "Select Branch:",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                    )
                }
                items(branches) { branch ->
                    Card(
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        onClick = {
                            onBranchClick(branch)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = branch.branchName.toString(),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                maxLines = 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(16.dp)
                            )

                            if (DB.isOnlineMode) {
                                if (branch.id == HP.branchId) {
                                    Spacer(Modifier.width(8.dp))
                                    AppIcon(
                                        icon = Icons.Default.Done,
                                        size = 20.dp,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                            } else {
                                if (branch.baseUrl.equals(DB.HOST, ignoreCase = true)) {
                                    Spacer(Modifier.width(8.dp))
                                    AppIcon(
                                        icon = Icons.Default.Done,
                                        size = 20.dp,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {

        },
        containerColor = MaterialTheme.colorScheme.background,
        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        textContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )

}

//            Reports(
//                modifier = Modifier
//                    .fillMaxWidth(),
//                mainReport = state.mainReport,
//                isRefreshing = state.isLoading,
//                onRefresh = {
//                    viewModel.loadMainReport()
//                },
//            )
@Composable
private fun Reports(
    modifier: Modifier,
    mainReport: MainReport,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
) {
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
            HomeTitle(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(top = 12.dp, bottom = 4.dp),
                title = "Daily Summary",
                icon = R.drawable.reports,
                iconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            SegmentedTabsLayoutScrollable(
                pagerState = pagerState,
                tabs = tabs,
                showDivider = false,
            )

            val tabModifier = Modifier
                .padding(ConstantPaddings.BODY_HORIZONTAL)
                .padding(top = 4.dp, bottom = 12.dp)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth(),
            ) { page ->
                when (tabs[page]) {
                    "Sales" ->
                        TodaySales(
                            modifier = tabModifier,
                            cashSales = mainReport.cashSales,
                            creditSales = mainReport.creditSales,
                            salesReturns = mainReport.salesReturns,
                            totalSales = mainReport.totalSales,
                            totalSalesBills = mainReport.totalSalesBills,
                        )

                    "Purchase" ->
                        TodayPurchase(
                            modifier = tabModifier,
                            cashPurchase = mainReport.cashPurchase,
                            creditPurchase = mainReport.creditPurchase,
                            purchaseReturns = mainReport.purchaseReturns,
                            totalPurchase = mainReport.totalPurchase,
                            totalPurchaseBills = mainReport.totalPurchaseBills,
                        )

                    "Profit" ->
                        TodayProfit(
                            modifier = tabModifier,
                            grossProfit = mainReport.grossProfit,
                            expenses = mainReport.expenses,
                            margin = mainReport.margin,
                            netProfit = mainReport.netProfit,
                        )

                    "Stock" ->
                        TodayStock(
                            modifier = tabModifier,
                            stockAtCost = mainReport.stockAtCost,
                            stockAtRetail = mainReport.stockAtRetail,
                            stockAtWholesale = mainReport.stockAtWholesale,
                        )

                    "Accounts" ->
                        TodayAccounts(
                            modifier = tabModifier,
                            receipts = mainReport.receipts,
                            payments = mainReport.payments,
                            debtors = mainReport.debtors,
                            creditors = mainReport.creditors,
                        )

                    "Cash" ->
                        TodayCashAccount(
                            modifier = tabModifier,
                            openingBalance = mainReport.openingBalance,
                            cashIn = mainReport.cashIn,
                            cashOut = mainReport.cashOut,
                            closingBalance = mainReport.closingBalance,
                        )
                }
            }
        }

//        PullToRefreshLayout(
//            isRefreshing = isRefreshing,
//            onRefresh = onRefresh,
//        ) {
//            LazyColumn(
//                modifier = modifier
//                    .fillMaxWidth()
//                    .background(MaterialTheme.colorScheme.surface),
////                verticalArrangement = Arrangement.Top,
//            ) {
//                item {
//                    HomeTitle(
//                        modifier = Modifier
//                            .padding(horizontal = 12.dp)
//                            .padding(top = 12.dp, bottom = 4.dp),
//                        title = "Daily Summary",
//                        icon = R.drawable.reports,
//                        iconColor = MaterialTheme.colorScheme.onPrimaryContainer,
//                    )
//                }
//                item {
//                    SegmentedTabsLayoutScrollable(
//                        pagerState = pagerState,
//                        tabs = tabs,
//                        showDivider = false,
//                    )
//
//                    val tabModifier = Modifier
//                        .padding(ConstantPaddings.BODY_HORIZONTAL)
//                        .padding(top = 4.dp, bottom = 12.dp)
//                    HorizontalPager(
//                        state = pagerState,
//                        modifier = Modifier
//                            .fillMaxWidth(),
//                    ) { page ->
//                        when (tabs[page]) {
//                            "Sales" ->
//                                TodaySales(
//                                    modifier = tabModifier,
//                                    cashSales = mainReport.cashSales,
//                                    creditSales = mainReport.creditSales,
//                                    salesReturns = mainReport.salesReturns,
//                                    totalSales = mainReport.totalSales,
//                                    totalSalesBills = mainReport.totalSalesBills,
//                                )
//
//                            "Purchase" ->
//                                TodayPurchase(
//                                    modifier = tabModifier,
//                                    cashPurchase = mainReport.cashPurchase,
//                                    creditPurchase = mainReport.creditPurchase,
//                                    purchaseReturns = mainReport.purchaseReturns,
//                                    totalPurchase = mainReport.totalPurchase,
//                                    totalPurchaseBills = mainReport.totalPurchaseBills,
//                                )
//
//                            "Profit" ->
//                                TodayProfit(
//                                    modifier = tabModifier,
//                                    grossProfit = mainReport.grossProfit,
//                                    expenses = mainReport.expenses,
//                                    margin = mainReport.margin,
//                                    netProfit = mainReport.netProfit,
//                                )
//
//                            "Stock" ->
//                                TodayStock(
//                                    modifier = tabModifier,
//                                    stockAtCost = mainReport.stockAtCost,
//                                    stockAtRetail = mainReport.stockAtRetail,
//                                    stockAtWholesale = mainReport.stockAtWholesale,
//                                )
//
//                            "Accounts" ->
//                                TodayAccounts(
//                                    modifier = tabModifier,
//                                    receipts = mainReport.receipts,
//                                    payments = mainReport.payments,
//                                    debtors = mainReport.debtors,
//                                    creditors = mainReport.creditors,
//                                )
//
//                            "Cash" ->
//                                TodayCashAccount(
//                                    modifier = tabModifier,
//                                    openingBalance = mainReport.openingBalance,
//                                    cashIn = mainReport.cashIn,
//                                    cashOut = mainReport.cashOut,
//                                    closingBalance = mainReport.closingBalance,
//                                )
//                        }
//                    }
//                }
//            }
//        }
    }
}


@Composable
fun HomeGrid4(
    items: List<TopItem>,
    modifier: Modifier = Modifier,
    onClick: (TopRoutes) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val filteredItems = items.filter { it.access }
        items(filteredItems) { item ->
            Card(
                modifier = Modifier
                    .width(100.dp)
                    .height(90.dp)
                    .padding(vertical = 5.dp),
                onClick = { onClick(item.screen) },
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                ),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceAround,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(12.dp))
                    item.icon?.run {
//                        Box(
//                            modifier = Modifier
//                                .clip(RoundedCornerShape(16.dp))
////                                .background(MaterialTheme.colorScheme.primary.copy(.1f))
//                                .background(MaterialTheme.colorScheme.secondaryContainer)
//                                .padding(10.dp),
//                            contentAlignment = Alignment.Center,
//                        ) {
//                            AppIcon(
//                                icon = item.icon,
//                                size = 24.dp,
//                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
//                            )
//                        }
                        AppIcon(
                            icon = item.icon,
                            size = 22.dp,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = item.text,
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
//                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        )
                    }
                }
            }
        }
    }
}
