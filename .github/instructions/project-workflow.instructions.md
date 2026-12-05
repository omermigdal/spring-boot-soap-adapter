---
description: "Repository workflow and change-safety rules for Java and Spring development."
applyTo: "**"
---

# Project workflow

- Inspect the relevant code, build, and tests before changing behavior. Reuse existing components and avoid unrelated changes.
- Preserve public contracts unless a change is requested. For changes to shared APIs or schemas, assess compatibility and consuming applications.
- Read the applicable instructions and use the project's configured Java and framework versions. Get authorization before expanding the task to include a platform upgrade, dependency migration, or infrastructure change.
- Use the repository wrapper when available and prefer the smallest relevant check. Before running it, check what the selected task executes. Run tests only with explicit user authorization, including builds or lifecycle tasks that execute tests. Follow the authorized command or scope.
- Report failed or blocked checks when they occur. In the handoff, distinguish successful checks, failures, and unrun checks. A partial check establishes only the behavior it exercised.
- Use existing static-analysis tools only when relevant and authorized; do not prompt to set up tools for every task. Do not silently add tools, dependencies, or CI configuration.
- Keep secrets and sensitive data out of code, logs, fixtures, and responses.
