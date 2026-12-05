---
description: "Spring Boot 4.x conventions for Spring components, contracts, and application configuration."
applyTo: "**/*.java,**/application*.properties,**/application*.yml,**/application*.yaml"
---

# Spring Boot 4.x

Apply these rules when the change concerns Spring behavior in the affected module. Confirm it from the task or nearby dependencies, imports, annotations, or configuration. A Java file in a Spring repository can contain plain Java logic.

## Compatibility and boundaries

- Verify the affected module's resolved Boot and library versions before selecting APIs, starters, or properties. Keep managed dependencies aligned with its Boot parent or BOM. Use Jakarta APIs for migrated specifications and keep Java SE packages such as `javax.sql`.
- Use constructor injection with private final fields for required dependencies. Use Lombok `@RequiredArgsConstructor` if the project already uses Lombok and no custom initialization is needed.
- Follow the module's feature and layer boundaries. Keep transport handling in controllers, business logic in services or established use cases, and integration code in infrastructure. Introduce an interface or additional layer where a real boundary or project convention calls for it.
- Validate external input and map failures centrally to stable transport responses. Preserve public contracts, exception causes, and sensitive-data handling.
- Use Boot's configured mapper and Jackson 3 for new Jackson integrations on Boot 4.x. Jackson 3 core and databind use `tools.jackson` and Jackson annotations still use `com.fasterxml.jackson.annotation`. Preserve wire behavior, including nulls, enum values, and unknown fields. Treat Jackson 2 migration as a separate change.

## Configuration and runtime behavior

- Extend the module's existing configuration format, import mechanism, and property names. Use YAML for new applications when the project has no format convention. Bind related settings with `@ConfigurationProperties` and use `@Validated` and nested `@Valid` where validation is needed.
- Keep secrets in an approved external source. Set `spring.profiles.active` and `spring.profiles.include` in non-profile-specific configuration or through supported external overrides. Use `spring.config.activate.on-profile` to activate a document conditionally.
- For proxy-based advice such as method security or caching, verify that the caller invokes the Spring-managed proxy. A call between methods on the same instance bypasses that advice.
- Reuse the project's security, logging, metrics, tracing, and health infrastructure where the change affects those concerns. Keep metric tags low-cardinality and free of sensitive or request-specific data. Report required gaps before adding infrastructure or dependencies.
- Use the `spring-development` skill for relevant Spring workflows when available. In reviews, report evidence and material risks in affected areas. Use a Green/Yellow/Red assessment when requested, with unexamined areas marked as such.
