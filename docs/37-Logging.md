# Chapter 37: Logging & Diagnostics

## Purpose & Theory
Logging provides critical visibility into the runtime behavior of production applications.
However, uncontrolled logging can expose sensitive user credentials or degrade performance.

---

## Project Diagnostics Framework
Dana features a dedicated Developer Tools menu [DevToolsScreen.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/dev/DevToolsScreen.kt) that displays:
*   Average response latency (ms).
*   API request counts and failure rates.
*   LRU Cache size and hit rates.

This diagnostics data is collected by an app-scoped manager class that records metrics during key operations.\n