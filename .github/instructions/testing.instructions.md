---
description: "Java test design, deterministic fixtures, and focused Spring Boot test coverage."
applyTo: "**/src/test/java/**/*.java"
---

# Java and Spring testing

Apply these conventions to tests you add or edit. Use the project-managed JUnit Jupiter version and existing runner. Prefer AssertJ and Mockito where the project already uses them. Follow the project workflow instructions for authorization to execute tests.

## Unit tests

- Test plain Java logic without a Spring context. Construct the subject explicitly. Use `MockitoExtension` for Mockito tests and mock external collaborators only when their behavior matters.
- Mirror source packages and follow the module's test naming convention. Where it has none, use `XxxTest` and describe the behavior with names such as `shouldRejectExpiredToken` or `givenExpiredTokenWhenValidatedThenRejectsIt`.
- Give each test one behavioral focus. Assert observable results and side effects. Verify collaborator interactions when they are part of the contract, such as ensuring a duplicate request causes no second write.
- Keep fixtures small and helpers after test methods. Put shared support and reusable fixtures in the project's test source and resource directories. Give every test independent mutable state.
- Use a fixed `Clock` for time-dependent logic. Coordinate asynchronous tests with latches, futures, virtual time, or bounded polling as appropriate. Reuse Awaitility when available. Avoid arbitrary sleeps and timeouts as assertions about behavior.

## Spring tests

- Choose the smallest context that exercises the contract. Use `@WebMvcTest` for MVC endpoints and advice, `@WebFluxTest` for reactive endpoints, `@JsonTest` for serialization, and `@JdbcTest` or the project's equivalent for persistence slices. Keep slice configuration in test sources.
- Use `MockMvcTester` when supported and consistent with the project. `MockMvc` remains appropriate for established tests. Assert relevant HTTP status, headers, and response fields, including validation and exception translation when the change affects them.
- Use `@MockitoBean` or `@MockitoSpyBean` only when a Spring context needs a bean override. Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` when the test requires a real HTTP server. Isolate external dependencies with the project's approved local substitutes.
- Use a real database or broker when its semantics are the behavior under test. Follow the module's runner and tags. Isolate test data and clean up after success and failure. Verify commit and rollback at the boundary that owns the transaction because a test-managed transaction can mask production behavior.

## Contract coverage

- Cover the changed behavior and its relevant error or boundary cases. For exceptions, assert the type and a stable message or cause where useful. Verify exact response structure, array order, decimal scale, or rounding when the contract requires them.
- For serialization changes, select affected cases such as missing or null values, unknown fields, enum values, malformed input, or round trips.
- For idempotency changes, verify the initial key or flag is recorded and the duplicate is skipped without another side effect. Cover concurrent duplicates or failure recovery when the guard is responsible for them.
- Investigate nondeterministic failures. Use the project's quarantine policy when applicable and report the failure instead of retrying until it passes.
