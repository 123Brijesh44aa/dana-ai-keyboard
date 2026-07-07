# Chapter 12: InputConnection Communications

## Purpose & Theory
Since the virtual keyboard and the host application (like WhatsApp) run in separate processes, they cannot modify each other's memory directly. 
Android solves this via the **`InputConnection`** interface. The InputConnection is a binder-based IPC bridge that allows the keyboard to query and modify text inside the active focused editor.

---

## Core Operations

### 1. `commitText(text: CharSequence, newCursorPosition: Int)`
Inserts characters directly into the text field at the current cursor position:
```kotlin
inputConnection.commitText("hello", 1)
```

### 2. `deleteSurroundingText(beforeLength: Int, afterLength: Int)`
Deletes characters relative to the cursor. For example, backspace deletes 1 character *before* the cursor:
```kotlin
inputConnection.deleteSurroundingText(1, 0)
```

### 3. `getExtractedText(request: ExtractedTextRequest, flags: Int)`
Reads the entire block of text currently inside the editor field. Dana uses this to analyze text for AI optimization recommendations.

---

## Project Integration: Word Autocomplete replacement
When the user taps an autocomplete word suggestion, we replace the prefix they typed:
```kotlin
is KeyType.LocalSuggestion -> {
    // Delete typed letters of prefix word
    inputConnection.deleteSurroundingText(composingText.length, 0)
    // Commit the completed word with a trailing space
    inputConnection.commitText(keyAction.text + " ", 1)
}
```

---

## Interview Questions
*   *What is the difference between commitText() and setComposingText()?*
    *   **Answer:** `setComposingText()` inserts text with a temporary underline (composing state). Tapping space or calling `finishComposingText()` removes the underline, finalizing it. `commitText()` writes the characters permanently without an underline.\n