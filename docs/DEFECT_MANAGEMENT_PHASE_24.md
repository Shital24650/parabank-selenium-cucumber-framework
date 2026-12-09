# Phase 24 — Advanced Defect Management

## Scope
This is a test-only defect-management exercise with synthetic banking scenarios. It does not report real product incidents or use customer data.

## Defect report quality
Every report captures:
- Unique defect ID and concise title.
- Ordered, reproducible steps.
- Expected versus actual result.
- Environment and evidence reference.

The model rejects blank required fields and empty/blank reproduction steps. Reproduction steps are defensively copied to keep the report stable.

## Severity versus priority
Severity describes impact; priority describes urgency/order of work. They are independent: a critical-impact defect can be assigned a lower scheduling priority in a documented triage decision, and a medium-impact defect can be prioritized sooner due to release timing.

## Lifecycle exercised
`NEW -> TRIAGED -> IN_PROGRESS -> FIXED -> READY_FOR_RETEST -> CLOSED`

If retest fails:
`READY_FOR_RETEST -> REOPENED -> IN_PROGRESS`

Duplicate and rejected dispositions require a linked defect or rationale. Terminal states cannot be dispositioned again. Direct closure and skipped lifecycle transitions are rejected.

## Synthetic defect register
`src/test/resources/data/phase-24-defect-register.csv` contains four fictional banking examples for triage discussion. Evidence references are placeholders, not real screenshots or incident records.

## Automated tests
Run:
```bash
mvn -Dtest=DefectWorkflowTest test
mvn test
```

The TestNG suite validates report completeness, defensive copying, severity/priority separation, lifecycle transitions, successful/failed retest, duplicate/rejected rationale, and terminal-state protection.

## Limitations
- No live Jira integration or production incident data is included in this phase.
- No actual service-level agreement timer, escalation engine, or release management integration is claimed.
- All defect examples and evidence references are synthetic.
