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
├── platform_toyota/src/.../toyota/
│   └── ToyotaVehicleHalClient.java               # Product plug-in #1: OEM-specific VehicleHalClient implementation
├── platform_bmw/src/.../bmw/
│   └── BmwVehicleHalClient.java                  # Product plug-in #2: different zone encoding / validation
├── platform_mocks/src/.../mocks/
│   └── FakeVehicleHalClient.java                 # Test-only state-recording fake (never linked into product builds)
├── tool/
│   ├── run_native_tests.sh                       # Run unit tests on the host JVM — no AOSP build or emulator needed
│   └── native/androidx/annotation/
│       └── VisibleForTesting.java                # Minimal host-side stub of the androidx annotation (native tests only)
└── tests/src/com/example/service/
    └── core/
        ├── impl/
        │   ├── VehicleControlManagerTest.java    # Fast JUnit4 + Mockito unit tests (AAA + F.I.R.S.T)
        │   └── FakeVehicleHalClientInheritanceTest.java  # Inheritance-based test doubles (extends fake, override + super)
        └── mock_Interface.java                   # Placeholder for shared test interfaces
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

### 4.1 Inside an AOSP tree (Soong / atest)

```bash
# Build AIDL stubs + service module
m TemplateVehicleService

# Run fast host-side JVM unit tests for core manager logic
atest TemplateVehicleServiceHostTests

# Run on-device Binder/Service unit tests
atest TemplateVehicleServiceTests
```

### 4.2 Native host JVM (no AOSP tree required)

The core module (`src/` + `platform_mocks/`) is pure Java, so unit tests run
directly on any JDK 11+ JVM — useful for quick iteration outside a full AOSP
checkout, in CI containers, or on machines without the Android build system.

```bash
tool/run_native_tests.sh            # compile + run all runnable tests
tool/run_native_tests.sh --clean    # remove tool/out build output
```

Behavior:
* Auto-discovers `junit` and `hamcrest` jars from well-known local paths, or
  accepts explicit overrides via env vars: `JUNIT_JAR`, `HAMCREST_JAR`.
* Mockito-based tests (`VehicleControlManagerTest`) are compiled and run only
  when the full Mockito runtime stack is available: `MOCKITO_JAR`,
  `BYTEBUDDY_JAR`, `BYTEBUDDY_AGENT_JAR`, `OBJENESIS_JAR`. Otherwise they are
  skipped with a warning — the inheritance-based tests
  (`FakeVehicleHalClientInheritanceTest`) always run, since they need only
  JUnit.
* `tool/native/androidx/annotation/VisibleForTesting.java` is a minimal stub
  that lets the androidx-annotated core compile on a plain JVM; AOSP builds
  always use the real androidx artifact instead.

Example output:

```text
[native-test] running 1 test class(es)...
JUnit version 4.13.2
OK (3 tests)
[native-test] ALL TESTS PASSED
```

---

## 5. AI Scaffolding Checklist

When generating a new AOSP/AAOS System or Binder Service from this template:
1. [ ] Keep Binder Stub (`*BinderService`) thin: permission check → `clearCallingIdentity()` → delegate to `*Manager` → `restoreCallingIdentity()` in `finally`.
2. [ ] Mark async AIDL callbacks as `oneway` to avoid blocking service Binder threads.
3. [ ] Never invoke callbacks or HAL IPC while holding a `synchronized` lock.
4. [ ] Abstract HAL/VHAL/CarProperty calls behind an interface (`*HalClient`) injected into `*Manager`.
5. [ ] Generate matching `*ManagerTest.java` covering happy path, invalid input, HAL failure, and listener registration/unregistration.
6. [ ] Add product-specific HAL implementations under `platform_<product>/` (one library per product, linked exclusively in that product's build) and keep shared test fakes under `platform_mocks/`.
7. [ ] Keep `tool/run_native_tests.sh` green: every new pure-Java core class must remain compilable and testable on the host JVM without Android framework dependencies.
