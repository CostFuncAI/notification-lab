# Build: Plan Next Phase

Create detailed plan for the NEXT phase of: **$ARGUMENTS**

## What This Does

Implements **Rolling Wave Planning** - plan the next phase in detail while keeping future phases as high-level outlines. This allows the plan to adapt to learnings from implementation instead of rigidly following an outdated waterfall plan.

## Philosophy

> "Plans are useless, but planning is indispensable." - Eisenhower

**The Problem with Upfront Planning:**
- `/build-plan` creates 8 detailed phases upfront
- But reality emerges during Phases 1-2:
  - Requirements weren't as clear as thought
  - Design needs adjustment based on technical constraints
  - Dependencies discovered mid-implementation
- Phases 6-8 plans become outdated before you reach them

**Rolling Wave Solution:**
- Plan NEXT phase in detail (actionable tasks)
- Keep future phases as outlines (high-level goals)
- Update outlines based on learnings after each phase
- Adapts to reality without losing direction

---

## When to Use

**Run this command AFTER completing each phase:**

```
Phase 1 complete → /build-plan-next <feature>  # Plans Phase 2 in detail
Phase 2 complete → /build-plan-next <feature>  # Plans Phase 3 in detail
...
```

**DO NOT use for initial planning - use `/build-plan` for that.**

---

## Input

Reads existing plan and implementation status:

```
internal-documentation/temp/plan/$ARGUMENTS/
├── overview.md              # Current status, what's done
├── phase-1-data.md          # COMPLETED (detailed)
├── phase-2-repository.md    # IN PROGRESS (detailed)
├── phase-outline.md         # Remaining phases (high-level outline)
└── learnings.md             # NEW: What changed from original plan
```

---

## Workflow

### Step 1: Review Completed Work

Analyze what was actually implemented vs. what was planned:

**Questions to ask:**
1. **Scope Changes:** Did Phase N implement everything planned? If not, what was deferred?
2. **New Requirements:** Did implementation reveal missing requirements?
3. **Technical Constraints:** Did we discover blockers or better approaches?
4. **Time Estimates:** Were estimates accurate? Adjust for next phase.

**Output:**
```
Phase 1 Review:
- Planned: 5 tasks (data models, Room entities, DAOs, migrations, tests)
- Implemented: 4 tasks (deferred migrations to Phase 2)
- New discovery: Need TypeConverter for enum serialization (add to Phase 2)
- Time estimate accuracy: 80% (took 25% longer than planned)
```

---

### Step 2: Update Learnings Document

Create or update `learnings.md` to track what's changed:

```markdown
# Implementation Learnings: $ARGUMENTS

## Phase 1: Data Layer (COMPLETED)

### What Changed from Plan
- **Deferred:** Database migrations (complex, need more time)
- **Added:** TypeConverter for RuleAction enum
- **Discovered:** Notification table needs composite index for performance

### Impact on Future Phases
- Phase 2 must include migration implementation
- Phase 3 repository needs to handle backward compatibility

### Time Adjustments
- Planned: 8 hours | Actual: 10 hours | Variance: +25%
- Adjust Phase 2 estimates by 1.25x multiplier

---

## Phase 2: Repository Layer (PLANNED NEXT)

[Details will be filled after Phase 2 completion]
```

---

### Step 3: Plan Next Phase in Detail

Use the Plan agent to create detailed tasks for the NEXT phase:

**Invoke Plan agent with:**

```
Update implementation plan for $ARGUMENTS

## Context

We have completed Phase [N]. Now plan Phase [N+1] in detail.

## Completed Phases

[Summary of what's done from overview.md]

Phase 1: Data Layer - COMPLETED
- Created: Rule entity, NotificationData model, RuleDao
- Deferred: Database migrations (complex)
- Time: 10 hours (planned: 8 hours)

## Learnings from Implementation

[Content from learnings.md]

Key discoveries:
1. Need TypeConverter for enum serialization
2. Notification table needs composite index
3. Migrations more complex than expected

## Next Phase to Plan: Phase [N+1]

Create detailed tasks for Phase [N+1], incorporating learnings.

**Required:**
1. Address deferred items from previous phases
2. Include newly discovered requirements
3. Adjust time estimates based on actual variance
4. Specify dependencies on completed work

**Output:**
- Detailed task list with file paths and line-level changes
- Prerequisites from completed phases
- Acceptance criteria for each task
- Realistic time estimates (adjusted)
```

**Agent creates:**
```
internal-documentation/temp/plan/$ARGUMENTS/phase-[N+1]-[name].md
```

---

### Step 4: Update Future Phase Outlines

Revise high-level outlines for remaining phases based on learnings:

**Example:**

Before Phase 1:
```markdown
Phase 6: UI Layer
- Create RuleListScreen composable
- Create RuleEditorScreen composable
- Implement all UI states
```

