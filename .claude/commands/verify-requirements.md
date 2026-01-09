# Verify Requirements

Verify that an implementation matches its requirements specification.

## Usage

```
/verify-requirements <feature-name> [phase]
```

## Arguments

- `feature-name` (required): The feature to verify (e.g., `notification-rules`)
- `phase` (optional): Specific phase to verify (e.g., `3`). If omitted, verifies all phases.

## What This Command Does

This command invokes the **android-qa** agent to perform comprehensive requirements verification:

1. **Read Specifications** - Loads PRD, design spec, and analytics spec
2. **Audit Traceability Matrix** - Verifies status claims are accurate
3. **Spot-Check Implementations** - Goes to claimed code locations and verifies functionality
4. **Run Tests** - Executes relevant unit tests
5. **Verify Analytics** - Cross-references event-spec with implementation
6. **Generate Report** - Produces detailed verification report with recommendations

## Specification Locations

The command expects specifications in these locations:

```
internal-documentation/temp/prd/<feature>/
├── requirements.md           # Functional requirements (FR-XXX)
├── acceptance-criteria.md    # Acceptance criteria (AC-XXX)
├── traceability-matrix.md    # Implementation tracking
├── open-questions.md         # Resolved decisions
└── acceptance-test-matrix.md # Test mapping

internal-documentation/temp/design/<feature>/
├── design-spec.md            # Visual/UX specifications
└── user-flows.md             # Navigation and flows

internal-documentation/temp/analytics/<feature>/
└── event-spec.md             # Analytics events
```

## Output

The verification produces a report with:

- **Summary Table**: Total/Verified/Partial/Missing/Failed counts
- **Verified Requirements**: Confirmed working implementations
- **Partial Implementations**: What's missing and recommendations
- **Missing/Failed Requirements**: Items not implemented or broken
- **Analytics Gap Analysis**: Events not yet instrumented
- **Traceability Matrix Updates**: Corrections to make

## Example

```
/verify-requirements notification-rules
```

Output:
```markdown
# Verification Report: notification-rules

**Date:** 2026-01-08
**Phase(s) Verified:** All Phases
**Overall Status:** PARTIAL

## Summary

| Category | Total | Verified | Partial | Missing | Failed |
|----------|-------|----------|---------|---------|--------|
| Functional Requirements | 65 | 52 | 8 | 5 | 0 |
| Acceptance Criteria | 45 | 40 | 3 | 2 | 0 |
| Analytics Events | 25 | 20 | 2 | 3 | 0 |

## Recommendations

1. **Critical (Must Fix Before Release):**
   - FR-G-001: Import/Export not implemented

2. **High (Should Fix):**
   - FR-B1-003: Add bigText to search scope
```

## When to Use

- **After completing a phase** - Quick verification of phase requirements
- **After completing all phases** - Full feature verification
- **Before creating a PR** - Ensure nothing is missing
- **When user reports issues** - Verify claimed functionality works
- **After merging branches** - Check for regressions

## Integration with Build Workflow

This command is automatically invoked by `/build-auto` at these points:
- After each phase completes (phase-specific verification)
- After all phases complete (full verification)

You can also run it manually at any time.

---

## Instructions for Claude

When the user runs `/verify-requirements <feature-name> [phase]`, perform the following:

### Step 1: Validate Feature Exists

Check that specification files exist:
```bash
ls internal-documentation/temp/prd/$FEATURE_NAME/
ls internal-documentation/temp/design/$FEATURE_NAME/
ls internal-documentation/temp/analytics/$FEATURE_NAME/
```

If any are missing, inform the user which specs are missing.

### Step 2: Read Specifications

Read all specification files for the feature:
- `requirements.md` - Get list of FR-XXX requirements
- `traceability-matrix.md` - Get current implementation status
- `design-spec.md` - Understand expected behavior
- `event-spec.md` - Get analytics requirements

### Step 3: Invoke android-qa Agent

Use the Task tool to launch the android-qa agent:

```
Task(
  subagent_type="android-qa",
  prompt="""
  Verify the $FEATURE_NAME feature implementation.

  Phase to verify: $PHASE (or "all")

  Specification locations:
  - PRD: internal-documentation/temp/prd/$FEATURE_NAME/
  - Design: internal-documentation/temp/design/$FEATURE_NAME/
  - Analytics: internal-documentation/temp/analytics/$FEATURE_NAME/

  Perform full verification:
  1. Audit traceability matrix for status accuracy
  2. Spot-check all IMPLEMENTED requirements
  3. Run relevant unit tests
  4. Verify analytics coverage
  5. Generate verification report
  6. Propose traceability matrix updates
  """
)
```

### Step 4: Present Results

Display the verification report from the android-qa agent.

If there are critical issues:
- List them prominently
- Ask user if they want to fix them now

If verification passes:
- Confirm the feature is ready
- Suggest next steps (PR creation, etc.)

### Step 5: Update Traceability Matrix (if requested)

If the user wants to update the traceability matrix with verified statuses:
- Apply the corrections from the verification report
- Change IMPLEMENTED → VERIFIED for spot-checked items
- Change IMPLEMENTED → PARTIAL for incomplete items
- Change IMPLEMENTED → NOT_STARTED for missing items

---

## Quick Verification Mode

For faster verification (phase-only), use:

```
/verify-requirements notification-rules 3
```

This only verifies Phase 3 requirements, skipping other phases.

## Full Verification Mode

For comprehensive verification:

```
/verify-requirements notification-rules
```

This verifies all requirements across all phases.
