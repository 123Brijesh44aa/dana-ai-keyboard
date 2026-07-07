# Chapter 43: Layout Animations

## Purpose & Theory
Smooth animations improve the user experience by making transitions feel natural. In a keyboard, animations are used when opening the emoji picker, showing suggestions, or switching themes.

---

## Compose Animation APIs
Dana uses Compose's declarative animation APIs:
*   **`animateColorAsState`:** Smoothly transitions key backgrounds when switching themes:
    ```kotlin
    val containerColor by animateColorAsState(targetValue = theme.keyBackground)
    ```
*   **`AnimatedVisibility`:** Animates the appearance of the suggestions bar:
    ```kotlin
    AnimatedVisibility(visible = suggestions.isNotEmpty()) {
        SuggestionsBar(suggestions)
    }
    ```\n