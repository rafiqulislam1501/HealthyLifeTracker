@echo off
REM ===================================================
REM  HEALTHY LIFE TRACKER - QUICK START
REM ===================================================
REM  This script compiles and runs the app automatically
REM ===================================================

cd /d "%~dp0"
set "BUILD_DIR=build"
echo.
echo ========================================
echo  HEALTHY LIFE TRACKER - STARTING...
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed!
    echo Please install Java from: https://www.java.com/download
    pause
    exit /b 1
)

echo [1/3] Preparing build directory...
if not exist "%BUILD_DIR%" mkdir "%BUILD_DIR%"

echo [2/3] Checking build files...
if not exist "%BUILD_DIR%\HealthyLifeTrackerGUI.class" (
    echo Main class not found in build folder. Compiling Java code...
    javac -d "%BUILD_DIR%" HealthyLifeTrackerGUI.java
    if errorlevel 1 (
        echo ERROR: Compilation failed!
        pause
        exit /b 1
    )
    echo [OK] Compilation successful
) else (
    echo [OK] Existing compiled files found. Skipping compile.
)

echo.
echo [3/3] Starting application...
echo.

java -cp "%BUILD_DIR%" HealthyLifeTrackerGUI

echo.
echo ========================================
echo  APP CLOSED
echo ========================================
pause
