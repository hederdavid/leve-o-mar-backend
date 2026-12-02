#!/usr/bin/env bash
set -euo pipefail
CACHED_MVN="/home/heder/.m2/wrapper/dists/apache-maven-3.9.14/db91789b/bin/mvn"
if [ -x "$CACHED_MVN" ]; then
  exec "$CACHED_MVN" "$@"
elif command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
else
  echo "Maven not found" >&2
  exit 1
fi
