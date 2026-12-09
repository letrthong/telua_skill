# AOSP / AAOS System & Binder Service Project Template (`template_services`)

Gold-standard blueprint for an **AOSP / AAOS Privileged or System Service** exposing an **AIDL Binder interface**, enforcing caller permissions, isolating HAL/backend dependencies behind interfaces, and running deterministic unit tests via `atest`.

---

## 1. Standard Directory Layout

```text
template_services/
├── Android.bp                                    # Soong build: aidl_interface + java_library + android_app/service + tests
├── AndroidManifest.xml                           # Privileged service manifest & declared permissions
├── readme.md                                     # This blueprint guide
├── aidl/com/example/service/
│   ├── IVehicleControlService.aidl               # Stable Binder IPC contract
│   └── IVehicleStateCallback.aidl                # One-way async callback interface (prevents Binder thread starvation)
├── src/com/example/service/
│   ├── hal/
│   │   └── VehicleHalClient.java                 # Interface wrapping HAL / VHAL calls (mockable in tests)
│   ├── core/
│   │   └── VehicleControlManager.java            # Thread-safe core logic (no alien calls under lock, DI-friendly)
│   └── binder/
│       └── VehicleControlBinderService.java      # Thin Binder Stub: permission check + clearCallingIdentity() + delegation
└── tests/src/com/example/service/
    └── core/
        └── VehicleControlManagerTest.java        # Fast JUnit4 + Mockito unit tests (AAA + F.I.R.S.T)
```

---

## 2. Architecture & IPC Safety Flow

```mermaid
flowchart LR
    CLIENT["Client App / CarService"] -->|"Binder IPC (AIDL)"| STUB["VehicleControlBinderService"]
    STUB -->|"1. enforceCallingPermission()<br/>2. clearCallingIdentity()"| MGR["VehicleControlManager"]
    MGR -->|"HAL Interface"| HAL["VehicleHalClient"]
    MGR -->|"CopyOnWriteArrayList /<br/>snapshot outside lock"| CB["IVehicleStateCallback (oneway)"]
```

---

## 3. Mandatory Rules Enforced

* **AIDL & Binder Safety:** [aidl_binder_parcelable_rule.md](../../../rules/aidl_binder_parcelable_rule.md) — validate inputs, enforce permissions before `Binder.clearCallingIdentity()`, always restore token in `finally`, and mark async callbacks `oneway`.
* **Thread Safety & Zero Alien Calls Under Lock:** [thread_safety_concurrency_rule.md](../../../rules/thread_safety_concurrency_rule.md) — snapshot listeners under lock, then invoke callbacks **outside** `synchronized`.
* **Unit Testability & `@VisibleForTesting`:** [unit_testability_rule.md](../../../rules/unit_testability_rule.md) — keep business logic in a pure injectable `Manager` class; for Android `Service` entrypoints, use a package-private `@VisibleForTesting` constructor instead of `public` setters.
* **Singleton Test Isolation (if used):** [singleton_thread_safety_rule.md](../../../rules/singleton_thread_safety_rule.md) — provide package-private `@VisibleForTesting static void resetForTesting()`.

---

## 4. Build & Unit Test Commands

```bash
# Build AIDL stubs + service module
m TemplateVehicleService

# Run fast host-side JVM unit tests for core manager logic
atest TemplateVehicleServiceHostTests

# Run on-device Binder/Service unit tests
atest TemplateVehicleServiceTests
```

---

## 5. AI Scaffolding Checklist

When generating a new AOSP/AAOS System or Binder Service from this template:
1. [ ] Keep Binder Stub (`*BinderService`) thin: permission check → `clearCallingIdentity()` → delegate to `*Manager` → `restoreCallingIdentity()` in `finally`.
2. [ ] Mark async AIDL callbacks as `oneway` to avoid blocking service Binder threads.
3. [ ] Never invoke callbacks or HAL IPC while holding a `synchronized` lock.
4. [ ] Abstract HAL/VHAL/CarProperty calls behind an interface (`*HalClient`) injected into `*Manager`.
5. [ ] Generate matching `*ManagerTest.java` covering happy path, invalid input, HAL failure, and listener registration/unregistration.
