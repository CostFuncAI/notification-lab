# Build: Auto (Full Feature Implementation)

**AUTOMATED FULL-STACK IMPLEMENTATION**

Fully automates planning, development, review, and deployment of: **$ARGUMENTS**

---

## ⚠️ WARNING: UNATTENDED EXECUTION

This command runs for HOURS and makes autonomous decisions. Use only when:
- ✅ All specs are complete and validated
- ✅ You trust the automation to implement without supervision
- ✅ You're prepared for the agent to make implementation choices
- ✅ You can review the commits later

**This is NOT a toy command. It will write real code and commit it.**

---

## What This Does

Orchestrates the ENTIRE implementation workflow autonomously:

```
┌─────────────────────────────────────────────────────────────┐
│                    AUTOMATED WORKFLOW                        │
└─────────────────────────────────────────────────────────────┘

Phase 0: Pre-Flight Checks
  → Validate all specs exist
  → Run /spec-validate (abort if BLOCKERS)
  → Check git status (abort if dirty)
  → Estimate total duration
  → Ask for final confirmation

Phase 1-8: Implementation Loop (AUTOMATED)
  FOR EACH PHASE:
    1. Planning
       → If Phase 1: Run /build-plan (auto-select strategy)
       → If Phase 2+: Run /build-plan-next (rolling wave)

    2. Implementation
       → Run /build-phase <feature> <N>
       → Developer agent implements ALL tasks in phase
       → Reviewer agent reviews each task
       → Fix any rejections automatically

    3. Validation
       → Run /validate (architecture, build, tests, analytics)
       → If validation fails: Attempt auto-fix (1 retry)
       → If still fails: STOP and report

    4. QA Verification Gate (NEW)
       → Invoke android-qa agent for phase verification
       → Verify FR-XXX requirements are actually implemented
       → Check traceability matrix accuracy
       → If missing implementations: Return to step 2

    5. Commit
       → git add all changed files
       → git commit with detailed phase summary
       → Log progress to build-log.md

    6. Status Update
       → Update progress file
       → Estimate remaining time
       → Continue to next phase

Phase 9: Finalization
  → Run final /validate on entire feature
  → Run FULL QA verification (android-qa agent)
  → Verify ALL requirements across ALL phases
  → Generate implementation summary
  → List all commits made
  → Provide next steps (manual testing, PR creation)
```

---

## Usage

```bash
/build-auto <feature>
```

**Example:**
```bash
/build-auto notification-rules
```

---

## Prerequisites (CRITICAL - Checked Automatically)

### 1. Specifications Complete

```
internal-documentation/temp/prd/<feature>/
├── requirements.md (FINAL status)
├── acceptance-criteria.md
└── traceability-matrix.md

internal-documentation/temp/design/<feature>/
├── design-spec.md (FINAL status)
└── user-flows.md

internal-documentation/temp/analytics/<feature>/
├── event-spec.md (FINAL status)
└── dashboard-spec.md
```

**Auto-check:** Files exist and have "FINAL" status (not DRAFT)

---

### 2. Specs Validated

```bash
/spec-validate <feature>
```

**Auto-check:** No BLOCKERS (warnings are OK)

---

### 3. Clean Git State

```bash
git status
```

**Auto-check:** Working tree is clean (no uncommitted changes)

---

### 4. No Existing Plan

**Auto-check:** Plan directory doesn't exist (will be created fresh)

---

## Pre-Flight Confirmation

Before starting automation, system will ask:

```
═══════════════════════════════════════════════════════════════
              AUTOMATED BUILD: notification-rules
═══════════════════════════════════════════════════════════════

Pre-Flight Checks:
✅ Specs exist and are FINAL
✅ Spec validation: 0 BLOCKERS, 2 WARNINGS
✅ Git working tree: Clean
✅ No existing plan (will create fresh)

Estimated Duration: 6-8 hours
  Phase 1 (Data Layer): ~60 min
  Phase 2 (Repository): ~60 min
  Phase 3 (Domain): ~45 min
  Phase 4 (Feature Setup): ~30 min
  Phase 5 (ViewModel): ~90 min
  Phase 6 (UI): ~120 min
  Phase 7 (Navigation): ~45 min
  Phase 8 (Polish): ~60 min

Strategy: Layer-Based (auto-selected based on complexity)

What will happen:
1. Create implementation plan (8 phases)
2. Implement each phase with developer agent
3. Review each task with reviewer agent
4. Validate and commit after each phase
5. Continue until all phases complete

Commits: ~8 commits will be created (one per phase)

═══════════════════════════════════════════════════════════════

⚠️  This will run UNATTENDED for ~6-8 hours.

Type 'START' to begin automated build, or 'CANCEL' to abort:
```

