# SANSKRIPT — AUTOPILOT (run the task board without naming stages)

## What it does
You start it once. It loops over the task board by itself:
1. Picks the next task whose dependencies are certified.
2. Starts a fresh builder agent on that one task.
3. Checks the builder's work with the verifier, and commits leftovers only if security checks are clean.
4. Runs the verifier itself (the agent does not get to grade its own work).
5. Starts a reviewer agent that checks the acceptance test and file boundaries, and writes PASS or FAIL.
6. Certifies only if the verifier has zero `[FAIL]` and the reviewer wrote PASS. Otherwise it rejects, retries, or stops.
7. Moves to the next task.

It stops by itself when: no task is claimable, a task fails three times (written to `HUMAN_BLOCKERS.md`), a reviewer disagrees, a limit is reached, or you create a `STOP` file.

## Files (copy into `C:\Sanskript-3\tools\` unless noted)
| File | Where | Change? |
|---|---|---|
| `autopilot.py` | `tools\` | new |
| `coord.py` | `tools\` | **replace** your old copy (fixes: submit refuses uncommitted work; pause/resume) |
| `AUTOPILOT.md` | project root | new (this file) |

## One-time setup (about 10 minutes)

**1. Copy the files** as in the table above.

**2. Add these lines to the end of `C:\Sanskript-3\.gitignore`, then save:**
```
tasks.json
tasks.tmp
ACTIVITY.log
tools/.locks/
VERIFY_REPORT.txt
autopilot_logs/
autopilot_prompt.md
reports/
STOP
HUMAN_BLOCKERS.md
```
Why: these are generated working files. If they're committed, every checkpoint and merge gets noisy or conflicts.

**3. Commit:** **VCS → Commit…**, message `Add autopilot`.

**4. Create the board** (skip if it already exists; `status` tells you):
```
python tools\coord.py status
```
If it says "not found":
```
python tools\coord.py init
python tools\coord.py seed tools\seed_stage2.json
```

**5. Check the agent command.** The first `--dry-run` creates `tools\autopilot.json`:
```
python tools\autopilot.py --dry-run
```
Expect: `DRY RUN - nothing will be claimed or run.` and the next task listed.

Now open `tools\autopilot.json` in Android Studio. The `agent_cmd` line is my best guess at Claude Code's headless command. **Verify it before the first real run:**
```
claude --help
```
Look for the non-interactive flag (`-p`/`--print`), the permission-mode flag, and the allowed-tools flag. If the names differ, edit `agent_cmd` to match the help text. Keep `"{prompt}"` in the list: it's where the instruction goes.

If `claude` is not on your PATH, put the full path to it in `agent_cmd` (for example `"C:\\Users\\<you>\\AppData\\Roaming\\npm\\claude.cmd"`).

## First run: supervised, one task
```
python tools\autopilot.py --max-tasks 1 --no-certify
```
Watch the terminal. When it finishes:
```
python tools\coord.py status
```
You should see one task in `review`. Read its log in `autopilot_logs\` (the newest file ending in `-build.log`). If the builder did something you don't like, stop here and fix the prompt before going further.

Then run the certification on that task alone:
```
python tools\autopilot.py --max-tasks 0
```
(It will certify the task waiting in `review`, then stop.)

## Normal run
```
python tools\autopilot.py --max-tasks 3
```
Replace 3 with how many tasks you want in one session. Start small; raise the number once the first ones look right.

## Stopping it
- Clean stop: in the project root, create an empty file named `STOP`:
  ```
  New-Item STOP
  ```
  It stops after the current step. Delete `STOP` to allow the next run.
- Emergency stop: Ctrl+C in the terminal. This can leave one task `claimed`. Fix it with `python tools\coord.py release <ID> --agent HUMAN --force`.

## Reading the result
| What you want | Command |
|---|---|
| What is done, what is stuck | `python tools\coord.py status` |
| What happened, in order | the last 30 lines of `autopilot_logs\autopilot.log` |
| Why a task was rejected | `reports\<ID>-verdict.txt` (first line PASS/FAIL, then evidence) |
| What the verifier found | `reports\<ID>-report.txt` |
| What the builder did | newest `autopilot_logs\...-build.log` |
| Anything needing you | `HUMAN_BLOCKERS.md` |

## What the gates do and do not prove
- **Verifier** (`verify_project.py --fresh`): proves the build passes, tests actually ran with real counts, no secrets, no forbidden permissions, no spec files deleted, the registry intact.
- **Reviewer agent**: a second AI reading the diff and the acceptance test. It can be wrong. It is not proof.
- **Not proven by any script:** how the keyboard feels, gesture comfort, how it looks, store-policy outcomes. Those need your phone.

So: the autopilot removes the need to manage stages. It does **not** remove your check at the end of each stage.

## Your checkpoint at the end of each stage (15 minutes)
1. `python tools\verify_project.py --fresh` → no `[FAIL]`.
2. Install on your phone and try the keyboard yourself.
3. `git log --stat -10` → no surprises.
4. `python tools\verify_project.py --baseline` → records the trusted state.
Only then start the next batch of tasks.

## Limits to know before you rely on it
- **The board only has Stage 2 tasks.** The autopilot only works through tasks that exist in `tasks.json`. Stage 3 and later must be added as seed files; ask for the next seed when Stage 2 is certified.
- **Vague acceptance = weak gate.** The reviewer checks the `acceptance` text. The Stage 2 seed was written quickly; some acceptance lines (for example S2-00) are general. Tighten each one to a specific test name before a long unattended run.
- **Cost:** each task runs about three agent sessions (build, review, and one retry if needed). Check your credit balance before a 5-task run.
- **Time:** the verifier runs a full Gradle build on each certification. Expect several minutes per task.
- **Other agents:** this works with any command-line agent that takes a prompt and exits. Gemini CLI, Codex CLI and others have different flags; you'd set `agent_cmd` to match. If an agent has no such command, the autopilot can't drive it; use `autopilot_prompt.md` manually instead.
- **Tested in a simulation, not on your PC.** I tested the loop, the gates, the blocking and the stop file with a stand-in agent on Linux. I have not run it against real Claude Code or on Windows. The first supervised run is the real test.
