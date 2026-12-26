# Spec 001: Date-Range Filtering for Pet Visits (target: petclinic fork, visits-service)
## Acceptance
1. `GET /pets/{petId}/visits` with no params returns all visits (backward compatible).
2. Optional `from`/`to` (ISO LocalDate) filter inclusively by `visitDate`.
3. `from > to` -> HTTP 400 with clear message.
## Edge cases
- Zero visits -> 200 `[]`. Invalid date (`2026-13-40`) -> 400, no stack trace. `from == to` -> that day only.
## Out of scope: pagination, migrations, gateway UI.
## Risk: `required=true` on params would break api-gateway aggregate call.
