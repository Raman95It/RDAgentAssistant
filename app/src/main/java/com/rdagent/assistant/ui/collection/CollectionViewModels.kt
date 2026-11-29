package com.rdagent.assistant.ui.collection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.collection.AddPaymentModeResult
import com.rdagent.assistant.domain.collection.AddPaymentModeUseCase
import com.rdagent.assistant.domain.collection.CollectionCorrectionDraft
import com.rdagent.assistant.domain.collection.CollectionDraft
import com.rdagent.assistant.domain.collection.CollectionLineDraft
import com.rdagent.assistant.domain.collection.CorrectCollectionResult
import com.rdagent.assistant.domain.collection.CorrectCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.CustomerCollection
import com.rdagent.assistant.domain.collection.DailyCollectionSummaryUseCase
import com.rdagent.assistant.domain.collection.GetCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.ListCollectionAuditsUseCase
import com.rdagent.assistant.domain.collection.ListCustomerCollectionsUseCase
import com.rdagent.assistant.domain.collection.ListOutstandingInstallmentsUseCase
import com.rdagent.assistant.domain.collection.ListPaymentModesUseCase
import com.rdagent.assistant.domain.collection.OutstandingInstallment
import com.rdagent.assistant.domain.collection.PaymentMode
import com.rdagent.assistant.domain.collection.RecordCollectionResult
import com.rdagent.assistant.domain.collection.RecordCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.ReverseCustomerCollectionUseCase
import com.rdagent.assistant.domain.collection.CollectionAudit
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class OutstandingUiState(
    val rows: List<OutstandingInstallment> = emptyList(),
    val loaded: Boolean = false,
)

@HiltViewModel
class OutstandingCollectionsViewModel @Inject constructor(
    private val outstanding: ListOutstandingInstallmentsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(OutstandingUiState())
    val state: StateFlow<OutstandingUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = OutstandingUiState(outstanding(), loaded = true)
        }
    }
}

data class CollectionHistoryUiState(
    val customerId: Long,
    val rows: List<CustomerCollection> = emptyList(),
    val loaded: Boolean = false,
)

@HiltViewModel
class CollectionHistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val history: ListCustomerCollectionsUseCase,
) : ViewModel() {
    private val customerId: Long = savedStateHandle.get<Long>("customerId")
        ?: error("customerId is required")
    private val _state = MutableStateFlow(CollectionHistoryUiState(customerId))
    val state: StateFlow<CollectionHistoryUiState> = _state

    init {
        viewModelScope.launch {
            _state.value = CollectionHistoryUiState(customerId, history(customerId), loaded = true)
        }
    }
}

data class CollectionCustomerPickerUiState(
    val customers: List<Customer> = emptyList(),
)

@HiltViewModel
class CollectionCustomerPickerViewModel @Inject constructor(
    private val searchCustomers: SearchCustomersUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(CollectionCustomerPickerUiState())
    val state: StateFlow<CollectionCustomerPickerUiState> = _state

    init {
        viewModelScope.launch {
            _state.value = CollectionCustomerPickerUiState(searchCustomers(""))
        }
    }
}

enum class RecordCollectionError {
    MissingCustomer,
    MissingMode,
    NoInstallment,
    InvalidAmount,
    AboveOutstanding,
    DuplicateReference,
}

data class RecordLineUi(
    val installmentId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val outstandingPaise: Long,
    val amountRupees: String = "",
)

