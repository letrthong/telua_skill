# AOSP / AAOS AIDL HAL Project Template (`template_hal`)

Gold-standard blueprint for a modern **AOSP / AAOS Stable AIDL HAL** (Android 12–16+, replacing legacy HIDL) with clean hardware abstraction, **VINTF / init `.rc` / SEPolicy** checklist, and fast **GTest + GMock** unit tests.

---

## 1. Standard Directory Layout

```text
template_hal/
├── Android.bp                                           # Soong build: aidl_interface + cc_library_static + cc_binary + cc_test
├── readme.md                                            # This blueprint guide
├── aidl/
│   └── android/hardware/automotive/example/
│       └── IExampleVehicleHal.aidl                      # @VintfStability AIDL HAL contract
├── default/
│   ├── ExampleVehicleHal.h                              # HAL service class (injects IHardwareBus for testability)
│   ├── ExampleVehicleHal.cpp                            # Thread-safe implementation (std::mutex, no I/O under lock)
│   ├── main.cpp                                         # ABinderProcess + AServiceManager_addService entrypoint
│   ├── android.hardware.automotive.example-service.rc   # init.rc service startup descriptor
│   └── android.hardware.automotive.example-service.xml  # VINTF fragment declaring HAL interface & version
└── tests/
    └── ExampleVehicleHalTest.cpp                        # Host/target GTest + GMock unit test (AAA + F.I.R.S.T)
```

---

## 2. Architecture & Testability Boundary

```mermaid
flowchart LR
    SVC["CarService / System Service"] -->|"Binder IPC (Stable AIDL)"| HAL["ExampleVehicleHal (BnExampleVehicleHal)"]
    HAL -->|"Injectable Interface"| BUS["IHardwareBus (CAN / SPI / Socket / VHAL)"]
    TEST["ExampleVehicleHalTest (GTest)"] -->|"Injects MockHardwareBus"| HAL
```

---

## 3. Mandatory Rules & AOSP HAL Standards

* **Decouple Hardware I/O for Unit Testing:** Never call raw `ioctl()`, CAN sockets, or `/dev/*` directly inside Binder methods. Wrap hardware access in a pure virtual C++ interface (`IHardwareBus`) injected via constructor so `ExampleVehicleHalTest` runs fast on host (`cc_test` with `host_supported: true`) without physical hardware.
* **Thread Safety:** Protect shared state with `std::mutex` + `std::lock_guard`, and **release the lock before blocking hardware I/O or IPC callbacks**.
* **Stable AIDL & VINTF:** Annotate HAL interfaces with `@VintfStability`, freeze API versions via `m <aidl_name>-freeze-api`, and ship matching VINTF XML + `.rc` + SEPolicy (`hal_example_default`).
* **C/C++ Compiler Warning Cleanliness:** Follow [C++ Warning Remediation Skills](../../../../C++/README.md) (`-Wall -Werror`, zero `format-truncation`, `double-promotion`, `unused-parameter`, `missing-declarations`).

---

## 4. Build, Freeze & Unit Test Commands

```bash
# Update / freeze Stable AIDL API snapshot
m android.hardware.automotive.example-update-api

# Build HAL service binary
m android.hardware.automotive.example-service

# Run fast host-side GTest unit tests (no device/emulator required)
atest ExampleVehicleHalHostTest

# Run on-device VTS / target tests
atest VtsHalAutomotiveExampleTargetTest
```

---

## 5. AI Scaffolding Checklist

When generating a new AOSP/AAOS HAL module from this template:
1. [ ] Define `@VintfStability` AIDL interface in `aidl/` and declare `aidl_interface` in `Android.bp`.
2. [ ] Put core logic in a `cc_library_static` (`ExampleVehicleHalLib`) shared by both the `cc_binary` service and `cc_test` unit tests.
3. [ ] Inject hardware bus / driver interface (`std::shared_ptr<IHardwareBus>`) via constructor — no hardcoded `/dev/` or raw socket calls inside HAL methods.
4. [ ] Validate all IPC input parameters and return `ndk::ScopedAStatus::fromExceptionCode(EX_ILLEGAL_ARGUMENT)` on invalid inputs.
5. [ ] Provide matching `GTest + GMock` unit tests covering valid calls, out-of-range inputs, and hardware bus failures.
6. [ ] Document required VINTF XML, init `.rc`, and SEPolicy (`file_contexts`, `service_contexts`, `.te`) additions.
