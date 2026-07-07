# Chapter 23: Secure API Key Storage

## Purpose & Theory
Storing sensitive credentials (like Gemini API keys) in plain text inside config files or standard SharedPreferences makes them vulnerable to reverse engineering. Attackers can decompile the APK and steal the keys.

---

## Secure Vault (EncryptedSharedPreferences)
Dana uses **`EncryptedSharedPreferences`** backed by the **Android Keystore System**. This encrypts both keys and values automatically using hardware-backed cryptography:

```
+-----------------------------------------------------+
|                     Android App                     |
+--------------------------++-------------------------+
                           || (Write "api_key")
                           \/
+-----------------------------------------------------+
|              EncryptedSharedPreferences             |
|  - Encrypts keys using AES-SIV                      |
|  - Encrypts values using AES-GCM                    |
+--------------------------++-------------------------+
                           ||
                           \/
+-----------------------------------------------------+
|              Android Keystore System                |
|  - Manages AES master keys in hardware (TEE/SE)     |
+-----------------------------------------------------+
```

---

## Project Integration Details
Let's see how [ApiKeySettingsScreen.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/settings/ApiKeySettingsScreen.kt) accesses the keys:

```kotlin
val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
val securePrefs = EncryptedSharedPreferences.create(
    "secure_keys",
    masterKeyAlias,
    context,
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
)
```\n