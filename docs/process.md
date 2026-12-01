# DevTrack Team Process

**Status:** Proposed, not yet agreed by the team.

All times are IST. Items marked **(Confirm)** need a team decision.

## 1. Daily stand-up
- **When:** Monday to Thursday, 10:00 to 10:10. **(Confirm time)**
- **Where:** Team call. **(Confirm link or room)**
- **Who:** All six members.
- **Each person says:** what I did, what I will do today, and what blocks me.
- Do not solve problems in the meeting. Note who needs to talk afterwards.
- If you cannot attend, post the same three points in the team chat before 10:00.
- If you are blocked for more than half a day, tell the team chat immediately.

## 2. Friday integration check and demo
Friday is for unfinished work, the integration check and a short demo.

- **Integration check:** 15:00 to 15:45. **(Confirm time)**
- **Demo:** 15:45 to 16:15, about 5 minutes per team and then questions. **(Confirm time)**
- **Lead:** Rotates in the order Team 1, Team 2, Team 3. **(Confirm)**
- Teams merge the work that is ready into `development` through reviewed pull requests by 14:00. **(Confirm time)**

### Integration checklist
- [ ] Pull the latest `development` branch.
- [ ] The project builds and automated tests pass.
- [ ] Database migrations run on a new, empty local database.
- [ ] The application starts.
- [ ] Connections between teams that are ready work together. List any that still use mock data.
- [ ] Features that worked before still work.
- [ ] Each failure has a GitHub issue with an owner and a target date.

### Demo
Show working software from `development`. Say what is finished, what is not, and what blocks you.

## 3. Branch rules

| Branch               | Purpose          | How changes get in                                         |
| -------------------- | ---------------- | ---------------------------------------------------------- |
| `main`               | Stable releases  | Pull request from `development` **(Confirm who and when)** |
| `development`        | Combined work    | Pull request from a team branch                            |
| `team-1/2/3`         | Each team's work | Pull request from a feature branch                         |
| `feature/teamN-task` | One task         | Your own commits                                           |

- Never push straight to `main`, `development` or a team branch.
- The team guide calls the combined branch `develop`. These rules use `development`, the name in the repository. **(Confirm)**
- Create team branches from `development` if they do not exist. **(Confirm: if the team will not use them, feature pull requests go into `development`.)**
- Each team chooses a lead, who merges the team branch into `development` regularly.
- Pull the latest changes before starting work each day.
- Use lowercase names with hyphens, for example `feature/team1-auth-register`.
- Make small commits, for example `feat(team1-auth): add register endpoint (#12)`.
- Never commit passwords, tokens, keys, build output or personal settings.

## 4. Pull request rules
- Keep pull requests small and focused on one task. Open them often.
- Check the base branch before creating the pull request.
- Describe what changed and how to test it, and link the GitHub issue.
- Get approval from **your pair** and from **your rota reviewer**. (The second approval is a proposed rule. **(Confirm)**)
- Reviewers respond the same day if possible, otherwise by the next working day.
- Do not approve your own pull request.
- Resolve all review comments. After new changes, ask for another review.
- Do not merge while CI or another required check is failing or pending.
- To fix a conflict, update your branch from its base branch, run the tests and push. Ask your pair if you need help. Do not force push to a shared branch.
- A shared database table change needs a migration in its own pull request, reviewed by all three team leads.
- An API contract change must be updated in the contract file through a pull request, and the affected teams told.

## 5. Review rota
Each pull request has two reviewers: the author's pair, and the rota reviewer from another team.

| Team | Pair            |
| ---- | --------------- |
| 1    | T1-M1 and T1-M2 |
| 2    | T2-M1 and T2-M2 |
| 3    | T3-M1 and T3-M2 |

Find the week in the first column and the author at the top. The cell shows the rota reviewer.

| Week    | T1-M1 | T1-M2 | T2-M1 | T2-M2 | T3-M1 | T3-M2 |
| ------- | ----- | ----- | ----- | ----- | ----- | ----- |
| 1 and 5 | T2-M1 | T2-M2 | T3-M1 | T3-M2 | T1-M2 | T1-M1 |
| 2 and 6 | T3-M1 | T3-M2 | T1-M2 | T1-M1 | T2-M2 | T2-M1 |
| 3 and 7 | T2-M2 | T2-M1 | T3-M2 | T3-M1 | T1-M1 | T1-M2 |
| 4 and 8 | T3-M2 | T3-M1 | T1-M1 | T1-M2 | T2-M1 | T2-M2 |

- Use the week in which the pull request is opened.
- Each member is the rota reviewer for one author each week. The number of pull requests may still differ.
- If a reviewer is away or overloaded, ask in the team chat for a replacement who is not the author, and note it on the pull request. Share extra reviews around.

## 6. Definition of Done
A task is done only when every item that applies to it is true.

- [ ] The task's requirements are met.
- [ ] The code works and matches the API contract.
- [ ] Wrong input gives a clear error, not a crash.
- [ ] Screens show loading, empty and error states.
- [ ] Unit tests are written and CI is green.
- [ ] The quality gate in section 7 passes, if the change is analysed.
- [ ] The required reviewers have approved the pull request.
- [ ] The pull request is merged. **(Confirm)**
- [ ] The GitHub issue is updated or closed.

If an item does not apply, such as unit tests for a documentation change, say why in the pull request.

## 7. Quality gate
Proposed conditions. **(Confirm that the tool is set up in CI)**

| Measure                        | Condition             |
| ------------------------------ | --------------------- |
| New bugs                       | 0                     |
| New vulnerabilities            | 0                     |
| New security hotspots reviewed | 100%                  |
| New code smells                | 0 critical or blocker |
| New code coverage              | At least 80%          |
| New duplicated lines           | Less than 3%          |
| Maintainability rating         | A                     |
| Reliability rating             | A                     |
| Security rating                | A                     |

Do not report a pass unless the check has run and passed.

## 8. Agreement

| Member | Agreed (Yes/No) | Date |
| ------ | --------------- | ---- |
| T1-M1  |                 |      |
| T1-M2  |                 |      |
| T2-M1  |                 |      |
| T2-M2  |                 |      |
| T3-M1  |                 |      |
| T3-M2  |                 |      |
