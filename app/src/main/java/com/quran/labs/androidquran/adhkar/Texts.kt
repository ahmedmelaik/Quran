package com.quran.labs.androidquran.adhkar

import android.content.Context
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.buffer
import okio.source

/** The files under assets/texts are written by .github/fetch_texts.py and are never edited by hand. */
@JsonClass(generateAdapter = true)
internal data class Dhikr(val text: String, val count: Int)

@JsonClass(generateAdapter = true)
internal data class DhikrChapter(val id: Int, val title: String, val items: List<Dhikr>)

@JsonClass(generateAdapter = true)
internal data class DhikrBook(val chapters: List<DhikrChapter>)

@JsonClass(generateAdapter = true)
internal data class Hadith(
  val id: Int,
  val title: String = "",
  val text: String,
  val attribution: String = "",
  val grade: String = "",
  val explanation: String = ""
)

@JsonClass(generateAdapter = true)
internal data class HadithList(val items: List<Hadith>)

@JsonClass(generateAdapter = true)
internal data class HadithCategory(val id: Int, val title: String, val count: Int)

/** @param version of the encyclopedia, which its terms ask to show */
@JsonClass(generateAdapter = true)
internal data class HadithIndex(val version: String, val categories: List<HadithCategory>)

/** Reads the texts that come with the app. */
internal class Texts(private val context: Context) {
  private val moshi = Moshi.Builder().build()

  suspend fun adhkar(): List<DhikrChapter> = read("adhkar.json", moshi.adapter(DhikrBook::class.java)).chapters

  suspend fun nawawi(): List<Hadith> = read("nawawi.json", moshi.adapter(HadithList::class.java)).items

  suspend fun categories(): List<HadithCategory> =
    read("hadith/index.json", moshi.adapter(HadithIndex::class.java)).categories

  suspend fun hadiths(category: Int): List<Hadith> =
    read("hadith/$category.json", moshi.adapter(HadithList::class.java)).items

  private suspend fun <T : Any> read(name: String, adapter: JsonAdapter<T>): T = withContext(Dispatchers.IO) {
    context.assets.open("texts/$name").source().buffer().use { checkNotNull(adapter.fromJson(it)) }
  }

  companion object {
    /** The two halves of chapter 27 of Hisn al-Muslim. */
    const val MORNING = 271
    const val EVENING = 272
  }
}
