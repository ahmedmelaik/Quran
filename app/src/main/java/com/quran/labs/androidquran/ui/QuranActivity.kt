package com.quran.labs.androidquran.ui

import android.app.SearchManager
import android.content.ComponentName
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AlertDialog.Builder
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ActionMode
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.preference.PreferenceManager
import androidx.viewpager.widget.ViewPager
import com.quran.data.core.QuranInfo
import com.quran.data.dao.RecentPagesDao
import com.quran.data.model.Page
import com.quran.data.model.SuraAyah
import com.quran.labs.androidquran.AboutUsActivity
import com.quran.labs.androidquran.HelpActivity
import com.quran.labs.androidquran.QuranApplication
import com.quran.labs.androidquran.QuranPreferenceActivity
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.SearchActivity
import com.quran.labs.androidquran.ShortcutsActivity
import com.quran.labs.androidquran.adhkar.AdhkarActivity
import com.quran.labs.androidquran.common.audio.model.QariItem
import com.quran.labs.androidquran.common.audio.repository.CurrentQariManager
import com.quran.labs.androidquran.common.ui.core.QuranTheme
import com.quran.labs.androidquran.common.ui.core.look.HomeBar
import com.quran.labs.androidquran.common.ui.core.look.HomeBarItem
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.pageBackground
import com.quran.labs.androidquran.data.Constants
import com.quran.labs.androidquran.data.QuranDisplayData
import com.quran.labs.androidquran.feature.reading.model.LatestPageTracker
import com.quran.labs.androidquran.model.bookmark.LegacyBookmarksMigrator
import com.quran.labs.androidquran.prayer.PlaceFinder
import com.quran.labs.androidquran.prayer.PrayerActivity
import com.quran.labs.androidquran.prayer.PrayerStore
import com.quran.labs.androidquran.prayer.currentMinute
import com.quran.labs.androidquran.prayer.nextPrayer
import com.quran.labs.androidquran.presenter.data.QuranIndexEventLogger
import com.quran.labs.androidquran.presenter.translation.TranslationManagerPresenter
import com.quran.labs.androidquran.service.AudioService
import com.quran.labs.androidquran.ui.fragment.AddTagDialog
import com.quran.labs.androidquran.ui.fragment.AddTagDialog.Companion.newInstance
import com.quran.labs.androidquran.ui.fragment.BookmarksFragment
import com.quran.labs.androidquran.ui.fragment.JumpFragment
import com.quran.labs.androidquran.ui.fragment.JuzListFragment
import com.quran.labs.androidquran.ui.fragment.SuraListFragment
import com.quran.labs.androidquran.ui.helpers.JumpDestination
import com.quran.labs.androidquran.ui.helpers.QuranNavigator
import com.quran.labs.androidquran.ui.helpers.QuranRow
import com.quran.labs.androidquran.ui.home.Choice
import com.quran.labs.androidquran.ui.home.HomeScreen
import com.quran.labs.androidquran.ui.home.IndexPart
import com.quran.labs.androidquran.ui.home.ListenPlayer
import com.quran.labs.androidquran.ui.home.ListenScreen
import com.quran.labs.androidquran.ui.home.ListenState
import com.quran.labs.androidquran.ui.home.ReadingPlace
import com.quran.labs.androidquran.ui.home.SettingsScreen
import com.quran.labs.androidquran.ui.home.SuraCard
import com.quran.labs.androidquran.ui.home.arabicSuraNames
import com.quran.labs.androidquran.util.AudioUtils
import com.quran.labs.androidquran.util.QuranSettings
import com.quran.labs.androidquran.util.QuranUtils
import com.quran.labs.androidquran.util.ThemeUtil
import com.quran.labs.androidquran.view.SlidingTabLayout
import com.quran.mobile.di.ExtraScreenProvider
import com.quran.mobile.feature.downloadmanager.AudioManagerActivity
import com.quran.mobile.feature.notes.NotesFragment
import dev.zacsweers.metro.Inject
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import java.util.concurrent.TimeUnit.MILLISECONDS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.quran.mobile.common.ui.core.R as UiCoreR
import com.quran.mobile.feature.notes.R as NotesR

