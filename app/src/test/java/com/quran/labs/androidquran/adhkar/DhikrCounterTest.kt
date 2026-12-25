package com.quran.labs.androidquran.adhkar

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DhikrCounterTest {
  private var saved = emptyList<Int>()

  private fun counter(vararg targets: Int, said: List<Int> = emptyList()) =
    DhikrCounter(targets.toList(), said) { saved = it }

  @Test
  fun `counts down to complete and no further`() {
    val counter = counter(3, 1)
    assertThat(counter.tap(0)).isFalse()
    assertThat(counter.tap(0)).isFalse()
    assertThat(counter.remaining(0)).isEqualTo(1)
    assertThat(counter.tap(0)).isTrue()
    assertThat(counter.tap(0)).isFalse()
    assertThat(saved).containsExactly(3, 0).inOrder()
    assertThat(counter.firstOpen).isEqualTo(1)
    assertThat(counter.isDone).isFalse()
    assertThat(counter.tap(1)).isTrue()
    assertThat(counter.isDone).isTrue()
  }

  @Test
  fun `starts one or all again`() {
    val counter = counter(3, 1, said = listOf(3, 1))
    counter.restart(0)
    assertThat(saved).containsExactly(0, 1).inOrder()
    counter.restartAll()
    assertThat(saved).containsExactly(0, 0).inOrder()
  }

  @Test
  fun `keeps counts within a chapter that changed`() {
    val counter = counter(3, 1, 7, said = listOf(5, 1))
    assertThat(counter.said(0)).isEqualTo(3)
    assertThat(counter.said(2)).isEqualTo(0)
  }

  @Test
  fun `forgets the counts of another day`() {
    val value = DhikrStore.format(listOf(3, 0, 41), "2026-12-25")
    assertThat(DhikrStore.parse(value, "2026-12-25")).containsExactly(3, 0, 41).inOrder()
    assertThat(DhikrStore.parse(value, "2026-12-26")).isEmpty()
    assertThat(DhikrStore.parse(null, "2026-12-26")).isEmpty()
  }
}
