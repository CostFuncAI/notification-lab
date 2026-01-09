# Spec: Revise

Revise specifications based on implementation feedback for: **$ARGUMENTS**

## Usage

```bash
/spec-revise <spec-type> <feature> "<reason>"
```

**Parameters:**
- `<spec-type>`: Which spec to revise (requirements | design | analytics)
- `<feature>`: Feature name (e.g., notification-rules)
- `<reason>`: Why revision is needed (quote if multiple words)

**Examples:**
```bash
/spec-revise design notification-rules "Infinite scroll causes memory leaks, need pagination"
/spec-revise requirements notification-rules "FR-B2-003 unclear: what is 'advanced mode'?"
/spec-revise analytics notification-rules "RuleDeleted event missing, discovered during implementation"
```

---

## What This Does

Creates a feedback loop from downstream phases (Development, Review) back to upstream phases (Requirements, Design, Analytics).

**Without this command:**
- Developer discovers design is infeasible → improvises → violates spec → technical debt
- Reviewer finds requirement unclear → makes assumptions → wrong implementation
- Data scientist discovers missing event → adds ad-hoc → inconsistent analytics

**With this command:**
- Developer discovers issue → `/spec-revise` → Designer updates spec → Developer implements correctly
- Proper feedback loop prevents workarounds and technical debt

---

## Workflow by Spec Type

### Revising Requirements (/spec-revise requirements)

**When to use:**
- Requirement is ambiguous ("what does 'intuitive' mean?")
- Requirement is technically infeasible
- Missing requirement discovered during design/development
- Requirement conflicts with another requirement

