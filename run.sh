#!/usr/bin/env bash
set -euo pipefail

root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
java="${JAVA_HOME:+$JAVA_HOME/bin/}java"
jar="$root/build/uvm.jar"

if ! command -v "$java" >/dev/null 2>&1; then
    printf '%s\n' 'Java not found. Set JAVA_HOME or add java to PATH.' >&2
    exit 1
fi

if [[ ! -f "$jar" ]]; then
    bash "$root/build.sh"
fi

exec "$java" -jar "$jar" "$@"

