package com.rdagent.assistant.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.theme.Appearance

@Composable
fun DestinationCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val clickable = if (onClick == null) {
        Modifier
    } else {
        Modifier.clickable(onClick = onClick)
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = Appearance.screenInset)
            .animateContentSize()
            .then(clickable)
            .testTag("destination-card"),
        shape = Appearance.cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(Appearance.relatedGap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Appearance.relatedGap),
        ) {
            if (leading != null) {
                leading()
            } else {
                IconBadge(icon)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Appearance.relatedGap),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.testTag("card-title"),
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("card-subtitle"),
                    )
                }
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.testTag("card-trailing"),
                )
            }
        }
    }
}

@Composable
fun IconBadge(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .testTag("card-icon"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
fun AppearanceSaveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.foundationTouchTarget(),
        shape = Appearance.controlShape,
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null)
        Spacer(Modifier.width(Appearance.relatedGap))
        Text(stringResource(R.string.customer_save))
    }
}

@Composable
fun AppearanceTextAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.foundationTouchTarget(),
        shape = Appearance.controlShape,
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(Appearance.relatedGap))
        Text(label)
    }
}

@Composable
fun RowScope.AppearanceButtonContent(icon: ImageVector, label: String) {
    Icon(icon, contentDescription = null)
    Spacer(Modifier.width(Appearance.relatedGap))
    Text(label)
}

@Composable
fun AnimatedErrorText(message: String?) {
    AnimatedVisibility(visible = message != null) {
        if (message != null) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(Appearance.screenInset),
            )
        }
    }
}

@Composable
fun LoadingOrEmpty(
    loaded: Boolean,
    isEmpty: Boolean,
    emptyMessage: String,
    emptyIcon: ImageVector,
    emptyAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val phase = when {
        !loaded -> "loading"
        isEmpty -> "empty"
        else -> "content"
    }
    Crossfade(targetState = phase, label = "list-phase") { shown ->
        when (shown) {
            "loading" -> ListSkeleton()
            "empty" -> EmptyListState(emptyMessage, emptyIcon, emptyAction)
            else -> content()
        }
    }
}

@Composable
fun ListSkeleton() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "skeleton-alpha",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Appearance.screenInset)
            .testTag("list-skeleton"),
        verticalArrangement = Arrangement.spacedBy(Appearance.cardGap),
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .graphicsLayer { this.alpha = alpha }
                    .clip(Appearance.cardShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            )
        }
    }
}

@Composable
fun EmptyListState(
    message: String,
    icon: ImageVector,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Appearance.screenInset)
            .testTag("empty-list"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Appearance.relatedGap),
    ) {
        IconBadge(icon)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (action != null) {
            action()
        }
    }
}
