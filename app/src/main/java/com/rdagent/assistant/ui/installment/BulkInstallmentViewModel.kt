package com.rdagent.assistant.ui.installment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.installment.BulkRunPreview
import com.rdagent.assistant.domain.installment.PlaceBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PlaceBulkResult
import com.rdagent.assistant.domain.installment.PreviewBulkInstallmentRunUseCase
import com.rdagent.assistant.domain.installment.PreviewBulkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class BulkInstallmentUiState(
    val year: String,
    val month: Int,
    val invalid: Boolean = false,
    val preview: BulkRunPreview? = null,
    val saved: Boolean = false,
) {
    val canConfirm: Boolean
        get() = !invalid && preview?.canConfirm == true
}

@HiltViewModel
class BulkInstallmentViewModel @Inject constructor(
    private val previewRun: PreviewBulkInstallmentRunUseCase,
    private val placeRun: PlaceBulkInstallmentRunUseCase,
) : ViewModel() {
    private val today = LocalDate.now()
    private val _state = MutableStateFlow(
        BulkInstallmentUiState(year = today.year.toString(), month = today.monthValue),
    )
    val state: StateFlow<BulkInstallmentUiState> = _state

    init {
        refresh()
    }

    fun onYearChange(value: String) {
        _state.update { it.copy(year = value, saved = false) }
        refresh()
    }

    fun onMonthChange(month: Int) {
        _state.update { it.copy(month = month, saved = false) }
        refresh()
    }

    fun confirm() {
        val current = _state.value
        val year = current.year.trim().toIntOrNull() ?: return
        viewModelScope.launch {
            val saved = placeRun(year, current.month) is PlaceBulkResult.Saved
            _state.update { it.copy(saved = saved) }
        }
    }

    private fun refresh() {
        val current = _state.value
        val year = current.year.trim().toIntOrNull()
        if (year == null) {
            _state.update { it.copy(invalid = true, preview = null) }
            return
        }
        viewModelScope.launch {
            when (val result = previewRun(year, current.month)) {
                PreviewBulkResult.InvalidMonth -> _state.update { it.copy(invalid = true, preview = null) }
                is PreviewBulkResult.Ready -> _state.update {
                    it.copy(invalid = false, preview = result.preview)
                }
            }
        }
    }
}