**User must type 'START' (all caps) to proceed.**

---

## Automation Workflow (Detailed)

### Step 1: Initialize

```bash
# Create progress tracking
mkdir -p internal-documentation/temp/build-progress/<feature>
touch internal-documentation/temp/build-progress/<feature>/build-log.md

# Initialize log
echo "# Automated Build Log: <feature>" >> build-log.md
echo "Started: $(date)" >> build-log.md
```

---

### Step 2: Planning (Phase 0)

**Invoke Plan agent:**

```
Create phased implementation plan for: <feature>

## Context
This is an AUTOMATED build. The plan will be executed immediately without human review.

## Requirements
- Read all specs from internal-documentation/temp/
- Create detailed, actionable tasks
- Include precise file paths and line numbers
- Specify exact requirements for each task
- Make tasks small and independent (easier to debug)

## Strategy Selection (Auto)
Analyzing specs to determine strategy...

Screens: <count from design-spec.md>
Requirements: <count from requirements.md>

Auto-selected: [LAYER-BASED | VERTICAL-SLICE]
Reason: <justification>

Create plan using selected strategy.
```

**Output:** 8 phase files in `internal-documentation/temp/plan/<feature>/`

**Log to build-log.md:**
```markdown
## Phase 0: Planning
- Status: ✅ Complete
- Duration: 3 minutes
- Strategy: Layer-Based
- Phases: 8
```

---

### Step 3: Phase Loop (Phases 1-8)

**FOR EACH phase_number IN 1..8:**

#### 3.1 Invoke Developer Agent

```
Implement ALL tasks in Phase <N> for <feature>

FEATURE: <feature>

SPECIFICATIONS:
- Requirements: internal-documentation/temp/prd/<feature>/requirements.md
- Design: internal-documentation/temp/design/<feature>/design-spec.md
- Analytics: internal-documentation/temp/analytics/<feature>/event-spec.md

PHASE PLAN: internal-documentation/temp/plan/<feature>/phase-<N>.md

AUTOMATION MODE: TRUE
- Implement ALL tasks in this phase sequentially
- Update traceability matrix for EACH task
- Write tests for EVERY class
- Do not ask for confirmation - make autonomous decisions
- If choice needed: Choose the NiA-compliant approach
- If ambiguity: Document assumption in code comment

QUALITY REQUIREMENTS:
- Architecture: Strict NiA compliance
- Tests: 100% coverage of new classes
- Localization: All 10 languages
- Analytics: All events from event-spec.md

After completing ALL tasks, report:
- Tasks completed: X/Y
- Files created: <list>
- Tests written: <list>
- FR-XXX implemented: <list>
```

**Expected behavior:**
- Developer completes all tasks in phase
- Updates traceability for each FR-XXX
- Writes tests for each class
- Localizes strings

**Log progress:**
```markdown
### Phase <N>: <Name>
- Status: 🔄 In Progress
- Started: <timestamp>
- Tasks: 0/7 complete
```

---

#### 3.2 Invoke Reviewer Agent (Per Task)

After developer completes EACH task:

```
Review task <N.X> implementation for <feature>

FEATURE: <feature>
PHASE: <N>
TASK: <task description>

SPECIFICATIONS:
[Same as developer]

FILES MODIFIED:
[List from developer]

AUTOMATION MODE: TRUE
- Perform thorough review
- If issues found: Provide detailed fix instructions
- Developer will auto-fix based on your feedback
- If critical blocker: Mark as REJECTED with explanation

REVIEW CRITERIA:
1. Traceability matrix updated correctly
2. Implementation matches design-spec.md
3. Tests exist and pass
4. Analytics events present
5. Architecture compliance
6. No hardcoded strings
```

**Feedback loop:**
```
IF reviewer REJECTS:
  → Pass feedback to developer
  → Developer fixes
  → Reviewer re-reviews
  → Repeat until APPROVED (max 3 iterations)

IF max iterations reached:
  → STOP automation
  → Report: "Phase <N> task <X> could not be fixed automatically"
  → Provide details for manual intervention
```

**Log after each task:**
```markdown
  - Task <N.1>: ✅ Approved (1 iteration)
  - Task <N.2>: ✅ Approved (2 iterations - fixed Context leak)
  - Task <N.3>: 🔄 In Progress
```

---

