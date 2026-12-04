@echo off
setlocal enabledelayedexpansion
title Restaurant Management System

echo ===============================================================================
echo                     RESTAURANT MANAGEMENT SYSTEM                          
echo                       Comprehensive Java Enterprise POS                       
echo ===============================================================================
echo.

:: Check Java Runtime
java -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java is not installed or not in your system PATH.
    echo Please install JDK 8 or higher from https://adoptium.net/ and try again.
    echo.
    pause
    exit /b 1
)

:: Create bin directory if not exists
if not exist "bin" (
    mkdir bin
)

:: Compile application source files
echo [1/2] Compiling Java application source files...
dir /s /B src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -p lib -d bin @sources.txt
set COMPILE_STATUS=%ERRORLEVEL%
del sources.txt >nul 2>&1

if %COMPILE_STATUS% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed! Please inspect the error messages above.
    echo.
    pause
    exit /b 1
)

echo [2/2] Launching Restaurant Management Desktop Application...
echo ===============================================================================
echo.

:: Run the application
java -cp bin restaurant.RestaurantApp

echo.
echo ===============================================================================
echo Application session ended.
echo ===============================================================================
pause
