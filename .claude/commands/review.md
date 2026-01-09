# Review

Review current uncommitted changes.

## What This Does

Invokes the **Reviewer** agent to audit your code:
- Architecture compliance (NiA patterns)
- Test coverage (REJECT if missing)
- Localization coverage (REJECT if missing)
- Analytics implementation
- Code health (no hardcoded strings, magic numbers)
- Cross-reference with specs (if available)

## Workflow

1. **@agent-android-reviewer** examines changed files
2. Checks against all quality criteria
3. Cross-references with PRD, UX, and Analytics specs
4. Provides verdict:
   - **LGTM** - Good to merge
   - **APPROVE WITH WARNINGS** - Minor issues, can merge
   - **REJECT** - Must fix before merge

## Review Checklist

The reviewer verifies:

### Code Quality
- [ ] No memory leaks (ViewModel references)
- [ ] Proper coroutine scopes
- [ ] State hoisting in Composables
- [ ] LazyColumn keys for stable recomposition

### Completeness
- [ ] Tests for all new classes
- [ ] Strings localized to 10 languages
- [ ] Analytics events implemented per spec
- [ ] All UI states handled (Loading, Error, Empty)

### Spec Compliance
- [ ] PRD requirements met
- [ ] UX specs followed
- [ ] Analytics spec implemented

## Output Format

```
**Verdict:** LGTM | APPROVE WITH WARNINGS | REJECT

**Critical Blockers**
- Issue 1
- Issue 2

**Architectural Debt**
- Issue 1

**Refactoring Suggestions**
- Suggestion with code snippet
```

## When to Use

- After implementing a task or phase
- Before creating a commit
- Before creating a pull request
- Anytime you want a quality check
