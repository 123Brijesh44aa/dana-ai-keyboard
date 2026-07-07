# Chapter 49: Common Pitfalls & Mistakes

Here is a log of architectural bugs we fixed during this project:

---

## 1. Lifecycle Registry Transitions Crash
*   **Bug:** Tapping the system key to switch from Dana back to the default system keyboard caused a crash: `java.lang.IllegalStateException: State is 'DESTROYED' and cannot be moved to 'STARTED'`.
*   **Cause:** The service was trying to push lifecycle events (e.g. `ON_PAUSE`, `ON_START`) to a lifecycle registry that had already transitioned to a `DESTROYED` state.
*   **Fix:** Added checks before posting lifecycle events:
    ```kotlin
    if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }
    ```

---

## 2. White-on-White Text Popups
*   **Bug:** The key preview popups rendered white characters on a white background.
*   **Cause:** The popup container color did not adjust to theme changes, using the system default light background.
*   **Fix:** Explicitly set `color = MaterialTheme.colorScheme.primary` inside the popup Composable text node.\n