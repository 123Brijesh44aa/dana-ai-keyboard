# Chapter 42: Accessibility & TalkBack

## Purpose & Theory
Accessibility ensures that your application is usable by everyone, including users with visual or physical impairments. On Android, the **TalkBack** screen reader describes UI elements out loud as the user navigates.

---

## Semantics in Jetpack Compose
In Jetpack Compose, we define accessibility properties using the `semantics` modifier:

```kotlin
Box(
    modifier = modifier
        .semantics {
            this.contentDescription = when (keyType) {
                is KeyType.Character -> "Character key ${keyType.char}"
                KeyType.Backspace -> "Backspace delete key"
                KeyType.Space -> "Spacebar key"
                KeyType.Enter -> "Enter return key"
                else -> "Keyboard key"
            }
        }
)
```
This ensures TalkBack reads a description of the key (e.g., *"Spacebar key"*) instead of trying to pronounce character symbols.\n