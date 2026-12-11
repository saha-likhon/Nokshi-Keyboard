package com.yeamin.jolpai

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.EditText
import android.widget.Toast
import android.view.ViewGroup
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.AnticipateInterpolator
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeamin.jolpai.core.settings.AppThemeMode
import com.yeamin.jolpai.ui.JolpaiImeService
import com.yeamin.jolpai.core.theme.ThemeRepository
import com.yeamin.jolpai.theme.KeyboardTheme
import com.yeamin.jolpai.theme.BuiltInThemes
import androidx.compose.runtime.remember
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.yeamin.jolpai.ui.R as UiR
import androidx.compose.ui.Alignment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    /** Screen requested by the keyboard (e.g. "Manage" in the clipboard panel). */
    private val requestedScreen = mutableStateOf<Destination?>(null)

    /**
     * Android 13+ notification permission, for the update notification. Asked once (see
     * onCreate); refused or not, the in-app update card still appears, so nothing here
     * depends on the answer.
     */
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    @OptIn(ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // The settings app is Light by default (Dark is a choice in settings), so the system
        // bars pick light icons in dark mode and dark icons in light mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        AppLanguage.load(this)
        // First launch of a version with update notifications: ask once for the
        // notification permission (Android 13+). Never asked again after this, granted
        // or refused — the in-app update card works either way.
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            val prefs = getSharedPreferences(AppUpdater.UPDATE_PREFS, Context.MODE_PRIVATE)
            if (!prefs.getBoolean("notif_perm_asked", false)) {
                prefs.edit().putBoolean("notif_perm_asked", true).apply()
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (savedInstanceState == null) playLaunchAnimation()
        if (savedInstanceState == null) handleScreenExtra(intent)
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            // The app's own light/dark mode: Light by default, Dark on choice, or the phone's.
            // (The keyboard theme is separate — black by default, picked in the থিম tab.)
            val appDark = when (settings.appThemeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> systemDark
            }
            NokshiTheme(appDark) {
                // v1.0.4 opening interface: shown once per fresh app launch (a rotation keeps
                // the same value, so it never replays for turning the phone). Only here, in
                // the app — the keyboard service never shows it.
                var showIntro by rememberSaveable { mutableStateOf(savedInstanceState == null) }
                val setup by viewModel.setup.collectAsStateWithLifecycle()
                val personalWords by viewModel.personalWords.collectAsStateWithLifecycle()
                val learnedCount by viewModel.learnedWordCount.collectAsStateWithLifecycle()
                val clips by viewModel.clips.collectAsStateWithLifecycle()
                val folders by viewModel.clipFolders.collectAsStateWithLifecycle()
                val snippets by viewModel.snippets.collectAsStateWithLifecycle()
                val stickers by viewModel.stickers.collectAsStateWithLifecycle()
                val voiceAvailability by viewModel.voiceAvailability.collectAsStateWithLifecycle()
                val customThemes by viewModel.customThemes.collectAsStateWithLifecycle()
                var editingTheme by remember { mutableStateOf<KeyboardTheme?>(null) }

                // A simple back stack of screen names (saveable across rotation).
                var stack by rememberSaveable { mutableStateOf(listOf(Destination.HOME.name)) }
                val screen = Destination.valueOf(stack.last())
                // The bottom tab the home is on (হোম / থিম / স্নিপেট / সেটিংস, settings last).
                // Tabs only switch the stack's root; opening a screen pushes on top of its tab.
                var tab by rememberSaveable { mutableStateOf("HOME") }
                val showNav = stack.size == 1 && screen in setOf(Destination.HOME, Destination.THEMES, Destination.SNIPPETS, Destination.ALL_SETTINGS)
                val onTab: (String) -> Unit = { next ->
                    if (next != tab) {
                        tab = next
                        stack = listOf(tabRootName(next))
                    }
                }
                // Which way pages move: forward when opening, backward when going back.
                var popping by remember { mutableStateOf(false) }
                val open: (Destination) -> Unit = {
                    popping = false
                    stack = stack + it.name
                }
                // Each page on the stack keeps its saved UI state (scroll position, collapsed top
                // bar), so going back returns to exactly where you were; a page you leave by going
                // back forgets it, so opening it again starts at the top.
                val pageStates = rememberSaveableStateHolder()
                val back: () -> Unit = {
                    if (stack.size > 1) {
                        popping = true
                        val left = stack.last()
                        stack = stack.dropLast(1)
                        if (left !in stack) pageStates.removeState(left)
                    }
                }
                requestedScreen.value?.let {
                    stack = listOf(Destination.HOME.name, it.name)
                    requestedScreen.value = null
                }
                // Predictive back (Android 13+): the page shrinks and slides with the finger, and
                // springs back if the gesture is cancelled.
                var backProgress by remember { mutableFloatStateOf(0f) }
                var backFromLeft by remember { mutableStateOf(true) }
                PredictiveBackHandler(enabled = stack.size > 1) { events ->
                    try {
                        events.collect { e ->
                            backProgress = e.progress
                            backFromLeft = e.swipeEdge == BackEventCompat.EDGE_LEFT
                        }
                        back()
                    } finally {
                        backProgress = 0f
                    }
                }
                val peek by animateFloatAsState(backProgress, spring(stiffness = Spring.StiffnessMediumLow), label = "peek")
                // Resolving the theme walks the built-ins and the user's themes: remember it, so
                // every recomposition (a keystroke's state change, a scroll) doesn't redo the walk.
                val theme = remember(settings.themeId, customThemes, appDark) {
                    ThemeRepository.resolve(settings.themeId, customThemes, appDark)
                }
                val homeThemes = remember(appDark, customThemes) {
                    listOf(BuiltInThemes.forSystem(appDark)) + BuiltInThemes.all.filter { it.id != BuiltInThemes.MATERIAL_YOU_LIGHT.id && it.id != BuiltInThemes.MATERIAL_YOU_DARK.id } + customThemes
                }
                val showWelcome by viewModel.showWelcome.collectAsStateWithLifecycle()

                // First run, once, after setup: offer the how-to-use tutorial on top of home.
                // Guarded per session so it never re-opens while the app is running; the
                // tutorial screen itself saves "আর দেখাবেন না" when it closes.
                val showTutorial by viewModel.showTutorial.collectAsStateWithLifecycle()
                var tutorialOffered by rememberSaveable { mutableStateOf(false) }
                if (showTutorial == true && !tutorialOffered && showWelcome == false && stack.last() == Destination.HOME.name) {
                    tutorialOffered = true
                    viewModel.setTutorialDone(true)
                    stack = stack + Destination.TUTORIAL.name
                }

                // First run: the welcome flow, then the settings home fades in. Nothing is drawn
                // until the flag has loaded (the launch screen is still up then).
                AnimatedContent(
                    targetState = showWelcome,
                    transitionSpec = { fadeIn(tween(360)) togetherWith fadeOut(tween(240)) },
                    label = "welcome",
                ) { welcome ->
                if (welcome == true) {
                    WelcomeFlow(
                        settings = settings,
                        theme = theme,
                        setup = setup,
                        onApply = viewModel::applyWelcome,
                        // Opened again from Quick setup, it returns there (the page stack is kept).
                        onFinish = viewModel::finishWelcome,
                        onOpenKeyboardSettings = { startFirst(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS), Intent(Settings.ACTION_SETTINGS)) },
                        onPickKeyboard = ::pickKeyboard,
                    )
                } else if (welcome == false) {

                // The floating keyboard button and its "try the keyboard" panel sit over every page.
                var trying by rememberSaveable { mutableStateOf(false) }
                // Outer Box over a Column: the pages fill the space above the bottom nav, and
                // the button floats over the pages (it needs a BoxScope — AnimatedVisibility
                // resolves to the ColumnScope extension inside a Column and won't compile there).
                Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = screen,
                    // Black behind the pages: a page that fades while covered reads as dimmed.
                    modifier = Modifier.background(Color.Black).graphicsLayer {
                        val scale = 1f - 0.08f * peek
                        scaleX = scale
                        scaleY = scale
                        translationX = (if (backFromLeft) 1f else -1f) * peek * 24.dp.toPx()
                        shape = RoundedCornerShape((28 * peek).dp)
                        clip = peek > 0f
                    },
                    transitionSpec = {
                        // A page push: the new page glides in over the old one from the right edge,
                        // while the old one drifts a quarter to the left and dims. Back is the exact
                        // reverse, with the leaving page on top sliding off to the right.
                        // The motion starts a few frames late on purpose: the first frame composes and
                        // measures the whole new page (20–55 ms on a Pixel 7 Pro), and starting the
                        // clock during that frame made the page jump halfway in at once.
                        val slide = tween<IntOffset>(PAGE_MS, PAGE_DELAY_MS, PageEasing)
                        if (!popping) {
                            (slideInHorizontally(slide) { w -> w } togetherWith
                                (slideOutHorizontally(slide) { w -> -w / 4 } +
                                    fadeOut(tween(PAGE_MS, PAGE_DELAY_MS, LinearOutSlowInEasing), targetAlpha = 0.35f)))
                                .apply { targetContentZIndex = 1f }
                        } else {
                            ((slideInHorizontally(slide) { w -> -w / 4 } +
                                fadeIn(tween(PAGE_MS, PAGE_DELAY_MS, FastOutLinearInEasing), initialAlpha = 0.35f)) togetherWith
                                slideOutHorizontally(slide) { w -> w })
                                .apply { targetContentZIndex = -1f }
                        }.using(SizeTransform(clip = false))
                    },
                    label = "screen",
                ) { s ->
                    pageStates.SaveableStateProvider(s.name) {
                    when (s) {
                        Destination.HOME -> HomeScreen(
                            setup = setup,
                            settings = settings,
                            themeName = theme.name,
                            learnedWordCount = learnedCount,
                            onOpenKeyboardSettings = { startFirst(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS), Intent(Settings.ACTION_SETTINGS)) },
                            onPickKeyboard = ::pickKeyboard,
                            onOpen = open,
                            themes = homeThemes,
                            activeThemeId = theme.id,
                            onSelectTheme = viewModel::selectTheme,
                        )
                        Destination.ALL_SETTINGS -> AllSettingsScreen(
                            settings = settings,
                            learnedWordCount = learnedCount,
                            onAppThemeMode = viewModel::setAppThemeMode,
                            onOpen = open,
                        )
                        Destination.SEARCH -> SettingsSearchScreen(onOpen = open, onBack = back)
                        Destination.LANGUAGES -> LanguagesScreen(viewModel, settings, back)
                        Destination.TYPING -> TypingScreen(viewModel, settings, back)
                        Destination.GESTURES -> GestureScreen(viewModel, settings, back)
                        Destination.LEARN_GESTURES -> LearnGesturesScreen({ open(Destination.GESTURES) }, back)
                        Destination.SUGGESTIONS -> SuggestionsScreen(viewModel, settings, personalWords.size, { open(Destination.DICTIONARY) }, back)
                        Destination.DICTIONARY -> DictionaryScreen(
                            words = personalWords,
                            onAdd = viewModel::addPersonalWord,
                            onRemove = viewModel::removePersonalWord,
                            onBack = back,
                        )
                        Destination.CLIPBOARD_SETTINGS -> ClipboardSettingsScreen(
                            viewModel, settings,
                            onOpenClipboard = { open(Destination.CLIPBOARD) },
                            onOpenSnippets = { open(Destination.SNIPPETS) },
                            onBack = back,
                        )
                        Destination.CLIPBOARD -> ClipboardScreen(
                            clips = clips,
                            folders = folders,
                            historyEnabled = settings.clipboardHistory,
                            onCopy = viewModel::copyClip,
                            onPin = viewModel::setClipPinned,
                            onFolder = viewModel::setClipFolder,
                            onDelete = viewModel::deleteClip,
                            onClearUnpinned = viewModel::clearUnpinnedClips,
                            onBack = back,
                        )
                        Destination.SNIPPETS -> SnippetsScreen(
                            snippets = snippets,
                            onSave = viewModel::saveSnippet,
                            onDelete = viewModel::deleteSnippet,
                            onAddPack = viewModel::addSnippetPack,
                            // On the tab root there is nowhere to go back to: no arrow.
                            onBack = if (stack.size == 1) null else back,
                        )
                        Destination.TOOLBAR -> ToolbarScreen(settings.toolbar, viewModel::setToolbar, back, settings.panelPlacement, viewModel::setPanelPlacement)
                        Destination.VOICE -> VoiceScreen(viewModel, settings, voiceAvailability, back)
                        Destination.MEDIA -> MediaScreen(viewModel, settings, stickers, back)
                        Destination.THEMES -> ThemesScreen(viewModel, settings, customThemes, appDark, onEdit = { editingTheme = it; open(Destination.THEME_EDITOR) }, onBack = if (stack.size == 1) null else back)
                        Destination.THEME_EDITOR -> editingTheme?.let { ThemeEditorScreen(viewModel, settings, it, back) } ?: back()
                        Destination.SIZE -> SizeScreen(viewModel, settings, theme, back)
                        Destination.KEY_FONT -> KeyFontScreen(viewModel, settings, theme, back)
                        Destination.SOUND -> SoundScreen(viewModel, settings, back)
                        Destination.PRIVACY -> PrivacyScreen(viewModel, settings, learnedCount, back)
                        Destination.BACKUP -> BackupScreen(viewModel, back)
                        Destination.ABOUT -> AboutScreen(back, onReport = { open(Destination.REPORT_BUG) })
                        Destination.TEST_FIELDS -> TestFieldsScreen(back)
                        Destination.STATS -> TypingStatsScreen(back)
                        Destination.QUICK_SETUP -> QuickSetupScreen(viewModel, settings, theme, back)
                        Destination.REPORT_BUG -> BugReportScreen(settings, setup, back)
                        Destination.TUTORIAL -> TutorialScreen(
                            setup = setup,
                            onOpenKeyboardSettings = { startFirst(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS), Intent(Settings.ACTION_SETTINGS)) },
                            onPickKeyboard = ::pickKeyboard,
                            onOpen = open,
                            onToggleDontShow = viewModel::setTutorialDone,
                            onClose = { dont -> viewModel.setTutorialDone(dont); back() },
                        )
                    }
                    }
                }
                TryKeyboardSheet(
                    visible = trying,
                    keyboardReady = setup.enabled && setup.selected,
                    onPickKeyboard = ::pickKeyboard,
                    onMoreFields = { open(Destination.TEST_FIELDS) },
                    onClose = { trying = false },
                )
                }
                // VEXON MUSIC-style bottom nav (pill active tab), only on the four tab roots.
                if (showNav) NokshiBottomNav(tab, onTab)
                }
                // The floating button lives here, as a direct child of the outer Box — NOT
                // inside the Column above. Inside the Column, AnimatedVisibility resolves to
                // the ColumnScope extension and will not compile (it needs a BoxScope).
                // Hidden while another page's text field has the keyboard up, and on the page
                // of test fields (it is the same thing, bigger). It floats above the bottom
                // nav when the nav is showing, so it never covers a tab.
                AnimatedVisibility(
                    visible = !trying && !WindowInsets.isImeVisible && screen != Destination.TEST_FIELDS,
                    enter = scaleIn(initialScale = 0.6f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.6f) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 16.dp, bottom = if (showNav) 84.dp else 16.dp),
                ) {
                    TryKeyboardButton(expanded = screen == Destination.HOME, onClick = { trying = true })
                }
                }
                }
            }
                // The opening interface, over welcome and home alike (it is a later child, so
                // it draws on top), and gone as soon as it is dismissed.
                IntroOverlay(visible = showIntro, onDismiss = { showIntro = false })
        }
    }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleScreenExtra(intent)
    }

    /**
     * Android 12+: keeps the launch screen up until its logo animation (1 s) has
     * played, then lifts the mark and fades the screen into the app.
     */
    private fun playLaunchAnimation() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val start = SystemClock.uptimeMillis()
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (SystemClock.uptimeMillis() - start < LAUNCH_HOLD_MS) return false
                content.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        })
        splashScreen.setOnExitAnimationListener { splash ->
            splash.iconView?.animate()
                ?.scaleX(1.25f)?.scaleY(1.25f)?.alpha(0f)
                ?.setInterpolator(AnticipateInterpolator(1.2f))
                ?.setDuration(320)
                ?.start()
            splash.animate().alpha(0f).setStartDelay(120).setDuration(260)
                .withEndAction { splash.remove() }
                .start()
        }
    }

    private fun handleScreenExtra(intent: Intent?) {
        when (intent?.getStringExtra(JolpaiImeService.EXTRA_SCREEN)) {
            "clipboard" -> requestedScreen.value = Destination.CLIPBOARD
            "voice" -> requestedScreen.value = Destination.VOICE
            "gifs", "stickers" -> requestedScreen.value = Destination.MEDIA
            "themes" -> requestedScreen.value = Destination.THEMES
            "about" -> requestedScreen.value = Destination.ABOUT // update notification tap
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSetup()
        // Continue an update that waited for the "install unknown apps" permission, and
        // check for a new version (at most once a day — the throttle lives in autoCheck).
        AppUpdater.onResume(this)
        AppUpdater.autoCheck(this, deviceInfo(this).appVersion)
    }

    /** The keyboard picker is a dialog over this screen, so focus returns here when it closes. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) pickerPending = false // the chooser opened over this screen
        if (hasFocus) {
            dropPickerAnchor()
            viewModel.refreshSetup()
        }
    }

    /** An invisible text field focused while the chooser is asked for (see [pickKeyboard]). */
    private var pickerAnchor: EditText? = null

    private fun dropPickerAnchor() {
        val anchor = pickerAnchor ?: return
        if (pickerPending) return // still waiting for the chooser
        pickerAnchor = null
        getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(anchor.windowToken, 0)
        (anchor.parent as? ViewGroup)?.removeView(anchor)
    }

    /** True from asking for the keyboard chooser until it takes focus from this screen. */
    private var pickerPending = false

    /**
     * Opens the system keyboard chooser.
     *
     * Some phones build the chooser's list from the keyboard connected to a text field: with no
     * field focused, vivo OriginOS 6 (Android 16) shows "Select input method" with an empty list.
     * So an invisible text field takes focus first (connecting the current keyboard, without
     * showing it), and the chooser is asked for a moment later. Other skins ignore the request
     * entirely: if the chooser hasn't taken focus shortly after, the keyboard settings open instead.
     */
    private fun pickKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        val content = findViewById<ViewGroup>(android.R.id.content)
        val anchor = pickerAnchor ?: EditText(this).apply {
            alpha = 0f
            isFocusableInTouchMode = true
            showSoftInputOnFocus = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = ViewGroup.LayoutParams(1, 1)
            content.addView(this)
            pickerAnchor = this
        }
        anchor.requestFocus()
        pickerPending = true
        anchor.postDelayed({
            runCatching { imm.showInputMethodPicker() }
            anchor.postDelayed({
                if (pickerPending && !isFinishing) {
                    pickerPending = false
                    dropPickerAnchor()
                    openDefaultKeyboardSettings()
                }
            }, PICKER_WAIT_MS)
        }, ANCHOR_SETTLE_MS)
    }

    private fun openDefaultKeyboardSettings() {
        Toast.makeText(this, tr("Choose “${DevTools.keyboardName}” as the default or current keyboard", "ডিফল্ট বা বর্তমান কীবোর্ড হিসেবে “${DevTools.keyboardName}” বেছে নিন"), Toast.LENGTH_LONG).show()
        startFirst(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS), Intent(Settings.ACTION_SETTINGS))
    }
}

