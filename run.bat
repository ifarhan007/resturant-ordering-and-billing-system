@echo off
REM Compiles and starts the Restaurant Ordering & Billing System (Windows).
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  del sources.txt
  echo.
  echo Compilation failed. Is the JDK installed and on the PATH?  Try:  javac -version
  pause
  exit /b 1
)
del sources.txt
java -cp out restaurant.Main
