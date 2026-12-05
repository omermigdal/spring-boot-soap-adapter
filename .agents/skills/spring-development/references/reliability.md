# Reliability, configuration, and delivery

- Trace configuration through the module's import and property-source order. Check the default, overrides, and startup behavior for missing or invalid required values without exposing secrets in diagnostics.
- Keep singleton beans free of request-specific mutable state. For asynchronous work, define timeouts, cancellation, concurrency limits, and behavior under saturation. Verify proxy entry for proxy-based `@Async` calls.
- Match virtual threads and connection-pool sizing to the blocking workload. Bound concurrency at the constrained dependency even when threads are cheap. Define cache invalidation and allowable staleness before caching mutable data.
- Retry transient failures only when the operation is safe to repeat. Set a budget for attempts and total elapsed time, use backoff, and honor cancellation. Use a bulkhead or bounded executor when concurrent calls require a limit.
- Use the existing Spring-managed `MeterRegistry` where Micrometer is configured. For a changed service path, check whether its existing logs, correlation, metrics, or traces distinguish success, timeout, and failure. Keep external dependency status out of liveness checks when restarting the process cannot fix that dependency. Assess readiness according to whether the instance can serve traffic safely.
- For delivery changes, check the affected CI jobs for formatting, static analysis, dependency or image vulnerability scanning, and secret scanning. Report any missing check or failure threshold that the project's release policy requires.
