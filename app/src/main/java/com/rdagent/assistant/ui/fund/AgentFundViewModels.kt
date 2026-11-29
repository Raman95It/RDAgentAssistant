package com.rdagent.assistant.ui.fund

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import com.rdagent.assistant.domain.fund.AgentFundAudit
import com.rdagent.assistant.domain.fund.AgentFundHistory
import com.rdagent.assistant.domain.fund.AgentFundSummary
import com.rdagent.assistant.domain.fund.AgentFundSummaryUseCase
import com.rdagent.assistant.domain.fund.AgentFunding
import com.rdagent.assistant.domain.fund.AgentRecovery
import com.rdagent.assistant.domain.fund.CorrectAgentFundingUseCase
import com.rdagent.assistant.domain.fund.CorrectAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.CorrectFundingResult
import com.rdagent.assistant.domain.fund.CorrectRecoveryResult
import com.rdagent.assistant.domain.fund.FundingCorrectionDraft
import com.rdagent.assistant.domain.fund.FundingDraft
import com.rdagent.assistant.domain.fund.FundingLineDraft
import com.rdagent.assistant.domain.fund.GetAgentFundingUseCase
import com.rdagent.assistant.domain.fund.GetAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.ListAgentFundHistoryUseCase
import com.rdagent.assistant.domain.fund.ListCustomerInstallmentsUseCase
import com.rdagent.assistant.domain.fund.ListFundingAuditsUseCase
import com.rdagent.assistant.domain.fund.ListOutstandingFundingsUseCase
import com.rdagent.assistant.domain.fund.ListRecoveryAuditsUseCase
import com.rdagent.assistant.domain.fund.OutstandingFunding
import com.rdagent.assistant.domain.fund.RecordAgentFundingUseCase
import com.rdagent.assistant.domain.fund.RecordAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.RecordFundingResult
import com.rdagent.assistant.domain.fund.RecordRecoveryResult
import com.rdagent.assistant.domain.fund.RecoveryCorrectionDraft
import com.rdagent.assistant.domain.fund.RecoveryDraft
import com.rdagent.assistant.domain.fund.RecoveryLineDraft
import com.rdagent.assistant.domain.fund.ReverseAgentFundingUseCase
import com.rdagent.assistant.domain.fund.ReverseAgentRecoveryUseCase
import com.rdagent.assistant.domain.fund.ReverseFundingResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class OutstandingFundingUiState(
    val rows: List<OutstandingFunding> = emptyList(),
    val loaded: Boolean = false,
)

@HiltViewModel
class OutstandingFundingsViewModel @Inject constructor(
    private val outstanding: ListOutstandingFundingsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(OutstandingFundingUiState())
    val state: StateFlow<OutstandingFundingUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = OutstandingFundingUiState(outstanding(), loaded = true)
        }
    }
}

data class AgentFundHistoryUiState(
    val customerId: Long,
    val history: AgentFundHistory = AgentFundHistory(emptyList(), emptyList()),
    val loaded: Boolean = false,
)

@HiltViewModel
class AgentFundHistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val history: ListAgentFundHistoryUseCase,
) : ViewModel() {
    private val customerId: Long = savedStateHandle.get<Long>("customerId") ?: error("customerId is required")
    private val _state = MutableStateFlow(AgentFundHistoryUiState(customerId))
    val state: StateFlow<AgentFundHistoryUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = AgentFundHistoryUiState(customerId, history(customerId), loaded = true)
        }
    }
}

data class AgentFundCustomerPickerUiState(
    val customers: List<Customer> = emptyList(),
)

@HiltViewModel
class AgentFundCustomerPickerViewModel @Inject constructor(
    private val searchCustomers: SearchCustomersUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AgentFundCustomerPickerUiState())
    val state: StateFlow<AgentFundCustomerPickerUiState> = _state

    init {
        viewModelScope.launch {
            _state.value = AgentFundCustomerPickerUiState(searchCustomers(""))
        }
    }
}

enum class AgentFundError {
    MissingCustomer,
    NoInstallment,
    NoAllocation,
    InvalidAmount,
    AboveRecoverable,
    BelowRecovered,
    StillRecovered,
}

data class FundingLineUi(
    val installmentId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountRupees: String = "",
)

