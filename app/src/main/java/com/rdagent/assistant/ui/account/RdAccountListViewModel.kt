package com.rdagent.assistant.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdAccountStatusFilter
import com.rdagent.assistant.domain.account.SearchRdAccountsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RdAccountListViewModel @Inject constructor(
    private val searchAccounts: SearchRdAccountsUseCase,
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _filter = MutableStateFlow(RdAccountStatusFilter.All)
    val filter: StateFlow<RdAccountStatusFilter> = _filter

    private val _accounts = MutableStateFlow<List<RdAccount>>(emptyList())
    val accounts: StateFlow<List<RdAccount>> = _accounts

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded

    init {
        refresh()
    }

    fun onQueryChange(value: String) {
        _query.value = value
        refresh()
    }

    fun onFilterChange(value: RdAccountStatusFilter) {
        _filter.value = value
        refresh()
    }

    private fun refresh() {
        viewModelScope.launch {
            _accounts.value = searchAccounts(_query.value, _filter.value)
            _loaded.value = true
        }
    }
}
