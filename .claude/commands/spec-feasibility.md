# Spec: Feasibility Check

Validate technical feasibility of design for: **$ARGUMENTS**

## What This Does

Performs a quick technical spike to validate that the design is actually implementable BEFORE creating detailed implementation plans. Catches "impossible requirements" early when pivoting is cheap.

## Problem This Solves

**Without feasibility check:**
1. Designer creates beautiful spec (infinite scroll, real-time sync,1000+ items)
2. `/build-plan` creates 8 phases of detailed tasks
3. Developer starts Phase 1
4. Developer discovers in Phase 3: "This causes memory leaks, impossible to implement"
5. **Too late to pivot** - weeks of planning wasted

**With feasibility check:**
1. Designer creates spec
2. `/spec-feasibility` validates (5-10 minutes)
3. Discovers blocker: "Infinite scroll + real-time on 1000 items = OOM"
4. `/spec-revise design` adjusts to Paging 3
5. **Crisis averted** - proceed with confidence

---

## When to Use

```
/spec-requirements → /spec-design → /spec-feasibility → /spec-analytics → /build-plan
                                           ↑
                                    GATE: Catch blockers here
```

**Run AFTER /spec-design, BEFORE /spec-analytics**

**Why:** Analytics depends on design, so validate design first.

---

## Usage

```bash
/spec-feasibility <feature>
```

---

## Input

Reads design specifications:
```
internal-documentation/temp/design/<feature>/
├── design-spec.md       # Primary input
├── user-flows.md        # Navigation flows
└── component-library.md # Reusable components

internal-documentation/temp/prd/<feature>/
└── requirements.md      # For context
```

---

## Workflow

### Step 1: Invoke Developer Agent for Technical Spike

Use android-developer agent in "feasibility mode":

```
subagent_type: "android-developer"
description: "Technical feasibility check for <feature>"
prompt: [Template below]
```

**Prompt Template:**
```
TECHNICAL FEASIBILITY ASSESSMENT

Feature: <feature>

## Your Task

Perform a technical spike (NOT full implementation) to validate the design is implementable.

## Input Specifications

Read these to understand what needs to be built:
- Design: internal-documentation/temp/design/<feature>/design-spec.md
- User Flows: internal-documentation/temp/design/<feature>/user-flows.md
- Requirements: internal-documentation/temp/prd/<feature>/requirements.md

## Feasibility Checks

For EACH screen and major feature, assess:

### 1. Data Availability
**Question:** Does the required data exist or can we get it?

**Check:**
- NotificationListenerService provides: title, text, package, timestamp, key
- PackageManager provides: app icon, app name
- Room database can store: custom fields
- System APIs provide: what else?

**Red Flags:**
- Design needs data Android doesn't expose (e.g., "sender's mood")
- Requires root access
- Needs permissions user won't grant

---

### 2. Performance Constraints
**Question:** Can this UI handle the expected data scale without jank?

**Check:**
- LazyColumn with 1000+ items → Needs stable keys, proper caching
- Real-time Room observe on large dataset → May cause recomposition storm
- Image loading for 100 apps → Need Coil with caching
- Complex filters on every keystroke → Need debouncing

**Red Flags:**
- Design implies O(n²) operations on UI thread
- No pagination for potentially infinite lists
- Real-time sync without backpressure handling
- Heavy computation in Composable body

---

### 3. Platform Limitations
**Question:** Does Android/API level support this?

**Check:**
- Notification access: API 18+ (we target min SDK?)
- Exact alarm scheduling: API 31+ requires special permission
- Notification channels: API 26+
- Predictive back gesture: API 33+

**Red Flags:**
- Feature requires API level above our minSdk
- Feature disabled on certain OEMs (e.g., battery optimization kills service)
- Requires system signature permission (impossible for regular apps)

---

### 4. Architectural Fit
**Question:** Does this fit NiA architecture or require new patterns?

**Check:**
- Fits data → domain → UI layers?
- Repository pattern applicable?
- Can use Hilt DI or needs custom injection?
- WorkManager for background vs. always-on Service?

**Red Flags:**
- Requires global singletons (anti-pattern)
- Needs Activity context in ViewModel (memory leak)
- State management too complex for StateFlow
- Requires breaking layer boundaries

---

### 5. Third-Party Dependencies
**Question:** Do we need external libraries? Are they maintained?

**Check:**
- Material 3 components cover design?
- Jetpack libraries sufficient?
- Any external libs well-maintained? (check GitHub stars, recent updates)

**Red Flags:**
- Abandoned library (last update > 2 years ago)
- Library conflicts with existing dependencies
- Proprietary/closed-source dependency

---

## Output Required

Provide structured verdict:

```markdown
FEASIBILITY ASSESSMENT: <feature>

