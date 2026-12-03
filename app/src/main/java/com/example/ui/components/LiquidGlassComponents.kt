package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DictionaryEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SoftTagAmber
import com.example.ui.theme.SoftTagAmberDark
import com.example.ui.theme.SoftTagBlue
import com.example.ui.theme.SoftTagBlueDark
import com.example.ui.theme.SoftTagCoral
import com.example.ui.theme.SoftTagCoralDark
import com.example.ui.theme.SoftTagPlum
import com.example.ui.theme.SoftTagPlumDark
import com.example.ui.theme.SoftTagSage
import com.example.ui.theme.SoftTagSageDark

@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
  val glass = LocalGlassTokens.current

  if (glass.useMaterialYou) {
    // Clean, restful Material You solid canvas
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
  } else {
    // Calm, low-glare soft mist backdrop (no harsh neon)
    val base = MaterialTheme.colorScheme.background
    val tintA = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.14f else 0.12f)
    val tintB = MaterialTheme.colorScheme.secondary.copy(alpha = if (glass.isDark) 0.12f else 0.10f)
    Box(modifier = modifier.fillMaxSize().background(base)) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(tintA, Color.Transparent),
              center = Offset(size.width * 0.2f, size.height * 0.18f),
              radius = size.width * 0.7f,
            ),
          center = Offset(size.width * 0.2f, size.height * 0.18f),
          radius = size.width * 0.7f,
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(tintB, Color.Transparent),
              center = Offset(size.width * 0.85f, size.height * 0.75f),
              radius = size.width * 0.65f,
            ),
          center = Offset(size.width * 0.85f, size.height * 0.75f),
          radius = size.width * 0.65f,
        )
      }
    }
  }
}

@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  elevated: Boolean = false,
  onClick: (() -> Unit)? = null,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalGlassTokens.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && onClick != null) 0.988f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "card_press",
    )

  if (glass.useMaterialYou) {
    val containerColor =
      if (elevated) MaterialTheme.colorScheme.surfaceContainerHigh
      else MaterialTheme.colorScheme.surfaceContainerLow
    val borderColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
      modifier =
        modifier
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
          }
          .clip(shape)
          .border(0.75.dp, borderColor, shape)
          .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
      shape = shape,
      color = containerColor,
      tonalElevation = if (elevated) 3.dp else 1.dp,
    ) {
      Box(modifier = Modifier.padding(contentPadding), content = content)
    }
  } else {
    val bodyBrush =
      Brush.verticalGradient(
        colors =
          if (elevated) listOf(glass.paneElevatedTop, glass.paneElevatedBottom)
          else listOf(glass.paneTop, glass.paneBottom)
      )
    val rimBrush =
      Brush.linearGradient(
        colors = listOf(glass.rimBright, glass.rimSoft),
        start = Offset.Zero,
        end = Offset(700f, 700f),
      )

    Box(
      modifier =
        modifier
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
          }
          .shadow(
            elevation = if (elevated) 8.dp else 3.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.25f else 0.08f),
          )
          .clip(shape)
          .background(bodyBrush)
          .border(width = 0.85.dp, brush = rimBrush, shape = shape)
          .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
          .padding(contentPadding),
      content = content,
    )
  }
}

@Composable
fun LiquidGlassPill(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val glass = LocalGlassTokens.current

  if (glass.useMaterialYou) {
    val bg by
      animateColorAsState(
        targetValue =
          if (selected) MaterialTheme.colorScheme.secondaryContainer
          else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = tween(200),
        label = "m3_pill_bg",
      )
    val borderColor =
      if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.outlineVariant

    Box(
      modifier =
        modifier
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(bg)
          .border(0.8.dp, borderColor, CircleShape)
          .clickable(onClick = onClick)
          .padding(horizontal = 14.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      content()
    }
  } else {
    val fillTop by
      animateColorAsState(
        targetValue = if (selected) glass.lensFillTop else glass.paneTop,
        animationSpec = tween(200),
        label = "pill_top",
      )
    val fillBottom by
      animateColorAsState(
        targetValue = if (selected) glass.lensFillBottom else glass.paneBottom,
        animationSpec = tween(200),
        label = "pill_bottom",
      )
    val rimColor by
      animateColorAsState(
        targetValue = if (selected) glass.lensRim else glass.rimSoft,
        animationSpec = tween(200),
        label = "pill_rim",
      )

    Box(
      modifier =
        modifier
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(Brush.verticalGradient(listOf(fillTop, fillBottom)))
          .border(width = if (selected) 1.dp else 0.75.dp, color = rimColor, shape = CircleShape)
          .clickable(onClick = onClick)
          .padding(horizontal = 14.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      content()
    }
  }
}

@Composable
fun GlassActionIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.onSurface,
  size: Dp = 42.dp,
) {
  val glass = LocalGlassTokens.current
  val bg =
    if (glass.useMaterialYou) {
      Brush.verticalGradient(
        listOf(
          MaterialTheme.colorScheme.surfaceContainerHigh,
          MaterialTheme.colorScheme.surfaceContainer,
        )
      )
    } else {
      Brush.verticalGradient(listOf(glass.paneElevatedTop, glass.paneBottom))
    }
  val border =
    if (glass.useMaterialYou) MaterialTheme.colorScheme.outlineVariant else glass.rimSoft

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(size)
        .clip(CircleShape)
        .background(bg)
        .border(0.8.dp, border, CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(19.dp),
    )
  }
}

