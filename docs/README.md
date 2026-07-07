# Dana Keyboard Technical Documentation Portal

Welcome to the official developer documentation library for the **Dana Keyboard** project. This documentation functions as a comprehensive technical textbook (covering over 50 chapters) designed to teach modern Android development, Jetpack Compose, Kotlin, custom Input Method Editors (IMEs), dependency injection, Clean Architecture, and AI integrations (Gemini).

---

## 🗺️ Documentation Roadmap

Below is the complete index of chapters included in this library. Click on any file path to open the corresponding chapter.

### 🏛️ Part 1: Project Overview & Architecture
*   **[Chapter 00: Project Overview](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/00-Project-Overview.md)**
    *   Scope of the keyboard, core AI capabilities, UI customizability, and target experience.
*   **[Chapter 01: Project Architecture Overview](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/01-Project-Architecture.md)**
    *   Package design, features modular layout, boundaries, and components mapping.
*   **[Chapter 02: Clean Architecture](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/02-Clean-Architecture.md)**
    *   Domain, Data, and Presentation layers separation. Data models and business entity conversions.
*   **[Chapter 03: MVVM Pattern](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/03-MVVM.md)**
    *   Model-View-ViewModel design. State flow boundaries, unidirectional data flow (UDF), and lifecycle.
*   **[Chapter 04: Dependency Injection with Dagger Hilt](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/04-Dependency-Injection-Hilt.md)**
    *   Why DI exists, Hilt annotations, component hierarchies, scoped bindings, and modules.

### 💻 Part 2: Language Deep Dives
*   **[Chapter 05: Kotlin Language Deep Dive](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/05-Kotlin-Language-Deep-Dive.md)**
    *   Classes, sealed hierarchies, delegates, extension functions, scope helpers, generics, and coroutines.

### 🎨 Part 3: Jetpack Compose & UI Construction
*   **[Chapter 06: Jetpack Compose Fundamentals](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/06-Jetpack-Compose-Fundamentals.md)**
    *   Declarative UI, Composition, layout nodes, and layout passes.
*   **[Chapter 07: Compose State Management](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/07-Compose-State-Management.md)**
    *   `remember`, `rememberSaveable`, `mutableStateOf`, `derivedStateOf`, and state hoisting.
*   **[Chapter 08: Compose Recomposition Deep Dive](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/08-Compose-Recomposition.md)**
    *   Smart recompositions, compiler stability, `@Stable`/`@Immutable`, and performance optimization.
*   **[Chapter 09: Jetpack Compose Navigation](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/09-Navigation.md)**
    *   Navigation graphs, passing arguments, and Compose Destinations routing.

### ⌨️ Part 4: Android Input Method Editor (IME) Engine
*   **[Chapter 10: Keyboard IME System Lifecycle](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/10-Keyboard-IME.md)**
    *   How Android registers custom IMEs, window layouts, and configuration switches.
*   **[Chapter 11: InputMethodService Framework](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/11-InputMethodService.md)**
    *   Creating, mounting, and destroying lifecycle components inside `InputMethodService`.
*   **[Chapter 12: InputConnection Communications](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/12-InputConnection.md)**
    *   IPC communications, reading text, inserting characters, deleting selections, and cursor modes.
*   **[Chapter 13: Jetpack Compose inside IME Window](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/13-Compose-Inside-IME.md)**
    *   Mounting Compose views inside window layers, lifecycle registry propagation, and window sizing.

### 🤖 Part 5: Artificial Intelligence & Suggestions
*   **[Chapter 14: Gemini API Core Integration](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/14-Gemini-Integration.md)**
    *   Google Generative AI SDK, structuring suggestions requests.
*   **[Chapter 15: Gemini Model Fallback Strategy](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/15-Gemini-Model-Fallback.md)**
    *   Failover loops between `gemini-2.5-flash` and `gemini-2.5-pro` on network or quota rate failures.
*   **[Chapter 16: Prompt Engineering System](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/16-Prompt-Engineering.md)**
    *   Instructions builders, dynamic tones styling (Grammar, Professional, Casual, Academic).

### ⚡ Part 6: Reactive Streaming & Concurrency
*   **[Chapter 17: Kotlin Coroutines Architecture](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/17-Coroutines.md)**
    *   Dispatchers, CoroutineScopes, Job trees, and Structured Concurrency.
*   **[Chapter 18: Kotlin Flows & Reactive Streams](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/18-Flows.md)**
    *   Cold Flows, hot StateFlow/SharedFlow, collection collectors, and lifecycle operators.

### 💾 Part 7: Data Management & Networking
*   **[Chapter 19: Repository Pattern](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/19-Repository-Pattern.md)**
    *   Data source abstraction, mapping database entities, and mock providers.
*   **[Chapter 20: Use Cases & Business Rules](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/20-UseCases.md)**
    *   Encapsulating unit behaviors, validation logic, and view model cleanups.
*   **[Chapter 21: Room Local Database](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/21-Room-Database.md)**
    *   SQLite queries, schema definitions, indices, and database version migration strategy.
*   **[Chapter 22: DataStore Settings Storage](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/22-DataStore.md)**
    *   Protobuf Preferences DataStore, reading settings streams, and writing properties.
