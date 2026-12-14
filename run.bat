@echo off
setlocal
where java >nul 2>nul
if errorlevel 1 (
    echo JDK 21 or newer is required.
    echo Install it from: https://adoptium.net/temurin/releases/?version=21
    pause
    exit /b 1
)
for /f "tokens=3" %%V in ('java -version 2^>^&1 ^| findstr /i "version"') do set "JAVA_VERSION=%%~V"
for /f "tokens=1 delims=." %%M in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%M"
if not defined JAVA_MAJOR (
    echo Could not detect Java version.
    pause
    exit /b 1
)
if %JAVA_MAJOR% LSS 21 (
    echo JDK 21 or newer is required. Detected Java %JAVA_VERSION%.
    pause
    exit /b 1
)
call "%~dp0mvnw.cmd" clean javafx:run
if errorlevel 1 pause
exit /b %ERRORLEVEL%