data class RecordFundingUiState(
    val customers: List<Customer> = emptyList(),
    val customerId: Long? = null,
    val fundedOnEpochDay: Long,
    val lines: List<FundingLineUi> = emptyList(),
    val error: AgentFundError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class RecordFundingViewModel @Inject constructor(
    private val searchCustomers: SearchCustomersUseCase,
    private val installments: ListCustomerInstallmentsUseCase,
    private val record: RecordAgentFundingUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(RecordFundingUiState(fundedOnEpochDay = LocalDate.now().toEpochDay()))
    val state: StateFlow<RecordFundingUiState> = _state

    init {
        viewModelScope.launch {
            _state.update { it.copy(customers = searchCustomers("")) }
        }
    }

    fun onCustomer(id: Long) {
        _state.update { it.copy(customerId = id, error = null, saved = false) }
        viewModelScope.launch {
            val lines = installments(id).map {
                FundingLineUi(it.installmentId, it.accountNumber, it.installmentNumber, it.dueEpochDay)
            }
            _state.update { it.copy(lines = lines) }
        }
    }

    fun onDate(epochDay: Long?) {
        if (epochDay != null) {
            _state.update { it.copy(fundedOnEpochDay = epochDay, error = null) }
        }
    }

    fun onAmount(installmentId: Long, amount: String) {
        _state.update { state ->
            state.copy(
                lines = state.lines.map { if (it.installmentId == installmentId) it.copy(amountRupees = amount) else it },
                error = null,
            )
        }
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = record(
                FundingDraft(
                    current.customerId,
                    current.fundedOnEpochDay,
                    current.lines.filter { it.amountRupees.isNotBlank() }.map {
                        FundingLineDraft(it.installmentId, it.amountRupees)
                    },
                ),
            )
            _state.update {
                when (result) {
                    is RecordFundingResult.Saved -> it.copy(saved = true, error = null)
                    RecordFundingResult.MissingCustomer -> it.copy(error = AgentFundError.MissingCustomer, saved = false)
                    RecordFundingResult.MissingDate -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    RecordFundingResult.NoInstallment -> it.copy(error = AgentFundError.NoInstallment, saved = false)
                    RecordFundingResult.WrongCustomer -> it.copy(error = AgentFundError.NoInstallment, saved = false)
                    RecordFundingResult.InvalidAmount -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                }
            }
        }
    }
}

data class RecoveryLineUi(
    val fundingAllocationId: Long,
    val accountNumber: String,
    val installmentNumber: Int,
    val recoverablePaise: Long,
    val amountRupees: String = "",
)

data class RecordRecoveryUiState(
    val customers: List<Customer> = emptyList(),
    val customerId: Long? = null,
    val recoveredOnEpochDay: Long,
    val lines: List<RecoveryLineUi> = emptyList(),
    val error: AgentFundError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class RecordRecoveryViewModel @Inject constructor(
    private val searchCustomers: SearchCustomersUseCase,
    private val outstanding: ListOutstandingFundingsUseCase,
    private val record: RecordAgentRecoveryUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(RecordRecoveryUiState(recoveredOnEpochDay = LocalDate.now().toEpochDay()))
    val state: StateFlow<RecordRecoveryUiState> = _state

    init {
        viewModelScope.launch {
            _state.update { it.copy(customers = searchCustomers("")) }
        }
    }

    fun onCustomer(id: Long) {
        _state.update { it.copy(customerId = id, error = null, saved = false) }
        viewModelScope.launch {
            val lines = outstanding().filter { it.customerId == id }.map {
                RecoveryLineUi(it.fundingAllocationId, it.accountNumber, it.installmentNumber, it.recoverablePaise)
            }
            _state.update { it.copy(lines = lines) }
        }
    }

    fun onDate(epochDay: Long?) {
        if (epochDay != null) {
            _state.update { it.copy(recoveredOnEpochDay = epochDay, error = null) }
        }
    }

    fun onAmount(fundingAllocationId: Long, amount: String) {
        _state.update { state ->
            state.copy(
                lines = state.lines.map {
                    if (it.fundingAllocationId == fundingAllocationId) it.copy(amountRupees = amount) else it
                },
                error = null,
            )
        }
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = record(
                RecoveryDraft(
                    current.customerId,
                    current.recoveredOnEpochDay,
                    current.lines.filter { it.amountRupees.isNotBlank() }.map {
                        RecoveryLineDraft(it.fundingAllocationId, it.amountRupees)
                    },
                ),
            )
            _state.update {
                when (result) {
                    is RecordRecoveryResult.Saved -> it.copy(saved = true, error = null)
                    RecordRecoveryResult.MissingCustomer -> it.copy(error = AgentFundError.MissingCustomer, saved = false)
                    RecordRecoveryResult.MissingDate -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    RecordRecoveryResult.NoAllocation -> it.copy(error = AgentFundError.NoAllocation, saved = false)
                    RecordRecoveryResult.WrongCustomer -> it.copy(error = AgentFundError.NoAllocation, saved = false)
                    RecordRecoveryResult.InvalidAmount -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    RecordRecoveryResult.AboveRecoverable -> it.copy(error = AgentFundError.AboveRecoverable, saved = false)
                }
            }
        }
    }
}

