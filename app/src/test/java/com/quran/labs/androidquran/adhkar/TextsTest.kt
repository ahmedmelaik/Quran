package com.quran.labs.androidquran.adhkar

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.squareup.moshi.Moshi
import org.junit.Test
import java.io.File

/** The files that .github/fetch_texts.py wrote, as the app reads them. */
class TextsTest {
  private val moshi = Moshi.Builder().build()

  private inline fun <reified T : Any> read(name: String): T =
    checkNotNull(moshi.adapter(T::class.java).fromJson(File("src/main/assets/texts/$name").readText()))

  @Test
  fun `every dhikr has a text and a count`() {
    val chapters = read<DhikrBook>("adhkar.json").chapters
    assertThat(chapters.map { it.id }).containsNoDuplicates()
    assertThat(chapters.take(2).map { it.id }).containsExactly(Texts.MORNING, Texts.EVENING).inOrder()
    for (chapter in chapters) {
      assertWithMessage(chapter.title).that(chapter.items).isNotEmpty()
      for (dhikr in chapter.items) {
        assertWithMessage(chapter.title).that(dhikr.text).isNotEmpty()
        assertWithMessage(dhikr.text).that(dhikr.count).isAtLeast(1)
      }
    }
  }

  @Test
  fun `the forty of an-Nawawi are 42`() {
    val hadiths = read<HadithList>("nawawi.json").items
    assertThat(hadiths.map { it.id }).isEqualTo((1..42).toList())
    assertThat(hadiths.map { it.text }).containsNoDuplicates()
  }

  @Test
  fun `every subject has the hadiths that its row counts`() {
    val categories = read<HadithIndex>("hadith/index.json").categories
    assertThat(categories).isNotEmpty()
    for (category in categories) {
      val hadiths = read<HadithList>("hadith/${category.id}.json").items
      assertWithMessage(category.title).that(hadiths).hasSize(category.count)
      // the keys of the list
      assertWithMessage(category.title).that(hadiths.map { it.id }).containsNoDuplicates()
      for (hadith in hadiths) {
        assertThat(hadith.title).isNotEmpty()
        assertThat(hadith.text).isNotEmpty()
      }
    }
  }

  @Test
  fun `the source line names the version of the encyclopedia`() {
    val version = read<HadithIndex>("hadith/index.json").version
    for (values in listOf("values", "values-ar")) {
      val line = File("src/main/res/$values/adhkar.xml").readLines().single { "adhkar_source_encyclopedia" in it }
      assertThat(line).contains(version)
    }
  }
}
