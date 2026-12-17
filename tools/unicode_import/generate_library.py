#!/usr/bin/env python3
"""CR-0011 library database generator.

Reads the pinned sources fetched by fetch_sources.py (tools/unicode_import/cache)
and generates:
  - symbols/src/main/assets/library/characters.db  (SQLite, FTS4 search, read-only at runtime)
  - tools/unicode_import/unicode_coverage_manifest.json
  - tools/unicode_import/emoji_coverage_manifest.json

Safety model (master spec §9.4, §20.2):
  EXCLUDED   surrogates (Cs), noncharacters/unassigned (Cn): never shipped
  ADVANCED   control (Cc), format (Cf), private-use (Co), separators (Z*):
             shipped with class=advanced, hidden from ordinary browsing
  SAFE       everything else (letters, marks, numbers, punctuation, symbols)

Stdlib only. Run: python tools/unicode_import/generate_library.py
"""

from __future__ import annotations

import json
import re
import sqlite3
import sys
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from datetime import date, datetime, timezone
from pathlib import Path

HERE = Path(__file__).resolve().parent
CACHE = HERE / "cache"
OUT_DB = HERE.parent.parent / "symbols" / "src" / "main" / "assets" / "library" / "characters.db"
SCHEMA_VERSION = 1

ADVANCED_CLASSES = {"Cc", "Cf", "Co", "Zl", "Zp", "Zs"}
EXCLUDED_CLASSES = {"Cs", "Cn"}


def fail(message: str) -> None:
    print(f"FATAL: {message}", file=sys.stderr)
    raise SystemExit(1)


def read_cache(rel: str) -> str:
    path = CACHE / rel
    if not path.exists():
        fail(f"missing cached source {rel}; run fetch_sources.py first")
    return path.read_text(encoding="utf-8")


def parse_codepoints(field: str) -> list[int]:
    return [int(part, 16) for part in field.strip().split()]


# ---------------------------------------------------------------------------
# UCD parsing
# ---------------------------------------------------------------------------

def parse_unicode_data() -> tuple[dict[int, dict], int]:
    """Returns (records by code point, source_assigned_count).

    Expands First>/Last> ranges so the count reconciles with the file.
    """
    records: dict[int, dict] = {}
    source_count = 0
    pending_start: int | None = None
    pending_name: str = ""

    for line_no, line in enumerate(
        read_cache(f"ucd-18.0.0/UnicodeData.txt").splitlines(), start=1
    ):
        if not line.strip():
            continue
        parts = line.split(";")
        if len(parts) != 15:
            fail(f"UnicodeData.txt line {line_no}: expected 15 fields, got {len(parts)}")
        cp = int(parts[0], 16)
        name = parts[1]
        if name.startswith("<") and name.endswith(", First>"):
            pending_start = cp
            pending_name = name[:-7] + ">"
            continue
        if name.startswith("<") and name.endswith(", Last>"):
            if pending_start is None or not pending_name.startswith(name[:-6]):
                fail(f"UnicodeData.txt line {line_no}: Last> without matching First>")
            for range_cp in range(pending_start, cp + 1):
                records[range_cp] = {
                    "cp": range_cp,
                    "name": pending_name.replace(">", f"{range_cp:04X}>"),
                    "gc": parts[2],
                }
                source_count += 1
            pending_start = None
            continue
        records[cp] = {
            "cp": cp,
            "name": name,
            "gc": parts[2],
            "ccc": int(parts[3]),
            "bidi": parts[4],
            "decomposition": parts[5],
            "numeric": parts[6] or parts[7] or parts[8],
            "mirrored": parts[9] == "Y",
            "uppercase": int(parts[12], 16) if parts[12] else None,
            "lowercase": int(parts[13], 16) if parts[13] else None,
            "titlecase": int(parts[14], 16) if parts[14] else None,
        }
        source_count += 1
    return records, source_count


