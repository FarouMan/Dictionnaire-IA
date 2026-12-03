package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LexiconSqliteHelper
import com.example.data.model.LanguageDirection
import com.example.data.model.PosFilter
import com.example.data.translator.TranslatorEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches LexiGlass`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LexiGlass", appName)
  }

  @Test
  fun `bundled lexicon contains over 30000 entries and supports FR EN lookup`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val lexicon = LexiconSqliteHelper(context)

    val stats = lexicon.getStats()
    assertTrue("Expected > 30000 entries, got ${stats.totalEntries}", stats.totalEntries > 30_000)
    assertTrue(stats.frenchEntries > 15_000)
    assertTrue(stats.englishEntries > 15_000)

    val frMatches = lexicon.lookupExactOrStemmed("lumiere", "fr")
    assertTrue(frMatches.isNotEmpty())
    assertTrue(frMatches.first().translations.contains("light", ignoreCase = true))

    val stemmedMatches = lexicon.lookupExactOrStemmed("ordinateurs", "fr")
    assertTrue(stemmedMatches.isNotEmpty())
    assertTrue(stemmedMatches.first().translations.contains("computer", ignoreCase = true))

    val enSearch = lexicon.searchDictionary("beautiful", "en", PosFilter.ADJ)
    assertTrue(enSearch.isNotEmpty())
    assertTrue(enSearch.first().translations.contains("beau", ignoreCase = true))

    assertNotNull(lexicon.getWordOfDay())
  }

  @Test
  fun `offline translator engine translates single words and phrases`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val lexicon = LexiconSqliteHelper(context)
    val translator = TranslatorEngine(lexicon)

    val single = translator.translate("bonjour", LanguageDirection.FR_TO_EN)
    assertTrue(single.exactEntries.isNotEmpty())
    assertTrue(single.translatedText.contains("hello", ignoreCase = true) ||
      single.translatedText.contains("good morning", ignoreCase = true))

    val phrase = translator.translate("bonjour merci", LanguageDirection.FR_TO_EN)
    assertTrue(phrase.translatedText.isNotBlank())
    assertEquals(2, phrase.wordBreakdown.size)
  }
}
