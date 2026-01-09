# Generate: Tests

Generate test skeletons from acceptance criteria for: **$ARGUMENTS**

## What This Does

Reads `acceptance-criteria.md` and generates Kotlin test skeletons that match the AC verification steps exactly. This ensures tests actually verify what the PRD specifies, not just what the developer thinks should be tested.

## Problem This Solves

**Without this command:**
- Developer manually writes tests
- Tests often don't match AC-XXX verification steps
- Reviewer finds mismatch (see android-reviewer.md:268 for BAD test example)
- Manual mapping is error-prone

**With this command:**
- Test structure generated from AC
- Test methods named after AC IDs
- Verification steps become test steps (comments)
- Developer fills in implementation details
- Guaranteed alignment with acceptance criteria

---

## Usage

```bash
/generate-tests <feature>
```

**Example:**
```bash
/generate-tests notification-rules
```

---

## Input

Reads acceptance criteria:
```
internal-documentation/temp/prd/<feature>/
├── acceptance-criteria.md   # Source of test generation
└── requirements.md           # Context for FR-XXX references
```

---

## Output

Generates test skeleton files:
```
internal-documentation/temp/tests/<feature>/
├── RuleMatcherTest.kt        # Unit tests for matching logic
├── RuleEditorViewModelTest.kt # ViewModel state tests
├── RulesRepositoryTest.kt    # Repository integration tests
└── README.md                 # Instructions for developer
```

**These are SKELETON files - developer must:**
1. Copy to actual test directories
2. Fill in implementation (assertions, test data)
3. Add imports and setup
4. Run and verify tests pass

---

## Generation Logic

### Step 1: Parse Acceptance Criteria

Read `acceptance-criteria.md` and extract:
- AC-XXX ID
- Criterion description
- Priority (P0/P1/P2)
- Verification steps
- Related FR-XXX

**Example input:**
```markdown
### AC-FC-005: Phrase matching is case-insensitive (P0)

**Criterion:** Rule matches phrases regardless of case

**Verification:**
1. Create notification with text "urgent message"
2. Create rule with phrase "URGENT"
3. Verify rule matches the notification
4. Create rule with phrase "urgent" - also matches
5. Create rule with phrase "Urgent" - also matches

**Related Requirements:** FR-B1-002
```

---

### Step 2: Determine Test Class

Based on AC ID pattern and related FR:
- `AC-FC-*` (Functional - Core) → Unit test class
- `AC-UI-*` (UI) → Composable/screenshot test
- `AC-INT-*` (Integration) → Integration test
- `AC-PERF-*` (Performance) → Benchmark test

**Naming pattern:**
- FR-B1-002 (rule matching) → `RuleMatcherTest.kt`
- FR-A1-001 (editor UI) → `RuleEditorViewModelTest.kt`
- FR-C2-003 (repository) → `RulesRepositoryTest.kt`

---

### Step 3: Generate Test Method

```kotlin
/**
 * AUTO-GENERATED TEST SKELETON
 * Source: AC-FC-005 from acceptance-criteria.md
 *
 * TODO: Fill in implementation details:
 * - Add necessary imports
 * - Create test data (notification, rule)
 * - Implement assertions
 * - Run test and verify it passes
 */
@Test
fun `AC_FC_005_phrase_matching_is_case_insensitive`() {
    // VERIFICATION STEP 1: Create notification with text "urgent message"
    // TODO: Implement
    // val notification = NotificationData(title = "urgent message", ...)

    // VERIFICATION STEP 2: Create rule with phrase "URGENT"
    // TODO: Implement
    // val rule = Rule(phrase = "URGENT", ...)

    // VERIFICATION STEP 3: Verify rule matches the notification
    // TODO: Implement
    // assertTrue(matcher.matches(notification, rule))

    // VERIFICATION STEP 4: Create rule with phrase "urgent" - also matches
    // TODO: Implement
    // val rule2 = Rule(phrase = "urgent", ...)
    // assertTrue(matcher.matches(notification, rule2))

    // VERIFICATION STEP 5: Create rule with phrase "Urgent" - also matches
    // TODO: Implement
    // val rule3 = Rule(phrase = "Urgent", ...)
    // assertTrue(matcher.matches(notification, rule3))
}
```

---

### Step 4: Group by Test Class

Group related AC-XXX into the same test class:

