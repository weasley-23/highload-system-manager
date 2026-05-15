#!/usr/bin/env bash
set -euo pipefail

COVERAGE_LIMIT=0.70

MODULES=(
  "user-service"
  "wardrobe-service"
  "outfit-service"
)

TOTAL_COVERED=0
TOTAL_MISSED=0

echo "🚀 Running tests with coverage (JaCoCo + Testcontainers)"

for m in "${MODULES[@]}"; do
  echo "=============================="
  echo "Testing $m"
  echo "=============================="

  mvn -f "$m/pom.xml" clean test jacoco:report

  JACOCO_XML="$m/target/site/jacoco/jacoco.xml"

  if [ ! -f "$JACOCO_XML" ]; then
    echo "❌ JaCoCo report not found for $m"
    exit 1
  fi

  COVERED=$(grep -o 'covered="[0-9]*"' "$JACOCO_XML" | sed 's/[^0-9]//g' | awk '{s+=$1} END {print s}')
  MISSED=$(grep -o 'missed="[0-9]*"' "$JACOCO_XML" | sed 's/[^0-9]//g' | awk '{s+=$1} END {print s}')

  TOTAL_COVERED=$((TOTAL_COVERED + COVERED))
  TOTAL_MISSED=$((TOTAL_MISSED + MISSED))
done

TOTAL=$((TOTAL_COVERED + TOTAL_MISSED))
COVERAGE=$(awk "BEGIN { printf \"%.2f\", $TOTAL_COVERED / $TOTAL }")

echo "=============================="
echo "📊 TOTAL COVERAGE: $COVERAGE"
echo "=============================="

if awk "BEGIN {exit !($COVERAGE >= $COVERAGE_LIMIT)}"; then
  echo "✅ Coverage OK (>= 70%)"
else
  echo "❌ Coverage FAILED (< 70%)"
  exit 1
fi
