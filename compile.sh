#!/usr/bin/env bash
# Compila Flappy Dog con javac (JDK 8 o superior).
set -euo pipefail
cd "$(dirname "$0")"

rm -rf out
mkdir -p out

find src -name "*.java" | sort > .sources.txt
trap 'rm -f .sources.txt' EXIT
javac -encoding UTF-8 -d out "@.sources.txt"

echo ""
echo "Compilacion exitosa. Ejecuta ./run.sh para jugar."
