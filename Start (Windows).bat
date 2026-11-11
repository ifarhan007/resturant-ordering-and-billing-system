@echo off
title Restaurant Ordering and Billing System
cd /d "%~dp0"
if not exist "RestaurantSystem.jar" (
  echo RestaurantSystem.jar was not found next to this file.
  echo.
  echo You are probably running this from INSIDE the zip file.
  echo Right-click the zip, choose "Extract All...", open the extracted folder
  echo and double-click this file again.
  pause
  exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
  echo Java is not installed on this computer, or it is not on the PATH.
  echo.
  echo 1. Go to https://adoptium.net and download "Temurin 21 LTS" for Windows ^(.msi^).
  echo 2. During setup, enable "Add to PATH" and "Set JAVA_HOME".
  echo 3. Close this window and double-click this file again.
  pause
  exit /b 1
)
echo Starting the Restaurant Ordering and Billing System...
java -jar RestaurantSystem.jar
if errorlevel 1 (
  echo.
  echo The program stopped with an error. Take a screenshot of this window.
  pause
)
