#!/usr/bin/env bash
set -Eeuo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ASSETS="$ROOT/app/src/main/assets/aerowind"
test -s "$ASSETS/index.html"
test -s "$ASSETS/styles.css"
test -s "$ASSETS/app.js"
test -s "$ASSETS/calculator.js"
grep -q 'styles.css' "$ASSETS/index.html"
grep -q 'app.js' "$ASSETS/index.html"
grep -q 'calculator.js' "$ASSETS/index.html"
if grep -Eiq 'eval[[:space:]]*\(|new[[:space:]]+Function[[:space:]]*\(' "$ASSETS/app.js" "$ASSETS/calculator.js"; then
  echo 'Unsafe dynamic code execution pattern found in workspace JS.' >&2
  exit 1
fi
if grep -Eiq '<script[^>]+https?://' "$ASSETS/index.html"; then
  echo 'Remote script dependency found in local workspace HTML.' >&2
  exit 1
fi
if command -v node >/dev/null 2>&1; then
  node --check "$ASSETS/app.js"
  node --check "$ASSETS/calculator.js"
  node "$ROOT/scripts/test-calculator.js"
else
  echo 'Node.js not installed; JavaScript syntax check skipped.'
fi
echo 'AeroWind web assets verified.'
