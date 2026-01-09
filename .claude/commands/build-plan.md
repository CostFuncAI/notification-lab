# Build: Plan

Create phased implementation plan for: **$ARGUMENTS**

---

## What You Must Do

When the user runs this command, you MUST invoke the **Plan agent** using the Task tool.

**Do NOT attempt to plan yourself.** The Plan agent has specialized expertise in creating implementation plans.

---

## Step 1: Verify Prerequisites

Before invoking the Plan agent, check that these specs exist:

```bash
# Check spec status
ls internal-documentation/temp/prd/$ARGUMENTS/requirements.md
ls internal-documentation/temp/design/$ARGUMENTS/design-spec.md
ls internal-documentation/temp/analytics/$ARGUMENTS/event-spec.md
```

If any are missing, tell the user to run:
```
/spec-status $ARGUMENTS
```

---

## Step 1.5: Run Validation (MANDATORY)

**BEFORE creating plan, MUST run cross-spec validation:**

```bash
/spec-validate $ARGUMENTS
```

**If validation finds BLOCKERS:**
- DO NOT proceed to planning
- Show user the blockers
- Ask user to fix blockers and re-run /spec-validate
- Only proceed when validation shows 0 BLOCKERS

**If validation shows only WARNINGS:**
- Inform user of warnings
- Ask if they want to fix warnings now or proceed
- Document warnings that will be addressed during implementation

---

## Step 1.6: User Approval Checkpoint (REQUIRED)

Before invoking Plan agent, get explicit user approval:

**Ask user:**
```
I've validated the specifications for $ARGUMENTS and found 0 blockers.

Have you reviewed the specifications and are ready to create the implementation plan?

Review Checklist:
- [ ] Read requirements.md - all FR-XXX make sense and are complete
- [ ] Read design-spec.md - all screens/flows/states are clear
- [ ] Read event-spec.md - analytics coverage is comprehensive
- [ ] Reviewed /spec-validate output - no critical gaps
- [ ] Ready to commit to this scope (changes later are expensive)

Type 'yes' to proceed or 'no' to review specs first.
```

**If user says 'no':**
- Provide links to each spec file for review
- Offer to run /spec-status to see what exists
- Wait for user to complete review and re-run command

**If user says 'yes':**
- Proceed to Step 1.7 (Choose Planning Strategy)

---

## Step 1.7: Choose Planning Strategy

**Ask user which planning approach to use:**

```
Choose planning strategy for $ARGUMENTS:

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

OPTION 1: Layer-Based Phases (Architecturally Rigorous)

Structure: Build entire data layer → repository → domain → UI

Phases:
  Phase 1: Data Layer (models, entities, DAOs)
  Phase 2: Repository Layer (repositories, data sources)
  Phase 3: Domain Layer (use cases)
  Phase 4: Feature Module Setup (api/impl structure)
  Phase 5: ViewModel Layer (state management)
  Phase 6: UI Layer (composables, screens)
  Phase 7: Navigation & Integration
  Phase 8: Polish (localization, accessibility, analytics)

✅ Pros:
  - Respects architectural dependencies (clean foundation)
  - Clear separation of concerns
  - Easy to test each layer independently
  - Prevents circular dependencies
  - Ideal for complex features with shared data

❌ Cons:
  - No visible UI until Phase 6 (demotivating)
  - Hard to demo progress early
  - Requirements might span multiple phases
  - Long feedback loop from users

**Best for:** Complex features (4+ screens, shared data, intricate business logic)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

OPTION 2: Vertical Slice Phases (Faster Iteration)

Structure: Build complete flows (data → domain → UI) for each feature slice

Phases:
  Phase 1: Core Flow (main screen with data → domain → UI complete)
  Phase 2: Editor Flow (edit screen with full stack)
  Phase 3: Advanced Features (filters, search with full stack)
  Phase 4: Secondary Flows (settings, help)
  Phase 5: Polish (localization, accessibility, analytics)

✅ Pros:
  - Demoable UI after Phase 1 (visible progress)
  - Faster user feedback (validate UX early)
  - Requirements completed end-to-end
  - Each phase is a working feature slice
  - Ideal for experimental features

❌ Cons:
  - May require refactoring shared code later
  - Temptation to skip proper architecture
  - Potential code duplication if not careful
  - Harder to test layers independently

**Best for:** Simple features (1-3 screens), experimental features, MVPs, tight deadlines

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Which strategy do you prefer?
1. Layer-Based (default for complex features)
2. Vertical Slice (faster iteration)

Type '1' or '2' (or press Enter for strategy recommendation based on your feature)
```

