#!/usr/bin/env python3
"""
SANSKRIPT autopilot — runs the task board without you naming stages.
Save as tools/autopilot.py. Config is written to tools/autopilot.json on first run.

One pass per task:
  1. pick next claimable task (coord.py next)           -> claim it
  2. run a fresh builder agent on that task only        -> agent codes, tests, commits, submits
  3. checkpoint-commit leftovers ONLY if the verifier is clean
  4. run the verifier yourself (not the agent)          -> reports/<ID>-report.txt
  5. run a reviewer agent for the acceptance check      -> reports/<ID>-verdict.txt
  6. certify ONLY if verifier has zero [FAIL] AND reviewer wrote PASS
  7. repeat

Stops when: STOP file exists, no claimable task, max_tasks reached, a task is
blocked after max_attempts_per_task, or the agent command is missing.
Stop at any time: create an empty file named STOP in the project root.
"""
from __future__ import annotations
import argparse, datetime, json, re, shutil, subprocess, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TOOLS = ROOT / "tools"
CFG_FILE = TOOLS / "autopilot.json"
LOG_DIR = ROOT / "autopilot_logs"
MAIN_LOG = LOG_DIR / "autopilot.log"
PROMPT_FILE = ROOT / "autopilot_prompt.md"
STOP_FILE = ROOT / "STOP"
BLOCKERS = ROOT / "HUMAN_BLOCKERS.md"
REPORTS = ROOT / "reports"
PY = sys.executable

DEFAULT_CFG = {
    "agent_name": "AUTO",
    # ⚠ VERIFY these flags against your installed Claude Code: run `claude --help`.
    # Headless runs need tool permissions, or the agent cannot run python/git/gradle.
    "agent_cmd": ["claude", "-p", "{prompt}", "--permission-mode", "acceptEdits",
                  "--allowedTools", "Bash Edit Write Read Glob Grep"],
    "agent_timeout_minutes": 90,
    "max_tasks": 5,
    "max_attempts_per_task": 3,
    "auto_certify": True,
    "checkpoint_commit": True,
    "verify_args": ["--fresh"],
}
# Checks that must pass before ANY checkpoint commit (full verifier is the certification gate).
SECURITY_CHECKS = ("secrets", "forbidden permissions", "keystores", "debuggable", "AccessibilityService")
SHORT_PROMPT = "Read the file autopilot_prompt.md in the project root and follow it exactly. Do only what it says."


def now() -> str:
    return datetime.datetime.now().isoformat(timespec="seconds")


def log(msg: str) -> None:
    LOG_DIR.mkdir(exist_ok=True)
    line = f"{now()} {msg}"
    print(line, flush=True)
    with MAIN_LOG.open("a", encoding="utf-8") as f:
        f.write(line + "\n")


def sh(cmd, timeout=None, out_file=None, shell=False):
    try:
        if out_file:
            with out_file.open("w", encoding="utf-8") as f:
                p = subprocess.run(cmd, cwd=ROOT, stdout=f, stderr=subprocess.STDOUT, timeout=timeout, shell=shell)
            return p.returncode, ""
        p = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, encoding="utf-8",
                           errors="replace", timeout=timeout, shell=shell)
        return p.returncode, (p.stdout or "") + (p.stderr or "")
    except FileNotFoundError:
        return 127, f"not found: {cmd[0] if isinstance(cmd, list) else cmd}"
    except subprocess.TimeoutExpired:
        return 124, "timeout"


def coord(*args):
    return sh([PY, str(TOOLS / "coord.py"), *args], timeout=120)


def board():
    return json.loads((ROOT / "tasks.json").read_text(encoding="utf-8"))["tasks"]


def task(tid):
    return next(t for t in board() if t["id"] == tid)


def current_branch() -> str:
    _, out = sh(["git", "branch", "--show-current"], timeout=30)
    return out.strip() or "main"


def git_dirty() -> bool:
    _, out = sh(["git", "status", "--porcelain"], timeout=30)
    return bool(out.strip())


def verifier_fails(report: Path) -> list[str]:
    return [l for l in report.read_text(encoding="utf-8", errors="replace").splitlines() if l.startswith("[FAIL]")]


def block(tid: str, reason: str) -> None:
    with BLOCKERS.open("a", encoding="utf-8") as f:
        f.write(f"\n- AUTOPILOT-{tid} | {now()} | {reason}\n")
    log(f"BLOCKED {tid}: {reason}")


def run_agent(cfg, role: str, tid: str, body: str) -> int:
    LOG_DIR.mkdir(exist_ok=True)
    PROMPT_FILE.write_text(body, encoding="utf-8")
    exe = cfg["agent_cmd"][0]
    resolved = shutil.which(exe)
    if not resolved:
        log(f"ERROR: agent command '{exe}' not found on PATH. Edit tools\\autopilot.json (agent_cmd).")
        return 127
    args = [resolved] + [SHORT_PROMPT if a == "{prompt}" else a for a in cfg["agent_cmd"][1:]]
    stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    logf = LOG_DIR / f"{stamp}-{tid}-{role}.log"
    log(f"RUN {role} agent for {tid} (output -> autopilot_logs\\{logf.name})")
    on_win = sys.platform == "win32"
    cmd = subprocess.list2cmdline(args) if on_win else args
    rc, _ = sh(cmd, timeout=cfg["agent_timeout_minutes"] * 60, out_file=logf, shell=on_win)
    log(f"agent {role} for {tid} exited with code {rc}")
    return rc


