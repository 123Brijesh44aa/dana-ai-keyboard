# Chapter 32: Autocomplete Suggestion Engine

## Purpose & Theory
A high-quality keyboard must support real-time word autocomplete as the user types, running fully offline with sub-millisecond prefix lookup times.
Dana implements this using a **Trie (Prefix Tree)** memory structure preloaded with Google's 10,000 most common English words.

---

## Trie Search Tree Architecture
A Trie is an ordered tree data structure where keys are usually strings. Unlike a standard binary search tree, no node in the tree stores the key associated with that node. Instead, its position in the tree defines the key it represents:

```
                      (Root)
                     /   |   \
                   (a)  (h)  (t)
                   /     |     \
                 (p)    (e)    (h)
                 /       |      |
               (p)      (l)    (e) * [the]
               /         |
             (l)        (p) * [help]
             /
           (e) * [apple]
```

To query completions for `"he"`, we traverse to node `(e)` under `(h)`. We then perform a Depth-First Search (DFS) to find all children nodes representing complete words (like `[help]`), sorting them by their usage frequency.

---

## Project Integration Details
*   **Trie Implementation:** Implemented in [AutocompleteTrie.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/keyboard/prediction/AutocompleteTrie.kt).
*   **Dictionary Loader:** Loaded asynchronously inside `DanaInputMethodService.kt`:
    ```kotlin
    assets.open("google-10000-english.txt").bufferedReader().useLines { lines ->
        lines.forEachIndexed { index, word ->
            val frequency = 10000 - index // Top words get higher frequency
            autocompleteTrie.insert(word, frequency)
        }
    }
    ```\n