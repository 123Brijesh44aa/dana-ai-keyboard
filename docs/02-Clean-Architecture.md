# Chapter 02: Clean Architecture

## Purpose & Theory
**Clean Architecture** (popularized by Robert C. Martin) organizes software into concentric circles of dependencies, with one primary rule: **Dependencies must point inwards**. Inner circles have no knowledge of anything defined in outer circles.

```
       +---------------------------------------------+
       |                  DATA LAYER                 |
       |  (Retrofit, Room SQLite, Preferences DS)   |
       +----------------------++----------------------+
                              ||
                              \/
       +---------------------------------------------+
       |                 DOMAIN LAYER                |
       |  (Business Models, Repository Interfaces)    |
       +----------------------^^----------------------+
                              ||
                              || (Inward dependency rule)
       +----------------------++----------------------+
       |              PRESENTATION LAYER             |
       |    (Jetpack Compose, ViewModels, Services)   |
       +---------------------------------------------+
```

---

## The Three Core Layers

### 1. The Domain Layer (Core Business Rules)
This is the innermost layer. It is written in pure Kotlin and contains no knowledge of Retrofit, Room, or Android SDK classes.
*   **Domain Entities:** Pure Kotlin data classes (e.g., [SuggestionHistory.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/domain/model/SuggestionHistory.kt)).
*   **Repository Interfaces:** Interfaces defining data operations (e.g., [SuggestionHistoryRepository.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/domain/repository/SuggestionHistoryRepository.kt)).

### 2. The Data Layer (Storage & Communications)
This layer implements domain repository interfaces and communicates with database structures or API endpoints.
*   **Data Models:** Entities representing tables or networks (e.g., [SuggestionHistoryEntity.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/local/db/entity/SuggestionHistoryEntity.kt)).
*   **Data Sources:** Room DAOs and network APIs.
*   **Mappers:** Functions converting data models to domain models:
    ```kotlin
    fun SuggestionHistoryEntity.toDomain() = SuggestionHistory(id, originalText, improvedText, timestamp)
    ```

### 3. The Presentation Layer (User Interface)
Handles UI rendering and user interactions.
*   **UI Components:** Composables rendering keyboard buttons or lists.
*   **ViewModels:** Handles user actions and emits state streams.
*   **Services:** The Input Method Editor wrapper.

---

## How This Project Implements It
When the keyboard saves suggestion logs:
1.  **View** taps "Apply".
2.  **Service** ([DanaInputMethodService.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/keyboard/DanaInputMethodService.kt)) intercepts the event and calls the repository.
3.  **Repository Impl** ([SuggestionHistoryRepositoryImpl.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/data/repository/SuggestionHistoryRepositoryImpl.kt)) maps the domain entity into `SuggestionHistoryEntity`.
4.  **Room DAO** saves it into SQLite database.

---

## Advantages & Disadvantages
*   **Advantage:** Changing databases from SQLite to another storage format requires zero changes in our Presentation Layer.
*   **Disadvantage:** Boilerplate mapping classes are needed to convert models between boundaries.

---

## Interview Questions
*   *Why do we define repository interfaces in the domain layer but implement them in the data layer?*
    *   **Answer:** This is called **Dependency Inversion**. It allows the domain layer to set data contracts without depending on concrete frameworks, maintaining the inward-pointing dependency rule.\n