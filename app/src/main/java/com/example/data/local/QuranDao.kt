package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE isFavorite = 1 ORDER BY number ASC")
    fun observeFavoriteSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurahByNumber(surahNumber: Int): SurahEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSurahsIfAbsent(surahs: List<SurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahs(surahs: List<SurahEntity>)

    @Query("UPDATE surahs SET isFavorite = :isFavorite WHERE number = :surahNumber")
    suspend fun updateFavorite(surahNumber: Int, isFavorite: Boolean)

    @Query("SELECT DISTINCT surahNumber FROM ayahs")
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Query("SELECT DISTINCT surahNumber FROM ayahs")
    suspend fun getCachedSurahNumbers(): List<Int>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getAyahsBySurah(surahNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE translationId LIKE '%' || :query || '%' OR latinText LIKE '%' || :query || '%' LIMIT 30")
    suspend fun searchCachedAyahs(query: String): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<AyahEntity>)

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getBookmark(surahNumber: Int, ayahNumber: Int): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("SELECT * FROM reading_stats ORDER BY dateIso DESC LIMIT 60")
    fun observeReadingStats(): Flow<List<ReadingStatEntity>>

    @Query("SELECT * FROM reading_stats WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getStatByDate(dateIso: String): ReadingStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingStat(stat: ReadingStatEntity)
}
