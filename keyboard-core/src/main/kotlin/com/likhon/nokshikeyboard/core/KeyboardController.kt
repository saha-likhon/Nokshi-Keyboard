package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.bangla.phonetic.AvroGrammar
import com.likhon.nokshikeyboard.bangla.phonetic.PhoneticEngine
import com.likhon.nokshikeyboard.core.editor.TextEditor
import com.likhon.nokshikeyboard.core.editor.UndoHistory
import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.field.FieldKind
import com.likhon.nokshikeyboard.core.field.SuggestionPolicy
import com.likhon.nokshikeyboard.core.input.AvroProcessor
import com.likhon.nokshikeyboard.core.input.Composition
import com.likhon.nokshikeyboard.core.input.EnglishProcessor
import com.likhon.nokshikeyboard.core.input.InputProcessor
import com.likhon.nokshikeyboard.core.input.NationalProcessor
import com.likhon.nokshikeyboard.core.input.SanskritProcessor
import com.likhon.nokshikeyboard.core.layout.LayoutFactory
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.HostCommand
import com.likhon.nokshikeyboard.core.settings.GlobeAction
import com.likhon.nokshikeyboard.core.settings.orderedEnabledLayouts
import com.likhon.nokshikeyboard.core.model.KeyboardLayout
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.model.ShiftState
import com.likhon.nokshikeyboard.core.settings.DEFAULT_LONG_PRESS_MS
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.suggest.NextChars
import com.likhon.nokshikeyboard.core.gesture.BuiltIns
import com.likhon.nokshikeyboard.core.gesture.EmojiTab
import com.likhon.nokshikeyboard.core.gesture.EnterHold
import com.likhon.nokshikeyboard.core.gesture.SlideSelection
import com.likhon.nokshikeyboard.core.gesture.GestureDispatcher
import com.likhon.nokshikeyboard.suggest.TypingScript
import com.likhon.nokshikeyboard.core.suggest.WordContext
import com.likhon.nokshikeyboard.core.editor.EditorCommand
import com.likhon.nokshikeyboard.core.editor.InMemoryEditor
import com.likhon.nokshikeyboard.core.model.ToolbarItem
import com.likhon.nokshikeyboard.core.settings.VoiceLanguage
import com.likhon.nokshikeyboard.core.model.DateTimeKind
import com.likhon.nokshikeyboard.core.model.EditCommand
import com.likhon.nokshikeyboard.core.model.Panel
import com.likhon.nokshikeyboard.core.tools.Calculator
import com.likhon.nokshikeyboard.core.tools.TextUnits
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import com.likhon.nokshikeyboard.suggest.AvroCandidates
import com.likhon.nokshikeyboard.suggest.Language
import com.likhon.nokshikeyboard.suggest.SuggestOptions
import com.likhon.nokshikeyboard.suggest.Suggester
import com.likhon.nokshikeyboard.suggest.WordSuggestions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The translate box: what has been typed ([source]), the direction, and its translation once the
 * service has one for exactly this text (null while translating, or when it failed).
 */
/** The phone's clipboard, as the keyboard's own boxes need it (supplied by the keyboard service). */
interface BoxClipboard {
    fun copy(text: String)

    /** The clipboard's text, or null when it holds none. */
    fun paste(): String?
}

data class TranslateUi(
    val source: String,
    val toBangla: Boolean,
    val translation: String?,
    /**
     * Spelling and grammar suggestions for the finished words of [source] (as in the Check card),
     * shown as chips under the box; nothing is changed until the user taps one.
     */
    val issues: List<com.likhon.nokshikeyboard.suggest.TextIssue> = emptyList(),
)

/**
 * The Check card: the [issues] found in the text field (in text order). [stale]: the text has
 * changed since it was checked (the card offers to check again). [fixed]: how many suggestions
 * were applied since the card opened. [empty]: there was no text to check.
 */
data class CheckUi(
    val issues: List<com.likhon.nokshikeyboard.suggest.TextIssue>,
    val stale: Boolean,
    val fixed: Int,
    val empty: Boolean,
    /** The text that was checked (for the optional on-device AI proofreading). */
    val text: String = "",
)

/** One entry in the suggestion strip. */
data class StripItem(val label: String, val action: KeyAction, val emphasized: Boolean = false)

/** Everything the keyboard view needs to draw. */
data class KeyboardUiState(
    val layout: KeyboardLayout,
    val layoutId: LayoutId,
    val page: KeyboardPage,
    val shift: ShiftState,
    val field: FieldInfo,
    /** The Avro word being typed, if any. */
    val composition: Composition? = null,
    /** The suggestion strip; empty when there is nothing to suggest (or suggestions are off). */
    val strip: List<StripItem> = emptyList(),
    /** A panel shown in place of the keys. */
    val panel: Panel = Panel.NONE,
    /** Editing panel: cursor moves currently extend the selection. */
    val selecting: Boolean = false,
    /** Space-bar and backspace swipe gestures are on. */
    val cursorSwipe: Boolean = true,
    val cursorPad: Boolean = false,
    /** Ridmik look: sliding along the space bar changes the language instead of moving the cursor. */
    val spaceLanguageSwipe: Boolean = false,
    /** The layouts the user switches between, in order (for the language button's picker). */
    val enabledLayouts: List<LayoutId> = emptyList(),
    /** The layout used before the current one, to jump back to it; null until the first switch. */
    val lastLayout: LayoutId? = null,
    /** Holding space for trackpad mode, moving up or down moves between lines. */
    val trackpadVertical: Boolean = true,
    /** How long a key is held before its long-press characters appear, in ms. */
    val longPressMs: Long = DEFAULT_LONG_PRESS_MS.toLong(),
    /** Long-press Enter gestures (emoji, slide to select), or null when off, in password fields and while typing into a box. */
    val enterHold: EnterHold? = null,
    /** Custom gesture shortcuts, or null when off (and in password fields). */
    val gestures: GestureDispatcher? = null,
    /** The emoji tab to open on (from a GIF/sticker shortcut), or null. */
    val emojiTab: EmojiTab? = null,
    /** Next-letter probabilities for predictive touch targets, or null (off, or not ready). */
    val nextChars: NextChars? = null,
    /** Learn this user's touch offsets now (setting on, not a private field). */
    val touchCalibration: Boolean = false,
    /** While non-null, the keys type into this panel's search box ([searchQuery]). */
    val search: Panel? = null,
    /** While non-null, the keys type into the translate box above the toolbar. */
    val translate: TranslateUi? = null,
    /** While non-null, the Check card (spelling, punctuation, grammar) is open above the toolbar. */
    val check: CheckUi? = null,
    val searchQuery: String = "",
    /** The last search for the panel being shown ("" for none). */
    val panelQuery: String = "",
    val toolbar: List<ToolbarItem> = ToolbarItem.DEFAULT,
    /** Emoji and clipboard open above the keyboard (true) or in place of the keys. */
    val panelsAbove: Boolean = true,
    /** BCP-47 tag voice typing should listen for, e.g. "bn-BD". */
    val voiceLanguageTag: String = "en-US",
    val emojiSkinTone: Int = 0,
    /** Styled typing (𝐁𝐨𝐥𝐝, 𝐼𝑡𝑎𝑙𝑖𝑐 …) turned on from the editing panel, or null. */
    val textStyle: com.likhon.nokshikeyboard.core.tools.TextStyle? = null,
    /** English corner symbols are on: draw the small symbol in each letter key's corner. */
    val cornerSymbols: Boolean = false,
    /** Optional writing tools the user turned on (all off by default); panels show only these. */
    val tools: Set<com.likhon.nokshikeyboard.core.tools.ToolFeature> = emptySet(),
)

/**
 * Runs suggestion work. The service runs it on a background thread and delivers the result
 * on the main thread; tests run it immediately.
 */
/** Runs work off the main thread (or inline in tests) and delivers the result on the main thread. */
interface BackgroundWork {
    fun <T> run(work: () -> T, deliver: (T) -> Unit)

    companion object {
        val IMMEDIATE = object : BackgroundWork {
            override fun <T> run(work: () -> T, deliver: (T) -> Unit) = deliver(work())
        }
    }
}

fun interface SuggestionRunner {
    fun run(work: () -> WordSuggestions, deliver: (WordSuggestions) -> Unit)

    companion object {
        val IMMEDIATE = SuggestionRunner { work, deliver -> deliver(work()) }
    }
}

/**
 * The keyboard's state machine: active layout, page, shift state, which processor receives
 * key presses, and the suggestion strip. Pure Kotlin on top of [TextEditor], so it is
 * unit-tested on the PC.
 *
 * All calls happen on the main thread; text is committed synchronously in [onKey].
 * Suggestions for English and National are computed through [runner] (in the background on a
 * phone); Avro candidates are computed inline because they decide the text shown while typing.
 *
 * @param suggester null disables suggestions, autocorrect and learning entirely.
 * @param avroEngine loaded lazily; call [preloadAvro] from a background thread to keep the
 *   first Avro key press fast.
 * @param snippetFor the snippet text for a shortcut the user defined, or null.
 * @param wallClock the time of day, for date/time insertion ([clock] is a monotonic clock).
 */
