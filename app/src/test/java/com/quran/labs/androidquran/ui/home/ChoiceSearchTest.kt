package com.quran.labs.androidquran.ui.home

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ChoiceSearchTest {
  private val suras = listOf(
    Choice(1, "الفَاتِحَةِ"),
    Choice(8, "الأَنفَالِ"),
    Choice(18, "الكَهۡفِ"),
    Choice(36, "Yā-Sīn")
  )

  private fun find(query: String, byNumber: Boolean = true) = suras.matching(query, byNumber).map { it.id }

  @Test
  fun `an empty search shows everything`() {
    assertThat(find("  ")).containsExactly(1, 8, 18, 36).inOrder()
  }

  @Test
  fun `vowel marks, hamzas and endings can be left out`() {
    assertThat(find("الفاتحه")).containsExactly(1)
    assertThat(find("الانفال")).containsExactly(8)
    assertThat(find("كهف")).containsExactly(18)
  }

  @Test
  fun `accents, dashes and case can be left out`() {
    assertThat(find("yasin")).containsExactly(36)
  }

  @Test
  fun `suras are found by number in either script`() {
    assertThat(find("18")).containsExactly(18)
    assertThat(find("١٨")).containsExactly(18)
    assertThat(find("18", byNumber = false)).isEmpty()
  }
}