**If user asks for recommendation:**
Analyze the feature and recommend:
- Count screens in design-spec.md
- Count FR requirements in requirements.md
- Assess complexity

**Recommendation Logic:**
- 1-2 screens, < 10 requirements → **Vertical Slice**
- 3-5 screens, 10-30 requirements → **Layer-Based** (default)
- 6+ screens, > 30 requirements → **Layer-Based** (required)
- Feature marked "experimental" in PRD → **Vertical Slice**

Store user's choice to pass to Plan agent.

---

## Step 2: Invoke Plan Agent

Use the Task tool with these parameters:

```
subagent_type: "Plan"
description: "Create phased implementation plan for $ARGUMENTS"
prompt: [See detailed prompt below]
```

---

## Step 2: Invoke Plan Agent

Use the Task tool with these parameters:

```
subagent_type: "Plan"
description: "Create phased implementation plan for $ARGUMENTS"
prompt: [See detailed prompt below]
```

---

## Step 3: Prompt Template for Plan Agent

When invoking the Plan agent, use this comprehensive prompt:

```
Create a phased implementation plan for the Android feature: $ARGUMENTS

## Planning Strategy

**User selected: [LAYER-BASED / VERTICAL-SLICE]**

[If LAYER-BASED selected:]
Use the standard layer-based approach:
- Phase 1: Data Layer → Phase 2: Repository → Phase 3: Domain → Phase 4-8: UI/Polish

[If VERTICAL-SLICE selected:]
Use vertical slice approach:
- Phase 1: Core flow (complete stack for main screen)
- Phase 2: Secondary flows (complete stacks for other screens)
- Phase 3+: Advanced features, polish

## Your Task

Analyze all specifications and create a detailed, phased implementation plan that breaks this feature into manageable, testable increments following Now in Android architecture patterns AND the selected planning strategy.

## Input Specifications (YOU MUST READ THESE)

1. **Product Requirements (PRD)**
   Location: internal-documentation/temp/prd/$ARGUMENTS/
   - requirements.md - Functional requirements (FR-XXX)
   - acceptance-criteria.md - Testable criteria (AC-XXX)
   - traceability-matrix.md - Requirements tracking matrix

2. **Design Specifications (UX/Design)**
   Location: internal-documentation/temp/design/$ARGUMENTS/ (or /temp/ux/$ARGUMENTS/)
   - design-spec.md - Screen specifications
   - user-flows.md - Navigation flows
   - component-library.md - Reusable components

3. **Analytics Specifications**
   Location: internal-documentation/temp/analytics/$ARGUMENTS/
   - event-spec.md - Events to track
   - dashboard-spec.md - Success metrics

## Architecture Context (CRITICAL)

This is an Android application following **Now in Android (NiA)** architecture:

### Three-Layer Architecture
1. **Data Layer** - Room database (offline-first), repositories, data sources
2. **Domain Layer** - Use cases with single `operator fun invoke()`
3. **UI Layer** - Jetpack Compose + ViewModels with StateFlow

### Module Structure
```
:app                          - Navigation scaffolding, NavHost
:core:model                   - Data classes, domain models
:core:database                - Room entities, DAOs, Database
:core:data                    - Repository interfaces + implementations
:core:datastore               - DataStore for preferences
:core:domain                  - Use cases
:core:ui                      - Shared composables
:core:designsystem            - Material 3 components
:core:analytics               - Analytics tracking
:feature:<name>:api           - Navigation routes, public contracts (NEW features)
:feature:<name>:impl          - ViewModels, Composables, NavGraph (NEW features)
:feature:<name>               - Single module (LEGACY features: notifications, rules, settings)
```

### Dependency Flow (Bottom-Up)
```
core:model, core:common (foundation)
    ↓