After Phase 1 (discovered enum serialization issue):
```markdown
Phase 6: UI Layer
- Create RuleListScreen composable
- Create RuleEditorScreen composable
- Add enum display mapping (new: discovered in Phase 1)
- Implement all UI states
- NOTE: Enums now use string serialization, update UI accordingly
```

Update `phase-outline.md` with revised outlines.

---

## Output

After running `/build-plan-next`, you'll have:

```
internal-documentation/temp/plan/$ARGUMENTS/
├── overview.md              # Updated with Phase N completion status
├── phase-1-data.md          # COMPLETED (detailed)
├── phase-2-repository.md    # READY (detailed, updated with learnings)  ← NEW
├── phase-outline.md         # Updated outlines for Phase 3-8
└── learnings.md             # Updated with Phase 1 discoveries
```

---

## Benefits Over Upfront Planning

| Upfront Planning (/build-plan only) | Rolling Wave (/build-plan-next) |
|--------------------------------------|----------------------------------|
| Plan all 8 phases upfront | Plan next phase based on reality |
| Phases 6-8 outdated by the time you reach them | Phases adapt to discoveries |
| Waterfall (rigid) | Agile (adaptive) |
| Assumes perfect foresight | Embraces uncertainty |
| Deferred items lost | Deferred items tracked to next phase |
| Time estimates never improve | Estimates improve each phase |

---

## Example Workflow

```bash
# Initial planning (once)
/spec-all notification-rules
/spec-validate notification-rules
/build-plan notification-rules              # Creates 8 phase outlines

# Implement Phase 1
/build-phase notification-rules 1           # Build Phase 1
# ... implementation happens ...
# Phase 1 complete

# Plan Phase 2 based on Phase 1 learnings
/build-plan-next notification-rules         # Detailed Phase 2 plan, updated outlines

# Implement Phase 2
/build-phase notification-rules 2
# ... implementation happens ...
# Phase 2 complete

# Plan Phase 3 based on Phase 1-2 learnings
/build-plan-next notification-rules         # Detailed Phase 3 plan

# Continue...
```

---

## Integration with /build-phase

Update `/build-phase` to recommend `/build-plan-next` after completion:

```markdown
# At end of /build-phase

Phase N complete!

Next steps:
1. Review what changed during this phase
2. Run: /build-plan-next $ARGUMENTS
3. Once next phase is planned, run: /build-phase $ARGUMENTS N+1
```

---

## Validation Before Planning Next Phase

**Before creating next phase plan, verify:**

```bash
# 1. Current phase is actually complete
ls internal-documentation/temp/plan/$ARGUMENTS/phase-N-*.md
# Check status: all tasks marked [x] complete

# 2. Current phase passed review
git log -1 --grep="Phase N"  # Was code committed?
./gradlew testDemoDebug      # Do tests pass?

# 3. Traceability matrix updated
cat internal-documentation/temp/prd/$ARGUMENTS/traceability-matrix.md
# Check: FR-XXX from Phase N are marked IMPLEMENTED
```

**If current phase incomplete:**
- DO NOT plan next phase
- Finish current phase first
- You can't learn from incomplete work

---

## Tips

**DO:**
- Run after EVERY phase completion
- Honest retrospective - what ACTUALLY happened vs. plan
- Adjust estimates based on actual time taken
- Carry forward deferred items explicitly
- Update outlines for future phases with discoveries

**DON'T:**
- Skip this step - "we'll just follow the original plan"
- Plan multiple phases ahead again (defeats the purpose)
- Ignore deferred items - they accumulate tech debt
- Assume estimates will suddenly become accurate (adjust multipliers)

---

## Phase Outline Template

Use this format for `phase-outline.md`:

```markdown
# Phase Outlines: $ARGUMENTS

## Phase 3: Domain Layer (NEXT - awaiting Phase 2 completion)

**Goal:** Create use cases for rule management

**High-Level Tasks:**
- GetRulesUseCase
- CreateRuleUseCase
- UpdateRuleUseCase
- DeleteRuleUseCase
- **NEW:** ValidateRuleUseCase (discovered in Phase 1)

**Dependencies:**
- Phase 2 repositories must be complete
- Validation logic needs enum serialization from Phase 1

**Estimated Duration:** 12 hours (adjusted: 1.25x multiplier from Phase 1-2 actuals)

**Deferred Items from Previous Phases:**
- [None yet]

**Known Risks:**
- Validation rules complex (might need separate phase)

---

## Phase 4: Feature Module Setup (FUTURE - outline)

**Goal:** Create api/impl module structure

[Less detail - will be refined after Phase 3]

---

[Continue for remaining phases...]
```

---

This rolling wave approach prevents the "plan rotting" problem where detailed upfront plans become obsolete before you execute them.