#### 3.3 Validation

After ALL tasks in phase complete:

```bash
# Run validation
/validate

# Expected checks:
# 1. Quick architecture (5s)
# 2. Spotless (3s)
# 3. Build (compilation)
# 4. Tests (unit tests)
# 5. Analytics verification
# 6. Full review
```

**If validation fails:**
```
Attempt auto-fix:
1. Run spotlessApply if formatting issue
2. Rebuild if transient build error
3. Check test failures for common patterns

If auto-fix succeeds:
  → Re-run validation
  → Proceed if passes

If auto-fix fails:
  → STOP automation
  → Report: "Phase <N> validation failed"
  → Provide logs and next steps
```

**Log validation:**
```markdown
- Validation:
  - Quick Architecture: ✅ Pass
  - Spotless: ✅ Pass (formatted 3 files)
  - Build: ✅ Pass (47s)
  - Tests: ✅ Pass (156 tests)
  - Analytics: ✅ Pass (12/12 events verified)
  - Review: ✅ Approved
```

---

#### 3.4 QA Verification Gate (NEW)

**After validation passes, invoke QA agent:**

```
Invoke android-qa agent to verify Phase <N> requirements:

FEATURE: <feature>
PHASE: <N>

SPECIFICATIONS:
- Requirements: internal-documentation/temp/prd/<feature>/requirements.md
- Traceability: internal-documentation/temp/prd/<feature>/traceability-matrix.md
- Design: internal-documentation/temp/design/<feature>/design-spec.md

VERIFICATION SCOPE:
- Only verify FR-XXX requirements assigned to Phase <N>
- Spot-check implementations at claimed locations
- Verify traceability matrix is accurate
- Run phase-specific tests

OUTPUT:
- Quick verification report
- List of any discrepancies found
- Updated traceability entries (if needed)
```

**QA Gate Decision:**
```
IF all phase requirements VERIFIED:
  → Proceed to commit
  → Log: "QA Gate: ✅ Pass (X/X requirements verified)"

IF partial verification (some issues found):
  → Log issues as warnings
  → Continue if issues are non-blocking
  → Fix if blocking issues detected

IF verification fails (missing implementations):
  → DO NOT commit incomplete phase
  → Return to developer agent for fixes
  → Re-run validation + QA
  → Max 2 QA retry iterations
```

**Log QA verification:**
```markdown
- QA Verification:
  - Requirements checked: 8
  - Verified: 7
  - Partial: 1 (FR-B1-003: bigText not searched - warning)
  - Missing: 0
  - Status: ✅ Pass (with 1 warning)
```

---

#### 3.5 Commit Phase

**After validation passes:**

```bash
git add .

git commit -m "$(cat <<'EOF'
feat(notification-rules): implement Phase <N> - <phase-name>

Automated implementation of Phase <N> for notification-rules feature.

## Phase Summary
- Tasks completed: <X> tasks
- Files created: <Y> files
- Files modified: <Z> files
- Tests added: <W> test files

## Implemented Requirements
- FR-A1-001: Sentence pattern matching (RuleEditorScreen.kt:45-89)
- FR-A1-002: Phrase matching (RuleEditorScreen.kt:120-145)
- FR-B1-001: Case-insensitive (RuleMatcher.kt:23-56)
[... all FR-XXX from this phase]

## Tests Written
- RuleMatcherTest.kt (8 tests, all passing)
- RuleEditorViewModelTest.kt (12 tests, all passing)
[... all test files]

## Traceability
Traceability matrix updated:
- <X> requirements marked IMPLEMENTED
- <Y> acceptance criteria have tests

## Validation
✅ All validation checks passed
✅ Build successful
✅ Tests passing (156/156)
✅ Analytics verified (12/12 events)

Phase <N>/<total> complete. Next: Phase <N+1>

🤖 Generated with [Claude Code](https://claude.com/claude-code)
Automated Build Session: <session-id>

Co-Authored-By: Claude Sonnet 4.5 <noreply@anthropic.com>
EOF
)"
```

**Log commit:**
```markdown
- Commit: ✅ d7a8e9f2
- Message: "feat(notification-rules): implement Phase <N> - <phase-name>"
- Files changed: +1,234 -12
- Duration: 67 minutes
- Status: ✅ Phase Complete
```

---

#### 3.6 Progress Update

