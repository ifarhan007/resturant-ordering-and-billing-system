#!/bin/sh
# Compiles and starts the Restaurant Ordering & Billing System (macOS / Linux).
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') || { echo "Compilation failed. Is the JDK installed? Try: javac -version"; exit 1; }
java -cp out restaurant.Main
