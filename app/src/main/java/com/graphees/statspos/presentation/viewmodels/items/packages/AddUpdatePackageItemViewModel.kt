package com.graphees.statspos.presentation.viewmodels.items.packages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graphees.statspos.domain.models.items.Items
import com.graphees.statspos.domain.models.items.PackageItems
import com.graphees.statspos.domain.repository.items.ItemsRepository
import com.graphees.statspos.domain.repository.items.PackagesRepository
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.Resource
import com.graphees.statspos.utils.SnackbarType
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.get
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddUpdatePackageItemViewModel @Inject constructor(
    private val api: PackagesRepository,
    private val itemsRepo: ItemsRepository,
) : ViewModel() {
    // region ScreenState
    data class ScreenState(
        val id: Long = 0L,
        val packageId: Long = 0L,
        val itemId: Long = 0L,
        val qty: String = "",
        val rate: String = "",
        val total: String = "",

        // Extra
        val packageName: String = "",
        val itemname: String = "",
        val isUpdate: Boolean = false,
        val updateId: Long = 0L,

        val hasLoadedOnce: Boolean = false,

        val isLoading: Boolean = false,
        val isSaving: Boolean = false,
        val message: String? = null,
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

    fun onPackageNameChange(value: String) {
        state.update { it.copy(packageName = value) }
    }

    fun onPackageIdChange(value: Long) {
        state.update { it.copy(packageId = value) }
    }

    fun onQtyChange(value: String) {
        state.update { it.copy(qty = value) }
        updateTotal()
    }

    fun onRateChange(value: String) {
        state.update { it.copy(rate = value) }
        updateTotal()
    }
    fun setHasLoadedOnce(value: Boolean) {
        state.update { it.copy(hasLoadedOnce = value) }
    }

    // endregion

    // region Network calls
    fun insertOrUpdateData(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (state.value.isSaving)
                return@launch

            if (!isValid())
                return@launch

            state.update { it.copy(isSaving = true) }

            val packageItem = getFormData()

            val result = if (state.value.isUpdate) {
                packageItem.id = state.value.updateId
                api.updatePackageItem(packageItem)
            } else {
                api.insertPackageItem(packageItem)
            }

            state.update { it.copy(isSaving = false) }

            when (result) {
                is Resource.Error -> showError(result.error)
                is Resource.Information -> showMessage(result.message)
                is Resource.Success -> {
                    clearTextboxes()
                    onSuccess()
                }
            }
        }
    }

    fun deleteData(id: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (state.value.isSaving)
                return@launch

            beforeRequest()

            when (val result = api.deletePackageItem(id)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    onSuccess()
                }
            }
        }
    }

    fun editData(id: Long) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            beforeRequest()

            when (val result = api.getPackageItem(id)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()
                    val packageItem = Gson().get<PackageItems>(result.data.asJsonObject)
                    setFormData(packageItem)
                    updateTotal()
                }
            }
        }
    }

    fun getItem(value: String, onSuccess: () -> Unit) {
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
                                rate = item.retail.toString(),
                            )
                        }
                        onSuccess()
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

    // region Methods
    private fun getFormData(): PackageItems {
        return PackageItems(
            packageId = state.value.packageId,
            itemId = state.value.itemId,
            qty = HP.getDoubleValue(state.value.qty),
            rate = HP.getDoubleValue(state.value.rate),
        )
    }

    private fun setFormData(packageItem: PackageItems) {
        state.update {
            it.copy(
                itemname = packageItem.itemname!!,
                itemId = packageItem.itemId!!,
                qty = packageItem.qty.toString(),
                rate = packageItem.rate.toString(),
            )
        }
    }

    private fun clearTextboxes() {
        state.update {
            it.copy(
                itemname = "",
                itemId = 0L,
                qty = "",
                rate = "",
                total = "",

                isUpdate = false,
                updateId = 0L,
            )
        }
    }

    private fun isValid(): Boolean {
        if (state.value.itemId == 0L) {
            showMessage("Please select item")
            return false
        }

        if (HP.getDoubleValue(state.value.qty) == 0.0) {
            showMessage("Please enter quantity")
            return false
        }

        if (HP.getDoubleValue(state.value.rate) == 0.0) {
            showMessage("Please enter rate")
            return false
        }

        return true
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
        state.update { it.copy(isLoading = false) }
    }

    fun updateInitialState(isUpdate: Boolean, updateId: Long, packageId: Long) {
        state.update {
            it.copy(
                isUpdate = isUpdate,
                updateId = updateId,
                packageId = packageId,
                packageName = if (packageId == 0L) "" else HP.getDropdownNameById(
                    packageId,
                    HP.packages
                )
            )
        }
    }

    private fun updateTotal() {
        val qty = HP.getDoubleValue(state.value.qty)
        val rate = HP.getDoubleValue(state.value.rate)

        state.update {
            it.copy(
                total = (qty * rate).toString()
            )
        }
    }
    // endregion
}