# Chapter 31: Keyboard Panel States

## Purpose & Theory
A custom keyboard must support multiple layouts: the QWERTY keys layout, symbol rows, the emoji picker grid, the clipboard manager list, and the AI suggestions comparator.
Managing these layouts requires a robust UI state coordination system. If state transitions are not handled correctly, multiple panels might overlap or render in invalid layouts.

---

## State Coordination Flow
In Dana, the layout state is managed by properties inside the service class and exposed to the Compose tree as part of the `KeyboardUiState` wrapper:

```
                  +---------------------------+
                  |  DanaInputMethodService   | (Single source of truth)
                  +--++------++------++----++-+
                     ||      ||      ||    ||
                     \/      \/      \/    \/
                 [ Emoji ] [ Clip ] [ AI ] [ Tones ] (Mutually exclusive flags)
```

To ensure only one subpanel is visible at any time, activation actions reset all other flags:
```kotlin
is KeyType.EmojiPlaceholder -> {
    showEmojiPanel = !showEmojiPanel
    showClipboardPanel = false
    showTonesPanel = false
    showAiPanel = false
}
```

---

## Project Mappings
In [DanaKeyboardView.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/keyboard/ui/DanaKeyboardView.kt), layout branches are evaluated in order of priority:
```kotlin
Box(...) {
    if (uiState.showAiPanel && uiState.aiResponseText.isNotEmpty()) {
        AiComparisonPanel(...)
    } else if (uiState.showTonesPanel) {
        TonesPanel(...)
    } else if (uiState.showEmojiPanel) {
        EmojiPickerPanel(...)
    } else if (uiState.showClipboardPanel) {
        ClipboardPanel(...)
    } else {
        StandardKeyboardLayout(...) // QWERTY / Symbols rows
    }
}
```\n