package com.graphees.statspos.presentation

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.graphees.statspos.domain.models.main.Branches
import com.graphees.statspos.domain.models.main.Clients
import com.graphees.statspos.presentation.ui.screens.main.login.ClientLoginScreen
import com.graphees.statspos.presentation.ui.screens.main.login.ClientSignupScreen
import com.graphees.statspos.presentation.ui.screens.main.login.CloseAppScreen
import com.graphees.statspos.presentation.ui.screens.main.login.LoginScreen
import com.graphees.statspos.presentation.ui.screens.main.login.OtpScreen
import com.graphees.statspos.presentation.ui.screens.main.login.RecoverAccountScreen
import com.graphees.statspos.presentation.ui.screens.main.login.UpdateClientScreen
import com.graphees.statspos.presentation.ui.screens.main.main.BranchesList
import com.graphees.statspos.presentation.ui.screens.main.main.MainScreen
import com.graphees.statspos.presentation.ui.screens.main.main.SplashScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.HelpScreen
import com.graphees.statspos.presentation.ui.screens.main.main.premium.SubscriptionExpiredScreen
import com.graphees.statspos.presentation.viewmodels.main.LocalDataViewModel
import com.graphees.statspos.presentation.viewmodels.main.login.AuthViewModel
import com.graphees.statspos.presentation.viewmodels.main.login.ClientsViewModel
import com.graphees.statspos.utils.DB
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.SocketManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

private sealed class Screens : NavKey {
    @Serializable
    data object Splash : Screens()

    @Serializable
    data object ClientLogin : Screens()

    @Serializable
    data object ClientSignup : Screens()

    @Serializable
    data class Login(val remember: Boolean, val username: String?, val password: String?) :
        Screens()

    @Serializable
    data object RecoverAccount : Screens()

    @Serializable
    data class Otp(val client: Clients, val isMobileLogin: Boolean = false) : Screens()

    @Serializable
    data class UpdateClient(val client: Clients) : Screens()


    @Serializable
    data object Main : Screens()

    @Serializable
    data object CloseApp : Screens()

    @Serializable
    data object SubscriptionExpired : Screens()

