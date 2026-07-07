# Chapter 04: Dependency Injection with Dagger Hilt

## Purpose & Theory
**Dependency Injection (DI)** is a pattern where classes do not instantiate their dependencies. Instead, dependencies are provided by an external framework.
If class `A` instantiates class `B` directly using `val b = B()`, then class `A` is **tightly coupled** to class `B`. If `B` changes constructor parameters, `A` breaks. DI solves this.

Dagger Hilt is Google's opinionated DI library built on top of Dagger 2.

---

## Real-World Analogy
Think of DI as a **general contractor building a house**:
If the plumber needs a pipe, they do not leave the site and forge a copper pipe themselves. Instead, the general contractor delivers the exact pipe required directly to the plumber's workstation. The plumber only focuses on installing it.

---

## Hilt Core Annotations
*   **`@HiltAndroidApp`:** Initiates Dagger generation. Placed on our Application class: [DanaApplication.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/DanaApplication.kt).
*   **`@AndroidEntryPoint`:** Marks Android classes (like `MainActivity` or fragment components) for dependency injection.
*   **`@Inject`:** Marks constructors that Hilt should instantiate and inject.
*   **`@Module` & `@InstallIn`:** Declares configuration classes to provide dependencies for interfaces or third-party builders (like Retrofit).

---

## Hilt Modules Walkthrough in Dana
Let's inspect [AppModule.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/core/di/AppModule.kt):

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDanaDatabase(@ApplicationContext context: Context): DanaDatabase {
        return Room.databaseBuilder(
            context,
            DanaDatabase::class.java,
            "dana_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideSuggestionHistoryDao(db: DanaDatabase): SuggestionHistoryDao {
        return db.suggestionHistoryDao()
    }
}
```

Hilt handles the resolution order:
1.  Hilt generates the `DanaDatabase` instance using `provideDanaDatabase`.
2.  It injects that database instance into `provideSuggestionHistoryDao` to return the DAO.
3.  The DAO is injected into repository implementations.

---

## Common Mistakes & Troubleshooting
*   **"Cannot be provided without an @Inject constructor or an @Provides-annotated method"**
    *   *Cause:* You asked Hilt to inject a dependency (like an interface or third-party class) but forgot to explain *how* to build it inside a `@Module` file.
*   **Leaking Activity Context:** Injecting `@ActivityContext` inside a Singleton repository causes memory leaks. Always use `@ApplicationContext` for singletons.

---

## Exercises
*   Create a new module class `PredictionModule.kt` and use it to bind `AutocompleteTrie` to the keyboard dependencies graph.\n