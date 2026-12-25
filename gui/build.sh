
#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

mvn clean compile

echo "Build successful!"
