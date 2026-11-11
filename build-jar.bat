@echo off
REM Builds RestaurantSystem.jar (double-click to run).
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
jar cfe RestaurantSystem.jar restaurant.Main -C out .
echo Built RestaurantSystem.jar
pause
