# Spec: Validate

Cross-validate all specifications for: **$ARGUMENTS**

## What This Does

Performs cross-spec validation to ensure consistency and completeness across all specification phases. This catches misalignments BEFORE implementation begins.

## When to Run

**CRITICAL: Run this BEFORE /build-plan**

Workflow:
```
/spec-requirements → /spec-design → /spec-analytics → /spec-validate → /build-plan
                                                            ↑
                                                     REQUIRED GATE
```

## Input

Reads all specifications for the feature:
```
internal-documentation/temp/prd/$ARGUMENTS/
├── requirements.md
├── acceptance-criteria.md
└── traceability-matrix.md

internal-documentation/temp/design/$ARGUMENTS/
├── design-spec.md
├── user-flows.md
└── component-library.md

internal-documentation/temp/analytics/$ARGUMENTS/
├── event-spec.md
└── dashboard-spec.md
```

## Validation Checks

### Check 1: PRD → UX Coverage

**Question:** Do all requirements have corresponding UX design?

**How to Validate:**
1. Read `requirements.md` and extract all FR-XXX IDs
2. Read all `design-spec.md` files and note which FR-XXX are mentioned
3. Identify orphaned requirements (FR with no design)

**Output:**
```
PRD → UX Coverage: 87% (26/30 requirements have UX)

✅ FR-A1-001: Sentence pattern matching → RuleEditorScreen.md:45
✅ FR-A1-002: Phrase matching → RuleEditorScreen.md:89
❌ FR-B2-003: Nested filter groups → NOT FOUND in any design spec
⚠️  FR-C1-005: Mentioned in user-flows.md but no screen spec
```

**BLOCKER if:** Any P0 requirement has no UX coverage.

---

### Check 2: UX → Analytics Coverage

**Question:** Do all user interactions have analytics events?

**How to Validate:**
1. Read all UX specs and extract:
   - All screens (should have ScreenViewed events)
   - All tappable elements (should have action events)
   - All user flows (should have funnel events)
2. Read `event-spec.md` and check coverage

**Output:**
```
UX → Analytics Coverage: 93% (14/15 interactions tracked)

Screens:
✅ RulesListScreen → ScreenViewed(Screen.RULES_LIST)
✅ RuleEditorScreen → ScreenViewed(Screen.RULE_EDITOR)

Interactions:
✅ "Create Rule" button → RuleCreationStarted
✅ "Save" button → RuleCreated / RuleEdited
❌ "Delete Rule" swipe action → NO EVENT DEFINED
✅ Filter toggle → FilterApplied

User Flows:
✅ Rule creation flow → Start/Complete/Abandon events exist
⚠️  Onboarding flow → NO EVENTS (add to event-spec.md)
```

**BLOCKER if:** Primary user actions (P0 flows) have no events.

---

### Check 3: Analytics → Privacy Compliance

**Question:** Are all events privacy-safe for cloud logging?

**How to Validate:**
1. Read `event-spec.md`
2. Check each event for PII in properties:
   - `package_name` → Should be LOCAL_ONLY
   - `title`, `text` → Should be LOCAL_ONLY
   - `notification_key`, `group_key` → Should be LOCAL_ONLY
   - Search queries → Should log `queryLength`, not `query`

**Output:**
```
Privacy Compliance: ⚠️  WARNINGS FOUND

✅ NotificationClicked: No PII properties
✅ FilterApplied: Only enum values
❌ BLOCKER: SearchPerformed has 'query' property (PII)
   Fix: Replace with 'queryLength: Int'
⚠️  RuleCreated has 'appPackageName' → Should be LOCAL_ONLY
```

**BLOCKER if:** Any Firebase event has PII properties.

---

### Check 4: Requirements → Design → Analytics Triangle

**Question:** Is there a complete chain from requirement to design to analytics?

**How to Validate:**
For each FR-XXX:
1. Check if design exists
2. Check if that design element has analytics
3. Verify chain is complete

**Output:**
```
Requirements Traceability: 80% (24/30 complete chains)

Complete Chains:
✅ FR-A1-001 → RuleEditorScreen (phrase input) → SearchPerformed event

Incomplete Chains:
❌ FR-B2-003 → NO DESIGN → NO ANALYTICS
⚠️  FR-A2-006 → RuleEditorScreen (app picker) → NO EVENT for app selection
⚠️  FR-C1-004 → SettingsScreen → NO FR REFERENCE in design (orphaned design?)
```

---

### Check 5: Acceptance Criteria Testability

**Question:** Can each AC-XXX be verified with the designed UX?

**How to Validate:**
1. Read `acceptance-criteria.md`
2. For each AC-XXX, check if the UX design allows the verification steps

**Output:**
```
Acceptance Criteria Testability: 90% (27/30 testable)

✅ AC-FC-005: "Phrase matching is case-insensitive"
   → RuleEditorScreen has phrase input field → TESTABLE

❌ AC-FC-012: "Show error when rule limit exceeded"
   → NO ERROR STATE in design-spec.md → NOT TESTABLE

⚠️  AC-UI-003: "Settings sync across devices"
   → Design shows settings screen but no sync indicator → PARTIALLY TESTABLE
```

**BLOCKER if:** P0 acceptance criteria cannot be tested with current design.

---

### Check 6: Naming Consistency

**Question:** Do event names, screen names, and FR references use consistent terminology?

**How to Validate:**
1. Extract terms from requirements (e.g., "notification rule", "filter", "action")
2. Check if design uses same terms
3. Check if analytics uses same terms

