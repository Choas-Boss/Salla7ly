#!/usr/bin/env bash
# Run the client (build first with ./build.sh)
set -e
cd "$(dirname "$0")"
java -cp out sal7ly.App
