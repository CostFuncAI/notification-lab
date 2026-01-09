# Spec: Status

Check specification status for: **$ARGUMENTS**

## What This Does

Scans the specification directories and shows completion status of all spec phases for a feature.

## How to Check Status

For each phase, check if the directory exists and contains the expected files:

### PRD Phase
```
internal-documentation/temp/prd/$ARGUMENTS/
├── requirements.md          # Required
└── acceptance-criteria.md   # Optional
```
- **Complete:** `requirements.md` exists and contains "PRD COMPLETE" or substantial content
- **In Progress:** Directory exists but files are incomplete
- **Not Started:** Directory doesn't exist

### UX Phase
```
internal-documentation/temp/ux/$ARGUMENTS/
├── *-screen.md              # At least one screen spec
├── user-flows.md            # Optional
└── design-rationale.md      # Optional
```
- **Complete:** At least one `*-screen.md` file exists with "DESIGN COMPLETE"
- **In Progress:** Directory exists but files are incomplete
- **Not Started:** Directory doesn't exist

### Analytics Phase
```
internal-documentation/temp/analytics/$ARGUMENTS/
├── event-spec.md            # Required
└── dashboard-spec.md        # Optional
```
- **Complete:** `event-spec.md` exists with "ANALYTICS SPEC COMPLETE"
- **In Progress:** Directory exists but files are incomplete
- **Not Started:** Directory doesn't exist

### Plan Phase
```
internal-documentation/temp/plan/$ARGUMENTS/
├── overview.md              # Required
└── phase-*.md               # At least one phase file
```
- **Complete:** `overview.md` and at least one `phase-*.md` exist
- **In Progress:** Directory exists but files are incomplete
- **Not Started:** Directory doesn't exist

## Output Format

```
═══════════════════════════════════════════════════════════════
                    SPECIFICATION STATUS
                    Feature: $ARGUMENTS
═══════════════════════════════════════════════════════════════

Phase          Status              Location
─────────────────────────────────────────────────────────────────
PRD            ✅ Complete         internal-documentation/temp/prd/$ARGUMENTS/
UX             ✅ Complete         internal-documentation/temp/ux/$ARGUMENTS/
Analytics      ⏳ In Progress      internal-documentation/temp/analytics/$ARGUMENTS/
Plan           ❌ Not Started      -

═══════════════════════════════════════════════════════════════

📋 Summary:
   - 2 phases complete
   - 1 phase in progress
   - 1 phase not started

🔜 Next Step:
   Complete the Analytics phase by running:
   /spec-analytics $ARGUMENTS

═══════════════════════════════════════════════════════════════
```

## Status Icons

| Icon | Meaning |
|------|---------|
| ✅ | Complete - Ready for next phase |
| ⏳ | In Progress - Partially complete |
| ❌ | Not Started - Directory doesn't exist |
| ⚠️ | Issues Found - Exists but has problems |

## Workflow

1. Check each directory for existence
2. Check for required files in each directory
3. Look for completion markers in files
4. Determine next recommended action
5. Display formatted status report

## Next Steps Logic

| Current State | Recommended Next Step |
|---------------|----------------------|
| PRD not started | `/spec-requirements $ARGUMENTS` |
| PRD complete, UX not started | `/spec-design $ARGUMENTS` |
| UX complete, Analytics not started | `/spec-analytics $ARGUMENTS` |
| Analytics complete, Plan not started | `/build-plan $ARGUMENTS` |
| Plan complete | `/build-phase $ARGUMENTS 1` |

## Tips

- Run this anytime to check progress on a feature
- Use after returning to a feature you paused
- Helps identify what's blocking implementation