/** How long the keyboard chooser may take to appear before falling back to keyboard settings. */
private const val PICKER_WAIT_MS = 900L

/** Time for the invisible text field to connect to the keyboard before the chooser is asked for. */
private const val ANCHOR_SETTLE_MS = 250L

/** How long the launch screen stays up after onCreate: 0 — the 850 ms hold blocked the first frame on Android 12+ for nothing but a logo animation the splash already plays. */
private const val LAUNCH_HOLD_MS = 0L

/** Page push timing: long enough to see, short enough not to wait for. */
internal const val PAGE_MS = 240

/** No start delay: the first frame composes fast enough now that the page doesn't jump. */
internal const val PAGE_DELAY_MS = 0

/** A quick start that settles gently (iOS/Material page-push feel), no overshoot. */
internal val PageEasing = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1f)

/** The app's screens. */

enum class Destination {
    HOME, LANGUAGES, TYPING, GESTURES, SUGGESTIONS, DICTIONARY, THEMES, THEME_EDITOR, SIZE, KEY_FONT, SOUND,
    CLIPBOARD_SETTINGS, CLIPBOARD, SNIPPETS, TOOLBAR, VOICE, MEDIA, PRIVACY, BACKUP, ABOUT, TEST_FIELDS, STATS, QUICK_SETUP, REPORT_BUG,
    LEARN_GESTURES, SEARCH, TUTORIAL, ALL_SETTINGS,
}

