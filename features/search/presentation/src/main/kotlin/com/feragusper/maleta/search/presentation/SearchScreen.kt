package com.feragusper.maleta.search.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feragusper.maleta.design.component.EmojiCard
import com.feragusper.maleta.design.component.LoadingContent
import com.feragusper.maleta.design.component.MessageContent
import com.feragusper.maleta.design.component.SearchField
import com.feragusper.maleta.design.component.StatusTransition
import com.feragusper.maleta.design.theme.MaletaTheme
import com.feragusper.maleta.design.theme.Spacing
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.destination.domain.location
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.presentation.ErrorContent

@Composable
internal fun SearchScreen(viewModel: SearchViewModel, onDestinationClick: (id: Long) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onDestinationClick = onDestinationClick,
    )
}

@Composable
private fun SearchScreen(
    uiState: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onDestinationClick: (id: Long) -> Unit,
) {
    Scaffold(
        // As the top bar, the field keeps its height when the keyboard leaves little room.
        topBar = {
            SearchField(
                text = uiState.query,
                onTextChange = { onIntent(SearchIntent.QueryChanged(it)) },
                label = stringResource(R.string.search_label),
                clearDescription = stringResource(R.string.search_clear),
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(horizontal = Spacing.medium, vertical = Spacing.small),
            )
        },
    ) { innerPadding ->
        StatusTransition(
            state = uiState.content,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        ) { content ->
            when (content) {
                SearchContent.Idle -> MessageContent("🧳", stringResource(R.string.search_hint))
                SearchContent.Loading -> LoadingContent()
                SearchContent.Empty -> MessageContent("🔭", stringResource(R.string.search_empty))
                is SearchContent.Results -> DestinationList(content.items, onDestinationClick)
                is SearchContent.Error -> ErrorContent(
                    error = content.error,
                    onRetry = { onIntent(SearchIntent.RetryClicked) },
                )
            }
        }
    }
}

@Composable
private fun DestinationList(items: List<Destination>, onDestinationClick: (id: Long) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.medium, vertical = Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        items(items, key = { it.id }) { destination ->
            EmojiCard(
                emoji = "📍",
                title = destination.name,
                supportingText = destination.location,
                onClick = { onDestinationClick(destination.id) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ResultsPreview() = SearchScreenPreview(
    SearchContent.Results(
        listOf(
            Destination(1, "Londres", "Inglaterra", "Reino Unido", null, 51.5, -0.1),
            Destination(2, "Antártida", null, null, null, -78.2, 16.4),
        ),
    ),
)

@PreviewLightDark
@Composable
private fun IdlePreview() = SearchScreenPreview(SearchContent.Idle)

@PreviewLightDark
@Composable
private fun EmptyPreview() = SearchScreenPreview(SearchContent.Empty)

@PreviewLightDark
@Composable
private fun ErrorPreview() = SearchScreenPreview(SearchContent.Error(DomainError.Network))

@Composable
private fun SearchScreenPreview(content: SearchContent) {
    MaletaTheme {
        SearchScreen(
            uiState = SearchUiState(query = "Londres", content = content),
            onIntent = {},
            onDestinationClick = {},
        )
    }
}