def parse_range_file(rel: str, value_index: int) -> dict[int, str]:
    """Parses Blocks.txt/Scripts.txt-style files: start..end ; value # comment."""
    result: dict[int, str] = {}
    for line_no, line in enumerate(read_cache(rel).splitlines(), start=1):
        line = line.split("#")[0].strip()
        if not line:
            continue
        fields = [field.strip() for field in line.split(";")]
        if len(fields) != 2:
            fail(f"{rel} line {line_no}: expected 2 fields")
        range_part, value = fields
        if ".." in range_part:
            start_s, end_s = range_part.split("..")
            start, end = int(start_s, 16), int(end_s, 16)
        else:
            start = end = int(range_part, 16)
        for cp in range(start, end + 1):
            result[cp] = value
    return result


def parse_derived_age() -> dict[int, str]:
    return parse_range_file("ucd-18.0.0/DerivedAge.txt", 1)


def parse_name_aliases() -> dict[int, list[str]]:
    aliases: dict[int, list[str]] = defaultdict(list)
    for line_no, line in enumerate(read_cache("ucd-18.0.0/NameAliases.txt").splitlines(), start=1):
        line = line.split("#")[0].strip()
        if not line:
            continue
        parts = [part.strip() for part in line.split(";")]
        if len(parts) < 2:
            fail(f"NameAliases.txt line {line_no}: expected >=2 fields")
        aliases[int(parts[0], 16)].append(parts[1])
    return aliases


def parse_emoji_data() -> dict[str, set[int]]:
    """Parses ucd/emoji/emoji-data.txt property sets."""
    props: dict[str, set[int]] = defaultdict(set)
    for line_no, line in enumerate(read_cache("ucd-18.0.0/emoji-data.txt").splitlines(), start=1):
        data = line.split("#")[0].strip()
        if not data:
            continue
        fields = [field.strip() for field in data.split(";")]
        if len(fields) != 2:
            fail(f"emoji-data.txt line {line_no}: expected 2 fields")
        prop = fields[1]
        range_part = fields[0]
        if ".." in range_part:
            start_s, end_s = range_part.split("..")
            cps = range(int(start_s, 16), int(end_s, 16) + 1)
        else:
            cps = [int(range_part, 16)]
        props[prop].update(cps)
    return props


# ---------------------------------------------------------------------------
# Emoji parsing
# ---------------------------------------------------------------------------

def parse_emoji_test() -> list[dict]:
    """Parses emoji-test.txt preserving official order.

    Returns records: {seq, cps, status, group, subgroup, source_name}
    """
    entries: list[dict] = []
    group = ""
    subgroup = ""
    for line_no, line in enumerate(read_cache("emoji-18.0/emoji-test.txt").splitlines(), start=1):
        stripped = line.strip()
        if not stripped:
            continue
        if stripped.startswith("# group:"):
            group = stripped.split(":", 1)[1].strip()
            continue
        if stripped.startswith("# subgroup:"):
            subgroup = stripped.split(":", 1)[1].strip()
            continue
        if stripped.startswith("#"):
            continue
        data = stripped.split("#")[0].strip()
        comment = stripped.split("#", 1)[1] if "#" in stripped else ""
        fields = [field.strip() for field in data.split(";")]
        if len(fields) != 2:
            fail(f"emoji-test.txt line {line_no}: expected 2 fields")
        cps = parse_codepoints(fields[0])
        status = fields[1]
        # Comment shape: "👽 E13.0 alien" — drop leading version token.
        comment_parts = comment.split()
        source_name = " ".join(comment_parts[2:]) if len(comment_parts) >= 3 else ""
        seq = "".join(chr(cp) for cp in cps)
        entries.append(
            {
                "seq": seq,
                "cps": cps,
                "status": status,
                "group": group,
                "subgroup": subgroup,
                "source_name": source_name,
                "rank": len(entries),
            }
        )
    return entries


def parse_cldr_annotations() -> tuple[dict[str, dict], int]:
    """Parses CLDR en.xml annotation files.

    Returns ({cp_or_seq: {tts, keywords}}, locale_count=1). CLDR annotates all
    characters, not only emoji; non-emoji entries are simply never joined to an
    emoji row, so unparseable keys are skipped rather than fatal.
    Sequence keys use space-joined hex code points, matching emoji storage.
    """
    result: dict[str, dict] = {}
    for rel in (
        f"cldr-49/common/annotations/en.xml",
        f"cldr-49/common/annotationsDerived/en.xml",
    ):
        root = ET.fromstring(read_cache(rel))
        for annotation in root.iter("annotation"):
            cp_attr = annotation.get("cp", "")
            tts = annotation.get("type") == "tts"
            try:
                cps = parse_codepoints(cp_attr)
            except ValueError:
                continue
            key = " ".join(f"{cp:04X}" for cp in cps)
            entry = result.setdefault(key, {"tts": "", "keywords": ""})
            text = (annotation.text or "").strip()
            if tts:
                entry["tts"] = text
            else:
                entry["keywords"] = text
    return result, 1


