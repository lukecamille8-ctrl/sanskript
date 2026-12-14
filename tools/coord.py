#!/usr/bin/env python3
"""
SANSKRIPT task coordinator  (save as  tools/coord.py  in the project root)

Lets several AI agents work at the same time without stepping on each other.
Source of truth: tasks.json (task board). Append-only history: ACTIVITY.log.

Rules enforced by this tool (not by trust):
  * A task can be claimed by one agent only (atomic lock file).
  * Two active claims may not own overlapping file paths.
  * A task cannot be claimed until all its dependencies are CERTIFIED.
  * Only the CERTIFIER role can mark a task CERTIFIED or REJECTED.
  * Certification needs a verifier report with zero [FAIL] lines.
  * Every action is written to ACTIVITY.log.

Commands (run from the project root):
  python tools\\coord.py init
  python tools\\coord.py seed  tools\\seed_stage2.json
  python tools\\coord.py status
  python tools\\coord.py next   --agent BUILDER-1
  python tools\\coord.py claim  S2-01 --agent BUILDER-1
  python tools\\coord.py log    S2-01 --agent BUILDER-1 "what I am doing now"
  python tools\\coord.py pause  S2-01 --agent BUILDER-1 --note "stopped at X; next Y"
  python tools\\coord.py submit S2-01 --agent BUILDER-1 --branch task/S2-01
  python tools\\coord.py certify S2-01 --agent CERTIFIER --verdict PASS --report VERIFY_REPORT.txt --note "..."
  python tools\\coord.py reject S2-01 --agent CERTIFIER --note "why"
  python tools\\coord.py release S2-01 --agent HUMAN --force     (human only: free a stuck claim)
  python tools\\coord.py show   S2-01
"""
from __future__ import annotations
import argparse, datetime, json, os, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BOARD = ROOT / "tasks.json"
LOG = ROOT / "ACTIVITY.log"
LOCKS = ROOT / "tools" / ".locks"
STALE_HOURS = 6
CERTIFIER = "CERTIFIER"
HUMAN = "HUMAN"
ACTIVE = {"claimed", "paused"}     # tasks that carry a claim/state
BLOCKING = {"claimed"}               # only an active claim blocks others (paused is free to resume)


def now() -> str:
    return datetime.datetime.now().isoformat(timespec="seconds")


def die(msg: str, code: int = 1):
    print("REFUSED: " + msg)
    sys.exit(code)


def load() -> dict:
    if not BOARD.exists():
        die("tasks.json not found. Run: python tools\\coord.py init")
    return json.loads(BOARD.read_text(encoding="utf-8"))


def save(board: dict) -> None:
    tmp = BOARD.with_suffix(".tmp")
    tmp.write_text(json.dumps(board, indent=1, ensure_ascii=False), encoding="utf-8")
    os.replace(tmp, BOARD)


def log(agent: str, task: str, action: str, msg: str = "") -> None:
    with open(LOG, "a", encoding="utf-8") as f:
        f.write(f"{now()} | {agent:<12} | {task:<8} | {action:<9} | {msg}\n")


def task(board: dict, tid: str) -> dict:
    for t in board["tasks"]:
        if t["id"] == tid:
            return t
    die(f"no task {tid}. Use 'status' to see IDs.")


def overlaps(a: list[str], b: list[str]) -> bool:
    na = [p.replace("\\", "/").rstrip("/") for p in a]
    nb = [p.replace("\\", "/").rstrip("/") for p in b]
    return any(x == y or x.startswith(y + "/") or y.startswith(x + "/") for x in na for y in nb)


def is_stale(t: dict) -> bool:
    if t["status"] not in ACTIVE or not t.get("claimed_at"):
        return False
    age = datetime.datetime.now() - datetime.datetime.fromisoformat(t["heartbeat_at"] or t["claimed_at"])
    return age.total_seconds() > STALE_HOURS * 3600


