@echo off
setlocal EnableExtensions DisableDelayedExpansion

set "PROJECT_DIR=%~dp0"
set "WRAPPER_PROPERTIES=%PROJECT_DIR%.mvn\wrapper\maven-wrapper.properties"

if not exist "%WRAPPER_PROPERTIES%" (
    echo ERROR: Maven wrapper configuration was not found:
    echo %WRAPPER_PROPERTIES%
    exit /b 1
)

for /f "usebackq tokens=1,* delims==" %%A in (`findstr /b /c:"distributionUrl=" "%WRAPPER_PROPERTIES%"`) do set "DISTRIBUTION_URL=%%B"
if not defined DISTRIBUTION_URL (
    echo ERROR: distributionUrl is missing from maven-wrapper.properties.
    exit /b 1
)

set "URL_AS_PATH=%DISTRIBUTION_URL:/=\%"
for %%F in ("%URL_AS_PATH%") do set "ARCHIVE_NAME=%%~nxF"
set "MAVEN_DIR_NAME=%ARCHIVE_NAME:-bin.zip=%"
if "%MAVEN_DIR_NAME%"=="%ARCHIVE_NAME%" (
    echo ERROR: Unsupported Maven distribution archive: %ARCHIVE_NAME%
    exit /b 1
)

set "BANKING_MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\%MAVEN_DIR_NAME%"
set "BANKING_MAVEN_URL=%DISTRIBUTION_URL%"
set "BANKING_MAVEN_DIR=%MAVEN_DIR_NAME%"

if not exist "%BANKING_MAVEN_HOME%\bin\mvn.cmd" (
    echo Maven %MAVEN_DIR_NAME% is not installed. Downloading it now...
    powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $ProgressPreference='SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $work=Join-Path $env:TEMP ('mvnw-' + [guid]::NewGuid().ToString('N')); New-Item -ItemType Directory -Path $work | Out-Null; try { $zip=Join-Path $work 'maven.zip'; Invoke-WebRequest -Uri $env:BANKING_MAVEN_URL -OutFile $zip -UseBasicParsing; Expand-Archive -LiteralPath $zip -DestinationPath $work -Force; $source=Join-Path $work $env:BANKING_MAVEN_DIR; if (-not (Test-Path (Join-Path $source 'bin\mvn.cmd'))) { throw 'Downloaded Maven archive is invalid.' }; $parent=Split-Path $env:BANKING_MAVEN_HOME -Parent; New-Item -ItemType Directory -Path $parent -Force | Out-Null; if (Test-Path $env:BANKING_MAVEN_HOME) { Remove-Item -LiteralPath $env:BANKING_MAVEN_HOME -Recurse -Force }; Move-Item -LiteralPath $source -Destination $env:BANKING_MAVEN_HOME } catch { Write-Error $_; exit 1 } finally { if (Test-Path $work) { Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue } }"
    if errorlevel 1 (
        echo ERROR: Maven could not be downloaded or installed.
        echo Check your internet connection and try again.
        exit /b 1
    )
)

if not exist "%BANKING_MAVEN_HOME%\bin\mvn.cmd" (
    echo ERROR: Maven installation is incomplete:
    echo %BANKING_MAVEN_HOME%\bin\mvn.cmd
    exit /b 1
)

call "%BANKING_MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
