# Chapter 20: Use Cases & Business Rules

## Purpose & Theory
A **Use Case** (also called an Interactor) represents a single, focused business rule. It sits between the Repository and the ViewModel/Presenter.
Rather than calling the repository directly, the ViewModel invokes the Use Case to process input data.

---

## When to use Use Cases
*   **Complex validation:** For example, checking if an API key starts with the correct prefix, fits length requirements, and does not contain special characters before saving.
*   **Multiple repositories orchestration:** If a single action requires reading from preferences, fetching from network, and saving to log database, we bundle this inside a Use Case.

In Dana, simple actions write directly to repositories to minimize boilerplate code, but we abstract complex logic (like suggestions fallbacks) inside provider classes.\n