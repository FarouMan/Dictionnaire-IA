package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteWordEntity
import com.example.data.model.DictionaryEntry
import com.example.ui.components.GlassActionIconButton
import com.example.ui.components.LangBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.PosBadge

@Composable
fun FavoritesScreen(
  favorites: List<FavoriteWordEntity>,
  onSpeak: (String, String) -> Unit,
  onRemoveFavorite: (String) -> Unit,
  onOpenDetail: (DictionaryEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  var flashcardMode by remember { mutableStateOf(false) }
  var cardIndex by remember { mutableIntStateOf(0) }
  var flipped by remember { mutableStateOf(false) }

  if (favorites.isEmpty()) {
    Box(
      modifier = modifier.fillMaxSize().padding(horizontal = 20.dp).padding(bottom = 110.dp),
      contentAlignment = Alignment.Center,
    ) {
      LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.BookmarkBorder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = "Aucun favori enregistré",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Appuyez sur l'icône signet d'un mot dans le dictionnaire ou le traducteur pour le réviser ici en cartes mémoires.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
    return
  }

  val safeIndex = cardIndex.coerceIn(0, favorites.lastIndex)

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Mode Switcher Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${favorites.size} mot${if (favorites.size > 1) "s" else ""} sauvegardé${if (favorites.size > 1) "s" else ""}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LiquidGlassPill(
          selected = !flashcardMode,
          onClick = { flashcardMode = false },
          modifier = Modifier.testTag("favorites_list_mode"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              Icons.Rounded.FormatListBulleted,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Text("Liste", style = MaterialTheme.typography.labelMedium)
          }
        }
        LiquidGlassPill(
          selected = flashcardMode,
          onClick = {
            flashcardMode = true
            flipped = false
          },
          modifier = Modifier.testTag("favorites_flashcard_mode"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              Icons.Rounded.Style,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Text("Cartes", style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }

    if (!flashcardMode) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = favorites, key = { it.favoriteKey }) { fav ->
          val entry = fav.toDictionaryEntry()
          DictionaryResultCard(
            entry = entry,
            isFavorite = true,
            onClick = { onOpenDetail(entry) },
            onSpeak = { onSpeak(entry.word, entry.lang) },
            onToggleFavorite = { onRemoveFavorite(fav.favoriteKey) },
          )
        }
      }
    } else {
      val currentFav = favorites[safeIndex]
      Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 116.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "CARTE ${safeIndex + 1} / ${favorites.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(12.dp))

        LiquidGlassCard(
          elevated = true,
          onClick = { flipped = !flipped },
          modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp).testTag("flashcard_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LangBadge(currentFav.lang)
                PosBadge(currentFav.pos)
              }
              GlassActionIconButton(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Écouter",
                onClick = { onSpeak(currentFav.word, currentFav.lang) },
                size = 38.dp,
              )
            }

            AnimatedContent(targetState = flipped, label = "flashcard_flip") { showBack ->
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 16.dp),
              ) {
                if (!showBack) {
                  Text(
                    text = currentFav.word,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                  )
                  if (currentFav.phonetic.isNotBlank()) {
                    Text(
                      text = currentFav.phonetic,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                } else {
                  Text(
                    text = currentFav.translations,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                  )
                  if (currentFav.examples.isNotBlank()) {
                    Text(
                      text = currentFav.examples.lineSequence().firstOrNull().orEmpty(),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                Icons.Rounded.Flip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = if (flipped) "Touchez pour voir le mot" else "Touchez pour révéler la traduction",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          LiquidGlassPill(
            selected = false,
            onClick = {
              cardIndex = if (safeIndex == 0) favorites.lastIndex else safeIndex - 1
              flipped = false
            },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Précédent")
              Text("Précédent", style = MaterialTheme.typography.labelLarge)
            }
          }

          LiquidGlassPill(
            selected = true,
            onClick = {
              cardIndex = (safeIndex + 1) % favorites.size
              flipped = false
            },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text("Suivant", style = MaterialTheme.typography.labelLarge)
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Suivant")
            }
          }
        }
      }
    }
  }
}