def builder_prompt(cfg, t) -> str:
    n = cfg["agent_name"]
    return f"""# AUTOPILOT BUILDER — task {t['id']}
You are the autonomous builder "{n}" on SANSKRIPT, a project in this folder. You have no memory: the files are your memory.

Task: {t['id']} — {t['title']}
Registry IDs: {', '.join(t['registry_ids']) or 'none'}
Current branch: {current_branch()}
You may edit ONLY these paths: {', '.join(t['owns'])}
Acceptance (prove it with a command you run): {t['acceptance']}

STEPS
1. Run: python tools\\coord.py show {t['id']}
   If "notes" is not empty, this task was started before. Continue from the last note. Do not redo finished work.
2. Read AGENTS.md. Read the spec sections for the registry IDs above (docs/02 rows, then the docs they cite).
3. Work in small slices of at most 5 files. After each slice: run the relevant tests, commit with a message containing {t['id']}, then run:
   python tools\\coord.py log {t['id']} --agent {n} "<what you did; what is next>"
4. When the acceptance is proven: commit everything, then run:
   python tools\\coord.py submit {t['id']} --agent {n} --branch {current_branch()} --note "<test names and their results>"
5. If you cannot finish in this session: commit your work, then run:
   python tools\\coord.py pause {t['id']} --agent {n} --note "EXACT state: done ...; next ...; blocked by ..."
   For a human-only blocker (account, API key, device, legal decision), also append a line to HUMAN_BLOCKERS.md.

RULES
- Never edit tasks.json, ACTIVITY.log, docs/02_FEATURE_REGISTRY.md, settings.gradle.kts, or anything under docs/. If one of them must change, write docs\\CHANGE_REQUESTS\\{t['id']}-request.md instead.
- Never certify. Never merge. Never run git reset --hard, git clean, or git push --force.
- No TODO or FIXME in committed code. No hard-coded colors or dp outside :theme. Never log user text (typed text, clipboard, prompts). Network calls only through NetworkGate.
- Do not start any other task. Stop after this one.
- Every claim in your notes needs a command and its output. Otherwise write UNVERIFIED.
"""


def reviewer_prompt(cfg, t, report_rel: str) -> str:
    return f"""# AUTOPILOT CERTIFIER CHECK — task {t['id']}
You are an independent reviewer. You do NOT write code and you do NOT certify. You judge and write one verdict file.

Task: {t['id']} — {t['title']}
Acceptance that must be proven: {t['acceptance']}
Allowed paths (every changed file must be inside these): {', '.join(t['owns'])}
Verifier report made by the tool (trust this more than any agent): {report_rel}

STEPS
1. Open {report_rel} and note its SUMMARY line.
2. Run: git log --oneline -15
   Inspect each commit whose message contains {t['id']} with: git show --stat <hash>
3. Any changed file outside the allowed paths = FAIL.
4. Find the test(s) that prove the acceptance, run them, and paste the command and the last 15 lines of output. If you cannot find a test that proves it = FAIL.
5. FAIL if you see: a test deleted or @Ignore'd, TODO or FIXME added, hard-coded colors outside :theme, logging of user text.
6. Write the file reports\\{t['id']}-verdict.txt. Its FIRST line must be exactly PASS or FAIL. Below it: the commands you ran and the key output lines, and for FAIL the exact rule broken.
7. Print that first line, then stop.
"""


def build(cfg, tid: str) -> str:
    n = cfg["agent_name"]
    code, out = coord("claim", tid, "--agent", n)
    if code:
        log(f"claim refused for {tid}: {out.strip().splitlines()[-1]}")
        return "refused"
    log(f"CLAIMED {tid}: {task(tid)['title']}")
    rc = run_agent(cfg, "build", tid, builder_prompt(cfg, task(tid)))
    st = task(tid)["status"]
    if task(tid)["status"] == "review":
        # the builder submitted: never overwrite that state
        return "review"
    if st == "claimed":
        coord("pause", tid, "--agent", n, "--note",
              f"autopilot: builder exited (code {rc}) without submit or pause. Resume from last commit and autopilot_logs.")
        st = "paused"
    if cfg["checkpoint_commit"] and git_dirty():
        sh([PY, str(TOOLS / "verify_project.py"), "--skip-gradle"], timeout=600)
        rep = ROOT / "VERIFY_REPORT.txt"
        fails = [f for f in verifier_fails(rep) if any(k in f for k in SECURITY_CHECKS)] if rep.exists() else ["no report"]
        if fails:
            coord("pause", tid, "--agent", n, "--note",
                  f"autopilot: uncommitted changes fail a SECURITY check ({fails[0][:120]}). Remove the secret or forbidden item, then continue.")
            log(f"checkpoint refused for {tid}: security FAIL -> paused")
            return "paused"
        sh(["git", "add", "-A"], timeout=60)
        sh(["git", "-c", "user.name=AUTOPILOT", "-c", "user.email=autopilot@local",
            "commit", "-m", f"autopilot checkpoint {tid}"], timeout=60)
        log(f"checkpoint commit for {tid} (security checks clean)")
    return task(tid)["status"]


