package com.rdagent.assistant.domain.lock

enum class BiometricAvailability {
    Available,
    Missing,
    NotEnrolled,
    Cancelled,
}

fun shouldOfferBiometric(availability: BiometricAvailability): Boolean {
    return availability == BiometricAvailability.Available
}

fun pinEntryRemainsAvailable(availability: BiometricAvailability): Boolean {
    return when (availability) {
        BiometricAvailability.Available,
        BiometricAvailability.Missing,
        BiometricAvailability.NotEnrolled,
        BiometricAvailability.Cancelled,
        -> true
    }
}
