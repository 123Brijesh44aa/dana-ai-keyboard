# Chapter 00: Project Overview & Scope

## Purpose & Theory
In modern mobile development, the virtual keyboard (Input Method Editor or IME) is the primary user interaction interface. The **Dana Keyboard** project is a production-grade, state-of-the-art Android virtual keyboard that merges standard offline keyboard typing with cloud-based Large Language Model (LLM) intelligence.
Rather than acting as a simple utility, Dana acts as an active writing assistant capable of auto-correction, grammar optimization, style reformatting (Tones panel), local dictionary autocomplete, and persistent clipboard pinning.

---

## Real-World Analogy
Think of a traditional keyboard as a **typewriter**. It stamps letters onto paper exactly as you press them. It does not think, correct, or assist.
Dana is a **professional editor sitting next to you**. As you write notes, they review your grammar, suggest corrections in real-time, change the tone of your message if you are writing to a boss versus a friend, and keep a drawer of frequently used templates (clipboard pins) ready to stick on the paper.

---

## How Android Works Internally (IME Lifecycle Architecture)
At the Android OS level, an Input Method Editor is not a standard application. It is a long-running background `Service` declared with the permission `android.permission.BIND_INPUT_METHOD`.
The Android **Input Method Manager (IMM)** acts as an OS-level broker. When a user taps a text input field (like a chat box in WhatsApp or search bar in Chrome), the IMM opens a binder IPC channel to the active IME service. The IME service creates a window, displays the keyboard UI, intercepts touches, and sends text commands back to the active input field using an `InputConnection` binder interface.

```
+--------------------+            +------------------------+
|  Android OS (IMM)  |<---------->| Active Host App Editor |
+--------------------+            +------------------------+
          ^
          | (IPC Binder InputConnection Channel)
          v
+-----------------------------+
| DanaInputMethodService (IME)|
+-----------------------------+
```

---

## How This Project Implements It
Dana is constructed around a clean separation between:
1.  **The Keyboard Engine Service:** Intercepts hardware-level events and communicates text inputs to target editors. Implemented in [DanaInputMethodService.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/keyboard/DanaInputMethodService.kt).
2.  **The Keyboard Jetpack Compose View:** A custom Compose interface mapping layout rows, key animations, and subpanels. Implemented in [DanaKeyboardView.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/keyboard/ui/DanaKeyboardView.kt).
3.  **The Main Settings Dashboard:** A standard Jetpack Compose application for customizing preferences and history logs. Implemented in [MainActivity.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/MainActivity.kt).

---

## Technical Stack & Decisional Rationale
*   **Kotlin:** Chosen for modern safety features (null-safety, smart-casting) and direct integration with asynchronous Coroutines.
*   **Jetpack Compose:** Eliminates XML layouts, replacing them with declarative state-driven nodes. This is especially vital for custom keyboard views where layout rows must morph dynamically (e.g., QWERTY -> Emoji grid -> Clipboard list).
*   **Dagger Hilt:** Ensures compile-time safe dependency injection.
*   **Room Database:** Local SQLite abstraction for storing suggestion histories.
*   **DataStore Preferences:** Replaces SharedPreferences with transactional, non-blocking disk writes.
*   **Gemini API SDK:** Leverages Google's lightweight `gemini-2.5-flash` model for real-time text style modifications.

---

## Common Bugs & Debugging Techniques
*   **White-on-White Text Popups:** A common bug in custom keyboards where keys preview popups render text matching their background color, causing invisible characters.
    *   *Fix:* Explicitly bind `color = MaterialTheme.colorScheme.primary` inside the key preview text popup layouts.
*   **Keyboard Sizing Overlays:** Standard apps cover screen content if the keyboard height is hardcoded incorrectly.
    *   *Fix:* Declare root layouts wrapping Compose views with `ViewGroup.LayoutParams.MATCH_PARENT` / `ViewGroup.LayoutParams.WRAP_CONTENT` inside the service initialization.

---

## Interview Questions & Review
1.  *What makes an IME service unique compared to a standard Android Activity?*
    *   **Answer:** An IME service has no standard Activity window; it runs continuously in the background and is bound by the system IMM. It communicates text states via an `InputConnection` IPC channel, rather than local intent passing.
2.  *Why use a local database for history if the suggestions come from the cloud?*
    *   **Answer:** Local persistence (Room) allows the user to inspect historical recommendations offline, bookmark favorites, and do cache checks to avoid redundant cloud lookups.

---

## Exercises & Quizzes
*   **Quiz:** If the user sets keyboard opacity to 50% and the host application screen shows black underneath, what is missing?
    *   *Answer:* The IME window format needs to be set to `PixelFormat.TRANSLUCENT` with a `ColorDrawable(Color.TRANSPARENT)` background.
*   **Exercise:** Locate `DanaInputMethodService.kt` and inspect how `composeView` is added to the system window.\n