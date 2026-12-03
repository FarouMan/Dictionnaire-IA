package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.LexiconSqliteHelper
import com.example.data.local.UserDatabase
import com.example.data.repository.DictionaryRepository
import com.example.data.translator.TranslatorEngine
import com.example.ui.LexiGlassViewModel
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.GlassActionIconButton
import com.example.ui.components.GlassNavRail
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.NavDestinationItem
import com.example.ui.components.WordDetailBottomSheet
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.TranslatorScreen
import com.example.ui.theme.LexiGlassTheme
import com.example.util.TtsSpeaker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  private val viewModel: LexiGlassViewModel by viewModels {
    val lexicon = LexiconSqliteHelper(applicationContext)
    val userDao = UserDatabase.getInstance(applicationContext).userDao()
    val translator = TranslatorEngine(lexicon)
    val repo = DictionaryRepository(lexicon, translator, userDao)
    val prefs = AppPreferences(applicationContext)
    LexiGlassViewModel.Factory(repo, prefs)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
      val useMaterialYou by viewModel.useMaterialYou.collectAsStateWithLifecycle()
      LexiGlassTheme(darkTheme = isDark, useMaterialYou = useMaterialYou) {
        LexiGlassApp(
          viewModel = viewModel,
          isDark = isDark,
          useMaterialYou = useMaterialYou,
        )
      }
    }
  }
}

