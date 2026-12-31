package com.graphees.statspos.presentation.ui.screens.main.login

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.domain.models.main.Branches
import com.graphees.statspos.domain.models.main.Clients
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.Textbox2
import com.graphees.statspos.presentation.ui.screens.main.main.BranchesList
import com.graphees.statspos.presentation.ui.theme.text2Light
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.viewmodels.main.LocalDataViewModel
import com.graphees.statspos.presentation.viewmodels.main.login.AuthViewModel
import com.graphees.statspos.presentation.viewmodels.main.login.ClientsViewModel
import com.graphees.statspos.utils.DB
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@Composable
fun ClientLoginScreen(
    viewModel: ClientsViewModel,
    authViewModel: AuthViewModel,
    onClientLogin: (client: Clients) -> Unit,
    navToOtp: (client: Clients) -> Unit,
    onMobileVerified: (client: Clients) -> Unit,
    onSignup: () -> Unit,
    onHelpClick: () -> Unit,
) {
    val activity = LocalContext.current as Activity
    val localDataViewModel = hiltViewModel<LocalDataViewModel>()
    val authState by authViewModel.state.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var client by remember { mutableStateOf<Clients?>(null) }
    var branches by remember { mutableStateOf<List<Branches>>(emptyList()) }
    var showBranchesList by remember { mutableStateOf(false) }

    // false = login by username, true = login by mobile number
    var isMobileLogin by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = viewModel::onEvent,
            onError = {
                showErrorDialog = true
            },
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

    Scaffold(
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            Body(
                username = state.username,
                password = state.password,
                contact = state.contact,
                isMobileLogin = isMobileLogin,
                isLoading = state.isLoading || authState.sendingOtp,
                onLoginTypeChange = { isMobileLogin = it },
                onUsernameChange = viewModel::onUsernameChange,
                onPasswordChange = viewModel::onPasswordChange,
                onContactChange = { value ->
                    viewModel.onContactChange(value.filter { it.isDigit() }.take(11))
                },
                onSendOtp = {
                    // First check that the number belongs to a client, then send the OTP
                    viewModel.validationToRecoverAccount { mobileClient ->
                        authViewModel.sendOtp(
                            phone = state.contact,
                            activity = activity,
                            onOtpSent = {
                                navToOtp(mobileClient)
                            },
                            onAutoVerified = {
                                onMobileVerified(mobileClient)
                            },
                            onOtpFailed = { error ->
                                viewModel.showError(error)
                            },
                        )
                    }
                },
                onClientLogin = {
                    viewModel.clientLogin { loginClient, totalBranches ->
                        if(!loginClient.isOnline!! && totalBranches.size > 1){
                            client = loginClient
                            branches = totalBranches
                            showBranchesList = true
                        }else {
                            onClientLogin(loginClient)
                        }
                    }
                },
                onSignup = {
                    onSignup()
                },
                onHelpClick = onHelpClick,
            )

            if (showBranchesList) {
                BranchesList(
                    branches = branches,
                    onDismiss = {
                        showBranchesList = false
                    },
                    onBranchClick = { branch ->
                        showBranchesList = false

                        client?.let {
                            localDataViewModel.setBaseUrl(branch.baseUrl.toString())
                            onClientLogin(it)
                        }
                    }
                )
            }

        }
    }
}

@Composable
private fun Body(
    username: String,
    password: String,
    contact: String,
    isMobileLogin: Boolean,
    onLoginTypeChange: (isMobileLogin: Boolean) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    isLoading: Boolean,
    onClientLogin: () -> Unit,
    onSignup: () -> Unit,
    onHelpClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        )
        {
            Spacer(
                Modifier.height(32.dp)
            )
            AppIcon(
                icon = R.drawable.statspos,
                modifier = Modifier
                    .size(120.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            LoginTypeSwitch(
                isMobileLogin = isMobileLogin,
                enabled = !isLoading,
                onLoginTypeChange = onLoginTypeChange,
            )

            if (isMobileLogin) {
                // region Login by mobile number
                Title("Mobile number")
                Textbox2(
                    value = contact,
                    onValueChange = onContactChange,
                    placeholder = "03001234567",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = text2Light,
                            modifier = Modifier
                                .size(20.dp)
                        )
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "We will send a 6-digit code to this number.",
                    modifier = Modifier
                        .fillMaxWidth(),
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = text2Light,
                    ),
                )
                // endregion
            } else {
                // region Login by username
                Title("Username")
                Textbox2(
                    value = username,
                    onValueChange = onUsernameChange,
                    placeholder = "Username",
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_user),
                            contentDescription = null,
                            tint = text2Light,
                            modifier = Modifier
                                .size(22.dp)
                        )
                    }
                )

                Title("Password")
                Textbox2(
                    value = password,
                    onValueChange = onPasswordChange,
                    placeholder = "Password",
                    isPassword = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.password),
                            contentDescription = null,
                            tint = text2Light,
                            modifier = Modifier
                                .size(18.dp)
                        )
                    },
                )
                // endregion
            }

            Spacer(Modifier.height(16.dp))
            if (isLoading) {
                AppCircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (isMobileLogin) {
                            onSendOtp()
                        } else {
                            onClientLogin()
                        }
                    },
                    // "Send OTP" is longer than "Login", so it needs a wider button
                    modifier = Modifier
                        .width(if (isMobileLogin) 160.dp else 120.dp)
                ) {
                    Text(
                        text = if (isMobileLogin) "Send OTP" else "Login",
                        maxLines = 1,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = {
                    onHelpClick()
                },
            ) {
                Text(
                    text = "Need help?",
                    modifier = Modifier,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }

        // region Sign Up Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ConstantPaddings.BODY_HORIZONTAL),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Don't have an account?",
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
                TextButton(
                    onClick = {
                        onSignup()
                    }
                ) {
                    Text(
                        text = "Sign Up",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        }
        // endregion

    }
}

// The switch at the top: "Username" or "Mobile number"
@Composable
private fun LoginTypeSwitch(
    isMobileLogin: Boolean,
    enabled: Boolean,
    onLoginTypeChange: (isMobileLogin: Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(4.dp),
    ) {
        LoginTypeOption(
            text = "Username",
            isSelected = !isMobileLogin,
            enabled = enabled,
            onClick = { onLoginTypeChange(false) },
            modifier = Modifier.weight(1f),
        )
        LoginTypeOption(
            text = "Mobile number",
            isSelected = isMobileLogin,
            enabled = enabled,
            onClick = { onLoginTypeChange(true) },
            modifier = Modifier.weight(1f),
        )
    }
}

// One side of the switch. The selected side is filled with the primary colour.
@Composable
private fun LoginTypeOption(
    text: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor =
        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val textColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimary else text2Light

    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                color = textColor,
            ),
        )
    }
}

@Composable
private fun Title(
    title: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
        Spacer(Modifier.height(8.dp))
    }
}