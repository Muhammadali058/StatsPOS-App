package com.graphees.statspos.presentation.viewmodels.accounts.entries

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.domain.models.accounts.EntryVoucher
import com.graphees.statspos.domain.models.reports.TotalReport
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.domain.repository.accounts.AccountsRepository
import com.graphees.statspos.domain.repository.reports.AccountReportsRepository
import com.graphees.statspos.utils.HP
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
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class LedgerViewModel @Inject constructor(
    private val api: AccountReportsRepository,
    private val accountsRepository: AccountsRepository,
) : ViewModel() {

    // region ScreenState
    data class ScreenState(
        val account: Accounts = Accounts(0L, accountName = ""),

        val fromDate: LocalDate = LocalDate.now().minusMonths(1),
        val toDate: LocalDate = LocalDate.now(),

        val accountReport: List<AccountReport> = emptyList(),
        val totalReport: TotalReport = TotalReport(totalEntries = 0),

        val hasLoadedOnce: Boolean = false,

        val isLoading: Boolean = false,
        val error: String? = null,
    )

    var state = MutableStateFlow(ScreenState())
        private set

    fun beforeRequest() {
        state.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }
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

            is UiEvent.ShowMessage -> {
                viewModelScope.launch {
                    _event.send(UiEvent.ShowMessage(event.message))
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
    fun onFromDateChange(value: LocalDate) {
        state.update { it.copy(fromDate = value) }
        loadLedger()
    }

    fun onToDateChange(value: LocalDate) {
        state.update { it.copy(toDate = value) }
        loadLedger()
    }

    fun setHasLoadedOnce(value: Boolean) {
        state.update { it.copy(hasLoadedOnce = value) }
    }

    // endregion

    // region Network calls
    fun loadLedger() {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            val params = getParams()
            params.addProperty("accountId", state.value.account.id)

            when (val result = api.ledger(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val accountReport =
                        Gson().getListOf<AccountReport>(result.data.get("rows").asJsonArray)
                    if (accountReport.isNotEmpty()) {
                        val totalReport =
                            Gson().get<TotalReport>(result.data.get("total").asJsonObject)

                        state.update {
                            it.copy(
                                accountReport = accountReport,
                                totalReport = totalReport,
                            )
                        }
                    } else {
                        showMessage("Not record found")
                    }
                }
            }
        }
    }

    fun getEntry(entryId: Long, onSuccess: (EntryVoucher, List<AccountReport>?) -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            when (val result = accountsRepository.getEntry(entryId)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val entryVoucher = Gson().get<EntryVoucher>(result.data.get("entry").asJsonArray.get(0).asJsonObject)
                    var ledger: List<AccountReport>? = null

                    if (HP.settings.showLedgerInVoucher == true) {
                        ledger = Gson().getListOf<AccountReport>(result.data.get("ledger").asJsonArray)
                    }

                    onSuccess(entryVoucher, ledger)
                }
            }
        }
    }

    fun deleteEntry(id: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (id == 0L)
                return@launch

            beforeRequest()

            when (val result = accountsRepository.deleteEntry(id)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    onSuccess()
                }
            }
        }
    }

    // endregion

    // region Others
    private fun resultError(error: String?) {
        state.update { it.copy(isLoading = false) }
        showError(error)
    }

    private fun resultInformation(message: String?) {
        state.update { it.copy(isLoading = false) }
        showMessage(message)
    }

    private fun resultSuccess() {
        state.update { it.copy(isLoading = false, error = null) }
    }

    private fun getParams(): JsonObject {
        return JsonObject().apply {
            addProperty("fromDate", HP.getZonedDate(state.value.fromDate))
            addProperty("toDate", HP.getZonedDate(state.value.toDate))
        }
    }

    fun updateInitialState(account: Accounts) {
        state.update {
            it.copy(
                account = account,
            )
        }
    }

// endregion
}