core:database, core:datastore, core:network
    ↓
core:data (repositories)
    ↓
core:domain (use cases)
    ↓
core:ui, core:designsystem
    ↓
feature:*:api (public contracts)
    ↓
feature:*:impl (implementations)
    ↓
:app (integration)
```

## Phase Structure Requirements

Create phases following the dependency order:

### Phase 1: Data Layer (Foundation)
- Create data models in `core:model`
- Create Room entities in `core:database`
- Create DAOs with Flow-based queries
- Add database migrations if needed
- **No UI, no ViewModel, no use cases**

### Phase 2: Repository Layer
- Create repository interfaces in `core:data`
- Implement repositories (coordinate DAOs + DataStore)
- Create data sources (LocalXxxDataSource)
- **No UI, no ViewModel, no use cases**

### Phase 3: Domain Layer
- Create use cases in `core:domain`
- Each use case: single `operator fun invoke()`
- Business logic and validation
- **No UI, no ViewModel**

### Phase 4: Feature Module Setup
- Create feature module structure (api/impl split for NEW features)
- Define navigation routes in `:api` module
- Create UI state sealed classes/interfaces
- **No ViewModel implementation, no Composables**

### Phase 5: ViewModel Layer
- Create ViewModels in `:impl` module
- Implement UI state management (StateFlow)
- Integrate analytics helper (inject domain helper, not raw AnalyticsCollector)
- Map use cases to ViewModel methods
- **No Composables yet**

### Phase 6: UI Layer
- Create Composables and screens
- Implement all UI states: Loading, Success, Error, Empty
- Add @Preview functions
- Create screenshot tests (Roborazzi)
- Extract reusable components

### Phase 7: Navigation & Integration
- Create NavGraph in `:impl/navigation`
- Register routes and navigation logic
- Integrate with app-level NavHost
- Add deep link support

### Phase 8: Polish & Quality
- Localization to all 10 languages (values, values-ar, values-bn, values-de, values-es, values-fr, values-hi, values-ja, values-pt, values-ru, values-zh-rCN)
- Accessibility verification (48dp touch targets, content descriptions, TalkBack)
- Analytics integration verification (all events from event-spec.md)
- Update requirements traceability matrix
- Documentation

## Task Format (MANDATORY)

For EACH task in EACH phase, provide:

```markdown
### Task X.Y: [Task Name]

**Description:** Clear description of what to build

**Requirements:** FR-XXX, FR-YYY (reference specific requirements from PRD)

**Acceptance Criteria:** AC-XXX, AC-YYY (reference specific criteria)

**Files to Create:**
- `path/to/File.kt` - Purpose and responsibility

**Files to Modify:**
- `path/to/ExistingFile.kt` - What changes and why

**Tests Required:**
- `path/to/FileTest.kt` - What scenarios to test

**Traceability Update:**
Mark these FR-XXX as IMPLEMENTED in traceability-matrix.md

**Dependencies:**
- Requires Task X.Y to be complete
- Requires [external dependency]

