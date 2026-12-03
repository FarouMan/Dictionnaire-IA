package com.example.data.repository

import com.example.data.local.FavoriteWordEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.LexiconSqliteHelper
import com.example.data.local.UserDao
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryStats
import com.example.data.model.LanguageDirection
import com.example.data.model.NeuralModelStatus
import com.example.data.model.PosFilter
import com.example.data.model.RichFilter
import com.example.data.model.TranslationResult
import com.example.data.translator.TranslatorEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class DictionaryRepository(
  private val lexicon: LexiconSqliteHelper,
  private val translator: TranslatorEngine,
  private val userDao: UserDao,
) {
  val neuralModelStatus: StateFlow<NeuralModelStatus> = translator.modelStatus

  val favorites: Flow<List<FavoriteWordEntity>> = userDao.observeFavorites()
  val favoriteKeys: Flow<List<String>> = userDao.observeFavoriteKeys()
  val history: Flow<List<HistoryEntity>> = userDao.observeHistory()

  suspend fun getStats(): DictionaryStats = lexicon.getStats()

  suspend fun getWordOfDay(): DictionaryEntry? = lexicon.getWordOfDay()

  suspend fun lookupExactOrStemmed(word: String, lang: String): List<DictionaryEntry> =
    lexicon.lookupExactOrStemmed(word, lang)

  suspend fun searchDictionary(
    query: String,
    lang: String?,
    posFilter: PosFilter,
    richFilter: RichFilter = RichFilter.ALL,
    limit: Int = 80,
    offset: Int = 0,
  ): List<DictionaryEntry> =
    lexicon.searchDictionary(query, lang, posFilter, richFilter, limit, offset)

  suspend fun translate(text: String, direction: LanguageDirection): TranslationResult =
    translator.translate(text, direction)

  suspend fun refreshNeuralStatus() = translator.refreshModelStatus()

  suspend fun downloadNeuralModels(): Boolean = translator.downloadNeuralModels()

  suspend fun toggleFavorite(entry: DictionaryEntry, isCurrentlyFavorite: Boolean) {
    if (isCurrentlyFavorite) {
      userDao.deleteFavoriteByKey(entry.favoriteKey)
    } else {
      userDao.upsertFavorite(
        FavoriteWordEntity(
          favoriteKey = entry.favoriteKey,
          entryId = entry.id,
          lang = entry.lang,
          word = entry.word,
          pos = entry.pos,
          phonetic = entry.phonetic,
          translations = entry.translations,
          examples = entry.examples,
          synonyms = entry.synonyms,
          antonyms = entry.antonyms,
        )
      )
    }
  }

  suspend fun removeFavorite(key: String) = userDao.deleteFavoriteByKey(key)

  suspend fun saveToHistory(
    sourceLang: String,
    targetLang: String,
    sourceText: String,
    translatedText: String,
    isDictionaryWord: Boolean,
  ) {
    val cleanSource = sourceText.trim()
    if (cleanSource.isEmpty() || translatedText.isBlank()) return
    userDao.deleteDuplicateHistory(cleanSource, sourceLang)
    userDao.insertHistory(
      HistoryEntity(
        sourceLang = sourceLang,
        targetLang = targetLang,
        sourceText = cleanSource,
        translatedText = translatedText,
        isDictionaryWord = isDictionaryWord,
      )
    )
  }

  suspend fun deleteHistoryItem(id: Long) = userDao.deleteHistoryById(id)

  suspend fun clearHistory() = userDao.clearHistory()

  fun close() = translator.close()
}
