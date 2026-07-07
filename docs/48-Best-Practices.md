# Chapter 48: Android Architectural Best Practices

## Clean Code & SOLID Principles
1.  **Single Responsibility Principle (SRP):** A class should have only one reason to change. For example, `AutocompleteTrie` only handles word prefix calculations; it does not read assets or update UI states directly.
2.  **Interface Segregation:** Abstraction layers (like repository interfaces) decouple our business logic from concrete frameworks (Room, Retrofit).
3.  **State Immutability:** Always keep UI State models immutable. Changes should emit a new state instance (using the `copy()` function) rather than modifying properties in-place.\n