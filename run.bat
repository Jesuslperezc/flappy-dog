@echo off
cd /d "%~dp0"

if not exist out (
  echo No existe la carpeta out. Ejecuta compile.bat primero.
  pause
  exit /b 1
)

java -cp out flappydog.FlappyDogApp
