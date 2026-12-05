# Web APIs and security

## Controllers and contracts

- Keep request mapping, validation, delegation, and response construction at the web boundary; keep business and persistence logic out of controllers. Use HTTP-specific types such as `ResponseEntity` at that boundary where practical.
- Preserve existing endpoint, JSON, status, and error contracts. For new APIs, choose response types and envelopes appropriate to the use case rather than imposing one universal envelope. Use DTOs where needed to prevent accidental exposure of entities or sensitive fields.
- For new APIs, prefer version-first paths where appropriate, plural kebab-case resource names, descriptive path parameters, and clear action segments. Preserve existing paths and standard HTTP method semantics.
- Keep OpenAPI documentation aligned with the implementation or spec. Use a dedicated contract interface for additional documentation when the module already follows that pattern.
- Follow the module's supported HTTP client. Decode structured responses into typed DTOs and use a string for a genuinely textual contract. Distinguish remote HTTP errors from transport and timeout failures and configure timeouts for the integration.

## Validation and handling

- Validate request DTOs with `@Valid` and Jakarta constraints where applicable. Apply business invariants at the owning service or domain boundary. Aggregate field errors when the API contract calls for it and use dedicated validators for complex rules.
- Bind forms to dedicated input objects and restrict writable fields. When the endpoint handles binding errors locally, place `BindingResult` immediately after its corresponding bound parameter. Use Spring conversion for values with registered converters.
- Choose parameter requiredness, defaults, and path constraints according to the endpoint contract. Validate untrusted path, query, header, and cookie values; never trust a header for authorization without server-side validation.
- Map expected errors to stable status codes and safe response bodies via the module's advice or error handler. Preserve its error shape and keep stack traces and internal details out of responses.
- Follow the application's servlet or reactive stack. Do not block reactive execution paths. Preserve existing media type contracts.

## Security and forms

- Use HTTPS for externally reachable endpoints and enforce authentication and authorization where required, including on management endpoints. For JWTs, validate the signature with trusted keys and allowed algorithms, plus issuer, audience, and applicable time claims.
- Apply CSRF protection according to the authentication and client architecture. Restrict CORS origins, methods, headers, and credentials according to the trust model; never combine wildcard origins with credentials. Validate redirects and encode output for its actual context.
- Avoid logging sensitive data or uncontrolled user input; prevent log injection with the project's appropriate controls.
- For server-rendered forms, use post/redirect/get after successful submission where appropriate and flash attributes for one-time messages. Validate redirects, keep session state minimal, and remove it when no longer needed.
