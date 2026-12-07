# Cashyy Retrospective

## Weakness: we integrate in one late burst

The biggest problem from iteration 1 was merge conflicts, and the commit history on `dev` explains most of it. For the first few weeks, very little reached `dev`. Then almost everything landed in the final week, and a big chunk of it in the last two days. With many people editing the same files close to the deadline, conflicts were close to guaranteed, and we were resolving them while also trying to finish features.

The commit graphs show when work reached `dev`, which can differ from when it was written, especially with squash merges. It doesn't change the outcome: a large batch of changes shows up at once and has to be reconciled under deadline pressure.

## Corrective actions

- **Commit and push in small increments.** Push each coherent, working change to its shared feature branch instead of holding work locally until the whole feature is finished.
- **Keep review accountable.** `CONTRIBUTING.md` requires an approval from someone other than the author, with a named reviewer and a 48-hour review window per MR.
- **Use shared standards.** `CODING_STANDARDS.md` and `ARCHITECTURE.md` set naming, layering and error-handling conventions so parallel changes fit together.

## Evidence of improvement

Iteration 2 looked noticeably calmer on deadline day. Our busiest day came a few days before the due date instead of on it, and very little was left to merge when the deadline arrived. The test suite also grew into something we trust: we have both unit and instrumented tests, and the test code is about the same size as the production code.

The commit history also shows what we haven't fixed. In iteration 2, almost nothing reached `dev` for the first three weeks, and then nearly everything arrived in the final week, including a lot of weekend work right before the deadline. The process changes improved quality and reduced the deadline-day scramble, but they didn't change when we start integrating. Timing is the weakness we carry into the last iteration.

## Velocity across all three iterations

Commits to `dev` are a rough proxy for velocity. Swap in story points if you have them. Iteration 3 is still in progress, and budgets and filtering haven't been merged yet, so its bar is low.

```mermaid
xychart-beta
    title "Commits to dev by iteration"
    x-axis ["Iteration 1", "Iteration 2", "Iteration 3 (so far)"]
    y-axis "Commits" 0 --> 70
    bar [65, 43, 4]
```

## What else you could write about (not code)

- **Estimation:** did we plan more than we could finish each iteration?
- **Workload balance:** was the work spread evenly across all five members?
- **Weekend crunch:** what did it cost us in stress and review quality?
- **User evidence:** time five classmates adding an expense against our 2-minute criterion.
- **Communication:** where did Telegram escalation help, and where did work stall?

## Next iteration

We'll apply these actions first to the budget and filter work: push incremental commits, open small MRs early, merge at least twice a week, and use the mid-iteration check to rebase branches and surface blockers.
