package com.rdagent.assistant.domain.lock

object PinRules {
    fun isFourDigit(pin: String): Boolean = pin.length == 4 && pin.all { it.isDigit() }
}
