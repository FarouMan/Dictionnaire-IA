package com.example.data.local

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.data.model.DictionaryEntry
import com.example.data.model.DictionaryStats
import com.example.data.model.PosFilter
import com.example.data.model.RichFilter
import java.io.File
import java.io.FileOutputStream
import java.text.Normalizer
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LexiconSqliteHelper(private val context: Context) {

  private val mutex = Mutex()
  @Volatile private var db: SQLiteDatabase? = null
  @Volatile private var cachedStats: DictionaryStats? = null

  companion object {
    private const val ASSET_DB_NAME = "lexiglass_dict.db"
    private const val LOCAL_DB_NAME = "lexiglass_dict_v2.db"
    private const val MIN_VALID_DB_BYTES = 2_000_000L
    private val COMBINING_DIACRITICS = "\\p{InCombiningDiacriticalMarks}+".toRegex()
  }

  private suspend fun ensureDb(): SQLiteDatabase {
    db?.let { if (it.isOpen) return it }
    return mutex.withLock {
      db?.let { if (it.isOpen) return it }
      withContext(Dispatchers.IO) {
        val targetFile = context.getDatabasePath(LOCAL_DB_NAME)
        targetFile.parentFile?.mkdirs()
        if (!targetFile.exists() || targetFile.length() < MIN_VALID_DB_BYTES) {
          val tempFile = File(targetFile.parentFile, "$LOCAL_DB_NAME.tmp")
          context.assets.open(ASSET_DB_NAME).use { input ->
            FileOutputStream(tempFile).use { output -> input.copyTo(output, bufferSize = 32 * 1024) }
          }
          if (targetFile.exists()) targetFile.delete()
          tempFile.renameTo(targetFile)
        }
        val opened =
          SQLiteDatabase.openDatabase(
            targetFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY,
          )
        db = opened
        opened
      }
    }
  }

  fun normalize(input: String): String {
    val lowered = input.trim().lowercase()
    val decomposed = Normalizer.normalize(lowered, Normalizer.Form.NFD)
    return COMBINING_DIACRITICS.replace(decomposed, "")
  }

  suspend fun getStats(): DictionaryStats =
    withContext(Dispatchers.IO) {
      cachedStats?.let { return@withContext it }
      val database = ensureDb()
      var total = 0
      var fr = 0
      var en = 0
      var syn = 0
      var ant = 0
      database
        .rawQuery(
          "SELECT lang, COUNT(*), SUM(CASE WHEN synonyms != '' THEN 1 ELSE 0 END), SUM(CASE WHEN antonyms != '' THEN 1 ELSE 0 END) FROM entries GROUP BY lang",
          null,
        )
        .use { c ->
          while (c.moveToNext()) {
            val lang = c.getString(0)
            val count = c.getInt(1)
            syn += c.getInt(2)
            ant += c.getInt(3)
            total += count
            if (lang == "fr") fr = count else if (lang == "en") en = count
          }
        }
      DictionaryStats(
          totalEntries = total,
          frenchEntries = fr,
          englishEntries = en,
          synonymEntries = syn,
          antonymEntries = ant,
        )
        .also { cachedStats = it }
    }

  suspend fun lookupExactOrStemmed(word: String, lang: String): List<DictionaryEntry> =
    withContext(Dispatchers.IO) {
      val clean = word.trim()
      if (clean.isEmpty()) return@withContext emptyList()
      val database = ensureDb()
      val norm = normalize(clean)

      val exact = queryExact(database, norm, lang)
      if (exact.isNotEmpty()) return@withContext exact

      for (stem in generateStemCandidates(norm, lang)) {
        val matched = queryExact(database, stem, lang)
        if (matched.isNotEmpty()) return@withContext matched
      }

      emptyList()
    }

  private fun queryExact(
    database: SQLiteDatabase,
    wordNorm: String,
    lang: String,
  ): List<DictionaryEntry> {
    val results = mutableListOf<DictionaryEntry>()
    val sql =
      """
      SELECT id, lang, word, pos, phonetic, translations, examples, synonyms, antonyms
      FROM entries
      WHERE lang = ? AND word_norm = ?
      ORDER BY CASE WHEN phonetic != '' THEN 0 ELSE 1 END, length(word) ASC
      LIMIT 8
      """
        .trimIndent()
    database.rawQuery(sql, arrayOf(lang, wordNorm)).use { cursor ->
      while (cursor.moveToNext()) {
        results.add(cursor.toEntry())
      }
    }
    return results
  }

  suspend fun searchDictionary(
    query: String,
    lang: String?,
    posFilter: PosFilter,
    richFilter: RichFilter = RichFilter.ALL,
    limit: Int = 80,
    offset: Int = 0,
  ): List<DictionaryEntry> =
    withContext(Dispatchers.IO) {
      val database = ensureDb()
      val cleanNorm = normalize(query)
      val posCondition = posSqlCondition(posFilter)
      val richCondition = richSqlCondition(richFilter)
      val args = mutableListOf<String>()
      val results = mutableListOf<DictionaryEntry>()

      if (cleanNorm.isEmpty()) {
        val whereParts = mutableListOf<String>()
        if (lang != null) {
          whereParts.add("lang = ?")
          args.add(lang)
        }
        if (posCondition != null) whereParts.add(posCondition)
        if (richCondition != null) whereParts.add(richCondition)
        val whereClause =
          if (whereParts.isEmpty()) "" else "WHERE " + whereParts.joinToString(" AND ")
        val sql =
          """
          SELECT id, lang, word, pos, phonetic, translations, examples, synonyms, antonyms
          FROM entries
          $whereClause
          ORDER BY
            CASE
              WHEN examples != '' AND antonyms != '' THEN 0
              WHEN antonyms != '' THEN 1
              WHEN phonetic != '' AND synonyms != '' THEN 2
              WHEN synonyms != '' THEN 3
              ELSE 4
            END,
            word_norm ASC
          LIMIT ? OFFSET ?
          """
            .trimIndent()
        args.add(limit.toString())
        args.add(offset.toString())
        database.rawQuery(sql, args.toTypedArray()).use { c ->
          while (c.moveToNext()) results.add(c.toEntry())
        }
        return@withContext results
      }

      val escapedPrefix = escapeLike(cleanNorm) + "%"
      val escapedContains = "%" + escapeLike(cleanNorm) + "%"

      val whereParts = mutableListOf<String>()
      if (lang != null) {
        whereParts.add("lang = ?")
        args.add(lang)
      }
      if (posCondition != null) whereParts.add(posCondition)
      if (richCondition != null) whereParts.add(richCondition)
      whereParts.add("(word_norm LIKE ? ESCAPE '\\' OR trans_norm LIKE ? ESCAPE '\\')")
      args.add(escapedPrefix)
      args.add(escapedContains)

      val orderArgs = arrayOf(cleanNorm, escapedPrefix, escapedPrefix)
      val sql =
        """
        SELECT id, lang, word, pos, phonetic, translations, examples, synonyms, antonyms
        FROM entries
        WHERE ${whereParts.joinToString(" AND ")}
        ORDER BY
          CASE
            WHEN word_norm = ? THEN 0
            WHEN word_norm LIKE ? ESCAPE '\' THEN 1
            WHEN trans_norm LIKE ? ESCAPE '\' THEN 2
            ELSE 3
          END,
          length(word_norm) ASC,
          word_norm ASC
        LIMIT ? OFFSET ?
        """
          .trimIndent()

      val allArgs = (args + orderArgs + listOf(limit.toString(), offset.toString())).toTypedArray()
      database.rawQuery(sql, allArgs).use { c ->
        while (c.moveToNext()) results.add(c.toEntry())
      }

      if (results.size < 12 && cleanNorm.length >= 3) {
        val seenIds = results.mapTo(HashSet()) { it.id }
        val broadArgs = mutableListOf<String>()
        val broadWhere = mutableListOf<String>()
        if (lang != null) {
          broadWhere.add("lang = ?")
          broadArgs.add(lang)
        }
        if (posCondition != null) broadWhere.add(posCondition)
        if (richCondition != null) broadWhere.add(richCondition)
        broadWhere.add("(word_norm LIKE ? ESCAPE '\\' OR synonyms LIKE ? ESCAPE '\\')")
        broadArgs.add(escapedContains)
        broadArgs.add(escapedContains)
        broadArgs.add((limit - results.size).coerceAtLeast(1).toString())

        val broadSql =
          """
          SELECT id, lang, word, pos, phonetic, translations, examples, synonyms, antonyms
          FROM entries
          WHERE ${broadWhere.joinToString(" AND ")}
          ORDER BY length(word_norm) ASC, word_norm ASC
          LIMIT ?
          """
            .trimIndent()
        database.rawQuery(broadSql, broadArgs.toTypedArray()).use { c ->
          while (c.moveToNext()) {
            val entry = c.toEntry()
            if (seenIds.add(entry.id)) results.add(entry)
          }
        }
      }

      results
    }

  suspend fun getWordOfDay(): DictionaryEntry? =
    withContext(Dispatchers.IO) {
      val database = ensureDb()
      val cal = Calendar.getInstance()
      val daySeed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
      val countSql =
        "SELECT COUNT(*) FROM entries WHERE phonetic != '' AND pos != '' AND synonyms != ''"
      var poolCount = 0
      database.rawQuery(countSql, null).use { c ->
        if (c.moveToFirst()) poolCount = c.getInt(0)
      }
      if (poolCount == 0) return@withContext null
      val offset = daySeed % poolCount
      val sql =
        """
        SELECT id, lang, word, pos, phonetic, translations, examples, synonyms, antonyms
        FROM entries
        WHERE phonetic != '' AND pos != '' AND synonyms != ''
        LIMIT 1 OFFSET ?
        """
          .trimIndent()
      database.rawQuery(sql, arrayOf(offset.toString())).use { c ->
        if (c.moveToFirst()) c.toEntry() else null
      }
    }

  private fun posSqlCondition(filter: PosFilter): String? =
    when (filter) {
      PosFilter.ALL -> null
      PosFilter.NOUN -> "(pos LIKE 'n.%' OR pos = 'n.')"
      PosFilter.VERB -> "(pos LIKE 'v.%' OR pos = 'v.')"
      PosFilter.ADJ -> "pos LIKE 'adj%'"
      PosFilter.ADV -> "pos LIKE 'adv%'"
      PosFilter.OTHER ->
        "(pos != '' AND pos NOT LIKE 'n.%' AND pos NOT LIKE 'v.%' AND pos NOT LIKE 'adj%' AND pos NOT LIKE 'adv%')"
    }

  private fun richSqlCondition(filter: RichFilter): String? =
    when (filter) {
      RichFilter.ALL -> null
      RichFilter.HAS_SYNONYMS -> "synonyms != ''"
      RichFilter.HAS_ANTONYMS -> "antonyms != ''"
    }

  private fun escapeLike(s: String): String =
    s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")

  private fun generateStemCandidates(norm: String, lang: String): List<String> {
    if (norm.length < 3) return emptyList()
    val candidates = LinkedHashSet<String>()
    if (lang == "fr") {
      if (norm.endsWith("aux") && norm.length > 4) candidates.add(norm.dropLast(3) + "al")
      if (norm.endsWith("eaux") && norm.length > 5) candidates.add(norm.dropLast(1))
      if (norm.endsWith("s") || norm.endsWith("x")) candidates.add(norm.dropLast(1))
      if (norm.endsWith("es") && norm.length > 3) {
        candidates.add(norm.dropLast(2))
        candidates.add(norm.dropLast(1))
      }
      if (norm.endsWith("e") && norm.length > 3) candidates.add(norm.dropLast(1))
      val verbSuffixes =
        listOf("ons", "ez", "ent", "ais", "ait", "aient", "erai", "eras", "era", "ant")
      for (suf in verbSuffixes) {
        if (norm.endsWith(suf) && norm.length > suf.length + 2) {
          val root = norm.dropLast(suf.length)
          candidates.add(root + "er")
          candidates.add(root + "ir")
          candidates.add(root + "re")
          candidates.add(root)
        }
      }
    } else {
      if (norm.endsWith("ies") && norm.length > 4) candidates.add(norm.dropLast(3) + "y")
      if (norm.endsWith("ied") && norm.length > 4) candidates.add(norm.dropLast(3) + "y")
      if (norm.endsWith("es") && norm.length > 3) {
        candidates.add(norm.dropLast(2))
        candidates.add(norm.dropLast(1))
      }
      if (norm.endsWith("s") && norm.length > 3) candidates.add(norm.dropLast(1))
      if (norm.endsWith("ed") && norm.length > 4) {
        candidates.add(norm.dropLast(2))
        candidates.add(norm.dropLast(1))
      }
      if (norm.endsWith("ing") && norm.length > 5) {
        val base = norm.dropLast(3)
        candidates.add(base)
        candidates.add(base + "e")
        if (base.length >= 2 && base.last() == base[base.length - 2]) {
          candidates.add(base.dropLast(1))
        }
      }
      if (norm.endsWith("ly") && norm.length > 4) candidates.add(norm.dropLast(2))
    }
    return candidates.toList()
  }

  private fun Cursor.toEntry(): DictionaryEntry =
    DictionaryEntry(
      id = getLong(0),
      lang = getString(1),
      word = getString(2),
      pos = getString(3),
      phonetic = getString(4),
      translations = getString(5),
      examples = getString(6),
      synonyms = getString(7),
      antonyms = getString(8),
    )
}
