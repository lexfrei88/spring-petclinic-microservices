# Repository Agent Instructions
## Build & Verification
- Single module: `./mvnw test -pl <module>`; full: `./mvnw clean verify`. Never mark done if tests fail or skip new paths.
## Standards
- Java 21; immutable `record` for DTOs. Constructor injection only.
- External HTTP/LLM calls behind a domain interface with explicit timeouts. No Spring AI imports in `domain` packages.
## Forbidden
- No `@Disabled`, weakened assertions, unrelated dependency bumps, hardcoded secrets (use `application*.yml` + env).
## Pre-PR checklist
1. Every acceptance criterion/edge case in `docs/specs/<id>.md` has a test.
2. Errors use RFC 7807 `ProblemDetail`.
3. No payload/PII at INFO/WARN.
