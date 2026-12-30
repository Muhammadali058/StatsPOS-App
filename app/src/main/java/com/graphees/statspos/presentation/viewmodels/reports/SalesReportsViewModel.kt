package com.graphees.statspos.presentation.viewmodels.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.items.Items
import com.graphees.statspos.domain.models.reports.ChartReport
import com.graphees.statspos.domain.models.reports.MainReport
import com.graphees.statspos.domain.models.reports.TotalReport
import com.graphees.statspos.domain.models.reports.sales.SalesBillWiseReport
import com.graphees.statspos.domain.models.reports.sales.SalesItemsReport
import com.graphees.statspos.domain.repository.items.ItemsRepository
import com.graphees.statspos.domain.repository.reports.SalesReportsRepository
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.Resource
import com.graphees.statspos.utils.SnackbarType
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.get
import com.graphees.statspos.utils.getListOf
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.graphees.statspos.domain.models.reports.SummaryReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class SalesReportsViewModel @Inject constructor(
    private val api: SalesReportsRepository,
    private val itemsRepo: ItemsRepository,
) : ViewModel() {

    // region ScreenState
    data class ScreenState(
        val itemId: Long = 0L,
        val itemname: String = "",
        val categoryName: String = "",
        val subCategoryName: String = "",
        val vendorName: String = "",
        val customerName: String = "",
        val accountCategoryName: String = "",
        val supplierName: String = "",
        val username: String = "",

        val categoryId: Long = 0L,
        val subCategoryId: Long = 0L,
        val vendorId: Long = 0L,
        val customerId: Long = 0L,
        val accountCategoryId: Long = 0L,
        val supplierId: Long = 0L,
        val userId: Long = 0L,

        val fromDate: LocalDate = LocalDate.now(),
        val toDate: LocalDate = LocalDate.now(),
        val salesType: DropdownItem = HP.getNoneDropdownItem("Both"),
        val salesOn: DropdownItem = HP.getNoneDropdownItem("Both"),
        val mop: DropdownItem = HP.getNoneDropdownItem("Both"),
        val salesRetailType: DropdownItem = HP.getNoneDropdownItem("Both"),
        val sum: Boolean = false,
        val summary: Boolean = false,

        val chartDuration: DropdownItem = HP.chartDurations[0],

        val mainReport: MainReport = MainReport(),
        val chartReport: List<ChartReport> = emptyList(),
        val salesBillWiseReport: List<SalesBillWiseReport>? = null,
        val salesItemsReport: List<SalesItemsReport>? = null,
        val summaryReport: List<SummaryReport>? = null,
        val totalReport: TotalReport? = null,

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
    fun onItemnameChange(value: String) {
        state.update {
            it.copy(
                itemname = value,
                itemId = 0L,
            )
        }
    }

    fun onCategoryNameChange(value: String) {
        state.update { it.copy(categoryName = value) }
    }

    fun onSubCategoryNameChange(value: String) {
        state.update { it.copy(subCategoryName = value) }
    }

    fun onVendorNameChange(value: String) {
        state.update { it.copy(vendorName = value) }
    }

    fun onCustomerNameChange(value: String) {
        state.update { it.copy(customerName = value) }
    }

    fun onAccountCategoryNameChange(value: String) {
        state.update { it.copy(accountCategoryName = value) }
    }

    fun onSupplierNameChange(value: String) {
        state.update { it.copy(supplierName = value) }
    }

    fun onUsernameChange(value: String) {
        state.update { it.copy(username = value) }
    }

    fun onCategoryIdChange(value: Long) {
        state.update { it.copy(categoryId = value) }
    }

    fun onSubCategoryIdChange(value: Long) {
        state.update { it.copy(subCategoryId = value) }
    }

    fun onVendorIdChange(value: Long) {
        state.update { it.copy(vendorId = value) }
    }

    fun onCustomerIdChange(value: Long) {
        state.update { it.copy(customerId = value) }
    }

    fun onAccountCategoryIdChange(value: Long) {
        state.update { it.copy(accountCategoryId = value) }
    }

    fun onSupplierIdChange(value: Long) {
        state.update { it.copy(supplierId = value) }
    }

    fun onUserIdChange(value: Long) {
        state.update { it.copy(userId = value) }
    }

    fun onFromDateChange(value: LocalDate) {
        state.update { it.copy(fromDate = value) }
//        loadMainReport()
    }

    fun onToDateChange(value: LocalDate) {
        state.update { it.copy(toDate = value) }
//        loadMainReport()
    }

    fun onSalesTypeChange(value: DropdownItem) {
        state.update { it.copy(salesType = value) }
    }

    fun onSalesOnChange(value: DropdownItem) {
        state.update { it.copy(salesOn = value) }
    }

    fun onMOPChange(value: DropdownItem) {
        state.update { it.copy(mop = value) }
    }

    fun onSalesRetailTypeChange(value: DropdownItem) {
        state.update { it.copy(salesRetailType = value) }
    }

    fun onSumChange(value: Boolean) {
        state.update { it.copy(sum = value) }
    }

    fun onSummaryChange(value: Boolean) {
        state.update { it.copy(summary = value) }
    }

    fun onChartDurationChange(value: DropdownItem) {
        state.update { it.copy(chartDuration = value) }
        loadChartReport()
    }

    fun setHasLoadedOnce(value: Boolean) {
        state.update { it.copy(hasLoadedOnce = value) }
    }

    // endregion

    // region Button Clicks
    fun onTotalBillsClick(onSuccess: (List<SalesBillWiseReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if(state.value.summary) {
            loadSummaryReport(getParams(), onSummary)
        }else{
            loadBillWiseReport(getParams(), onSuccess)
        }
    }

    fun onTotalItemsClick(onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit) {
        loadItemsReport(getParams(), onSuccess)
    }

    fun onFilterClick(onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit) {
        val params = getParams()
        params.addProperty("itemId", state.value.itemId)
        params.addProperty("categoryId", state.value.categoryId)
        params.addProperty("subCategoryId", state.value.subCategoryId)
        params.addProperty("vendorId", state.value.vendorId)
        params.addProperty("customerId", state.value.customerId)
        params.addProperty("customerCategoryId", state.value.accountCategoryId)
        params.addProperty("supplierId", state.value.supplierId)
        params.addProperty("userId", state.value.userId)
        loadItemsReport(params, onSuccess)
    }

    fun onItemClick(onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.itemId == 0L) {
            showMessage("Select item")
        } else {
            val params = getParams()
            params.addProperty("itemId", state.value.itemId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadItemsReport(params, onSuccess)
            }
        }

    }

    fun onCategoryClick(onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.categoryId == 0L) {
            showMessage("Select category")
        } else {
            val params = getParams()
            params.addProperty("categoryId", state.value.categoryId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadItemsReport(params, onSuccess)
            }
        }

    }

    fun onSubCategoryClick(onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.subCategoryId == 0L) {
            showMessage("Select sub-category")
        } else {
            val params = getParams()
            params.addProperty("subCategoryId", state.value.subCategoryId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadItemsReport(params, onSuccess)
            }
        }

    }

    fun onVendorClick(onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.vendorId == 0L) {
            showMessage("Select vendor")
        } else {
            val params = getParams()
            params.addProperty("vendorId", state.value.vendorId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadItemsReport(params, onSuccess)
            }
        }

    }

    fun onCustomerClick(onSuccess: (List<SalesBillWiseReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.customerId == 0L) {
            showMessage("Select customer")
        } else {
            val params = getParams()
            params.addProperty("customerId", state.value.customerId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadBillWiseReport(params, onSuccess)
            }
        }
    }

    fun onAccountCategoryClick(onSuccess: (List<SalesBillWiseReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.accountCategoryId == 0L) {
            showMessage("Select customer category")
        } else {
            val params = getParams()
            params.addProperty("customerCategoryId", state.value.accountCategoryId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadBillWiseReport(params, onSuccess)
            }
        }
    }

    fun onSupplierClick(onSuccess: (List<SalesBillWiseReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.supplierId == 0L) {
            showMessage("Select supplier")
        } else {
            val params = getParams()
            params.addProperty("supplierId", state.value.supplierId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadBillWiseReport(params, onSuccess)
            }
        }
    }

    fun onUserClick(onSuccess: (List<SalesBillWiseReport>, TotalReport) -> Unit, onSummary: (List<SummaryReport>, TotalReport) -> Unit) {
        if (state.value.userId == 0L) {
            showMessage("Select user")
        } else {
            val params = getParams()
            params.addProperty("userId", state.value.userId)
            if(state.value.summary) {
                loadSummaryReport(params, onSummary)
            }else{
                loadBillWiseReport(params, onSuccess)
            }
        }
    }
    // endregion

    // region Network calls
    fun loadMainReport(onSuccess: ()->Unit = {}){
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            val params = JsonObject().apply {
                addProperty("fromDate", HP.getZonedDate(state.value.fromDate))
                addProperty("toDate", HP.getZonedDate(state.value.toDate))
            }

            when (val result = api.mainReport(params)) {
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

    fun loadChartReport(onSuccess: ()->Unit = {}) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            val params = getChartParams()
            val result = when (state.value.chartDuration.id) {
                1L -> {
                    params.addProperty("days", 7)
                    api.chartDaily(params)
                }

                2L -> {
                    params.addProperty("weeks", 7)
                    api.chartWeekly(params)
                }

                3L -> {
                    params.addProperty("months", 7)
                    api.chartMonthly(params)
                }

                else -> {
                    params.addProperty("years", 7)
                    api.chartYearly(params)
                }
            }


            when (result) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val chartReport = result.data.asJsonArray.map { obj ->
                        val date = obj.asJsonObject.get("date").asString
                        ChartReport(
                            total = obj.asJsonObject.get("total").asDouble,
                            date = when (state.value.chartDuration.id) {
                                1L -> {
                                    date.split("/")[0]
                                }

                                2L -> {
                                    "W" + date.split("-")[1]
                                }

                                3L -> {
                                    "M" + date.split("-")[0]
                                }

                                else -> {
                                    date.substring(2, 4)
                                }
                            },
                        )
                    }

                    state.update {
                        it.copy(
                            chartReport = chartReport,
                        )
                    }

                    onSuccess()
                }
            }
        }
    }

    private fun loadBillWiseReport(
        params: JsonObject,
        onSuccess: (List<SalesBillWiseReport>, TotalReport) -> Unit
    ) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            when (val result = api.billWiseReport(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val salesBillWiseReport =
                        Gson().getListOf<SalesBillWiseReport>(result.data.get("rows").asJsonArray)
                    if (salesBillWiseReport.isNotEmpty()) {
                        val totalReport =
                            Gson().get<TotalReport>(result.data.get("total").asJsonObject)

                        state.update {
                            it.copy(
                                salesBillWiseReport = salesBillWiseReport,
                                totalReport = totalReport,
                            )
                        }

                        onSuccess(salesBillWiseReport, totalReport)
                    } else {
                        showMessage("Not record found")
                    }
                }
            }
        }
    }

    private fun loadItemsReport(
        params: JsonObject,
        onSuccess: (List<SalesItemsReport>, TotalReport) -> Unit
    ) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            params.addProperty("sum", state.value.sum)

            when (val result = api.itemsReport(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val salesItemsReport =
                        Gson().getListOf<SalesItemsReport>(result.data.get("rows").asJsonArray)
                    if (salesItemsReport.isNotEmpty()) {
                        val totalReport =
                            Gson().get<TotalReport>(result.data.get("total").asJsonObject)

                        state.update {
                            it.copy(
                                salesItemsReport = salesItemsReport,
                                totalReport = totalReport,
                            )
                        }

                        onSuccess(salesItemsReport, totalReport)
                    } else {
                        showMessage("Not record found")
                    }
                }
            }
        }
    }

    private fun loadSummaryReport(
        params: JsonObject,
        onSuccess: (List<SummaryReport>, TotalReport) -> Unit
    ) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            when (val result = api.summaryReport(params)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val summaryReport =
                        Gson().getListOf<SummaryReport>(result.data.get("rows").asJsonArray)

                    if (summaryReport.isNotEmpty()) {
                        val totalReport =
                            Gson().get<TotalReport>(result.data.get("total").asJsonObject)

                        state.update {
                            it.copy(
                                summaryReport = summaryReport,
                                totalReport = totalReport,
                            )
                        }

                        onSuccess(summaryReport, totalReport)
                    } else {
                        showMessage("Not record found")
                    }
                }
            }
        }
    }

    fun getItem(value: String) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (value.isEmpty())
                return@launch

