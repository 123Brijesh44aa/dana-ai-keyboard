# Chapter 01: Project Architecture

## Purpose & Theory
Software architecture governs the structure of modules, files, and classes to ensure the codebase remains maintainable, testable, and scalable. Without a strict architectural framework, Android applications quickly degenerate into a "Massive Activity" anti-pattern, where logic, networking, database operations, and UI rendering are combined in a single file.

In this project, we implement a **Layered Clean Architecture** combined with the **MVVM (Model-View-ViewModel)** presentation pattern.

---

## Real-World Analogy
Think of the app's architecture as a **fine-dining restaurant**:
*   **The Waiter (ViewModel):** Interacts with the customer (View), takes orders (UI Events), and presents the final dish (UI State).
*   **The Kitchen Manager (Use Cases):** Decides *what* rules apply to the order (business rules, validation).
*   **The Chefs & Pantry (Repository & Data sources):** Fetch the ingredients from the local fridge (Room Database) or order fresh fish from the wholesale market (Gemini API / Web Service). The waiter does not care where the pantry gets the ingredients; they only care that the food is prepared correctly.

```
+-------------------------------------------------------------+
| Presentation Layer: Compose Views <==> ViewModels           |
+-------------------------------------------------------------+
                             ||  (UI State / Events)
                             \/
+-------------------------------------------------------------+
| Domain Layer: Use Cases, Repositories, Domain Models        |
+-------------------------------------------------------------+
                             ||  (Business Rules)
                             \/
+-------------------------------------------------------------+
| Data Layer: Room DB, DataStore, Retrofit Clients, Repos     |
+-------------------------------------------------------------+
```

---

## Architecture Mappings in Dana
The codebase is structured under the package root `com.bm.dana`:

1.  **`core/` (Shared Architectural Infrastructure):**
    *   **`data/`:** Room database schema ([DanaDatabase.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/db/DanaDatabase.kt)), local DataStore Preferences ([SettingsRepositoryImpl.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/datastore/SettingsRepositoryImpl.kt)).
    *   **`domain/`:** Business rules definitions ([SuggestionHistoryRepository.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/domain/repository/SuggestionHistoryRepository.kt)).
    *   **`di/`:** Dependency Injection modules ([AppModule.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/di/AppModule.kt)).
2.  **`feature/` (User Facing Screens and Modules):**
    *   **`keyboard/`:** The main keyboard service wrapper, layouts definitions, predictive autocomplete engine, and keyboard rendering views.
    *   **`history/`:** ViewModels and screens displaying previous suggestions.
    *   **`settings/`:** UI controls managing user preferences.
    *   **`dev/`:** Diagnostic analytics monitoring memory, caching, and model failure metrics.

---

## Decisional Advantages
*   **Decoupled Modules:** Changes in database queries (Room) or API endpoints do not impact the Compose UI layouts.
*   **Parallel Development:** One developer can construct the offline Trie predictive engine while another designs the settings screen layout.
*   **Ease of Mocking:** Business rules are easily tested by feeding mock repositories into ViewModels.

---

## Interview Questions & Review
1.  *What is the benefit of keeping the domain layer free of Android framework dependencies?*
    *   **Answer:** It ensures that our core business rules are plain Kotlin code, making them extremely fast to execute in JVM unit tests without needing simulated device environments (Robolectric) or hardware emulators.

---

## Exercises
*   Review the package structure inside `app/src/main/java/com/bm/dana/core` and map out the data source interfaces.\n