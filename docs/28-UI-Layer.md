# Chapter 28: Presentation & UI Layer

## Purpose & Theory
The Presentation/UI layer displays data on the screen and captures user inputs.
Modern Android development uses a **declarative, reactive UI model**: instead of manually modifying layouts, the UI observes a state stream and updates automatically.

---

## Presentation Components in Dana
*   **The Service Component:** Implemented in `DanaInputMethodService.kt`, intercepts typing events and manages keyboard states.
*   **The Views:** Composables like `DanaKeyboardView.kt` and `HomeScreen.kt` that render layouts.
*   **The State Holders:** ViewModels that manage screen-specific states.\n