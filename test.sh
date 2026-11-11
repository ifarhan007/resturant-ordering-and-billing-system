#!/bin/sh
# Runs the 47 automated tests in the console (macOS / Linux).
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out restaurant.Main --test