class KeyboardController(
    private val appEditor: TextEditor,
    private val clock: () -> Long,
    private val suggester: Suggester? = null,
    private val runner: SuggestionRunner = SuggestionRunner.IMMEDIATE,
    private val avroEngine: Lazy<PhoneticEngine> = lazy { PhoneticEngine(AvroGrammar.load()) },
    private val snippetFor: (String) -> String? = { null },
    private val wallClock: () -> Long = System::currentTimeMillis,
    /** Emoji to suggest for a typed word (already filtered to ones the device can draw). */
    private val emojiFor: (String) -> List<String> = { emptyList() },
    /** Emoji matching a search query, for searching from the emoji panel. */
    private val emojiSearch: (String) -> List<String> = { emptyList() },
    /** Emoji that fit a sentence's words (oldest first), by meaning; called in the background. */
    private val emojiPredict: (List<String>) -> List<String> = { emptyList() },
    /** Emoji for Bangla and Banglish words in a sentence (oldest first), from a built-in list. */
    private val emojiHint: (List<String>) -> List<String> = { emptyList() },
    /** Where next-letter predictions for predictive touch are computed. */
    private val touchRunner: BackgroundWork = BackgroundWork.IMMEDIATE,
    /** Where the check card's next-word-model pass runs (word choice, spelling by context). */
    private val checkRunner: BackgroundWork = BackgroundWork.IMMEDIATE,
) {
    /** Called when the user explicitly picks a layout, so it can be saved as the last-used one. */
    var onLayoutChosen: ((LayoutId) -> Unit)? = null

    /** Called when an emoji is inserted, so it can be added to the recents. */
    var onEmojiUsed: ((String) -> Unit)? = null

    /**
     * The phone's clipboard, for cut / copy / paste inside the keyboard's own boxes (translate,
     * search): those boxes aren't app text fields, so the app can't do it for them.
     */
    var boxClipboard: BoxClipboard? = null

    /** Typing statistics (counts only), or null. Never told about password, private or box typing. */
    var stats: com.likhon.nokshikeyboard.core.stats.TypingEvents? = null

    private val countStats: Boolean get() = stats != null && !typingInBox && !editorField.isSensitive

    /** Typing speed: bursts of key presses, reported to [stats] when each ends. */
    private val speed = com.likhon.nokshikeyboard.core.stats.SpeedMeter { typed, deleted, millis -> stats?.typingBurst(typed, deleted, millis) }

    // ------------------------------------------------------------------ search mode

    /** The search box of a panel; the keys type here while [searchPanel] is set. */
    private val searchBuffer = InMemoryEditor()
    private var searchPanel: Panel? = null
    private val panelQueries = HashMap<Panel, String>()

    // ------------------------------------------------------------------ translate mode

    /** The translate box; the keys type here while [translating]. */
    private val translateBuffer = InMemoryEditor()
    private var translating = false
    private var translateToBangla = true
    private var layoutBeforeTranslate: LayoutId? = null

    /** The latest translation and the text it belongs to (set by the service, which translates). */
    private var translatedSource: String? = null
    private var translatedText: String? = null

    // ------------------------------------------------------------------ check mode

    private var checking = false
    private var checkIssues: List<com.likhon.nokshikeyboard.suggest.TextIssue> = emptyList()
    private var checkStale = false
    private var checkFixed = 0
    private var checkEmpty = false
    private val checkIgnored = HashSet<String>()

    /** Where the checked text starts in the field (absolute position), and the text itself. */
    private var checkBase = 0
    private var checkText = ""

    /** Typing goes into one of the keyboard's own boxes, not the app. */
    private val typingInBox: Boolean get() = searchPanel != null || translating

    /** Where key presses go: the app's text field, a panel's search box, or the translate box. */
    private val editor: TextEditor
        get() = when {
            searchPanel != null -> searchBuffer
            translating -> translateBuffer
            else -> appEditor
        }

    /**
     * The service reports a translation of [source] (null when it failed); it is shown, and
     * Enter inserts it, only while the box still holds that same text.
     */
    fun setTranslation(source: String, text: String?) {
        if (!translating) return
        translatedSource = source
        translatedText = text
        publish()
    }

    /** Voice typing is showing words that aren't final yet. */
    private var voiceComposing = false

    private var settings = KeyboardSettings()
    private var settingsLoaded = false
    private var editorField = FieldInfo.DEFAULT
    private var layouts = layoutFactory(settings)

    /** The layout the user chose. */
    private var userLayout = LayoutId.ENGLISH

    /** The layout the user was on before the current one (for double-tap on the language button). */
    private var lastLayout: LayoutId? = null

    /** The layout shown now; differs from [userLayout] in email/URL/password fields. */
    private var activeLayout = LayoutId.ENGLISH
    private var page = KeyboardPage.LETTERS
    private var shift = ShiftState.OFF
    private var shiftIsAutomatic = false
    private var lastShiftTap = Long.MIN_VALUE

    // ------------------------------------------------------------------ suggestion state

    private var wordContext = WordContext.EMPTY
    private var wordSuggestions = WordSuggestions.EMPTY
    /** Moves on when the field changes or suggestions go off, so a late result is dropped. */
    private var suggestionGeneration = 0
    /** Context whose suggestions a send/search Enter cleared; kept empty until the text changes. */
    private var enterClearedContext: WordContext? = null

    /** The last space autocorrected [original] to [replacement]; Backspace right now undoes it. */
    private data class AutoCorrection(val original: String, val replacement: String)
    private var undoableCorrection: AutoCorrection? = null

    /** Undo and redo of Nokshi's own edits in this field (see [UndoHistory]). */
    private val history = UndoHistory()

    /** Undo for writing-tool rewrites, which can span the whole field (past the
     *  ordinary history window and either side of the cursor). */
    private data class ToolUndo(
        val start: Int, val original: String, val changed: String,
        val selBefore: IntRange, val selAfter: IntRange,
    )
    private val toolUndo = ArrayDeque<ToolUndo>()
    private val toolRedo = ArrayDeque<ToolUndo>()

    /** Whether the last Undo/Redo was done by Nokshi itself (false: it was passed to the app). */
    var lastUndoHandled: Boolean = false
        private set

    /** A word the user un-corrected; it is not autocorrected again while being typed. */
    private var rejectedWord: String? = null

    /** An unknown word the user just chose as typed: offer to add it to the dictionary. */
    private var offerToAdd: Pair<String, Language>? = null

    /** A calculation typed before the cursor ("12*3="), offered in the strip. */
    private var calculation: Calculator.Result? = null

    /** A snippet shortcut typed before the cursor, offered in the strip and expanded by space. */
    private var pendingSnippet: String? = null

    // ------------------------------------------------------------------ panels and editing

    private var panel = Panel.NONE
    private var selecting = false

    /** Styled typing from the editing panel: typed English letters come out in this style. */
    private var textStyle: com.likhon.nokshikeyboard.core.tools.TextStyle? = null

    private val processors: Map<LayoutId, InputProcessor> = mapOf(
        LayoutId.ENGLISH to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.AVRO to AvroProcessor(
            engine = { avroEngine.value },
            doubleSpaceEnabled = { settings.doubleSpacePeriod },
            candidatesFor = { term -> avroCandidates(term) },
        ),
        LayoutId.NATIONAL to NationalProcessor({ settings.doubleSpacePeriod }, { settings.banglaAutoVowels }),
        // Probhat types in the same logical order as the National layout, so it shares its composer.
        LayoutId.PROBHAT to NationalProcessor({ settings.doubleSpacePeriod }, { settings.banglaAutoVowels }),
        // Gboard's বাংলা (বাংলাদেশ) types fixed Bangla letters in the same logical order, so it
        // shares the National composer too.
        LayoutId.GBOARD to NationalProcessor({ settings.doubleSpacePeriod }, { settings.banglaAutoVowels }),
        // Sanskrit commits Devanagari directly; the phone's text shaper forms the conjuncts.
        LayoutId.SANSKRIT to SanskritProcessor({ settings.doubleSpacePeriod }), LayoutId.NEPALI to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.CHAKMA to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.SYLHETI to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.GERMAN to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.SPANISH to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.PORTUGUESE to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.CHINESE to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.JAPANESE to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.NEPALI to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.CHAKMA to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.SYLHETI to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.GERMAN to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.SPANISH to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.PORTUGUESE to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.CHINESE to EnglishProcessor { settings.doubleSpacePeriod },
        LayoutId.JAPANESE to EnglishProcessor { settings.doubleSpacePeriod }, LayoutId.BORNOKROMIK to NationalProcessor({ settings.doubleSpacePeriod }, { settings.banglaAutoVowels }), LayoutId.NATIONAL_2018 to NationalProcessor({ settings.doubleSpacePeriod }, { settings.banglaAutoVowels }), LayoutId.HINDI to SanskritProcessor({ settings.doubleSpacePeriod }), LayoutId.ARABIC_HARAKAT to SanskritProcessor({ settings.doubleSpacePeriod }), LayoutId.URDU to SanskritProcessor({ settings.doubleSpacePeriod }),
    )

    private val processor: InputProcessor get() = processors.getValue(activeLayout)

    /** What the focused app field allows; see [SuggestionPolicy]. */
    private val policy: SuggestionPolicy get() = SuggestionPolicy.of(editorField)

    /**
     * Fields whose keys commit plain text at once, never through a composing layout: number,
     * phone and date fields, raw (no input type) fields, and every password/PIN field — a PIN
     * box is often a text-password field, and switching layout inside it must not turn its
     * digits into composing text its filter rejects.
     */
    private val directCommitField: Boolean
        get() = editorField.kind in DIRECT_COMMIT_KINDS || editorField.isPassword ||
            editorField.isOneTimeCode ||
            (editorField.forceAscii && activeLayout != LayoutId.ENGLISH)

    private fun avroCandidates(term: String): AvroCandidates? {
        if (!suggestionsEnabled) return null
        // With the Bangla model, the words before this one rank the candidates.
        val found = if (settings.smartPredictions && settings.banglaModel) {
            suggester?.avro(term, SuggestOptions(context = banglaContextBefore().sentence, useModel = true))
        } else {
            suggester?.avro(term)
        } ?: return null
        if (typingInBox || policy.dictionaryDefault) return found
        // The field asked for no suggestions: the plain phonetic spelling goes in, and the
        // dictionary words are only offered.
        val asTyped = found.phonetic
        return found.copy(candidates = listOf(asTyped) + found.candidates.filter { it != asTyped }, selected = 0)
    }

    private val _state = MutableStateFlow(buildState())
    val state: StateFlow<KeyboardUiState> = _state.asStateFlow()

    /** Loads the Avro rules. Safe to call from any thread. */
    fun preloadAvro() {
        avroEngine.value
    }

    fun updateSettings(newSettings: KeyboardSettings) {
        val first = !settingsLoaded
        val layoutsChanged = newSettings.enabledLayouts != settings.enabledLayouts || newSettings.numberRow != settings.numberRow ||
            newSettings.keyLook != settings.keyLook || newSettings.bottomGlobe != settings.bottomGlobe || newSettings.globeEmojiSwap != settings.globeEmojiSwap ||
            newSettings.cornerSymbols != settings.cornerSymbols
        settings = newSettings
        settingsLoaded = true
        if (layoutsChanged) layouts = layoutFactory(newSettings)
        if (first || userLayout !in newSettings.enabledLayouts) {
            userLayout = newSettings.startLayout
        }
        if (first || activeLayout !in newSettings.enabledLayouts) {
            processor.finishComposing(editor)
            activeLayout = layoutForField(editorField)
        }
        updateAutoShift()
        refreshSuggestions(force = true)
        publish()
    }

    fun onStartInput(newField: FieldInfo, restarting: Boolean) {
        // Compose apps (Nokshi's own settings too) and WebViews host every text field in one
        // view, so moving from a text field to a number or phone field arrives as a *restart*
        // on that view. A different kind of field is a new field: it gets its own page (the
        // number pad) and layout, as if it had started fresh.
        val newFieldStarted = !restarting || newField.kind != editorField.kind || newField.isPassword != editorField.isPassword ||
            newField.isOneTimeCode != editorField.isOneTimeCode
        editorField = newField
        suggestionGeneration++
        enterClearedContext = null
        if (newFieldStarted) {
            speed.flush()
            textStyle = null // styled typing is for the field it was turned on in
            // A panel's search box left open would keep the keys, and the strip, to itself.
            endSearch(keepQuery = false)
            voiceComposing = false
            endTranslate()
            endCheck()
            processors.values.forEach { it.reset() }
            if (settingsLoaded && !settings.rememberLastLayout) userLayout = settings.startLayout
            activeLayout = layoutForField(newField)
            page = when (newField.kind) {
                FieldKind.NUMBER, FieldKind.DATETIME -> KeyboardPage.NUMBER
                FieldKind.PHONE -> KeyboardPage.PHONE
                else -> KeyboardPage.LETTERS
            }
            shift = ShiftState.OFF
            shiftIsAutomatic = false
            panel = Panel.NONE
            selecting = false
            endSelectSlide()
            history.clear() // undo steps belong to the field they were made in
            toolUndo.clear(); toolRedo.clear()
        } else {
            dropLostComposition()
        }
        undoableCorrection = null
        rejectedWord = null
        offerToAdd = null
        updateAutoShift()
        refreshSuggestions(force = true)
        publish()
    }

    /**
     * A restart can mean the app rewrote its text (a chat box emptied on Send). A word the app no
     * longer holds before the cursor must not carry on into the next one.
     */
    private fun dropLostComposition() {
        val composition = processor.composition ?: return
        if (editor.textBeforeCursor(composition.bangla.length).toString() == composition.bangla) return
        processor.onCursorMoved(editor)
    }

    fun onFinishInput() {
        speed.flush()
        suggestionGeneration++
        processor.finishComposing(editor)
        processors.values.forEach { it.reset() }
        wordContext = WordContext.EMPTY
        wordSuggestions = WordSuggestions.EMPTY
        publish()
    }

    /** Dictionaries finished loading: recompute suggestions for what is on screen. */
    fun onSuggestionDataLoaded() {
        translateIssuesCache = null
        refreshSuggestions(force = true)
        publish()
    }

    /**
     * The cursor or selection changed. [composingStart]/[composingEnd] are the app's composing
     * region (-1 if none).
     *
     * Updates arrive asynchronously, so one may describe the text as it was a few key presses
     * ago. If it doesn't match the word we're composing, we check the real text before the
     * cursor before deciding the user moved the cursor away.
     */
    fun onSelectionChanged(selStart: Int, selEnd: Int, composingStart: Int, composingEnd: Int) {
        val composition = processor.composition
        if (composition != null) {
            val consistent = selStart == selEnd && composingStart >= 0 && selEnd == composingEnd
            if (!consistent) {
                val cursorAfterWord = !editor.hasSelection() &&
                    editor.textBeforeCursor(composition.bangla.length).toString() == composition.bangla
                if (!cursorAfterWord) {
                    processor.onCursorMoved(editor)
                    undoableCorrection = null
                    updateAutoShift()
                    refreshSuggestions(force = true)
                    publish()
                    return
                }
            }
            return
        }
        val shiftChanged = updateAutoShift()
        val contextChanged = refreshSuggestions(force = false)
        if (shiftChanged || contextChanged) publish()
    }

    fun onKey(action: KeyAction) {
        // With text selected, C/X/A/V are copy/cut/select-all/paste shortcuts (long-press does the
        // same without a selection), run as normal edit commands so undo history sees them.
        val selectionCommand = if (editor.hasSelection() && action is KeyAction.Text) {
            when (action.text.lowercase()) {
                "c" -> EditCommand.COPY
                "x" -> EditCommand.CUT
                "a" -> EditCommand.SELECT_ALL
                "v" -> EditCommand.PASTE
                else -> null
            }
        } else {
            null
        }
        if (selectionCommand != null) {
            onKey(KeyAction.Edit(selectionCommand))
            return
        }
        // Nokshi's own undo history (so Undo works in every app): mark a step before the edit.
        val isUndoRedo = action is KeyAction.Edit && (action.command == EditCommand.UNDO || action.command == EditCommand.REDO)
        if (!isUndoRedo) history.before(undoKindOf(action), appEditor, clock())
        if (!isUndoRedo && action !is KeyAction.ApplyTextTool && undoKindOf(action) != UndoHistory.Kind.OTHER) {
            toolUndo.clear(); toolRedo.clear()
        }
        val undo = undoableCorrection
        undoableCorrection = null
        if (action !is KeyAction.Shift && action !is KeyAction.SwitchPage) offerToAdd = null
        if (countStats) when (action) {
            is KeyAction.Text, KeyAction.Space, KeyAction.Enter -> speed.typed(clock())
            KeyAction.Delete -> speed.deleted(clock())
            else -> Unit
        }

        when (action) {
            is KeyAction.Text -> {
                // A no-suggestions text field is usually a code/OTP box with a digits filter the
                // keyboard cannot see; its ASCII digits commit at once too, while its letters
                // keep the layout's normal behaviour.
                val codeDigit = editorField.noSuggestions && action.text.isNotEmpty() &&
                    action.text.all { it in '0'..'9' || it in '০'..'৯' || it in '०'..'९' }
                if (directCommitField || codeDigit) {
                    // These fields take plain ASCII digits and symbols, committed at once.
                    // Routing them through a composing layout (Avro turns 1 into ১ and sends it
                    // as composing text) makes banking and recharge amount fields reject every
                    // digit: their input filter only allows 0-9 and never sees a commit.
                    processor.finishComposing(editor)
                    // Finish any composing word first (no-suggestions text field, Avro "ami"
                    // then "5"): reset() alone would leave the composing region in the app,
                    // and the commit below would replace "আমি" with "5".
                    // A Bangla/Devanagari digit key (National layout, long-press) must still
                    // land as ASCII here, or the field's 0-9 filter drops it.
                    editor.commit(asciiDigits(action.text))
                } else {
                    val style = textStyle
                    if (style == null || !styledTyping(style, action.text)) {
                        if (endsWord(action.text)) finishWord(autoCorrect = true)
                        processor.onText(action.text, editor)
                    }
                }
                if (shift == ShiftState.ON) {
                    shift = ShiftState.OFF
                    shiftIsAutomatic = false
                }
            }
            KeyAction.Space -> {
                if (directCommitField) {
                    // No composing word exists in these fields; a plain space, committed at once.
                    processor.finishComposing(editor)
                    editor.commit(" ")
                } else {
                    val composition = processor.composition
                    val shortcut = pendingSnippet
                    if (shortcut != null && snippetFor(shortcut) != null) {
                        expandSnippet(shortcut)
                    } else if (composition != null) {
                        val previous = banglaContextBefore()
                        processor.onSpace(editor, clock())
                        learnAvro(composition, composition.bangla, previous)
                    } else {
                        val correction = finishWord(autoCorrect = true)
                        processor.onSpace(editor, clock())
                        undoableCorrection = correction
                    }
                }
            }
            KeyAction.Delete -> {
                if (undo != null && revert(undo)) {
                    // Handled: the autocorrection was undone.
                } else if (directCommitField) {
                    // Delete the digit/selection in the field itself, never a processor buffer.
                    processor.finishComposing(editor)
                    editor.deleteBackward()
                } else {
                    processor.onDelete(editor)
                }
            }
            KeyAction.Enter -> if (searchPanel != null) {
                endSearch(keepQuery = true)
            } else if (translating) {
                processor.finishComposing(translateBuffer)
                val source = translateBuffer.text
                val text = translatedText?.takeIf { translatedSource == source && it.isNotBlank() }
                if (text != null) commitTranslation(text)
            } else {
                if (directCommitField) {
                    processor.finishComposing(editor)
                } else {
                    val composition = processor.composition
                    if (composition != null) {
                        val previous = banglaContextBefore()
                        processor.finishComposing(editor)
                        learnAvro(composition, composition.bangla, previous)
                    } else {
                        finishWord(autoCorrect = true)
                    }
                }
                editor.performEnter(editorField)
                // A send/search Enter may leave the text untouched; the strip must not keep
                // offering the word that was just sent.
                suggestionGeneration++
                enterClearedContext = wordContext
                wordContext = WordContext.EMPTY
                wordSuggestions = WordSuggestions.EMPTY
            }
            is KeyAction.CommitCandidate -> commitCandidate(action)
            is KeyAction.AddToDictionary -> suggester?.history?.addPersonal(action.language, action.word)
            KeyAction.Shift -> onShift()
            is KeyAction.SwitchPage -> {
                page = action.page
                shift = ShiftState.OFF
                shiftIsAutomatic = false
            }
            KeyAction.ToggleNumberPad -> {
                // From any field and any page: the number pad, over any open panel; again: the letters.
                if (searchPanel != null) endSearch(keepQuery = false)
                val open = page == KeyboardPage.NUMBER && panel == Panel.NONE
                panel = Panel.NONE
                page = if (open) KeyboardPage.LETTERS else KeyboardPage.NUMBER
                shift = ShiftState.OFF
                shiftIsAutomatic = false
            }
            // Space-bar swipe, the language button and gestures cycle layouts inside Nokshi,
            // whatever the globe setting says; they must never switch to another keyboard app.
            KeyAction.NextLayout -> cycleLayout(1)
            KeyAction.PreviousLayout -> cycleLayout(-1)
            KeyAction.GlobeKey -> {
                if (settings.globeAction == GlobeAction.SYSTEM_SWITCHER) {
                    onHostCommand?.invoke(HostCommand.SYSTEM_KEYBOARD_PICKER)
                } else {
                    cycleLayout(1)
                }
            }
            is KeyAction.SelectLayout -> selectLayout(action.id)
            is KeyAction.PasteText -> {
                endComposing()
                editor.commit(if (directCommitField) asciiDigits(action.text) else action.text)
            }
            is KeyAction.InsertSnippet -> {
                endComposing()
                val start = editor.selectionStart()
                val filled = fillSnippet(action.text)
                editor.commit(if (directCommitField) asciiDigits(filled.text) else filled.text)
                filled.cursor?.let { at -> if (start >= 0) editor.setSelection(start + at, start + at) }
            }
            is KeyAction.SetTextStyle -> setTextStyle(action.style)
            is KeyAction.ApplyTextTool -> applyTextTool(action.tool)
            is KeyAction.Shortcut -> runShortcut(action)
            is KeyAction.OpenEmojiTab -> {
                if (searchPanel != null) endSearch(keepQuery = false)
                endComposing()
                emojiTab = action.tab
                panel = Panel.EMOJI
            }
            is KeyAction.ReplaceBefore -> {
                endComposing()
                editor.replaceBefore(action.count, if (directCommitField) asciiDigits(action.text) else action.text)
            }
            is KeyAction.ExpandSnippet -> expandSnippet(action.shortcut)
            is KeyAction.Edit -> {
                endComposing()
                edit(action.command)
            }
            is KeyAction.SelectBack -> selectBack(action.words)
            is KeyAction.EndSelectBack -> endSelectBack(action.delete)
            is KeyAction.SelectSlide -> selectSlide(action.chars, action.lines)
            KeyAction.EndSelectSlide -> endSelectSlide()
            is KeyAction.MoveCursor -> {
                endComposing()
                val command = if (action.steps < 0) EditorCommand.LEFT else EditorCommand.RIGHT
                repeat(kotlin.math.abs(action.steps)) { editor.run(command, extendSelection = selecting) }
            }
            is KeyAction.InsertDateTime -> {
                endComposing()
                editor.commit(if (directCommitField) asciiDigits(formatDateTime(action.kind)) else formatDateTime(action.kind))
            }
            is KeyAction.ShowPanel -> {
                // Emoji and clipboard toggle: asking for the open one again (the 😊 key, a
                // gesture) closes it, like the toolbar button does.
                val toggleOff = action.panel == panel && action.panel in TOGGLE_PANELS && searchPanel == null
                emojiTab = null
                if (searchPanel != null) endSearch(keepQuery = false)
                if (checking && action.panel != Panel.NONE) endCheck()
                if (translating && action.panel != Panel.NONE) endTranslate()
                if (action.panel != Panel.NONE && !toggleOff) endComposing()
                panel = if (toggleOff) Panel.NONE else action.panel
                if (panel != Panel.EDITING) selecting = false
            }
            is KeyAction.InsertEmoji -> {
                val searching = searchPanel != null
                if (searching) endSearch(keepQuery = true)
                endComposing()
                val before = appEditor.textBeforeCursor(1)
                val needsSpace = action.afterWord && before.isNotEmpty() && !before[0].isWhitespace()
                appEditor.commit(if (needsSpace) " ${action.emoji}" else action.emoji)
                onEmojiUsed?.invoke(action.emoji)
                if (countStats) stats?.emoji()
            }
            is KeyAction.StartSearch -> {
                if (translating) endTranslate()
                if (checking) endCheck()
                endComposing()
                searchPanel = action.panel
                searchBuffer.clear()
                panel = Panel.NONE
                page = KeyboardPage.LETTERS
                shift = ShiftState.OFF
            }
            is KeyAction.EndSearch -> when {
                searchPanel != null -> endSearch(action.keepQuery)
                !action.keepQuery -> panelQueries.remove(panel) // the panel's "✕ clear search"
            }
            is KeyAction.VoicePartial -> {
                if (!voiceComposing) {
                    endComposing()
                    voiceComposing = true
                }
                appEditor.setComposing(action.text)
            }
            is KeyAction.VoiceFinal -> {
                if (!voiceComposing) endComposing()
                voiceComposing = false
                val text = action.text.trim()
                if (text.isEmpty()) appEditor.finishComposing() else appEditor.commit(if (directCommitField) asciiDigits(text) else "$text ")
            }
            KeyAction.StartCheck -> {
                if (searchPanel != null) endSearch(keepQuery = false)
                if (translating) endTranslate()
                endComposing()
                panel = Panel.NONE
                checking = true
                checkFixed = 0
                checkIgnored.clear()
                runCheck()
            }
            KeyAction.EndCheck -> endCheck()
            KeyAction.Recheck -> if (checking) {
                endComposing()
                runCheck()
            }
            is KeyAction.FixIssue -> if (checking) {
                endComposing()
                if (checkStale) runCheck()
                // The card sends the issue with the word the user picked as its replacement: the
                // suggested fix or one of the alternatives ("takl" → talk / tail / tall).
                val chosen = action.issue.replacement
                val current = checkIssues.firstOrNull { it == action.issue }
                    ?: checkIssues.firstOrNull { it.start == action.issue.start && it.original == action.issue.original && chosen in it.choices }
                    ?: checkIssues.firstOrNull { it.original == action.issue.original && chosen in it.choices }
                if (current != null && chosen in current.choices) {
                    if (current.kind == com.likhon.nokshikeyboard.suggest.IssueKind.SPELLING) learnCheckChoice(current, chosen)
                    applyFixes(listOf(current.copy(replacement = chosen)))
                    checkFixed++
                }
                runCheck()
            }
            KeyAction.FixAllIssues -> if (checking) {
                endComposing()
                // "Fix all" fixes the whole text, not only what the quick first pass looked up.
                if (checkStale) runCheck(full = true)
                // A fix can uncover the next one ("its better then"): check again, up to 3 rounds.
                var rounds = 0
                while (checkIssues.isNotEmpty() && rounds < 3) {
                    checkFixed += checkIssues.size
                    applyFixes(checkIssues)
                    runCheck(full = true)
                    rounds++
                }
            }
            is KeyAction.ApplyRewrite -> if (checking) {
                endComposing()
                if (checkStale) runCheck()
                val original = action.original
                // Rewrite the part that was proofread (the checked text ends where it ends).
                val at = checkText.lastIndexOf(original)
                if (original.isNotEmpty() && at >= 0 && action.replacement != original) {
                    applyFixes(listOf(com.likhon.nokshikeyboard.suggest.TextIssue(at, at + original.length, original, action.replacement, com.likhon.nokshikeyboard.suggest.IssueKind.GRAMMAR, "AI suggestion")))
                    checkFixed++
                }
                runCheck()
            }
            is KeyAction.IgnoreIssue -> if (checking) {
                checkIgnored += action.issue.original
                checkIssues = checkIssues.filter { it.original != action.issue.original }
                // A "misspelled" word the user keeps (a name, a rare word) joins their dictionary,
                // so it is never flagged again, in the checker or in suggestions.
                if (action.issue.kind == com.likhon.nokshikeyboard.suggest.IssueKind.SPELLING) {
                    val word = action.issue.original.trim()
                    val lang = if (word.any { it in 'ঀ'..'৿' }) Language.BANGLA else Language.ENGLISH
                    if (word.isNotEmpty()) suggester?.history?.addPersonal(lang, word)
                }
            }
            is KeyAction.StartTranslate -> startTranslate(action.toBangla)
            KeyAction.EndTranslate -> endTranslate()
            KeyAction.SwapTranslate -> swapTranslate()
            KeyAction.ApplyTranslateSpelling -> if (translating) fixTranslate(translateIssues(translateBuffer.text))
            is KeyAction.FixTranslateIssue -> if (translating) {
                val current = translateIssues(translateBuffer.text)
                fixTranslate(listOfNotNull(current.firstOrNull { it == action.issue } ?: current.firstOrNull { it.original == action.issue.original && it.replacement == action.issue.replacement }))
            }
            is KeyAction.IgnoreTranslateIssue -> if (translating) translateIgnored += action.issue.original
            KeyAction.ClearTranslate -> if (translating) {
                processor.finishComposing(translateBuffer)
                processor.reset()
                translateBuffer.clear()
            }
            is KeyAction.CommitTranslation -> if (translating && action.text.isNotBlank()) {
                processor.finishComposing(translateBuffer)
                commitTranslation(action.text)
            }
            is KeyAction.Host -> Unit // handled by the service before it reaches here
        }
        if (checking && !action.isCheckAction()) checkStale = true
        if (undoKindOf(action) != UndoHistory.Kind.OTHER || isUndoRedo) history.after(appEditor)
        updateAutoShift()
        refreshSuggestions(force = false)
        publish()
    }

    /** What kind of edit [action] makes in the app's field, for undo steps. */
    private fun undoKindOf(action: KeyAction): UndoHistory.Kind = when {
        typingInBox -> UndoHistory.Kind.OTHER // typing into a panel's search box or the translate box
        action is KeyAction.Text -> if (endsWord(action.text) || action.text.isBlank()) UndoHistory.Kind.WORD_END else UndoHistory.Kind.TYPE
        action == KeyAction.Space || action == KeyAction.Enter -> UndoHistory.Kind.WORD_END
        action == KeyAction.Delete -> UndoHistory.Kind.DELETE
        action is KeyAction.EndSelectBack -> if (action.delete) UndoHistory.Kind.DELETE else UndoHistory.Kind.OTHER
        action is KeyAction.CommitCandidate || action is KeyAction.PasteText || action is KeyAction.InsertSnippet ||
            action is KeyAction.ReplaceBefore || action is KeyAction.ExpandSnippet || action is KeyAction.InsertDateTime ||
            action is KeyAction.InsertEmoji || action is KeyAction.FixIssue || action is KeyAction.FixAllIssues ||
            action is KeyAction.CommitTranslation || action is KeyAction.ApplyTextTool -> UndoHistory.Kind.INSERT
        action is KeyAction.Edit -> when (action.command) {
            EditCommand.CUT, EditCommand.PASTE, EditCommand.DELETE_WORD -> UndoHistory.Kind.INSERT
            else -> UndoHistory.Kind.OTHER
        }
        else -> UndoHistory.Kind.OTHER
    }

    private fun KeyAction.isCheckAction() = this is KeyAction.StartCheck || this is KeyAction.Recheck || this is KeyAction.ApplyRewrite ||
        this is KeyAction.FixIssue || this is KeyAction.FixAllIssues || this is KeyAction.IgnoreIssue ||
        this is KeyAction.EndCheck || this is KeyAction.ShowPanel

    /** Leaves search mode and shows the panel again, with the typed query if [keepQuery]. */
    private fun endSearch(keepQuery: Boolean) {
        val target = searchPanel ?: return
        processor.finishComposing(searchBuffer)
        processors.values.forEach { it.reset() }
        panelQueries[target] = if (keepQuery) searchBuffer.text.trim() else ""
        searchPanel = null
        searchBuffer.clear()
        panel = target
    }

    /**
     * Reads the text around the cursor (up to [CHECK_WINDOW] characters each way, starting at a
     * sentence boundary) and checks it. Positions are kept as absolute offsets in the field, so
     * fixes can be applied anywhere in it.
     */
    private fun runCheck(full: Boolean = false) {
        val before = appEditor.textBeforeCursor(CHECK_WINDOW).toString()
        val after = appEditor.textAfterCursor(CHECK_WINDOW).toString()
        var cut = 0
        if (before.length >= CHECK_WINDOW) {
            // Start at a sentence boundary so the first words aren't judged out of context.
            val boundary = before.indexOfFirst { it in ".!?।\n" }
            cut = if (boundary in 0 until before.length - 1) boundary + 1 else 0
        }
        val text = before.substring(cut) + after
        val cursor = appEditor.selectionStart().takeIf { it >= 0 } ?: before.length
        checkBase = cursor - before.length + cut
        checkText = text
        checkEmpty = text.isBlank()
        val checker = suggester?.checker
        val endsAtFieldEnd = after.length < CHECK_WINDOW
        // The rules first, at once, looking up only the unknown words nearest the cursor (the card
        // opens without a wait); then the whole text in the background, with the next-word model
        // (word choice, spelling by context) when it is on, replacing the list if the text is unchanged.
        val focus = before.length - cut
        val searchLimit = if (full) com.likhon.nokshikeyboard.suggest.TextChecker.MAX_SEARCHED_WORDS else com.likhon.nokshikeyboard.suggest.TextChecker.QUICK_SEARCH
        checkIssues = checker?.check(text, checkIgnored, endsAtFieldEnd, searchLimit = searchLimit, focus = focus).orEmpty()
        checkStale = false
        val generation = ++checkGeneration
        val useModel = settings.smartPredictions && settings.englishModel && checker?.canUseModel == true
        if (checker != null && (useModel || !full)) {
            val ignored = checkIgnored.toSet()
            checkRunner.run(work = { checker.check(text, ignored, endsAtFieldEnd, useModel = useModel, focus = focus) }) { issues ->
                if (generation == checkGeneration && checking && !checkStale && checkText == text) {
                    checkIssues = issues.filter { it.original !in checkIgnored }
                    publish()
                }
            }
        }
    }

    /** Bumped by every check, so a slower model pass never overwrites a newer result. */
    private var checkGeneration = 0

    /** Applies [issues] (positions in [checkText]) from last to first, then puts the cursor back. */
    private fun applyFixes(issues: List<com.likhon.nokshikeyboard.suggest.TextIssue>) {
        var cursor = appEditor.selectionStart().takeIf { it >= 0 } ?: (checkBase + checkText.length)
        issues.sortedByDescending { it.start }.forEach { issue ->
            val start = checkBase + issue.start
            val end = checkBase + issue.end
            appEditor.setSelection(start, end)
            appEditor.commit(issue.replacement)
            val delta = issue.replacement.length - (issue.end - issue.start)
            cursor = when {
                cursor >= end -> cursor + delta
                cursor > start -> start + issue.replacement.length
                else -> cursor
            }
        }
        appEditor.setSelection(cursor, cursor)
    }

    private fun endCheck() {
        if (!checking) return
        checking = false
        checkIssues = emptyList()
        checkIgnored.clear()
        checkStale = false
        checkFixed = 0
    }

    /**
     * Opens the translate box. The keys switch to the language being typed (English keys for
     * English to Bangla, the user's Bangla layout for Bangla to English) without changing the
     * saved layout; closing the box brings the previous layout back.
     */
    private fun startTranslate(toBangla: Boolean) {
        if (searchPanel != null) endSearch(keepQuery = false)
        if (checking) endCheck()
        endComposing()
        panel = Panel.NONE
        if (!translating) layoutBeforeTranslate = activeLayout
        translating = true
        translateToBangla = toBangla
        translateBuffer.clear()
        translatedSource = null
        translatedText = null
        useTranslateLayout()
    }

    private fun endTranslate() {
        if (!translating) return
        translateIgnored.clear()
        translateIssuesCache = null
        processor.finishComposing(translateBuffer)
        processors.values.forEach { it.reset() }
        translating = false
        translateBuffer.clear()
        translatedSource = null
        translatedText = null
        layoutBeforeTranslate?.let { if (it in settings.enabledLayouts) activeLayout = it }
        layoutBeforeTranslate = null
        page = KeyboardPage.LETTERS
        shift = ShiftState.OFF
        shiftIsAutomatic = false
    }

    /** Turns the direction round; what was translated becomes the text to translate back. */
    private fun swapTranslate() {
        if (!translating) return
        processor.finishComposing(translateBuffer)
        val previous = translatedText?.takeIf { translatedSource == translateBuffer.text }
        translateToBangla = !translateToBangla
        translateBuffer.clear()
        if (!previous.isNullOrBlank()) translateBuffer.commit(previous)
        translatedSource = null
        translatedText = null
        useTranslateLayout()
    }

    private fun useTranslateLayout() {
        val bangla = layoutBeforeTranslate?.takeIf { it != LayoutId.ENGLISH }
            ?: settings.enabledLayouts.firstOrNull { it != LayoutId.ENGLISH }
        val wanted = if (translateToBangla) LayoutId.ENGLISH else bangla
        processors.values.forEach { it.reset() }
        if (wanted != null && wanted in settings.enabledLayouts) activeLayout = wanted
        page = KeyboardPage.LETTERS
        shift = ShiftState.OFF
        shiftIsAutomatic = false
    }

    /** Suggestions the user dismissed in the translate box (cleared when it closes). */
    private val translateIgnored = HashSet<String>()

    /**
     * The checker's suggestions for the finished words in the translate box (the word still
     * being typed is left alone). Positions are in [text].
     */
    private fun translateIssues(text: String): List<com.likhon.nokshikeyboard.suggest.TextIssue> {
        if (text.isBlank()) return emptyList()
        val checker = suggester?.checker ?: return emptyList()
        val done = if (text.last().isWhitespace() || text.last() in ".,!?।") text.length else text.trimEnd().lastIndexOf(' ').let { if (it < 0) 0 else it }
        if (done == 0) return emptyList()
        val finished = text.substring(0, done)
        // Asked on every screen update (several per key press): check each finished text once.
        translateIssuesCache?.let { (key, issues) -> if (key.first == finished && key.second == translateIgnored) return issues }
        val issues = checker.check(finished, translateIgnored, endsAtFieldEnd = false)
        translateIssuesCache = (finished to translateIgnored.toSet()) to issues
        return issues
    }

    /** The last [translateIssues] result, for the finished text and dismissed words it was for. */
    private var translateIssuesCache: Pair<Pair<String, Set<String>>, List<com.likhon.nokshikeyboard.suggest.TextIssue>>? = null

    /** Applies [issues] to the translate box (last first, so earlier positions stay valid). */
    private fun fixTranslate(issues: List<com.likhon.nokshikeyboard.suggest.TextIssue>) {
        if (issues.isEmpty()) return
        processor.finishComposing(translateBuffer)
        val sb = StringBuilder(translateBuffer.text)
        issues.sortedByDescending { it.start }.forEach { if (it.end <= sb.length) sb.replace(it.start, it.end, it.replacement) }
        processors.values.forEach { it.reset() }
        translateBuffer.clear()
        translateBuffer.commit(sb.toString())
        wordSuggestions = WordSuggestions.EMPTY
    }

    /**
     * Cut, copy and paste in the translate or search box (it has no selection, so cut and copy
     * take the whole text). Pasted text goes in at the end, on one line.
     */
    private fun boxEdit(command: EditCommand) {
        val clip = boxClipboard ?: return
        val box = if (searchPanel != null) searchBuffer else translateBuffer
        processor.finishComposing(box)
        when (command) {
            EditCommand.COPY -> box.text.takeIf { it.isNotBlank() }?.let { clip.copy(it) }
            EditCommand.CUT -> box.text.takeIf { it.isNotBlank() }?.let {
                clip.copy(it)
                processors.values.forEach { p -> p.reset() }
                box.clear()
            }
            EditCommand.PASTE -> clip.paste()?.replace(Regex("\\s+"), " ")?.takeIf { it.isNotBlank() }?.let { box.commit(it) }
            else -> Unit
        }
        selecting = false
    }

    /** Puts the translation into the app (with a space either side as needed) and empties the box. */
    private fun commitTranslation(text: String) {
        val before = appEditor.textBeforeCursor(1)
        val space = before.isNotEmpty() && !before[0].isWhitespace()
        appEditor.commit((if (space) " " else "") + text.trim() + " ")
        processors.values.forEach { it.reset() }
        translateBuffer.clear()
        translatedSource = null
        translatedText = null
    }

    // ------------------------------------------------------------------ editing, snippets, tools

    /** Commits an Avro word in progress (and learns it), so an edit acts on settled text. */
    private fun endComposing() {
        val composition = processor.composition
        if (composition != null) {
            val previous = banglaContextBefore()
            processor.finishComposing(editor)
            learnAvro(composition, composition.bangla, previous)
        }
        processors.values.forEach { it.reset() }
    }

    // Backspace swipe: the cursor where it started and the text before it, so the range can grow and shrink.
    private var backAnchor = -1
    private var backText = ""

    private fun selectBack(words: Int) {
        if (backAnchor < 0) {
            endComposing()
            if (editor.selectionStart() < 0) return
            backAnchor = editor.selectionStart()
            backText = editor.textBeforeCursor(CONTEXT_CHARS).toString()
        }
        var length = 0
        repeat(words) {
            val n = TextUnits.wordLengthBefore(backText.substring(0, backText.length - length))
            if (n == 0) return@repeat
            length += n
        }
        editor.setSelection(backAnchor - length, backAnchor)
    }

    private fun endSelectBack(delete: Boolean) {
        if (backAnchor < 0) return
        if (delete && editor.hasSelection()) editor.deleteBackward() else editor.setSelection(backAnchor, backAnchor)
        backAnchor = -1
        backText = ""
    }

    // Enter hold-and-slide: the fixed end of the selection, the known text around it (positions
    // in [slideText] are absolute positions minus [slideBase]) and where the moving end started.
    private var slideAnchor = -1
    private var slideBase = 0
    private var slideText = ""
    private var slideFrom = 0

    /**
     * Selects from where the Enter slide started to [lines] lines and [chars] characters away,
     * through the same [TextEditor.setSelection] the backspace swipe uses. An existing selection
     * is kept and its end moves; otherwise the selection grows from the cursor.
     */
    private fun selectSlide(chars: Int, lines: Int) {
        if (slideAnchor < 0) {
            endComposing()
            val start = editor.selectionStart()
            if (start < 0) return
            val end = editor.selectionEnd().coerceAtLeast(start)
            val before = editor.textBeforeCursor(SLIDE_CHARS).toString()
            val selected = if (end > start) editor.selectedText(SLIDE_CHARS).toString() else ""
            // A selection too long to read whole: keep only the text before it (the slide can shrink it from the start).
            val whole = selected.length == end - start
            val after = if (whole) editor.textAfterCursor(SLIDE_CHARS).toString() else ""
            slideAnchor = start
            slideBase = start - before.length
            slideText = before + (if (whole) selected + after else "")
            slideFrom = before.length + (if (whole) selected.length else 0)
        }
        val focus = slideBase + SlideSelection.focus(slideText, slideFrom, chars, lines)
        editor.setSelection(minOf(slideAnchor, focus), maxOf(slideAnchor, focus))
    }

    /** The slide ended: the selection stays where it is. */
    private fun endSelectSlide() {
        slideAnchor = -1
        slideText = ""
    }

    /** Called for gesture actions the keyboard service carries out (open settings, mode toggles). */
    var onHostCommand: ((HostCommand) -> Unit)? = null

    /** The emoji tab a shortcut asked for, until the panel closes. */
    private var emojiTab: EmojiTab? = null

    /** Runs a gesture shortcut through the existing actions; unavailable ones do nothing. */
    private fun runShortcut(shortcut: KeyAction.Shortcut) {
        if (!shortcut.action.available) return
        shortcut.action.toKeyActions(shortcut.text, activeLayout).forEach { a ->
            if (a is KeyAction.Host) onHostCommand?.invoke(a.command) else onKey(a)
        }
    }

    private fun edit(command: EditCommand) {
        if (typingInBox && (command == EditCommand.CUT || command == EditCommand.COPY || command == EditCommand.PASTE)) {
            boxEdit(command)
            return
        }
        when (command) {
            EditCommand.TOGGLE_SELECT -> selecting = !selecting
            EditCommand.SELECT_ALL -> editor.run(EditorCommand.SELECT_ALL)
            EditCommand.CUT -> { if (!selecting && !editor.hasSelection()) editor.run(EditorCommand.SELECT_ALL); editor.run(EditorCommand.CUT); selecting = false }
            EditCommand.COPY -> { if (!selecting && !editor.hasSelection()) editor.run(EditorCommand.SELECT_ALL); editor.run(EditorCommand.COPY); selecting = false }
            EditCommand.PASTE -> editor.run(EditorCommand.PASTE)
            // Our own history first (works in every app); otherwise ask the app (Ctrl+Z).
            EditCommand.UNDO -> {
                lastUndoHandled = !typingInBox && (undoTool() || history.undo(appEditor))
                if (!lastUndoHandled) editor.run(EditorCommand.UNDO)
            }
            EditCommand.REDO -> {
                lastUndoHandled = !typingInBox && (redoTool() || history.redo(appEditor))
                if (!lastUndoHandled) editor.run(EditorCommand.REDO)
            }
            EditCommand.LEFT -> editor.run(EditorCommand.LEFT, selecting)
            EditCommand.RIGHT -> editor.run(EditorCommand.RIGHT, selecting)
            EditCommand.UP -> editor.run(EditorCommand.UP, selecting)
            EditCommand.DOWN -> editor.run(EditorCommand.DOWN, selecting)
            EditCommand.LINE_START -> editor.run(EditorCommand.LINE_START, selecting)
            EditCommand.LINE_END -> editor.run(EditorCommand.LINE_END, selecting)
            EditCommand.DELETE_WORD -> {
                if (editor.hasSelection()) {
                    editor.deleteBackward()
                } else {
                    val n = TextUnits.wordLengthBefore(editor.textBeforeCursor(CONTEXT_CHARS))
                    if (n > 0) editor.replaceBefore(n, "") else editor.deleteBackward()
                }
            }
            EditCommand.SELECT_WORD_LEFT -> {
                val start = editor.selectionStart()
                val end = editor.selectionEnd()
                if (start < 0) return
                val n = TextUnits.wordLengthBefore(editor.textBeforeCursor(CONTEXT_CHARS))
                if (n > 0) editor.setSelection(start - n, end)
            }
            EditCommand.SELECT_WORD_RIGHT -> {
                val start = editor.selectionStart()
                val end = editor.selectionEnd()
                if (start < 0) return
                val n = TextUnits.wordLengthAfter(editor.textAfterCursor(CONTEXT_CHARS))
                if (n > 0) editor.setSelection(start, end + n)
            }
        }
    }

    /**
     * Replaces the typed snippet shortcut with the snippet text (its variables filled in),
     * followed by a space, or with the cursor where the snippet's {cursor} is.
     */
    private fun expandSnippet(shortcut: String) {
        val raw = snippetFor(shortcut) ?: return
        val filled = fillSnippet(raw)
        val composition = processor.composition
        if (composition != null && composition.roman == shortcut) {
            if (filled.cursor == null) {
                processor.commitCandidate(filled.text, editor, clock())
                return
            }
            processor.reset()
            editor.commit(filled.text) // replaces the composing shortcut
        } else {
            val before = editor.textBeforeCursor(shortcut.length)
            if (before.toString() != shortcut) return
            editor.replaceBefore(shortcut.length, filled.text)
            if (filled.cursor == null) {
                processor.onSpace(editor, clock())
                return
            }
        }
        // {cursor}: put the cursor there instead of adding a space.
        val end = editor.selectionStart()
        if (end >= 0) {
            val at = end - filled.text.length + filled.cursor
            editor.setSelection(at, at)
        }
    }

    /** A snippet's text with {date}, {time}, {bangla_date}, {clipboard} … filled in. */
    private fun fillSnippet(text: String): com.likhon.nokshikeyboard.core.tools.SnippetVariables.Expanded =
        com.likhon.nokshikeyboard.core.tools.SnippetVariables.expand(text, wallClock(), clipboard = { boxClipboard?.paste() })

    /** Today's date or the time, in Bangla (digits and month names) on the Bangla layouts. */
    private fun formatDateTime(kind: DateTimeKind): String {
        if (kind == DateTimeKind.BANGLA_DATE) {
            val today = java.time.Instant.ofEpochMilli(wallClock()).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            return com.likhon.nokshikeyboard.core.tools.BanglaCalendar.format(today)
        }
        val locale = if (language == Language.BANGLA) Locale.forLanguageTag("bn-BD") else Locale.getDefault()
        val format = when (kind) {
            DateTimeKind.TIME -> DateFormat.getTimeInstance(DateFormat.SHORT, locale)
            else -> DateFormat.getDateInstance(DateFormat.LONG, locale)
        }
        return format.format(Date(wallClock()))
    }

    // ------------------------------------------------------------------ text styles

    /**
     * From the editing panel: with text selected, restyle it (and keep it selected so another
     * style can be tried); with nothing selected, turn styled typing on or off.
     */
    /**
     * An optional writing tool (extra spaces, lists, fractions): rewrites the selection;
     * with nothing selected it takes the whole field, like Copy/Cut do. Never in a
     * password field, and never while typing into the keyboard's own boxes. The result
     * stays selected, so the user sees what changed and can undo in the app.
     */
    private fun applyTextTool(tool: com.likhon.nokshikeyboard.core.tools.TextTool) {
        if (typingInBox || editorField.isPassword || editorField.isOneTimeCode) return
        endComposing()
        if (editor.hasSelection()) {
            val start = editor.selectionStart()
            val span = editor.selectionEnd() - start
            // Never rewrite a selection we could not read in full: selectedText() is
            // capped, and committing a capped copy over the whole selection would
            // delete everything past the cap.
            if (start < 0 || span <= 0 || span > MAX_TOOL_CHARS) return
            val selected = editor.selectedText(MAX_TOOL_CHARS).toString()
            if (selected.length != span) return
            val changed = com.likhon.nokshikeyboard.core.tools.TextTools.apply(tool, selected)
            if (changed == selected) return
            editor.commit(changed)
            editor.setSelection(start, start + changed.length)
            toolUndo.addLast(ToolUndo(start, selected, changed, start..start + span, start..start + changed.length))
            toolRedo.clear()
            return
        }
        // Nothing selected: the whole field. Read it around the cursor and replace it
        // in place — SELECT_ALL + read-back does not work here, because the app
        // reports the new selection back asynchronously, after this has already run
        // (and a no-change tap would have left the whole field selected, so the next
        // key press would replace everything).
        val cursor = editor.selectionStart()
        if (cursor < 0) return
        val before = editor.textBeforeCursor(MAX_TOOL_CHARS).toString()
        val after = editor.textAfterCursor(MAX_TOOL_CHARS).toString()
        // A side that came back full may be truncated; rewriting then would lose text.
        if (before.length >= MAX_TOOL_CHARS || after.length >= MAX_TOOL_CHARS) return
        val whole = before + after
        if (whole.isEmpty()) return
        val changed = com.likhon.nokshikeyboard.core.tools.TextTools.apply(tool, whole)
        if (changed == whole) return
        editor.replaceSurrounding(before.length, after.length, changed)
        // Map the cursor through the change: apply the tool to the part before it
        // (a list prefix or collapsed spaces there shift everything after).
        val at = com.likhon.nokshikeyboard.core.tools.TextTools.apply(tool, before).length
            .coerceIn(0, changed.length)
        editor.setSelection(at, at)
        toolUndo.addLast(ToolUndo(0, whole, changed, cursor..cursor, at..at))
        toolRedo.clear()
    }

    private fun undoTool(): Boolean = moveTool(toolUndo, toolRedo, undo = true)
    private fun redoTool(): Boolean = moveTool(toolRedo, toolUndo, undo = false)

    private fun moveTool(from: ArrayDeque<ToolUndo>, to: ArrayDeque<ToolUndo>, undo: Boolean): Boolean {
        val step = from.lastOrNull() ?: return false
        val current = if (undo) step.changed else step.original
        val target = if (undo) step.original else step.changed
        val sel = if (undo) step.selBefore else step.selAfter
        val prevStart = editor.selectionStart(); val prevEnd = editor.selectionEnd()
        editor.setSelection(step.start, step.start + current.length)
        if (editor.selectedText(current.length + 1).toString() != current) {
            if (prevStart >= 0) editor.setSelection(prevStart, prevEnd)
            from.clear(); to.clear()
            return false
        }
        editor.commit(target)
        editor.setSelection(sel.first, sel.last)
        from.removeLast(); to.addLast(step)
        return true
    }

    private fun setTextStyle(style: com.likhon.nokshikeyboard.core.tools.TextStyle?) {
        // Same guard as the writing tools: a selection that could not be read in
        // full (selectedText() is capped) is never rewritten from the capped copy.
        val span = if (editor.hasSelection()) editor.selectionEnd() - editor.selectionStart() else 0
        if (span > MAX_TOOL_CHARS) return // selected, but too big to read back in full: do nothing
        val selected = if (span in 1..MAX_TOOL_CHARS) editor.selectedText(MAX_TOOL_CHARS).toString() else ""
        if (selected.isNotEmpty() && selected.length == span) {
            val start = editor.selectionStart()
            val styled = if (style == null) {
                com.likhon.nokshikeyboard.core.tools.TextStyle.plain(selected)
            } else {
                com.likhon.nokshikeyboard.core.tools.TextStyle.apply(style, selected)
            }
            editor.commit(styled)
            if (start >= 0) editor.setSelection(start, start + styled.length)
            return
        }
        endComposing()
        textStyle = if (style == textStyle) null else style
    }

    /**
     * Styled typing: commits [text] in [style] when it is something the style changes (English
     * letters and digits; any letter for strike and underline). Returns false to type it normally.
     */
    private fun styledTyping(style: com.likhon.nokshikeyboard.core.tools.TextStyle, text: String): Boolean {
        if (text.isEmpty() || typingInBox || editorField.isSensitive) return false
        val cp = text.codePointAt(0)
        val markStyle = style == com.likhon.nokshikeyboard.core.tools.TextStyle.STRIKE || style == com.likhon.nokshikeyboard.core.tools.TextStyle.UNDERLINE
        // English letters and digits (Bangla can be struck or underlined by selecting it instead).
        val styleable = if (markStyle) Character.isLetterOrDigit(cp) && activeLayout == LayoutId.ENGLISH else
            text.length == 1 && com.likhon.nokshikeyboard.core.tools.TextStyle.styles(style, cp)
        if (!styleable) return false
        endComposing()
        editor.commit(com.likhon.nokshikeyboard.core.tools.TextStyle.apply(style, text))
        return true
    }

    // ------------------------------------------------------------------ words, autocorrect, learning

    private val language: Language
        get() = if (activeLayout in setOf(LayoutId.ENGLISH, LayoutId.GERMAN, LayoutId.SPANISH, LayoutId.PORTUGUESE, LayoutId.CHINESE)) Language.ENGLISH else Language.BANGLA

    /** Whether the strip offers words: the field's [policy] and the user's setting. */
    private val suggestionsEnabled: Boolean
        get() = if (translating) {
            // The translate box is plain text: suggestions help spell what is being translated.
            searchPanel == null && suggester != null && !editorField.isPassword
        } else {
            !typingInBox && suggester != null && settings.showSuggestions && policy.words &&
                activeLayout !in setOf(LayoutId.SANSKRIT, LayoutId.NEPALI, LayoutId.CHAKMA, LayoutId.SYLHETI, LayoutId.JAPANESE)
        }

    /** Learning never happens in password, private (incognito), address or no-suggestion fields. */
    private val learningEnabled: Boolean
        get() = !typingInBox && suggester != null && settings.personalizedLearning && policy.learn &&
            activeLayout != LayoutId.SANSKRIT // never learn Devanagari words as Bangla

    /**
     * Autocorrect as set for normal typing. Never in the translate box: there misspellings are
     * offered as suggestion chips instead, so nothing changes without the user's say.
     */
    private val autoCorrectEnabled: Boolean
        get() = suggestionsEnabled && activeLayout == LayoutId.ENGLISH && !translating &&
            settings.autoCorrect && policy.autoCorrect

    private fun suggestOptions(typed: String, ctx: WordContext = wordContext) = SuggestOptions(
        autoCorrect = autoCorrectEnabled && typed != rejectedWord,
        blockOffensive = settings.blockOffensiveWords,
        context = ctx.sentence,
        // Each language uses its own model (English, or Bangla for Avro, জাতীয় and প্রভাত).
        useModel = settings.smartPredictions,
        useEnglishModel = settings.englishModel,
        useBanglaModel = settings.banglaModel,
        useBanglishModel = settings.banglishModel,
        banglish = settings.banglishSuggestions,
    )

    /** The next-word model is used for English typing (it knows English only). */
    private val modelEnabled: Boolean
        get() = settings.smartPredictions && settings.englishModel && activeLayout == LayoutId.ENGLISH

    /** Emoji by meaning for a sentence, when emoji suggestions and the model are both on. */
    private fun predictEmoji(words: List<String>): List<String> {
        if (!settings.emojiSuggestions || words.isEmpty()) return emptyList()
        // Bangla and Banglish words have their own list (they work on every layout); the English
        // meaning model adds to it while typing English.
        val byMeaning = if (modelEnabled) emojiPredict(words) else emptyList<String>()
        return (emojiHint(words) + byMeaning).distinct().take(MAX_EMOJI)
    }

    private fun readContext(): WordContext {
        val before = editor.textBeforeCursor(CONTEXT_CHARS)
        return if (activeLayout == LayoutId.ENGLISH) WordContext.english(before) else WordContext.bangla(before)
    }

    private fun banglaContextBefore(): WordContext = WordContext.bangla(editor.textBeforeCursor(CONTEXT_CHARS))

    /** Characters typed on the letter pages that end a word (Avro handles its own punctuation). */
    private fun endsWord(text: String): Boolean =
        activeLayout != LayoutId.AVRO && text.length == 1 && text[0] in ".,!?;:।"

    /**
     * Called when a word is finished by space, Enter or punctuation (English and National).
     * Applies an English autocorrection if there is a confident one, and learns the word.
     * Returns the correction made, so a following Backspace can undo it.
     */
    private fun finishWord(autoCorrect: Boolean): AutoCorrection? {
        if (suggester == null || activeLayout == LayoutId.AVRO || editor.hasSelection()) return null
        val ctx = readContext()
        if (ctx.current.isEmpty()) return null
        var word = ctx.current
        var correction: AutoCorrection? = null
        if (autoCorrect && autoCorrectEnabled && word != rejectedWord) {
            val s = if (wordSuggestions.typed == word) wordSuggestions else suggester.english(word, suggestOptions(word, ctx))
            val fix = s.autoCorrect
            if (fix != null && fix != word) {
                editor.replaceBefore(word.length, fix)
                correction = AutoCorrection(word, fix)
                word = fix
                if (countStats) stats?.autocorrected()
            }
        }
        learn(language, word, ctx.previous, ctx.secondPrevious())
        if (word != rejectedWord) rejectedWord = null
        return correction
    }

    /** Backspace right after an autocorrection: put back what the user typed. */
    private fun revert(c: AutoCorrection): Boolean {
        val expected = c.replacement + " "
        if (editor.textBeforeCursor(expected.length).toString() != expected) return false
        editor.replaceBefore(expected.length, c.original)
        rejectedWord = c.original
        suggester?.history?.let { if (learningEnabled) it.recordWord(Language.ENGLISH, c.original, null) }
        return true
    }

    private fun commitCandidate(action: KeyAction.CommitCandidate) {
        if (editorField.isOneTimeCode) return
        val composition = processor.composition
        if (composition != null) {
            val previous = banglaContextBefore()
            if (countStats) speed.typed(clock())
            processor.commitCandidate(action.text, editor, clock())
            learnAvro(composition, action.text, previous)
            return
        }
        val ctx = readContext()
        if (countStats) {
            val saved = action.text.length - ctx.current.length
            stats?.suggestionPicked(saved)
            speed.typed(clock(), saved.coerceAtLeast(0) + 1) // the rest of the word, and the space
        }
        if (ctx.current.isNotEmpty()) editor.replaceBefore(ctx.current.length, action.text) else editor.commit(action.text)
        // An email address has no spaces, so none follows a word picked there.
        if (typingInBox || editorField.kind != FieldKind.EMAIL) processor.onSpace(editor, clock())
        learn(language, action.text, ctx.previous, ctx.secondPrevious())
        if (action.verbatim) {
            rejectedWord = action.text
            val known = wordSuggestions.typed == action.text && wordSuggestions.typedIsKnown
            if (!known && learningEnabled) offerToAdd = action.text to language
        }
    }

    /**
     * The user picked [chosen] for a misspelling in the Check card: remember it with the word
     * before it, so the same choice ranks first next time ("want to takl" → talk).
     */
    private fun learnCheckChoice(issue: com.likhon.nokshikeyboard.suggest.TextIssue, chosen: String) {
        if (!learningEnabled) return
        val history = suggester?.history ?: return
        val before = checkText.substring(0, issue.start.coerceIn(0, checkText.length)).trimEnd(' ')
        val previous = Regex("[\\p{L}\\p{M}']+$").find(before)?.value
        val language = if (chosen.any { it in 'ঀ'..'৿' }) Language.BANGLA else Language.ENGLISH
        history.recordWord(language, chosen, previous)
    }

    private fun learn(language: Language, word: String, previous: String?, previous2: String? = null) {
        if (activeLayout == LayoutId.SANSKRIT) return // never file Devanagari words as Bangla
        if (countStats && word.isNotBlank()) stats?.word(language == Language.BANGLA)
        if (!learningEnabled || word.isBlank()) return
        suggester?.history?.recordWord(language, word, previous, previous2)
    }

    /**
     * The word before [WordContext.previous] in the same sentence, for learning three-word
     * sequences; null at a sentence's start or when the previous word isn't the sentence's last.
     */
    private fun WordContext.secondPrevious(): String? {
        val p = previous ?: return null
        if (sentence.size < 2 || !sentence.last().equals(p, ignoreCase = true)) return null
        return sentence[sentence.size - 2]
    }

    private fun learnAvro(composition: Composition, committed: String, before: WordContext) {
        val previous = before.previous
        if (countStats && committed.isNotBlank()) stats?.word(committed.any { it in 'ঀ'..'৿' })
        if (!learningEnabled) return
        val s = suggester ?: return
        s.recordAvroSelection(composition.roman, committed)
        val isBangla = committed.any { it in 'ঀ'..'৿' }
        s.history.recordWord(if (isBangla) Language.BANGLA else Language.ENGLISH, committed, previous, before.secondPrevious())
    }

    /**
     * Re-reads the word around the cursor and requests suggestions if it changed (or if
     * [force]). Returns true when the context changed.
     */
    private fun refreshSuggestions(force: Boolean): Boolean {
        val textPage = page == KeyboardPage.LETTERS || page == KeyboardPage.SYMBOLS
        val composition = processor.composition
        // The translate box also gets word suggestions (but not the calculator or snippets).
        val readText = suggestionsEnabled || toolsAllowed || translating && searchPanel == null
        val before: CharSequence = if (readText && textPage && composition == null) editor.textBeforeCursor(CONTEXT_CHARS) else ""
        val oldCalculation = calculation
        val oldSnippet = pendingSnippet
        calculation = if (toolsAllowed && before.isNotEmpty()) Calculator.resultFor(before) else null
        pendingSnippet = when {
            !toolsAllowed || !textPage -> null
            composition != null -> composition.roman.takeIf { snippetFor(it) != null }
            else -> TextUnits.lastToken(before).takeIf { it.length >= 2 && snippetFor(it) != null }
        }
        val toolsChanged = calculation != oldCalculation || pendingSnippet != oldSnippet

        val s = suggester
        if (s == null || !suggestionsEnabled || !textPage) {
            suggestionGeneration++
            val changed = wordContext != WordContext.EMPTY || toolsChanged
            wordContext = WordContext.EMPTY
            wordSuggestions = WordSuggestions.EMPTY
            return changed
        }
        if (composition != null) return toolsChanged // Avro candidates come with the composition
        val ctx = if (activeLayout == LayoutId.ENGLISH) WordContext.english(before) else WordContext.bangla(before)
        if (enterClearedContext != null) {
            if (ctx == enterClearedContext) {
                wordContext = WordContext.EMPTY
                wordSuggestions = WordSuggestions.EMPTY
                return toolsChanged
            }
            enterClearedContext = null
        }
        val changed = ctx != wordContext || toolsChanged
        if (!changed && !force) return false
        wordContext = ctx
        val generation = suggestionGeneration
        if (ctx.current.isEmpty()) {
            // Nothing of the next word is typed yet (field start, or right after a space):
            // the strip stays completely empty. No sentence starters, no next-word guesses,
            // no emoji — suggestions begin with the first typed character.
            suggestionGeneration++
            wordSuggestions = WordSuggestions.EMPTY
        } else {
            val typed = ctx.current
            val lang = language
            val options = suggestOptions(typed, ctx)
            runner.run(
                work = {
                    if (lang == Language.ENGLISH) {
                        val r = s.english(typed, options)
                        // Emoji by meaning, for the sentence with the word as it will be.
                        val emoji = if (r.typedIsKnown || r.autoCorrect != null) predictEmoji(ctx.sentence + (r.autoCorrect ?: typed)) else emptyList<String>()
                        r.copy(emoji = emoji)
                    } else {
                        s.bangla(typed, options = options).copy(emoji = predictEmoji(ctx.sentence + typed))
                    }
                },
                deliver = { result ->
                    if (generation == suggestionGeneration && wordContext.current == result.typed) {
                        wordSuggestions = result.copy(candidates = (result.candidates + if (result.typed.length >= 2) com.likhon.nokshikeyboard.core.smart.Prefix.matches(result.typed, com.likhon.nokshikeyboard.core.packs.SuggestionPacks.WORDS, 4) else emptyList<String>() + if (result.typed.length >= 3) com.likhon.nokshikeyboard.core.smart.Spelling.suggestions(result.typed, com.likhon.nokshikeyboard.core.packs.SuggestionPacks.WORDS) else emptyList<String>()).distinct())
                        publish()
                    }
                },
            )
        }
        return changed
    }

    /** Calculator and snippets, even with suggestions turned off. */
    private val toolsAllowed: Boolean
        get() = !typingInBox && policy.tools

    /** The strip; while styled typing is on, it starts with the style's name and ✕ to turn it off. */
    private fun buildStrip(): List<StripItem> {
        val items = stripItems()
        val style = textStyle ?: return items
        if (panel != Panel.NONE || searchPanel != null || translating || checking) return items
        return listOf(StripItem("${style.sample} ✕", KeyAction.SetTextStyle(null), emphasized = true)) + items.take(2)
    }

    private fun stripItems(): List<StripItem> {
        searchPanel?.let { target ->
            // Search mode: cancel, the query (tap = search), and live emoji results.
            val query = searchBuffer.text
            val results = if (target == Panel.EMOJI && query.isNotBlank()) {
                emojiSearch(query.trim()).take(SEARCH_RESULTS).map { StripItem(it, KeyAction.InsertEmoji(it)) }
            } else {
                emptyList()
            }
            return listOf(
                StripItem("✕", KeyAction.EndSearch(keepQuery = false)),
                StripItem("🔍 ${query.ifEmpty { "Search…" }}", KeyAction.EndSearch(keepQuery = true), emphasized = true),
            ) + results
        }
        if (panel != Panel.NONE) return emptyList()
        calculation?.let { c ->
            val insert = if (c.replace > 0) KeyAction.ReplaceBefore(c.replace, c.value) else KeyAction.PasteText(c.value)
            return listOf(StripItem("= ${c.value}", insert, emphasized = true))
        }
        val snippetItem = pendingSnippet?.let { shortcut ->
            snippetFor(shortcut)?.let { text ->
                val preview = text.replace('\n', ' ').let { if (it.length > 28) it.take(27) + "…" else it }
                StripItem("✎ $preview", KeyAction.ExpandSnippet(shortcut), emphasized = true)
            }
        }
        if (!suggestionsEnabled) return listOfNotNull(snippetItem)
        offerToAdd?.let { (word, lang) ->
            return listOf(StripItem("+ Add “$word” to dictionary", KeyAction.AddToDictionary(word, lang), emphasized = true))
        }
        processor.composition?.let { c ->
            val emoji = emojiSuggestions(c.bangla).map { StripItem(it, KeyAction.InsertEmoji(it, afterWord = true)) }
            return listOfNotNull(snippetItem) + c.candidates.mapIndexed { i, text ->
                StripItem(text, KeyAction.CommitCandidate(text, verbatim = text == c.roman), emphasized = i == c.selected && snippetItem == null)
            } + emoji
        }
        if (snippetItem != null) return listOf(snippetItem)
        val typed = wordContext.current
        // Before typing starts (also right after a space) the strip is empty: no pre-typing
        // suggestions of any kind. They appear as soon as a character of the word is typed.
        if (typed.isEmpty()) return emptyList()

        val s = wordSuggestions.takeIf { it.typed == typed }
        val auto = s?.autoCorrect
        val typedLabel = if (s != null && !s.typedIsKnown && auto != null) "“$typed”" else typed
        val items = ArrayList<StripItem>(3)
        items += StripItem(typedLabel, KeyAction.CommitCandidate(typed, verbatim = true), emphasized = auto == null)
        val others = buildList {
            auto?.let { add(it) }
            (s ?: wordSuggestions).candidates.forEach { if (it != auto && it != typed) add(it) }
        }.distinct()
        // The typed word, the best suggestion, then the emoji that fit: the word's own, then the
        // ones that suit the sentence. The strip scrolls sideways when they don't all fit.
        val emoji = (emojiSuggestions(auto ?: typed) + (s?.emoji.orEmpty().takeIf { settings.emojiSuggestions } ?: emptyList()))
            .distinct().take(MAX_EMOJI)
        others.take(if (emoji.isNotEmpty()) 1 else 2).forEachIndexed { i, word ->
            items += StripItem(word, KeyAction.CommitCandidate(word), emphasized = auto != null && i == 0)
        }
        emoji.forEach { items += StripItem(it, KeyAction.InsertEmoji(it, afterWord = true)) }
        return items
    }

    private fun emojiSuggestions(word: String): List<String> =
        if (settings.emojiSuggestions && word.length >= 2) emojiFor(word).take(2) else emptyList<String>()

    // ------------------------------------------------------------------ layout, shift

    private fun onShift() {
        val now = clock()
        val doubleTap = lastShiftTap != Long.MIN_VALUE && now - lastShiftTap <= DOUBLE_TAP_MS
        shift = when {
            shift == ShiftState.LOCKED -> ShiftState.OFF
            shift == ShiftState.ON && !shiftIsAutomatic && doubleTap -> ShiftState.LOCKED
            shift == ShiftState.ON -> ShiftState.OFF
            else -> ShiftState.ON
        }
        shiftIsAutomatic = false
        lastShiftTap = now
    }

    /** Moves [step] layouts through the user's enabled list, staying inside Nokshi. */
    private fun cycleLayout(step: Int) {
        val enabled = settings.orderedEnabledLayouts()
        if (enabled.isEmpty()) return
        selectLayout(enabled[(enabled.indexOf(activeLayout) + step).mod(enabled.size)])
    }

    private fun selectLayout(id: LayoutId) {
        val composition = processor.composition
        if (composition != null) {
            val previous = banglaContextBefore()
            processor.finishComposing(editor)
            learnAvro(composition, composition.bangla, previous)
        }
        processor.reset()
        if (id != userLayout) lastLayout = userLayout
        userLayout = id
        activeLayout = id
        page = KeyboardPage.LETTERS
        shift = ShiftState.OFF
        shiftIsAutomatic = false
        rejectedWord = null
        onLayoutChosen?.invoke(id)
        refreshSuggestions(force = true)
    }

    /** Email, URL and password fields expect Latin text, so they open in English. */
    private fun layoutForField(f: FieldInfo): LayoutId =
        if (f.isPassword || f.kind == FieldKind.EMAIL || f.kind == FieldKind.URI) LayoutId.ENGLISH else userLayout

    /**
     * Turns shift on at the start of a sentence (English letters only), and off again when
     * it no longer applies. Returns true if the shift state changed.
     *
     * Never for Avro: upper and lower case are different Bangla letters there (t ত, T ট).
     */
    private fun updateAutoShift(): Boolean {
        if (shift == ShiftState.LOCKED) return false
        if (shift == ShiftState.ON && !shiftIsAutomatic) return false
        val wanted = settings.autoCapitalize &&
            activeLayout == LayoutId.ENGLISH &&
            page == KeyboardPage.LETTERS &&
            !editorField.isPassword && !editorField.isOneTimeCode &&
            !editor.hasSelection() &&
            editor.isCapsModeAtCursor()
        val before = shift
        if (wanted) {
            shift = ShiftState.ON
            shiftIsAutomatic = true
        } else if (shiftIsAutomatic) {
            shift = ShiftState.OFF
            shiftIsAutomatic = false
        }
        return shift != before
    }

    private fun publish() {
        refreshNextChars()
        _state.value = buildState()
    }

    // Predictive touch: next-letter probabilities for the word being typed, computed in the
    // background and cached per word prefix. Off in password fields and on symbol pages.
    private var nextChars: NextChars? = null
    private var nextCharsKey: String? = null

    private fun refreshNextChars() {
        val predictor = suggester?.nextChars
        val allowed = predictor != null && settings.predictiveTouch && page == KeyboardPage.LETTERS &&
            panel == Panel.NONE && !typingInBox && policy.predictTouch &&
            activeLayout != LayoutId.SANSKRIT // no Devanagari prediction model
        if (!allowed) {
            nextChars = null
            nextCharsKey = null
            return
        }
        val script: TypingScript
        val prefix: String
        var sentence: List<String> = emptyList()
        when (activeLayout) {
            LayoutId.ENGLISH -> {
                script = TypingScript.ENGLISH
                val ctx = WordContext.english(editor.textBeforeCursor(CONTEXT_CHARS))
                prefix = ctx.current
                if (modelEnabled) sentence = ctx.sentence
            }
            LayoutId.AVRO -> {
                script = TypingScript.AVRO
                prefix = processor.composition?.roman.orEmpty()
            }
            LayoutId.NATIONAL, LayoutId.PROBHAT, LayoutId.GBOARD, LayoutId.BORNOKROMIK, LayoutId.NATIONAL_2018 -> {
                script = TypingScript.NATIONAL
                prefix = WordContext.bangla(editor.textBeforeCursor(CONTEXT_CHARS)).current
            }
            // Sanskrit has no prediction model: predictive touch stays off (see [allowed]).
            LayoutId.SANSKRIT, LayoutId.HINDI, LayoutId.ARABIC_HARAKAT, LayoutId.URDU, LayoutId.NEPALI, LayoutId.CHAKMA, LayoutId.SYLHETI, LayoutId.GERMAN, LayoutId.SPANISH, LayoutId.PORTUGUESE, LayoutId.CHINESE, LayoutId.JAPANESE -> {
                script = TypingScript.NATIONAL
                prefix = ""
            }
        }
        val useModel = script == TypingScript.ENGLISH && modelEnabled
        val key = "${script.name}:$prefix" + if (useModel) "|" + sentence.joinToString(" ") else ""
        if (key == nextCharsKey) return
        nextCharsKey = key
        nextChars = null // never use a prediction for a different prefix
        touchRunner.run(work = { predictor!!.predict(script, prefix, sentence, useModel) }) { result ->
            if (nextCharsKey == key) {
                nextChars = result
                _state.value = buildState()
            }
        }
    }

    private fun layoutFactory(s: KeyboardSettings) = LayoutFactory(s.enabledLayouts, s.numberRow, s.keyLook, s.bottomGlobe, s.globeEmojiSwap, s.cornerSymbols)

    private fun buildState() = KeyboardUiState(
        layout = layouts.build(activeLayout, page, shift != ShiftState.OFF, editorField),
        layoutId = activeLayout,
        page = page,
        shift = shift,
        field = editorField,
        composition = processor.composition,
        strip = buildStrip(),
        panel = panel,
        selecting = selecting,
        cursorSwipe = settings.cursorSwipe,
            cursorPad = settings.cursorPad,
        spaceLanguageSwipe = settings.keyLook == com.likhon.nokshikeyboard.core.settings.KeyLook.RIDMIK && settings.enabledLayouts.size > 1,
        enabledLayouts = settings.orderedEnabledLayouts(),
        lastLayout = lastLayout?.takeIf { it != activeLayout && it in settings.enabledLayouts },
        trackpadVertical = settings.trackpadVertical,
        longPressMs = settings.longPressMs.toLong(),
        gestures = GestureDispatcher(settings.gestures, BuiltIns(settings.cursorSwipe, settings.doubleSpacePeriod)).takeIf { settings.gestures.enabled && !editorField.isPassword },
        enterHold = EnterHold.of(settings.enterHoldEmoji, settings.enterHoldSelect).takeIf { !editorField.isPassword && !typingInBox },
        emojiTab = emojiTab.takeIf { panel == Panel.EMOJI },
        nextChars = nextChars,
        touchCalibration = settings.touchCalibration && !editorField.isSensitive,
        search = searchPanel,
        searchQuery = if (searchPanel != null) searchBuffer.text else "",
        check = if (checking) CheckUi(checkIssues, checkStale, checkFixed, checkEmpty, checkText) else null,
        translate = if (translating) {
            val source = translateBuffer.text
            TranslateUi(source, translateToBangla, translatedText.takeIf { translatedSource == source }, translateIssues(source))
        } else {
            null
        },
        panelQuery = panelQueries[panel].orEmpty(),
        toolbar = settings.toolbar,
        panelsAbove = settings.panelPlacement == com.likhon.nokshikeyboard.core.settings.PanelPlacement.ABOVE,
        voiceLanguageTag = when (settings.voiceLanguage) {
            VoiceLanguage.AUTO -> when (activeLayout) {
                LayoutId.ENGLISH -> "en-US"
                LayoutId.SANSKRIT -> "hi-IN"
                    LayoutId.NEPALI -> "ne-NP"
                    LayoutId.GERMAN -> "de-DE"
                    LayoutId.SPANISH -> "es-ES"
                    LayoutId.PORTUGUESE -> "pt-PT"
                    LayoutId.CHINESE -> "zh-CN"
                    LayoutId.JAPANESE -> "ja-JP"
                else -> "bn-BD"
            }
            else -> settings.voiceLanguage.storageKey
        },
        emojiSkinTone = settings.emojiSkinTone,
        textStyle = textStyle,
        cornerSymbols = settings.cornerSymbols,
        tools = buildSet {
            if (settings.removeExtraSpaces) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.REMOVE_EXTRA_SPACES)
            if (settings.numberListMaker) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.NUMBER_LIST)
            if (settings.bulletListMaker) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.BULLET_LIST)
            if (settings.mathSymbolPad) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.MATH_PAD)
            if (settings.currencySymbolPad) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.CURRENCY_PAD)
            if (settings.fractionHelper) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.FRACTION_HELPER)
            if (settings.passwordGenerator) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.PASSWORD_GENERATOR)
            if (settings.passwordStrengthChecker) add(com.likhon.nokshikeyboard.core.tools.ToolFeature.PASSWORD_STRENGTH)
        },
    )

    private companion object {
        /** Panels that a second "open" closes again. */
        val TOGGLE_PANELS = setOf(Panel.EMOJI, Panel.CLIPBOARD)

        /** Fields whose keys commit plain text at once, never through a composing layout. */
        val DIRECT_COMMIT_KINDS = setOf(FieldKind.NUMBER, FieldKind.PHONE, FieldKind.DATETIME, FieldKind.RAW)

        /** Bangla/Devanagari digits become ASCII; everything else is left as typed. */
        fun asciiDigits(text: String): String = buildString(text.length) {
            for (c in text) append(
                when (c) {
                    in '০'..'৯' -> '0' + (c - '০')
                    in '०'..'९' -> '0' + (c - '०')
                    else -> c
                },
            )
        }

        const val DOUBLE_TAP_MS = 350L
        const val CONTEXT_CHARS = 128
        /** Most emoji shown in the suggestion strip next to the words. */
        const val MAX_EMOJI = 3

        /** Text read on each side of the cursor for the Enter slide (enough for several lines). */
        const val SLIDE_CHARS = 4000
        const val SEARCH_RESULTS = 16

        /** Characters read on each side of the cursor for the Check card. */
        const val CHECK_WINDOW = 1500

        /** Most text a writing tool (or a style restyle) will read and rewrite at once. */
        const val MAX_TOOL_CHARS = 50_000
    }
}
