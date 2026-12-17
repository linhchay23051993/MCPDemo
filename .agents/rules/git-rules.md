---
description: Mandatory Git commit and push confirmation workflow after implementing features, fixing bugs, refactoring, or completing unit tests.
trigger: always_on
---

# Git & Push Confirmation Rules

## 1. Mandatory Confirmation After Changes & Unit Tests
- After completing **any** code change (adding a feature, fixing a bug, refactoring, updating UI/resources, or modifying configuration/rules) and finishing the relevant **unit tests** (and QA if applicable):
  - **NEVER** run `git push` automatically without user approval.
  - **ALWAYS** ask the user this exact confirmation question before finishing the turn:
    > **Bạn có muốn push code không? (Yes / No)**

## 2. Handling User Response
- **If the user answers `Yes`** (or an explicit affirmative such as `Có`, `OK`, `Push`):
  1. Check `git status` to ensure no build artifacts, temporary files, or secrets (e.g., `local.properties`, keystores, tokens) are staged.
  2. Stage the relevant changes, create a clear, descriptive commit message, and run `git push` to the tracked remote branch.
  3. Report the pushed commit hash and target branch to the user.
- **If the user answers `No`** (or declines such as `Không`, `Chưa`):
  - Do **NOT** run `git push`. Leave changes safely on the local workspace.

## 3. Exception
- Skip the confirmation prompt **only** when the user explicitly instructed to commit and push in the same request.
