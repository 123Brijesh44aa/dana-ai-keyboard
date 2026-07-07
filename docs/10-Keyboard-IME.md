# Chapter 10: Keyboard IME System Lifecycle

## Purpose & Theory
An **Input Method Editor (IME)** is a specialized application that allows users to input text. The Android OS manages active IMEs globally using the **Input Method Manager (IMM)**.

---

## IME Registry Lifecycle
Before a custom keyboard can be used, it must be registered with the Android OS:
1.  **Declaration:** The IME service is declared in `AndroidManifest.xml` under a `Service` tag with the permission `android.permission.BIND_INPUT_METHOD`.
2.  **Configuration Resource:** An XML resource configures input options (like standard settings activities):
    ```xml
    <input-method xmlns:android="http://schemas.android.com/apk/res/android"
        android:settingsActivity="com.bm.dana.MainActivity" />
    ```

---

## Inter-Process Communication (IPC) Brokerage
The host application (e.g. Google Chrome) and the IME (Dana) run in **separate OS processes**. The system IMM bridges them using IPC binders:

```
+------------------+                   +--------------------+
|  WhatsApp (App)  |                   |   Dana IME App     |
|  - Focused field |                   |   - Compose View   |
+--------++--------+                   +---------++---------+
         ||                                      ||
         || (IPC Binder Connection)              ||
         \/                                      \/
+-----------------------------------------------------------+
|               Android InputMethodManager (IMM)            |
+-----------------------------------------------------------+
```

When you type a key on Dana, the text is transmitted via IPC to the target app's input field.

---

## Exercises
*   Open the system settings on your device, locate the virtual keyboards menu, and verify if Dana is registered and enabled as a custom system keyboard.\n