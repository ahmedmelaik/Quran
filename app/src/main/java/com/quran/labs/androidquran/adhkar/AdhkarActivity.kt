package com.quran.labs.androidquran.adhkar

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import com.quran.labs.androidquran.common.ui.core.QuranTheme

/** The parts of the adhkar and hadiths that the home screen opens. */
internal enum class TextPart { MORNING, EVENING, ADHKAR, NAWAWI, HADITHS }

/** @param id the chapter, category or position in a list, where [kind] needs one */
internal data class TextPlace(val kind: Kind, val id: Int = 0, val category: Int = 0) {
  enum class Kind { ADHKAR, COUNTER, NAWAWI, NAWAWI_HADITH, CATEGORIES, HADITHS, HADITH }
}

/** Adhkar with a counter, the forty hadiths of an-Nawawi, and hadiths by subject. */
class AdhkarActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    val texts = Texts(applicationContext)
    val store = DhikrStore(applicationContext)
    val start = when (TextPart.entries[intent.getIntExtra(EXTRA_PART, TextPart.ADHKAR.ordinal)]) {
      TextPart.MORNING -> TextPlace(TextPlace.Kind.COUNTER, Texts.MORNING)
      TextPart.EVENING -> TextPlace(TextPlace.Kind.COUNTER, Texts.EVENING)
      TextPart.ADHKAR -> TextPlace(TextPlace.Kind.ADHKAR)
      TextPart.NAWAWI -> TextPlace(TextPlace.Kind.NAWAWI)
      TextPart.HADITHS -> TextPlace(TextPlace.Kind.CATEGORIES)
    }
    setContentView(ComposeView(this).apply {
      setContent {
        QuranTheme {
          var path by rememberSaveable(stateSaver = pathSaver) { mutableStateOf(listOf(start)) }
          val onOpen: (TextPlace) -> Unit = { path = path + it }
          val onBack: () -> Unit = { if (path.size > 1) path = path.dropLast(1) else finish() }
          BackHandler(enabled = path.size > 1, onBack = onBack)
          val place = path.last()
          // keeps the scroll position of the lists on the way back
          rememberSaveableStateHolder().SaveableStateProvider(path.size.toString() + place) {
            when (place.kind) {
              TextPlace.Kind.ADHKAR -> AdhkarScreen(texts, onOpen, onBack)
              TextPlace.Kind.COUNTER -> CounterScreen(texts, store, place.id, onBack)
              TextPlace.Kind.NAWAWI -> NawawiScreen(texts, onOpen, onBack)
              TextPlace.Kind.NAWAWI_HADITH -> NawawiHadithScreen(texts, place.id, onBack)
              TextPlace.Kind.CATEGORIES -> CategoriesScreen(texts, onOpen, onBack)
              TextPlace.Kind.HADITHS -> HadithsScreen(texts, place.id, onOpen, onBack)
              TextPlace.Kind.HADITH -> HadithScreen(texts, place.category, place.id, onBack)
            }
          }
        }
      }
    })
  }

  internal companion object {
    private const val EXTRA_PART = "part"

    private val pathSaver = listSaver<List<TextPlace>, Int>(
      save = { path -> path.flatMap { listOf(it.kind.ordinal, it.id, it.category) } },
      restore = { saved ->
        saved.chunked(3).map { (kind, id, category) -> TextPlace(TextPlace.Kind.entries[kind], id, category) }
      }
    )

    fun intent(context: Context, part: TextPart): Intent =
      Intent(context, AdhkarActivity::class.java).putExtra(EXTRA_PART, part.ordinal)
  }
}