data class AgentFundSummaryUiState(
    val epochDay: Long,
    val summary: AgentFundSummary = AgentFundSummary(
        com.rdagent.assistant.domain.fund.AgentFundPeriodSummary(0, 0, 0),
        com.rdagent.assistant.domain.fund.AgentFundPeriodSummary(0, 0, 0),
    ),
)

@HiltViewModel
class AgentFundSummaryViewModel @Inject constructor(
    private val summary: AgentFundSummaryUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AgentFundSummaryUiState(LocalDate.now().toEpochDay()))
    val state: StateFlow<AgentFundSummaryUiState> = _state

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
            _state.value = AgentFundSummaryUiState(epochDay, summary(epochDay))
        }
    }
}

data class FundingDetailUiState(
    val funding: AgentFunding? = null,
    val audits: List<AgentFundAudit> = emptyList(),
    val error: AgentFundError? = null,
)

@HiltViewModel
class FundingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val funding: GetAgentFundingUseCase,
    private val audits: ListFundingAuditsUseCase,
    private val reverse: ReverseAgentFundingUseCase,
) : ViewModel() {
    private val fundingId: Long = savedStateHandle.get<Long>("fundingId") ?: error("fundingId is required")
    private val _state = MutableStateFlow(FundingDetailUiState())
    val state: StateFlow<FundingDetailUiState> = _state

    init {
        refresh()
    }

    fun reverseAllocation(allocationId: Long) {
        viewModelScope.launch {
            val result = reverse.allocation(allocationId, LocalDate.now().toEpochDay())
            if (result is ReverseFundingResult.StillRecovered) {
                _state.update { it.copy(error = AgentFundError.StillRecovered) }
            }
            refresh()
        }
    }

    fun reverseFunding() {
        viewModelScope.launch {
            val result = reverse.funding(fundingId, LocalDate.now().toEpochDay())
            if (result is ReverseFundingResult.StillRecovered) {
                _state.update { it.copy(error = AgentFundError.StillRecovered) }
            }
            refresh()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.value = FundingDetailUiState(funding(fundingId), audits(fundingId), _state.value.error)
        }
    }
}

data class RecoveryDetailUiState(
    val recovery: AgentRecovery? = null,
    val audits: List<AgentFundAudit> = emptyList(),
)

@HiltViewModel
class RecoveryDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recovery: GetAgentRecoveryUseCase,
    private val audits: ListRecoveryAuditsUseCase,
    private val reverse: ReverseAgentRecoveryUseCase,
) : ViewModel() {
    private val recoveryId: Long = savedStateHandle.get<Long>("recoveryId") ?: error("recoveryId is required")
    private val _state = MutableStateFlow(RecoveryDetailUiState())
    val state: StateFlow<RecoveryDetailUiState> = _state

    init {
        refresh()
    }

    fun reverseAllocation(allocationId: Long) {
        viewModelScope.launch {
            reverse.allocation(allocationId, LocalDate.now().toEpochDay())
            refresh()
        }
    }

    fun reverseRecovery() {
        viewModelScope.launch {
            reverse.recovery(recoveryId, LocalDate.now().toEpochDay())
            refresh()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.value = RecoveryDetailUiState(recovery(recoveryId), audits(recoveryId))
        }
    }
}

