#!/usr/bin/env bash
# Ejecuta Flappy Dog (antes compila con ./compile.sh).
set -euo pipefail
cd "$(dirname "$0")"

if [ ! -d out ]; then
  echo "No hay compilacion. Ejecuta ./compile.sh primero."
  exit 1
fi

exec java -cp out flappydog.FlappyDogApp "$@"
