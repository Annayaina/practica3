#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/classes
if command -v javac >/dev/null 2>&1; then
    compiler=(javac --release 17)
else
    compiler=(java -m jdk.compiler/com.sun.tools.javac.Main
        -source 17 -target 17 -Xlint:-options)
fi
"${compiler[@]}" -encoding UTF-8 -d build/classes \
    src/main/java/uvm/*.java tests/uvm/*.java
if [[ "${1:-}" == test ]]; then
    java -cp build/classes uvm.TestRunner
else
    java -cp build/classes uvm.Main "$@"
fi
