# Chapter 38: Core Performance Optimization

## Purpose & Theory
Virtual keyboards must be highly responsive. Tapping a key should render the character on the screen instantly (typically in under 8 milliseconds). Any lag or frame drops can disrupt the typing experience.

---

## Performance Optimizations in Dana
1.  **Asynchronous Dictionary Loading:** Pre-loads the 10,000-word trie list on a background worker thread (`Dispatchers.IO`), keeping the keyboard startup time under 100 milliseconds.
2.  **Optimized Modifiers in Compose:** Reuses modifiers and avoids allocating new modifier objects inside recomposition loops.
3.  **Preventing Recomposition in Lists:** Marks suggestions items list parameters as `@Stable` so the Compose compiler can skip recomposition when inputs are unchanged.\n