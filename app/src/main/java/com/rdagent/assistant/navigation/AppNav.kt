package com.rdagent.assistant.navigation

object AppNav {
    const val LOCK = "lock"
    const val HOME = "home"
    val destinations: List<String> = listOf(LOCK, HOME)
    const val startDestination: String = LOCK
    const val removeLockFromBackStack: Boolean = true
}
