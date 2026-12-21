#!/usr/bin/env bash
# Compile the client into out/ (targets Java 8, so any Java 8+ runtime can run it)
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
javac --release 8 -encoding UTF-8 -d out $(find src -name '*.java')
cp -r assets out/
echo "built -> out/"
