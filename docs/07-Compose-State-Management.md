# Chapter 07: Compose State Management

## State and Composition
A Composable function will only update when it is notified of a state change. The standard way to declare observable state is using `MutableState<T>`:
```kotlin
val count: MutableState<Int> = mutableStateOf(0)
```

---

## `remember` and `rememberSaveable`
*   **`remember { ... }`:** Stores a value in the Composition slot table during initial compilation. It survives recompositions, but is lost if the Composable is removed from the screen or on configuration changes (like screen rotation).
*   **`rememberSaveable { ... }`:** Automatically saves values in a `Bundle` structure, allowing state to survive activity recreation and screen rotations.

---

## `derivedStateOf` (Performance Optimization)
`derivedStateOf` is used to buffer rapidly changing states (like scroll positions) when you only need to update the UI based on a calculation:
```kotlin
val listState = rememberLazyListState()
// derivedStateOf ensures recomposition only occurs when the condition transitions between true and false
val showScrollToTopButton by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 0 }
}
```

---

## State Hoisting
State Hoisting is a pattern where state is moved up to make a Composable stateless and reusable:
*   State flows **down** as parameters.
*   Events flow **up** as lambdas.

```kotlin
// Stateful parent
@Composable
fun Parent() {
    var text by remember { mutableStateOf("") }
    StatelessTextField(text = text, onTextChange = { text = it })
}

// Stateless child
@Composable
fun StatelessTextField(text: String, onTextChange: (String) -> Unit) {
    OutlinedTextField(value = text, onValueChange = onTextChange)
}
```

---

## Common Bugs: Infinite Recomposition Loop
Declaring state changes directly in the body of a Composable function triggers an infinite recomposition loop:
```kotlin
@Composable
fun BadWidget() {
    var count by remember { mutableStateOf(0) }
    count++ // BAD! Triggers recomposition, which increments count again!
    Text("Count: $count")
}
```
*Fix:* State mutations must only happen inside side-effects (like `LaunchedEffect`) or user input event lambdas.\n