/**
 * The home screen activity for the app. A bottom bar switches between the home, index, listen and
 * settings sections. The index displays a toolbar and 4 fragments:
 *
 *  * [SuraListFragment]
 *  * [JuzListFragment]
 *  * [BookmarksFragment]
 *  * [NotesFragment]
 *
 * When this activity is created, it may run a background check to see if updated translations
 * are available, and if so, show a dialog asking the user if they want to download them.
 *
 * This activity is called from several places:
 *  * [com.quran.labs.androidquran.QuranDataActivity]
 *  * [ShortcutsActivity]
 */
class QuranActivity : AppCompatActivity(),
    JumpDestination {
  @Inject lateinit var legacyBookmarksMigrator: LegacyBookmarksMigrator
  private var migrationDialog: AlertDialog? = null
  private var migrationToast: Toast? = null
  private var upgradeDialog: AlertDialog? = null
  private var showedTranslationUpgradeDialog = false
  private var isRtl = false
  private var isPaused = false
  private var searchItem: MenuItem? = null
  private var supportActionMode: ActionMode? = null
  private val compositeDisposable = CompositeDisposable()

  private val latestPageFlow: Flow<Int> get() = latestPageTracker.latestPage

  private var backStackListener: FragmentManager.OnBackStackChangedListener? = null
  private lateinit var searchItemCollapserCallback: OnBackPressedCallback
  private lateinit var supportActionModeClearingCallback: OnBackPressedCallback

  @Inject lateinit var quranNavigator: QuranNavigator

  @Inject
  lateinit var settings: QuranSettings
  @Inject
  lateinit var audioUtils: AudioUtils
  @Inject
  lateinit var latestPageTracker: LatestPageTracker
  @Inject
  lateinit var translationManagerPresenter: TranslationManagerPresenter
  @Inject
  lateinit var quranIndexEventLogger: QuranIndexEventLogger
  @Inject
  lateinit var extraScreens: Set<@JvmSuppressWildcards ExtraScreenProvider>

  @Inject
  lateinit var recentPagesDao: RecentPagesDao
  @Inject
  lateinit var currentQariManager: CurrentQariManager
  @Inject
  lateinit var listenPlayer: ListenPlayer
  @Inject
  lateinit var quranInfo: QuranInfo
  @Inject
  lateinit var quranDisplayData: QuranDisplayData

  private val prayerStore by lazy { PrayerStore(this) }

  private var jumpToPageOnResume: Int? = null

  private var section by mutableStateOf(HomeSection.HOME)
  private var listenSura by mutableIntStateOf(Constants.SURA_FIRST)
  private lateinit var backToHomeCallback: OnBackPressedCallback

  public override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    val quranApp = application as QuranApplication
    quranApp.applicationComponent
      .activityComponentFactory()
      .generate(this)
      .quranActivityComponentFactory()
      .generate()
      .inject(this)

    registerBackPressedCallbacks()
    setContentView(R.layout.quran_index)
    isRtl = isRtl()

    val root = findViewById<ViewGroup>(R.id.root)
    ViewCompat.setOnApplyWindowInsetsListener(root) { _, windowInsets ->
      val insets = windowInsets.getInsets(
        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
      )
      root.updateLayoutParams<ViewGroup.MarginLayoutParams> {
        topMargin = insets.top
        leftMargin = insets.left
        rightMargin = insets.right
      }

      // if we return WindowInsetsCompat.CONSUMED, the SnackBar won't
      // be properly positioned on Android 29 and below (will be under
      // the navigation bar).
      windowInsets
    }

    val tb = findViewById<Toolbar>(R.id.toolbar)
    setSupportActionBar(tb)
    val ab = supportActionBar
    ab?.setTitle(R.string.tab_index)

    val pager = findViewById<ViewPager>(R.id.index_pager)
    pager.offscreenPageLimit = 3
    val pagerAdapter = PagerAdapter(supportFragmentManager)
    pager.adapter = pagerAdapter
    val indicator = findViewById<SlidingTabLayout>(R.id.indicator)
    indicator.setViewPager(pager)
    val tab = savedInstanceState?.getInt(SI_SELECTED_TAB, SURA_LIST) ?: SURA_LIST
    jumpToPageOnResume = mirrorIfRtl(tab)

    if (savedInstanceState != null) {
      section = HomeSection.entries[savedInstanceState.getInt(SI_SECTION, HomeSection.HOME.ordinal)]
      listenSura = savedInstanceState.getInt(SI_LISTEN_SURA, Constants.SURA_FIRST)
      showedTranslationUpgradeDialog = savedInstanceState.getBoolean(
          SI_SHOWED_UPGRADE_DIALOG, false
      )
    } else {
      followPlayback(intent)
    }

    val intent = intent
    if (intent != null) {
      val extras = intent.extras
      if (extras != null) {
        if (extras.getBoolean(EXTRA_SHOW_TRANSLATION_UPGRADE, false)) {
          if (!showedTranslationUpgradeDialog && legacyBookmarksMigrator.failure.value == null) {
            showTranslationsUpgradeDialog()
          }
        }
      }
    }
    setUpHomeSections()
    lifecycleScope.launch { listenPlayer.watch() }
    if (savedInstanceState == null) lifecycleScope.launch { followPlace() }
    checkBookmarkMigration()
    updateTranslationsListAsNeeded()
    quranIndexEventLogger.logAnalytics()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    followPlayback(intent)
    show(section)
  }

  /** Shows what is being listened to, after a tap on its notification or a fresh start. */
  private fun followPlayback(intent: Intent?) {
    listenPlayer.request()?.let { listenSura = it.start.sura }
    if (intent?.getBooleanExtra(EXTRA_LISTEN, false) == true) section = HomeSection.LISTEN
  }

  /** Keeps the prayer times right on a journey, once they were set up. */
  private suspend fun followPlace() {
    if (prayerStore.load().place != null) PlaceFinder(applicationContext, prayerStore).update()
  }

  // also covers a restore after process death, which skips QuranDataActivity
  private fun checkBookmarkMigration() {
    lifecycleScope.launch {
      legacyBookmarksMigrator.migrateIfNeeded()
      val action = intent?.action
      if (action != null) {
        // needs the imported reading history
        if (action == ShortcutsActivity.ACTION_JUMP_TO_LATEST) jumpToLastPage()
        return@launch
      }
      lifecycle.withResumed { showBookmarkMigrationDialog() }
    }
  }

  private fun showBookmarkMigrationDialog() {
    val failure = legacyBookmarksMigrator.failure.value ?: return
    if (failure.dismissed || isFinishing) return
    val dismiss = DialogInterface.OnClickListener { _, _ -> legacyBookmarksMigrator.dismiss(failure) }
    val dialog = Builder(this)
      .setTitle(failure.titleRes)
      .setMessage(failure.message(resources))
      .setOnCancelListener { legacyBookmarksMigrator.dismiss(failure) }
    if (failure.damaged) {
      dialog.setPositiveButton(android.R.string.ok, dismiss)
    } else {
      dialog.setNegativeButton(R.string.whats_new_continue, dismiss)
    }
    if (failure.canRetry) {
      dialog.setPositiveButton(R.string.download_retry) { _, _ -> retryBookmarkMigration(failure) }
    }
    migrationDialog = dialog.show()
  }

  internal fun retryBookmarkMigration(failure: LegacyBookmarksMigrator.Failure) {
    migrationToast?.cancel()
    // prompts again if recreation cancels this
    failure.dismissed = false
    lifecycleScope.launch {
      legacyBookmarksMigrator.migrateIfNeeded(failure)
      lifecycle.withResumed {
        // read now, since another screen may have retried meanwhile
        val next = legacyBookmarksMigrator.failure.value
        if (next != null && next.message(resources) != failure.message(resources)) {
          showBookmarkMigrationDialog()
        } else {
          next?.dismissed = true
          // an acknowledged damaged file also ends with nothing to warn about
          val loaded = next == null && !settings.sawDamagedLegacyBookmarksNotice()
          // not a snackbar, which would replace a pending deletion's Undo
          migrationToast = Toast.makeText(
            this@QuranActivity,
            if (loaded) R.string.bookmark_migration_done else R.string.bookmark_migration_still_failing,
            Toast.LENGTH_SHORT
          ).also { it.show() }
        }
      }
    }
  }

  public override fun onResume() {
    super.onResume()
    val isRtl = isRtl()
    if (isRtl != this.isRtl) {
      val i = intent
      finish()
      startActivity(i)
    } else {
      val pageToJumpTo = jumpToPageOnResume
      if (pageToJumpTo != null) {
        findViewById<ViewPager>(R.id.index_pager).currentItem = pageToJumpTo
        jumpToPageOnResume = null
      }

      compositeDisposable.add(
          Completable.timer(500, MILLISECONDS)
              .observeOn(AndroidSchedulers.mainThread())
              .subscribe {
                // audio of the listen screen plays on, only that of the mushaf ends here
                if (listenPlayer.isActive()) return@subscribe
                try {
                  startService(
                    audioUtils.getAudioIntent(this@QuranActivity, AudioService.ACTION_STOP)
                  )
                } catch (_: IllegalStateException) {
                  // do nothing, we might be in the background
                  // onPause should have stopped us from needing this, but it sometimes happens
                }
              }
      )
    }
    isPaused = false
  }

  override fun onPause() {
    compositeDisposable.clear()
    isPaused = true
    super.onPause()
  }

  override fun onDestroy() {
    migrationDialog?.dismiss()
    // only set to handle Android Q memory leaks
    backStackListener?.let {
      supportFragmentManager.removeOnBackStackChangedListener(it)
    }
    super.onDestroy()
  }

  // on back pressed, these are run in reverse order of registration
  private fun registerBackPressedCallbacks() {
    // this block works around a memory leak in Android Q
    // https://issuetracker.google.com/issues/139738913
    if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q && isTaskRoot) {
      val enabled = (supportFragmentManager.primaryNavigationFragment?.childFragmentManager?.backStackEntryCount ?: 0) == 0 &&
          supportFragmentManager.backStackEntryCount == 0
      val callback = object : OnBackPressedCallback(enabled) {
        override fun handleOnBackPressed() {
          finishAfterTransition()
        }
      }
      onBackPressedDispatcher.addCallback(this, callback)

      val listener = FragmentManager.OnBackStackChangedListener {
        callback.isEnabled =
          (supportFragmentManager.primaryNavigationFragment?.childFragmentManager?.backStackEntryCount
            ?: 0) == 0 &&
              supportFragmentManager.backStackEntryCount == 0
      }
      backStackListener = listener
      supportFragmentManager.addOnBackStackChangedListener(listener)
    }

    // registered first, so that search, selections and fragments handle back before it
    backToHomeCallback = object : OnBackPressedCallback(false) {
      override fun handleOnBackPressed() {
        val mode = supportActionMode
        val search = searchItem
        when {
          mode != null -> mode.finish()
          search != null && search.isActionViewExpanded -> search.collapseActionView()
          else -> show(HomeSection.HOME)
        }
      }
    }
    onBackPressedDispatcher.addCallback(this, backToHomeCallback)

    // collapse the search view if it's expanded on back press
    val searchItemExpanded = searchItem?.isActionViewExpanded ?: false
    searchItemCollapserCallback = object : OnBackPressedCallback(searchItemExpanded) {
      override fun handleOnBackPressed() {
        val searchItem = searchItem
        if (searchItem != null && searchItem.isActionViewExpanded) {
          searchItem.collapseActionView()
        }
        // once it's collapsed, disable it
        isEnabled = false
      }
    }

    // clear the action mode if it's active on back press
    val supportActionModeEnabled = supportActionMode != null
    supportActionModeClearingCallback = object : OnBackPressedCallback(supportActionModeEnabled) {
      override fun handleOnBackPressed() {
        supportActionMode?.finish()
      }
    }
  }

  private fun isRtl(): Boolean {
    return QuranUtils.isRtl()
  }

  private fun mirrorIfRtl(index: Int): Int = if (isRtl) TITLES.lastIndex - index else index

  override fun onCreateOptionsMenu(menu: Menu): Boolean {
    super.onCreateOptionsMenu(menu)
    val inflater = menuInflater
    inflater.inflate(R.menu.home_menu, menu)
    searchItem = menu.findItem(R.id.search)
    searchItem?.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
      override fun onMenuItemActionExpand(item: MenuItem): Boolean {
        searchItemCollapserCallback.isEnabled = true
        return true
      }

      override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
        searchItemCollapserCallback.isEnabled = false
        return true
      }
    })
    val searchView = searchItem?.actionView as SearchView
    val searchManager = getSystemService(Context.SEARCH_SERVICE) as SearchManager
    searchView.queryHint = getString(R.string.search_hint)
    searchView.setSearchableInfo(
        searchManager.getSearchableInfo(
            ComponentName(this, SearchActivity::class.java)
        )
    )

    // Add additional injected screens (if any)
    extraScreens
      .sortedBy { it.order }
      .forEach { menu.add(Menu.NONE, it.id, Menu.NONE, it.titleResId) }

    return true
  }

  override fun onOptionsItemSelected(item: MenuItem): Boolean {
    when (val itemId = item.itemId) {
      R.id.settings -> {
        startActivity(Intent(this, QuranPreferenceActivity::class.java))
      }
      R.id.last_page -> {
        jumpToLastPage()
      }
      R.id.help -> {
        startActivity(Intent(this, HelpActivity::class.java))
      }
      R.id.about -> {
        startActivity(Intent(this, AboutUsActivity::class.java))
      }
      R.id.jump -> {
        gotoPageDialog()
      }
      R.id.other_apps -> {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = "market://search?q=pub:quran.com".toUri()
        if (packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) == null) {
          intent.data = "https://play.google.com/store/search?q=pub:quran.com".toUri()
        }
        startActivity(intent)
      }
      else -> {
        val handled = extraScreens.firstOrNull { it.id == itemId }?.onClick(this) ?: false
        return handled || super.onOptionsItemSelected(item)
      }
    }
    return true
  }

  override fun onSupportActionModeFinished(mode: ActionMode) {
    supportActionMode = null
    supportActionModeClearingCallback.isEnabled = false
    super.onSupportActionModeFinished(mode)
  }

  override fun onSupportActionModeStarted(mode: ActionMode) {
    supportActionMode = mode
    supportActionModeClearingCallback.isEnabled = true
    super.onSupportActionModeStarted(mode)

    /**
     * hack to fix the status bar color when action mode starts.
     * unfortunately, despite being edge to edge, switching to contextual action mode causes
     * [androidx.appcompat.app.AppCompatDelegate] and its implementation to set a status guard
     * under the status bar (white in light mode, black in dark mode). this breaks the edge to
     * edge look and feel, so we manually set the status guard's background color.
     */
    val abRoot = findViewById<ViewGroup>(androidx.appcompat.R.id.action_bar_root)
    // has to be .post otherwise the background is set to the default color overriding this
    abRoot.post {
      val statusGuard = abRoot.getChildAt(abRoot.childCount - 1)
      statusGuard?.let {
        // not using `is` here because i literally want a View, not a subclass of View.
        // checking top to be 0 is just a second just in case check.
        if (statusGuard::class == View::class && statusGuard.top == 0) {
          statusGuard.setBackgroundColor(ContextCompat.getColor(this, R.color.toolbar))
        }
      }
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    outState.putBoolean(
        SI_SHOWED_UPGRADE_DIALOG,
        showedTranslationUpgradeDialog
    )
    // the tab rather than its position, since rtl flips the order
    val position = jumpToPageOnResume ?: findViewById<ViewPager>(R.id.index_pager).currentItem
    outState.putInt(SI_SELECTED_TAB, mirrorIfRtl(position))
    outState.putInt(SI_SECTION, section.ordinal)
    outState.putInt(SI_LISTEN_SURA, listenSura)
    super.onSaveInstanceState(outState)
  }

  private fun setUpHomeSections() {
    findViewById<ComposeView>(R.id.home_sections).setContent {
      QuranTheme { HomeSections() }
    }
    findViewById<ComposeView>(R.id.home_bar).setContent {
      QuranTheme {
        val items = HomeSection.entries.map { HomeBarItem(it.icon, stringResource(it.title)) { show(it) } }
        Box(
          contentAlignment = Alignment.BottomCenter,
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(start = 20.dp, end = 20.dp, bottom = 10.dp)
        ) {
          HomeBar(items, section.ordinal, stringResource(R.string.home_open_mushaf), ::jumpToLastPage)
        }
      }
    }
    show(section)
  }

  private fun show(section: HomeSection) {
    if (section != HomeSection.INDEX) {
      searchItem?.collapseActionView()
      supportActionMode?.finish()
    }
    this.section = section
    findViewById<View>(R.id.root).isInvisible = section != HomeSection.INDEX
    findViewById<View>(R.id.home_sections).isVisible = section != HomeSection.INDEX
    backToHomeCallback.isEnabled = section != HomeSection.HOME
  }

  internal fun openIndex(part: IndexPart, search: Boolean = false) {
    show(HomeSection.INDEX)
    val tab = when (part) {
      IndexPart.SURAS -> SURA_LIST
      IndexPart.JUZS -> JUZ2_LIST
      IndexPart.BOOKMARKS -> BOOKMARKS_LIST
      IndexPart.NOTES -> NOTES_LIST
    }
    findViewById<ViewPager>(R.id.index_pager).setCurrentItem(mirrorIfRtl(tab), false)
    if (search) searchItem?.expandActionView()
  }

  @Composable
  private fun HomeSections() {
    val space = dimensionResource(UiCoreR.dimen.home_bar_space)
    val insets = WindowInsets.safeDrawing.exclude(WindowInsets.ime)
    val padding = insets
      .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
      .add(WindowInsets(bottom = space))
      .asPaddingValues()
    val arabicNames = remember { arabicSuraNames(this) }
    // the screens scroll below the status bar rather than under it
    Box(
      Modifier
        .fillMaxSize()
        .pageBackground(LocalLook.current)
        .windowInsetsPadding(insets.only(WindowInsetsSides.Top))
    ) {
      when (section) {
        HomeSection.HOME -> Home(arabicNames, padding)
        HomeSection.LISTEN -> Listen(arabicNames, padding)
        HomeSection.SETTINGS -> SettingsSection(padding)
        HomeSection.INDEX -> Unit
      }
    }
  }

  @Composable
  private fun Home(arabicNames: List<String>, padding: PaddingValues) {
    val prayerSettings by remember { prayerStore.settings }.collectAsStateWithLifecycle(remember { prayerStore.load() })
    val latestPage by remember { latestPageFlow }.collectAsStateWithLifecycle(Constants.NO_PAGE)
    val recentPages by remember { recentPagesDao.recentPagesFlow() }.collectAsStateWithLifecycle(emptyList())
    val place = latestPage.takeIf { quranInfo.isValidPage(it) }?.let { page ->
      ReadingPlace(
        page = page,
        pageCount = quranInfo.numberOfPages,
        juz = quranInfo.getJuzFromPage(page),
        sura = quranDisplayData.safelyGetSuraOnPage(page)
      )
    }
    val cards = remember(latestPage, recentPages) {
      val readPages = (listOf(latestPage) + recentPages.map { it.page }).filter { quranInfo.isValidPage(it) }
      val read = readPages.map { quranDisplayData.safelyGetSuraOnPage(it) to it }
      val suggested = SUGGESTED_SURAS.map { it to quranInfo.getPageNumberForSura(it) }
      (read + suggested).distinctBy { it.first }.take(3).map { (sura, page) ->
        SuraCard(sura, arabicNames[sura - 1], quranInfo.getJuzFromPage(page), page)
      }
    }
    HomeScreen(
      place = place,
      cards = cards,
      prayer = nextPrayer(prayerSettings, currentMinute()),
      onPrayers = ::openPrayers,
      onSearch = { openIndex(IndexPart.SURAS, search = true) },
      onToggleTheme = { setNight(!isNight()) },
      onOpenPage = ::jumpTo,
      onContinue = ::jumpToLastPage,
      onOpenIndex = { openIndex(it) },
      onOpenTexts = { startActivity(AdhkarActivity.intent(this, it)) },
      contentPadding = padding
    )
  }

  @Composable
  private fun Listen(arabicNames: List<String>, padding: PaddingValues) {
    val qaris by produceState(emptyList<QariItem>()) {
      value = withContext(Dispatchers.IO) { audioUtils.getQariList(this@QuranActivity) }
    }
    val currentQari by remember { currentQariManager.flow() }.collectAsStateWithLifecycle(null)
    val playback by remember { listenPlayer.state }.collectAsStateWithLifecycle(ListenState.Stopped)
    val suras = remember {
      (Constants.SURA_FIRST..Constants.SURA_LAST).map {
        Choice(it, quranDisplayData.getSuraName(this, it, wantPrefix = false), quranDisplayData.getSuraListMetaString(this, it))
      }
    }
    val sura = listenSura
    val qari = qaris.firstOrNull { it.id == currentQari?.id }
    val current = playback.takeIf { it.isFor(sura, qari?.id) } ?: ListenState.Stopped
    ListenScreen(
      sura = sura,
      arabicName = arabicNames[sura - 1],
      title = quranDisplayData.getSuraName(this, sura, wantPrefix = true),
      detail = quranDisplayData.getSuraListMetaString(this, sura),
      ayahCount = quranInfo.getNumberOfAyahs(sura),
      state = current,
      suras = suras,
      qaris = qaris.map { Choice(it.id, it.name) },
      currentQariId = qari?.id,
      onSura = { chosen ->
        // a new choice replaces what is playing, and otherwise waits for the play button
        if (playback.isBusy && qari != null) listenPlayer.play(chosen, qari)
        listenSura = chosen
      },
      onPlay = { if (qari != null) listenPlayer.toggle(sura, qari) },
      onQari = { id ->
        currentQariManager.setCurrentQari(id)
        val chosen = qaris.firstOrNull { it.id == id }
        if (playback.isBusy && chosen != null) listenPlayer.play(sura, chosen)
      },
      onDownloads = ::openDownloads,
      contentPadding = padding
    )
  }

  @Composable
  private fun SettingsSection(padding: PaddingValues) {
    val currentQari by remember { currentQariManager.flow() }.collectAsStateWithLifecycle(null)
    SettingsScreen(
      qariName = currentQari?.let { stringResource(it.nameResource) }.orEmpty(),
      onNight = ::setNight,
      onPrayers = ::openPrayers,
      onTranslations = ::launchTranslationActivity,
      onAllSettings = { startActivity(Intent(this, QuranPreferenceActivity::class.java)) },
      onQari = { show(HomeSection.LISTEN) },
      onDownloads = ::openDownloads,
      onHelp = { startActivity(Intent(this, HelpActivity::class.java)) },
      onAbout = { startActivity(Intent(this, AboutUsActivity::class.java)) },
      contentPadding = padding
    )
  }

  private fun openPrayers() {
    startActivity(Intent(this, PrayerActivity::class.java))
  }

  private fun openDownloads() {
    startActivity(Intent(this, AudioManagerActivity::class.java))
  }

  private fun isNight(): Boolean =
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

  /** Changing the theme recreates this activity. */
  private fun setNight(night: Boolean) {
    if (night == isNight()) return
    val theme = if (night) Constants.THEME_DARK else Constants.THEME_LIGHT
    PreferenceManager.getDefaultSharedPreferences(this).edit { putString(Constants.PREF_APP_THEME, theme) }
    ThemeUtil.setTheme(theme)
  }

  private fun jumpToLastPage() {
    lifecycleScope.launch {
      val recentPage = latestPageFlow.first()
      jumpTo(
        if (recentPage == Constants.NO_PAGE) 1 else recentPage
      )
    }
  }

  private fun updateTranslationsListAsNeeded() {
    if (!updatedTranslations) {
      translationManagerPresenter.checkForUpdates()
      updatedTranslations = true
    }
  }

  private fun showTranslationsUpgradeDialog() {
    showedTranslationUpgradeDialog = true

    val builder = Builder(this)
    builder.setMessage(R.string.translation_updates_available)
    builder.setCancelable(false)
    builder.setPositiveButton(R.string.translation_dialog_yes) { dialog: DialogInterface, _: Int ->
      dialog.dismiss()
      upgradeDialog = null
      launchTranslationActivity()
    }

    builder.setNegativeButton(R.string.translation_dialog_later) { dialog: DialogInterface, _: Int ->
      dialog.dismiss()
      upgradeDialog = null
      // pretend we don't have updated translations.  we'll
      // check again after 10 days.
      settings.setHaveUpdatedTranslations(false)
    }

    val dialog = builder.create()
    dialog.show()
    upgradeDialog = dialog
  }

  private fun launchTranslationActivity() {
    val i = Intent(this, TranslationManagerActivity::class.java)
    startActivity(i)
  }

  override fun jumpTo(page: Int) {
    quranNavigator.jumpTo(Page(page), showTranslation = settings.wasShowingTranslation)
  }

  override fun jumpToAndHighlight(page: Int, sura: Int, ayah: Int) {
    quranNavigator.jumpTo(SuraAyah(sura, ayah), showTranslation = settings.wasShowingTranslation)
  }

  fun jumpTo(row: QuranRow) {
    val location = if (row.rowType == QuranRow.AYAH_READING_BOOKMARK) {
      SuraAyah(row.sura, row.ayah)
    } else {
      Page(row.page)
    }
    quranNavigator.jumpTo(location, row.readingBookmarkType, settings.wasShowingTranslation)
  }

  private fun gotoPageDialog() {
    if (!isPaused) {
      val fm = supportFragmentManager
      val jumpDialog = JumpFragment()
      jumpDialog.show(fm, JumpFragment.TAG)
    }
  }

  fun addTag() {
    if (!isPaused) {
      val fm = supportFragmentManager
      val addTagDialog = AddTagDialog()
      addTagDialog.show(fm, AddTagDialog.TAG)
    }
  }

  fun editTag(id: String, name: String?) {
    if (!isPaused) {
      val fm = supportFragmentManager
      val addTagDialog = newInstance(id, name!!)
      addTagDialog.show(fm, AddTagDialog.TAG)
    }
  }

  private enum class HomeSection(@param:StringRes val title: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, LookIcons.Home),
    INDEX(R.string.tab_index, LookIcons.Index),
    LISTEN(R.string.tab_listen, LookIcons.Listen),
    SETTINGS(R.string.tab_settings, LookIcons.Tune)
  }

  private inner class PagerAdapter(fm: FragmentManager) :
      FragmentPagerAdapter(fm) {

    override fun getCount() = TITLES.size

    override fun getItem(position: Int): Fragment {
      return when (mirrorIfRtl(position)) {
        SURA_LIST -> SuraListFragment.newInstance()
        JUZ2_LIST -> JuzListFragment.newInstance()
        BOOKMARKS_LIST -> BookmarksFragment.newInstance()
        else -> NotesFragment()
      }
    }

    override fun getItemId(position: Int): Long = mirrorIfRtl(position).toLong()

    override fun getPageTitle(position: Int): CharSequence = getString(TITLES[mirrorIfRtl(position)])
  }

  companion object {
    private val TITLES = intArrayOf(
        R.string.index_suras,
        R.string.index_juzs,
        R.string.menu_bookmarks,
        NotesR.string.notes_title
    )
    const val EXTRA_SHOW_TRANSLATION_UPGRADE = "transUp"
    private const val EXTRA_LISTEN = "listen"
    private const val SI_SHOWED_UPGRADE_DIALOG = "si_showed_dialog"
    private const val SI_SELECTED_TAB = "si_selected_tab"
    private const val SI_SECTION = "si_section"
    private const val SI_LISTEN_SURA = "si_listen_sura"
    private const val SURA_LIST = 0
    private const val JUZ2_LIST = 1
    private const val BOOKMARKS_LIST = 2
    private const val NOTES_LIST = 3
    private val SUGGESTED_SURAS = listOf(18, 36, 67) // Al-Kahf, Ya-Sin, Al-Mulk
    private var updatedTranslations = false

    /** Opens the listen section, in the open home screen if there is one. */
    fun listenIntent(context: Context): Intent =
      Intent(context, QuranActivity::class.java)
        .putExtra(EXTRA_LISTEN, true)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
  }
}