/** The tab root for a bottom-nav tab id. */
private fun tabRootName(tab: String): String = when (tab) {
    "THEMES" -> Destination.THEMES.name
    "SNIPPETS" -> Destination.SNIPPETS.name
    "SETTINGS" -> Destination.ALL_SETTINGS.name
    else -> Destination.HOME.name
}

/**
 * VEXON MUSIC-style bottom navigation: the active tab sits in a filled Nakshi Red pill with a
 * cream icon, the rest are plain icons with labels. Tab order is হোম, থিম, স্নিপেট, সেটিংস —
 * settings last. Shown only on the four tab roots; sub-screens hide it.
 */
@Composable
private fun NokshiBottomNav(tab: String, onTab: (String) -> Unit) {
    val items = listOf(
        Triple("HOME", tr("Home", "হোম"), UiR.drawable.ms_home),
        Triple("THEMES", tr("Themes", "থিম"), UiR.drawable.ms_palette),
        Triple("SNIPPETS", tr("Snippets", "স্নিপেট"), UiR.drawable.ms_content_paste),
        Triple("SETTINGS", tr("Settings", "সেটিংস"), UiR.drawable.ms_settings),
    )
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            items.forEach { (id, label, icon) ->
                val selected = tab == id
                Column(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onTab(id) }
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Color(0xFFA83232) else Color.Transparent)
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MsIcon(
                            icon,
                            label,
                            Modifier.size(24.dp),
                            if (selected) Color(0xFFF4E8D0) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