data class CorrectFundingUiState(
    val fundedOnEpochDay: Long = LocalDate.now().toEpochDay(),
    val lines: List<FundingLineUi> = emptyList(),
    val error: AgentFundError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class CorrectFundingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val funding: GetAgentFundingUseCase,
    private val correct: CorrectAgentFundingUseCase,
) : ViewModel() {
    private val fundingId: Long = savedStateHandle.get<Long>("fundingId") ?: error("fundingId is required")
    private val _state = MutableStateFlow(CorrectFundingUiState())
    val state: StateFlow<CorrectFundingUiState> = _state

    init {
        viewModelScope.launch {
            val stored = funding(fundingId) ?: return@launch
            _state.value = CorrectFundingUiState(
                fundedOnEpochDay = stored.fundedOnEpochDay,
                lines = stored.allocations.filter { it.reversedOnEpochDay == null }.map {
                    FundingLineUi(it.id, it.accountNumber, it.installmentNumber, it.dueEpochDay, "")
                },
            )
        }
    }

    fun onDate(epochDay: Long?) {
        if (epochDay != null) {
            _state.update { it.copy(fundedOnEpochDay = epochDay, error = null) }
        }
    }

    fun onAmount(allocationId: Long, amount: String) {
        _state.update { state ->
            state.copy(
                lines = state.lines.map { if (it.installmentId == allocationId) it.copy(amountRupees = amount) else it },
                error = null,
            )
        }
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = correct(
                FundingCorrectionDraft(
                    fundingId,
                    current.fundedOnEpochDay,
                    current.lines.filter { it.amountRupees.isNotBlank() }.associate { it.installmentId to it.amountRupees },
                ),
            )
            _state.update {
                when (result) {
                    is CorrectFundingResult.Saved -> it.copy(saved = true, error = null)
                    CorrectFundingResult.MissingFunding -> it.copy(error = AgentFundError.NoInstallment, saved = false)
                    CorrectFundingResult.MissingDate -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    CorrectFundingResult.InvalidAmount -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    CorrectFundingResult.BelowRecovered -> it.copy(error = AgentFundError.BelowRecovered, saved = false)
                }
            }
        }
    }
}

data class CorrectRecoveryUiState(
    val recoveredOnEpochDay: Long = LocalDate.now().toEpochDay(),
    val lines: List<RecoveryLineUi> = emptyList(),
    val error: AgentFundError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class CorrectRecoveryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recovery: GetAgentRecoveryUseCase,
    private val correct: CorrectAgentRecoveryUseCase,
) : ViewModel() {
    private val recoveryId: Long = savedStateHandle.get<Long>("recoveryId") ?: error("recoveryId is required")
    private val _state = MutableStateFlow(CorrectRecoveryUiState())
    val state: StateFlow<CorrectRecoveryUiState> = _state

    init {
        viewModelScope.launch {
            val stored = recovery(recoveryId) ?: return@launch
            _state.value = CorrectRecoveryUiState(
                recoveredOnEpochDay = stored.recoveredOnEpochDay,
                lines = stored.allocations.filter { it.reversedOnEpochDay == null }.map {
                    RecoveryLineUi(it.id, it.accountNumber, it.installmentNumber, it.amountPaise)
                },
            )
        }
    }

    fun onDate(epochDay: Long?) {
        if (epochDay != null) {
            _state.update { it.copy(recoveredOnEpochDay = epochDay, error = null) }
        }
    }

    fun onAmount(allocationId: Long, amount: String) {
        _state.update { state ->
            state.copy(
                lines = state.lines.map {
                    if (it.fundingAllocationId == allocationId) it.copy(amountRupees = amount) else it
                },
                error = null,
            )
        }
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = correct(
                RecoveryCorrectionDraft(
                    recoveryId,
                    current.recoveredOnEpochDay,
                    current.lines.filter { it.amountRupees.isNotBlank() }
                        .associate { it.fundingAllocationId to it.amountRupees },
                ),
            )
            _state.update {
                when (result) {
                    is CorrectRecoveryResult.Saved -> it.copy(saved = true, error = null)
                    CorrectRecoveryResult.MissingRecovery -> it.copy(error = AgentFundError.NoAllocation, saved = false)
                    CorrectRecoveryResult.MissingDate -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    CorrectRecoveryResult.InvalidAmount -> it.copy(error = AgentFundError.InvalidAmount, saved = false)
                    CorrectRecoveryResult.AboveRecoverable -> it.copy(error = AgentFundError.AboveRecoverable, saved = false)
                }
            }
        }
    }
}
