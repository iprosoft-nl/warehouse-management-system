# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

I would start by agreeing what a “cost” means to Finance and at what level it needs to be reported. Labor, freight, inventory carrying cost, and overhead arrive from different systems and follow different accounting rules. Some costs can be assigned directly to a warehouse or store; shared costs need an agreed driver, such as labor hours, pallet-days, or order volume. If those rules are left implicit, two reports can both be internally consistent and still disagree.

A lesson I would bring to this work is to settle the allocation policy before building reports. A dashboard can make a disagreement visible; it cannot decide whether rent should be allocated by floor space, pallet-days, or order volume.

I would keep the underlying cost entries traceable to their source and to stable warehouse and store IDs. Business labels can change, and warehouse codes can be reused, so they should not be the only link to history. Before building the allocation, I’d ask: Are we reporting actuals, accruals, or both? How are transfers, returns, and shared transport handled? Which system owns each figure? What level of reconciliation is acceptable, and who signs off on the allocation rules? I would also confirm whether there is an existing ledger or cost model to extend; this application currently manages operational records rather than costs.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

I would establish a baseline before proposing savings: cost per order or unit, service levels, warehouse utilization, labor productivity, transfer distance, expedited freight, and damage or stockout rates. Then I’d look for the drivers behind the numbers. Low utilization may point to a space or network decision; overtime may point to scheduling or demand variability. The remedy depends on the cause.

I’d rank opportunities by expected savings, confidence in the estimate, implementation effort, and customer or operational risk. A pilot is useful when the outcome can be measured against a comparable period or site. I would track delivery time, availability, and damage alongside spend, with agreed service limits for judging the result. Before a pilot, I’d agree who owns the change, how long to measure it, and what result would justify rolling it out. I’d report cash savings separately from capacity freed for other work, since they affect the budget differently.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

The finance system should remain authoritative for booked costs and accounting periods; the fulfillment tool should supply the operational context that explains those costs. Linking the two gives Finance a way to reconcile spend by warehouse, store, product, or activity, and gives operations a more timely view of how decisions affect cost. It also reduces manual re-entry and competing spreadsheets.

I would confirm the ERP and source systems, cost-center and account mappings, ownership of corrections, and the latency Finance actually needs. I’d set latency from each use case: operational alerts may need near-real-time data, while ledger close may work on a scheduled batch. For either event or batch delivery, I’d use stable IDs, idempotent imports, validation, retries, and a way to replay failures. Each transfer should reconcile control totals back to its source. A downstream delivery failure needs its own status and recovery path so everyone can see when the warehouse change committed and the finance sync is still pending. I’d also agree on alert ownership, retention, access controls, and recovery expectations before choosing an integration mechanism.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

Forecasts are only useful when their assumptions are visible. I’d connect cost to operational drivers such as order volume and mix, labor hours, storage utilization, distance traveled, energy use, capacity, and seasonality. Rates and contracts matter too: a forecast can miss even when the volumes are right if labor, fuel, rent, or carrier prices have changed.

The system should keep actuals, approved budgets, and forecasts separate, with versions and effective dates so a variance can be explained later. I’d ask who owns each assumption, how often the forecast changes, what horizon is needed, and which scenarios matter to planning. I’d show a range or a few explicit scenarios so uncertainty is visible. I would start with a small driver-based model, validate it against historical periods and finance-approved totals, and expand only when the data supports it. The current warehouse registry does not contain enough operating or cost history to produce a reliable forecast on its own.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

The old and new warehouses need separate technical identities even though the business unit code is reused. Historical cost entries should continue to point to the old warehouse record; the code is a reporting label, not a key that should be reassigned to the new operation. I would record the replacement relationship and its effective date, archive the old record, and create the new one without rewriting the old cost history. Reports can then show each warehouse’s period separately and offer a combined business-unit view when that is useful.

The replacement budget should cover transition costs alongside steady-state costs: parallel rent or operations, inventory movement, temporary transport, contract termination, decommissioning, and possible write-offs. I’d confirm with Finance when costs move to the new unit, how transferred inventory is valued, who owns overlapping spend, and whether the business-unit budget is annual or tied to a specific effective date. After the move, I’d compare actual cost and service measures with the approved plan and investigate variances while there is still time to act.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.

## Information I would gather before setting scope

I’d first ask what decision this tool is expected to improve and how success will be measured: lower cost per order, fewer unexplained variances, a faster close, or better capacity planning. I’d map the current process with the people who operate warehouses and stores and the Finance team, then identify which system owns operational facts, booked costs, budgets, and forecasts.

The next questions are about the reporting rules and boundaries: cost categories and allocation drivers; currency and accounting period; treatment of transfers, returns, and warehouse replacement; required reporting grain; and who approves changes to those rules. I’d also confirm the number of sites and transactions, required latency, historical retention, access and audit needs, integration failure handling, and support ownership. Finally, I’d agree what belongs in the first release and what can wait. The current application is a warehouse and store registry, so a cost ledger, financial integrations, and forecasting would each need explicit scope, source data, and an accountable owner before they are treated as small extensions.
