# Spec: All

Create all specifications for: **$ARGUMENTS**

## What This Does

Runs the complete specification phase WITH ITERATION LOOPS:

```
┌─────────────────────────┐
│  1. REQUIREMENTS (PM)   │  What & Why (DRAFT)
│     Version 1.0 DRAFT   │
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│ 2. DESIGNER FEEDBACK    │  Review DRAFT, ask questions
│    (Designer reads PRD) │
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│ 3. REQUIREMENTS (PM)    │  What & Why (FINAL - clarified)
│    Version 1.1 FINAL    │  ← Incorporated designer feedback
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│ 4. DESIGN (Designer)    │  How it looks (based on clear reqs)
│    Version 1.0          │
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│ 5. FEASIBILITY (Dev)    │  Technical validation
│    GO / WITH CHANGES    │  ← May loop back to Design if issues
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│ 6. ANALYTICS (DS)       │  How to measure (after design validated)
│    Version 1.0          │
└─────────────────────────┘
```

**KEY DIFFERENCE:** Requirements are reviewed by Designer BEFORE finalization.
This catches ambiguity early, preventing misaligned specs.

## Output

When complete, you'll have:

```
internal-documentation/temp/
├── prd/$ARGUMENTS/
│   └── requirements.md
├── ux/$ARGUMENTS/
│   └── *-screen.md
└── analytics/$ARGUMENTS/
    └── event-spec.md
```

## Workflow (ITERATIVE - Not Linear)

### Phase 1: Requirements (DRAFT)
**@agent-android-product-manager** creates DRAFT PRD
- Brainstorm requirements with you
- Document user stories and edge cases
- **Mark as DRAFT** (not final yet)
- **Output:** requirements.md (v1.0 DRAFT)

---

### Phase 2: Design Feasibility Review (NEW - Iteration Loop)
**@agent-android-designer** reads DRAFT PRD and provides feedback
- Identify unclear requirements
- Propose initial UX direction
- **Flag ambiguities** that would block design

**Designer agent asks:**
- "FR-B2-003 says 'nested groups' - how many levels? Visual hierarchy?"
- "FR-A1-001 says 'intuitive' - what specific interaction?"
- "FR-C2-003 says 'sync' - real-time or batch? Conflict resolution?"

**Output:** Feedback document with questions for PM

---

### Phase 3: Requirements (FINAL - After Designer Feedback)
**@agent-android-product-manager** revises PRD based on designer feedback
- Incorporate designer questions
- Clarify ambiguous requirements
- Add missing details discovered during UX thinking
- **Mark as FINAL**
- **Version:** requirements.md (v1.1 FINAL)

**Changelog entry:**
```
Version 1.1: Incorporated designer feedback
- Clarified FR-B2-003: Max 3 levels, 16dp indentation per level
- Added FR-B2-004: Specify nested group collapse behavior
- Removed "intuitive" vague wording, specified exact gestures
```

---

### Phase 4: Design (Now Based on Clear Requirements)
**@agent-android-designer** creates UX specs
- Read FINAL PRD (now clarified)
- Design screens and flows with confidence
- Define all UI states
- **Checkpoint:** Confirm design before proceeding
- **Output:** design-spec.md (v1.0)

---

### Phase 5: Feasibility Check (NEW - Technical Validation)
**@agent-android-developer** validates design is implementable
- Quick technical spike (not full implementation)
- Identify platform limitations
- Check performance constraints
- **Output:** GO / GO WITH CHANGES / NO-GO

**If GO WITH CHANGES:**
- Designer revises spec based on technical constraints
- Example: "Infinite scroll → Paging 3 due to memory limits"
- Run `/spec-feasibility` → `/spec-revise design` → repeat

---

### Phase 6: Analytics (After Design Validated)
**@agent-android-data-scientist** creates event spec
- Read FINAL PRD + validated design
- Define events with confidence (no ambiguity)
- Specify properties and metrics
- **Checkpoint:** Confirm analytics spec
- **Output:** event-spec.md (v1.0)

## Next Step

After all specs complete, run:
```
/build-plan $ARGUMENTS
```

## When to Use This

- Starting a **new major feature**
- Feature needs full specification before coding

For smaller changes, use individual `/spec-*` commands.