**What happens:**
1. Resumes **android-product-manager** agent
2. Provides agent with:
   - Original `requirements.md`
   - Feedback/reason for revision
   - Current implementation status (what's built so far)
3. Agent revises the requirement
4. Agent updates `requirements.md` with:
   - **Version bump** (e.g., v1.1 → v1.2)
   - **Changelog entry** documenting what changed
   - **Revised FR-XXX** with clearer wording
5. Agent outputs **impact analysis**:
   - Which downstream specs need updating (design? analytics?)
   - Which implemented code needs rework

**Example:**

```
User runs: /spec-revise requirements notification-rules "FR-B2-003: unclear what 'nested groups' means - max depth? UI representation?"

Product Manager agent:
1. Reads requirements.md v1.1
2. Sees FR-B2-003: "Support nested filter groups"
3. Clarifies with user: "How many levels deep? Visual representation?"
4. Revises FR-B2-003: "Support up to 3 levels of nested filter groups with indented visual hierarchy"
5. Updates version to v1.2
6. Adds changelog: "Clarified FR-B2-003: max 3 levels, indented UI"
7. Reports impact: "Design spec needs update for 3-level indentation"
```

---

### Revising Design (/spec-revise design)

**When to use:**
- Design is technically infeasible (infinite scroll → memory leaks)
- Design violates platform guidelines discovered during research
- Missing UI state (error state not designed)
- User flow has dead end (no back button specified)
- Accessibility gap discovered

**What happens:**
1. Resumes **android-designer** agent
2. Provides agent with:
   - Original design specs (design-spec.md, user-flows.md)
   - Feedback/reason for revision
   - Technical constraint discovered
3. Agent proposes alternative design
4. Agent updates design specs with:
   - **Version bump**
   - **Revision note** documenting change
   - **Alternative approach** that addresses constraint
5. Agent outputs **impact analysis**:
   - Which analytics events need updating
   - Which code needs rework (if already implemented)

**Example:**

```
User runs: /spec-revise design notification-rules "Infinite scroll with real-time updates causes memory leaks. Need pagination or virtual list."

Designer agent:
1. Reads original design-spec.md
2. Sees: "RulesListScreen uses infinite scroll with real-time sync"
3. Proposes alternative: "Use Paging 3 with LazyColumn, load 50 items per page"
4. Updates design-spec.md:
   - REVISION NOTE: "Changed from infinite scroll to pagination (memory constraint)"
   - New design: Paging 3 pattern with load more indicator
   - Adds Loading state for pagination
5. Reports impact: "Analytics needs 'page_loaded' event added to event-spec.md"
```

---

### Revising Analytics (/spec-revise analytics)

**When to use:**
- Missing event discovered during implementation ("we forgot to track deletion")
- Event property has PII (discovered during privacy review)
- Event firing location is wrong (fires before action instead of after)
- New event needed for discovered user flow

**What happens:**
1. Resumes **android-data-scientist** agent
2. Provides agent with:
   - Original `event-spec.md`
   - Feedback/reason for revision
   - Current implementation (what events exist in code)
3. Agent revises analytics spec
4. Agent updates `event-spec.md` with:
   - **Version bump**
   - **Added/modified events**
   - **Privacy check** for new properties
5. Agent outputs **impact analysis**:
   - Which ViewModels need event tracking added
   - Which tests need event verification

**Example:**

```
User runs: /spec-revise analytics notification-rules "RuleDeleted event is missing - swipe-to-delete action has no tracking"

Data Scientist agent:
1. Reads event-spec.md v1.0
2. Sees: No RuleDeleted event exists
3. Adds RuleDeleted event:
   ```
   ### RuleDeleted
   **Trigger:** User deletes a rule (swipe or menu action)
   **Properties:**
   - rule_id: String (LOCAL_ONLY - privacy safe)
   - rule_type: RuleType (enum)
   - had_been_triggered: Boolean (was rule ever used?)
   - delete_method: DeleteMethod (SWIPE | MENU | BULK)
   ```
4. Updates version to v1.1
5. Reports impact: "Add tracking to RulesListViewModel.onDeleteRule() method"
```

---

## Revision Workflow Details

### Step 1: Validate Inputs

Check that:
```bash
# Feature specs exist
ls internal-documentation/temp/<spec-folder>/$FEATURE/

# Where <spec-folder> is:
# - prd/ for requirements
# - design/ (or ux/) for design
# - analytics/ for analytics
```

If specs don't exist, tell user to create them first.

---

### Step 2: Invoke Appropriate Agent

**For requirements:**
```
subagent_type: "android-product-manager"
description: "Revise requirements for $FEATURE"
prompt: [Template below]
```

**For design:**
```
subagent_type: "android-designer"
description: "Revise design for $FEATURE"
prompt: [Template below]
```

**For analytics:**
```
subagent_type: "android-data-scientist"
description: "Revise analytics for $FEATURE"
prompt: [Template below]
```

---

### Step 3: Prompt Template for Revision

```
SPEC REVISION REQUEST

Feature: $FEATURE
Spec Type: $SPEC_TYPE
Reason for Revision: $REASON

## Current Specifications

Read the current specs:
[For requirements] internal-documentation/temp/prd/$FEATURE/requirements.md
[For design] internal-documentation/temp/design/$FEATURE/design-spec.md
[For analytics] internal-documentation/temp/analytics/$FEATURE/event-spec.md

## Context

This revision request came from: [Designer / Developer / Reviewer / User]

Implementation Status:
- Phase X is complete
- Phase Y is in progress
- This issue was discovered during: [Design / Development / Review / Testing]

## Your Task

1. **Read current spec** and locate the section needing revision
2. **Understand the problem** from the reason provided
3. **Propose solution** that addresses the issue
4. **Update the spec file** with:
   - Version bump (increment minor version: v1.1 → v1.2)
   - Changelog entry documenting what changed and why
   - Revised section with clear, unambiguous updates
5. **Self-review** the revision (does it solve the problem completely?)
6. **Impact analysis** - what downstream effects does this change have?

## Output Required

1. **Updated spec file** with version bump and changelog
2. **Impact Analysis:**
   ```
   IMPACT ANALYSIS

   Affected Specs:
   - [x] Requirements updated (this revision)
   - [ ] Design needs update (requires /spec-revise design)
   - [ ] Analytics needs update (requires /spec-revise analytics)

   Affected Implementation:
   - RuleEditorScreen.kt:45-89 (needs rework for new requirement)
   - RuleEditorViewModel.kt:120 (validation logic change)

   Estimated Rework: 4 hours (reimplement validation, update tests)
   ```
3. **Revision summary** for user

## Version Control

Update the spec header:
```markdown
---
Spec Version: 1.2  # <-- Increment this
Last Updated: 2026-01-07
Last Changed By: /spec-revise (Designer feedback)
Previous Version: See changelog below
---

# [Spec Title]

## CHANGELOG

### Version 1.2 (2026-01-07) - REVISION
**Changed by:** Developer feedback during Phase 2 implementation
**Reason:** $REASON

**Changes:**
- Modified FR-B2-003: Clarified "nested groups" means max 3 levels with indentation
- Added FR-B2-004: Specify indentation is 16dp per level

**Impact:**
- Design spec needs 3-level visualization
- Analytics needs depth tracking property

### Version 1.1 (2026-01-05)
[Previous changelog...]
```

Follow this format strictly.
```

---

### Step 4: Agent Completes Revision

Agent will:
1. Read current spec
2. Identify issue
3. Propose fix (may ask user clarifying questions)
4. Update spec file with version + changelog
5. Perform impact analysis
6. Output summary

---

### Step 5: Propagate Changes

**After revision is complete, check impact analysis:**

If impact analysis says:
- "Design needs update" → Tell user to run `/spec-revise design`
- "Analytics needs update" → Tell user to run `/spec-revise analytics`
- "Code needs rework" → Identify which files and provide task list

**Example:**
```
Revision complete! requirements.md updated to v1.2.

NEXT STEPS (from impact analysis):
1. Design spec needs update for 3-level nesting visualization
   Run: /spec-revise design notification-rules "Add 3-level nested groups UI from FR-B2-003 revision"

2. After design updated, code rework needed:
   - RuleEditorScreen.kt:45-89 (add nesting level indicator)
   - Estimated: 4 hours
```

---

## Revision Checklist

Before marking revision complete:
- [ ] Spec file version bumped (e.g., v1.1 → v1.2)
- [ ] Changelog entry added with clear reason
- [ ] Revised content addresses the original issue
- [ ] Impact analysis completed (downstream effects documented)
- [ ] User informed of next steps (propagate changes)

---

## Integration with Workflow

**Add to /build-phase:**
If developer encounters spec issue during implementation:
1. STOP implementation
2. Run /spec-revise with the issue
3. Wait for spec revision
4. Resume implementation with updated spec

**Add to /review:**
If reviewer finds spec violation:
1. Check: Is code wrong or is spec unclear?
2. If spec unclear: Recommend /spec-revise
3. Developer runs /spec-revise, gets clarification
4. Reviewer re-reviews after spec updated

---

## Examples

### Example 1: Missing Requirement

```bash
/spec-revise requirements notification-rules "Missing FR for handling uninstalled apps"
```

PM agent adds:
```markdown
FR-B3-007: Gracefully handle rules targeting uninstalled apps
- Display "Unavailable" badge on rule
- Show "App Uninstalled" message in rule editor
- Option to delete or keep rule
- Reactivate if app reinstalled

Acceptance Criteria:
- AC-UX-015: Rule with uninstalled app shows "Unavailable" badge
- AC-FC-018: Rule doesn't crash when target app missing
```

### Example 2: Design Infeasibility

```bash
/spec-revise design notification-rules "Real-time sync on 1000+ rules causes UI jank"
```

Designer agent revises:
```markdown
REVISION (v1.2): Changed from real-time sync to batch updates

Original Design: LiveData observes Room, updates immediately
New Design: Use WorkManager periodic sync (every 5 min) + manual refresh

Rationale: Real-time sync with 1000+ rules causes 60fps violations
```

### Example 3: Analytics Privacy Issue

```bash
/spec-revise analytics notification-rules "SearchPerformed event has 'query' property which is PII"
```

Data Scientist agent fixes:
```markdown
REVISION (v1.1): Removed PII from SearchPerformed event

Changed Properties:
- ❌ REMOVED: query: String (PII - actual search text)
- ✅ ADDED: queryLength: Int (privacy-safe)
- ✅ ADDED: hasFilters: Boolean (context)

Processor Routing: Now safe for Firebase (was LOCAL_ONLY)
```

---

## Benefits

| Without /spec-revise | With /spec-revise |
|----------------------|-------------------|
| Developer improvises workarounds | Developer gets official spec update |
| Spec and code drift apart | Spec stays authoritative source of truth |
| Technical debt accumulates | Changes are documented and intentional |
| No changelog of decisions | Full audit trail of revisions |
| Impact unknown | Impact analysis before proceeding |

---

## Tips

- **Don't hesitate to revise** - specs are living documents
- **Revision is cheaper than rework** - fix spec before implementation
- **Document why** - future you needs context
- **Propagate changes** - update downstream specs too
- **Version control** - always bump version and add changelog
