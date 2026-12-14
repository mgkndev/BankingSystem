@echo off
setlocal EnableExtensions
cd /d "%~dp0"

echo ========================================
echo          BankingSystem Launcher
echo ========================================
echo.

where java >nul 2>nul
if errorlevel 1 goto missing_jdk
where javac >nul 2>nul
if errorlevel 1 goto missing_jdk

set "JAVA_VERSION="
for /f "tokens=2" %%V in ('javac -version 2^>^&1') do set "JAVA_VERSION=%%V"
if not defined JAVA_VERSION goto unknown_jdk
for /f "tokens=1 delims=." %%M in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%M"
if not defined JAVA_MAJOR goto unknown_jdk
if %JAVA_MAJOR% LSS 21 goto old_jdk

echo Detected JDK %JAVA_VERSION%.
echo Starting BankingSystem. The first launch may take a few minutes while dependencies download.
echo.
call "%~dp0mvnw.cmd" clean javafx:run
set "APP_EXIT_CODE=%ERRORLEVEL%"
if not "%APP_EXIT_CODE%"=="0" (
    echo.
    echo BankingSystem could not be started. The error is shown above.
) else (
    echo.
    echo BankingSystem has closed.
)
echo.
echo Press any key to close this window.
pause >nul
exit /b %APP_EXIT_CODE%

:missing_jdk
echo ERROR: JDK 21 or newer is required. Both java and javac must be on PATH.
echo Install JDK 21 from: https://adoptium.net/temurin/releases/?version=21
goto setup_failed

:unknown_jdk
echo ERROR: Could not detect the installed JDK version.
goto setup_failed

:old_jdk
echo ERROR: JDK 21 or newer is required. Detected JDK %JAVA_VERSION%.
goto setup_failed

:setup_failed
echo.
echo Press any key to close this window.
pause >nul
exit /b 1
