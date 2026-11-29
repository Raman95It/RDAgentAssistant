package com.rdagent.assistant.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerListViewModel @Inject constructor(
    private val searchCustomers: SearchCustomersUseCase,
    private val getCustomer: GetCustomerUseCase,
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers

    private val _photoPaths = MutableStateFlow<Map<Long, String>>(emptyMap())
    val photoPaths: StateFlow<Map<Long, String>> = _photoPaths

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded

    init {
        onQueryChange("")
    }

    fun onQueryChange(value: String) {
        _query.value = value
        viewModelScope.launch {
            val found = searchCustomers(value)
            _customers.value = found
            _photoPaths.value = found.mapNotNull { customer ->
                val fileName = customer.photoFileName ?: return@mapNotNull null
                val path = getCustomer.photoPath(fileName) ?: return@mapNotNull null
                customer.id to path
            }.toMap()
            _loaded.value = true
        }
    }
}
