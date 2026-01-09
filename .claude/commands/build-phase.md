# Build: Phase

Implement phase **$ARGUMENTS** (format: `<feature> <phase-number>`)

Example: `/build-phase notification-rules 1`

---

## What You Must Do

When the user runs this command, you must orchestrate the implementation of all tasks in the specified phase by invoking the **android-developer** and **android-reviewer** agents.

---

## Step 1: Parse Arguments

Extract:
- `<feature>` - Feature name (e.g., "notification-rules")
- `<phase-number>` - Phase number (e.g., 1, 2, 3...)

---

## Step 2: Verify Prerequisites

Check that these files exist:

```bash
# Phase plan
ls internal-documentation/temp/plan/<feature>/phase-<N>.md

# Specifications (developer and reviewer need these)
ls internal-documentation/temp/prd/<feature>/requirements.md
ls internal-documentation/temp/design/<feature>/design-spec.md
ls internal-documentation/temp/analytics/<feature>/event-spec.md
```

If the phase plan is missing, tell user to run `/build-plan <feature>` first.

---

## Step 3: Read the Phase Plan

Read the phase plan to understand what tasks need to be implemented:

```
internal-documentation/temp/plan/<feature>/phase-<N>.md
```

The phase plan contains tasks in this format:
```markdown
### Task X.Y: [Task Name]
**Description:** What to build
**Requirements:** FR-XXX, FR-YYY
**Files to Create:** ...
**Files to Modify:** ...
**Tests Required:** ...
```

---

## Step 4: Implement Each Task (ONE Task at a Time)

**IMPORTANT - Review Timing:**
- Implement ONE task
- Review that ONE task immediately
- Fix issues if rejected
- THEN move to next task

**DO NOT batch multiple tasks before review** - that causes compounding errors.

---

For EACH task in the phase plan:

### 4.1 Invoke Developer Agent

Use the Task tool to invoke the android-developer agent:

```
subagent_type: "android-developer"
description: "Implement Task X.Y for <feature>"
prompt: [Use template below]
```

**Developer Agent Prompt Template:**

```
Implement Task X.Y from the phase plan: [Task Name]

FEATURE: <feature>

SPECIFICATIONS (READ THESE FIRST):
- Requirements: internal-documentation/temp/prd/<feature>/requirements.md
- Acceptance Criteria: internal-documentation/temp/prd/<feature>/acceptance-criteria.md
- Traceability Matrix: internal-documentation/temp/prd/<feature>/traceability-matrix.md
- Design Spec: internal-documentation/temp/design/<feature>/design-spec.md
- User Flows: internal-documentation/temp/design/<feature>/user-flows.md
- Analytics Events: internal-documentation/temp/analytics/<feature>/event-spec.md

TASK DETAILS FROM PHASE PLAN:
[Copy the full task details from phase-<N>.md here, including:
- Description
- Requirements (FR-XXX)
- Acceptance Criteria (AC-XXX)
- Files to Create
- Files to Modify
- Tests Required
- Dependencies]

REQUIREMENTS:
1. Read ALL specifications above BEFORE writing code
2. Implement EXACTLY what the design spec describes (no scope creep)
3. Fire EXACTLY the analytics events from event-spec.md
4. Write tests for every class you create (MANDATORY - no exceptions)
5. Localize all user-facing strings to all 10 languages (MANDATORY)
6. **UPDATE TRACEABILITY MATRIX (MANDATORY - BLOCKING):**
   - Open internal-documentation/temp/prd/<feature>/traceability-matrix.md
   - For EACH FR-XXX you implemented:
     * Set Status to "IMPLEMENTED"
     * Add Implementation Location with file:line format (e.g., "RuleEditorScreen.kt:45-89")
     * Add Test Location with file:line format (e.g., "RuleEditorViewModelTest.kt:23-67")
   - Open internal-documentation/temp/prd/<feature>/acceptance-test-matrix.md
   - For EACH AC-XXX corresponding to implemented FR-XXX:
     * Set Test Status to "PASSING"
     * Add Test Location
7. Map code to FR-XXX and AC-XXX IDs

**TRACEABILITY UPDATE VERIFICATION:**
Before completing, verify traceability was updated:
- All FR-XXX from task have Status = IMPLEMENTED (not blank)
- All have Implementation Location with line numbers (not just filename)
- All have Test Location filled in
- Example GOOD entry: "FR-A1-001 | Sentence pattern | IMPLEMENTED | RuleEditorScreen.kt:45-89 | RuleEditorViewModelTest.kt:23 |"
- Example BAD entry (REJECT): "FR-A1-001 | Sentence pattern | IMPLEMENTED | RuleEditorScreen.kt | | |"

After implementation, provide:
- List of files created/modified
- Test files created
- FR-XXX requirements implemented WITH EXACT FILE:LINE LOCATIONS
- AC-XXX criteria satisfied WITH TEST LOCATIONS
- Confirmation that traceability-matrix.md was updated
```

### 4.2 Wait for Developer Agent

Wait for the developer agent to complete the task.

### 4.3 Invoke Reviewer Agent

After developer completes, invoke the android-reviewer agent:

```
subagent_type: "android-reviewer"
description: "Review Task X.Y implementation for <feature>"
prompt: [Use template below]
```

**Reviewer Agent Prompt Template:**

