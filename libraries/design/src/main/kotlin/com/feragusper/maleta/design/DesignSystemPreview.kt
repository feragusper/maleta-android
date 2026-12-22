package com.feragusper.maleta.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.feragusper.maleta.design.component.EmojiCard
import com.feragusper.maleta.design.component.LoadingContent
import com.feragusper.maleta.design.component.MessageContent
import com.feragusper.maleta.design.component.SearchField
import com.feragusper.maleta.design.component.SectionTitle
import com.feragusper.maleta.design.theme.MaletaTheme
import com.feragusper.maleta.design.theme.Spacing

/** All the components together, to check changes in the theme at a glance. */
@PreviewLightDark
@Composable
private fun DesignSystemPreview() {
    MaletaTheme {
        Surface {
            Column(
                modifier = Modifier.padding(Spacing.medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                SearchField("Text", onTextChange = {}, label = "Label", clearDescription = "")
                SectionTitle("Section title")
                EmojiCard("📍", "Default", "Supporting text")
                EmojiCard(
                    emoji = "🧳",
                    title = "Primary",
                    supportingText = "Brand",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
                EmojiCard(
                    emoji = "🧥",
                    title = "Secondary",
                    supportingText = "Cold and rain",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                )
                EmojiCard(
                    emoji = "👕",
                    title = "Tertiary",
                    supportingText = "Heat and sun",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
                LoadingContent(modifier = Modifier.height(120.dp))
                MessageContent("🔭", "Message", modifier = Modifier.height(160.dp))
            }
        }
    }
}