**Estimated Complexity:** Small | Medium | Large
```

## Quality Criteria for Each Phase

### Testability
- Every class MUST have corresponding tests
- ViewModels: State transition tests using Turbine
- Repositories: Integration tests with in-memory Room DB
- Use Cases: Unit tests with mocked dependencies
- Composables: Screenshot tests for critical UI

### Scalability
- No class > 150 lines (extract if larger)
- Single Responsibility Principle strictly enforced
- ViewModels delegate to use cases, no business logic
- Composables extracted to < 200 lines

### Maintainability
- Interface-based design (depend on abstractions)
- Clear module boundaries (no circular dependencies)
- Consistent naming conventions
- KDoc for all public APIs

### Requirements Coverage
- Every task maps to specific FR-XXX requirements
- Every phase has clear acceptance criteria
- Traceability matrix updated after each task

## Output Location

Write all plan documents to:
```
internal-documentation/temp/plan/$ARGUMENTS/
├── overview.md              # Summary, dependency graph, phase order
├── phase-1-data.md          # Data layer tasks
├── phase-2-repository.md    # Repository layer tasks
├── phase-3-domain.md        # Domain layer tasks
├── phase-4-feature-module.md # Feature module setup
├── phase-5-viewmodel.md     # ViewModel tasks
├── phase-6-ui.md            # UI/Composables tasks
├── phase-7-navigation.md    # Navigation integration
└── phase-8-polish.md        # Localization, accessibility, analytics
```

## Critical Constraints

1. **Bottom-Up Implementation** - Data → Repository → Domain → UI
2. **No Code in Planning** - You create plan documents, not source code
3. **Explicit File Paths** - Specify exact file paths with line-level detail where possible
4. **Requirements Mapping** - Every task references FR-XXX and AC-XXX
5. **Test Coverage** - Every task includes test requirements
6. **Dependency Clarity** - Make prerequisites explicit

## What Makes a Good Phase

✅ **Independently Buildable** - Phase compiles without future phases
✅ **Independently Testable** - Tests run without future phases
✅ **Clear Scope** - 3-7 tasks per phase (not too big, not fragmented)
✅ **Clear Entry/Exit** - Obvious when phase starts and ends
✅ **Requirements Mapped** - All tasks link to FR-XXX and AC-XXX

## Common Pitfalls to Avoid

❌ **Don't create phases that skip layers** (e.g., Data + UI in one phase)
❌ **Don't create tasks without FR-XXX references**
❌ **Don't create phases that are too large** (>10 tasks = split it)
❌ **Don't forget tests** (every code task needs test task)
❌ **Don't forget localization** (must be in polish phase)
❌ **Don't mix feature modules** (api/impl split vs single module)

## Analyze Before Planning

Before creating phases:
1. Read ALL specifications thoroughly
2. Identify all data models, entities, repositories needed
3. Identify all screens, ViewModels, navigation flows
4. Count requirements (FR-XXX) and map to implementation areas
5. Identify shared vs feature-specific code
6. Note any complex requirements that need breaking down

## Final Deliverable

After creating all phase files, summarize:
```
Plan created for: $ARGUMENTS

Phases: X phases
Total Tasks: Y tasks
Estimated Files: Z new files, W modified files

Phase Breakdown:
- Phase 1: Data Layer (N tasks)
- Phase 2: Repository (N tasks)
- Phase 3: Domain (N tasks)
- Phase 4: Feature Module (N tasks)
- Phase 5: ViewModel (N tasks)
- Phase 6: UI (N tasks)
- Phase 7: Navigation (N tasks)
- Phase 8: Polish (N tasks)

Next Step: User should review plan, then run /build-phase $ARGUMENTS 1
```

Now, create the implementation plan following all constraints above.
```

---

## Step 4: After Plan Agent Completes

Once the Plan agent finishes:

1. **Show the user the summary** - List phases and task counts
2. **Tell them where to find plans** - `internal-documentation/temp/plan/$ARGUMENTS/`
3. **Explain next steps** - `/build-phase $ARGUMENTS 1` to start implementation

---

## Example Usage

```
User runs: /build-plan notification-rules

You invoke Plan agent with the template above, substituting $ARGUMENTS with "notification-rules"

Plan agent creates:
- overview.md
- phase-1-data.md
- phase-2-repository.md
- phase-3-domain.md
- phase-4-feature-module.md
- phase-5-viewmodel.md
- phase-6-ui.md
- phase-7-navigation.md
- phase-8-polish.md

You show user: "Plan created! 8 phases, 47 tasks. Review at internal-documentation/temp/plan/notification-rules/"
```

---

## Important Notes

- **You orchestrate, Plan agent executes** - Your job is to invoke the agent with the right context
- **Don't skip the agent** - Always use Task tool, never try to plan yourself
- **Comprehensive context** - Give Plan agent everything it needs in one prompt
- **Wait for completion** - Plan agent works autonomously and returns when done
