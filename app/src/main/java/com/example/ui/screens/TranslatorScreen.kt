package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryStats
import com.example.data.model.LanguageDirection
import com.example.data.model.NeuralModelStatus
import com.example.data.model.TranslationMode
import com.example.ui.TranslatorUiState
import com.example.ui.components.GlassActionIconButton
import com.example.ui.components.LangBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.PosBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SoftTagCoral
import com.example.ui.theme.SoftTagCoralDark
import com.example.ui.theme.SoftTagSage
import com.example.ui.theme.SoftTagSageDark

private data class QuickPhrase(
  val text: String,
  val direction: LanguageDirection,
)

private val QUICK_PHRASES =
  listOf(
    QuickPhrase("bonjour", LanguageDirection.FR_TO_EN),
    QuickPhrase("lumière", LanguageDirection.FR_TO_EN),
    QuickPhrase("beau", LanguageDirection.FR_TO_EN),
    QuickPhrase("beautiful", LanguageDirection.EN_TO_FR),
    QuickPhrase("Comment allez-vous aujourd'hui ?", LanguageDirection.FR_TO_EN),
    QuickPhrase("Learning languages opens new horizons", LanguageDirection.EN_TO_FR),
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslatorScreen(
  uiState: TranslatorUiState,
  stats: DictionaryStats,
  wordOfDay: DictionaryEntry?,
  neuralStatus: NeuralModelStatus,
  favoriteKeys: Set<String>,
  onInputChange: (String) -> Unit,
  onSwapLanguages: () -> Unit,
  onSaveHistory: () -> Unit,
  onQuickPhrase: (String, LanguageDirection) -> Unit,
  onDownloadNeural: () -> Unit,
  onSpeak: (String, String) -> Unit,
  onCopy: (String) -> Unit,
  onToggleFavorite: (DictionaryEntry) -> Unit,
  onOpenEntryDetail: (DictionaryEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val glass = LocalGlassTokens.current
  var swapRotationTarget by remember { mutableFloatStateOf(0f) }
  val swapRotation by
    animateFloatAsState(
      targetValue = swapRotationTarget,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "swap_rot",
    )

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
        .padding(bottom = 116.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Calm Engine Status Bar
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
            .border(
              0.75.dp,
              MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
              CircleShape,
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Text(
          text = "${stats.totalEntries} mots · syn. & ant.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }

      when (neuralStatus) {
        NeuralModelStatus.READY -> {
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))
                .border(
                  0.75.dp,
                  MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                  CircleShape,
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Phrases neuronales prêtes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
        NeuralModelStatus.DOWNLOADING -> {
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                strokeWidth = 1.8.dp,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Téléchargement pack phrases…",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
        NeuralModelStatus.NOT_DOWNLOADED -> {
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                  0.75.dp,
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                  CircleShape,
                )
                .clickable { onDownloadNeural() }
                .testTag("download_neural_button")
                .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                Icons.Rounded.CloudDownload,
                contentDescription = "Télécharger le pack neuronal",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Activer phrases neuronales",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
        else -> Unit
      }
    }

    // Unified Split Translator Pane
    LiquidGlassCard(
      elevated = true,
      shape = RoundedCornerShape(28.dp),
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(18.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LangBadge(uiState.direction.sourceCode)
            Text(
              text = uiState.direction.sourceLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (uiState.inputText.isNotBlank()) {
              GlassActionIconButton(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Écouter le texte source",
                onClick = { onSpeak(uiState.inputText, uiState.direction.sourceCode) },
                size = 34.dp,
              )
              GlassActionIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Effacer",
                onClick = { onInputChange("") },
                size = 34.dp,
                modifier = Modifier.testTag("clear_translator_input"),
              )
            }
          }
        }

        Box(modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp)) {
          if (uiState.inputText.isEmpty()) {
            Text(
              text = "Entrez un mot ou une phrase…",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
          }
          BasicTextField(
            value = uiState.inputText,
            onValueChange = onInputChange,
            textStyle =
              MaterialTheme.typography.headlineSmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
              ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions =
              KeyboardActions(
                onDone = {
                  focusManager.clearFocus()
                  onSaveHistory()
                }
              ),
            modifier = Modifier.fillMaxWidth().testTag("translator_input"),
          )
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          HorizontalDivider(color = glass.dividerHairline, thickness = 0.8.dp)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier.clip(CircleShape)
                  .background(
                    if (glass.useMaterialYou) MaterialTheme.colorScheme.surfaceContainerHigh
                    else glass.sheetSurface
                  )
                  .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
              LangBadge(uiState.direction.targetCode)
              Text(
                text = uiState.direction.targetLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }

            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondaryContainer)
                  .border(
                    0.9.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    CircleShape,
                  )
                  .clickable {
                    swapRotationTarget += 180f
                    onSwapLanguages()
                  }
                  .testTag("swap_languages_button"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = "Inverser les langues",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = swapRotation },
              )
            }
          }
        }

        AnimatedVisibility(
          visible = uiState.inputText.isNotBlank(),
          enter = fadeIn() + expandVertically(),
          exit = fadeOut() + shrinkVertically(),
        ) {
          val result = uiState.result
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (uiState.isTranslating && result == null) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
              )
            } else if (result != null) {
              Text(
                text = result.translatedText,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("translation_output_text"),
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text =
                    when (result.mode) {
                      TranslationMode.DICTIONARY_EXACT -> "Dictionnaire exact"
                      TranslationMode.NEURAL_OFFLINE -> "Traduction neuronale"
                      TranslationMode.LEXICON_PHRASE -> "Traduction lexicale"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  GlassActionIconButton(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Écouter la traduction",
                    onClick = {
                      onSpeak(result.translatedText, uiState.direction.targetCode)
                    },
                    tint = MaterialTheme.colorScheme.primary,
                    size = 36.dp,
                    modifier = Modifier.testTag("speak_translation_button"),
                  )
                  GlassActionIconButton(
                    icon = Icons.Rounded.ContentCopy,
                    contentDescription = "Copier la traduction",
                    onClick = { onCopy(result.translatedText) },
                    size = 36.dp,
                    modifier = Modifier.testTag("copy_translation_button"),
                  )
                  LiquidGlassPill(
                    selected = true,
                    onClick = {
                      focusManager.clearFocus()
                      onSaveHistory()
                    },
                    modifier = Modifier.testTag("save_history_button"),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                      )
                      Text("Mémoriser", style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // Dictionary Entries & Word Breakdown
    val result = uiState.result
    if (uiState.inputText.isNotBlank() && result != null) {
      if (result.exactEntries.isNotEmpty()) {
        Text(
          text = "FICHES DU DICTIONNAIRE & THÉSAURUS",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 6.dp),
        )
        result.exactEntries.forEach { entry ->
          DictionaryResultCard(
            entry = entry,
            isFavorite = favoriteKeys.contains(entry.favoriteKey),
            onClick = { onOpenEntryDetail(entry) },
            onSpeak = { onSpeak(entry.word, entry.lang) },
            onToggleFavorite = { onToggleFavorite(entry) },
          )
        }
      }

      if (result.wordBreakdown.size > 1) {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "MOT À MOT (TOUCHEZ UN MOT)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              result.wordBreakdown.forEach { gloss ->
                val matched = gloss.entry
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(14.dp))
                      .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                      .border(
                        0.75.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(14.dp),
                      )
                      .then(
                        if (matched != null) {
                          Modifier.clickable { onOpenEntryDetail(matched) }
                        } else Modifier
                      )
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                  Column {
                    Text(
                      text = gloss.original,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "→ ${gloss.translated}",
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (matched != null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Empty State: Quick Phrases + Word of the Day
    if (uiState.inputText.isBlank()) {
      Text(
        text = "SUGGESTIONS RAPIDES",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, top = 2.dp),
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QUICK_PHRASES.forEach { phrase ->
          LiquidGlassPill(
            selected = false,
            onClick = { onQuickPhrase(phrase.text, phrase.direction) },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = phrase.direction.sourceShort,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = phrase.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      if (wordOfDay != null) {
        val isFav = favoriteKeys.contains(wordOfDay.favoriteKey)
        LiquidGlassCard(
          elevated = true,
          onClick = { onOpenEntryDetail(wordOfDay) },
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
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
                Icon(
                  Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "MOT DU JOUR",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.tertiary,
                )
              }
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                LangBadge(wordOfDay.lang)
                PosBadge(wordOfDay.pos)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = wordOfDay.word,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (wordOfDay.phonetic.isNotBlank()) {
                  Text(
                    text = wordOfDay.phonetic,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassActionIconButton(
                  icon = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = "Écouter le mot du jour",
                  onClick = { onSpeak(wordOfDay.word, wordOfDay.lang) },
                  size = 36.dp,
                )
                GlassActionIconButton(
                  icon = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                  contentDescription = "Enregistrer le mot du jour",
                  onClick = { onToggleFavorite(wordOfDay) },
                  tint =
                    if (isFav) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurface,
                  size = 36.dp,
                )
              }
            }

            Text(
              text = wordOfDay.translations,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (wordOfDay.synonymList.isNotEmpty()) {
              Text(
                text = "Syn. : ${wordOfDay.synonymList.take(4).joinToString(" · ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (glass.isDark) SoftTagSageDark else SoftTagSage,
                maxLines = 1,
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
fun DictionaryResultCard(
  entry: DictionaryEntry,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onSpeak: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassTokens.current
  val synColor = if (glass.isDark) SoftTagSageDark else SoftTagSage
  val antColor = if (glass.isDark) SoftTagCoralDark else SoftTagCoral

  LiquidGlassCard(
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LangBadge(entry.lang)
          Text(
            text = entry.word,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          PosBadge(entry.pos)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          GlassActionIconButton(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Écouter ${entry.word}",
            onClick = onSpeak,
            size = 34.dp,
          )
          GlassActionIconButton(
            icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = "Favori",
            onClick = onToggleFavorite,
            tint =
              if (isFavorite) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            size = 34.dp,
          )
        }
      }

      if (entry.phonetic.isNotBlank()) {
        Text(
          text = entry.phonetic,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Text(
        text = entry.translations,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )

      if (entry.synonymList.isNotEmpty()) {
        Text(
          text = "Syn. : ${entry.synonymList.take(4).joinToString(" · ")}",
          style = MaterialTheme.typography.bodyMedium,
          color = synColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (entry.antonymList.isNotEmpty()) {
        Text(
          text = "Ant. : ${entry.antonymList.take(3).joinToString(" · ")}",
          style = MaterialTheme.typography.bodyMedium,
          color = antColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (entry.exampleList.isNotEmpty()) {
        Text(
          text = entry.exampleList.first(),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
