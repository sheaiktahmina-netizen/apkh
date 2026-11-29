package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

sealed interface JsDialogState {
    data class Alert(
        val title: String,
        val message: String,
        val onDismissed: () -> Unit
    ) : JsDialogState

    data class Confirm(
        val title: String,
        val message: String,
        val onResult: (Boolean) -> Unit
    ) : JsDialogState

    data class Prompt(
        val title: String,
        val message: String,
        val defaultValue: String,
        val onResult: (String?) -> Unit
    ) : JsDialogState
}

data class PageErrorState(
    val description: String,
    val isOfflineError: Boolean
)

@Composable
fun WebProgressIndicator(
    progress: Int,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    if (!Config.ENABLE_PROGRESS_BAR) return
    val progressCd = stringResource(R.string.cd_loading_progress)

    AnimatedVisibility(
        visible = isLoading && progress in 0..99,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        LinearProgressIndicator(
            progress = { (progress / 100f).coerceIn(0.05f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .testTag("webview_progress_bar")
                .semantics { contentDescription = progressCd },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
fun OfflineStatusBanner(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("offline_status_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = stringResource(R.string.cd_offline_icon),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.offline_banner_message),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WebErrorOverlay(
    error: PageErrorState,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (error.isOfflineError) Icons.Outlined.CloudOff else Icons.Outlined.ErrorOutline,
                contentDescription = stringResource(R.string.cd_error_icon),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.page_error_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (error.isOfflineError) {
                    stringResource(R.string.page_error_offline_message)
                } else {
                    stringResource(R.string.page_error_generic_message, error.description)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onGoHome,
                    modifier = Modifier.testTag("error_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.home))
                }
                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag("error_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

@Composable
fun JsDialogHost(dialogState: JsDialogState?) {
    when (dialogState) {
        is JsDialogState.Alert -> {
            AlertDialog(
                onDismissRequest = dialogState.onDismissed,
                title = { Text(dialogState.title.ifBlank { stringResource(R.string.js_alert_title) }) },
                text = { Text(dialogState.message) },
                confirmButton = {
                    TextButton(
                        onClick = dialogState.onDismissed,
                        modifier = Modifier.testTag("js_alert_ok_button")
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }

        is JsDialogState.Confirm -> {
            AlertDialog(
                onDismissRequest = { dialogState.onResult(false) },
                title = { Text(dialogState.title.ifBlank { stringResource(R.string.js_confirm_title) }) },
                text = { Text(dialogState.message) },
                dismissButton = {
                    TextButton(
                        onClick = { dialogState.onResult(false) },
                        modifier = Modifier.testTag("js_confirm_cancel_button")
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { dialogState.onResult(true) },
                        modifier = Modifier.testTag("js_confirm_ok_button")
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }

        is JsDialogState.Prompt -> {
            var inputValue by remember(dialogState) { mutableStateOf(dialogState.defaultValue) }
            AlertDialog(
                onDismissRequest = { dialogState.onResult(null) },
                title = { Text(dialogState.title.ifBlank { stringResource(R.string.js_prompt_title) }) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (dialogState.message.isNotBlank()) {
                            Text(dialogState.message)
                        }
                        OutlinedTextField(
                            value = inputValue,
                            onValueChange = { inputValue = it },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("js_prompt_input")
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { dialogState.onResult(null) },
                        modifier = Modifier.testTag("js_prompt_cancel_button")
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { dialogState.onResult(inputValue) },
                        modifier = Modifier.testTag("js_prompt_ok_button")
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }

        null -> Unit
    }
}
