@echo off
setlocal

where java >nul 2>nul
if errorlevel 1 (
    echo JDK 21 or newer is required.
    echo Install it from: https://adoptium.net/temurin/releases/?version=21
    goto :failed
)

for /f "tokens=3" %%V in ('java -version 2^>^&1 ^| findstr /i "version"') do set "JAVA_VERSION=%%~V"
for /f "tokens=1 delims=." %%M in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%M"

if not defined JAVA_MAJOR (
    echo Could not detect Java version.
    goto :failed
)

if %JAVA_MAJOR% LSS 21 (
    echo JDK 21 or newer is required. Detected Java %JAVA_VERSION%.
    goto :failed
)

call "%~dp0mvnw.cmd" clean javafx:run
set "EXIT_CODE=%ERRORLEVEL%"
if not "%EXIT_CODE%"=="0" (
    echo.
    echo Application could not be started. Read the error above.
) else (
    echo.
    echo Application has been closed.
)
echo.
pause
exit /b %EXIT_CODE%

:failed
echo.
pause
exit /b 1
