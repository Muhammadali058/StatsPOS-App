package com.graphees.statspos.presentation.viewmodels.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graphees.statspos.domain.models.reports.MainReport
import com.graphees.statspos.domain.repository.main.MainRepository
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.Resource
import com.graphees.statspos.utils.SnackbarType
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.get
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.domain.models.items.Items
import com.graphees.statspos.domain.models.reports.sales.SalesItemsReport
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
class ReportsViewModel @Inject constructor(
    private val api: MainRepository,
) : ViewModel() {

    // region ScreenState
    data class ScreenState(
        val mainReport: MainReport = MainReport(),

        val itemsToExpire:List<Items> = emptyList(),
        val lowStockItems:List<Items> = emptyList(),
        val mostSellingItems:List<SalesItemsReport> = emptyList(),
        val lessSellingItems:List<SalesItemsReport> = emptyList(),
        val duePayments:List<Accounts> = emptyList(),
        val totalDuePayments: Double = 0.0,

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

    init {
        loadMainReports{
            loadHomeReport()
        }
    }

    // region onChangeMethods

    fun setHasLoadedOnce(value: Boolean) {
        state.update { it.copy(hasLoadedOnce = value) }
    }

    // endregion

    // region Network calls
    fun loadMainReports(onSuccess: ()->Unit = {}) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            val params = JsonObject().apply {
                addProperty("date", HP.getZonedDate(LocalDate.now()))
            }

            when (val result = api.loadDashboardReport(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val mainReport = Gson().get<MainReport>(result.data.asJsonObject)
                    state.update {
                        it.copy(
                            mainReport = mainReport,
                        )
                    }

                    onSuccess()
                }
            }
        }
    }

    fun loadHomeReport(onSuccess: ()->Unit = {}) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            val params = JsonObject().apply {
                addProperty("fromDate", HP.getZonedDate(LocalDate.now()))
                addProperty("toDate", HP.getZonedDate(LocalDate.now()))
            }

            when (val result = api.loadHomeReport(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val itemsToExpire = Gson().getListOf<Items>(result.data.get("itemsToExpire").asJsonObject.get("rows").asJsonArray)
                    val lowStockItems = Gson().getListOf<Items>(result.data.get("lowStockItems").asJsonObject.get("rows").asJsonArray)
                    val mostSellingItems = Gson().getListOf<SalesItemsReport>(result.data.get("mostSellingItems").asJsonObject.get("rows").asJsonArray)
                    val lessSellingItems = Gson().getListOf<SalesItemsReport>(result.data.get("lessSellingItems").asJsonObject.get("rows").asJsonArray)
                    val duePayments = Gson().getListOf<Accounts>(result.data.get("duePayments").asJsonObject.get("rows").asJsonArray)
                    val totalDuePayments = result.data.get("duePayments").asJsonObject.get("total").asJsonObject.get("grandTotal").asDouble

                    state.update {
                        it.copy(
                            itemsToExpire = itemsToExpire,
                            lowStockItems = lowStockItems,
                            mostSellingItems = mostSellingItems,
                            lessSellingItems = lessSellingItems,
                            duePayments = duePayments,
                            totalDuePayments = totalDuePayments,
                        )
                    }

                    onSuccess()
                }
            }
        }
    }
// endregion

    // region Others
    private fun resultError(error: String?) {
        state.update { it.copy(isLoading = false, error = error) }
        onEvent(UiEvent.ShowError(error ?: ""))
    }

    private fun resultInformation(message: String?) {
        state.update { it.copy(isLoading = false) }
        showMessage(message)
    }

    private fun resultSuccess() {
        state.update { it.copy(isLoading = false, error = null) }
    }
// endregion
}