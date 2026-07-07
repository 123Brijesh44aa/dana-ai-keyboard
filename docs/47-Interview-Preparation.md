# Chapter 47: Interview Preparation Guide

This guide compiles common interview questions related to the technologies used in the Dana project.

---

## 1. Android Virtual Keyboard (IME) Development
*   **Q:** *How do you prevent a virtual keyboard from blocking the host app's input fields?*
    *   **A:** By declaring layouts wrapper measurements to wrap content (`ViewGroup.LayoutParams.WRAP_CONTENT`) instead of using hardcoded height constraints, allowing the host application window to adjust dynamically.
*   **Q:** *How do you secure text input inside a keyboard?*
    *   **A:** Never log typed keys in standard system logs. API key integrations should use secure network protocols (HTTPS), and local files containing sensitive data must be encrypted using the Android Keystore system.

---

## 2. Jetpack Compose
*   **Q:** *What is recomposition and how does Compose optimize it?*
    *   **A:** Recomposition is the process of re-executing Composables when state changes. Compose optimizes this by only updating parts of the node tree whose input parameters have changed, skipping unchanged branches (positional memoization).
*   **Q:** *Why is derivedStateOf used?*
    *   **A:** It buffers rapidly changing states (like scroll offsets) and only triggers recomposition when a calculated condition transitions between true and false, preventing redundant UI updates.\n