@Composable
fun LexiGlassApp(
  viewModel: LexiGlassViewModel,
  isDark: Boolean,
  useMaterialYou: Boolean,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val ttsSpeaker = remember { TtsSpeaker(context) }

  DisposableEffect(Unit) { onDispose { ttsSpeaker.shutdown() } }

  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val stats by viewModel.stats.collectAsStateWithLifecycle()
  val wordOfDay by viewModel.wordOfDay.collectAsStateWithLifecycle()
  val detailStack by viewModel.detailStack.collectAsStateWithLifecycle()
  val selectedEntry = detailStack.lastOrNull()
  val translatorState by viewModel.translatorState.collectAsStateWithLifecycle()
  val dictionaryState by viewModel.dictionaryState.collectAsStateWithLifecycle()
  val neuralStatus by viewModel.neuralModelStatus.collectAsStateWithLifecycle()
  val favorites by viewModel.favorites.collectAsStateWithLifecycle()
  val favoriteKeys by viewModel.favoriteKeySet.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()

  if (selectedTab != 0 && selectedEntry == null) {
    BackHandler { viewModel.selectTab(0) }
  }

  val navItems = remember {
    listOf(
      NavDestinationItem(
        index = 0,
        label = "Traducteur",
        icon = Icons.Outlined.Translate,
        selectedIcon = Icons.Rounded.Translate,
        testTag = "nav_translator",
      ),
      NavDestinationItem(
        index = 1,
        label = "Dictionnaire",
        icon = Icons.Outlined.MenuBook,
        selectedIcon = Icons.Rounded.MenuBook,
        testTag = "nav_dictionary",
      ),
      NavDestinationItem(
        index = 2,
        label = "Favoris",
        icon = Icons.Outlined.BookmarkBorder,
        selectedIcon = Icons.Rounded.Bookmark,
        testTag = "nav_favorites",
      ),
      NavDestinationItem(
        index = 3,
        label = "Historique",
        icon = Icons.Outlined.History,
        selectedIcon = Icons.Rounded.History,
        testTag = "nav_history",
      ),
    )
  }

  val copyText: (String) -> Unit = { text ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("LexiGlass", text))
    scope.launch { snackbarHostState.showSnackbar("Copié dans le presse-papiers") }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    LiquidGlassBackdrop()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 720.dp

      Row(modifier = Modifier.fillMaxSize()) {
        if (useNavRail) {
          GlassNavRail(
            items = navItems,
            selectedIndex = selectedTab,
            onSelect = viewModel::selectTab,
          )
        }

        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = {
            SnackbarHost(
              hostState = snackbarHostState,
              modifier = Modifier.padding(bottom = if (useNavRail) 12.dp else 90.dp),
            ) { data ->
              LiquidGlassCard(
                elevated = true,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier.padding(horizontal = 24.dp),
              ) {
                Text(
                  text = data.visuals.message,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          },
          modifier = Modifier.weight(1f),
        ) { innerPadding ->
          Box(
            modifier = Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding()),
            contentAlignment = Alignment.TopCenter,
          ) {
            Column(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
              // Calm Header with Activable Material You & Light/Dark Toggle
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "LexiGlass",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "FR ⇄ EN · ${stats.totalEntries} mots",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }

                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  LiquidGlassPill(
                    selected = useMaterialYou,
                    onClick = {
                      viewModel.toggleMaterialYou()
                      scope.launch {
                        snackbarHostState.showSnackbar(
                          if (!useMaterialYou) "Style Material You activé"
                          else "Style Verre Doux activé"
                        )
                      }
                    },
                    modifier = Modifier.testTag("toggle_material_you"),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Basculer Material You",
                        tint =
                          if (useMaterialYou) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = if (useMaterialYou) "Material You" else "Verre Doux",
                        style = MaterialTheme.typography.labelSmall,
                        color =
                          if (useMaterialYou) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }

                  GlassActionIconButton(
                    icon = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (isDark) "Mode clair doux" else "Mode sombre doux",
                    onClick = viewModel::toggleTheme,
                    modifier = Modifier.testTag("toggle_dark_theme"),
                  )
                }
              }

              Crossfade(
                targetState = selectedTab,
                modifier = Modifier.weight(1f),
                label = "tab_crossfade",
              ) { tab ->
                when (tab) {
                  0 ->
                    TranslatorScreen(
                      uiState = translatorState,
                      stats = stats,
                      wordOfDay = wordOfDay,
                      neuralStatus = neuralStatus,
                      favoriteKeys = favoriteKeys,
                      onInputChange = viewModel::onTranslatorInputChanged,
                      onSwapLanguages = viewModel::swapLanguages,
                      onSaveHistory = {
                        viewModel.submitTranslationToHistory()
                        scope.launch { snackbarHostState.showSnackbar("Ajouté à l'historique") }
                      },
                      onQuickPhrase = viewModel::applyQuickPhrase,
                      onDownloadNeural = viewModel::downloadNeuralPack,
                      onSpeak = ttsSpeaker::speak,
                      onCopy = copyText,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onOpenEntryDetail = viewModel::openEntryDetail,
                    )
                  1 ->
                    DictionaryScreen(
                      uiState = dictionaryState,
                      stats = stats,
                      favoriteKeys = favoriteKeys,
                      onQueryChange = viewModel::onDictionaryQueryChanged,
                      onLangFilterChange = viewModel::onDictionaryLangChanged,
                      onPosFilterChange = viewModel::onDictionaryPosChanged,
                      onRichFilterChange = viewModel::onDictionaryRichFilterChanged,
                      onLoadMore = viewModel::loadMoreDictionaryEntries,
                      onSpeak = ttsSpeaker::speak,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onOpenDetail = viewModel::openEntryDetail,
                    )
                  2 ->
                    FavoritesScreen(
                      favorites = favorites,
                      onSpeak = ttsSpeaker::speak,
                      onRemoveFavorite = viewModel::removeFavorite,
                      onOpenDetail = viewModel::openEntryDetail,
                    )
                  else ->
                    HistoryScreen(
                      history = history,
                      stats = stats,
                      favoritesCount = favorites.size,
                      onRestoreItem = viewModel::restoreHistoryItem,
                      onDeleteItem = viewModel::deleteHistoryItem,
                      onClearAll = viewModel::clearHistory,
                      onSpeak = ttsSpeaker::speak,
                    )
                }
              }
            }
          }
        }
      }

      if (!useNavRail) {
        FloatingGlassNavBar(
          items = navItems,
          selectedIndex = selectedTab,
          onSelect = viewModel::selectTab,
          modifier = Modifier.align(Alignment.BottomCenter),
        )
      }
    }

    selectedEntry?.let { entry ->
      WordDetailBottomSheet(
        entry = entry,
        isFavorite = favoriteKeys.contains(entry.favoriteKey),
        canGoBack = detailStack.size > 1,
        onGoBack = viewModel::popEntryDetail,
        onDismiss = viewModel::closeEntryDetail,
        onToggleFavorite = { viewModel.toggleFavorite(entry) },
        onSpeak = ttsSpeaker::speak,
        onCopy = copyText,
        onTranslateWord = viewModel::openInTranslator,
        onSelectRelatedWord = viewModel::navigateToRelatedWord,
      )
    }
  }
}
