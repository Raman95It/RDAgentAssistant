package com.rdagent.assistant.ui.customer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.customer.CustomerDraft
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.PhotoChange
import com.rdagent.assistant.domain.customer.SaveCustomerResult
import com.rdagent.assistant.domain.customer.SaveCustomerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class EditorError {
    MissingName,
    MissingMobile,
    DuplicateMobile,
}

data class EditorUiState(
    val customerId: Long? = null,
    val name: String = "",
    val aliasName: String = "",
    val mobileNumber: String = "",
    val address: String = "",
    val photo: PhotoChange = PhotoChange.Keep,
    val error: EditorError? = null,
    val savedId: Long? = null,
) {
    val showsReadOnlyId: Boolean = customerId != null
}

@HiltViewModel
class CustomerEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCustomer: GetCustomerUseCase,
    private val saveCustomer: SaveCustomerUseCase,
) : ViewModel() {
    private val editingId: Long? = savedStateHandle.get<Long>("customerId")

    private val _state = MutableStateFlow(EditorUiState(customerId = editingId))
    val state: StateFlow<EditorUiState> = _state

    init {
        val id = editingId
        if (id != null) viewModelScope.launch {
            val customer = getCustomer(id) ?: return@launch
            _state.value = _state.value.copy(
                customerId = customer.id,
                name = customer.name,
                aliasName = customer.aliasName.orEmpty(),
                mobileNumber = customer.mobileNumber,
                address = customer.address.orEmpty(),
            )
        }
    }

    fun onNameChange(value: String) {
        _state.value = _state.value.copy(name = value, error = null)
    }

    fun onAliasChange(value: String) {
        _state.value = _state.value.copy(aliasName = value, error = null)
    }

    fun onMobileChange(value: String) {
        _state.value = _state.value.copy(mobileNumber = value, error = null)
    }

    fun onAddressChange(value: String) {
        _state.value = _state.value.copy(address = value, error = null)
    }

    fun onPhotoSelected(bytes: ByteArray) {
        _state.value = _state.value.copy(photo = PhotoChange.Replace(bytes), error = null)
    }

    fun onPhotoCleared() {
        _state.value = _state.value.copy(photo = PhotoChange.Clear, error = null)
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = saveCustomer(
                CustomerDraft(
                    id = current.customerId,
                    name = current.name,
                    aliasName = current.aliasName,
                    mobileNumber = current.mobileNumber,
                    address = current.address,
                    photo = current.photo,
                ),
            )
            _state.value = when (result) {
                is SaveCustomerResult.Saved -> current.copy(error = null, savedId = result.id)
                SaveCustomerResult.MissingName -> current.copy(error = EditorError.MissingName, savedId = null)
                SaveCustomerResult.MissingMobile -> current.copy(error = EditorError.MissingMobile, savedId = null)
                SaveCustomerResult.MobileAlreadyUsed -> current.copy(
                    error = EditorError.DuplicateMobile,
                    savedId = null,
                )
            }
        }
    }
}
