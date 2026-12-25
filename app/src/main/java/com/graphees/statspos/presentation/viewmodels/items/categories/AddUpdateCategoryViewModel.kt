package com.graphees.statspos.presentation.viewmodels.items.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.domain.models.items.Categories
import com.graphees.statspos.domain.repository.items.CategoriesRepository
import com.graphees.statspos.domain.repository.main.MainRepository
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
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class AddUpdateCategoryViewModel @Inject constructor(
    private val api: CategoriesRepository,
    private val mainRepo: MainRepository,
) : ViewModel() {
    // region ScreenState
    data class ScreenState(
        val id: Long = 0L,
        val categoryName: String = "",
        val remarks: String = "",
        val imageUrl: String = "",
        val show: Boolean = true,
        val number: Int = 1,

        // Extra
        val isUpdate: Boolean = false,
        val updateId: Long = 0L,

        val hasLoadedOnce: Boolean = false,

        val isLoading: Boolean = false,
        val isSaving: Boolean = false,
        val isUploadingImage: Boolean = false,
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
    fun onCategoryNameChange(value: String) {
        state.update { it.copy(categoryName = value) }
    }

    fun onRemarksChange(value: String) {
        state.update { it.copy(remarks = value) }
    }

    fun onNumberChange(value: Int) {
        state.update { it.copy(number = value) }
    }

    fun onShowChange(value: Boolean) {
        state.update { it.copy(show = value) }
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

            val category = getFormData()

            val result = if (state.value.isUpdate) {
                category.id = state.value.updateId
                api.updateCategory(category)
            } else {
                api.insertCategory(category)
            }

            state.update { it.copy(isSaving = false) }

            when (result) {
                is Resource.Error -> showError(result.error)
                is Resource.Information -> showMessage(result.message)
                is Resource.Success -> {
                    HP.categories = Gson().getListOf<DropdownItem>(result.data.get("categories").asJsonArray)
//                    clearTextboxes()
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

            when (val result = api.deleteCategory(id)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()

                    HP.categories = Gson().getListOf<DropdownItem>(result.data.get("categories").asJsonArray)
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

            when (val result = api.getCategory(id)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()
                    val category = Gson().get<Categories>(result.data.asJsonObject)
                    setFormData(category)
                }
            }
        }
    }

    fun uploadImage(multipart: MultipartBody.Part) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if (state.value.isSaving)
                return@launch

            if (state.value.isUploadingImage)
                return@launch

            state.update { it.copy(isUploadingImage = true) }

            when (val result = mainRepo.uploadImage(multipart)) {
                is Resource.Error -> {
                    state.update { it.copy(isUploadingImage = false) }
                    showError(result.error)
                }
                is Resource.Information -> {
                    state.update { it.copy(isUploadingImage = false) }
                    showMessage(result.message)
                }
                is Resource.Success -> {
                    val fileName = result.data.asJsonObject.get("fileName").asString
                    state.update { it.copy(
                        isUploadingImage = false,
                        imageUrl = fileName,
                    ) }
                }
            }
        }
    }

    fun deleteImage(imageUrl: String) {
        viewModelScope.launch {
            if (state.value.isLoading)
                return@launch

            if(imageUrl.isEmpty())
                return@launch

            beforeRequest()

            when (val result = mainRepo.deleteImage(imageUrl)) {
                is Resource.Error -> resultError(result.error)
                is Resource.Information -> resultInformation(result.message)
                is Resource.Success -> {
                    resultSuccess()
                    state.update { it.copy(imageUrl = "") }
                }
            }
        }
    }

    // endregion

    // region Methods
    private fun getFormData(): Categories {
        return Categories(
            categoryName = state.value.categoryName,
            remarks = state.value.remarks,
            imageUrl = state.value.imageUrl,
            number = state.value.number,
            show = state.value.show,
        )
    }

    private fun setFormData(category: Categories) {
        state.update {
            it.copy(
                categoryName =  category.categoryName.toString(),
                remarks =  category.remarks.toString(),
                imageUrl = category.imageUrl!!,
                number = category.number!!,
                show = category.show!!,
            )
        }
    }

    private fun clearTextboxes() {
        state.update {
            it.copy(
                categoryName = "",
                remarks = "",
                imageUrl = "",
                number = 1,
                show = true,

                isUpdate = false,
                updateId = 0L,
            )
        }
    }

    private fun isValid(): Boolean {
        if (state.value.categoryName.isEmpty()) {
            showMessage("Please enter category name")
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

    fun updateInitialState(isUpdate: Boolean, updateId: Long) {
        state.update { it.copy(
            isUpdate = isUpdate,
            updateId = updateId,
        ) }
    }

    // endregion
}