//            beforeRequest()
            when (val result = itemsRepo.isBarcodeExists(value)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    val isExists = result.data.get("isExists").asBoolean
                    if (isExists) {
                        val item = Gson().get<Items>(result.data.get("data").asJsonObject)
                        state.update {
                            it.copy(
                                itemname = item.itemname!!,
                                itemId = item.id!!,
                            )
                        }
                    } else {
                        state.update {
                            it.copy(
                                itemId = 0L,
                            )
                        }
                        showSnackbar("Items not found")
                    }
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

    private fun getParams(): JsonObject {
        return JsonObject().apply {
            addProperty("fromDate", HP.getZonedDateWithFromTime(state.value.fromDate))
            addProperty("toDate", HP.getZonedDateWithToTime(state.value.toDate))
            addProperty("salesOn", state.value.salesOn.id.toInt())
            addProperty("salesType", state.value.salesType.id.toInt())
            addProperty("mop", state.value.mop.id.toInt())
            addProperty("type", state.value.salesRetailType.id.toInt())
            addProperty("fbrInvoice", 0)
        }
    }

    private fun getChartParams(): JsonObject {
        return JsonObject().apply {
            addProperty("date", HP.getZonedDate(LocalDate.now()))
            addProperty("salesOn", state.value.salesOn.id.toInt())
            addProperty("salesType", state.value.salesType.id.toInt())
            addProperty("mop", state.value.mop.id.toInt())
            addProperty("type", state.value.salesRetailType.id.toInt())
            addProperty("fbrInvoice", 0)
        }
    }

// endregion
}