data class RecordCollectionUiState(
    val customers: List<Customer> = emptyList(),
    val customerId: Long? = null,
    val collectedOnEpochDay: Long,
    val modes: List<PaymentMode> = emptyList(),
    val modeId: Long? = null,
    val reference: String = "",
    val lines: List<RecordLineUi> = emptyList(),
    val error: RecordCollectionError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class RecordCollectionViewModel @Inject constructor(
    private val searchCustomers: SearchCustomersUseCase,
    private val modes: ListPaymentModesUseCase,
    private val outstanding: ListOutstandingInstallmentsUseCase,
    private val record: RecordCustomerCollectionUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        RecordCollectionUiState(collectedOnEpochDay = LocalDate.now().toEpochDay()),
    )
    val state: StateFlow<RecordCollectionUiState> = _state

    init {
        viewModelScope.launch {
            _state.update {
                it.copy(customers = searchCustomers(""), modes = modes())
            }
        }
    }

    fun onCustomer(id: Long) {
        _state.update { it.copy(customerId = id, error = null, saved = false) }
        viewModelScope.launch {
            val lines = outstanding().filter { it.customerId == id }.map { row ->
                RecordLineUi(
                    installmentId = row.installmentId,
                    accountNumber = row.accountNumber,
                    installmentNumber = row.installmentNumber,
                    dueEpochDay = row.dueEpochDay,
                    outstandingPaise = row.outstandingPaise,
                )
            }
            _state.update { it.copy(lines = lines) }
        }
    }

    fun onDate(epochDay: Long?) {
        if (epochDay != null) {
            _state.update { it.copy(collectedOnEpochDay = epochDay, error = null, saved = false) }
        }
    }

    fun onMode(id: Long) {
        _state.update { it.copy(modeId = id, error = null, saved = false) }
    }

    fun onReference(value: String) {
        _state.update { it.copy(reference = value, error = null, saved = false) }
    }

    fun onAmount(installmentId: Long, value: String) {
        _state.update { state ->
            state.copy(
                lines = state.lines.map { line ->
                    if (line.installmentId == installmentId) line.copy(amountRupees = value) else line
                },
                error = null,
                saved = false,
            )
        }
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = record(
                CollectionDraft(
                    customerId = current.customerId,
                    collectedOnEpochDay = current.collectedOnEpochDay,
                    modeId = current.modeId,
                    reference = current.reference,
                    lines = current.lines
                        .filter { it.amountRupees.isNotBlank() }
                        .map { CollectionLineDraft(it.installmentId, it.amountRupees) },
                ),
            )
            _state.update {
                when (result) {
                    is RecordCollectionResult.Saved -> it.copy(error = null, saved = true)
                    RecordCollectionResult.MissingCustomer -> it.copy(error = RecordCollectionError.MissingCustomer, saved = false)
                    RecordCollectionResult.MissingDate -> it.copy(error = RecordCollectionError.MissingCustomer, saved = false)
                    RecordCollectionResult.MissingMode -> it.copy(error = RecordCollectionError.MissingMode, saved = false)
                    RecordCollectionResult.NoInstallment -> it.copy(error = RecordCollectionError.NoInstallment, saved = false)
                    RecordCollectionResult.WrongCustomer -> it.copy(error = RecordCollectionError.NoInstallment, saved = false)
                    RecordCollectionResult.InvalidAmount -> it.copy(error = RecordCollectionError.InvalidAmount, saved = false)
                    RecordCollectionResult.AboveOutstanding -> it.copy(error = RecordCollectionError.AboveOutstanding, saved = false)
                    RecordCollectionResult.DuplicateReference -> it.copy(error = RecordCollectionError.DuplicateReference, saved = false)
                }
            }
        }
    }
}

enum class AddModeError { InvalidName, DuplicateName }

data class AddModeUiState(
    val name: String = "",
    val error: AddModeError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class AddPaymentModeViewModel @Inject constructor(
    private val addMode: AddPaymentModeUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AddModeUiState())
    val state: StateFlow<AddModeUiState> = _state

    fun onName(value: String) {
        _state.update { it.copy(name = value, error = null, saved = false) }
    }

    fun save() {
        val name = _state.value.name
        viewModelScope.launch {
            _state.update {
                when (val result = addMode(name)) {
                    is AddPaymentModeResult.Saved -> it.copy(error = null, saved = true)
                    AddPaymentModeResult.InvalidName -> it.copy(error = AddModeError.InvalidName, saved = false)
                    AddPaymentModeResult.DuplicateName -> it.copy(error = AddModeError.DuplicateName, saved = false)
                }
            }
        }
    }
}

data class DailySummaryUiState(
    val epochDay: Long,
    val collectedPaise: Long = 0,
    val reversedPaise: Long = 0,
)

@HiltViewModel
class DailyCollectionSummaryViewModel @Inject constructor(
    private val summary: DailyCollectionSummaryUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(DailySummaryUiState(LocalDate.now().toEpochDay()))
    val state: StateFlow<DailySummaryUiState> = _state

    init {
        refresh(_state.value.epochDay)
    }

    fun onDate(epochDay: Long?) {
        if (epochDay != null) {
            refresh(epochDay)
        }
    }

    private fun refresh(epochDay: Long) {
        viewModelScope.launch {
            val totals = summary(epochDay)
            _state.value = DailySummaryUiState(epochDay, totals.collectedPaise, totals.reversedPaise)
        }
    }
}