*   **[Chapter 23: Encrypted API Key Storage](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/23-Secure-API-Key-Storage.md)**
    *   Android Keystore, EncryptedSharedPreferences, and runtime API key configuration.
*   **[Chapter 24: Core Network Architecture](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/24-Network-Layer.md)**
    *   Network state monitoring, interceptors, and error boundaries.
*   **[Chapter 25: Retrofit API Client](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/25-Retrofit.md)**
    *   Interfaced HTTP requests mappings, adapters, and coroutine execution models.
*   **[Chapter 26: OkHttp Client & Interceptors](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/26-OkHttp.md)**
    *   Logging headers, HTTP cache management, timeouts, and network interception.
*   **[Chapter 27: Kotlin Serialization](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/27-Kotlin-Serialization.md)**
    *   JSON encoders, dynamic polymorphism, and transient mappings.

### 📊 Part 8: State Management & UI Presentation
*   **[Chapter 28: Presentation & UI Layer](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/28-UI-Layer.md)**
    *   Architecture layers boundaries, UI thread decoupling, and layout builders.
*   **[Chapter 29: ViewModels & State Holders](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/settings/SettingsViewModel.kt)**
    *   Scope handling, ViewModelFactory mapping, and UI updates emitter structures.
*   **[Chapter 30: UI State Modeling](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/30-UI-State.md)**
    *   Modeling sealed UI state containers (Loading, Success, Error).
*   **[Chapter 31: Keyboard Panel States](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/31-Keyboard-State.md)**
    *   Orchestrating layout visibility for subpanels (Emoji, Clipboard, AI Tones).
*   **[Chapter 32: Autocomplete Suggestion Engine](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/32-Suggestion-Engine.md)**
    *   Trie search tree prefixes database mapping offline.
*   **[Chapter 33: Memory & Disk Caching System](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/33-Caching.md)**
    *   LRU Cache, TTL validation, and database logs cleanups.
*   **[Chapter 34: History Logs System](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/34-History-System.md)**
    *   Room persistence mappings, history dashboard, and favorites indicators.
*   **[Chapter 35: Suggestion Streaming API](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/35-Streaming.md)**
    *   Real-time streams processing and suggestions updates.
*   **[Chapter 36: Error Handling Architecture](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/36-Error-Handling.md)**
    *   Catching Exceptions, UI alerts mapping, and network recoverability.
*   **[Chapter 37: Logging & Diagnostic Diagnostics](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/37-Logging.md)**
    *   Developer tools logger framework, logging analytics, and diagnostics page.

### ⚡ Part 9: Polish, Performance & Production Readiness
*   **[Chapter 38: Core Performance Optimization](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/38-Performance.md)**
    *   Recomposition profiling, minimizing allocations, and startup timing metrics.
*   **[Chapter 39: Memory Leak Optimization](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/39-Memory-Optimization.md)**
    *   Leaked context blocks, weak references, and GC sweeps allocations.
*   **[Chapter 40: Battery & CPU Optimization](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/40-Battery-Optimization.md)**
    *   Background coroutines sleep timers, resource releases, and CPU efficiency.
*   **[Chapter 41: Security & Sandboxing Architecture](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/41-Security.md)**
    *   IME security boundaries, keystore encryption, and network security.
*   **[Chapter 42: Accessibility & TalkBack](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/42-Accessibility.md)**
    *   Semantics content descriptions, TalkBack support, and accessibility navigation.
*   **[Chapter 43: Layout Animations](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/43-Animations.md)**
    *   Jetpack Compose animated visibilities, color transitions, and selection scaling.
*   **[Chapter 44: Testing Suite Architecture](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/44-Testing.md)**
    *   Unit tests configurations, coroutines testing dispatchers, and mock API assertions.
*   **[Chapter 45: Folder & Package Directory Layout](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/45-Folder-Structure.md)**
    *   Physical layout map of modular package partitions.
*   **[Chapter 46: End-to-End Keyboard Code Walkthrough](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/46-Complete-Code-Walkthrough.md)**
    *   Sequence walkthrough trace from app launch to keyboard presses, Gemini API requests, model fallback, to UI updates.
*   **[Chapter 47: Interview Preparation Guide](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/47-Interview-Preparation.md)**
    *   Detailed modern Android, Jetpack Compose, and IME interview questionnaire.
*   **[Chapter 48: Android Architectural Best Practices](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/48-Best-Practices.md)**
    *   Industry-grade clean code architectures list.
*   **[Chapter 49: Common Pitfalls & Mistakes](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/49-Common-Mistakes.md)**
    *   Known developer bugs (white-on-white text, lifecycle crashes, leaking tasks).
*   **[Chapter 50: Technical Glossary](file:///run/media/brijesh/D/kotlin_projects/Dana/docs/50-Glossary.md)**
    *   Definition index of all keywords (IME, Trie, Flow, Composition, IPC).

---

## 📖 How to read this book
Each chapter contains theoretical principles, analogies, internal system details, code listings, common pitfalls, and interview preparation guides. Read sequentially for a complete deep dive, or skip directly to specific architectural sections (such as IME or Gemini Fallback) as reference guidelines.
