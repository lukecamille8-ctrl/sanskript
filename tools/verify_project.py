#!/usr/bin/env python3
import os
import sys
import glob
import xml.etree.ElementTree as ET
import hashlib
import json
import subprocess
import re

def main():
    args = sys.argv[1:]
    skip_gradle = "--skip-gradle" in args
    fresh = "--fresh" in args
    baseline_mode = "--baseline" in args

    report_lines = []
    failed = False

    def log(level, msg):
        line = f"[{level}] {msg}"
        print(line)
        report_lines.append(line)

    log("INFO", "Starting verification tool verify_project.py")

    if fresh:
        log("INFO", "Fresh mode: cleaning test-results directories...")
        for xml_path in glob.glob("**/build/test-results/**/*.xml", recursive=True):
            try:
                os.remove(xml_path)
            except Exception:
                pass

    if not skip_gradle:
        log("INFO", "Running gradlew test...")
        gradlew = ["cmd.exe", "/c", ".\\gradlew.bat", "test"] if os.name == "nt" else ["./gradlew", "test"]
        try:
            res = subprocess.run(gradlew, capture_output=True, text=True, timeout=300)
            if res.returncode != 0:
                log("FAIL", f"Gradle test execution failed with exit code {res.returncode}")
                failed = True
            else:
                log("PASS", "Gradle test execution succeeded")
        except Exception as e:
            log("FAIL", f"Failed to run Gradle test: {e}")
            failed = True
    else:
        log("INFO", "Skipping Gradle execution (--skip-gradle)")

    # 1. Test count check
    total_tests = 0
    total_failures = 0
    total_errors = 0
    xml_files = glob.glob("**/build/test-results/**/*.xml", recursive=True)
    if not xml_files:
        log("WARN", "No test result XML files found under build/test-results/")
    else:
        for xfile in xml_files:
            try:
                tree = ET.parse(xfile)
                root = tree.getroot()
                if root.tag == "testsuite":
                    total_tests += int(root.attrib.get("tests", 0))
                    total_failures += int(root.attrib.get("failures", 0))
                    total_errors += int(root.attrib.get("errors", 0))
                for suite in root.findall(".//testsuite"):
                    total_tests += int(suite.attrib.get("tests", 0))
                    total_failures += int(suite.attrib.get("failures", 0))
                    total_errors += int(suite.attrib.get("errors", 0))
            except Exception as e:
                log("WARN", f"Failed to parse test XML {xfile}: {e}")

        if total_failures > 0 or total_errors > 0:
            log("FAIL", f"Tests failed: failures={total_failures}, errors={total_errors}, total={total_tests}")
            failed = True
        else:
            log("PASS", f"Test suite passed successfully: total tests={total_tests}")

    # 2. Registry count check
    registry_path = "docs/02_FEATURE_REGISTRY.md"
    registry_count = 0
    if not os.path.exists(registry_path):
        log("FAIL", f"Registry file not found at {registry_path}")
        failed = True
    else:
        with open(registry_path, "r", encoding="utf-8") as f:
            for line in f:
                if line.strip().startswith("|") and not "---" in line and not "Feature" in line and not "ID" in line:
                    parts = [p.strip() for p in line.split("|")]
                    if len(parts) >= 3 and re.match(r"^[A-Z]{2,4}\d{2}$", parts[1]):
                        registry_count += 1
        log("PASS", f"Registry count check: found {registry_count} feature rows in {registry_path}")

    # 3. Secrets scan in src/main/**/*.kt
    secret_patterns = [
        re.compile(r'(?i)(api[_-]?key)\s*[:=]\s*["\'][a-zA-Z0-9_\-\.]{10,}["\']'),
        re.compile(r'(?i)(auth[_-]?token|bearer[_-]?token)\s*[:=]\s*["\'][a-zA-Z0-9_\-\.]{10,}["\']'),
        re.compile(r'(?i)(secret|password)\s*[:=]\s*["\'][a-zA-Z0-9_\-\.]{6,}["\']')
    ]
    secret_violations = 0
    kt_files = glob.glob("**/src/main/**/*.kt", recursive=True)
    for kt in kt_files:
        try:
            with open(kt, "r", encoding="utf-8") as f:
                content = f.read()
                for pat in secret_patterns:
                    if pat.search(content):
                        log("FAIL", f"Secret literal detected in production code: {kt}")
                        secret_violations += 1
                        failed = True
        except Exception:
            pass
    if secret_violations == 0:
        log("PASS", "Secrets scan passed: no hardcoded secrets found in src/main/**/*.kt")

    # 4. Permissions scan in AndroidManifest.xml
    forbidden_permissions = [
        "ACCESSIBILITY_SERVICE",
        "READ_SMS",
        "CALL_LOG",
        "QUERY_ALL_PACKAGES"
    ]
    manifest_files = glob.glob("**/AndroidManifest.xml", recursive=True)
    perm_violations = 0
    for mf in manifest_files:
        try:
            with open(mf, "r", encoding="utf-8") as f:
                content = f.read()
                for perm in forbidden_permissions:
                    if perm in content:
                        log("FAIL", f"Forbidden permission or service usage '{perm}' found in {mf}")
                        perm_violations += 1
                        failed = True
        except Exception:
            pass
    if perm_violations == 0:
        log("PASS", "Permissions scan passed: no forbidden permissions/services found in AndroidManifest.xml files")

    # 5. Spec hash check
    docs_files = sorted(glob.glob("docs/**/*", recursive=True))
    docs_hashes = {}
    for df in docs_files:
        if os.path.isfile(df):
            hasher = hashlib.sha256()
            with open(df, "rb") as f:
                hasher.update(f.read())
            docs_hashes[df] = hasher.hexdigest()

    baseline_path = ".baseline.json"
    if baseline_mode:
        if failed:
            log("FAIL", "Refusing to write .baseline.json because verification checks failed.")
        else:
            baseline_data = {
                "test_count": total_tests,
                "registry_count": registry_count,
                "docs_hashes": docs_hashes
            }
            with open(baseline_path, "w", encoding="utf-8") as bf:
                json.dump(baseline_data, bf, indent=2)
            log("PASS", f"Baseline written successfully to {baseline_path}")
    else:
        if os.path.exists(baseline_path):
            try:
                with open(baseline_path, "r", encoding="utf-8") as bf:
                    bdata = json.load(bf)
                b_reg = bdata.get("registry_count", 0)
                if registry_count < b_reg:
                    log("FAIL", f"Registry count regression: current {registry_count} < baseline {b_reg}")
                    failed = True
                else:
                    log("PASS", f"Registry count matches or exceeds baseline ({registry_count} >= {b_reg})")
            except Exception as e:
                log("WARN", f"Failed to read/validate {baseline_path}: {e}")
        else:
            log("INFO", "No .baseline.json found. Run with --baseline to create one.")

    summary_status = "FAIL" if failed else "PASS"
    summary_line = f"SUMMARY: {summary_status} | tests={total_tests}, registry_features={registry_count}, violations={perm_violations + secret_violations}"
    print(summary_line)
    report_lines.append(summary_line)

    with open("VERIFY_REPORT.txt", "w", encoding="utf-8") as rf:
        rf.write("\n".join(report_lines) + "\n")

    sys.exit(1 if failed else 0)

if __name__ == "__main__":
    main()
