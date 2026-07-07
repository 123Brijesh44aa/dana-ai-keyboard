# Chapter 45: Folder & Package Directory Layout

Here is the structural map of the Dana Keyboard codebase:

```
app/src/main/java/com/bm/dana/
│
├── core/                        # Shared Architectural Layers
│   ├── data/                    # Data sources implementations
│   │   ├── local/
│   │   │   ├── datastore/       # Preferences DataStore
│   │   │   └── db/              # Room SQLite database entities & DAOs
│   │   └── repository/          # Concrete Repository implementations
│   ├── domain/                  # Business Rules (Repositories interfaces, Models)
│   └── di/                      # Dependency Injection Modules (Dagger Hilt)
│
├── feature/                     # Feature-specific packages
│   ├── keyboard/                # Keyboard layouts, IME service, and Trie engine
│   ├── settings/                # Settings preference screens
│   ├── history/                 # Suggestions history log screens
│   └── dev/                     # Developer diagnostic stats screens
│
└── keyboard/                    # InputMethodService base declarations
```\n