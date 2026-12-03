package com.example.data.translator

import com.example.data.local.LexiconSqliteHelper
import com.example.data.model.DictionaryEntry
import com.example.data.model.LanguageDirection
import com.example.data.model.NeuralModelStatus
import com.example.data.model.TranslationMode
import com.example.data.model.TranslationResult
import com.example.data.model.WordGloss
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine

class TranslatorEngine(private val lexicon: LexiconSqliteHelper) {

  private val _modelStatus = MutableStateFlow(NeuralModelStatus.CHECKING)
  val modelStatus: StateFlow<NeuralModelStatus> = _modelStatus.asStateFlow()

  private var frToEnTranslator: Translator? = null
  private var enToFrTranslator: Translator? = null

  private val frenchContractions =
    mapOf(
      "l'" to "the",
      "d'" to "of",
      "j'" to "I",
      "m'" to "me",
      "t'" to "you",
      "s'" to "oneself",
      "n'" to "not",
      "c'" to "it",
      "qu'" to "that",
      "jusqu'" to "until",
      "lorsqu'" to "when",
      "puisqu'" to "since",
    )

  suspend fun refreshModelStatus() {
    _modelStatus.value = NeuralModelStatus.CHECKING
    try {
      val manager = RemoteModelManager.getInstance()
      val frReady =
        manager
          .isModelDownloaded(TranslateRemoteModel.Builder(TranslateLanguage.FRENCH).build())
          .await()
      val enReady =
        manager
          .isModelDownloaded(TranslateRemoteModel.Builder(TranslateLanguage.ENGLISH).build())
          .await()
      _modelStatus.value =
        if (frReady && enReady) NeuralModelStatus.READY else NeuralModelStatus.NOT_DOWNLOADED
    } catch (_: Throwable) {
      _modelStatus.value = NeuralModelStatus.UNAVAILABLE
    }
  }

  suspend fun downloadNeuralModels(): Boolean {
    _modelStatus.value = NeuralModelStatus.DOWNLOADING
    return try {
      val conditions = DownloadConditions.Builder().build()
      getOrCreateTranslator(LanguageDirection.FR_TO_EN).downloadModelIfNeeded(conditions).await()
      getOrCreateTranslator(LanguageDirection.EN_TO_FR).downloadModelIfNeeded(conditions).await()
      _modelStatus.value = NeuralModelStatus.READY
      true
    } catch (_: Throwable) {
      _modelStatus.value = NeuralModelStatus.NOT_DOWNLOADED
      false
    }
  }

