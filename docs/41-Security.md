# Chapter 41: Security & Sandboxing Architecture

## Purpose & Theory
Since a virtual keyboard has access to every keystroke (including passwords, credit card numbers, and private messages), it is a sensitive component. Operating systems apply strict security sandboxing to prevent keyboards from leaking data.

---

## IME Security Policies
*   **No Direct Process Access:** Keyboards run in a separate process, isolated from host applications.
*   **HTTPS Encryption:** All remote API calls (such as Gemini requests) are encrypted using Transport Layer Security (TLS).
*   **Encrypted Storage:** API keys are stored securely using the Android Keystore system.\n