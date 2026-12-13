# Questions

## Codebase questions

### 1. Persistence approaches

The Store uses Panache active-record methods, Product uses an injected repository, and Warehouse has a domain port with a Panache adapter. I would keep the Warehouse port because its validation and lifecycle rules deserve a persistence-independent boundary. I would gradually move Store and Product behind repositories or application services as they gain business behavior, rather than force an abstraction over simple CRUD today. This improves test seams and transaction ownership while avoiding a broad rewrite. I would also standardize transaction boundaries and entity-to-API mapping.

### 2. OpenAPI-generated and hand-written APIs

An OpenAPI-first contract makes the Warehouse API explicit, supports client generation, and helps catch contract drift; the trade-off is generated-code/tooling complexity and the need to keep the specification authoritative. Hand-written Product and Store resources are quick to change and easy to understand, but their contract can drift and is less reusable. I would use OpenAPI-first for externally consumed or cross-team APIs and document/test the smaller internal resources directly. If they become public contracts, I would bring them under the same spec-first workflow.

### 3. Test priorities

I would start with unit tests for business rules (limits, duplicate active codes, replacement stock matching, and archive lifecycle), then API tests for status codes, mapping, and persistence behavior. Store synchronization needs a transaction-level test proving the callback runs after commit and not after rollback. A small end-to-end suite should cover the critical creation and replacement flows. Tests should assert observable outcomes rather than implementation details, run in CI, and be updated with each changed rule; coverage is a diagnostic, not a substitute for meaningful cases.

## Cost-control case study

### 1. Cost allocation and tracking

Agree on a cost taxonomy and allocation dimensions before modeling costs: warehouse/store, product, activity, period, currency, and direct versus shared costs. Labor, inventory carrying, transport, and overhead have different drivers; shared costs need explicit allocation rules and effective dates. A ledger-style, append-only cost record linked to stable technical warehouse/store IDs preserves auditability when names or business codes change. I would ask Finance how costs are recognized, which source is authoritative, how returns/transfers are treated, and what reconciliation tolerance and reporting grain are required. The implementation should begin with a small set of reconciled cost categories and expand after Finance validates the results. Assumption: the present application has no cost ledger or allocation policy.

### 2. Cost optimization

Establish a baseline by cost category and service measure, then identify drivers such as low utilization, avoidable transfers, labor peaks, and expedited shipping. Rank proposals by expected savings, customer/service impact, confidence, and implementation effort; pilot changes and compare against a seasonal or volume-adjusted baseline. Track guardrails such as delivery time, stockouts, and damage rates so lower spend does not hide poorer service. Stakeholders should define target metrics, acceptable service trade-offs, and whether savings are cash-releasing or capacity-releasing. Forecast assumptions and realized savings need owners and review dates.

### 3. Financial-system integration

Integration supports timely reconciliation, consistent reporting, and less manual re-entry. First identify ERP/finance products, data ownership, chart of accounts, cost-center mapping, required latency, correction flows, and close calendars. Use stable event or batch identifiers, idempotent ingestion, validation, retries, dead-letter/replay capability, and reconciliation totals; distinguish a committed local change from a failed downstream delivery. Real-time delivery should only be selected if finance workflows need it and the source systems can support it. Agree on security, retention, support ownership, and an operational recovery target before choosing API, file, or messaging integration.

### 4. Budgeting and forecasting

Forecasts should connect operational drivers (volume, labor hours, storage utilization, distance, energy, and seasonality) to cost categories and planned capacity. Keep actuals, approved budgets, and forecasts distinct, versioned, and time-bound so variances are explainable. Ask how often forecasts are refreshed, who approves changes, which scenarios are needed, what history is reliable, and how uncertainty should be shown. Start with a transparent driver-based forecast and scenario ranges; validate it against historical periods and finance-approved totals before adding optimization complexity. Assumption: the current warehouse registry alone does not provide sufficient inputs for a dependable cost forecast.

### 5. Cost control in warehouse replacement

The old warehouse must retain its technical identity and cost history; the reusable business unit code is a label for the current unit, not a primary key. Archive the old unit and create a new technical record in one transaction, linking replacement lineage and effective dates. Keep costs posted to the original warehouse and report old and new periods separately, with an optional consolidated business-unit view. Confirm treatment of transition costs, inventory transfer, depreciation/leases, overlapping operations, budget ownership, and the effective date with Finance. Validate the replacement against capacity and budget forecasts, then compare actual post-move cost and service metrics to the approved plan. The current model preserves historical warehouse rows but does not yet include a cost ledger or explicit replacement link.

## Information needed before fixing project scope

Confirm the business outcome and measurable success criteria; current warehouse/store processes; authoritative systems and integrations; business-unit code and lifecycle rules; stock, capacity, and location policies; cost taxonomy and allocation ownership; financial reporting and close requirements; data volumes and latency; access, privacy, and audit needs; historical retention; integration reliability and recovery expectations; and acceptance criteria. These answers determine whether the first release is only registry/lifecycle management or also includes inventory, cost accounting, integrations, and forecasting.