def cmd_init(_):
    if BOARD.exists():
        die("tasks.json already exists. Refusing to overwrite.")
    LOCKS.mkdir(parents=True, exist_ok=True)
    save({"version": 1, "created": now(), "tasks": []})
    log("HUMAN", "-", "init", "task board created")
    print("OK: tasks.json created.")


def cmd_seed(a):
    board = load()
    seed = json.loads(Path(a.file).read_text(encoding="utf-8"))
    ids = {t["id"] for t in board["tasks"]}
    added = 0
    for s in seed["tasks"]:
        if s["id"] in ids:
            print(f"skip {s['id']} (exists)")
            continue
        board["tasks"].append({
            "id": s["id"], "title": s["title"], "stage": s.get("stage", ""),
            "registry_ids": s.get("registry_ids", []), "depends_on": s.get("depends_on", []),
            "owns": s.get("owns", []), "acceptance": s.get("acceptance", ""),
            "status": "todo", "owner": None, "branch": None, "claimed_at": None,
            "heartbeat_at": None, "notes": [], "history": []})
        added += 1
    save(board)
    log(HUMAN, "-", "seed", f"{added} task(s) from {a.file}")
    print(f"OK: {added} task(s) added.")


def cmd_status(_):
    board = load()
    print(f"{'ID':<8} {'STATUS':<10} {'OWNER':<12} {'STAGE':<6} TITLE")
    for t in board["tasks"]:
        st = t["status"] + (" (STALE)" if is_stale(t) else "")
        print(f"{t['id']:<8} {st:<10} {(t['owner'] or '-'):<12} {str(t['stage']):<6} {t['title']}")
    done = sum(1 for t in board["tasks"] if t["status"] == "certified")
    print(f"\n{done}/{len(board['tasks'])} certified.")
    if LOG.exists():
        print("\nLast 5 activity lines:")
        for line in LOG.read_text(encoding="utf-8").splitlines()[-5:]:
            print("  " + line)


def cmd_next(a):
    board = load()
    certified = {t["id"] for t in board["tasks"] if t["status"] == "certified"}
    active = [t for t in board["tasks"] if t["status"] in BLOCKING and not is_stale(t)]
    for t in board["tasks"]:
        if t["status"] not in ("todo", "paused") or is_stale(t):
            continue
        if not set(t["depends_on"]) <= certified:
            continue
        if any(overlaps(t["owns"], o["owns"]) for o in active if o["id"] != t["id"]):
            continue
        print(f"NEXT: {t['id']} - {t['title']}")
        print(f"  owns:       {', '.join(t['owns'])}")
        print(f"  acceptance: {t['acceptance']}")
        print(f"  if paused, read its notes first: python tools\\coord.py show {t['id']}")
        return
    print("NEXT: nothing claimable right now (dependencies unmet, file conflicts, or all done).")


def cmd_claim(a):
    board = load()
    t = task(board, a.task)
    if t["status"] == "certified":
        die(f"{a.task} is already CERTIFIED. Do not redo certified work.")
    if t["status"] in BLOCKING and not is_stale(t) and t["owner"] != a.agent:
        die(f"{a.task} is claimed by {t['owner']}. Ask them, or wait for it to go stale ({STALE_HOURS}h).")
    if t["status"] in ("review",):
        die(f"{a.task} is awaiting certification, not building.")
    certified = {x["id"] for x in board["tasks"] if x["status"] == "certified"}
    missing = [d for d in t["depends_on"] if d not in certified]
    if missing:
        die(f"{a.task} depends on uncertified tasks: {missing}")
    for o in board["tasks"]:
        if o["id"] != t["id"] and o["status"] in BLOCKING and not is_stale(o) and overlaps(t["owns"], o["owns"]):
            die(f"file conflict: {o['id']} ({o['owner']}) already owns overlapping paths {o['owns']}")
    LOCKS.mkdir(parents=True, exist_ok=True)
    lock = LOCKS / f"{a.task}.lock"
    if lock.exists() and t["status"] in BLOCKING and not is_stale(t) and t["owner"] != a.agent:
        die(f"lock file exists for {a.task}")
    lock.write_text(f"{a.agent} {now()}", encoding="utf-8")
    t.update(status="claimed", owner=a.agent, branch=f"task/{a.task}",
             claimed_at=now(), heartbeat_at=now())
    t["history"].append(f"{now()} {a.agent} claimed")
    save(board)
    log(a.agent, a.task, "claim", t["title"])
    print(f"OK: {a.task} claimed by {a.agent}.")
    print(f"  Create your own worktree (do NOT edit the main folder):")
    print(f"    git worktree add ..\\sanskript-wt-{a.task} -b task/{a.task}")
    print(f"  Work ONLY inside paths: {', '.join(t['owns'])}")