```markdown
# Update build-log.md

## Progress Summary
- Overall: 37% complete (3/8 phases)
- Current Phase: Phase 4 - Feature Module Setup
- Elapsed: 2.5 hours
- Remaining: ~3.5 hours
- Commits: 3

## Completed Phases
- ✅ Phase 1: Data Layer (67 min, commit d7a8e9f2)
- ✅ Phase 2: Repository Layer (73 min, commit a3b4c5d6)
- ✅ Phase 3: Domain Layer (52 min, commit e7f8a9b0)
- 🔄 Phase 4: Feature Module Setup (in progress)
- ⏳ Phase 5: ViewModel Layer (pending)
- ⏳ Phase 6: UI Layer (pending)
- ⏳ Phase 7: Navigation (pending)
- ⏳ Phase 8: Polish (pending)
```

---

#### 3.7 Continue or Stop

**Decision logic:**

```
IF all validation passed AND commit successful:
  → Continue to next phase

IF validation failed AND auto-fix failed:
  → STOP
  → Report detailed error
  → Provide manual intervention steps

IF max phases reached (8):
  → Proceed to finalization
```

---

### Step 4: Finalization (After Phase 8)

#### 4.1 Final Validation

```bash
# Run comprehensive validation on entire feature
./gradlew assembleDemoDebug
./gradlew testDemoDebug
./gradlew verifyRoborazziDemoDebug  # Screenshot tests if applicable
```

**Expected:** All green

---

#### 4.2 Full QA Verification (CRITICAL)

**Invoke android-qa agent for comprehensive verification:**

```
Invoke android-qa agent for FULL feature verification:

FEATURE: <feature>
PHASE: ALL (comprehensive verification)

SPECIFICATIONS:
- PRD: internal-documentation/temp/prd/<feature>/
- Design: internal-documentation/temp/design/<feature>/
- Analytics: internal-documentation/temp/analytics/<feature>/

VERIFICATION SCOPE (FULL):
1. Audit entire traceability matrix
   - Verify ALL status claims are accurate
   - Check every IMPLEMENTED requirement
   - Confirm test locations exist and are valid

2. Spot-check implementations
   - Go to claimed code locations
   - Verify code actually implements the requirement
   - Check edge cases mentioned in requirements

3. Run comprehensive tests
   - ./gradlew :feature:<feature>:impl:testDemoDebug
   - ./gradlew testDemoDebug

4. Verify analytics coverage
   - Cross-reference event-spec.md with implementation
   - List any missing analytics events

5. Generate verification report
   - Summary statistics
   - Verified/Partial/Missing breakdown
   - Recommendations

OUTPUT REQUIRED:
- Full verification report
- Updated traceability-matrix.md with VERIFIED status
- List of any issues found (Critical/High/Low)
```

**Final QA Gate Decision:**
```
IF all requirements VERIFIED:
  → Proceed to summary generation
  → Mark build as SUCCESS
  → Log: "Final QA: ✅ Pass (X/X requirements verified)"

IF critical issues found:
  → STOP
  → Report issues requiring manual intervention
  → Do NOT mark build as complete
  → Provide specific fix instructions

IF minor issues found (warnings only):
  → Log warnings in summary
  → Proceed with completion
  → Include warnings in SUMMARY.md
```

**Log full verification:**
```markdown
## Final QA Verification
- Total Requirements: 65
- Verified: 60
- Partial: 3 (see warnings below)
- Missing: 2 (see critical issues)
- Status: ⚠️ PARTIAL (2 critical issues to address)

### Critical Issues
- FR-G-001: Import functionality not implemented
- FR-G-002: Export functionality not implemented

### Warnings
- FR-B1-003: Search doesn't include bigText field
```

---

#### 4.3 Generate Summary

