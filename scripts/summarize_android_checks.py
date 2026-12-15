"""Print verifiable CI results without requiring the UI-report ZIP."""
from pathlib import Path
import collections
import xml.etree.ElementTree as ET

root = Path("app/build")
reports = list((root / "test-results/testDebugUnitTest").glob("TEST-*.xml"))
if not reports:
    raise SystemExit("No Android unit-test reports found")
suites = [ET.parse(path).getroot() for path in reports]
totals = {key: sum(int(suite.get(key, 0)) for suite in suites)
          for key in ("tests", "failures", "errors", "skipped")}
print("Android unit-test totals:", totals)
for suite in suites:
    if "Expression" in suite.get("name", ""):
        print("Arithmetic suite:", suite.get("name"), dict(suite.attrib))
lint = ET.parse(root / "reports/lint-results-debug.xml").getroot()
severity = dict(collections.Counter(issue.get("severity") for issue in lint.findall("issue")))
print("Android lint:", severity)
if totals["failures"] or totals["errors"] or severity.get("Error") or severity.get("Fatal"):
    raise SystemExit("Android checks failed")
