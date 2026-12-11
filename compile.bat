@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  del sources.txt
  echo.
  echo Error de compilacion.
  exit /b 1
)

del sources.txt
echo.
echo Compilacion exitosa. Ejecuta run.bat para jugar.
