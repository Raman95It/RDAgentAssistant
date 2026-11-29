package com.rdagent.assistant.ui.installment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentListFilter
import com.rdagent.assistant.domain.installment.ListOverdueInstallmentsUseCase
import com.rdagent.assistant.domain.installment.ListUpcomingInstallmentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class InstallmentListViewModel @Inject constructor(
    private val listUpcoming: ListUpcomingInstallmentsUseCase,
    private val listOverdue: ListOverdueInstallmentsUseCase,
) : ViewModel() {
    private val _filter = MutableStateFlow(InstallmentListFilter.Upcoming)
    val filter: StateFlow<InstallmentListFilter> = _filter

    private val _installments = MutableStateFlow<List<Installment>>(emptyList())
    val installments: StateFlow<List<Installment>> = _installments

    private val _loaded = MutableStateFlow(false)
    val installmentsLoaded: StateFlow<Boolean> = _loaded

    init {
        refresh()
    }

    fun onFilterChange(value: InstallmentListFilter) {
        _filter.value = value
        refresh()
    }

    private fun refresh() {
        val today = LocalDate.now().toEpochDay()
        viewModelScope.launch {
            _installments.value = when (_filter.value) {
                InstallmentListFilter.Upcoming -> listUpcoming(today)
                InstallmentListFilter.Overdue -> listOverdue(today)
            }
            _loaded.value = true
        }
    }
}