```markdown
# Create: internal-documentation/temp/build-progress/<feature>/SUMMARY.md

═══════════════════════════════════════════════════════════════
         AUTOMATED BUILD COMPLETE: notification-rules
═══════════════════════════════════════════════════════════════

## Overview
- Feature: notification-rules
- Started: 2026-01-07 23:45:00
- Completed: 2026-01-08 06:23:00
- Duration: 6 hours 38 minutes
- Status: ✅ SUCCESS

## Phases Completed
1. ✅ Data Layer (67 min) - commit d7a8e9f2
2. ✅ Repository Layer (73 min) - commit a3b4c5d6
3. ✅ Domain Layer (52 min) - commit e7f8a9b0
4. ✅ Feature Setup (34 min) - commit c1d2e3f4
5. ✅ ViewModel Layer (89 min) - commit g5h6i7j8
6. ✅ UI Layer (134 min) - commit k9l0m1n2
7. ✅ Navigation (41 min) - commit o3p4q5r6
8. ✅ Polish (68 min) - commit s7t8u9v0

## Statistics
- Total commits: 8
- Files created: 67
- Files modified: 23
- Lines added: 5,847
- Tests written: 156 tests (all passing)
- Requirements implemented: 30/30 (100%)
- Test coverage: 94%

## Implementation Details

### Data Layer (Phase 1)
- RuleEntity.kt
- NotificationData.kt
- RuleDao.kt
- NotificationDao.kt
- AppDatabase migration v2
- 8 test files

### Repository Layer (Phase 2)
- RulesRepository.kt
- RulesRepositoryImpl.kt
- NotificationRepository.kt
- RoomNotificationDataSource.kt
- 6 test files

[... all phases ...]

## Validation Results
✅ Build: SUCCESS (assembleDemoDebug)
✅ Tests: 156/156 passing
✅ Spotless: All files formatted
✅ Architecture: No violations
✅ Analytics: 15/15 events verified
✅ Localization: All 10 languages complete

## Requirements Traceability
All 30 functional requirements implemented and verified:
- FR-A1-001 through FR-A1-005: Rule Editor (Phase 5-6)
- FR-B1-001 through FR-B1-008: Matching Logic (Phase 1-3)
- FR-C1-001 through FR-C2-004: Settings & Sync (Phase 8)

See: internal-documentation/temp/prd/notification-rules/traceability-matrix.md

## Next Steps

### Manual Testing (Recommended)
1. Install app on device: adb install -r app/build/outputs/apk/demo/debug/app-demo-debug.apk
2. Test critical flows:
   - Create rule
   - Edit rule
   - Delete rule
   - Notification matching
   - Settings sync
3. Verify accessibility with TalkBack
4. Test on different screen sizes

### Code Review (Optional)
Review commits for quality:
```bash
git log --oneline s7t8u9v0..HEAD  # Last 8 commits
git diff origin/main...HEAD       # All changes
```

### Create Pull Request
```bash
# Push to remote
git push origin rules_development

# Create PR
gh pr create --title "feat: Notification Rules feature (automated build)" \
  --body "See: internal-documentation/temp/build-progress/notification-rules/SUMMARY.md"
```

### Documentation
- User guide: docs/features/notification-rules.md (TODO)
- API docs: Auto-generated KDoc
- Analytics dashboard: Link to Firebase/Mixpanel

═══════════════════════════════════════════════════════════════

Build session completed successfully! 🎉
```

---

#### 4.4 Final Commit (Summary)

```bash
git add internal-documentation/temp/build-progress/<feature>/

git commit -m "$(cat <<'EOF'
docs(notification-rules): automated build summary

Automated build session completed successfully after 6h 38m.

All 8 phases implemented, validated, and committed.
30/30 requirements implemented with 156 tests passing.

See: internal-documentation/temp/build-progress/notification-rules/SUMMARY.md

🤖 Generated with [Claude Code](https://claude.com/claude-code)
Automated Build Session Complete

Co-Authored-By: Claude Sonnet 4.5 <noreply@anthropic.com>
EOF
)"
```

---

## Monitoring During Execution

### Progress File (Updated Every 5 Minutes)

```
internal-documentation/temp/build-progress/<feature>/status.txt

Last Update: 2026-01-08 02:15:23
Status: IN_PROGRESS
Phase: 4/8 (Feature Module Setup)
Task: 4.3 - Create navigation routes
Elapsed: 2h 30m
Remaining: ~4h 10m
Last Commit: e7f8a9b0 (Phase 3 complete)
```

**User can check this file to see real-time progress.**

---

### Log Levels

**build-log.md contains:**
- ✅ Phase completions
- ⚠️ Warnings (non-blocking issues)
- ❌ Errors (if any)
- 🔄 In-progress status
- 📊 Statistics

---

## Error Handling

### Recoverable Errors

**Auto-retry once:**
- Build failures (transient)
- Test flakiness
- Spotless formatting

**Example:**
```
⚠️ Phase 3: Build failed (dependency resolution)
   Attempting auto-fix: Clean build + retry
   ✅ Build successful on retry
```

---

### Non-Recoverable Errors

**Stop and report:**
- Review rejection (3 iterations)
- Validation failure (after auto-fix)
- Missing specs
- Git conflicts

