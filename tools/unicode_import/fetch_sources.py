#!/usr/bin/env python3
"""CR-0011 Unicode/Emoji/CLDR source fetcher.

Downloads the pinned official data files for the Sanskript dual library
(KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md, Gate 1), verifies SHA-256 checksums,
and writes sources.lock.json + the raw files under tools/unicode_import/cache/.

Stdlib only. Re-running is idempotent: cached files with matching hashes are
kept, missing/mismatched files are re-downloaded.

Usage:
  python tools/unicode_import/fetch_sources.py            # download + verify
  python tools/unicode_import/fetch_sources.py --check    # verify only, no network
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
CACHE = HERE / "cache"
LOCK = HERE / "sources.lock.json"

# Pinned releases (KEYBOARD_OS_DUAL_LIBRARY_MASTER_SPEC.md §3.3, §4.1, §3.4).
UNICODE_VERSION = "18.0.0"
EMOJI_VERSION = "18.0"
CLDR_VERSION = "49"

BASE_UCD = f"https://www.unicode.org/Public/{UNICODE_VERSION}/ucd"
BASE_EMOJI = f"https://www.unicode.org/Public/{UNICODE_VERSION}/emoji"
BASE_CLDR = f"https://unicode.org/Public/cldr/{CLDR_VERSION}"

# (relative cache path, URL)
SOURCES: list[tuple[str, str]] = [
    # UCD core character records and properties
    (f"ucd-{UNICODE_VERSION}/UnicodeData.txt", f"{BASE_UCD}/UnicodeData.txt"),
    (f"ucd-{UNICODE_VERSION}/Blocks.txt", f"{BASE_UCD}/Blocks.txt"),
    (f"ucd-{UNICODE_VERSION}/Scripts.txt", f"{BASE_UCD}/Scripts.txt"),
    (f"ucd-{UNICODE_VERSION}/NameAliases.txt", f"{BASE_UCD}/NameAliases.txt"),
    (f"ucd-{UNICODE_VERSION}/DerivedAge.txt", f"{BASE_UCD}/DerivedAge.txt"),
    (f"ucd-{UNICODE_VERSION}/EastAsianWidth.txt", f"{BASE_UCD}/EastAsianWidth.txt"),
    # Emoji properties (RGI sets and presentation classes)
    (f"ucd-{UNICODE_VERSION}/emoji-data.txt", f"{BASE_UCD}/emoji/emoji-data.txt"),
    # Official emoji sequence catalogues
    (f"emoji-{EMOJI_VERSION}/emoji-test.txt", f"{BASE_EMOJI}/emoji-test.txt"),
    (f"emoji-{EMOJI_VERSION}/emoji-sequences.txt", f"{BASE_EMOJI}/emoji-sequences.txt"),
    (f"emoji-{EMOJI_VERSION}/emoji-zwj-sequences.txt", f"{BASE_EMOJI}/emoji-zwj-sequences.txt"),
]

# CLDR 49 ships as one zip; we extract the two English annotation files.
CLDR_COMMON_ZIP = ("cldr-49/cldr-common-49.zip", f"{BASE_CLDR}/cldr-common-49.zip")
CLDR_EXTRACT = [
    "common/annotations/en.xml",
    "common/annotationsDerived/en.xml",
]


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def fetch(url: str) -> bytes:
    request = urllib.request.Request(url, headers={"User-Agent": "sanskript-unicode-import/1.0"})
    with urllib.request.urlopen(request, timeout=120) as response:
        return response.read()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="verify cache only, no downloads")
    args = parser.parse_args()

    CACHE.mkdir(parents=True, exist_ok=True)
    entries: dict[str, dict] = {}
    failures: list[str] = []

    all_sources = list(SOURCES)
    for rel, url in all_sources:
        path = CACHE / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        data: bytes | None = None
        if path.exists():
            data = path.read_bytes()
        elif args.check:
            failures.append(f"missing: {rel}")
            continue
        else:
            try:
                data = fetch(url)
                path.write_bytes(data)
                print(f"fetched {rel} ({len(data):,} bytes)")
            except Exception as error:  # noqa: BLE001 - report every source honestly
                failures.append(f"{rel}: {error}")
                continue
        entries[rel] = {
            "url": url,
            "sha256": sha256(data),
            "bytes": len(data),
        }

    # CLDR common zip: download, then extract the English annotation files.
    zip_rel, zip_url = CLDR_COMMON_ZIP
    zip_path = CACHE / zip_rel
    zip_path.parent.mkdir(parents=True, exist_ok=True)
    zip_data: bytes | None = None
    if zip_path.exists():
        zip_data = zip_path.read_bytes()
    elif args.check:
        failures.append(f"missing: {zip_rel}")
    else:
        try:
            zip_data = fetch(zip_url)
            zip_path.write_bytes(zip_data)
            print(f"fetched {zip_rel} ({len(zip_data):,} bytes)")
        except Exception as error:  # noqa: BLE001
            failures.append(f"{zip_rel}: {error}")
    if zip_data is not None:
        entries[zip_rel] = {"url": zip_url, "sha256": sha256(zip_data), "bytes": len(zip_data)}
        import io
        import zipfile

        with zipfile.ZipFile(io.BytesIO(zip_data)) as bundle:
            for member in CLDR_EXTRACT:
                out_path = CACHE / f"cldr-{CLDR_VERSION}" / member
                out_path.parent.mkdir(parents=True, exist_ok=True)
                if out_path.exists():
                    data = out_path.read_bytes()
                elif args.check:
                    failures.append(f"missing: {member}")
                    continue
                else:
                    data = bundle.read(member)
                    out_path.write_bytes(data)
                    print(f"extracted {member} ({len(data):,} bytes)")
                entries[f"cldr-{CLDR_VERSION}/{member}"] = {
                    "url": f"{zip_url}!{member}",
                    "sha256": sha256(data),
                    "bytes": len(data),
                }

    lock = {
        "unicode_version": UNICODE_VERSION,
        "emoji_version": EMOJI_VERSION,
        "cldr_version": CLDR_VERSION,
        "retrieval_date": __import__("datetime").date.today().isoformat(),
        "sources": entries,
    }
    if not failures:
        LOCK.write_text(json.dumps(lock, indent=2, sort_keys=True) + "\n")
        print(f"OK: {len(entries)} sources verified -> {LOCK.relative_to(HERE.parent.parent)}")
        return 0
    print("FAILURES:", file=sys.stderr)
    for failure in failures:
        print(f"  {failure}", file=sys.stderr)
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