```
Review the implementation of Task X.Y: [Task Name]

FEATURE: <feature>

SPECIFICATIONS (READ THESE FIRST):
- Requirements: internal-documentation/temp/prd/<feature>/requirements.md
- Acceptance Criteria: internal-documentation/temp/prd/<feature>/acceptance-criteria.md
- Traceability Matrix: internal-documentation/temp/prd/<feature>/traceability-matrix.md
- Design Spec: internal-documentation/temp/design/<feature>/design-spec.md
- User Flows: internal-documentation/temp/design/<feature>/user-flows.md
- Analytics Events: internal-documentation/temp/analytics/<feature>/event-spec.md

TASK DETAILS:
[Copy the task details from phase plan]

FILES MODIFIED BY DEVELOPER:
[List files the developer created/modified]

REVIEW CRITERIA:
1. Read specifications above FIRST
2. **Read traceability-matrix.md to find implementation locations** (where to look)
3. **Verify traceability matrix was properly updated:**
   - All FR-XXX from task have Status = IMPLEMENTED
   - All have Implementation Location with file:line format (not just filename)
   - All have Test Location filled in
   - 🚫 REJECT if any are blank or incomplete
4. **Go to implementation locations from traceability** and verify:
   - Code at claimed location actually implements the FR-XXX
   - Implementation matches design-spec.md exactly
   - Analytics events from event-spec.md are present
5. **Go to test locations from traceability** and verify:
   - Tests exist at claimed locations
   - Tests match AC-XXX verification steps (not generic tests)
   - Tests actually test the requirement
6. Verify architecture compliance (NiA patterns, clean code)
7. Check for performance issues, memory leaks

🚫 REJECT if:
- **Traceability matrix not updated** (blocking - can't review without knowing where code is)
- **Traceability entries incomplete** (missing locations or line numbers)
- **Code at claimed location doesn't implement FR** (false traceability)
- **Tests missing** (no test file at claimed location)
- **Tests don't match AC verification steps** (wrong tests)
- Specs not followed (scope creep, incomplete, wrong behavior)
- Analytics events missing or extra (not matching event-spec.md)
- FR-XXX marked IMPLEMENTED but not actually in code
- Hardcoded strings (not localized)
- Architecture violations (Context in ViewModel, blocking Main dispatcher, etc.)
```

### 4.4 Handle Review Result

**If APPROVED:**
- Mark task as complete
- Move to next task

**If REJECTED:**
- Pass reviewer feedback to developer agent
- Developer agent fixes issues
- Reviewer agent re-reviews
- Repeat until approved

---

## Step 5: Track Progress

After each task, show progress:

```
Phase <N> Progress for <feature>:
- [x] Task X.1: [Name] - ✅ Approved
- [x] Task X.2: [Name] - ✅ Approved
- [ ] Task X.3: [Name] - 🔄 In Progress
- [ ] Task X.4: [Name] - ⏳ Pending
```

---

## Step 6: Phase Completion

After ALL tasks in the phase are complete:

1. **Verify all tasks approved** - No pending or rejected tasks
2. **Run build** - `./gradlew assembleDemoDebug` to verify phase compiles
3. **Run tests** - `./gradlew testDemoDebug` to verify phase tests pass
4. **Show summary:**

```
Phase <N> Complete for <feature>!

Tasks: X tasks implemented and reviewed
Files: Y files created, Z files modified
Tests: W test files created, all passing
Build: ✅ Compiles successfully

Next Step: /build-phase <feature> <N+1>
```

---

## Important Notes

### Do NOT Skip Steps
- Always read phase plan first
- Always pass spec locations to agents
- Always get code reviewed before marking complete
- Always verify build and tests pass

### Agent Invocation is Mandatory
- Use Task tool to invoke agents (don't implement yourself)
- Pass comprehensive prompts with all context
- Wait for agents to complete before proceeding

### Quality Gates
Each task must pass:
- ✅ Implements FR-XXX requirements from specs
- ✅ Matches design-spec.md behavior
- ✅ Includes analytics from event-spec.md
- ✅ Has tests for all classes
- ✅ Traceability matrix updated
- ✅ Reviewer approved

### If Build Fails Between Phases
- Check dependencies between phases
- Verify all phase prerequisites met
- Review phase plan for missing tasks

---

## Example Flow

```
User: /build-phase notification-rules 1

You: Reading phase plan... Found 7 tasks in Phase 1 (Data Layer)

[Task 1.1] Invoking android-developer agent...
Developer: Created RuleEntity.kt, tests passing
[Task 1.1] Invoking android-reviewer agent...
Reviewer: ✅ APPROVED

[Task 1.2] Invoking android-developer agent...
Developer: Created RuleDao.kt, tests passing
[Task 1.2] Invoking android-reviewer agent...
Reviewer: 🚫 REJECTED - Missing Flow backpressure handling
Developer: Fixed, added conflate()
Reviewer: ✅ APPROVED

... (tasks 1.3 - 1.7)

Phase 1 Complete! 7 tasks, 14 files created, all tests passing.
Next: /build-phase notification-rules 2
```

---

## Summary

This command orchestrates the implementation of a phase by:
1. Reading the phase plan
2. For each task: invoke developer → invoke reviewer → fix if needed
3. Verify build and tests pass
4. Report completion and next steps

You are the **orchestrator** - agents do the work, you coordinate them.