**Example:**
```
❌ AUTOMATION STOPPED

Phase: 5 (ViewModel Layer)
Task: 5.3 - RulesListViewModel
Reason: Reviewer rejected (3 iterations)

Last rejection:
"ViewModel holds Context reference on line 45. This is a memory leak.
Developer attempted fix but Context still present after 3 tries."

Manual intervention required.

Next steps:
1. Review files: feature/rules/src/.../RulesListViewModel.kt
2. Fix Context injection issue
3. Run: /build-phase notification-rules 5
4. After Phase 5 complete, run: /build-auto notification-rules --resume
```

---

### Resume After Manual Fix

```bash
/build-auto notification-rules --resume

# Resumes from last successful phase
# Skips completed phases (already committed)
# Continues from Phase N+1
```

---

## Safety Features

### 1. Dry Run Mode

```bash
/build-auto notification-rules --dry-run

# Shows what WOULD happen without executing:
# - Estimated duration
# - Phases that would be created
# - Files that would be modified
# - Commits that would be made
```

---

### 2. Stop Signal

```
User can create file to stop execution:

touch internal-documentation/temp/build-progress/<feature>/STOP

Automation checks for this file every task completion.
If found:
  → Finish current task
  → Commit current phase if complete
  → Exit gracefully
  → Provide resume instructions
```

---

### 3. Rollback on Failure

```
If automation fails mid-phase:
  → Do NOT commit incomplete phase
  → Reset to last successful commit
  → Report what was attempted
  → User can review and manually fix
```

---

## Example Usage

```bash
# User has completed specs
cd /Users/abhishek/Documents/projects/costfunc-master/nix

# Start automated build
/build-auto notification-rules

# System validates prerequisites
# System asks for confirmation
# User types: START

# System runs for 6-8 hours
# User goes to sleep 😴

# Morning: Check results
cat internal-documentation/temp/build-progress/notification-rules/SUMMARY.md

# See 8 commits
git log --oneline -8

# Review implementation
git show HEAD~7  # Phase 1 commit
git show HEAD~6  # Phase 2 commit
# ... etc

# If satisfied, push
git push origin rules_development

# Create PR
gh pr create --title "feat: Notification Rules (automated build)"
```

---

## Limitations

### What Automation CAN Do
✅ Implement architecture patterns (NiA compliance)
✅ Write tests matching AC criteria
✅ Localize strings to all languages
✅ Update traceability matrices
✅ Commit after each phase
✅ Validate code quality
✅ Fix common issues automatically

### What Automation CANNOT Do
❌ Make product decisions (ambiguous requirements)
❌ Design UX (that's already done in specs)
❌ Run on actual devices (emulators only)
❌ Test edge cases requiring human judgment
❌ Fix complex architectural issues (stops and reports)
❌ Push to remote (user must review first)

---

## Best Practices

### Before Running
1. **Complete all specs** - Don't skip /spec-validate
2. **Clean git state** - Commit or stash work in progress
3. **Check disk space** - Builds can be large
4. **Note start time** - Helps track progress
5. **Set expectations** - 6-8 hours for complex features

### During Execution
1. **Don't interrupt** - Let it finish phases completely
2. **Monitor progress file** - Check status.txt occasionally
3. **Check logs if stuck** - build-log.md shows what's happening
4. **Use STOP signal** - If you need to halt gracefully

### After Completion
1. **Review commits** - Ensure quality
2. **Manual test critical flows** - Automation doesn't replace human testing
3. **Check traceability** - Verify all FR-XXX implemented
4. **Read SUMMARY.md** - Understand what was built
5. **Test on device** - Not just emulator

---

## Integration with Existing Commands

**This command orchestrates:**
- `/spec-validate` - Pre-flight check
- `/build-plan` - Initial planning
- `/build-plan-next` - Adaptive re-planning
- `/build-phase <feature> <N>` - Implementation per phase
- `/validate` - Quality gates
- `/review` - Code review (via build-phase)

**It does NOT replace:**
- Manual testing on devices
- UX review
- Performance profiling
- Security audits
- PR review by humans

---

## Cost Estimation

**For an 8-phase feature:**
- Agent invocations: ~50 (developer + reviewer per task)
- Tokens per invocation: ~10k-50k
- Total tokens: ~1.5M tokens
- Cost (at Opus pricing): ~$15-25 for full automation

**Worth it if:**
- Feature would take 2+ developer-days manually
- Specs are high quality (less rework)
- Architecture is well-established (NiA)

---

This command transforms your workflow from:
```
Specs → Manual implementation over days → Review → Fix → Deploy
```

To:
```
Specs → /build-auto → Sleep 😴 → Wake up to working feature → Review → Deploy
```

**The future of software development is here.** 🚀
