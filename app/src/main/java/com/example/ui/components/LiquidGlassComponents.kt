package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DictionaryEntry
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ArcticCyan
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.FrostMint
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SapphireElectric

@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
  val glass = LocalGlassTokens.current
  val transition = rememberInfiniteTransition(label = "liquid_orbs")
  val drift1 by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "orb1",
    )
  val drift2 by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "orb2",
    )

  Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Image(
      painter = painterResource(id = R.drawable.img_liquid_glass_bg),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(if (glass.isDark) 0.44f else 0.24f),
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val orb1Center = Offset(w * (0.2f + 0.25f * drift1), h * (0.14f + 0.08f * drift2))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                ArcticCyan.copy(alpha = if (glass.isDark) 0.34f else 0.28f),
                Color.Transparent,
              ),
            center = orb1Center,
            radius = w * 0.65f,
          ),
        center = orb1Center,
        radius = w * 0.65f,
      )

      val orb2Center = Offset(w * (0.85f - 0.22f * drift2), h * (0.48f + 0.12f * drift1))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                AuroraViolet.copy(alpha = if (glass.isDark) 0.28f else 0.22f),
                Color.Transparent,
              ),
            center = orb2Center,
            radius = w * 0.6f,
          ),
        center = orb2Center,
        radius = w * 0.6f,
      )

      val orb3Center = Offset(w * (0.3f + 0.35f * drift2), h * (0.86f - 0.1f * drift1))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                SapphireElectric.copy(alpha = if (glass.isDark) 0.30f else 0.20f),
                Color.Transparent,
              ),
            center = orb3Center,
            radius = w * 0.58f,
          ),
        center = orb3Center,
        radius = w * 0.58f,
      )
    }

    Box(modifier = Modifier.fillMaxSize().background(glass.backdropOverlay))
  }
}

@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(26.dp),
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
      targetValue = if (isPressed && onClick != null) 0.982f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "glass_press",
    )

  val fillBrush =
    Brush.verticalGradient(
      colors =
        if (elevated) listOf(glass.glassElevatedTop, glass.glassElevatedBottom)
        else listOf(glass.glassFillTop, glass.glassFillBottom)
    )

  val borderBrush =
    Brush.linearGradient(
      colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow),
      start = Offset.Zero,
      end = Offset(700f, 700f),
    )

  val clickMod =
    if (onClick != null) {
      Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    } else {
      Modifier
    }

  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .shadow(
          elevation = if (elevated) 18.dp else 10.dp,
          shape = shape,
          ambientColor = Color.Black.copy(alpha = 0.25f),
          spotColor = ArcticCyan.copy(alpha = 0.25f),
        )
        .clip(shape)
        .background(fillBrush)
        .drawBehind {
          // Top luminous liquid refraction sheen
          drawRect(
            brush =
              Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = if (glass.isDark) 0.16f else 0.45f), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.35f,
              )
          )
        }
        .border(width = 1.15.dp, brush = borderBrush, shape = shape)
        .then(clickMod)
        .padding(contentPadding),
    content = content,
  )
}

@Composable
fun LiquidGlassPill(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val glass = LocalGlassTokens.current
  val bgColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.30f else 0.22f)
        else glass.glassFillBottom,
      animationSpec = tween(220),
      label = "pill_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) MaterialTheme.colorScheme.primary else glass.borderMid,
      animationSpec = tween(220),
      label = "pill_border",
    )

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .background(bgColor)
        .border(width = 1.dp, color = borderColor, shape = CircleShape)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
fun GlassActionIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.onSurface,
  size: Dp = 44.dp,
) {
  val glass = LocalGlassTokens.current
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(size)
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(listOf(glass.glassElevatedTop, glass.glassFillBottom))
        )
        .border(1.dp, glass.borderHighlight.copy(alpha = 0.55f), CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
fun PosBadge(pos: String, modifier: Modifier = Modifier) {
  if (pos.isBlank()) return
  val badgeColor =
    when {
      pos.startsWith("n") -> ArcticCyan
      pos.startsWith("v") -> AuroraViolet
      pos.startsWith("adj") -> FrostMint
      pos.startsWith("adv") -> AmberGold
      else -> SapphireElectric
    }
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(badgeColor.copy(alpha = 0.18f))
        .border(0.8.dp, badgeColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
        .padding(horizontal = 8.dp, vertical = 3.dp)
  ) {
    Text(
      text = pos,
      style = MaterialTheme.typography.labelSmall,
      color = badgeColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
fun LangBadge(lang: String, modifier: Modifier = Modifier) {
  val label = if (lang == "fr") "FR" else "EN"
  val accent = if (lang == "fr") ArcticCyan else AuroraViolet
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(accent.copy(alpha = 0.2f))
        .border(0.8.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
        .padding(horizontal = 7.dp, vertical = 2.dp)
  ) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = accent)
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
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .shadow(
            elevation = 20.dp,
            shape = CircleShape,
            ambientColor = Color.Black.copy(alpha = 0.35f),
            spotColor = ArcticCyan.copy(alpha = 0.3f),
          )
          .clip(CircleShape)
          .background(glass.navCapsuleBg)
          .border(
            width = 1.2.dp,
            brush =
              Brush.linearGradient(
                listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
              ),
            shape = CircleShape,
          )
          .padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items.forEach { item ->
        val selected = item.index == selectedIndex
        val pillBrush =
          if (selected) {
            Brush.horizontalGradient(listOf(glass.activePillStart, glass.activePillEnd))
          } else {
            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
          }
        val contentTint by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = tween(200),
            label = "nav_tint",
          )

        Column(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(pillBrush)
              .then(
                if (selected) {
                  Modifier.border(
                    0.8.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    CircleShape,
                  )
                } else Modifier
              )
              .clickable { onSelect(item.index) }
              .testTag(item.testTag)
              .padding(vertical = 8.dp, horizontal = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = if (selected) item.selectedIcon else item.icon,
            contentDescription = item.label,
            tint = contentTint,
            modifier = Modifier.size(21.dp),
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = contentTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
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
    modifier =
      modifier
        .fillMaxHeight()
        .background(glass.navCapsuleBg)
        .border(1.dp, glass.borderMid, RoundedCornerShape(0.dp)),
    containerColor = Color.Transparent,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDetailBottomSheet(
  entry: DictionaryEntry,
  isFavorite: Boolean,
  onDismiss: () -> Unit,
  onToggleFavorite: () -> Unit,
  onSpeak: (String, String) -> Unit,
  onCopy: (String) -> Unit,
  onTranslateWord: (DictionaryEntry) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val glass = LocalGlassTokens.current

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor =
      if (glass.isDark) Color(0xF20B192E) else Color(0xF5F0F9FF),
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 22.dp)
          .padding(bottom = 32.dp),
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
          LangBadge(entry.lang)
          PosBadge(entry.pos)
          Text(
            text = if (entry.lang == "fr") "Français → English" else "English → Français",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Fermer")
        }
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
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
            ),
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
              tint = if (isFavorite) AmberGold else MaterialTheme.colorScheme.onSurface,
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

      LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "TRADUCTIONS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          entry.translationList.forEachIndexed { idx, trans ->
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
