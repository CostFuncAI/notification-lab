# Spec: Analytics

Define analytics events for: **$ARGUMENTS**

## What This Does

Invokes the **Data Scientist** agent to:
- Read your PRD and UX specs
- Define what events to track
- Specify properties for each event
- Define success metrics
- Create implementation checklist for developer

## Prerequisites

Run these first if not done:
```
/spec-requirements $ARGUMENTS
/spec-design $ARGUMENTS
```

## Input

```
internal-documentation/temp/prd/$ARGUMENTS/
internal-documentation/temp/ux/$ARGUMENTS/
```

## Output

```
internal-documentation/temp/analytics/$ARGUMENTS/
├── event-spec.md            # Events with properties
└── dashboard-spec.md        # Key metrics (optional)
```

## Workflow

1. **@agent-android-data-scientist** reads PRD + UX specs
2. Maps every interaction to an event
3. Defines properties and success metrics
4. You review and iterate
5. **MANDATORY: Agent performs self-review audit**
6. Agent provides self-review verdict (PASS/PASS WITH NOTES/FAIL)
7. **If FAIL**: Resolve critical gaps before proceeding
8. **If PASS or PASS WITH NOTES**: Final spec written to output location

## Self-Review Enforcement

The Data Scientist agent MUST execute its Self-Review Protocol before handoff:

**Critical Checks (BLOCKERS if missing):**
- [ ] **No PII in cloud events** (package_name, title, text stay LOCAL_ONLY)
- [ ] **Event naming follows conventions** (PascalCase, [Entity][Action] pattern)
- [ ] **All screens have ScreenViewed events**
- [ ] **All tappable elements have action events**
- [ ] **All user flows have funnel events** (start/complete/abandon)
- [ ] **Properties are bounded** (enums preferred over free-form strings)
- [ ] **Context properties included** (tab, position, filters)

**Expected Output:**
```
SELF-REVIEW VERDICT: PASS | PASS WITH NOTES | FAIL

Critical Checks:
- Privacy compliance: ✅ (No PII in Firebase events)
- Naming conventions: ✅ (All events follow [Entity][Action] pattern)
- Event coverage: ✅ (15 events, all screens + flows covered)
- Property schema: ⚠️ (2 high-cardinality properties need enums)
- Processor routing: ✅ (Firebase/Local ML/App Stats correctly assigned)

Events: 15 events defined
UX Coverage: All screens + interactions have events

Downstream Ready:
- Developer can implement: YES (with property enum fix)
- Analytics will be queryable: YES
- Privacy review: PASSED
```

**If FAIL verdict**: Stop workflow, address gaps (especially privacy), then re-run.

## Next Step

After this completes, run:
```
/build-plan $ARGUMENTS
```

## Tips

- Every user action should have a corresponding event
- Don't log PII (personal identifiable information)
- Think about what questions you want data to answer
