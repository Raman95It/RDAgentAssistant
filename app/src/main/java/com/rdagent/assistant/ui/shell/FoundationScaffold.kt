package com.rdagent.assistant.ui.shell

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rdagent.assistant.R

enum class PrimaryActionPlacement {
    AppBar,
    Floating,
}

enum class ScaffoldBar {
    Large,
    Medium,
}

val LocalAppearanceNestedScroll = compositionLocalOf<Modifier> { Modifier }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoundationScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    bar: ScaffoldBar = ScaffoldBar.Medium,
    primaryAction: (@Composable () -> Unit)? = null,
    primaryActionPlacement: PrimaryActionPlacement = PrimaryActionPlacement.AppBar,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = if (bar == ScaffoldBar.Large) {
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    } else {
        null
    }
    val scrollModifier = if (scrollBehavior != null) {
        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    } else {
        Modifier
    }
    CompositionLocalProvider(LocalAppearanceNestedScroll provides scrollModifier) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                AppearanceBar(
                    title = title,
                    onBack = onBack,
                    bar = bar,
                    scrollBehavior = scrollBehavior,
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceBar(
    title: String,
    onBack: (() -> Unit)?,
    bar: ScaffoldBar,
    scrollBehavior: TopAppBarScrollBehavior?,
    actions: @Composable RowScope.() -> Unit,
) {
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    )
    val navigation = @Composable {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.foundationTouchTarget()) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                )
            }
        }
    }
    val titleText = @Composable {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = if (bar == ScaffoldBar.Large) {
                Modifier.testTag("headline-medium-title")
            } else {
                Modifier
            },
        )
    }
    if (bar == ScaffoldBar.Large) {
        LargeTopAppBar(
            title = titleText,
            navigationIcon = navigation,
            actions = actions,
            colors = colors,
            scrollBehavior = scrollBehavior,
        )
    } else {
        MediumTopAppBar(
            title = titleText,
            navigationIcon = navigation,
            actions = actions,
            colors = colors,
            scrollBehavior = scrollBehavior,
        )
    }
}

fun Modifier.foundationTouchTarget(): Modifier =
    defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