  private fun getOrCreateTranslator(direction: LanguageDirection): Translator {
    return when (direction) {
      LanguageDirection.FR_TO_EN ->
        frToEnTranslator
          ?: Translation.getClient(
              TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.FRENCH)
                .setTargetLanguage(TranslateLanguage.ENGLISH)
                .build()
            )
            .also { frToEnTranslator = it }
      LanguageDirection.EN_TO_FR ->
        enToFrTranslator
          ?: Translation.getClient(
              TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.FRENCH)
                .build()
            )
            .also { enToFrTranslator = it }
    }
  }

  suspend fun translate(text: String, direction: LanguageDirection): TranslationResult {
    val clean = text.trim()
    if (clean.isEmpty()) {
      return TranslationResult(
        sourceText = "",
        translatedText = "",
        direction = direction,
        mode = TranslationMode.DICTIONARY_EXACT,
      )
    }

    // 1. Always check exact/stemmed lexicon match first
    val exactMatches = lexicon.lookupExactOrStemmed(clean, direction.sourceCode)
    val tokenCount = clean.split(Regex("\\s+")).filter { it.isNotBlank() }.size

    if (exactMatches.isNotEmpty() && tokenCount <= 3) {
      val primary = exactMatches.first().translationList.take(3).joinToString(" · ")
      return TranslationResult(
        sourceText = clean,
        translatedText = primary,
        direction = direction,
        mode = TranslationMode.DICTIONARY_EXACT,
        exactEntries = exactMatches,
        wordBreakdown = listOf(WordGloss(clean, exactMatches.first().translationList.firstOrNull() ?: primary, exactMatches.first())),
      )
    }

    // 2. Build word-by-word glosses from our 33,000+ entry lexicon
    val breakdown = buildWordBreakdown(clean, direction)

    // 3. If neural model is ready, use ML Kit On-Device Translation for natural sentences
    if (_modelStatus.value == NeuralModelStatus.READY) {
      try {
        val neuralOut = getOrCreateTranslator(direction).translate(clean).await()
        if (neuralOut.isNotBlank()) {
          return TranslationResult(
            sourceText = clean,
            translatedText = neuralOut,
            direction = direction,
            mode = TranslationMode.NEURAL_OFFLINE,
            exactEntries = exactMatches,
            wordBreakdown = breakdown,
          )
        }
      } catch (_: Throwable) {
        // Fall through cleanly to lexicon phrase engine
      }
    }

    // 4. Smart offline lexicon phrase translator fallback (0ms, zero network)
    val lexiconOut = translateViaLexicon(clean, direction, breakdown)
    return TranslationResult(
      sourceText = clean,
      translatedText = lexiconOut,
      direction = direction,
      mode = TranslationMode.LEXICON_PHRASE,
      exactEntries = exactMatches,
      wordBreakdown = breakdown,
    )
  }

  private suspend fun buildWordBreakdown(
    text: String,
    direction: LanguageDirection,
  ): List<WordGloss> {
    val rawTokens = text.split(Regex("\\s+")).filter { it.isNotBlank() }.take(32)
    val glosses = mutableListOf<WordGloss>()

    for (raw in rawTokens) {
      val stripped = raw.trim(',', '.', '!', '?', ';', ':', '"', '«', '»', '(', ')')
      if (stripped.isEmpty()) continue
      val lower = stripped.lowercase()

      if (direction == LanguageDirection.FR_TO_EN) {
        val contractionPrefix = frenchContractions.keys.firstOrNull { lower.startsWith(it) && lower.length > it.length }
        if (contractionPrefix != null) {
          val remainder = stripped.substring(contractionPrefix.length)
          val remEntries = lexicon.lookupExactOrStemmed(remainder, direction.sourceCode)
          val prefixTrans = frenchContractions[contractionPrefix] ?: ""
          val remTrans = remEntries.firstOrNull()?.translationList?.firstOrNull() ?: remainder
          glosses.add(
            WordGloss(
              original = stripped,
              translated = "$prefixTrans $remTrans".trim(),
              entry = remEntries.firstOrNull(),
            )
          )
          continue
        }
      }

      val entries = lexicon.lookupExactOrStemmed(stripped, direction.sourceCode)
      val bestTrans = entries.firstOrNull()?.translationList?.firstOrNull() ?: stripped
      glosses.add(
        WordGloss(
          original = stripped,
          translated = bestTrans,
          entry = entries.firstOrNull(),
        )
      )
    }
    return glosses
  }

  private suspend fun translateViaLexicon(
    text: String,
    direction: LanguageDirection,
    breakdown: List<WordGloss>,
  ): String {
    // Check greedy 3-gram / 2-gram phrase chunks on clean words
    val tokens = text.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return ""

    val out = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
      var matchedSpan = 0
      var spanTranslation: String? = null

      for (span in 3 downTo 2) {
        if (i + span <= tokens.size) {
          val chunk =
            tokens.subList(i, i + span).joinToString(" ") {
              it.trim(',', '.', '!', '?', ';', ':', '"', '«', '»', '(', ')')
            }
          val entries = lexicon.lookupExactOrStemmed(chunk, direction.sourceCode)
          if (entries.isNotEmpty()) {
            matchedSpan = span
            spanTranslation = entries.first().translationList.firstOrNull()
            break
          }
        }
      }

      if (matchedSpan > 0 && spanTranslation != null) {
        val lastToken = tokens[i + matchedSpan - 1]
        val trailingPunct = lastToken.takeLastWhile { !it.isLetterOrDigit() }
        out.add(spanTranslation + trailingPunct)
        i += matchedSpan
      } else {
        val raw = tokens[i]
        val leadingPunct = raw.takeWhile { !it.isLetterOrDigit() }
        val trailingPunct = raw.takeLastWhile { !it.isLetterOrDigit() }
        val core = raw.drop(leadingPunct.length).dropLast(trailingPunct.length)
        val matched =
          breakdown.firstOrNull { it.original.equals(core, ignoreCase = true) }?.translated ?: core
        val cased =
          if (core.firstOrNull()?.isUpperCase() == true && matched.isNotEmpty()) {
            matched.replaceFirstChar { it.uppercase() }
          } else {
            matched
          }
        out.add(leadingPunct + cased + trailingPunct)
        i += 1
      }
    }

    val joined = out.joinToString(" ")
    return if (text.firstOrNull()?.isUpperCase() == true && joined.isNotEmpty()) {
      joined.replaceFirstChar { it.uppercase() }
    } else {
      joined
    }
  }

  fun close() {
    frToEnTranslator?.close()
    enToFrTranslator?.close()
  }

  private suspend fun <T> Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
      addOnSuccessListener { result -> cont.resume(result) }
      addOnFailureListener { exc -> cont.resumeWithException(exc) }
    }
}
