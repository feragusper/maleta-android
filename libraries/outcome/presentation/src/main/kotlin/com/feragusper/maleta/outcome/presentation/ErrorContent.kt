package com.feragusper.maleta.outcome.presentation

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.feragusper.maleta.design.component.MessageContent
import com.feragusper.maleta.outcome.domain.DomainError

@Composable
fun ErrorContent(error: DomainError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageContent(
        emoji = error.emoji,
        text = stringResource(error.messageRes),
        modifier = modifier,
    ) {
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

private val DomainError.emoji: String
    get() = when (this) {
        DomainError.Network -> "📡"
        DomainError.Server -> "🔧"
        DomainError.Unknown -> "😕"
    }

private val DomainError.messageRes: Int
    get() = when (this) {
        DomainError.Network -> R.string.error_network
        DomainError.Server -> R.string.error_server
        DomainError.Unknown -> R.string.error_unknown
    }