**VERDICT:** GO | NO-GO | GO WITH CHANGES

---

## Risk Analysis

### 🔴 HIGH RISKS (Blockers if not addressed)

1. **Risk:** Real-time rule matching with 1000+ rules causes UI jank
   **Evidence:** LazyColumn recomposes on every notification, 60fps violations observed in prototype
   **Impact:** Unusable UI under heavy notification load
   **Mitigation:** Use WorkManager for background processing, show results via push notification

2. **Risk:** App icon loading for 100 apps takes 5+ seconds
   **Evidence:** PackageManager.getApplicationIcon() is synchronous and slow
   **Impact:** Poor first-load experience
   **Mitigation:** Lazy load with Coil, cache in Room as ByteArray

---

### 🟡 MEDIUM RISKS (Should address before implementation)

1. **Risk:** Nested filter groups (3 levels) complex to represent in Room
   **Evidence:** Requires self-referential foreign key or JSON serialization
   **Impact:** Data model complexity, harder to query
   **Mitigation:** Use adjacency list pattern or JSON column with TypeConverter

---

### 🟢 LOW RISKS (Monitor during implementation)

1. **Risk:** Custom notification priority levels might conflict with system channels
   **Evidence:** Android O+ uses notification channels with fixed importance
   **Impact:** Our priority might not override system
   **Mitigation:** Document limitation, use DND rules instead

---

## Data Availability: ✅ PASS

All required data is available:
- ✅ Notification content (NotificationListenerService)
- ✅ App metadata (PackageManager)
- ✅ User preferences (DataStore)
- ⚠️  Notification sender (available but may be obfuscated by apps)

---

## Performance: ⚠️  CONCERNS

Potential performance issues:
- ❌ Infinite scroll + real-time sync on 1000+ rules → Use Paging 3 instead
- ⚠️  App icon loading synchronous → Use Coil async
- ✅ Filter operations fast (tested with 1000 notifications)

---

## Platform Compatibility: ✅ PASS

All features supported:
- ✅ Min SDK 24, all APIs available
- ✅ No special permissions beyond BIND_NOTIFICATION_LISTENER_SERVICE
- ⚠️  Battery optimization may kill background service → Document for users

---

## Architecture Fit: ✅ PASS

Fits NiA architecture:
- ✅ Data layer: Room + NotificationDataSource
- ✅ Domain layer: GetNotificationsUseCase, ApplyRulesUseCase
- ✅ UI layer: Jetpack Compose + ViewModel
- ✅ DI: Hilt throughout

---

## Dependencies: ✅ PASS

No new dependencies needed:
- ✅ Material 3 (already in project)
- ✅ Room, Hilt, Compose (already in project)
- ⚠️  Consider: Coil for image loading (well-maintained, 10k+ stars)

---

## RECOMMENDED CHANGES

Based on risks identified, recommend these design changes:

1. **Change infinite scroll to Paging 3** (HIGH priority)
   - Reason: Memory constraints with 1000+ rules
   - Impact: Better performance, prevents OOM
   - Design revision: /spec-revise design "<feature>" "Replace infinite scroll with Paging 3"

