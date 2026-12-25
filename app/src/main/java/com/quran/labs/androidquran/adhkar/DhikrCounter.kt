package com.quran.labs.androidquran.adhkar

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** How often each dhikr of a chapter was said today. */
internal class DhikrCounter(private val targets: List<Int>, said: List<Int>, private val onChange: (List<Int>) -> Unit) {
  private val said = mutableStateListOf<Int>().apply {
    addAll(targets.mapIndexed { index, target -> (said.getOrNull(index) ?: 0).coerceIn(0, target) })
  }

  val isDone get() = firstOpen == targets.size

  /** The first dhikr that is not complete, or the number of adhkar when all are. */
  val firstOpen get() = targets.indices.firstOrNull { !isDone(it) } ?: targets.size

  fun said(index: Int) = said[index]

  fun remaining(index: Int) = targets[index] - said[index]

  fun isDone(index: Int) = remaining(index) == 0

  /** Counts one. Returns whether this completed the dhikr. */
  fun tap(index: Int): Boolean {
    if (isDone(index)) return false
    said[index]++
    onChange(said.toList())
    return isDone(index)
  }

  fun restart(index: Int) {
    said[index] = 0
    onChange(said.toList())
  }

  fun restartAll() {
    said.indices.forEach { said[it] = 0 }
    onChange(said.toList())
  }
}

private fun currentDay(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** Keeps the counts of a chapter until the end of the day. */
internal class DhikrStore(context: Context, private val today: () -> String = ::currentDay) {
  private val preferences = context.getSharedPreferences("adhkar", Context.MODE_PRIVATE)

  fun counter(chapter: DhikrChapter): DhikrCounter {
    val saved = parse(preferences.getString(chapter.id.toString(), null), today())
    return DhikrCounter(chapter.items.map { it.count }, saved) { said ->
      preferences.edit { putString(chapter.id.toString(), format(said, today())) }
    }
  }

  companion object {
    fun format(said: List<Int>, day: String) = "$day ${said.joinToString(",")}"

    /** Empty when [value] is from another day. */
    fun parse(value: String?, day: String): List<Int> {
      val (savedDay, said) = value?.split(' ')?.takeIf { it.size == 2 } ?: return emptyList()
      if (savedDay != day) return emptyList()
      return said.split(',').map { it.toIntOrNull() ?: 0 }
    }
  }
}
