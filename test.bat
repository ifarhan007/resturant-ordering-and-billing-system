@echo off
REM Runs the 47 automated tests in the console (Windows).
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
java -cp out restaurant.Main --test
pause
