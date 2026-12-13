# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**
Tracking fulfillment costs gets messy fast because labor, freight, carrying costs, and overhead come from different systems and follow different accounting rules. Some items map straight to a warehouse or store, while shared costs need an agreed driver—like labor hours, pallet-days, or order volume. Without clear rules up front, two reports can both look right on paper and still contradict each other.

In past work, the biggest lesson has been agreeing on the allocation policy before building any charts or reports. Reporting can surface a disagreement, but it won't settle whether rent should be split by floor space, pallet-days, or order volume.

I would also tie every cost entry back to its source and to immutable warehouse and store IDs. Names change and business codes get reused, so relying on labels or codes as historical keys causes trouble later.

**Questions & checks before building:**
- Are we reporting actuals, accruals, or both?

- How do we treat inter-site transfers, returns, and shared transport?

- Which system is the source of truth for each number?

- What reconciliation tolerance is acceptable, and who signs off on the rules?

- Is there an existing ledger or cost model we can build on? Right now, the app tracks operational records rather than costs.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
Before suggesting changes, I'd get a clean baseline: cost per order or unit, service levels, warehouse utilization, labor productivity, transfer distances, expedited shipping, and damage or stockout rates. From there, I'd dig into root causes—low utilization might point to footprint or network design, while heavy overtime might point to shift planning or demand spikes. Fixing the wrong symptom wastes effort.

To prioritize, I'd weigh expected savings, how confident we are in the numbers, implementation effort, and customer or operational risk. Where practical, I'd run a pilot against a comparable site or time period and watch delivery speed, stock availability, and damage rates alongside cost, with clear guardrails for success. Before starting a pilot, I'd lock down who owns it, how long it runs, and what results justify rolling it out. I'd also separate hard cash savings from freed capacity, since they play out differently in a budget.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
Finance should own booked costs and accounting periods; the fulfillment tool should provide the operational context behind those numbers. Connecting them lets Finance reconcile spend by site, store, product, or activity, while giving operations faster visibility into how day-to-day choices impact cost—without manual re-entry or conflicting spreadsheets.

I'd start by confirming the ERP and upstream sources, cost-center and GL account mappings, who owns corrections, and what latency Finance actually needs. Operational alerts may warrant near-real-time updates, whereas period close often fits a scheduled batch. For either pattern, I'd use stable IDs, idempotent loads, input validation, retries, and a way to replay failed items, with control totals reconciled back to the source. Failed syncs need visible status and a clear recovery path so teams can tell when a warehouse event saved locally versus when the finance sync is still pending. I'd also nail down alerting, retention, permissions, and recovery SLAs before picking the integration design.
## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
A forecast isn't very useful if people can't see the assumptions behind it. I'd anchor costs to operational drivers—order volume and mix, labor hours, storage use, travel distance, energy, capacity, and seasonality—and factor in rate and contract changes (labor, fuel, rent, carrier rates), since volume can be spot-on and a forecast can still miss if unit rates shift.

Actuals, approved budgets, and forecasts should stay separate, with versioning and effective dates so variances can be traced later. I'd clarify who owns each assumption, how often forecasts are updated, the planning horizon, and which scenarios matter, showing ranges or a few clear scenarios so uncertainty isn't hidden. Starting with a focused driver-based model, back-testing it against past periods and finance-approved totals, and expanding as data matures makes more sense than overbuilding early—especially since the current warehouse registry doesn't have enough operating or cost history on its own for reliable forecasting.
## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
Even when the business unit code is reused, the old and new warehouses need separate technical IDs. Past cost records should stay linked to the old warehouse ID—the business unit code is a reporting label, not a primary key to reassign to the new site. I'd record the replacement link and effective date, archive the old warehouse, and create the new one without rewriting historical cost rows. That way reports can show each warehouse's period cleanly or roll them up under the business unit when needed.

The budget for the move also needs to cover transition costs alongside steady-state run costs: overlapping rent or operations, moving stock, temporary freight, contract exits, decommissioning, and write-offs. I'd check with Finance on when costs shift to the new site, how transferred inventory is valued, who owns overlap spend, and whether the business-unit budget runs annually or from a specific cutover date. Once live, I'd track actual cost and service metrics against plan and investigate variances early.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