def _owned_check(t, agent):
    if t["owner"] != agent:
        die(f"{t['id']} is owned by {t['owner']}, not {agent}.")


def cmd_log(a):
    board = load()
    t = task(board, a.task)
    _owned_check(t, a.agent)
    t["heartbeat_at"] = now()
    t["notes"].append(f"{now()} {a.agent}: {a.message}")
    save(board)
    log(a.agent, a.task, "progress", a.message)
    print("OK: logged.")


def cmd_pause(a):
    board = load()
    t = task(board, a.task)
    _owned_check(t, a.agent)
    t["history"].append(f"{now()} {a.agent} paused")
    t.update(status="paused", owner=None, heartbeat_at=now(), claimed_at=None)
    t["notes"].append(f"{now()} {a.agent} PAUSED: {a.note}")
    save(board)
    (LOCKS / f"{a.task}.lock").unlink(missing_ok=True)
    log(a.agent, a.task, "pause", a.note)
    print("OK: paused. Another agent may resume it with 'claim' after reading 'show'.")


def cmd_submit(a):
    board = load()
    t = task(board, a.task)
    _owned_check(t, a.agent)
    if not a.branch:
        die("--branch is required (the git branch containing your finished work).")
    import subprocess
    dirty = subprocess.run(["git", "status", "--porcelain"], capture_output=True, text=True).stdout.strip()
    if dirty:
        die("you have UNCOMMITTED changes. Commit everything first (git add -A; git commit), then submit. Uncommitted work cannot be certified.")
    if subprocess.run(["git", "rev-parse", "--verify", a.branch], capture_output=True).returncode != 0:
        die(f"branch '{a.branch}' does not exist. Check with: git branch")
    t.update(status="review", branch=a.branch, heartbeat_at=now())
    t["notes"].append(f"{now()} {a.agent} SUBMITTED on {a.branch}: {a.note or ''}")
    save(board)
    (LOCKS / f"{a.task}.lock").unlink(missing_ok=True)
    log(a.agent, a.task, "submit", f"branch {a.branch}")
    print("OK: submitted for certification. A CERTIFIER must now review it.")


def cmd_certify(a):
    if a.agent != CERTIFIER and a.agent != HUMAN:
        die("only the CERTIFIER (or HUMAN) may certify. Builders cannot.")
    board = load()
    t = task(board, a.task)
    if t["status"] != "review":
        die(f"{a.task} is '{t['status']}', not 'review'. Only submitted work can be certified.")
    if a.verdict != "PASS":
        die("use 'reject' for a failing verdict.")
    if not a.report or not Path(a.report).exists():
        die("--report must point to a verifier report file (VERIFY_REPORT.txt).")
    rep = Path(a.report).read_text(encoding="utf-8", errors="replace")
    fails = [l for l in rep.splitlines() if l.startswith("[FAIL]")]
    if fails:
        die(f"report has {len(fails)} [FAIL] line(s). First: {fails[0][:120]}")
    if "SUMMARY:" not in rep:
        die("report has no SUMMARY line - it is not a verifier report.")
    t.update(status="certified", heartbeat_at=now())
    t["notes"].append(f"{now()} CERTIFIED by {a.agent}: {a.note or ''}")
    save(board)
    log(a.agent, a.task, "certified", a.note or "")
    print(f"OK: {a.task} CERTIFIED. Next step for the certifier: merge branch {t['branch']} into main, then update docs/02 registry status.")


