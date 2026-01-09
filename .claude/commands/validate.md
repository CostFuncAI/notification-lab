# Validate

Run all quality checks before committing.

## What This Does

Runs a comprehensive validation pipeline to ensure code is ready for commit:

1. **Spotless** - Code formatting
2. **Build** - Compilation check
3. **Tests** - Unit test execution
4. **Review** - Architecture audit

## Validation Steps (OPTIMIZED ORDER - Fast Fail)

### Step 1: Quick Architecture Check (NEW - FAST FAIL)

**Why first:** Catches 80% of review issues in ~5 seconds, before wasting time on slow builds/tests.

**Quick checks:**
```bash
# Check for common architecture violations
# These can be done with grep/pattern matching

# 1. ViewModel holding Context/View (memory leak)
grep -r "class.*ViewModel.*Context" --include="*ViewModel.kt"

# 2. Hardcoded strings in Composables
grep -r "@Composable.*\"[A-Z]" --include="*.kt" | grep -v "stringResource"

# 3. Blocking Main dispatcher
grep -r "Dispatchers.Main" --include="*.kt" | grep -v "Dispatchers.Main.immediate"

# 4. Missing Hilt annotations
grep -r "class.*ViewModel" --include="*ViewModel.kt" | grep -v "@HiltViewModel"
```

**Pass Criteria:**
- ✅ No Context in ViewModel constructors
- ✅ No hardcoded user-facing strings
- ✅ No blocking operations on Dispatchers.Main
- ✅ All ViewModels have @HiltViewModel

**Duration:** ~5 seconds

**If fails:** Show violations immediately, skip remaining steps (no point running tests on broken architecture)

---

### Step 2: Spotless (Code Formatting)

```bash
./gradlew --init-script gradle/init.gradle.kts spotlessApply
```

**Pass Criteria:** Command exits with code 0
**Output:** Number of files formatted

---

### Step 3: Build (Compilation)

```bash
./gradlew assembleDemoDebug
```

**Pass Criteria:** BUILD SUCCESSFUL
**Output:** Build time

---

### Step 4: Tests (Unit Tests)

```bash
./gradlew testDemoDebug
```

**Pass Criteria:** All tests pass
**Output:** Test count and time

---

### Step 4.5: Analytics Verification (NEW - Runtime Check)

**What:** Verify analytics events fire at runtime

**When:** If feature has analytics spec in `internal-documentation/temp/analytics/<feature>/event-spec.md`

**How:**

1. **Detect feature from git changes:**
   ```bash
   # Find which feature was modified
   git status --porcelain | grep "feature/" | head -1 | cut -d'/' -f2
   # Or ask user: "Which feature are you validating?"
   ```

2. **Read event spec:**
   ```bash
   cat internal-documentation/temp/analytics/<feature>/event-spec.md
   ```

3. **Parse events to verify:**
   Extract event names (e.g., `RuleCreated`, `FilterApplied`)

4. **Check implementation:**
   For each event in spec:
   - Search codebase for `track.*EventName` or `analyticsCollector.track(EventName`
   - Verify event is actually called in code (not just defined)

5. **Suggested instrumented test:**
   ```kotlin
   // If event spec exists, suggest this test:
   @Test
   fun `verify analytics events from event-spec fire`() {
       // This would be in feature's androidTest
       val eventCollector = TestAnalyticsCollector()

       // Navigate to screen
       composeTestRule.onNodeWithText("Rules").performClick()

       // Verify ScreenViewed fired
       assertThat(eventCollector.events)
           .contains(ScreenViewed(Screen.RULES_LIST))

       // Perform action
       composeTestRule.onNodeWithText("Create Rule").performClick()

       // Verify action event fired
       assertThat(eventCollector.events)
           .contains(RuleCreationStarted(...))
   }
   ```

**Pass Criteria:**
- ✅ All events from event-spec.md have corresponding track calls in code
- ⚠️  Warn if event defined but never called (dead code)
- ⚠️  Warn if event called but not in event-spec.md (undocumented tracking)

