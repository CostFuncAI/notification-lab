# Spec: Design

Create UX design specifications for: **$ARGUMENTS**

## What This Does

Invokes the **Designer** agent to:
- Read your PRD (requirements)
- Design user flows and screen layouts
- Specify all UI states (Loading, Success, Error, Empty)
- Define interactions and animations
- Document accessibility requirements

## Prerequisites

Run this first if not done:
```
/spec-requirements $ARGUMENTS
```

## Input

```
internal-documentation/temp/prd/$ARGUMENTS/
```

## Output

```
internal-documentation/temp/ux/$ARGUMENTS/
├── *-screen.md              # Screen specifications
├── user-flows.md            # Navigation flows
└── design-rationale.md      # Design decisions
```

## Workflow

1. **@agent-android-designer** reads your PRD
2. Creates screen specs and user flows
3. You review and iterate
4. **MANDATORY: Agent performs self-review audit**
5. Agent provides self-review verdict (PASS/PASS WITH NOTES/FAIL)
6. **If FAIL**: Resolve critical gaps before proceeding
7. **If PASS or PASS WITH NOTES**: Final specs written to output location

## Self-Review Enforcement

The Designer agent MUST execute its Self-Review Protocol before handoff:

**Critical Checks (BLOCKERS if missing):**
- [ ] **Onboarding screens designed** (not just "proposed flow")
- [ ] **All UI states specified** (Loading, Success, Error, Empty)
- [ ] **Touch targets 48dp minimum** for all interactive elements
- [ ] **Color + non-color identifiers** (icons, text, patterns)
- [ ] **Screen reader announcements** written for key flows
- [ ] **Micro-animations specified** (duration, easing, elements)
- [ ] **Custom illustrations described** (not placeholder text)
- [ ] **Celebration moments designed** (first success, milestones)

**Expected Output:**
```
SELF-REVIEW VERDICT: PASS | PASS WITH NOTES | FAIL

Critical Checks:
- Onboarding designed: ✅ (3 screens with illustrations)
- Accessibility complete: ✅ (touch targets, descriptions, focus order)
- Delight moments: ✅ (confetti animation, haptics specified)
- Color dependency: ⚠️ (categories need icons added)
- State completeness: ✅ (Loading, Success, Error, Empty, Offline)

Screens: 5 screens documented
PRD Coverage: All FR-XXX requirements have UX coverage

Downstream Ready:
- Data Scientist can define events: YES
- Developer can implement: YES (with noted color dependency fix)
```

**If FAIL verdict**: Stop workflow, address gaps, then re-run.

## Next Step

After this completes, run:
```
/spec-analytics $ARGUMENTS
```

## Tips

- Review each screen spec carefully
- Ask for alternatives if a design doesn't feel right
- Ensure all states are covered (empty, error, offline)
