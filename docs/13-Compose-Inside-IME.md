# Chapter 13: Jetpack Compose inside IME Window

## Purpose & Theory
Jetpack Compose was designed to run inside standard `Activity` containers. Mounting Compose inside an `InputMethodService` window requires manual configuration of lifecycle registries.
Compose needs a `LifecycleOwner`, `SavedStateRegistryOwner`, and `ViewModelStoreOwner` to manage state recompilation and store ViewModels.

---

## Project Implementation details
Let's view how [DanaInputMethodService.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/keyboard/DanaInputMethodService.kt) mounts Compose:

```kotlin
class DanaInputMethodService : InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
}
```

By implementing these interfaces, the service can notify the Compose compiler when the keyboard layout is paused, resumed, or destroyed:
```kotlin
override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(info, restarting)
    if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }
}
```

---

## Opacity & Background Translucency
To make the keyboard semi-transparent without showing a black silhouette behind it, the system window must support pixel translucency:
```kotlin
window?.window?.setFormat(PixelFormat.TRANSLUCENT)
window?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
```
This ensures the active application is drawn directly underneath the keyboard view.\n