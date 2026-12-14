#!/bin/sh
# Compiles and runs CyberBantay without Maven. Needs JDK 17 or newer.
cd "$(dirname "$0")" || exit 1
rm -rf out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java") || {
    echo "Compilation failed. Is JDK 17 or newer installed?"
    exit 1
}
java -cp out cyberbantay.Main
