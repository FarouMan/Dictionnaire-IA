package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.FavoriteWordEntity
import com.example.data.local.HistoryEntity
import com.example.data.model.DictLangFilter
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryStats
import com.example.data.model.LanguageDirection
import com.example.data.model.NeuralModelStatus
import com.example.data.model.PosFilter
import com.example.data.model.RichFilter
import com.example.data.model.TranslationMode
import com.example.data.model.TranslationResult
import com.example.data.repository.DictionaryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TranslatorUiState(
  val direction: LanguageDirection = LanguageDirection.FR_TO_EN,
  val inputText: String = "",
  val isTranslating: Boolean = false,
  val result: TranslationResult? = null,
)

data class DictionaryUiState(
  val query: String = "",
  val langFilter: DictLangFilter = DictLangFilter.ALL,
  val posFilter: PosFilter = PosFilter.ALL,
  val richFilter: RichFilter = RichFilter.ALL,
  val entries: List<DictionaryEntry> = emptyList(),
  val isLoading: Boolean = true,
  val hasMore: Boolean = true,
)

class LexiGlassViewModel(
  private val repository: DictionaryRepository,
  private val prefs: AppPreferences,
) : ViewModel() {

  private val _selectedTab = MutableStateFlow(0)
  val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

  private val _isDarkTheme = MutableStateFlow(prefs.isDarkTheme)
  val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

  private val _useMaterialYou = MutableStateFlow(prefs.useMaterialYou)
  val useMaterialYou: StateFlow<Boolean> = _useMaterialYou.asStateFlow()

  private val _stats = MutableStateFlow(DictionaryStats())
  val stats: StateFlow<DictionaryStats> = _stats.asStateFlow()

  private val _wordOfDay = MutableStateFlow<DictionaryEntry?>(null)
  val wordOfDay: StateFlow<DictionaryEntry?> = _wordOfDay.asStateFlow()

  private val _detailStack = MutableStateFlow<List<DictionaryEntry>>(emptyList())
  val detailStack: StateFlow<List<DictionaryEntry>> = _detailStack.asStateFlow()

  private val _translatorState = MutableStateFlow(TranslatorUiState())
  val translatorState: StateFlow<TranslatorUiState> = _translatorState.asStateFlow()

  private val _dictionaryState = MutableStateFlow(DictionaryUiState())
  val dictionaryState: StateFlow<DictionaryUiState> = _dictionaryState.asStateFlow()

  val neuralModelStatus: StateFlow<NeuralModelStatus> = repository.neuralModelStatus

  val favorites: StateFlow<List<FavoriteWordEntity>> =
    repository.favorites.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val favoriteKeySet: StateFlow<Set<String>> =
    repository.favoriteKeys
      .combine(MutableStateFlow(Unit)) { keys, _ -> keys.toSet() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet(),
      )

  val history: StateFlow<List<HistoryEntity>> =
    repository.history.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private var translateJob: Job? = null
  private var searchJob: Job? = null
  private var currentDictOffset = 0
  private val pageSize = 80

  init {
    viewModelScope.launch {
      _stats.value = repository.getStats()
      _wordOfDay.value = repository.getWordOfDay()
      repository.refreshNeuralStatus()
      loadDictionaryPage(reset = true)
    }
  }

  fun selectTab(index: Int) {
    _selectedTab.value = index
  }

  fun toggleTheme() {
    val next = !_isDarkTheme.value
    _isDarkTheme.value = next
    prefs.isDarkTheme = next
  }

  fun toggleMaterialYou() {
    val next = !_useMaterialYou.value
    _useMaterialYou.value = next
    prefs.useMaterialYou = next
  }

  fun openEntryDetail(entry: DictionaryEntry) {
    _detailStack.value = listOf(entry)
  }

  fun navigateToRelatedWord(word: String, lang: String) {
    viewModelScope.launch {
      val matches = repository.lookupExactOrStemmed(word, lang)
      if (matches.isNotEmpty()) {
        _detailStack.update { it + matches.first() }
      } else {
        // Fallback: jump to dictionary search for this word
        _detailStack.value = emptyList()
        _selectedTab.value = 1
        onDictionaryQueryChanged(word)
      }
    }
  }

  fun popEntryDetail() {
    _detailStack.update { stack -> if (stack.size > 1) stack.dropLast(1) else emptyList() }
  }

  fun closeEntryDetail() {
    _detailStack.value = emptyList()
  }

  fun onTranslatorInputChanged(text: String) {
    _translatorState.update { it.copy(inputText = text) }
    translateJob?.cancel()
    val clean = text.trim()
    if (clean.isEmpty()) {
      _translatorState.update { it.copy(isTranslating = false, result = null) }
      return
    }
    translateJob =
      viewModelScope.launch {
        _translatorState.update { it.copy(isTranslating = true) }
        delay(220)
        val dir = _translatorState.value.direction
        val res = repository.translate(clean, dir)
        _translatorState.update { it.copy(isTranslating = false, result = res) }
      }
  }

  fun submitTranslationToHistory() {
    val res = _translatorState.value.result ?: return
    if (res.sourceText.isBlank() || res.translatedText.isBlank()) return
    viewModelScope.launch {
      repository.saveToHistory(
        sourceLang = res.direction.sourceCode,
        targetLang = res.direction.targetCode,
        sourceText = res.sourceText,
        translatedText = res.translatedText,
        isDictionaryWord = res.mode == TranslationMode.DICTIONARY_EXACT,
      )
    }
  }

  fun swapLanguages() {
    val current = _translatorState.value
    val nextDir = current.direction.swapped()
    val nextInput = current.result?.translatedText ?: current.inputText
    _translatorState.update { it.copy(direction = nextDir, inputText = nextInput) }
    if (nextInput.isNotBlank()) {
      onTranslatorInputChanged(nextInput)
    }
  }

  fun applyQuickPhrase(phrase: String, direction: LanguageDirection) {
    _translatorState.update { it.copy(direction = direction, inputText = phrase) }
    translateJob?.cancel()
    viewModelScope.launch {
      _translatorState.update { it.copy(isTranslating = true) }
      val res = repository.translate(phrase, direction)
      _translatorState.update { it.copy(isTranslating = false, result = res) }
      repository.saveToHistory(
        sourceLang = direction.sourceCode,
        targetLang = direction.targetCode,
        sourceText = res.sourceText,
        translatedText = res.translatedText,
        isDictionaryWord = res.mode == TranslationMode.DICTIONARY_EXACT,
      )
    }
  }

  fun openInTranslator(entry: DictionaryEntry) {
    val dir = if (entry.lang == "fr") LanguageDirection.FR_TO_EN else LanguageDirection.EN_TO_FR
    _detailStack.value = emptyList()
    _selectedTab.value = 0
    applyQuickPhrase(entry.word, dir)
  }

  fun restoreHistoryItem(item: HistoryEntity) {
    val dir =
      if (item.sourceLang == "fr") LanguageDirection.FR_TO_EN else LanguageDirection.EN_TO_FR
    _selectedTab.value = 0
    applyQuickPhrase(item.sourceText, dir)
  }

  fun downloadNeuralPack() {
    viewModelScope.launch {
      val ok = repository.downloadNeuralModels()
      if (ok && _translatorState.value.inputText.isNotBlank()) {
        onTranslatorInputChanged(_translatorState.value.inputText)
      }
    }
  }

  fun onDictionaryQueryChanged(query: String) {
    _dictionaryState.update { it.copy(query = query) }
    scheduleDictionaryReload()
  }

  fun onDictionaryLangChanged(filter: DictLangFilter) {
    _dictionaryState.update { it.copy(langFilter = filter) }
    scheduleDictionaryReload()
  }

  fun onDictionaryPosChanged(filter: PosFilter) {
    _dictionaryState.update { it.copy(posFilter = filter) }
    scheduleDictionaryReload()
  }

  fun onDictionaryRichFilterChanged(filter: RichFilter) {
    _dictionaryState.update { it.copy(richFilter = filter) }
    scheduleDictionaryReload()
  }

  private fun scheduleDictionaryReload() {
    searchJob?.cancel()
    searchJob =
      viewModelScope.launch {
        delay(160)
        loadDictionaryPage(reset = true)
      }
  }

  fun loadMoreDictionaryEntries() {
    val state = _dictionaryState.value
    if (state.isLoading || !state.hasMore) return
    viewModelScope.launch { loadDictionaryPage(reset = false) }
  }

  private suspend fun loadDictionaryPage(reset: Boolean) {
    if (reset) currentDictOffset = 0
    _dictionaryState.update { it.copy(isLoading = true) }
    val st = _dictionaryState.value
    val fetched =
      repository.searchDictionary(
        query = st.query,
        lang = st.langFilter.code,
        posFilter = st.posFilter,
        richFilter = st.richFilter,
        limit = pageSize,
        offset = currentDictOffset,
      )
    currentDictOffset += fetched.size
    _dictionaryState.update { current ->
      val combined = if (reset) fetched else current.entries + fetched
      current.copy(
        entries = combined,
        isLoading = false,
        hasMore = fetched.size >= pageSize,
      )
    }
  }

  fun toggleFavorite(entry: DictionaryEntry) {
    viewModelScope.launch {
      val isFav = favoriteKeySet.value.contains(entry.favoriteKey)
      repository.toggleFavorite(entry, isFav)
    }
  }

  fun removeFavorite(key: String) {
    viewModelScope.launch { repository.removeFavorite(key) }
  }

  fun deleteHistoryItem(id: Long) {
    viewModelScope.launch { repository.deleteHistoryItem(id) }
  }

  fun clearHistory() {
    viewModelScope.launch { repository.clearHistory() }
  }

  override fun onCleared() {
    super.onCleared()
    repository.close()
  }

  class Factory(
    private val repository: DictionaryRepository,
    private val prefs: AppPreferences,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return LexiGlassViewModel(repository, prefs) as T
    }
  }
}
