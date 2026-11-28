package com.rdagent.assistant.ui.shell

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rdagent.assistant.R

enum class PrimaryActionPlacement {
    AppBar,
    Floating,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoundationScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    primaryAction: (@Composable () -> Unit)? = null,
    primaryActionPlacement: PrimaryActionPlacement = PrimaryActionPlacement.AppBar,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                actions = {
                    if (
                        primaryAction != null &&
                        primaryActionPlacement == PrimaryActionPlacement.AppBar
                    ) {
                        primaryAction()
                    }
                },
            )
        },
        floatingActionButton = {
            if (
                primaryAction != null &&
                primaryActionPlacement == PrimaryActionPlacement.Floating
            ) {
                primaryAction()
            }
        },
        content = content,
    )
}

fun Modifier.foundationTouchTarget(): Modifier =
    defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
