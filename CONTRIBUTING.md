# Contributing

## 1. Branches

- `main` is protected. Nobody pushes to it directly.
- Branch from the latest `dev` to work on a new issue.
- One branch per issue, named `<issue_number>-<short-description>`
    - Example: `14-cashback-history-screen`

For specificity:

- A feature would have it's own branch.
- A user story would have its own branch, e.g. `<issue_number>-<short-description>/<user-story>`

## 2. Merge requests

- Every change reaches `dev` through a merge request.
- MR title: `#<issue> <what it does>` — e.g. `#14 Show cashback history`
- The description says what changed and how to check it, and includes `Closes #14`.
- **1 approval** from someone who did not write the code is required.
- **A merge is blocked if:**
    - any unit test fails (`./gradlew test`)
    - new logic has no unit test
    - there is no description, or there are unresolved review comments
- The **author** merges after approval and deletes the branch.

## 3. Who reviews whom

| Author      | Reviewer    |
| ----------- | ----------- |
| Armaanpreet | Erick       |
| Eniola      | Lloyd       |
| Erick       | Armaanpreet |
| Lloyd       | Noah        |
| Noah        | Eniola      |

Reviews should be done within 48h. Authors should ping reviewers if they haven't reviewed within 48h and escalate to the group on telegram.

## 4. Definition of done

A story is done when:

- [ ] all its developer tasks are closed
- [ ] its logic has unit tests, and they pass
- [ ] it was merged to `dev` through a reviewed MR (Merge Request)
- [ ] the app builds and runs from `dev` without errors
- [ ] the issue is closed