```kotlin
// Generated: RuleMatcherTest.kt

package com.google.samples.apps.nowinandroid.feature.rules

import org.junit.Test
import kotlin.test.assertTrue

/**
 * AUTO-GENERATED TEST CLASS
 * Source: acceptance-criteria.md for notification-rules
 *
 * This file contains test skeletons for:
 * - AC-FC-005: Phrase matching is case-insensitive
 * - AC-FC-006: Sentence matching supports multiple patterns
 * - AC-FC-007: App package matching is exact
 *
 * INSTRUCTIONS:
 * 1. Copy this file to: feature/rules/src/test/kotlin/.../RuleMatcherTest.kt
 * 2. Add imports for your actual classes
 * 3. Fill in TODO sections with real implementation
 * 4. Run: ./gradlew testDemoDebug --tests "RuleMatcherTest"
 * 5. Update acceptance-test-matrix.md with test locations
 */
class RuleMatcherTest {

    @Test
    fun `AC_FC_005_phrase_matching_is_case_insensitive`() {
        // [Generated method from above]
    }

    @Test
    fun `AC_FC_006_sentence_matching_supports_multiple_patterns`() {
        // VERIFICATION STEP 1: ...
        // TODO: Implement
    }

    // ... more tests
}
```

---

## Output Structure

### Per-Feature Directory

```
internal-documentation/temp/tests/<feature>/
```

### README.md (Instructions)

```markdown
# Generated Test Skeletons for <feature>

Generated from: acceptance-criteria.md
Date: 2026-01-07

## Files

- RuleMatcherTest.kt (5 tests for FR-B1-*)
- RuleEditorViewModelTest.kt (8 tests for FR-A1-*)
- RulesRepositoryTest.kt (3 tests for FR-C2-*)

## Next Steps

1. **Copy to actual test directories:**
   ```bash
   cp RuleMatcherTest.kt ../../core/rules/src/test/kotlin/.../
   cp RuleEditorViewModelTest.kt ../../feature/rules/src/test/kotlin/.../
   ```

2. **Fill in TODOs:**
   - Add imports
   - Create test fixtures
   - Implement assertions
   - Add setup/teardown if needed

3. **Run tests:**
   ```bash
   ./gradlew testDemoDebug
   ```

4. **Update traceability:**
   - Open: internal-documentation/temp/prd/<feature>/acceptance-test-matrix.md
   - Fill in Test Location for each AC-XXX
   - Mark status as PASSING

5. **Delete generated files:**
   ```bash
   rm -rf internal-documentation/temp/tests/<feature>/
   ```

## Mapping

| AC-XXX | Test Method | Target File |
|--------|-------------|-------------|
| AC-FC-005 | AC_FC_005_phrase_matching_is_case_insensitive | RuleMatcherTest.kt |
| AC-FC-006 | AC_FC_006_sentence_matching_supports_multiple_patterns | RuleMatcherTest.kt |
| ... | ... | ... |
```

---

## Example Full Output

For `notification-rules` feature with 20 acceptance criteria:

**Generated Files:**
```
internal-documentation/temp/tests/notification-rules/
├── README.md
├── RuleMatcherTest.kt (8 test methods for matching logic)
├── RuleEditorViewModelTest.kt (6 test methods for editor UI/state)
├── RulesRepositoryTest.kt (4 test methods for data layer)
└── RuleValidatorTest.kt (2 test methods for validation)
```

**Each test method:**
- Named after AC-XXX ID
- Has verification steps as comments
- Has TODO markers for implementation
- Includes KDoc with source reference

---

## Integration with Workflow

### When to Use

```
/spec-requirements → /spec-design → /spec-analytics →
/build-plan → /build-phase 1 → /generate-tests → [Developer fills in tests] → /validate
                                    ↑
                      Run after planning, before implementation
```

**Best time:** After `/build-plan` completes, before starting `/build-phase 1`

**Why:** Developer has test skeletons ready when implementing each task.

---

### Update /build-plan to Reference

Add to `/build-plan` command output:
```
Plan created for notification-rules!

Next Steps:
1. (Optional) Generate test skeletons: /generate-tests notification-rules
2. Start implementation: /build-phase notification-rules 1
```

---

## Benefits

| Manual Test Writing | Generated Test Skeletons |
|---------------------|--------------------------|
| Developer interprets AC | AC steps → test steps (1:1 mapping) |
| Tests might not match AC | Guaranteed alignment |
| Reviewer finds mismatch late | Structure verified upfront |
| Test naming inconsistent | Consistent AC_XXX_description naming |
| Missing verification steps | All steps present as TODOs |

---

## Limitations

**This tool generates SKELETONS, not complete tests:**
- ✅ Test structure
- ✅ Method names
- ✅ Verification step comments
- ✅ TODO markers
- ❌ Actual implementation
- ❌ Test data creation
- ❌ Assertions
- ❌ Imports/setup

**Developer must still:**
- Fill in TODOs
- Add test fixtures
- Write assertions
- Run and debug tests
- Update traceability matrix

---

## Tips

- **Run early:** Generate before implementation, not after
- **Don't modify generated files:** Copy them first, then modify copies
- **Update traceability:** After tests pass, update acceptance-test-matrix.md
- **Delete generated folder:** After copying, remove temp/tests/<feature>/
- **Regenerate if AC changes:** If PRD revisions change AC, regenerate tests