def cmd_reject(a):
    if a.agent != CERTIFIER and a.agent != HUMAN:
        die("only the CERTIFIER (or HUMAN) may reject.")
    board = load()
    t = task(board, a.task)
    if t["status"] != "review":
        die(f"{a.task} is '{t['status']}', not 'review'.")
    t.update(status="todo", owner=None, claimed_at=None, heartbeat_at=None)
    t["notes"].append(f"{now()} REJECTED by {a.agent}: {a.note}")
    save(board)
    log(a.agent, a.task, "rejected", a.note)
    print(f"OK: {a.task} returned to TODO with the rejection reason. Builder must fix and resubmit.")


def cmd_release(a):
    if a.agent != HUMAN or not a.force:
        die("release is for the HUMAN only, with --force, to free a stuck claim.")
    board = load()
    t = task(board, a.task)
    prev = t["owner"]
    t.update(status="todo", owner=None, claimed_at=None, heartbeat_at=None)
    t["notes"].append(f"{now()} released by HUMAN (was {prev})")
    save(board)
    (LOCKS / f"{a.task}.lock").unlink(missing_ok=True)
    log(HUMAN, a.task, "released", f"was {prev}")
    print("OK: released.")


def cmd_show(a):
    board = load()
    t = task(board, a.task)
    print(json.dumps(t, indent=1, ensure_ascii=False))


def main():
    ap = argparse.ArgumentParser(prog="coord.py")
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("init").set_defaults(f=cmd_init)
    s = sub.add_parser("seed"); s.add_argument("file"); s.set_defaults(f=cmd_seed)
    sub.add_parser("status").set_defaults(f=cmd_status)
    n = sub.add_parser("next"); n.add_argument("--agent", required=True); n.set_defaults(f=cmd_next)
    c = sub.add_parser("claim"); c.add_argument("task"); c.add_argument("--agent", required=True); c.set_defaults(f=cmd_claim)
    l = sub.add_parser("log"); l.add_argument("task"); l.add_argument("message"); l.add_argument("--agent", required=True); l.set_defaults(f=cmd_log)
    p = sub.add_parser("pause"); p.add_argument("task"); p.add_argument("--agent", required=True); p.add_argument("--note", required=True); p.set_defaults(f=cmd_pause)
    su = sub.add_parser("submit"); su.add_argument("task"); su.add_argument("--agent", required=True); su.add_argument("--branch"); su.add_argument("--note", default=""); su.set_defaults(f=cmd_submit)
    ce = sub.add_parser("certify"); ce.add_argument("task"); ce.add_argument("--agent", required=True); ce.add_argument("--verdict", required=True); ce.add_argument("--report"); ce.add_argument("--note", default=""); ce.set_defaults(f=cmd_certify)
    r = sub.add_parser("reject"); r.add_argument("task"); r.add_argument("--agent", required=True); r.add_argument("--note", required=True); r.set_defaults(f=cmd_reject)
    rl = sub.add_parser("release"); rl.add_argument("task"); rl.add_argument("--agent", required=True); rl.add_argument("--force", action="store_true"); rl.set_defaults(f=cmd_release)
    sh = sub.add_parser("show"); sh.add_argument("task"); sh.set_defaults(f=cmd_show)
    a = ap.parse_args()
    a.f(a)


if __name__ == "__main__":
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass
    try:
        main()
    except BrokenPipeError:  # output piped into head/less and closed early: not an error
        sys.exit(0)