    @Serializable
    data object Help : Screens()

}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun App() {
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(Screens.Splash)
    val viewModel = hiltViewModel<LocalDataViewModel>()
    val authViewModel = hiltViewModel<AuthViewModel>()
    val clientsViewModel = hiltViewModel<ClientsViewModel>()

    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
            backStack.removeFirstOrNull()
        }
    }

    LaunchedEffect(Unit) {
        val clientId = viewModel.getClientId().first()
        val isOnline = viewModel.getIsOnline().first()
        val branches = viewModel.getBranches().first()
        val baseUrl = viewModel.getBaseUrl().first()

        HP.mainClientId = clientId

        if (clientId != 0) {
            viewModel.getLoginInfo { remember, username, password ->
                HP.clientId = clientId
                DB.isOnlineMode = isOnline
                DB.branches = branches

                if (!isOnline) {
                    HP.clientId = 1
                    DB.setBaseUrl(baseUrl)
                    DB.setWebSocketUrl(baseUrl)
                }

                navigate(Screens.Login(remember, username, password))
            }
        } else {
            navigate(Screens.ClientLogin)
        }
    }

    val activity = LocalActivity.current as Activity
    BackHandler {
        if (backStack.size == 1) {
            activity.finish()
        }
    }

    fun showLoginScreen(client: Clients) {
        HP.clientId = client.id!!
        DB.isOnlineMode = client.isOnline!!

        if (!client.isOnline!!) {
            scope.launch {
                val baseUrl = viewModel.getBaseUrl().first()

                HP.clientId = 1
                DB.setBaseUrl(baseUrl)

                navigate(Screens.CloseApp)
            }
        } else if (DB.HOST != DB.MAIN_HOST) {
            // The client before Reset was offline, so the app is still connected to that shop.
            // Restart to connect to the main server. Save the login so it is filled in after that.
            viewModel.saveLoginInfo(true, client.username ?: "", client.password ?: "")
            navigate(Screens.CloseApp)
        } else {
            navigate(Screens.Login(true, client.username, client.password))
        }
    }

    // Reset: forget the client on this phone and open the client login screen
    fun resetClient() {
        viewModel.setClientId(0)
        HP.clientId = 0

        // Delete the username and password saved by "Remember"
        viewModel.saveLoginInfo(false, "", "")

        // Close the printing connection of the old client
        SocketManager.disconnect()

        // Do not show the username and password of the old client
        clientsViewModel.clearFields()

        navigate(Screens.ClientLogin)
    }

    // region Login by mobile number
    // An offline client with more than one branch must choose a branch first
    var mobileLoginClient by remember { mutableStateOf<Clients?>(null) }
    var mobileLoginBranches by remember { mutableStateOf<List<Branches>>(emptyList()) }

    // Runs after the OTP is verified
    fun finishMobileLogin(client: Clients) {
        clientsViewModel.completeMobileLogin(
            client = client,
            onSuccess = { branches ->
                // Close the OTP screen, then continue like login by username
                backStack.removeAll { it is Screens.Otp }

                if (!client.isOnline!! && branches.size > 1) {
                    mobileLoginBranches = branches
                    mobileLoginClient = client
                } else {
                    showLoginScreen(client)
                }
            },
        )
    }

    mobileLoginClient?.let { client ->
        BranchesList(
            branches = mobileLoginBranches,
            onDismiss = {
                mobileLoginClient = null
            },
            onBranchClick = { branch ->
                mobileLoginClient = null
                viewModel.setBaseUrl(branch.baseUrl.toString())
                showLoginScreen(client)
            }
        )
    }
    // endregion

    NavDisplay(
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        backStack = backStack,
        entryProvider = entryProvider {
            entry<Screens.Splash> {
                SplashScreen()
            }
            entry<Screens.ClientLogin> {
                ClientLoginScreen(
                    viewModel = clientsViewModel,
                    authViewModel = authViewModel,
                    onClientLogin = { client ->
                        showLoginScreen(client)
                    },
                    navToOtp = { client ->
                        // Keep the client login screen behind, so Back returns to it
                        backStack.add(Screens.Otp(client, isMobileLogin = true))
                    },
                    onMobileVerified = { client ->
                        finishMobileLogin(client)
                    },
                    onSignup = {
                        backStack.removeLastOrNull()
                        backStack.add(Screens.ClientSignup)
                    },
                    onHelpClick = {
                        backStack.add(Screens.Help)
                    }
                )
            }
            entry<Screens.ClientSignup> {
                ClientSignupScreen(
                    viewModel = clientsViewModel,
                    onSignup = { client ->
                        showLoginScreen(client)
                    },
                    onSignIn = {
                        backStack.removeLastOrNull()
                        backStack.add(Screens.ClientLogin)
                    }
                )
            }
            entry<Screens.Login> { key ->
                LoginScreen(
                    remember = key.remember,
                    username = key.username,
                    password = key.password,
                    onLogin = {
                        if (HP.appSubscription.isActive == true) {
                            if (HP.appSubscription.expiryDays!! < -7) {
                                navigate(Screens.SubscriptionExpired)
                            } else {
                                navigate(Screens.Main)
                            }
                        } else {
                            navigate(Screens.Main)
                        }
                    },
                    onReset = {
                        resetClient()
                    },
                    onBranchChange = {
                        backStack.add(Screens.CloseApp)
                        backStack.removeFirstOrNull()
                    },
                    onHelpClick = {
                        backStack.add(Screens.Help)
                    }
                )
            }
            entry<Screens.RecoverAccount> {
                RecoverAccountScreen(
                    authViewModel = authViewModel,
                    viewModel = clientsViewModel,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    navToOtp = { client ->
                        navigate(Screens.Otp(client))
                        backStack.remove(Screens.RecoverAccount)
                    },
                    onOtpVerified = { client ->
                        navigate(Screens.UpdateClient(client))
                        backStack.remove(Screens.RecoverAccount)
                    },
                )
            }
            entry<Screens.Otp> { key->
                OtpScreen (
                    authViewModel = authViewModel,
                    contact = key.client.contact!!,
                    verifyButtonText = if (key.isMobileLogin) "Verify and login" else "Verify",
                    onBack = {
                        if (key.isMobileLogin) {
                            backStack.remove(key)
                        } else {
                            // Forgot login: go back to the screen where the number is entered
                            navigate(Screens.ClientLogin)
                            backStack.add(Screens.RecoverAccount)
                        }
                    },
                    onOtpVerified = {
                        if (key.isMobileLogin) {
                            finishMobileLogin(key.client)
                        } else {
                            navigate(Screens.UpdateClient(key.client))
                            backStack.remove(key)
                        }
                    },
                )
            }
            entry<Screens.UpdateClient> { key->
                UpdateClientScreen (
                    client = key.client,
                    onUpdate = { client->
                        showLoginScreen(client)
                    }
                )
            }
            entry<Screens.Main> {
                MainScreen(
                    onReset = {
                        resetClient()
                    },
                    onLogout = {
                        scope.launch {
                            viewModel.getLoginInfo { remember, username, password ->
                                navigate(Screens.Login(remember, username, password))
                            }
                        }
                    }
                )
            }
            entry<Screens.CloseApp> {
                CloseAppScreen()
            }
            entry<Screens.SubscriptionExpired> {
                SubscriptionExpiredScreen(
                    onRenewed = {
                        navigate(Screens.Main)
                    },
                    onBack = {
                        if (backStack.size == 1) {
                            activity.finish()
                        } else {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
            entry<Screens.Help> {
                HelpScreen(
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                )
            }
        }
    )
}