**Output:**
```
Analytics Verification: ⚠️  WARNINGS

Events from event-spec.md:
✅ ScreenViewed(RULES_LIST) - found in RulesListScreen.kt:23
✅ RuleCreationStarted - found in RulesListViewModel.kt:145
✅ FilterApplied - found in RulesListViewModel.kt:89
❌ RuleDeleted - DEFINED in event-spec but NEVER CALLED in code
   Location in spec: event-spec.md:67
   Suggested location: RulesListViewModel.onDeleteRule()

Events in code but NOT in event-spec:
⚠️  RuleViewed - called in RuleDetailScreen.kt:34 but not in event-spec.md
   Action: Add to event-spec.md or remove tracking

Suggestion: Create instrumented test at:
feature/rules/src/androidTest/.../RulesAnalyticsTest.kt
```

**Duration:** ~10 seconds (grepping code)

**Note:** Full runtime verification with instrumented tests is optional but recommended.

---

### Step 5: Full Architecture Review

Invoke **@agent-android-reviewer** to audit changed files:
- Architecture compliance
- Test coverage check
- Localization coverage check
- Code health audit

**Pass Criteria:** Verdict is LGTM or APPROVE WITH WARNINGS
**Output:** Review verdict and issue count

## Output Format (UPDATED)

```
═══════════════════════════════════════════════════════════════
                    VALIDATION RESULTS
═══════════════════════════════════════════════════════════════

Step                      Status    Duration    Details
─────────────────────────────────────────────────────────────────
Quick Architecture        ✅ Pass   5s          No violations
Spotless                  ✅ Pass   3s          Formatted 3 files
Build                     ✅ Pass   47s         Compilation successful
Tests                     ✅ Pass   23s         156 tests passed
Analytics Verification    ⚠️ Warn   8s          1 event not called
Full Architecture Review  ⚠️ Warn   12s         APPROVE WITH WARNINGS (2 minor issues)

═══════════════════════════════════════════════════════════════

📋 Summary:
   - 4 checks passed
   - 2 checks passed with warnings
   - 0 checks failed
   - Total time: 98s (vs. 85s without analytics check)

⚠️  Warnings:
   1. Analytics: RuleDeleted event defined but never called
   2. Review: Missing KDoc on 2 public functions

🔜 Next Step:
   Ready to commit with warnings. Run:
   git add . && git commit -m "your message"

   Or fix warnings first (recommended):
   - Add RuleDeleted tracking to RulesListViewModel.onDeleteRule()
   - Add KDoc to NetworkModule.provideOkHttpClient()

═══════════════════════════════════════════════════════════════
```

## Status Icons

| Icon | Meaning | Action |
|------|---------|--------|
| ✅ Pass | Check passed | Proceed |
| ⚠️ Warn | Passed with warnings | Can proceed, consider fixing |
| ❌ Fail | Check failed | Must fix before commit |

## Failure Handling

### If Spotless Fails
- Usually means Spotless couldn't auto-fix something
- Check error message for manual fixes needed
- Re-run after fixing

### If Build Fails
- Compilation errors must be fixed
- Check error output for file and line number
- Fix and re-run

### If Tests Fail
- Fix failing tests before commit
- Run specific test: `./gradlew testDemoDebug --tests "ClassName"`
- Re-run after fixing

### If Review Rejects
- **REJECT verdict:** Must fix critical issues
- Check "Critical Blockers" section of review
- Fix issues and re-run validation

## Quick Mode

For faster validation (skip tests):

```
/validate --quick
```

Runs only:
1. Spotless
2. Build

Use when:
- Making small changes
- Tests already passed recently
- Need quick feedback

## When to Use

- **Before every commit** - Catch issues early
- **Before creating PR** - Ensure quality
- **After fixing review issues** - Verify fixes
- **After rebasing** - Ensure no conflicts broke anything

## Tips

- Run early and often - faster feedback loops
- If tests are slow, use `--quick` for iterations, full validation before commit
- Review warnings are informational - address when practical
- Don't skip validation to save time - it catches real issues
