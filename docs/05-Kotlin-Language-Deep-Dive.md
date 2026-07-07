# Chapter 05: Kotlin Language Deep Dive

## Purpose & Scope
This chapter covers the Kotlin constructs used to build the Dana Keyboard application. If you are transitioning from Java, this guide highlights the core differences and advantages of modern Kotlin.

---

## 1. Class Structures & Declarations

### Data Classes
In Java, a model class requires boilerplate getters, setters, `equals()`, `hashCode()`, and `toString()`. Kotlin’s `data class` generates these automatically:
```kotlin
data class SuggestionHistory(
    val id: Long = 0L,
    val originalText: String,
    val improvedText: String,
    val timestamp: Long
)
```
*   **`copy()` function:** Allows copying an immutable object while modifying specific properties:
    ```kotlin
    val updated = original.copy(improvedText = "New suggestion")
    ```

### Sealed Classes
Sealed classes represent restricted class hierarchies. Unlike an enum, subclasses of a sealed class can have multiple instances and hold custom state:
```kotlin
sealed class KeyType {
    data class Character(val char: String) : KeyType()
    object Shift : KeyType()
    data class LocalSuggestion(val text: String) : KeyType()
}
```
In a `when` expression, the compiler forces you to handle all subclasses exhaustively:
```kotlin
when (keyType) {
    is KeyType.Character -> // Handle character
    is KeyType.Shift -> // Handle shift
    is KeyType.LocalSuggestion -> // Handle suggestion
} // No 'else' branch is required because it's exhaustive!
```

---

## 2. Delegation (`by` keyword)
Delegation shifts property access control to helper objects. In Jetpack Compose, we use delegation to bind State properties:
```kotlin
var isSymbolMode by mutableStateOf(false)
```
This intercepts reads/writes so that the Compose compiler can track state updates and trigger UI recompositions.

---

## 3. Extension Functions
Extension functions allow you to add new methods to existing classes (even final SDK classes) without inheriting from them:
```kotlin
fun String.isValidApiKey(): Boolean {
    return this.startsWith("AIzaSy") && this.length == 39
}
```
This is compiled to a static utility helper internally, maintaining high execution speed.

---

## 4. Scope Functions (`let`, `apply`, `run`, `also`, `with`)
Scope functions execute a block of code within the context of an object.

| Function | Context Object (`this` or `it`) | Return Value | Common Use Case |
|---|---|---|---|
| `let` | `it` | Block result | Null checks & mappings |
| `apply` | `this` | Context object | Configuring object properties |
| `also` | `it` | Context object | Logging / Side effects |
| `run` | `this` | Block result | Calculations & executions |

```kotlin
// Example 'apply' in Dana
val intent = Intent(this, MainActivity::class.java).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
```

---

## 5. Null Safety & Smart Casting
Kotlin eliminates `NullPointerException` (NPE) bugs at compile time:
```kotlin
var name: String = "Dana" // Cannot be null
var error: String? = null // Can be null

// Safe call operator
val len = error?.length

// Elvis operator (fallback default)
val message = error ?: "No error occurred"
```

---

## Exercises & Quiz
1.  *What is the difference between `val` and `const val`?*
    *   **Answer:** `val` is read-only at runtime, whereas `const val` is a compile-time constant.
2.  *Write a Kotlin extension function on Int to convert milliseconds into a readable second string (e.g. `1000.toSeconds() -> "1.0s"`).*\n