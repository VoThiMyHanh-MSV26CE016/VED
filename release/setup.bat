@echo off
rem ==========================================================
rem  VED setup: creates the database ved_db in MySQL (XAMPP)
rem  and loads about 146,000 dictionary words.
rem ==========================================================
cd /d "%~dp0"
echo.
echo  VED - English Vietnamese Dictionary : database setup
echo  ----------------------------------------------------
echo  Make sure MySQL is started in the XAMPP Control Panel.
echo  WARNING: if a database "ved_db" already exists, its data will be replaced.
echo.
set /p ANSWER=Continue? (Y/N): 
if /i not "%ANSWER%"=="Y" goto cancelled

rem --- 1. Find mysql.exe ---
set "MYSQL=C:\xampp\mysql\bin\mysql.exe"
if exist "%MYSQL%" goto found
echo.
echo mysql.exe was not found in C:\xampp\mysql\bin
set /p MYSQL=Type the full path of mysql.exe: 
if not exist "%MYSQL%" goto nomysql
:found

rem --- 2. MySQL password of root (empty in a normal XAMPP) ---
set "PASS="
set /p PASS=MySQL root password (just press Enter if there is none): 
set "PWOPT="
if not "%PASS%"=="" set "PWOPT=-p%PASS%"

rem --- 3. Check the connection ---
"%MYSQL%" -u root %PWOPT% -e "SELECT 1" >nul 2>nul
if errorlevel 1 goto noconnect

rem --- 4. Create the tables, then load the words ---
echo.
echo [1/2] Creating the database and tables...
"%MYSQL%" -u root %PWOPT% --default-character-set=utf8mb4 < "database\schema.sql"
if errorlevel 1 goto failed
echo [2/2] Loading the dictionary words (this can take 1-3 minutes)...
"%MYSQL%" -u root %PWOPT% --default-character-set=utf8mb4 < "database\words_data.sql"
if errorlevel 1 goto failed

rem --- 5. Save the password for the app (only if there is one) ---
if "%PASS%"=="" goto done
(
    echo user=root
    echo password=%PASS%
) > db.properties
echo Saved the MySQL password in db.properties for the app.

:done
echo.
"%MYSQL%" -u root %PWOPT% -e "SELECT lang AS language, COUNT(*) AS words FROM ved_db.words GROUP BY lang"
echo.
echo  Setup finished. Double-click VED.jar (or run.bat) to start the app.
echo  Log in with:  admin / admin123
echo.
pause
exit /b 0

:cancelled
echo Setup cancelled. Nothing was changed.
pause
exit /b 1

:nomysql
echo mysql.exe not found. Please install XAMPP, then run setup.bat again.
pause
exit /b 1

:noconnect
echo Cannot connect to MySQL. Start MySQL in XAMPP and check the password, then run setup.bat again.
pause
exit /b 1

:failed
echo Setup stopped because of a MySQL error (see the message above).
pause
exit /b 1
