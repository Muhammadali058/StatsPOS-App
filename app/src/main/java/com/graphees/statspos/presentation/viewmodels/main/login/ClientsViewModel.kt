package com.graphees.statspos.presentation.viewmodels.main.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.graphees.statspos.domain.models.main.Branches
import com.graphees.statspos.domain.models.main.Clients
import com.graphees.statspos.domain.models.main.LocalBranches
import com.graphees.statspos.domain.repository.main.ClientsRepository
import com.graphees.statspos.utils.LocalDataStore
import com.graphees.statspos.utils.Resource
import com.graphees.statspos.utils.SnackbarType
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.get
import com.graphees.statspos.utils.getListOf
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientsViewModel @Inject constructor(
    private val clientsRepository: ClientsRepository,
    private var dataStore: LocalDataStore,
) : ViewModel() {
    // region ScreenState
    data class ScreenState(
        val businessName: String = "",
        val contact: String = "",
        val username: String = "",
        val password: String = "",
        val confirmPassword: String = "",

        val localBranches: List<LocalBranches> = emptyList(),

        val isLoading: Boolean = false,
        val error: String? = null,
    )

    var state = MutableStateFlow(ScreenState())
        private set

    fun beforeRequest() {
        state.update { it.copy(isLoading = true, error = null) }
    }

    private val _event = Channel<UiEvent>()
    var event = _event.receiveAsFlow()
    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.ShowSnackbar -> {
                viewModelScope.launch {
                    _event.send(UiEvent.ShowSnackbar(event.message, event.type))
                }
            }
            is UiEvent.ShowError -> {
                viewModelScope.launch {
                    _event.send(UiEvent.ShowError(event.error))
                }
            }
            else -> {
                viewModelScope.launch {
                    _event.send(UiEvent.Idle)
                }
            }
        }
    }

    fun showSnackbar(message: String, type: SnackbarType = SnackbarType.INFORMATION) {
        onEvent(UiEvent.ShowSnackbar(message, type))
    }

    fun showMessage(message: String?) {
        showSnackbar(message ?: "")

//        state.update { it.copy(isLoading = false, error = null, message = message) }
//        onEvent(UiEvent.ShowMessage(message ?: ""))
    }

    fun showError(error: String?) {
        state.update { it.copy(error = error) }
        onEvent(UiEvent.ShowError(error ?: ""))
    }

    // endregion

    // region onChangeMethods
    fun onBusinessNameChange(value: String) {
        state.update { it.copy(businessName = value) }
    }

    fun onContactChange(value: String) {
        state.update { it.copy(contact = value) }
    }

    fun onUsernameChange(value: String) {
        state.update { it.copy(username = value) }
    }

    fun onPasswordChange(value: String) {
        state.update { it.copy(password = value) }
    }

    fun onConfirmPasswordChange(value: String) {
        state.update { it.copy(confirmPassword = value) }
    }

    // Empty all the text boxes, used after Reset
    fun clearFields() {
        state.update { ScreenState() }
    }
    // endregion

    // region Network calls
    fun clientLogin(onSuccess: (client: Clients, branches:List<Branches>) -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (!loginValidation()) {
                return@launch
            }

            beforeRequest()

            val params = JsonObject().apply {
                addProperty("username", state.value.username)
                addProperty("password", state.value.password)
            }

            when (val result = clientsRepository.clientLogin(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    if (result.data.get("isExists").asBoolean) {
                        val client = Gson().get<Clients>(result.data.get("data").asJsonObject)
                        val branches = Gson().getListOf<Branches>(result.data.get("branches").asJsonArray)

                        dataStore.setClient(client, branches)
                        onSuccess(client, branches)
                    } else {
                        showSnackbar("Username or password incorrect")
                    }
                }
            }
        }
    }

    fun clientSignup(onSuccess: (client: Clients) -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (!signupValidation()) {
                return@launch
            }

            beforeRequest()

            val params = JsonObject().apply {
                addProperty("clientName", state.value.businessName)
                addProperty("contact", state.value.contact)
                addProperty("username", state.value.username)
                addProperty("password", state.value.password)
                addProperty("isOnline", true)
            }

            when (val result = clientsRepository.clientSignup(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val client = Gson().get<Clients>(result.data.get("client").asJsonObject)
                    val branches = Gson().getListOf<Branches>(result.data.get("branches").asJsonArray)

                    dataStore.setClient(client, branches)
                    onSuccess(client)
                }
            }
        }
    }

    fun validationToRecoverAccount(onSuccess: (client: Clients) -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if(!contactValidation())
                return@launch

            beforeRequest()

            when (val result = clientsRepository.isClientContactExists(state.value.contact)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val isExists = result.data.get("isExists").asBoolean

                    if (!isExists) {
                        showMessage("Account not found")
                        return@launch
                    }

                    val client = Gson().get<Clients>(result.data.get("client").asJsonObject)
                    onSuccess(client)
                }
            }
        }
    }

    // Login by mobile number. Runs after the OTP is verified:
    // get the branches of the client, then save the client on this phone,
    // the same way as login by username does.
    fun completeMobileLogin(
        client: Clients,
        onSuccess: (branches: List<Branches>) -> Unit,
    ) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            when (val result = clientsRepository.getBranches(client.id!!)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val branches = Gson().getListOf<Branches>(result.data.get("branches").asJsonArray)

                    if (branches.isEmpty()) {
                        showMessage("No branch found for this account")
                        return@launch
                    }

                    dataStore.setClient(client, branches)
                    onSuccess(branches)
                }
            }
        }
    }

    // endregion

    // region Others
    private fun loginValidation(): Boolean {
        if (state.value.username.isEmpty()) {
            showSnackbar("Enter username")
            return false
        } else if (state.value.password.isEmpty()) {
            showSnackbar("Enter password")
            return false
        } else
            return true
    }

    private fun signupValidation(): Boolean {
        if (state.value.businessName.isEmpty()) {
            showSnackbar("Enter Business Name")
            return false
        } else if (state.value.contact.isEmpty()) {
            showSnackbar("Enter phone number")
            return false
        }else if (state.value.contact.length != 11) {
            showSnackbar("Please enter correct phone number")
            return false
        } else if (state.value.username.isEmpty()) {
            showSnackbar("Enter username")
            return false
        } else if (state.value.password.isEmpty()) {
            showSnackbar("Enter password")
            return false
        } else if (state.value.confirmPassword.isEmpty()) {
            showSnackbar("Re-enter password")
            return false
        } else if (state.value.password != state.value.confirmPassword) {
            showSnackbar("Password didn't match")
            return false
        } else
            return true
    }

    private fun contactValidation(): Boolean {
        if (state.value.contact.isEmpty()) {
            showSnackbar("Enter phone number")
            return false
        }else if (state.value.contact.length != 11) {
            showSnackbar("Please enter correct phone number")
            return false
        } else
            return true
    }

    private fun resultError(error: String?) {
        state.update { it.copy(isLoading = false, error = error) }
        error?.let { onEvent(UiEvent.ShowError(it)) }
    }

    private fun resultInformation(message: String?) {
        state.update { it.copy(isLoading = false) }
        message?.let { showSnackbar(it) }
    }

    private fun resultSuccess() {
        state.update { it.copy(isLoading = false, error = null) }
    }
    // endregion
}