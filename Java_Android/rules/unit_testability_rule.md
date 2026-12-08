<!--
  Copyright (C) 2026 letrthong@gmail.com
  Created & Maintained by: letrthong@gmail.com
  Generated & Refactored by: Gemini 3.6 Pro (Google DeepMind)
  Licensed under the Apache License, Version 2.0 (http://www.apache.org/licenses/LICENSE-2.0)
-->

# Code Testability & Unit Testing Rules (unit_testability_rule.md)

This document defines mandatory guidelines for writing testable Java/Android code and structuring Unit Tests.

---

## 1. Core Testability Rules

### Rule 1.1: Constructor Dependency Injection
Always inject dependencies via interfaces into the constructor. Never instantiate concrete dependencies inside business methods using `new` (e.g., `new NetworkClient()`), as this prevents mock injection during testing.

### Rule 1.2: Avoid Hardcoded Static Calls & System Clocks
Never call static system utilities directly (e.g., `System.currentTimeMillis()`, `Calendar.getInstance()`, `Log.d()`) inside business logic. Wrap time, system, and Android framework calls behind interface abstractions (e.g., `TimeProvider`) so they can be deterministically mocked.

### Rule 1.3: Single Responsibility & Pure Logic Methods
Keep business methods focused on a single responsibility with clear inputs and outputs. Avoid hidden global state mutations.

### Rule 1.4: Arrange-Act-Assert (AAA) Test Pattern
Unit test methods **MUST** follow the **Arrange-Act-Assert (AAA)** structure and use clear `@Test` method naming: `methodName_givenState_shouldExpectedBehavior()`.

### Rule 1.5: Mandatory Accompanying Unit Test Generation
Whenever generating, modifying, or refactoring Java business logic, services, repositories, or controllers, the AI **MUST ALWAYS** generate a matching JUnit/Mockito unit test class (e.g., `MyServiceTest`) containing test cases that cover both successful scenarios and edge/error cases.

### Rule 1.6: F.I.R.S.T Test Principles
Unit tests **MUST** adhere to Clean Code Chapter 9 **F.I.R.S.T** standards:
* **F (Fast):** Tests must run rapidly in milliseconds.
* **I (Independent):** Tests must not depend on each other or run in a specific execution order.
* **R (Repeatable):** Tests must produce identical results in any environment (Local, CI/CD, Offline).
* **S (Self-Validating):** Tests must output a clear boolean Pass/Fail result without requiring manual log inspection.
* **T (Timely):** Unit tests should be written concurrently with or just prior to production code.

### Rule 1.7: One Concept Per Test Method
Keep assertions in a test method focused on verifying a single logical concept. Avoid combining unrelated assertions across different business features inside a single `@Test` method.

### Rule 1.8: No Public Getters/Setters Solely for Testing — Use Constructor Injection & `@VisibleForTesting`
* **Do NOT** add `public` getters or setters to internal fields solely to inject mocks or assert private state in unit tests. Doing so breaks encapsulation (`encapsulation_rule.md`), weakens immutability, and introduces thread-safety risks in concurrent Android/AOSP code.
* **Prefer Constructor Injection & Behavior Verification:** Inject dependencies into `private final` fields via the constructor and verify outcomes through return values, public APIs, or `Mockito.verify(...)` on collaborating interfaces.
* **Android/AOSP Framework Classes (`Service`, `Activity`, `BroadcastReceiver`, `SystemService`, etc.):** When the framework requires a default no-arg constructor, provide a **package-private constructor** annotated with `@VisibleForTesting` (using `androidx.annotation.VisibleForTesting` or AOSP `com.android.internal.annotations.VisibleForTesting`) so unit tests in the same package can inject mocks cleanly.
* **Last-Resort State Inspection:** Only if inspecting or overriding internal state is unavoidable in legacy/framework code, expose a **package-private** method annotated with `@VisibleForTesting` (e.g., `isConnectedForTesting()`), never a `public` setter/getter or Reflection.
* **DTOs / Data Models:** Keep getters (and setters only when mutability is an actual domain requirement) for data contracts—not as a workaround for testing business classes.

---

## 2. Code Transformation Examples

### ❌ ANTI-PATTERN (Untestable Code & Missing Unit Tests):

```java
// Bad: Hardcoded concrete dependencies, static time call -> Untestable!
// Bad: Generating business code without providing the corresponding Unit Test class!
public class OrderService {
    public boolean processOrder(Order order) {
        // Tightly coupled dependency - impossible to mock in unit tests!
        PaymentGateway gateway = new StripeGateway(); 
        
        // Static system call - impossible to control time in tests!
        long timestamp = System.currentTimeMillis(); 
        
        return gateway.charge(order.getAmount());
    }
}
```

### ✅ REQUIRED BEST PRACTICE (Testable Code & Accompanying Unit Test):

#### 1. Testable Class Design (`OrderService.java`)
```java
public class OrderService {
    private final PaymentGateway mGateway;
    private final TimeProvider mTimeProvider;

    // Correct: Constructor Dependency Injection via Interfaces
    public OrderService(PaymentGateway gateway, TimeProvider timeProvider) {
        this.mGateway = Objects.requireNonNull(gateway);
        this.mTimeProvider = Objects.requireNonNull(timeProvider);
    }

    public boolean processOrder(Order order) {
        long timestamp = mTimeProvider.getCurrentTimeMillis();
        return mGateway.charge(order.getAmount(), timestamp);
    }
}
```

#### 2. Accompanying Unit Test Class (`OrderServiceTest.java`)
```java
@RunWith(MockitoJUnitRunner.class)
public class OrderServiceTest {

    @Mock private PaymentGateway mMockGateway;
    @Mock private TimeProvider mMockTimeProvider;

    private OrderService mOrderService;

    @Before
    public void setUp() {
        mOrderService = new OrderService(mMockGateway, mMockTimeProvider);
    }

    @Test
    public void processOrder_givenValidAmount_shouldReturnTrue() {
        // 1. ARRANGE
        Order order = new Order("ORD-101", 100);
        when(mMockTimeProvider.getCurrentTimeMillis()).thenReturn(1000000L);
        when(mMockGateway.charge(100, 1000000L)).thenReturn(true);

        // 2. ACT
        boolean result = mOrderService.processOrder(order);

        // 3. ASSERT
        assertTrue(result);
        verify(mMockGateway).charge(100, 1000000L);
    }

    @Test(expected = NullPointerException.class)
    public void processOrder_givenNullOrder_shouldThrowException() {
        // Edge case testing
        mOrderService.processOrder(null);
    }
}
```

#### 3. Android/AOSP Framework Class Injection (`@VisibleForTesting` Instead of Public Getters/Setters)
```java
// ❌ Bad: Exposing public setter/getter solely for unit tests breaks encapsulation & thread safety
public class TelemetryService extends Service {
    private TelemetryClient mClient;
    public void setClient(TelemetryClient client) { this.mClient = client; } // Banned!
    public TelemetryClient getClient() { return mClient; }                   // Banned!
}

// ✅ Correct: Package-private @VisibleForTesting constructor for Android/AOSP framework classes
public class TelemetryService extends Service {
    private final TelemetryClient mClient;

    // Used by Android framework
    public TelemetryService() {
        this(new DefaultTelemetryClient());
    }

    // Used by unit tests in the same package
    @VisibleForTesting
    TelemetryService(TelemetryClient client) {
        this.mClient = Objects.requireNonNull(client);
    }

    @VisibleForTesting
    boolean isClientReadyForTesting() {
        return mClient.isReady();
    }
}
```

---

## 3. AI Self-Correction & Verification Checklist

Before emitting code to ensure unit testability:
1. [ ] Are all external dependencies passed through constructor interfaces instead of `new`? -> **Must be Yes**.
2. [ ] Are static system/time calls abstracted behind injectable interfaces? -> **Must be Yes**.
3. [ ] Did I generate an accompanying `@Test` unit test class alongside the implementation code? -> **Must be Yes**.
4. [ ] Are Unit Test classes formatted using the Arrange-Act-Assert (AAA) pattern? -> **Must be Yes**.
5. [ ] Did I avoid adding `public` getters/setters solely for unit testing (using Constructor Injection or package-private `@VisibleForTesting` for Android/AOSP framework classes instead)? -> **Must be Yes**.
