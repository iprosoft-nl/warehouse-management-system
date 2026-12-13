# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
The Store uses Panache active-record methods, Product uses an injected repository, and Warehouse has a domain port with a Panache adapter. I would keep the Warehouse port because its validation and lifecycle rules deserve a persistence-independent boundary. I would gradually move Store and Product behind repositories or application services as they gain business behavior, rather than force an abstraction over simple CRUD today. This improves test seams and transaction ownership while avoiding a broad rewrite. I would also standardize transaction boundaries and entity-to-API mapping.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
An OpenAPI-first contract makes the Warehouse API explicit, supports client generation, and helps catch contract drift; the trade-off is generated-code/tooling complexity and the need to keep the specification authoritative. Hand-written Product and Store resources are quick to change and easy to understand, but their contract can drift and is less reusable. I would use OpenAPI-first for externally consumed or cross-team APIs and document/test the smaller internal resources directly. If they become public contracts, I would bring them under the same spec-first workflow. I would also make the API tests part of CI so that changes to status codes, request validation, or response shapes are caught before release.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would start with unit tests for business rules (limits, duplicate active codes, replacement stock matching, and archive lifecycle), then API tests for status codes, mapping, and persistence behavior. Store synchronization needs a transaction-level test proving the callback runs after commit and not after rollback. A small end-to-end suite should cover the critical creation and replacement flows. Tests should assert observable outcomes rather than implementation details, run in CI, and be updated with each changed rule; coverage is a diagnostic, not a substitute for meaningful cases. Coverage is useful for finding untested areas, but I would not use the percentage as the primary quality measure. Every changed business rule should come with a focused test that demonstrates the expected behavior.
```