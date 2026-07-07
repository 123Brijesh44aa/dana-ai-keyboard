# Dana AI Keyboard: Developer Documentation & Setup Guide

Dana is a production-quality, smart Android Input Method Editor (IME) keyboard that embeds Google Gemini cloud models to provide writing assistance, spelling correction, grammar polish, and tone modifications natively inside any Android application.

---

## 🏛️ Architecture Overview

Dana is built following **Clean Architecture** and **SOLID** principles, organized into distinct modular layers to isolate domain logic, local data storage, remote networking interfaces, and Jetpack Compose IME views.

```mermaid
graph TD
    UI[Jetpack Compose Keyboard View] -->|Events| IMS[DanaInputMethodService]
    IMS -->|Preferences Flow| SettingsRepo[SettingsRepository]
    IMS -->|CRUD History Flow| HistoryRepo[SuggestionHistoryRepository]
    IMS -->|Request Query| GeminiRepo[GeminiRepository]
    
    GeminiRepo -->|Wraps Cooldowns/Fallbacks| GeminiProvider[GeminiProvider]
    GeminiProvider -->|Query Cache / Retrofit API| CloudAPI[Google Gemini Developer API]
```

### 📂 Directory Folder Structure

```
com.bm.dana/
│
├── core/                         # Shared core business structures
│   ├── data/
│   │   ├── local/
│   │   │   ├── db/               # Room DB entities, DAOs, Migrations
│   │   │   └── datastore/        # Preferences DataStore serialization
│   │   └── repository/           # Repository concrete implementations
│   ├── di/                       # Hilt dependency injection modules
│   └── domain/
│       ├── model/                # Clean domain models
│       └── repository/           # Repository abstract interfaces
│
├── feature/                      # User-facing feature modules
│   ├── about/                    # About screen (with Developer Easter Egg)
│   ├── ai/                       # AI networking adapters, providers, and prompt configurations
│   ├── clipboard/                # Keyboard clipboard item manager
│   ├── dev/                      # Diagnostics statistics screen
│   ├── history/                  # Searchable Suggestion History logs
│   ├── home/                     # App settings landing launcher dashboard
│   ├── keyboard/                 # IME status checker screens
│   └── settings/                 # Searchable Sectioned Settings dashboard
│
├── keyboard/                     # Android Service IME controllers
│   └── DanaInputMethodService.kt # Root IME Service handling cursor and input highlights
│
└── MainActivity.kt               # Entrypoint settings launcher Activity
```

---

## 🛠️ Developer Setup & Deployment

Follow these steps to compile and install Dana on a connected testing device or emulator:

### Prerequisites
*   Android Studio Ladybug (or newer)
*   Java JDK 17+
*   Android SDK 34+
*   A connected device with USB Debugging enabled

### Build Commands
Compile and check syntax errors:
```bash
./gradlew compileDebugKotlin
```

Install the debug APK package on the default connected device:
```bash
./gradlew installDebug
```

---

## 🔑 How to Add Google Gemini API Key

To enable AI writing tones, spelling fixes, and grammar completions, configure your Gemini credentials:
1.  Go to the [Google AI Studio](https://aistudio.google.com/) and create a developer API Key.
2.  Launch the **Dana Keyboard** launcher application from your phone's app drawer.
3.  Go to **Settings** -> **Gemini API Key**.
4.  Paste your API Key and tap **Save Key**. The app will test connection credentials instantly to verify access.

---

## 🔄 How Model Fallback & Caching Work

### Automatic Model Fallback
Dana uses ONLY official Google Gemini models in a priority-ordered failover list:
1.  `gemini-2.5-flash`
2.  `gemini-3.5-flash`
3.  `gemini-3-flash`
4.  `gemini-3.1-flash-lite`
5.  `gemini-2.5-flash-lite`
6.  `gemini-2-flash`
7.  `gemini-2-flash-lite`

If the primary model returns a HTTP `429` (Rate Limited) or HTTP `5xx` (Internal server issue), the networking layer automatically:
*   Marks the active model on a **10-minute cooldown**.
*   Switches to the next candidate model in the chain.
*   Retries the request seamlessly, without throwing crashes or interrupting the user.

### LRU Local Query Caching
To optimize network bandwidth and battery efficiency:
*   A thread-safe **LRU Cache** holds up to 20 query results.
*   Entries expire automatically after **5 minutes** (TTL).
*   Requests matching identical text, language dialect, and tone mode are resolved from the cache instantly with 0ms latency.

---

## ❓ Troubleshooting Guide

#### 1. Keyboard does not show suggestions
*   **Verify API Key:** Ensure your API key is correctly configured and saved under Settings.
*   **Check internet connection:** Make sure your device has active Wi-Fi or mobile data access.
*   **Disabled Status:** Ensure Dana is enabled and chosen as your active keyboard layout under system keyboard settings.

#### 2. The app crashes when launching the keyboard
*   **Integrity Hash Error:** If you migrated from a previous build, clear application storage or re-install the APK to allow the Room database schema (version 4) to clean rebuild.
