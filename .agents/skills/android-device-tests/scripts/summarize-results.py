#!/usr/bin/env python3
"""Résume les rapports XML des tests instrumentés et signale les échecs.

Code de sortie : 0 si tous les tests passent, 1 si au moins un test échoue,
2 si aucun rapport XML n'est trouvé.
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")


def text_of(node):
    return " ".join((node.text or "").split())


def main():
    results_dir = sys.argv[1] if len(sys.argv) > 1 else (
        "app/build/outputs/androidTest-results/connected/debug"
    )
    files = sorted(glob.glob(os.path.join(results_dir, "TEST-*.xml")))
    if not files:
        print(f"Aucun rapport XML dans {results_dir}.")
        print("Le téléphone n'a peut-être pas exécuté les tests : vérifier le journal Gradle.")
        return 2

    total = failures = errors = skipped = 0

    for path in files:
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError as exc:
            print(f"Rapport illisible : {path} ({exc})")
            failures += 1
            continue

        for suite in root.iter("testsuite"):
            suite_name = suite.attrib.get("name", os.path.basename(path))
            print(f"Suite : {suite_name}")
            tests = int(suite.attrib.get("tests", 0))
            fails = int(suite.attrib.get("failures", 0))
            errs = int(suite.attrib.get("errors", 0))
            skips = int(suite.attrib.get("skipped", 0))
            total += tests
            failures += fails
            errors += errs
            skipped += skips

            for case in suite.findall("testcase"):
                classname = case.attrib.get("classname", "")
                simple_class = classname.rsplit(".", 1)[-1]
                name = case.attrib.get("name", "?")
                bad = case.find("failure")
                if bad is None:
                    bad = case.find("error")
                if bad is not None:
                    message = (bad.attrib.get("message") or text_of(bad) or "").strip()
                    first_line = message.splitlines()[0] if message else "échec sans message"
                    print(f"  ÉCHEC  {simple_class}.{name}")
                    print(f"         {first_line}")
                    for line in (bad.text or "").splitlines():
                        if "InstrumentedTest.kt:" in line:
                            print(f"         {line.strip()}")
                            break
                elif case.find("skipped") is not None:
                    print(f"  IGNORÉ {simple_class}.{name}")
                else:
                    print(f"  OK     {simple_class}.{name}")
            print()

    print(
        f"Résultat : {total} test(s), {failures + errors} échec(s), {skipped} ignoré(s)."
    )
    return 0 if failures + errors == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