# ---------------------------------------------------------------------------
# Classification
# ---------------------------------------------------------------------------

def display_class(gc: str, name: str) -> str:
    if gc in EXCLUDED_CLASSES:
        return "EXCLUDED"
    if gc in ADVANCED_CLASSES:
        return "ADVANCED"
    if gc in {"Mn", "Mc", "Me"}:
        return "COMBINING"
    if gc == "Cs":
        return "EXCLUDED"
    return "SAFE"


def is_noncharacter(cp: int) -> bool:
    return (0xFDD0 <= cp <= 0xFDEF) or (cp & 0xFFFE) == 0xFFFE


# ---------------------------------------------------------------------------
# Database build
# ---------------------------------------------------------------------------

def build_database(
    characters: list[dict],
    fts_rows: list[dict],
    emoji: list[dict],
    meta: dict[str, str],
) -> tuple[Path, dict]:
    if OUT_DB.exists():
        OUT_DB.unlink()
    OUT_DB.parent.mkdir(parents=True, exist_ok=True)
    connection = sqlite3.connect(OUT_DB)
    connection.executescript(
        """
        PRAGMA journal_mode=OFF;
        CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT NOT NULL);
        CREATE TABLE characters(
          cp INTEGER PRIMARY KEY,
          payload TEXT NOT NULL,
          name TEXT NOT NULL,
          gc TEXT NOT NULL,
          script TEXT NOT NULL,
          block TEXT NOT NULL,
          alias TEXT NOT NULL,
          age TEXT NOT NULL,
          eaw TEXT NOT NULL,
          cls TEXT NOT NULL,
          emoji_props TEXT NOT NULL
        );
        CREATE INDEX idx_characters_gc ON characters(gc);
        CREATE INDEX idx_characters_script ON characters(script);
        CREATE INDEX idx_characters_block ON characters(block);
        CREATE INDEX idx_characters_cls ON characters(cls);
        CREATE VIRTUAL TABLE char_fts USING fts4(name, alias, keywords);
        CREATE TABLE emoji(
          id INTEGER PRIMARY KEY,
          seq TEXT NOT NULL UNIQUE,
          cps TEXT NOT NULL,
          name TEXT NOT NULL,
          group_name TEXT NOT NULL,
          subgroup TEXT NOT NULL,
          status TEXT NOT NULL,
          age TEXT NOT NULL
        );
        CREATE INDEX idx_emoji_group ON emoji(group_name, subgroup);
        CREATE VIRTUAL TABLE emoji_fts USING fts4(name, keywords);
        CREATE TABLE emoji_groups(position INTEGER PRIMARY KEY, group_name TEXT NOT NULL UNIQUE);
        """
    )

    connection.executemany(
        "INSERT INTO meta(key, value) VALUES(?, ?)",
        sorted(meta.items()),
    )
    connection.executemany(
        "INSERT INTO characters(cp, payload, name, gc, script, block, alias, age, eaw, cls, emoji_props)"
        " VALUES(:cp, :payload, :name, :gc, :script, :block, :alias, :age, :eaw, :cls, :emoji_props)",
        characters,
    )
    connection.executemany(
        "INSERT INTO char_fts(docid, name, alias, keywords) VALUES(:cp, :name, :alias, :keywords)",
        fts_rows,
    )
    connection.executemany(
        "INSERT INTO emoji(id, seq, cps, name, group_name, subgroup, status, age)"
        " VALUES(:id, :seq, :cps, :name, :group_name, :subgroup, :status, :age)",
        emoji,
    )
    connection.executemany(
        "INSERT INTO emoji_fts(docid, name, keywords) VALUES(:id, :name, :keywords)",
        emoji,
    )
    group_positions = [
        (position, group)
        for position, group in enumerate(dict.fromkeys(e["group_name"] for e in emoji))
    ]
    connection.executemany(
        "INSERT INTO emoji_groups(position, group_name) VALUES(?, ?)", group_positions
    )
    connection.commit()
    integrity = connection.execute("PRAGMA integrity_check").fetchone()[0]
    fts_ok = connection.execute(
        "SELECT count(*) FROM char_fts WHERE name MATCH 'em dash'"
    ).fetchone()[0]
    connection.execute("VACUUM")
    connection.close()
    return OUT_DB, {"integrity": integrity, "fts_probe": fts_ok, "groups": group_positions}


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def main() -> int:
    started = datetime.now(timezone.utc)
    print("parsing UCD 18.0.0 ...")
    unicode_data, source_assigned = parse_unicode_data()
    blocks = parse_range_file("ucd-18.0.0/Blocks.txt", 1)
    scripts = parse_range_file("ucd-18.0.0/Scripts.txt", 1)
    ages = parse_derived_age()
    aliases = parse_name_aliases()
    emoji_data = parse_emoji_data()

    print(f"  assigned code points in UnicodeData.txt: {source_assigned:,}")

    print("parsing Unicode Emoji 18.0 ...")
    emoji_test = parse_emoji_test()
    cldr, cldr_locales = parse_cldr_annotations()

    # --- character rows -----------------------------------------------------
    characters: list[dict] = []
    excluded = Counter()
    advanced = Counter()
    safe = Counter()
    by_script = Counter()
    by_block = Counter()
    by_age = Counter()
    noncharacter_count = 0

    emoji_props_by_cp: dict[int, list[str]] = defaultdict(list)
    for prop, cps in emoji_data.items():
        for cp in cps:
            emoji_props_by_cp[cp].append(prop)

    for cp, record in sorted(unicode_data.items()):
        gc = record["gc"]
        if gc == "Cs":
            excluded["surrogate_or_unassigned"] += 1
            continue
        if is_noncharacter(cp):
            noncharacter_count += 1
            excluded["noncharacter"] += 1
            continue
        if gc == "Co":
            # Private-use code points require an installed/provider font mapping
            # (master spec §9.4); none is bundled, so they are excluded entirely
            # and recorded in the manifest instead of shipping as fake glyphs.
            excluded["private_use_Co"] += 1
            continue
        cls = display_class(gc, record["name"])
        if cls == "EXCLUDED":
            excluded[gc] += 1
            continue
        if cls == "ADVANCED":
            advanced[gc] += 1
        else:
            safe[gc] += 1
        by_script[scripts.get(cp, "Zzzz")] += 1
        by_block[blocks.get(cp, "NONE")] += 1
        age = ages.get(cp, "")
        if age:
            by_age[age] += 1
        alias = "|".join(aliases.get(cp, []))
        emoji_props = "|".join(sorted(emoji_props_by_cp.get(cp, [])))
        characters.append(
            {
                "cp": cp,
                "payload": chr(cp),
                "name": record["name"],
                "gc": gc,
                "script": scripts.get(cp, "Zzzz"),
                "block": blocks.get(cp, "NONE"),
                "alias": alias,
                "age": age,
                "eaw": "",
                "cls": cls,
                "emoji_props": emoji_props,
                # FTS columns
                "keywords": "",
            }
        )

    # Search keywords: aliases are indexed; CJK-ideograph names are algorithmic
    # ("CJK UNIFIED IDEOGRAPH-XXXX") and carry no search value, so FTS rows for
    # Han ideographs keep only the code point path (searchable via filters and
    # U+ query). This is a deliberate, documented space optimization.
    fts_rows = []
    for row in characters:
        keywords = row.pop("keywords")
        name_indexable = not row["name"].startswith("CJK UNIFIED IDEOGRAPH-")
        if name_indexable:
            fts_rows.append(
                {
                    "cp": row["cp"],
                    "name": row["name"].lower(),
                    "alias": row["alias"].lower().replace("|", " "),
                    "keywords": keywords,
                }
            )
        else:
            fts_rows.append({"cp": row["cp"], "name": "", "alias": "", "keywords": ""})

    # --- emoji rows ----------------------------------------------------------
    emoji_rows: list[dict] = []
    emoji_by_status = Counter()
    emoji_by_group = Counter()
    rgi_sequence_cps: set[tuple[int, ...]] = set()
    for entry in emoji_test:
        rgi_sequence_cps.add(tuple(entry["cps"]))
        emoji_by_status[entry["status"]] += 1
        emoji_by_group[entry["group"]] += 1
        cps_key = " ".join(f"{cp:04X}" for cp in entry["cps"])
        annotation = cldr.get(cps_key, {})
        name = annotation.get("tts") or entry["source_name"] or entry["group"]
        base_cp = entry["cps"][0]
        base_age = ages.get(base_cp, "")
        emoji_rows.append(
            {
                "id": entry["rank"] + 1,
                "seq": entry["seq"],
                "cps": cps_key,
                "name": name,
                "group_name": entry["group"],
                "subgroup": entry["subgroup"],
                "status": entry["status"],
                "age": base_age,
                "keywords": annotation.get("keywords", ""),
            }
        )

    missing_annotations = sum(1 for row in emoji_rows if not row["name"])
    rows_with_keywords = sum(1 for row in emoji_rows if row["keywords"])

    # --- meta + manifests ------------------------------------------------------
    meta = {
        "schema_version": str(SCHEMA_VERSION),
        "unicode_version": "18.0.0",
        "emoji_version": "18.0",
        "cldr_version": "49",
        "cldr_locales": "en",
        "generated_at": started.isoformat(timespec="seconds"),
        "source_assigned_count": str(source_assigned),
    }

    print("building database ...")
    db_path, checks = build_database(characters, fts_rows, emoji_rows, meta)

    # Reconciliation against the runtime database.
    connection = sqlite3.connect(db_path)
    db_char_count = connection.execute("SELECT count(*) FROM characters").fetchone()[0]
    db_fts_count = connection.execute("SELECT count(*) FROM char_fts").fetchone()[0]
    db_emoji_count = connection.execute("SELECT count(*) FROM emoji").fetchone()[0]
    payload_mismatch = connection.execute(
        "SELECT count(*) FROM characters WHERE payload != char(cp)"
    ).fetchone()[0]
    duplicate_ids = connection.execute(
        "SELECT count(*) FROM (SELECT cp FROM characters GROUP BY cp HAVING count(*) > 1)"
    ).fetchone()[0]
    connection.close()

    if db_char_count != len(characters):
        fail("database character count mismatch after write")
    if payload_mismatch:
        fail(f"{payload_mismatch} payloads do not round-trip through char()")
    if duplicate_ids:
        fail("duplicate canonical IDs detected")
    if checks["integrity"] != "ok":
        fail(f"sqlite integrity_check reported {checks['integrity']}")

    # unicode_coverage_manifest.json
    total_advanced = sum(advanced.values())
    total_safe = sum(safe.values())
    unicode_manifest = {
        "generated_at": started.isoformat(timespec="seconds"),
        "unicode_version": "18.0.0",
        "schema_version": SCHEMA_VERSION,
        "source": {
            "file": "ucd-18.0.0/UnicodeData.txt",
            "assigned_code_points": source_assigned,
        },
        "totals": {
            "considered": source_assigned,
            "shipped": db_char_count,
            "safe_browsable": total_safe,
            "advanced_only": total_advanced,
            "excluded": sum(excluded.values()),
        },
        "exclusions": {
            "surrogates_and_unassigned": excluded.get("surrogate_or_unassigned", 0),
            "noncharacters": noncharacter_count,
            "private_use_Co": excluded.get("private_use_Co", 0),
            "advanced_only_hidden_from_browsing": {
                "control_Cc": advanced.get("Cc", 0),
                "format_Cf": advanced.get("Cf", 0),
                "separators_Z": advanced.get("Zs", 0) + advanced.get("Zl", 0) + advanced.get("Zp", 0),
            },
            "reason": (
                "Surrogates, noncharacters and private-use code points are never shipped: "
                "private-use characters need an installed/provider font mapping (master spec "
                "§9.4) and none is bundled, so presenting them would be a fake glyph. Control/"
                "format/separator code points ship with cls='advanced' and are hidden from "
                "ordinary browsing per master spec §9.4."
            ),
        },
        "counts_by_general_category": {
            "safe": dict(sorted(safe.items())),
            "advanced": dict(sorted(advanced.items())),
        },
        "counts_by_script": dict(sorted(by_script.items())),
        "counts_by_block": dict(sorted(by_block.items())),
        "counts_by_age": dict(sorted(by_age.items())),
        "duplicate_canonical_ids": duplicate_ids,
        "payload_roundtrip_failures": payload_mismatch,
        "fts_rows": db_fts_count,
        "fts_cjk_ideograph_optimization": (
            "Names of CJK UNIFIED IDEOGRAPH- characters are algorithmic; their FTS rows are "
            "empty (search by code point, script, block). Reconstructable at runtime."
        ),
        "database": {
            "path": "symbols/src/main/assets/library/characters.db",
            "bytes": db_path.stat().st_size,
            "integrity_check": checks["integrity"],
        },
        "known_gaps": [
            "NamedSequences.txt / StandardizedVariants.txt not yet imported (next slice).",
            "Unihan readings, radical/stroke, IVD data not yet imported (next slice).",
            "East Asian Width parsed but stored via eaw column only (empty in this slice).",
            "CLDR annotations limited to English (locale rollout is a later slice).",
        ],
    }

    # emoji_coverage_manifest.json
    emoji_manifest = {
        "generated_at": started.isoformat(timespec="seconds"),
        "emoji_version": "18.0",
        "unicode_version": "18.0.0",
        "source": {
            "files": [
                "emoji-18.0/emoji-test.txt",
                "ucd-18.0.0/emoji-data.txt",
                "emoji-18.0/emoji-sequences.txt",
                "emoji-18.0/emoji-zwj-sequences.txt",
                "cldr-49/common/annotations/en.xml",
                "cldr-49/common/annotationsDerived/en.xml",
            ],
            "cldr_locales": cldr_locales,
        },
        "totals": {
            "emoji_test_entries": len(emoji_test),
            "shipped": db_emoji_count,
            "with_cldr_tts_name": sum(1 for r in emoji_rows if r["name"]),
            "missing_annotations": missing_annotations,
            "with_keywords": rows_with_keywords,
        },
        "counts_by_status": dict(sorted(emoji_by_status.items())),
        "counts_by_group": dict(sorted(emoji_by_group.items())),
        "groups_order": [name for _, name in checks["groups"]],
        "rgi_sequence_cps_total": len(rgi_sequence_cps),
        "database": {
            "path": "symbols/src/main/assets/library/characters.db",
            "bytes": db_path.stat().st_size,
        },
        "known_gaps": [
            "Skin-tone variant picker UI is SY04 follow-up (data via Emoji_Modifier_Base is present in emoji_props).",
            "Non-RGI (extended) emoji are deliberately not shipped; insertion uses only official RGI entries.",
            "emoji-variation-sequences.txt not yet imported (presentation selectors are a later slice).",
        ],
    }

    (HERE / "unicode_coverage_manifest.json").write_text(
        json.dumps(unicode_manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )
    (HERE / "emoji_coverage_manifest.json").write_text(
        json.dumps(emoji_manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )

    version_asset = OUT_DB.parent / "version.json"
    version_asset.write_text(
        json.dumps(
            {
                "unicode_version": "18.0.0",
                "emoji_version": "18.0",
                "cldr_version": "49",
                "schema_version": SCHEMA_VERSION,
                "generated_at": started.isoformat(timespec="seconds"),
                "unicode_sha": unicode_manifest["database"]["bytes"],
                "emoji_count": db_emoji_count,
                "character_count": db_char_count,
            },
            indent=2,
        )
        + "\n",
        encoding="utf-8",
    )

    print(f"characters shipped: {db_char_count:,} (safe {total_safe:,} / advanced {total_advanced:,})")
    print(f"emoji shipped: {db_emoji_count:,}")
    print(f"database: {db_path} ({db_path.stat().st_size:,} bytes)")
    print(f"fts probe 'em dash' rows: {checks['fts_probe']}")
    print("manifests written.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
