package com.rdagent.assistant.domain.lock

sealed interface PinOutcome {
    data object Unlocked : PinOutcome

    data object InvalidFormat : PinOutcome

    data object Wrong : PinOutcome
}

class CreatePinUseCase(
    private val repository: PinRepository,
) {
    suspend operator fun invoke(pin: String): PinOutcome {
        if (!PinRules.isFourDigit(pin)) {
            return PinOutcome.InvalidFormat
        }
        repository.save(pin)
        return PinOutcome.Unlocked
    }
}

class CheckPinUseCase(
    private val repository: PinRepository,
) {
    suspend operator fun invoke(pin: String): PinOutcome {
        if (!PinRules.isFourDigit(pin)) {
            return PinOutcome.InvalidFormat
        }
        return if (repository.matches(pin)) PinOutcome.Unlocked else PinOutcome.Wrong
    }
}

class RecordBiometricUnlockUseCase(
    private val repository: PinRepository,
) {
    suspend operator fun invoke(): PinOutcome {
        repository.recordBiometricUnlock()
        return PinOutcome.Unlocked
    }
}
