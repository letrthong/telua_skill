<!--
  Copyright (C) 2026 letrthong@gmail.com
  Created & Maintained by: letrthong@gmail.com
  Generated & Refactored by: Gemini 3.6 Pro (Google DeepMind)
  Licensed under the Apache License, Version 2.0 (http://www.apache.org/licenses/LICENSE-2.0)
-->

# Singleton Pattern & Thread Safety Rules (singleton_thread_safety_rule.md)

This document defines mandatory standards for thread-safe Singleton pattern implementation and preventing Context memory leaks in Android Java development.

---

## 1. Core Rules

### Rule 1.1: Mandatory Thread-Safe Initialization
When creating a Singleton class, it **MUST** be thread-safe. Use either the **Bill Pugh Holder Pattern** (lazy, thread-safe, no synchronization overhead) or **Double-Checked Locking with `volatile`**.

### Rule 1.2: Absolute Prohibition of Non-Volatile Double-Checked Locking
If using Double-Checked Locking, the singleton instance variable **MUST** be declared with the `volatile` keyword to prevent instruction reordering bugs.

### Rule 1.3: Application Context Usage (Prevent Memory Leaks)
Singletons **MUST NOT** hold direct references to `Activity`, `Fragment`, or `View` Contexts. If a `Context` parameter is passed, store only `context.getApplicationContext()`.

### Rule 1.4: Unit Testability Hooks (`@VisibleForTesting`) & Prefer DI Over Singleton
* **Prefer Constructor Injection:** Avoid creating a `static` Singleton when a single shared instance can be managed and injected via Constructor Injection (e.g., from `Application` or a service entrypoint).
* **Mandatory Test Reset Hook:** Whenever a `static` Singleton is required, provide a **package-private** `@VisibleForTesting static void resetForTesting()` method so unit tests can clear `sInstance = null` in `@After` / `tearDown()` and avoid leaking state across test cases (preserving F.I.R.S.T Independence).
* **Optional Mock Injection Hook:** When callers invoke `MySingleton.getInstance()` directly and require a mock in unit tests, also provide a **package-private** `@VisibleForTesting static void setInstanceForTesting(MySingleton instance)` method.
* **Visibility & Thread Safety:** Test hooks **MUST** remain package-private (never `public`) and synchronize on the same lock used by `init()` / `getInstance()`. Use `androidx.annotation.VisibleForTesting` (or AOSP `com.android.internal.annotations.VisibleForTesting`).

---

## 2. Code Transformation Examples

### ❌ ANTI-PATTERN (Strictly Banned):

```java
// Bad: Non-thread-safe lazy initialization + Activity Context leak!
public class NetworkManager {
    private static NetworkManager sInstance;
    private Context mContext;

    private NetworkManager(Context context) {
        this.mContext = context; // Danger: Retaining Activity Context causes Memory Leak!
    }

    public static NetworkManager getInstance(Context context) {
        if (sInstance == null) { // Danger: Race condition in multi-threaded environment!
            sInstance = new NetworkManager(context);
        }
        return sInstance;
    }
}
```

### ✅ REQUIRED BEST PRACTICE:

#### Option A: Bill Pugh Holder Pattern (Recommended - Lazy & Thread-Safe)
```java
public class NetworkManager {
    private final Context mApplicationContext;

    private NetworkManager(Context context) {
        // Safe: Store only ApplicationContext
        this.mApplicationContext = context.getApplicationContext();
    }

    private static class InstanceHolder {
        // Loaded lazily on first access, guaranteed thread-safe by JVM classloader
        private static NetworkManager sInstance;
    }

    public static synchronized void init(Context context) {
        if (InstanceHolder.sInstance == null) {
            InstanceHolder.sInstance = new NetworkManager(context);
        }
    }

    public static NetworkManager getInstance() {
        if (InstanceHolder.sInstance == null) {
            throw new IllegalStateException("NetworkManager must be initialized first!");
        }
        return InstanceHolder.sInstance;
    }

    @VisibleForTesting
    static synchronized void resetForTesting() {
        InstanceHolder.sInstance = null;
    }

    @VisibleForTesting
    static synchronized void setInstanceForTesting(NetworkManager instance) {
        InstanceHolder.sInstance = instance;
    }
}
```

#### Option B: Volatile Double-Checked Locking
```java
public class CacheRepository {
    // Correct: 'volatile' prevents instruction reordering
    private static volatile CacheRepository sInstance;

    private CacheRepository() {}

    public static CacheRepository getInstance() {
        if (sInstance == null) {
            synchronized (CacheRepository.class) {
                if (sInstance == null) {
                    sInstance = new CacheRepository();
                }
            }
        }
        return sInstance;
    }

    @VisibleForTesting
    static void resetForTesting() {
        synchronized (CacheRepository.class) {
            sInstance = null;
        }
    }

    @VisibleForTesting
    static void setInstanceForTesting(CacheRepository instance) {
        synchronized (CacheRepository.class) {
            sInstance = instance;
        }
    }
}
```

---

## 3. AI Self-Correction & Verification Checklist

Before emitting any Singleton implementation:
1. [ ] Is the singleton instance thread-safe (Bill Pugh Holder or `volatile` Double-Checked Locking)? -> **Must be Yes**.
2. [ ] Is `context.getApplicationContext()` stored instead of raw `Activity` Context? -> **Must be Yes**.
3. [ ] Is the constructor `private`? -> **Must be Yes**.
4. [ ] Are package-private `@VisibleForTesting` hooks (`resetForTesting()`, and `setInstanceForTesting(...)` if needed) provided and properly synchronized so unit tests stay independent? -> **Must be Yes**.
