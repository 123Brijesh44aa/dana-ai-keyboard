package com.bm.dana.keyboard

import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.bm.dana.MainActivity
import com.bm.dana.core.domain.model.ProviderResult
import com.bm.dana.core.domain.model.SuggestionHistory
import com.bm.dana.core.domain.model.SuggestionMode
import com.bm.dana.core.domain.model.UserPreferences
import com.bm.dana.core.domain.model.WritingTone
import com.bm.dana.core.domain.model.ai.GeminiRequest
import com.bm.dana.core.domain.repository.GeminiRepository
import com.bm.dana.core.domain.repository.SettingsRepository
import com.bm.dana.core.domain.repository.SuggestionHistoryRepository
import com.bm.dana.feature.keyboard.layout.KeyType
import com.bm.dana.feature.keyboard.prediction.AutocompleteTrie
import com.bm.dana.feature.keyboard.state.KeyboardUiState
import com.bm.dana.feature.keyboard.state.ShiftState
import com.bm.dana.feature.keyboard.ui.DanaKeyboardView
import com.bm.dana.ui.theme.DanaTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DanaInputMethodService : InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {


    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var geminiRepository: GeminiRepository

    @Inject
    lateinit var historyRepository: SuggestionHistoryRepository

    // Lifecycle Management variables
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    // Keyboard states
    private var isSymbolMode by mutableStateOf(false)
    private var shiftState by mutableStateOf(ShiftState.LOWERCASE)
    private var lastShiftPressTime by mutableStateOf(0L)
    private var lastSpacePressTime by mutableStateOf(0L)
    private var preferences by mutableStateOf<UserPreferences?>(null)

    // AI suggestion states
    private var showAiPanel by mutableStateOf(false)
    private var aiInputText by mutableStateOf("")
    private var aiResponseText by mutableStateOf("")
    private var aiIsLoading by mutableStateOf(false)
    private var aiError by mutableStateOf<String?>(null)
    private var aiLatencyMs by mutableStateOf(0L)
    private var aiSelectedMode by mutableStateOf<SuggestionMode?>(null)
    private var aiJob: Job? = null

    // Phase 4 states
    private var aiSuggestions by mutableStateOf<List<String>>(emptyList())
    private var activeSuggestionIndex by mutableStateOf(0)
    private var selectionActive by mutableStateOf(false)
    private var showTonesPanel by mutableStateOf(false)
    private var showEmojiPanel by mutableStateOf(false)
    private var showClipboardPanel by mutableStateOf(false)

    // Autocomplete dictionary variables
    private val autocompleteTrie = AutocompleteTrie()
    private var composingText by mutableStateOf("")
    private var localSuggestions by mutableStateOf<List<String>>(emptyList())

    // Undo/Redo Stacks
    private val undoStack = mutableListOf<String>()
    private val redoStack = mutableListOf<String>()

    private var audioManager: AudioManager? = null

    override fun onCreate() {
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        // Load offline autocomplete dictionary asynchronously
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                assets.open("google-10000-english.txt").bufferedReader().useLines { lines ->
                    lines.forEachIndexed { index, word ->
                        val frequency = 10000 - index
                        autocompleteTrie.insert(word, frequency)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        // Observe settings flow
        lifecycleScope.launch {
            settingsRepository.getUserPreferences().collect { prefs ->
                preferences = prefs
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        return false
    }

    override fun onCreateInputView(): View {
        window?.window?.let { win ->
            win.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
            win.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        }
        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@DanaInputMethodService)
            setViewTreeViewModelStoreOwner(this@DanaInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@DanaInputMethodService)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            isHapticFeedbackEnabled = true
        }

        composeView.setContent {
            val prefs = preferences
            val darkTheme = when (prefs?.themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val dynamicColor = prefs?.dynamicColorsEnabled ?: true

            val sharedPrefs = remember(showClipboardPanel) {
                getSharedPreferences("dana_clipboard_prefs", android.content.Context.MODE_PRIVATE)
            }
            val clips = remember(showClipboardPanel, sharedPrefs) {
                sharedPrefs.getStringSet("pinned_clips", emptySet())?.toList() ?: emptyList()
            }

            DanaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
                val uiState = KeyboardUiState(
                    keyboardHeight = prefs?.keyboardHeight ?: "normal",
                    isSymbolMode = isSymbolMode,
                    shiftState = shiftState,
                    keyPreviewEnabled = prefs?.keyPreviewEnabled ?: true,
                    keyboardTheme = prefs?.keyboardTheme ?: "default",
                    showAiPanel = showAiPanel,
                    aiInputText = aiInputText,
                    aiResponseText = aiResponseText,
                    aiIsLoading = aiIsLoading,
                    aiError = aiError,
                    aiLatencyMs = aiLatencyMs,
                    aiMode = aiSelectedMode,
                    aiModelName = if (aiSuggestions.isNotEmpty()) "gemini-2.5-flash" else "",
                    aiSuggestions = aiSuggestions,
                    activeSuggestionIndex = activeSuggestionIndex,
                    selectionActive = selectionActive,
                    showTonesPanel = showTonesPanel,
                    accentColor = prefs?.accentColor ?: "#6750A4",
                    keyCornerRadiusDp = prefs?.keyCornerRadiusDp ?: 6,
                    keyElevationDp = prefs?.keyElevationDp ?: 1,
                    keyFontSizeSp = prefs?.keyFontSizeSp ?: 18,
                    keyboardOpacity = prefs?.keyboardOpacity ?: 100,
                    soundFeedbackEnabled = prefs?.soundFeedbackEnabled ?: false,
                    vibrationFeedbackEnabled = prefs?.vibrationFeedbackEnabled ?: false,
                    showEmojiPanel = showEmojiPanel,
                    showClipboardPanel = showClipboardPanel,
                    clipboardItems = clips,
                    localSuggestions = localSuggestions
                )

                DanaKeyboardView(
                    uiState = uiState,
                    onKeyAction = { keyAction ->
                        handleKeyAction(keyAction, composeView)
                    }
                )
            }
        }

        return composeView
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        
        val selected = newSelStart != newSelEnd
        if (selectionActive != selected) {
            selectionActive = selected
        }

        if (composingText.isNotEmpty() && selected) {
            composingText = ""
            updateSuggestions()
        }
    }

    private fun updateSuggestions() {
        localSuggestions = if (composingText.isNotEmpty()) {
            autocompleteTrie.getSuggestions(composingText, limit = 3)
        } else {
            emptyList()
        }
    }



    private fun handleKeyAction(keyAction: KeyType, composeView: View) {
        val inputConnection = currentInputConnection ?: return
        val prefs = preferences

        // Audio and vibration haptics
        if (prefs?.soundFeedbackEnabled == true) {
            audioManager?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
        }
        if (prefs?.vibrationFeedbackEnabled == true) {
            composeView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }

        when (keyAction) {
            is KeyType.Character -> {
                aiJob?.cancel()
                if (aiIsLoading) aiIsLoading = false

                if (keyAction.char.all { it.isLetterOrDigit() }) {
                    composingText += keyAction.char
                } else {
                    composingText = ""
                }

                inputConnection.commitText(keyAction.char, 1)

                if (shiftState == ShiftState.SHIFTED) {
                    shiftState = ShiftState.LOWERCASE
                }
                updateSuggestions()
            }
            is KeyType.Shift -> {
                val now = System.currentTimeMillis()
                if (now - lastShiftPressTime < 300) {
                    shiftState = ShiftState.CAPS_LOCK
                } else {
                    shiftState = when (shiftState) {
                        ShiftState.LOWERCASE -> ShiftState.SHIFTED
                        ShiftState.SHIFTED -> ShiftState.CAPS_LOCK
                        ShiftState.CAPS_LOCK -> ShiftState.LOWERCASE
                    }
                }
                lastShiftPressTime = now
            }
            is KeyType.Backspace -> {
                aiJob?.cancel()
                if (aiIsLoading) aiIsLoading = false

                if (composingText.isNotEmpty()) {
                    composingText = composingText.dropLast(1)
                }

                inputConnection.deleteSurroundingText(1, 0)
                updateSuggestions()
            }
            is KeyType.Space -> {
                composingText = ""
                updateSuggestions()

                val now = System.currentTimeMillis()
                val shouldDoubleSpacePeriod = prefs?.autoCapitalizationEnabled == true &&
                        now - lastSpacePressTime < 500 &&
                        lastSpacePressTime != 0L

                if (shouldDoubleSpacePeriod) {
                    inputConnection.deleteSurroundingText(1, 0)
                    inputConnection.commitText(". ", 1)
                    lastSpacePressTime = 0L
                } else {
                    inputConnection.commitText(" ", 1)
                    lastSpacePressTime = now
                }
            }
            is KeyType.Enter -> {
                composingText = ""
                updateSuggestions()

                val action = currentInputEditorInfo?.imeOptions ?: 0
                val actionMasked = action and EditorInfo.IME_MASK_ACTION
                if (actionMasked != EditorInfo.IME_ACTION_NONE && actionMasked != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    inputConnection.performEditorAction(actionMasked)
                } else {
                    inputConnection.commitText("\n", 1)
                }
            }
            is KeyType.ModeSwitch -> {
                if (showEmojiPanel || showClipboardPanel || showTonesPanel) {
                    showEmojiPanel = false
                    showClipboardPanel = false
                    showTonesPanel = false
                } else {
                    isSymbolMode = !isSymbolMode
                }
                composingText = ""
                updateSuggestions()
            }
            is KeyType.LocalSuggestion -> {
                inputConnection.deleteSurroundingText(composingText.length, 0)
                inputConnection.commitText(keyAction.text + " ", 1)
                composingText = ""
                updateSuggestions()
            }
            is KeyType.Settings -> {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            }
            is KeyType.ToggleAiMode -> {
                showAiPanel = !showAiPanel
                if (!showAiPanel) {
                    aiJob?.cancel()
                    aiIsLoading = false
                    aiError = null
                    aiResponseText = ""
                    aiInputText = ""
                    aiSuggestions = emptyList()
                    activeSuggestionIndex = 0
                }
            }
            is KeyType.TriggerSuggestion -> {
                triggerAiSuggestion(keyAction.mode)
            }
            is KeyType.ApplySuggestion -> {
                saveStateForUndo(inputConnection)
                inputConnection.beginBatchEdit()
                val selectedText = inputConnection.getSelectedText(0)?.toString()
                if (!selectedText.isNullOrBlank()) {
                    inputConnection.commitText(keyAction.improved, 1)
                } else {
                    inputConnection.deleteSurroundingText(keyAction.original.length, 0)
                    inputConnection.commitText(keyAction.improved, 1)
                }
                inputConnection.endBatchEdit()

                // Insert log entries matching storage limit constraints
                lifecycleScope.launch {
                    historyRepository.insertHistory(
                        SuggestionHistory(
                            id = 0,
                            originalText = keyAction.original,
                            improvedText = keyAction.improved,
                            mode = keyAction.mode.name,
                            provider = "gemini-2.5-flash",
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }

                showAiPanel = false
                aiResponseText = ""
                aiInputText = ""
                aiSuggestions = emptyList()
                activeSuggestionIndex = 0
            }
            is KeyType.DismissSuggestion -> {
                aiJob?.cancel()
                aiIsLoading = false
                aiError = null
                aiResponseText = ""
                aiInputText = ""
                aiSuggestions = emptyList()
                activeSuggestionIndex = 0
            }
            is KeyType.RegenerateSuggestion -> {
                triggerAiSuggestion(keyAction.mode)
            }
            is KeyType.Undo -> {
                performUndo(inputConnection)
            }
            is KeyType.Redo -> {
                performRedo(inputConnection)
            }
            is KeyType.SelectSuggestionIndex -> {
                activeSuggestionIndex = keyAction.index
            }
            is KeyType.ToggleTonesPanel -> {
                showTonesPanel = !showTonesPanel
            }
            is KeyType.AiPlaceholder -> {
                Toast.makeText(this, "AI Suggestions connected", Toast.LENGTH_SHORT).show()
            }
            is KeyType.EmojiPlaceholder -> {
                showEmojiPanel = !showEmojiPanel
                showClipboardPanel = false
                showTonesPanel = false
                showAiPanel = false
            }
            is KeyType.LanguagePlaceholder -> {
                Toast.makeText(this, "Language switching coming soon", Toast.LENGTH_SHORT).show()
            }
            is KeyType.VoicePlaceholder -> {
                Toast.makeText(this, "Voice input coming soon", Toast.LENGTH_SHORT).show()
            }
            is KeyType.ClipboardPlaceholder -> {
                showClipboardPanel = !showClipboardPanel
                showEmojiPanel = false
                showTonesPanel = false
                showAiPanel = false
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        composingText = ""
        updateSuggestions()

        isSymbolMode = false
        val prefs = preferences
        val capsMode = currentInputConnection?.getCursorCapsMode(info?.inputType ?: 0) ?: 0
        shiftState = if (prefs?.autoCapitalizationEnabled == true && capsMode != 0) {
            ShiftState.SHIFTED
        } else {
            ShiftState.LOWERCASE
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
        composingText = ""
        updateSuggestions()
        super.onFinishInputView(finishingInput)
    }

    override fun onBindInput() {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        super.onBindInput()
    }

    override fun onUnbindInput() {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
        super.onUnbindInput()
    }

    override fun onDestroy() {
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
        aiJob?.cancel()
        store.clear()
        super.onDestroy()
    }

    private fun triggerAiSuggestion(mode: SuggestionMode) {
        val inputConnection = currentInputConnection ?: return

        val selectedText = inputConnection.getSelectedText(0)?.toString()
        val targetText = if (!selectedText.isNullOrBlank()) {
            selectedText
        } else {
            val before = inputConnection.getTextBeforeCursor(200, 0)?.toString() ?: ""
            before.substringAfterLast("\n").trim()
        }

        if (targetText.isBlank()) {
            Toast.makeText(this, "Type some text first to get suggestions", Toast.LENGTH_SHORT).show()
            return
        }

        aiJob?.cancel()
        aiJob = lifecycleScope.launch {
            aiIsLoading = true
            aiError = null
            aiResponseText = ""
            aiInputText = targetText
            aiSelectedMode = mode
            aiSuggestions = emptyList()
            activeSuggestionIndex = 0
            showAiPanel = true
            showTonesPanel = false

            val request = GeminiRequest(
                inputText = targetText,
                suggestionMode = mode,
                language = preferences?.language ?: "en-US",
                writingTone = WritingTone.DEFAULT
            )

            val result = geminiRepository.getSuggestion(request)

            when (result) {
                is ProviderResult.Success -> {
                    aiResponseText = result.data.improvedText
                    aiSuggestions = result.data.improvedSuggestions
                    aiLatencyMs = result.data.latencyMs
                }
                is ProviderResult.Failure -> {
                    aiError = result.exception.localizedMessage ?: "Failed to generate suggestions"
                }
            }
            aiIsLoading = false
        }
    }



    private fun saveStateForUndo(inputConnection: InputConnection) {
        val text = inputConnection.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString() ?: ""
        if (undoStack.size > 20) {
            undoStack.removeAt(0)
        }
        undoStack.add(text)
        redoStack.clear()
    }

    private fun performUndo(inputConnection: InputConnection) {
        if (undoStack.isEmpty()) return
        val currentText = inputConnection.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString() ?: ""
        val previousText = undoStack.removeAt(undoStack.lastIndex)
        redoStack.add(currentText)

        inputConnection.beginBatchEdit()
        inputConnection.performContextMenuAction(android.R.id.selectAll)
        inputConnection.commitText(previousText, 1)
        inputConnection.endBatchEdit()
    }

    private fun performRedo(inputConnection: InputConnection) {
        if (redoStack.isEmpty()) return
        val currentText = inputConnection.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString() ?: ""
        val nextText = redoStack.removeAt(redoStack.lastIndex)
        undoStack.add(currentText)

        inputConnection.beginBatchEdit()
        inputConnection.performContextMenuAction(android.R.id.selectAll)
        inputConnection.commitText(nextText, 1)
        inputConnection.endBatchEdit()
    }
}
