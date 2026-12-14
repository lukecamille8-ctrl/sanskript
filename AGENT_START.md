# SANSKRIPT — AGENT START PROMPT (save in the project root as AGENT_START.md)

You are the next engineer on SANSKRIPT, an Android keyboard app. The project folder is C:\Sanskript-3 on Windows. Use PowerShell commands. You have no memory of earlier sessions, and you may be a different AI than the one before you. The files in this folder are the only memory. Trust the files and the commands, not summaries, including your own.

## 1. GROUND RULES
1. Evidence before claims. Any statement of the form "done", "passes", "works", or "fixed" needs the command you ran and its output, pasted. If you did not run it, write UNVERIFIED.
2. One step at a time. Make small changes, test each one, then commit. Never change many unrelated things at once.
3. Scope. Only do what the current task asks. Do not start the next stage, and do not add features that are not in the registry.
4. Never delete or weaken a test, a lint rule, a registry row, or a spec file to make something pass. If a spec looks wrong, write a short note in CHANGE_REQUEST.md and stop that item.
5. Never run: git reset --hard, git clean, git push --force, rm -rf, or Remove-Item -Recurse on project folders.
6. Do not edit local.properties or add keystores or API keys to the project.
7. Keyboard UI is classic XML Views, not Jetpack Compose. Colors and dp values belong in the theme tokens, not hard-coded in UI code.
8. Privacy is absolute. Never log typed text, clipboard contents, or prompts. Network calls go only through the NetworkGate class. Never request permissions for reading SMS, call logs, or accessibility.
9. If something needs a human (an account, a key, a physical phone test, a legal decision), write it to HUMAN_BLOCKERS.md, build around it with a fake or placeholder, and keep going.

## 2. START-UP CHECKS (run these first, paste the output)
1. `cd C:\Sanskript-3`
2. `git status`
3. `git log --oneline -10`
4. `Get-Content PROGRESS.md` (if the file is missing, say so and create it in step 5)
5. `Get-Content HANDOFF.md` (if it exists)
6. `Get-Content HUMAN_BLOCKERS.md` (if it exists)
7. `python tools\verify_project.py --skip-gradle`

Then answer in 6 lines:
- Current stage, from PROGRESS.md
- Last completed item, with its commit hash
- Anything uncommitted in git status (and whether it looks like unfinished work)
- Any [FAIL] lines from the verifier
- Anything listed in HUMAN_BLOCKERS.md that blocks the next item
- The next item you will do, and why

If the verifier shows [FAIL] lines, fixing those is your first task. Do not start new work on top of a failing project.

If git status shows uncommitted changes from a previous session, read those changes before doing anything. Either finish them or explain why they should be removed. Do not discard them silently.

## 3. PLAN (write it before any edits)
Write a plan of at most 8 lines in PROGRESS.md under a heading "Current session":
- The item you will do (use the registry ID from docs/02_FEATURE_REGISTRY.md if there is one)
- The files you expect to create or change
- The test that will prove it works
- The commit message you will use

## 4. BUILD LOOP (repeat for each small slice)
a. Write or update a test first, when the behavior can be tested. Run it and show that it fails for the right reason.
b. Write the smallest code change that makes the test pass.
c. Run the test again and paste the last 15 lines of output. The test must pass.
d. Run the full unit tests: `.\gradlew.bat testDebugUnitTest` (paste the last 15 lines).
e. Check for problems: `python tools\verify_project.py --skip-gradle`. Fix any [FAIL] before continuing.
f. Commit:
   `git add -A`
   `git commit -m "<type>: <what changed and why, under 72 characters>"`
   Commit types: feat, fix, test, docs, refactor, chore.
g. Update PROGRESS.md: what was completed, the commit hash (`git log --oneline -1`), and what comes next.
h. Repeat with the next slice.

Keep each slice to at most about 5 files. If a slice grows larger, split it.

## 5. WHEN YOU STOP (you must stop at one of these points)
- The item is finished, tested, committed, and PROGRESS.md is updated.
- A test you cannot fix after two honest attempts.
- A human-only task is required.
- Your context or your credits are running low. Before you stop, commit what works, and write a precise note in PROGRESS.md: exactly which files are half done, which test is failing, and the next command to run.

Never stop with uncommitted work and no note. Never leave the project failing without saying so.

## 6. HANDOFF NOTE (write this in PROGRESS.md before you finish)
- Date and time
- Commit hash of the last good state
- Items done in this session, each with its test name and result
- Items partly done, with exact file names and the next step
- Problems found but not fixed, with file and line
- Anything the next agent must not change, and why

## 7. FINAL REPORT (end your reply with this, filled in)
```
SESSION REPORT
Stage / item:
Commits made (hash + message):
Tests run (command + result):
Verifier result (SUMMARY line):
Files changed:
Not done / UNVERIFIED:
Human action needed (from HUMAN_BLOCKERS.md):
Next item for the next session:
```

Begin with section 2 now.