**Output:**
```
Naming Consistency: ⚠️  INCONSISTENCIES FOUND

Requirements → Design:
✅ "notification rule" → "Rule" (consistent)
⚠️  "filter group" → "advanced filter" (terminology drift)
❌ "action" (in PRD) → "response" (in design) → INCONSISTENT

Design → Analytics:
✅ "RulesListScreen" → ScreenViewed(Screen.RULES_LIST) (consistent)
⚠️  "app picker" (design) → "package_selector" (analytics) → RENAME?
```

---

## Output Format

```
═══════════════════════════════════════════════════════════════
                   SPECIFICATION VALIDATION
                     Feature: $ARGUMENTS
═══════════════════════════════════════════════════════════════

Check                          Status    Coverage    Blockers
─────────────────────────────────────────────────────────────────
PRD → UX Coverage              ⚠️  Warn    87%         1
UX → Analytics Coverage        ✅ Pass    93%         0
Analytics Privacy              ❌ FAIL    N/A         2
Requirements Triangle          ⚠️  Warn    80%         1
Acceptance Testability         ✅ Pass    90%         0
Naming Consistency             ⚠️  Warn    N/A         3

═══════════════════════════════════════════════════════════════

🚨 BLOCKERS (Must Fix Before /build-plan):

1. Privacy Violation: SearchPerformed event has 'query' property
   Location: internal-documentation/temp/analytics/$ARGUMENTS/event-spec.md:45
   Fix: Replace 'query: String' with 'queryLength: Int'

2. Privacy Violation: RuleCreated has 'appPackageName' in Firebase events
   Location: internal-documentation/temp/analytics/$ARGUMENTS/event-spec.md:67
   Fix: Mark appPackageName as LOCAL_ONLY or remove from Firebase processor

3. Missing Design: FR-B2-003 (nested filter groups) has no UX design
   Location: PRD mentions requirement, no corresponding design spec
   Fix: Run /spec-revise design to add nested groups UI

⚠️  WARNINGS (Should Fix but Not Blocking):

1. Missing Analytics: "Delete Rule" swipe action has no event
   Fix: Add RuleDeleted event to event-spec.md

2. Terminology Drift: "action" (PRD) vs "response" (design)
   Fix: Align terminology across all specs

3. FR-A2-006: App selection has design but no analytics event
   Fix: Add AppSelected event to event-spec.md

═══════════════════════════════════════════════════════════════

📊 Summary:
   - 2 BLOCKERS must be resolved
   - 3 WARNINGS should be addressed
   - 4/6 checks passed
   - DO NOT proceed to /build-plan until blockers resolved

🔜 Next Steps:
   1. Fix privacy violations in event-spec.md
   2. Add missing UX design for FR-B2-003
   3. Re-run /spec-validate to confirm fixes
   4. Once all BLOCKERS resolved, run /build-plan

═══════════════════════════════════════════════════════════════
```

## Validation Logic

Perform validations in this order:

### Step 1: File Existence Check
```bash
# Check all required files exist
ls internal-documentation/temp/prd/$ARGUMENTS/requirements.md
ls internal-documentation/temp/design/$ARGUMENTS/design-spec.md
ls internal-documentation/temp/analytics/$ARGUMENTS/event-spec.md
```

If any missing, report and STOP.

### Step 2: Parse Requirements
```
1. Read requirements.md
2. Extract all FR-XXX using regex: FR-[A-Z][0-9]+-[0-9]+
3. Extract priority (P0, P1, P2) for each FR
4. Store in map: {FR-XXX → priority}
```

### Step 3: Parse Design
```
1. Read all *-screen.md and user-flows.md files
2. Search for FR-XXX references
3. Extract all interactive elements (buttons, inputs, toggles)
4. Store: {FR-XXX → [screen locations]}
```

### Step 4: Parse Analytics
```
1. Read event-spec.md
2. Extract all event names and properties
3. Check processor routing (Firebase vs LOCAL_ONLY)
4. Store: {EventName → [properties, processor]}
```

### Step 5: Cross-Reference
```
For each FR-XXX:
  If priority == P0:
    REQUIRE design coverage
    REQUIRE analytics coverage (if user-facing)

  If design exists:
    Check if interactive elements have events

  If analytics exists:
    Check for PII in properties
    Check naming conventions
```

### Step 6: Generate Report
Use the output format above with specific findings.

---

## Automated Validation Rules

### Rule: Privacy Hard-Block
**Trigger:** Any event routed to Firebase has properties: `package_name`, `title`, `text`, `notification_key`, `group_key`, `query`

**Action:** BLOCKER - Must be LOCAL_ONLY or removed

---

### Rule: P0 Requirement Coverage
**Trigger:** Any FR with priority P0 has no design or analytics

**Action:** BLOCKER - Must add design/analytics

---

### Rule: Orphaned Design
**Trigger:** Screen or component in design has no FR-XXX reference

**Action:** WARNING - Document which FR justifies this design

---

### Rule: Silent Interaction
**Trigger:** Tappable element in design has no corresponding event

**Action:** WARNING - Add analytics event or mark as "no tracking needed"

---

## Integration with Workflow

Update `/spec-all` to include validation:

```
/spec-requirements → /spec-design → /spec-analytics → /spec-validate → /build-plan
```

If `/spec-validate` finds BLOCKERS, do not proceed to `/build-plan`.

---

## Tips

- **Run early:** Catches misalignments when they're cheap to fix
- **Re-run after changes:** If you revise specs, re-validate
- **Treat BLOCKERS seriously:** Privacy violations and missing P0 coverage will cause rework later
- **Warnings are guidance:** Address when practical, but don't block on them