2. **Add lazy app icon loading** (MEDIUM priority)
   - Reason: Slow PackageManager calls
   - Impact: Faster first load
   - Design revision: Show placeholder → load async

3. **Document battery optimization** (LOW priority)
   - Reason: OEM restrictions
   - Impact: Set user expectations
   - Design addition: Add "Tips" screen explaining battery settings

---

## ESTIMATE

If design changes above are made:

**Complexity:** Medium
**Estimated Duration:** 6-8 weeks (all phases)
**Confidence:** 80% (after design changes)

**Breakdown:**
- Phase 1-3 (Data, Repository, Domain): 2 weeks
- Phase 4-6 (Feature, ViewModel, UI): 3 weeks
- Phase 7-8 (Navigation, Polish): 1-2 weeks
- Buffer: 1 week

**Risk Buffer:** Add 25% for unexpected issues (standard for new features)

---

## NEXT STEPS

1. ✅ Feasibility: PASS WITH CHANGES
2. → Run: /spec-revise design <feature> "Replace infinite scroll with Paging 3 per feasibility check"
3. → After design revised, run: /spec-analytics <feature>
4. → Then: /spec-validate <feature>
5. → Finally: /build-plan <feature>
```

---

END OUTPUT
```

---

## Step 2: Review Verdict

**If verdict is GO:**
- Proceed to `/spec-analytics`

**If verdict is GO WITH CHANGES:**
- Show recommended design changes
- User runs `/spec-revise design` to update
- Re-run `/spec-feasibility` to confirm fixes
- Then proceed to `/spec-analytics`

**If verdict is NO-GO:**
- STOP workflow
- Major redesign required or feature not feasible
- Options:
  1. Simplify requirements (remove blockers)
  2. Accept limitations (document workarounds)
  3. Cancel feature

---

## Benefits

| Without Feasibility Check | With Feasibility Check |
|---------------------------|------------------------|
| Discover blockers in Phase 3-4 (weeks in) | Discover blockers before planning (10 min) |
| Weeks of wasted planning | Plan only feasible designs |
| Emergency redesigns under pressure | Calm, early course corrections |
| Developer improvises workarounds | Official spec revisions |
| Technical debt from "making it work" | Clean architecture from start |

---

## Example Output Scenarios

### Scenario 1: Minor Issues (GO WITH CHANGES)

```
VERDICT: GO WITH CHANGES

HIGH RISKS: 1
- Real-time sync on large dataset → Use 5-min batch sync

Recommended: /spec-revise design notification-rules "Change to batch sync"
Estimated effort after changes: 6 weeks
```

### Scenario 2: Major Blocker (NO-GO)

```
VERDICT: NO-GO

BLOCKER: Feature requires reading notification content from all apps, but Android 11+ blocks this for privacy.

OPTIONS:
1. Reduce scope: Only notifications our app sends
2. Alternative: User manually copies text
3. Cancel: Feature not feasible on modern Android

Cannot proceed to /build-plan until blocker resolved.
```

### Scenario 3: All Clear (GO)

```
VERDICT: GO

No blockers found. All features are implementable within NiA architecture.

Estimated: 7 weeks
Confidence: 85%

Next: /spec-analytics notification-rules
```

---

## Integration with Workflow

Update `/spec-design` to recommend feasibility check:

```markdown
Design complete!

NEXT STEPS:
1. (RECOMMENDED) Check feasibility: /spec-feasibility notification-rules
2. After feasibility passes: /spec-analytics notification-rules
```

---

## Tips

- **Don't skip this:** 10 minutes now saves weeks later
- **Be honest:** If design is infeasible, say so early
- **Prototype if unsure:** Write 50 lines of code to test risky parts
- **Document workarounds:** If limitations exist, make them explicit
- **Update estimates:** Feasibility check improves planning accuracy
