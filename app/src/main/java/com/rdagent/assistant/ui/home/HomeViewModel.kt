package com.rdagent.assistant.ui.home

import androidx.lifecycle.ViewModel
import com.rdagent.assistant.DatabaseOpenState
import com.rdagent.assistant.FoundationDatabaseOpener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    opener: FoundationDatabaseOpener,
) : ViewModel() {
    val databaseState: StateFlow<DatabaseOpenState> = opener.state
}
