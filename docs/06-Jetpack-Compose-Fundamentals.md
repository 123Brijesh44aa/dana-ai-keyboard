# Chapter 06: Jetpack Compose Fundamentals

## Declarative vs. Imperative UI
In the traditional Android XML system (Imperative UI), you query views using `findViewById` and modify their state directly:
```java
// Imperative Java
TextView text = findViewById(R.id.text);
text.setText("Hello World");
text.setVisibility(View.GONE);
```
In **Jetpack Compose (Declarative UI)**, the UI is a function of state:
```kotlin
// Declarative Kotlin
@Composable
fun Greeting(text: String, visible: Boolean) {
    if (visible) {
        Text(text = text)
    }
}
```
You don't edit views directly. When state changes, Compose re-executes the Composable functions with the new data.

---

## Compose Lifecycle Phases
Compose builds and updates the UI through three main phases:

```
1. Composition (What to show) => Executes Composables to build a Node Tree
         ||
         \/
2. Layout (Where to show)      => Measures and positions nodes on screen
         ||
         \/
3. Drawing (How to render)     => Draws pixels onto the screen canvas
```

---

## Composable Nodes & Modifiers
Modifiers configure a Composable’s layout, behavior, and appearance:
```kotlin
Box(
    modifier = Modifier
        .size(40.dp)
        .background(Color.Red)
        .clickable { /* Handle click */ }
)
```
*Note:* The order of modifiers matters. `.padding(10.dp).background(Color.Red)` draws a red background *inside* the padding. `.background(Color.Red).padding(10.dp)` draws a red background *around* the padding.

---

## Implementation in the Project
Every key button rendered on our keyboard layout is a `KeyButton` Composable:
```kotlin
@Composable
fun KeyButton(
    keyType: KeyType,
    containerColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (content != null) content()
    }
}
```

---

## Interview Questions
*   *Explain how the Compose Compiler tracks changes using positional memoization.*
    *   **Answer:** The compiler inserts slot tables inside the bytecode to remember the values of state parameters at specific structural positions. If parameters have not changed, Compose skips executing that Composable function.\n