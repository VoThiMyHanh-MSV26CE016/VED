@echo off
rem Starts VED. Use this if double-clicking VED.jar does not open the app.
cd /d "%~dp0"
java -jar VED.jar
if errorlevel 1 (
    echo.
    echo VED could not start. Is Java 11 or newer installed?  Check with:  java -version
    pause
)
