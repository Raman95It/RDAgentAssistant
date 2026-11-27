package com.rdagent.assistant

import com.rdagent.assistant.data.db.FoundationMarkerDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed interface DatabaseOpenState {
    data object Opening : DatabaseOpenState
    data object Ready : DatabaseOpenState
    data object Failed : DatabaseOpenState
}

@Singleton
class FoundationDatabaseOpener @Inject constructor(
    private val markerDao: FoundationMarkerDao,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<DatabaseOpenState>(DatabaseOpenState.Opening)
    val state: StateFlow<DatabaseOpenState> = _state

    fun start() {
        scope.launch {
            _state.value = openFoundationDatabase(markerDao)
        }
    }
}

suspend fun openFoundationDatabase(
    markerDao: FoundationMarkerDao,
    openedAtEpochMillis: Long = System.currentTimeMillis(),
): DatabaseOpenState {
    return withContext(Dispatchers.IO) {
        try {
            markerDao.ensureOpened(openedAtEpochMillis)
            DatabaseOpenState.Ready
        } catch (_: Exception) {
            DatabaseOpenState.Failed
        }
    }
}
