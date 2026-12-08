# AAOS / Android App Project Template (`template_app`)

Gold-standard blueprint for an **AOSP / AAOS App (HMI)** module with clean layer separation (UI → Controller/ViewModel → Repository → CarService/Binder Client) and fast, deterministic **JUnit4 + Mockito** unit tests.

---

## 1. Standard Directory Layout

```text
template_app/
├── Android.bp                                  # Soong build: android_app + android_test / java_test_host
├── AndroidManifest.xml                         # App manifest & permissions
├── readme.md                                   # This blueprint guide
├── src/com/example/app/
│   ├── model/
│   │   └── VehicleStatusDto.java               # Immutable DTO (objects_and_data_structures_rule.md)
│   ├── data/
│   │   └── VehicleRepository.java              # Interface decoupling UI/Controller from CarService/AIDL
│   └── controller/
│       └── VehicleDashboardController.java     # Injectable Executor + MainThreadDispatcher (testable)
└── tests/src/com/example/app/
    └── controller/
        └── VehicleDashboardControllerTest.java # Fast JVM JUnit4 + Mockito unit test (AAA + F.I.R.S.T)
```

---

## 2. Architecture & Threading Flow

```mermaid
flowchart LR
    UI["Activity / Fragment / HMI"] -->|"calls on Main Thread"| CTRL["VehicleDashboardController"]
    CTRL -->|"offloads I/O via Executor"| REPO["VehicleRepository (Interface)"]
    REPO -->|"IPC / CarPropertyManager"| SVC["CarService / System Service"]
    CTRL -->|"posts result via MainThreadDispatcher"| UI
```

---

## 3. Mandatory Rules Enforced

* **Encapsulation & Immutable DTOs:** [encapsulation_rule.md](../../../rules/encapsulation_rule.md), [objects_and_data_structures_rule.md](../../../rules/objects_and_data_structures_rule.md)
* **UI Thread & ANR Prevention:** [ui_thread_rule.md](../../../rules/ui_thread_rule.md) — never run I/O or IPC on the main thread.
* **Unit Testability & No Public Get/Set for Tests:** [unit_testability_rule.md](../../../rules/unit_testability_rule.md) — inject `Executor` and `MainThreadDispatcher` via constructor (use `Runnable::run` in unit tests so tests run synchronously with zero flakiness).
* **Lifecycle & Resource Safety:** [lifecycle_init_rule.md](../../../rules/lifecycle_init_rule.md), [handler_rule.md](../../../rules/handler_rule.md) — clean up listeners/callbacks in `release()` / `onDestroy()`.
* **AOSP Naming:** [naming_rule.md](../../../rules/naming_rule.md) — `m` prefix for instance fields, `s` prefix for static fields.

---

## 4. Build & Unit Test Commands

### AOSP (Soong / `atest`)
```bash
# Build app APK
m TemplateApp

# Run host-side JVM unit tests (fast, milliseconds, no device needed)
atest TemplateAppHostTests

# Run on-device instrumentation unit tests (if Android framework APIs are required)
atest TemplateAppTests
```

### Gradle (Standalone Android Studio)
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

---

## 5. AI Scaffolding Checklist

When generating a new AAOS/Android App feature from this template:
1. [ ] Separate immutable DTO (`model/`), data interface (`data/`), and business/UI coordinator (`controller/`).
2. [ ] Inject `Executor` and `MainThreadDispatcher` (never hardcode `Executors.newSingleThreadExecutor()` or `new Handler(Looper.getMainLooper())` inside business logic).
3. [ ] For `Activity` / `Fragment` / `Service` classes requiring a default constructor, use a package-private `@VisibleForTesting` constructor instead of `public` setters.
4. [ ] Always generate a matching `*Test.java` using Arrange-Act-Assert (AAA) and `Runnable::run` direct executors.
