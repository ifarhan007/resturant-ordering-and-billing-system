#!/bin/sh
# Double-click to start the Restaurant Ordering and Billing System on macOS.
cd "$(dirname "$0")" || exit 1
if ! command -v java >/dev/null 2>&1 || ! java -version >/dev/null 2>&1; then
  echo "Java is not installed. Download 'Temurin 21 LTS' for macOS from https://adoptium.net, install it, then try again."
  echo "Press Enter to close."
  read -r _
  exit 1
fi
java -jar RestaurantSystem.jar
