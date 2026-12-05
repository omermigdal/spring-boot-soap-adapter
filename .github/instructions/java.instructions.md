---
description: "Java implementation conventions for language features, correctness, concurrency, and logging."
applyTo: "**/*.java,**/pom.xml,**/*.gradle,**/*.gradle.kts"
---

# Java implementation

Use the project's configured Java release and formatter. This guidance targets Java 25. Use newer features only when supported and clearer, and use preview features only when the project explicitly enables them.

## Types and style

- Search the module for an existing type or abstraction before introducing one. Remove code made obsolete by the change.
- Declare new named types at the top level. Use explicit imports, remove unused imports, and qualify a type only when an unavoidable simple-name collision requires it. Use a lambda when a functional interface fits.
- Prefer records for immutable DTOs and value objects. Change an existing carrier to a record only after checking its public API and framework binding or serialization contract.
- Favor immutable state. Use collection interfaces in APIs and choose implementations and factories for the required mutability, null policy, and iteration order. Use `Stream.toList()` when an unmodifiable result fits.
- Prefer `getFirst()` when the operation means the first element in encounter order and the configured release supports it. Preserve the caller's empty-collection behavior.
- Use `Optional` for intentional absence at return boundaries where it fits. Preserve established nullability contracts and apply enum lookup and unknown-value behavior according to the contract.
- Use `Instant` for machine timestamps, `LocalDate` for date-only values, and an injected `Clock` with an explicit `ZoneId` for zone-sensitive business time. Use `Duration` for elapsed amounts.
- Use `BigDecimal` for exact decimal or financial values. Specify scale and rounding where contractual. Use `compareTo` for numeric equality and `equals` when scale matters. Check for precision loss at conversions.
- Use pattern matching, switch expressions, streams, method references, and text blocks where they clarify the code. Use `var` only when the initializer makes the type obvious.
- Follow the project's naming convention. Where it has none, use `UpperCamelCase` for types, `lowerCamelCase` for methods and variables, `UPPER_SNAKE_CASE` for constants, and lowercase package names. Treat acronyms as words in identifiers, such as `XmlParser`.

## Correctness and concurrency

- Validate external input at its boundary. Make internal invariants explicit and reject or normalize ambiguous values according to the contract.
- Avoid unchecked casts. Catch the narrowest exception the boundary can handle. Surface failures to the caller or the operational handler instead of swallowing them.
- Compare enums with `==` and objects by value with `equals` or `Objects.equals`. Close owned resources with try-with-resources. Use specific exception types and preserve causes when translating failures. Reserve checked exceptions for conditions callers are expected to recover from.
- Keep methods cohesive and name meaningful repeated values. Consider extracting a responsibility when a file exceeds roughly 500 lines. Prefer supported APIs and explain compatibility exceptions to deprecation guidance.
- Prefer immutable snapshots or thread confinement. Use appropriate concurrent collections or atomic operations for shared state. Synchronize on owned state and keep mutable internals private.
- For asynchronous work, define ordering, backpressure, cancellation, and failure propagation. Bound work when resources require it and shut down owned executors. Use coordination primitives in place of busy-waits or sleeps.

## Libraries and logging

- Reuse Lombok where the project uses it. Use `@Data` for simple mutable carriers, `@Builder` for types with multiple fields, `@Slf4j` for logging, and `@UtilityClass` for utility or constant-holder types. Use `@SneakyThrows` only for a specific exception when its propagation is intentional.
- Use parameterized SLF4J messages and the project's logging format. Defer expensive arguments with suppliers where supported. Log a failure once at the boundary that can act on it and include the throwable there.
- Keep credentials, sensitive request data, and personal information out of logs. Apply the project's log-injection controls and verify that they cover untrusted values before relying on them.
