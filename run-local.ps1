$ErrorActionPreference = 'Stop'
$backendDir = Join-Path $PSScriptRoot 'backend'
$frontendDir = Join-Path $PSScriptRoot 'frontend'
$runtimeDir = Join-Path $PSScriptRoot '.runtime'
$backendPort = if ($env:COURSE_PORT) { [int]$env:COURSE_PORT } else { 8080 }
$frontendPort = 5173

function Test-Listening([int]$port) {
    return [bool](Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
}

function Wait-Http([string]$url, [System.Diagnostics.Process]$process) {
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        if ($process.HasExited) {
            throw "Process exited. See logs in $runtimeDir."
        }
        try {
            Invoke-WebRequest -Uri $url -TimeoutSec 2 -UseBasicParsing | Out-Null
            return
        } catch {
            Start-Sleep -Milliseconds 500
        }
    }
    throw "Server unavailable at $url. See logs in $runtimeDir."
}

New-Item -ItemType Directory -Path $runtimeDir -Force | Out-Null
$apiUrl = "http://127.0.0.1:$backendPort/api/boards"
if (-not (Test-Listening $backendPort)) {
    $localDatabaseSecret = Join-Path $env:LOCALAPPDATA 'ITLearning\postgres-app.credential'
    $useLocalCredential = (-not (Test-Path Env:COURSE_DB_PASSWORD)) -and
        (-not $env:COURSE_DB_URL) -and (-not $env:COURSE_DB_USER) -and
        (Test-Path -LiteralPath $localDatabaseSecret)
    $ideaDir = 'D:\IDEA\IntelliJ IDEA 2025.2'
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\java.exe' } else {
        (Get-Command java.exe -ErrorAction SilentlyContinue).Source
    }
    if (-not $java) {
        $fallbackJava = Join-Path $ideaDir 'jbr\bin\java.exe'
        if (-not (Test-Path -LiteralPath $fallbackJava)) { throw 'JDK 17 or 21 is required.' }
        $env:JAVA_HOME = Join-Path $ideaDir 'jbr'
        $java = $fallbackJava
    }
    $maven = (Get-Command mvn.cmd -ErrorAction SilentlyContinue).Source
    if (-not $maven) {
        $maven = Join-Path $ideaDir 'plugins\maven\lib\maven3\bin\mvn.cmd'
        if (-not (Test-Path -LiteralPath $maven)) { throw 'Maven is required.' }
    }
    & $maven -B -ntp -f (Join-Path $backendDir 'pom.xml') -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw 'Maven package failed.' }
    Copy-Item -LiteralPath (Join-Path $backendDir 'target/it-learning-1.0.0.jar') -Destination $runtimeDir -Force
    $launchBackend = @{
        FilePath = $java
        WorkingDirectory = $runtimeDir
        ArgumentList = '-jar','it-learning-1.0.0.jar'
        WindowStyle = 'Hidden'
        RedirectStandardOutput = Join-Path $runtimeDir 'backend.log'
        RedirectStandardError = Join-Path $runtimeDir 'backend-error.log'
        PassThru = $true
    }
    if ($useLocalCredential) {
        $credential = Import-Clixml -LiteralPath $localDatabaseSecret
        $previousSqlInit = $env:SPRING_SQL_INIT_MODE
        $previousDemoSeed = $env:COURSE_DEMO_SEED_ENABLED
        try {
            $env:COURSE_DB_PASSWORD = $credential.GetNetworkCredential().Password
            $env:SPRING_SQL_INIT_MODE = 'never'
            $env:COURSE_DEMO_SEED_ENABLED = 'false'
            $backend = Start-Process @launchBackend
        } finally {
            Remove-Item Env:COURSE_DB_PASSWORD -ErrorAction SilentlyContinue
            $env:SPRING_SQL_INIT_MODE = $previousSqlInit
            $env:COURSE_DEMO_SEED_ENABLED = $previousDemoSeed
        }
    } else {
        $backend = Start-Process @launchBackend
    }
    Wait-Http $apiUrl $backend
} else {
    Invoke-WebRequest -Uri $apiUrl -TimeoutSec 2 -UseBasicParsing | Out-Null
}

if (-not (Test-Listening $frontendPort)) {
    if (-not (Test-Path -LiteralPath (Join-Path $frontendDir 'node_modules\vite\bin\vite.js'))) {
        & npm.cmd --prefix $frontendDir ci
        if ($LASTEXITCODE -ne 0) { throw 'npm ci failed.' }
    }
    $env:COURSE_API_ORIGIN = "http://127.0.0.1:$backendPort"
    $launchFrontend = @{
        FilePath = (Get-Command node.exe).Source
        WorkingDirectory = $frontendDir
        ArgumentList = 'node_modules/vite/bin/vite.js','--host','127.0.0.1','--strictPort'
        WindowStyle = 'Hidden'
        RedirectStandardOutput = Join-Path $runtimeDir 'frontend.log'
        RedirectStandardError = Join-Path $runtimeDir 'frontend-error.log'
        PassThru = $true
    }
    $frontend = Start-Process @launchFrontend
    Wait-Http "http://127.0.0.1:$frontendPort/" $frontend
}
Invoke-WebRequest -Uri "http://127.0.0.1:$frontendPort/api/boards" -TimeoutSec 2 -UseBasicParsing | Out-Null
Write-Output "IT Learning is running at http://127.0.0.1:$frontendPort/"