@Composable
fun PosBadge(pos: String, modifier: Modifier = Modifier) {
  if (pos.isBlank()) return
  val glass = LocalGlassTokens.current
  val accent =
    when {
      pos.startsWith("n") -> if (glass.isDark) SoftTagBlueDark else SoftTagBlue
      pos.startsWith("v") -> if (glass.isDark) SoftTagPlumDark else SoftTagPlum
      pos.startsWith("adj") -> if (glass.isDark) SoftTagSageDark else SoftTagSage
      pos.startsWith("adv") -> if (glass.isDark) SoftTagAmberDark else SoftTagAmber
      else -> if (glass.isDark) SoftTagCoralDark else SoftTagCoral
    }
  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(accent.copy(alpha = 0.14f))
        .border(0.7.dp, accent.copy(alpha = 0.42f), CircleShape)
        .padding(horizontal = 8.dp, vertical = 2.dp)
  ) {
    Text(
      text = pos,
      style = MaterialTheme.typography.labelSmall,
      color = accent,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
fun LangBadge(lang: String, modifier: Modifier = Modifier) {
  val glass = LocalGlassTokens.current
  val label = if (lang == "fr") "FR" else "EN"
  val accent =
    if (lang == "fr") {
      if (glass.isDark) SoftTagSageDark else SoftTagSage
    } else {
      if (glass.isDark) SoftTagBlueDark else SoftTagBlue
    }
  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(accent.copy(alpha = 0.14f))
        .border(0.7.dp, accent.copy(alpha = 0.42f), CircleShape)
        .padding(horizontal = 8.dp, vertical = 2.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = accent,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

data class NavDestinationItem(
  val index: Int,
  val label: String,
  val icon: ImageVector,
  val selectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun FloatingGlassNavBar(
  items: List<NavDestinationItem>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassTokens.current

  if (glass.useMaterialYou) {
    NavigationBar(
      modifier = modifier,
      containerColor = MaterialTheme.colorScheme.surfaceContainer,
      tonalElevation = 2.dp,
    ) {
      items.forEach { item ->
        val selected = item.index == selectedIndex
        NavigationBarItem(
          selected = selected,
          onClick = { onSelect(item.index) },
          icon = {
            Icon(
              imageVector = if (selected) item.selectedIcon else item.icon,
              contentDescription = item.label,
            )
          },
          label = {
            Text(
              text = item.label,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          modifier = Modifier.testTag(item.testTag),
        )
      }
    }
    return
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxWidth()
          .height(62.dp)
          .shadow(
            elevation = 12.dp,
            shape = CircleShape,
            ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.35f else 0.12f),
          )
          .clip(CircleShape)
          .background(glass.dockFill)
          .border(
            width = 0.9.dp,
            brush = Brush.linearGradient(listOf(glass.rimBright, glass.rimSoft)),
            shape = CircleShape,
          )
          .padding(4.dp)
    ) {
      val itemWidth = maxWidth / items.size.coerceAtLeast(1)
      val lensOffset by
        animateDpAsState(
          targetValue = itemWidth * selectedIndex,
          animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
          label = "liquid_lens_slide",
        )

      Box(
        modifier =
          Modifier.offset(x = lensOffset)
            .width(itemWidth)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(glass.lensFillTop, glass.lensFillBottom)))
            .border(0.85.dp, glass.lensRim, CircleShape)
      )

      Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        items.forEach { item ->
          val selected = item.index == selectedIndex
          val tint by
            animateColorAsState(
              targetValue =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              animationSpec = tween(180),
              label = "dock_tint",
            )

          Column(
            modifier =
              Modifier.weight(1f)
                .fillMaxHeight()
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = { onSelect(item.index) },
                )
                .testTag(item.testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = if (selected) item.selectedIcon else item.icon,
              contentDescription = item.label,
              tint = tint,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelSmall,
              color = tint,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun GlassNavRail(
  items: List<NavDestinationItem>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassTokens.current
  NavigationRail(
    modifier = modifier.fillMaxHeight(),
    containerColor =
      if (glass.useMaterialYou) MaterialTheme.colorScheme.surfaceContainer else glass.dockFill,
  ) {
    Spacer(modifier = Modifier.height(24.dp))
    items.forEach { item ->
      val selected = item.index == selectedIndex
      NavigationRailItem(
        selected = selected,
        onClick = { onSelect(item.index) },
        icon = {
          Icon(
            imageVector = if (selected) item.selectedIcon else item.icon,
            contentDescription = item.label,
          )
        },
        label = { Text(item.label, maxLines = 1) },
        modifier = Modifier.testTag(item.testTag),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordDetailBottomSheet(
  entry: DictionaryEntry,
  isFavorite: Boolean,
  canGoBack: Boolean,
  onGoBack: () -> Unit,
  onDismiss: () -> Unit,
  onToggleFavorite: () -> Unit,
  onSpeak: (String, String) -> Unit,
  onCopy: (String) -> Unit,
  onTranslateWord: (DictionaryEntry) -> Unit,
  onSelectRelatedWord: (String, String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val glass = LocalGlassTokens.current
  val synAccent = if (glass.isDark) SoftTagSageDark else SoftTagSage
  val antAccent = if (glass.isDark) SoftTagCoralDark else SoftTagCoral

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor =
      if (glass.useMaterialYou) MaterialTheme.colorScheme.surfaceContainerLow
      else glass.sheetSurface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (canGoBack) {
            GlassActionIconButton(
              icon = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Mot précédent",
              onClick = onGoBack,
              size = 34.dp,
            )
          }
          LangBadge(entry.lang)
          PosBadge(entry.pos)
          Text(
            text = if (entry.lang == "fr") "Français → English" else "English → Français",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        GlassActionIconButton(
          icon = Icons.Rounded.Close,
          contentDescription = "Fermer",
          onClick = onDismiss,
          size = 34.dp,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = entry.word,
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (entry.phonetic.isNotBlank()) {
          Text(
            text = entry.phonetic,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        LiquidGlassPill(
          selected = false,
          onClick = { onSpeak(entry.word, entry.lang) },
          modifier = Modifier.testTag("detail_speak_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = "Écouter",
              modifier = Modifier.size(18.dp),
              tint = MaterialTheme.colorScheme.primary,
            )
            Text("Écouter", style = MaterialTheme.typography.labelLarge)
          }
        }

        LiquidGlassPill(
          selected = isFavorite,
          onClick = onToggleFavorite,
          modifier = Modifier.testTag("detail_favorite_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
              contentDescription = "Favori",
              modifier = Modifier.size(18.dp),
              tint =
                if (isFavorite) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              if (isFavorite) "Enregistré" else "Favori",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        GlassActionIconButton(
          icon = Icons.Rounded.ContentCopy,
          contentDescription = "Copier",
          onClick = { onCopy("${entry.word} — ${entry.translations}") },
        )
      }

      // Translations Section
      LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "TRADUCTIONS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          entry.translationList.forEachIndexed { idx, trans ->
            if (idx > 0) {
              HorizontalDivider(color = glass.dividerHairline, thickness = 0.6.dp)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${idx + 1}.",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = trans,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              val targetLang = if (entry.lang == "fr") "en" else "fr"
              IconButton(
                onClick = { onSpeak(trans, targetLang) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = "Écouter la traduction",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // Synonyms Section (Interactive chips!)
      if (entry.synonymList.isNotEmpty()) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "SYNONYMES (${entry.synonymList.size})",
              style = MaterialTheme.typography.labelSmall,
              color = synAccent,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              entry.synonymList.forEach { syn ->
                Box(
                  modifier =
                    Modifier.clip(CircleShape)
                      .background(synAccent.copy(alpha = 0.13f))
                      .border(0.75.dp, synAccent.copy(alpha = 0.40f), CircleShape)
                      .clickable { onSelectRelatedWord(syn, entry.lang) }
                      .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Text(
                    text = syn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Antonyms Section (Interactive chips!)
      if (entry.antonymList.isNotEmpty()) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "ANTONYMES (${entry.antonymList.size})",
              style = MaterialTheme.typography.labelSmall,
              color = antAccent,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              entry.antonymList.forEach { ant ->
                Box(
                  modifier =
                    Modifier.clip(CircleShape)
                      .background(antAccent.copy(alpha = 0.13f))
                      .border(0.75.dp, antAccent.copy(alpha = 0.40f), CircleShape)
                      .clickable { onSelectRelatedWord(ant, entry.lang) }
                      .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Text(
                    text = ant,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Examples Section
      if (entry.exampleList.isNotEmpty()) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "EXEMPLES EN CONTEXTE",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
            entry.exampleList.forEach { example ->
              Text(
                text = "• $example",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      LiquidGlassPill(
        selected = true,
        onClick = { onTranslateWord(entry) },
        modifier = Modifier.fillMaxWidth().testTag("detail_open_translator"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            Icons.Rounded.Translate,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(2.dp))
          Text(
            text = "Ouvrir dans le traducteur",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
