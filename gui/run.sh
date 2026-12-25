
#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

mvn -q dependency:build-classpath -Dmdep.outputFile=classpath.txt

CP=$(cat classpath.txt)

java -cp "target/classes:$CP" sal7ly.App

rm -f classpath.txt
