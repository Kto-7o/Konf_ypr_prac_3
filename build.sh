#!/usr/bin/env bash
set -euo pipefail

root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$root"

java="${JAVA_HOME:+$JAVA_HOME/bin/}java"
compiler="${KOTLIN_HOME:+$KOTLIN_HOME/bin/}kotlinc"

if ! command -v "$java" >/dev/null 2>&1; then
    printf '%s\n' 'Java not found. Set JAVA_HOME or add java to PATH.' >&2
    exit 1
fi
if ! command -v "$compiler" >/dev/null 2>&1; then
    printf '%s\n' 'Kotlin not found. Set KOTLIN_HOME or add kotlinc to PATH.' >&2
    exit 1
fi

mkdir -p build
sources=(src/*.kt)
case "$#" in
    0) target=build/uvm.jar ;;
    1)
        if [[ "$1" != "--test" ]]; then
            printf '%s\n' 'Usage: bash build.sh [--test]' >&2
            exit 1
        fi
        sources+=(tests/*.kt)
        target=build/checks.jar
        ;;
    *)
        printf '%s\n' 'Usage: bash build.sh [--test]' >&2
        exit 1
        ;;
esac

"$compiler" "${sources[@]}" -include-runtime -d "$target"
if [[ "$target" == build/checks.jar ]]; then
    "$java" -cp "$target" ChecksKt
fi

