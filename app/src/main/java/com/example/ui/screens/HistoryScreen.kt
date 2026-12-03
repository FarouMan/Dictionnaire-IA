package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HistoryEntity
import com.example.data.model.DictionaryStats
import com.example.ui.components.GlassActionIconButton
import com.example.ui.components.LangBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
  history: List<HistoryEntity>,
  stats: DictionaryStats,
  favoritesCount: Int,
  onRestoreItem: (HistoryEntity) -> Unit,
  onDeleteItem: (Long) -> Unit,
  onClearAll: () -> Unit,
  onSpeak: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val fmt = NumberFormat.getIntegerInstance(Locale.FRANCE)
  val dateFmt = SimpleDateFormat("dd MMM · HH:mm", Locale.FRANCE)

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Lexicon Stats Summary
    LiquidGlassCard(
      elevated = true,
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatMetric(value = fmt.format(stats.totalEntries), label = "Total mots")
          StatMetric(value = fmt.format(stats.frenchEntries), label = "Français")
          StatMetric(value = fmt.format(stats.englishEntries), label = "English")
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatMetric(value = fmt.format(stats.synonymEntries), label = "Avec synonymes")
          StatMetric(value = fmt.format(stats.antonymEntries), label = "Avec antonymes")
          StatMetric(value = favoritesCount.toString(), label = "Favoris")
        }
      }
    }

    if (history.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(bottom = 110.dp),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "Historique vide",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Appuyez sur « Mémoriser » ou une suggestion dans le traducteur pour retrouver vos traductions ici.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "TRADUCTIONS RÉCENTES",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LiquidGlassPill(
          selected = false,
          onClick = onClearAll,
          modifier = Modifier.testTag("clear_history_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              Icons.Rounded.DeleteSweep,
              contentDescription = "Tout effacer",
              modifier = Modifier.size(16.dp),
            )
            Text("Tout effacer", style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = history, key = { it.id }) { item ->
          LiquidGlassCard(
            onClick = { onRestoreItem(item) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  LangBadge(item.sourceLang)
                  Text(
                    text = "→",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  LangBadge(item.targetLang)
                  Text(
                    text = dateFmt.format(Date(item.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  GlassActionIconButton(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Écouter la traduction",
                    onClick = { onSpeak(item.translatedText, item.targetLang) },
                    size = 34.dp,
                  )
                  GlassActionIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Supprimer",
                    onClick = { onDeleteItem(item.id) },
                    size = 34.dp,
                  )
                }
              }

              Text(
                text = item.sourceText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )

              Text(
                text = item.translatedText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatMetric(value: String, label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
