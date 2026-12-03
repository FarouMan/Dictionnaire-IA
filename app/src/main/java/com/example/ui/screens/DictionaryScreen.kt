package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DictLangFilter
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryStats
import com.example.data.model.PosFilter
import com.example.data.model.RichFilter
import com.example.ui.DictionaryUiState
import com.example.ui.components.GlassActionIconButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DictionaryScreen(
  uiState: DictionaryUiState,
  stats: DictionaryStats,
  favoriteKeys: Set<String>,
  onQueryChange: (String) -> Unit,
  onLangFilterChange: (DictLangFilter) -> Unit,
  onPosFilterChange: (PosFilter) -> Unit,
  onRichFilterChange: (RichFilter) -> Unit,
  onLoadMore: () -> Unit,
  onSpeak: (String, String) -> Unit,
  onToggleFavorite: (DictionaryEntry) -> Unit,
  onOpenDetail: (DictionaryEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val fmt = NumberFormat.getIntegerInstance(Locale.FRANCE)
  val formattedTotal = fmt.format(stats.totalEntries)

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Search Bar
    LiquidGlassCard(
      elevated = true,
      shape = CircleShape,
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = "Rechercher",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )

        Box(modifier = Modifier.weight(1f)) {
          if (uiState.query.isEmpty()) {
            Text(
              text = "Rechercher parmi $formattedTotal mots…",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
          }
          BasicTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().testTag("dict_search_input"),
          )
        }

        if (uiState.query.isNotEmpty()) {
          GlassActionIconButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Effacer la recherche",
            onClick = { onQueryChange("") },
            size = 32.dp,
            modifier = Modifier.testTag("clear_dict_search"),
          )
        }
      }
    }

    // Language & Thesaurus Filter Row
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DictLangFilter.entries.forEach { filter ->
        val selected = uiState.langFilter == filter
        LiquidGlassPill(
          selected = selected,
          onClick = { onLangFilterChange(filter) },
          modifier = Modifier.testTag("lang_filter_${filter.name.lowercase()}"),
        ) {
          Text(
            text = filter.label,
            style = MaterialTheme.typography.labelLarge,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      RichFilter.entries.forEach { rich ->
        if (rich != RichFilter.ALL) {
          val selected = uiState.richFilter == rich
          LiquidGlassPill(
            selected = selected,
            onClick = {
              onRichFilterChange(if (selected) RichFilter.ALL else rich)
            },
            modifier = Modifier.testTag("rich_filter_${rich.name.lowercase()}"),
          ) {
            Text(
              text = rich.label,
              style = MaterialTheme.typography.labelMedium,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Part-of-Speech Filter Row
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      PosFilter.entries.forEach { pos ->
        val selected = uiState.posFilter == pos
        LiquidGlassPill(
          selected = selected,
          onClick = { onPosFilterChange(pos) },
          modifier = Modifier.testTag("pos_filter_${pos.name.lowercase()}"),
        ) {
          Text(
            text = pos.label,
            style = MaterialTheme.typography.labelMedium,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Results List
    if (uiState.isLoading && uiState.entries.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
    } else if (uiState.entries.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(bottom = 96.dp),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              Icons.Rounded.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = "Aucun mot trouvé",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Essayez une autre orthographe ou réinitialisez les filtres.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dictionary_list"),
        contentPadding = PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        itemsIndexed(
          items = uiState.entries,
          key = { _, item -> item.id },
        ) { index, entry ->
          if (index >= uiState.entries.size - 12 && uiState.hasMore && !uiState.isLoading) {
            LaunchedEffect(uiState.entries.size) { onLoadMore() }
          }
          DictionaryResultCard(
            entry = entry,
            isFavorite = favoriteKeys.contains(entry.favoriteKey),
            onClick = { onOpenDetail(entry) },
            onSpeak = { onSpeak(entry.word, entry.lang) },
            onToggleFavorite = { onToggleFavorite(entry) },
          )
        }

        if (uiState.isLoading) {
          item {
            Box(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
      }
    }
  }
}