def certify(cfg, tid: str) -> bool:
    REPORTS.mkdir(exist_ok=True)
    rep = REPORTS / f"{tid}-report.txt"
    verdict = REPORTS / f"{tid}-verdict.txt"
    log(f"VERIFY {tid} (verifier run by autopilot, not by an agent)")
    sh([PY, str(TOOLS / "verify_project.py"), *cfg["verify_args"]], timeout=3600)
    src = ROOT / "VERIFY_REPORT.txt"
    if not src.exists():
        log(f"no verifier report produced for {tid}; not certified")
        return False
    rep.write_text(src.read_text(encoding="utf-8"), encoding="utf-8")
    fails = verifier_fails(rep)
    if fails:
        coord("reject", tid, "--agent", "CERTIFIER", "--note", f"verifier FAIL: {fails[0][:150]}")
        log(f"REJECTED {tid}: verifier FAIL -> back to todo")
        return True  # not a fatal stop: the task is retried, up to max_attempts
    verdict.unlink(missing_ok=True)
    run_agent(cfg, "review", tid, reviewer_prompt(cfg, task(tid), f"reports\\{tid}-report.txt"))
    first = verdict.read_text(encoding="utf-8", errors="replace").splitlines()[:1] if verdict.exists() else []
    if first and first[0].strip() == "PASS":
        code, out = coord("certify", tid, "--agent", "CERTIFIER", "--verdict", "PASS",
                          "--report", f"reports/{tid}-report.txt",
                          "--note", "autopilot: verifier clean + reviewer PASS")
        log(f"CERTIFIED {tid}" if code == 0 else f"certify refused for {tid}: {out.strip()}")
        return code == 0
    log(f"{tid} not certified: reviewer verdict is {first[0] if first else 'missing'}. See reports\\{tid}-verdict.txt")
    return False


def main() -> int:
    ap = argparse.ArgumentParser(description="SANSKRIPT autopilot")
    ap.add_argument("--max-tasks", type=int)
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--no-certify", action="store_true")
    args = ap.parse_args()
    cfg = dict(DEFAULT_CFG)
    if CFG_FILE.exists():
        cfg.update(json.loads(CFG_FILE.read_text(encoding="utf-8")))
    else:
        CFG_FILE.write_text(json.dumps(DEFAULT_CFG, indent=2), encoding="utf-8")
        log(f"Wrote default config to tools\\autopilot.json. Check agent_cmd before a real run.")
    if args.max_tasks is not None:
        cfg["max_tasks"] = args.max_tasks
    if args.no_certify:
        cfg["auto_certify"] = False
    if not (ROOT / "tasks.json").exists():
        log("No tasks.json. Run: python tools\\coord.py init   then   seed")
        return 2
    if STOP_FILE.exists():
        log("STOP file present. Delete it to run again.")
        return 0
    if args.dry_run:
        _, out = coord("next", "--agent", cfg["agent_name"])
        print("DRY RUN - nothing will be claimed or run.\n" + out.strip())
        print(f"Would run up to {cfg['max_tasks']} build(s); auto_certify={cfg['auto_certify']}.")
        return 0
    attempts: dict[str, int] = {}
    builds = 0
    log(f"AUTOPILOT START max_tasks={cfg['max_tasks']} auto_certify={cfg['auto_certify']}")
    while True:
        if STOP_FILE.exists():
            log("STOP file found. Stopping cleanly.")
            return 0
        waiting = [t for t in board() if t["status"] == "review"]
        if waiting and cfg["auto_certify"]:
            if not certify(cfg, waiting[0]["id"]):
                if task(waiting[0]["id"])["status"] == "review":
                    log("Stopping: certification incomplete. Read reports\\ and decide.")
                    return 1
            continue
        if builds >= cfg["max_tasks"]:
            log(f"Reached max_tasks={cfg['max_tasks']}. Stopping. Raise it in tools\\autopilot.json or pass --max-tasks.")
            return 0
        _, out = coord("next", "--agent", cfg["agent_name"])
        m = re.search(r"^NEXT: (\S+) - ", out, re.M)
        if not m:
            log("Nothing claimable: " + out.strip().splitlines()[0])
            return 0
        tid = m.group(1)
        attempts[tid] = attempts.get(tid, 0) + 1
        if attempts[tid] > cfg["max_attempts_per_task"]:
            block(tid, f"no certifiable progress after {cfg['max_attempts_per_task']} attempts. Read autopilot_logs\\ and the task notes.")
            return 1
        builds += 1
        result = build(cfg, tid)
        if result == "refused":
            return 1
        log(f"{tid} now {task(tid)['status']}")
        if task(tid)["status"] == "review" and cfg["auto_certify"]:
            certify(cfg, tid)


if __name__ == "__main__":
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass
    sys.exit(main())
