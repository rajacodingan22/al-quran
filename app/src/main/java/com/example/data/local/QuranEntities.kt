package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val latinName: String,
    val totalAyahs: Int,
    val revelationPlace: String,
    val meaning: String,
    val description: String = "",
    val juz: Int = 1,
    val audioFullUrl: String = "",
    val isFavorite: Boolean = false
)

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surahNumber", "ayahNumber"]
)
data class AyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val latinText: String,
    val translationId: String,
    val tafsirText: String = "",
    val audioUrl: String = ""
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val arabicText: String,
    val translationId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_stats")
data class ReadingStatEntity(
    @PrimaryKey val dateIso: String,
    val ayahsRead: Int,
    val minutesSpent: Int
)
