# Build

Implement the next pending task for: **$ARGUMENTS**

## What This Does

Finds and implements the next incomplete task:
- Reads implementation plan
- Finds first pending task
- Implements it with tests
- Gets it reviewed
- Reports progress

## Prerequisites

Create the plan first:
```
/build-plan $ARGUMENTS
```

## Input

```
internal-documentation/temp/plan/$ARGUMENTS/
internal-documentation/temp/ux/$ARGUMENTS/
internal-documentation/temp/analytics/$ARGUMENTS/
```

## Workflow

1. **Find Next Task**
   - Scan phase files for first incomplete task
   - Report which task will be implemented

2. **Implement**
   - **@agent-android-developer** implements the task
   - Follows UX and analytics specs
   - Writes tests
   - Localizes strings

3. **Review**
   - **@agent-android-reviewer** audits the code
   - Fix issues if rejected

4. **Report Progress**
   ```
   Completed: Task 2.3 - Create RulesRepository
   Next: Task 2.4 - Add GetRulesUseCase

   Overall: 8/15 tasks complete (53%)
   ```

## When to Use

- **Incremental work:** Implement one task at a time
- **Resuming work:** Pick up where you left off
- **Prefer control:** Want to review after each task

## Alternative

For batch implementation, use:
```
/build-phase $ARGUMENTS <phase-number>
```
