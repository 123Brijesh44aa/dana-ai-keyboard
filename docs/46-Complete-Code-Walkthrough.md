# Chapter 46: End-to-End Keyboard Code Walkthrough

This walkthrough traces the execution path from the moment the keyboard launches until a suggestion is applied.

---

## 🎬 Step 1: Keyboard Initialization
1.  The Android system IMM binds and launches `DanaInputMethodService`.
2.  `DanaInputMethodService.onCreate()` runs:
    *   Initiates DI dependencies injection (Hilt).
    *   Loads the 10,000-word trie list asynchronously on `Dispatchers.IO`.
3.  `onCreateInputView()` is called:
    *   Mounts `ComposeView` into the keyboard window.
    *   Mounts `DanaKeyboardView`.

---

## ⌨️ Step 2: User Types a Word
1.  The user taps the letter `H` on the keyboard.
2.  `KeyButton` registers a pointer touch gesture.
3.  Calls the key action callback: `onKeyAction(KeyType.Character("h"))`.
4.  `handleKeyAction` inside the service executes:
    *   Appends `"h"` to `composingText`.
    *   Calls `inputConnection.commitText("h", 1)` to send the letter to the host application.
    *   Calls `updateSuggestions()`.
5.  `updateSuggestions()` queries the `AutocompleteTrie` with the prefix `"h"`.
6.  The Trie returns predictions (e.g. `["he", "hello", "here"]`) and updates `localSuggestions` state.
7.  Compose recomposes the suggestion bar in `DanaKeyboardView`, displaying the suggestions.

---

## 🤖 Step 3: Triggering AI suggestion
1.  The user taps the "AI Assistant" button: `onKeyAction(KeyType.ToggleTonesPanel)`.
2.  The keyboard displays the Tones selection panel.
3.  The user selects "Casual": `onKeyAction(KeyType.TriggerSuggestion(SuggestionMode.CASUAL))`.
4.  The service:
    *   Fetches the current text from the host application using `inputConnection.getExtractedText()`.
    *   Builds the system prompt matching the "Casual" tone.
    *   Launches `geminiRepository.generateContent(...)`.
5.  `GeminiProvider` checks the cache. On a cache miss, it calls `GeminiApiService`:
    *   OkHttp executes the API request to `gemini-2.5-flash`.
    *   If it fails (quota/network), it retries automatically with `gemini-2.5-pro` (fallback).
    *   Parses the JSON response into a list of suggestions.
6.  The service updates `aiSuggestions` state.
7.  `DanaKeyboardView` recomposes to display the suggestions comparison screen.

---

## 💾 Step 4: Applying Suggestion & Saving History
1.  The user taps the "Replace" button: `onKeyAction(KeyType.ApplySuggestion(...))`.
2.  The service:
    *   Replaces the text in the host app using `inputConnection.commitText(improvedText, 1)`.
    *   Launches a background job to save the action: `historyRepository.insertHistoryItem(item)`.
3.  Room inserts the transaction into the SQLite history log table.
4.  The suggestions dashboard closes, and the standard keyboard layout is restored.\n