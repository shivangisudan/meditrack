#!/usr/bin/env bash
# Compile MediTrack with a plain JDK (no build tool required).
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
find src/main/java -name '*.java' > out/sources.txt
javac -Xlint:all -d out @out/sources.txt
echo "Build OK -> out/"
