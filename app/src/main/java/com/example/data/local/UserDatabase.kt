package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DictionaryEntry
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteWordEntity(
  @PrimaryKey val favoriteKey: String,
  val entryId: Long,
  val lang: String,
  val word: String,
  val pos: String,
  val phonetic: String,
  val translations: String,
  val examples: String,
  val synonyms: String = "",
  val antonyms: String = "",
  val addedAt: Long = System.currentTimeMillis(),
) {
  fun toDictionaryEntry(): DictionaryEntry =
    DictionaryEntry(
      id = entryId,
      lang = lang,
      word = word,
      pos = pos,
      phonetic = phonetic,
      translations = translations,
      examples = examples,
      synonyms = synonyms,
      antonyms = antonyms,
    )
}

@Entity(tableName = "history")
data class HistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sourceLang: String,
  val targetLang: String,
  val sourceText: String,
  val translatedText: String,
  val isDictionaryWord: Boolean,
  val timestamp: Long = System.currentTimeMillis(),
)

@Dao
interface UserDao {
  @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
  fun observeFavorites(): Flow<List<FavoriteWordEntity>>

  @Query("SELECT favoriteKey FROM favorites")
  fun observeFavoriteKeys(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFavorite(item: FavoriteWordEntity)

  @Query("DELETE FROM favorites WHERE favoriteKey = :key")
  suspend fun deleteFavoriteByKey(key: String)

  @Query("SELECT * FROM history ORDER BY timestamp DESC LIMIT 100")
  fun observeHistory(): Flow<List<HistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHistory(item: HistoryEntity)

  @Query("DELETE FROM history WHERE sourceText = :sourceText AND sourceLang = :sourceLang")
  suspend fun deleteDuplicateHistory(sourceText: String, sourceLang: String)

  @Query("DELETE FROM history WHERE id = :id")
  suspend fun deleteHistoryById(id: Long)

  @Query("DELETE FROM history")
  suspend fun clearHistory()
}

@Database(
  entities = [FavoriteWordEntity::class, HistoryEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class UserDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao

  companion object {
    @Volatile private var INSTANCE: UserDatabase? = null

    fun getInstance(context: Context): UserDatabase =
      INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                UserDatabase::class.java,
                "lexiglass_user.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { INSTANCE = it }
        }
  }
}
