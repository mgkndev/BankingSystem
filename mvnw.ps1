$ErrorActionPreference = 'Stop'

try {
    $scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
    $propertiesPath = Join-Path $scriptDir 'maven-wrapper.properties'

    if (-not (Test-Path $propertiesPath)) {
        throw "Maven wrapper settings not found: $propertiesPath"
    }

    $distributionLine = Get-Content $propertiesPath | Where-Object { $_ -match '^\s*distributionUrl=' } | Select-Object -First 1
    if (-not $distributionLine) {
        throw 'distributionUrl is missing from maven-wrapper.properties.'
    }

    $distributionUrl = ($distributionLine -replace '^\s*distributionUrl=', '').Trim()
    $archiveName = [System.IO.Path]::GetFileName(([System.Uri]$distributionUrl).AbsolutePath)
    $distributionName = [System.IO.Path]::GetFileNameWithoutExtension($archiveName) -replace '-bin$', ''

    if ($env:MAVEN_USER_HOME) {
        $mavenUserHome = $env:MAVEN_USER_HOME
    } else {
        $mavenUserHome = Join-Path $HOME '.m2'
    }

    $cacheRoot = Join-Path $mavenUserHome 'wrapper\dists'
    $mavenHome = Join-Path $cacheRoot $distributionName
    $mavenCommand = Join-Path $mavenHome 'bin\mvn.cmd'

    if (-not (Test-Path $mavenCommand)) {
        Write-Host "Maven $distributionName is not installed. Downloading..."
        New-Item -ItemType Directory -Force -Path $cacheRoot | Out-Null
        $tempRoot = Join-Path ([System.IO.Path]::GetTempPath()) ("maven-wrapper-" + [guid]::NewGuid().ToString('N'))
        New-Item -ItemType Directory -Force -Path $tempRoot | Out-Null
        try {
            $archivePath = Join-Path $tempRoot $archiveName
            [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
            Invoke-WebRequest -Uri $distributionUrl -OutFile $archivePath -UseBasicParsing
            Expand-Archive -Path $archivePath -DestinationPath $tempRoot -Force

            $extractedHome = Join-Path $tempRoot $distributionName
            if (-not (Test-Path (Join-Path $extractedHome 'bin\mvn.cmd'))) {
                throw 'Downloaded Maven archive is invalid or has an unexpected folder structure.'
            }

            if (Test-Path $mavenHome) {
                Remove-Item -Path $mavenHome -Recurse -Force
            }
            Move-Item -Path $extractedHome -Destination $mavenHome
        }
        finally {
            if (Test-Path $tempRoot) {
                Remove-Item -Path $tempRoot -Recurse -Force -ErrorAction SilentlyContinue
            }
        }
    }

    Write-Host 'Starting BankingSystem with Maven...'
    & $mavenCommand @args
    if ($null -ne $LASTEXITCODE) {
        exit $LASTEXITCODE
    }
    exit 0
}
catch {
    Write-Host ''
    Write-Host "Maven startup failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
