# AOSP / AAOS End-to-End Project Templates (`examples/projects/`)

Full vertical-slice project blueprints covering all 3 layers of an **AOSP / Android Automotive OS (AAOS)** stack—each including standard folder layout, Soong `Android.bp`, dependency-injected production code, and fast host-side unit tests.

| Layer | Template | Stack & Build | Unit Test Framework |
| :--- | :--- | :--- | :--- |
| **App / HMI** | [template_app](template_app/readme.md) | Java, `android_app`, `java_library` | `java_test_host` (JUnit4 + Mockito + `Runnable::run`) |
| **System / Binder Service** | [template_services](template_services/readme.md) | Java + AIDL, `android_app` / privileged service | `java_test_host` (JUnit4 + Mockito + `@VisibleForTesting`) |
| **AIDL HAL / VHAL** | [template_hal](template_hal/readme.md) | C++ + `@VintfStability` AIDL, `cc_library_static` | `cc_test` (`host_supported: true`, GTest + GMock) |

---

## How AI Agents Should Use These Templates

1. **Select the matching layer** (`template_app`, `template_services`, or `template_hal`) before scaffolding any new module.
2. **Preserve the separation of core logic from framework/hardware plumbing** (`java_library` / `cc_library_static`) so unit tests run on the JVM/host in milliseconds with zero device dependency.
3. **Never add `public` getters/setters solely for unit tests** — use Constructor Dependency Injection or package-private `@VisibleForTesting` hooks per [unit_testability_rule.md](../../rules/unit_testability_rule.md).
