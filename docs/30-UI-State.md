# Chapter 30: UI State Modeling

## Purpose & Theory
To avoid invalid UI states (such as showing a loading spinner, an error message, and a content list at the same time), we model the screen state using a single immutable class or a sealed hierarchy.

---

## Sealed State Hierarchy Example
A clean way to model screen loading states is:

```kotlin
sealed class ScreenState {
    object Loading : ScreenState()
    data class Success(val items: List<String>) : ScreenState()
    data class Error(val message: String) : ScreenState()
}
```

In the Composable, we render the UI using an exhaustive `when` check:
```kotlin
@Composable
fun DataScreen(state: ScreenState) {
    when (state) {
        is ScreenState.Loading -> ShowSpinner()
        is ScreenState.Success -> ShowList(state.items)
        is ScreenState.Error -> ShowError(state.message)
    }
}
```
This guarantees the UI only displays one state at a time.\n