@echo off
setlocal enabledelayedexpansion
title Build Savoria Restaurant Executable JAR

:: Locate jar executable
set "JAR_CMD=jar"
where jar >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\jar.exe" set "JAR_CMD=%JAVA_HOME%\bin\jar.exe"
    ) else (
        for /d %%D in ("%ProgramFiles%\Java\jdk*") do (
            if exist "%%D\bin\jar.exe" set "JAR_CMD=%%D\bin\jar.exe"
        )
    )
)

echo [1/3] Compiling Java source files...
if not exist "bin" mkdir bin
dir /s /B src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -p lib -d bin @sources.txt
set COMPILE_STATUS=%ERRORLEVEL%
del sources.txt >nul 2>&1

if %COMPILE_STATUS% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [2/3] Packaging into SavoriaRestaurant.jar using "%JAR_CMD%"...
"%JAR_CMD%" cfe SavoriaRestaurant.jar restaurant.RestaurantApp -C bin .

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to create JAR file!
    pause
    exit /b 1
)

echo [3/3] Build Successful! Created SavoriaRestaurant.jar
echo.
echo You can run the application anytime by:
echo    1. Double clicking 'run.bat'
echo    2. Or running: java -jar SavoriaRestaurant.jar
echo.
pause