data class CollectionDetailUiState(
    val collection: CustomerCollection? = null,
    val audits: List<CollectionAudit> = emptyList(),
)

@HiltViewModel
class CollectionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCollection: GetCustomerCollectionUseCase,
    private val audits: ListCollectionAuditsUseCase,
    private val reverse: ReverseCustomerCollectionUseCase,
) : ViewModel() {
    private val collectionId: Long = savedStateHandle.get<Long>("collectionId")
        ?: error("collectionId is required")
    private val _state = MutableStateFlow(CollectionDetailUiState())
    val state: StateFlow<CollectionDetailUiState> = _state

    init {
        refresh()
    }

    fun reverseAllocation(allocationId: Long) {
        viewModelScope.launch {
            reverse.allocation(allocationId, LocalDate.now().toEpochDay())
            refresh()
        }
    }

    fun reverseCollection() {
        viewModelScope.launch {
            reverse.collection(collectionId, LocalDate.now().toEpochDay())
            refresh()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.value = CollectionDetailUiState(getCollection(collectionId), audits(collectionId))
        }
    }
}

data class CorrectCollectionUiState(
    val collectionId: Long,
    val collectedOnEpochDay: Long? = null,
    val modes: List<PaymentMode> = emptyList(),
    val modeId: Long? = null,
    val reference: String = "",
    val amounts: Map<Long, String> = emptyMap(),
    val labels: Map<Long, String> = emptyMap(),
    val error: RecordCollectionError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class CorrectCollectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCollection: GetCustomerCollectionUseCase,
    private val modes: ListPaymentModesUseCase,
    private val correct: CorrectCustomerCollectionUseCase,
) : ViewModel() {
    private val collectionId: Long = savedStateHandle.get<Long>("collectionId")
        ?: error("collectionId is required")
    private val _state = MutableStateFlow(CorrectCollectionUiState(collectionId))
    val state: StateFlow<CorrectCollectionUiState> = _state

    init {
        viewModelScope.launch {
            val collection = getCollection(collectionId) ?: return@launch
            _state.update {
                it.copy(
                    collectedOnEpochDay = collection.collectedOnEpochDay,
                    modes = modes(),
                    modeId = collection.modeId,
                    reference = collection.referenceNumber.orEmpty(),
                    amounts = collection.allocations.filter { allocation -> allocation.reversedOnEpochDay == null }
                        .associate { allocation -> allocation.id to RdInstallment.formatPaise(allocation.amountPaise) },
                    labels = collection.allocations.associate { allocation ->
                        allocation.id to "${allocation.accountNumber} ${allocation.installmentNumber}"
                    },
                )
            }
        }
    }

    fun onDate(epochDay: Long?) {
        _state.update { it.copy(collectedOnEpochDay = epochDay, error = null, saved = false) }
    }

    fun onMode(id: Long) {
        _state.update { it.copy(modeId = id, error = null, saved = false) }
    }

    fun onReference(value: String) {
        _state.update { it.copy(reference = value, error = null, saved = false) }
    }

    fun onAmount(allocationId: Long, value: String) {
        _state.update { state ->
            state.copy(amounts = state.amounts + (allocationId to value), error = null, saved = false)
        }
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = correct(
                CollectionCorrectionDraft(
                    collectionId = current.collectionId,
                    collectedOnEpochDay = current.collectedOnEpochDay,
                    modeId = current.modeId,
                    reference = current.reference,
                    amounts = current.amounts,
                ),
            )
            _state.update {
                when (result) {
                    is CorrectCollectionResult.Saved -> it.copy(error = null, saved = true)
                    CorrectCollectionResult.MissingCollection -> it.copy(error = RecordCollectionError.NoInstallment, saved = false)
                    CorrectCollectionResult.MissingDate -> it.copy(error = RecordCollectionError.MissingCustomer, saved = false)
                    CorrectCollectionResult.MissingMode -> it.copy(error = RecordCollectionError.MissingMode, saved = false)
                    CorrectCollectionResult.InvalidAmount -> it.copy(error = RecordCollectionError.InvalidAmount, saved = false)
                    CorrectCollectionResult.AboveOutstanding -> it.copy(error = RecordCollectionError.AboveOutstanding, saved = false)
                    CorrectCollectionResult.DuplicateReference -> it.copy(error = RecordCollectionError.DuplicateReference, saved = false)
                }
            }
        }
    }
}
