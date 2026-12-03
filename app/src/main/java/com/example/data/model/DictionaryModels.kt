package com.example.data.model

enum class LanguageDirection(
  val sourceCode: String,
  val targetCode: String,
  val sourceLabel: String,
  val targetLabel: String,
  val sourceShort: String,
  val targetShort: String,
) {
  FR_TO_EN(
    sourceCode = "fr",
    targetCode = "en",
    sourceLabel = "Français",
    targetLabel = "English",
    sourceShort = "FR",
    targetShort = "EN",
  ),
  EN_TO_FR(
    sourceCode = "en",
    targetCode = "fr",
    sourceLabel = "English",
    targetLabel = "Français",
    sourceShort = "EN",
    targetShort = "FR",
  );

  fun swapped(): LanguageDirection = if (this == FR_TO_EN) EN_TO_FR else FR_TO_EN
}

enum class PosFilter(val label: String) {
  ALL("Tout"),
  NOUN("Noms"),
  VERB("Verbes"),
  ADJ("Adj."),
  ADV("Adv."),
  OTHER("Autres"),
}

enum class RichFilter(val label: String) {
  ALL("Tous"),
  HAS_SYNONYMS("Synonymes"),
  HAS_ANTONYMS("Antonymes"),
}

enum class DictLangFilter(val label: String, val code: String?) {
  ALL("FR + EN", null),
  FR("Français", "fr"),
  EN("English", "en"),
}

data class DictionaryEntry(
  val id: Long,
  val lang: String,
  val word: String,
  val pos: String,
  val phonetic: String,
  val translations: String,
  val examples: String,
  val synonyms: String = "",
  val antonyms: String = "",
) {
  val translationList: List<String>
    get() = translations.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }

  val exampleList: List<String>
    get() = examples.split("\n").map { it.trim() }.filter { it.isNotEmpty() }

  val synonymList: List<String>
    get() = synonyms.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }

  val antonymList: List<String>
    get() = antonyms.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }

  val favoriteKey: String
    get() = "$lang:${word.lowercase()}"
}

data class DictionaryStats(
  val totalEntries: Int = 33045,
  val frenchEntries: Int = 16237,
  val englishEntries: Int = 16808,
  val synonymEntries: Int = 26956,
  val antonymEntries: Int = 4880,
)

enum class TranslationMode {
  DICTIONARY_EXACT,
  NEURAL_OFFLINE,
  LEXICON_PHRASE,
}

data class WordGloss(
  val original: String,
  val translated: String,
  val entry: DictionaryEntry?,
)

data class TranslationResult(
  val sourceText: String,
  val translatedText: String,
  val direction: LanguageDirection,
  val mode: TranslationMode,
  val exactEntries: List<DictionaryEntry> = emptyList(),
  val wordBreakdown: List<WordGloss> = emptyList(),
)

enum class NeuralModelStatus {
  CHECKING,
  NOT_DOWNLOADED,
  DOWNLOADING,
  READY,
  UNAVAILABLE,
}
