# Chapter 19: Repository Pattern

## Purpose & Theory
The **Repository Pattern** abstracts data sources behind a clean interface, presenting a unified data access contract to the rest of the application.
The UI and ViewModels do not need to know whether the data comes from a local SQL cache, file memory, or a remote web service.

```
                  +-----------------------+
                  |  ViewModel / Service  |
                  +-----------++----------+
                              ||
                              \/
               +--------------++-------------+
               | SuggestionHistoryRepository | (Domain Interface)
               +--------------++-------------+
                              ||
                              \/
               +--------------++-------------+
               |  Repository Implementation | (Data Layer)
               +-------++-------------++-----+
                       ||             ||
                       \/             \/
                 +-----++----+   +----++-----+
                 | Local DB  |   | Cloud API |
                 | (Room)    |   | (Gemini)  |
                 +-----------+   +-----------+
```

---

## Decisional Advantages
*   **Centralized Caching Rules:** If we decide to store API query results in a local database before returning them, we write that logic inside the repository implementation class. The ViewModel remains unchanged.
*   **Isolated testing:** ViewModels can be tested offline by providing a mock repository implementation.\n