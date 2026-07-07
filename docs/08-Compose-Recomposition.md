# Chapter 08: Compose Recomposition Deep Dive

## Purpose & Theory
**Recomposition** is the process where Jetpack Compose re-executes Composable functions when their inputs change. 
To keep rendering fast (60fps to 120fps), Compose uses **smart recomposition**: it only updates the specific parts of the layout tree that changed, skipping unmodified Composables.

---

## Stability: Stable vs. Immutable
The Compose compiler checks whether parameters passed to a Composable are **stable** to decide if it can skip recomposing them.
*   **Stable:** Mutable types that notify Compose when they change (e.g., Compose `MutableState`).
*   **Immutable:** Types where all properties are immutable (`val`) and can never change (e.g., standard data classes).
*   **Unstable:** Types containing mutable properties (`var`) or third-party collections (like standard Java/Kotlin Lists).

If a Composable takes an unstable parameter (like `List<String>`), the compiler cannot guarantee it hasn't changed. Therefore, it **recomposes every time**, even if the list content is the same.

---

## Optimizing Lists with `@Stable` & Kotlin Collections
To prevent unnecessary recompositions when displaying list elements in our keyboard suggestions bar:
1.  Wrap collections in a stable wrapper class:
    ```kotlin
    @Immutable
    data class SuggestionsList(val items: List<String>)
    ```
2.  Or use Kotlin's Immutable Collections library (`PersistentList`).

---

## Best Practices
*   Use `key` inside loops to help the compiler track item additions and deletions:
    ```kotlin
    Row {
        items.forEach { item ->
            key(item.id) {
                ItemWidget(item)
            }
        }
    }
    ```
*   Avoid performing expensive calculations inside Composables. Instead, compute them in ViewModels or wrap them in `remember`.

---

## Exercises
*   Open [DanaKeyboardView.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/keyboard/ui/DanaKeyboardView.kt) and locate the `localSuggestions` loop. Check if adding a `key` tag improves rendering efficiency.\n