package com.feragusper.maleta.detail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feragusper.maleta.design.component.Emoji
import com.feragusper.maleta.design.component.EmojiCard
import com.feragusper.maleta.design.component.LoadingContent
import com.feragusper.maleta.design.component.MaletaCard
import com.feragusper.maleta.design.component.SectionTitle
import com.feragusper.maleta.design.component.StatusTransition
import com.feragusper.maleta.design.theme.MaletaTheme
import com.feragusper.maleta.design.theme.Spacing
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.destination.domain.location
import com.feragusper.maleta.detail.domain.DailyForecast
import com.feragusper.maleta.detail.domain.DestinationForecast
import com.feragusper.maleta.detail.domain.PackingItem
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.presentation.ErrorContent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

// The app is only in Spanish, so dates do not follow the device language.
private val DayFormatter =
    DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.forLanguageTag("es-ES"))

@Composable
internal fun DetailScreen(viewModel: DetailViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DetailScreen(uiState = uiState, onIntent = viewModel::onIntent, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(
    uiState: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.detail_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        StatusTransition(state = uiState, modifier = Modifier.fillMaxSize()) { state ->
            when (state) {
                DetailUiState.Loading -> LoadingContent(Modifier.padding(innerPadding))
                is DetailUiState.Ready -> ReadyContent(state, innerPadding)
                is DetailUiState.Error -> ErrorContent(
                    error = state.error,
                    onRetry = { onIntent(DetailIntent.RetryClicked) },
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun ReadyContent(uiState: DetailUiState.Ready, contentPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.medium),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        item { DestinationHeader(uiState.forecast.destination) }
        item { SectionTitle(stringResource(R.string.detail_packing)) }
        if (uiState.packingList.isEmpty()) {
            item {
                EmojiCard(
                    emoji = "👌",
                    title = stringResource(R.string.packing_nothing_special),
                    supportingText = stringResource(R.string.packing_nothing_special_reason),
                )
            }
        }
        items(uiState.packingList) { PackingItemCard(it) }
        item { SectionTitle(stringResource(R.string.detail_forecast)) }
        items(uiState.forecast.days) { DayCard(it) }
        item {
            Text(
                text = stringResource(R.string.detail_attribution),
                modifier = Modifier.padding(vertical = Spacing.medium),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DestinationHeader(destination: Destination) {
    MaletaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Emoji("🧳", size = 48.dp)
        Text(
            text = destination.name,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        destination.location?.let {
            Text(text = it, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun PackingItemCard(item: PackingItem) {
    val coldOrRain = MaterialTheme.colorScheme.secondaryContainer
    val heatOrSun = MaterialTheme.colorScheme.tertiaryContainer
    when (item) {
        is PackingItem.Coat -> EmojiCard(
            emoji = "🧥",
            title = stringResource(R.string.packing_coat),
            supportingText = stringResource(
                R.string.packing_coat_reason,
                stringResource(R.string.detail_degrees, item.minTemp.roundToInt()),
            ),
            containerColor = coldOrRain,
        )
        is PackingItem.Umbrella -> EmojiCard(
            emoji = "☔",
            title = stringResource(R.string.packing_umbrella),
            supportingText = pluralStringResource(
                R.plurals.packing_umbrella_reason,
                item.rainyDays,
                item.rainyDays,
            ),
            containerColor = coldOrRain,
        )
        is PackingItem.LightClothes -> EmojiCard(
            emoji = "👕",
            title = stringResource(R.string.packing_light_clothes),
            supportingText = stringResource(
                R.string.packing_light_clothes_reason,
                stringResource(R.string.detail_degrees, item.maxTemp.roundToInt()),
            ),
            containerColor = heatOrSun,
        )
        is PackingItem.Sunscreen -> EmojiCard(
            emoji = "😎",
            title = stringResource(R.string.packing_sunscreen),
            supportingText =
                stringResource(R.string.packing_sunscreen_reason, item.uvIndex.roundToInt()),
            containerColor = heatOrSun,
        )
    }
}

@Composable
private fun DayCard(day: DailyForecast) {
    MaletaCard {
        Text(
            text = day.date.format(DayFormatter).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium,
        )
        EmojiText(
            emoji = "🌡️",
            text = stringResource(
                R.string.detail_temperatures,
                valueOrNoData(R.string.detail_degrees, day.minTemp?.roundToInt()),
                valueOrNoData(R.string.detail_degrees, day.maxTemp?.roundToInt()),
            ),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            EmojiText(
                emoji = "💧",
                text = stringResource(
                    R.string.detail_rain,
                    valueOrNoData(R.string.detail_percentage, day.rainProbability),
                ),
            )
            EmojiText(
                emoji = "☀️",
                text = stringResource(
                    R.string.detail_uv,
                    day.uvIndex?.roundToInt()?.toString()
                        ?: stringResource(R.string.detail_no_data),
                ),
            )
        }
    }
}

@Composable
private fun EmojiText(emoji: String, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Emoji(emoji, size = 16.dp)
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun valueOrNoData(formatRes: Int, value: Int?): String =
    if (value == null) stringResource(R.string.detail_no_data) else stringResource(formatRes, value)

private val PreviewForecast = DestinationForecast(
    destination = Destination(1, "Londres", "Inglaterra", "Reino Unido", null, 51.5, -0.1),
    days = listOf(
        DailyForecast(LocalDate.of(2026, 12, 22), 4.7, 8.5, 18, 0.25),
        DailyForecast(LocalDate.of(2026, 12, 23), 5.6, 11.7, null, null),
    ),
)

@PreviewLightDark
@Composable
private fun ReadyPreview() = DetailScreenPreview(
    DetailUiState.Ready(PreviewForecast, listOf(PackingItem.Coat(4.7), PackingItem.Umbrella(2))),
)

@PreviewLightDark
@Composable
private fun NothingSpecialPreview() = DetailScreenPreview(
    DetailUiState.Ready(PreviewForecast, packingList = emptyList()),
)

@PreviewLightDark
@Composable
private fun ErrorPreview() = DetailScreenPreview(DetailUiState.Error(DomainError.Server))

@Composable
private fun DetailScreenPreview(uiState: DetailUiState) {
    MaletaTheme {
        DetailScreen(uiState = uiState, onIntent = {}, onBack = {})
    }
}
