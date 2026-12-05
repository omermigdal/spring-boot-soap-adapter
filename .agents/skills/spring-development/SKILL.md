---
name: spring-development
description: "Implement, review, or troubleshoot Spring Framework behavior in Java 25 and Spring Boot 4.x modules. Use when the task names Spring or the affected behavior uses Spring dependencies, APIs, annotations, or configuration. Exclude plain Java logic and generic Java tests, even in a Spring repository."
---

# Spring development

Confirm that the requested behavior uses Spring in the affected module. If the scope is unclear, inspect the affected module before using this workflow. Follow the repository's Java, Spring, testing, and project workflow instructions where applicable.

1. Inspect the changed code, adjacent tests, public contracts, and module build. Confirm the configured Java release, resolved Boot and library versions, and servlet or reactive stack where relevant.
2. Read only the references relevant to the task:
   - For HTTP endpoints, clients, binding, or web security, read [Web APIs](references/web-api.md).
   - For persistence, transactions, or duplicate submissions, read [Data and transactions](references/data-and-transactions.md).
   - For configuration, asynchronous work, resilience, observability, or delivery checks, read [Reliability](references/reliability.md).
3. Reuse the module's patterns and preserve existing contracts unless the request changes them. For implementation, add focused tests for changed behavior and relevant failures. For review, prioritize actionable findings with evidence. For troubleshooting, identify the confirmed cause or state what would distinguish the remaining hypotheses.
4. Choose the smallest relevant authorized check. Execute tests only with explicit user authorization, including build tasks that run tests. Report the outcome, material compatibility or operational risks, and which checks ran.
