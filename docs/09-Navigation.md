# Chapter 09: Jetpack Compose Navigation

## Purpose & Architecture
Modern Android applications use a single-activity architecture, where a main `MainActivity` mounts different screens dynamically.
Jetpack Compose Navigation uses a **Navigation Host** (`NavHost`) and a **Navigation Controller** (`NavController`) to manage screen transitions.

---

## Flow of Screen Routes in Dana
Let's inspect [MainActivity.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/MainActivity.kt) and trace how the app routes between pages:

```kotlin
val navController = rememberNavController()
NavHost(
    navController = navController,
    startDestination = "home"
) {
    composable("home") {
        HomeScreen(
            onNavigateToSettings = { navController.navigate("settings") },
            onNavigateToHistory = { navController.navigate("history") }
        )
    }
    composable("settings") {
        SettingsScreen()
    }
    composable("history") {
        HistoryScreen()
    }
}
```

---

## Safe Argument Passing
To pass arguments securely between screens:
```kotlin
navController.navigate("details/42")

// In NavGraph builder
composable("details/{itemId}") { backStackEntry ->
    val id = backStackEntry.arguments?.getString("itemId")
    DetailsScreen(id)
}
```

---

## Common Bugs: Double Navigation Click
Tapping a button twice quickly can push the same route onto the backstack twice, causing navigation crashes.
*   *Fix:* Use check parameters when pushing destinations:
    ```kotlin
    navController.navigate("settings") {
        launchSingleTop = true
    }
    ```\n