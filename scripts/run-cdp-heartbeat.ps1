# ============================================================
# CDP E2E Automated Heartbeat
#
# Purpose:
# Runs the Customer API -> OCIS -> CDP E2E validation
# as an unattended heartbeat execution.
#
# IMPORTANT:
# No passwords, client secrets or private keys should
# be stored in this script.
# ============================================================


$ErrorActionPreference = "Stop"


# ------------------------------------------------------------
# Resolve project root
# Script location:
#   <project>\scripts\run-cdp-heartbeat.ps1
#
# Project root:
#   <project>
# ------------------------------------------------------------

$projectRoot =
Split-Path -Parent $PSScriptRoot

Set-Location $projectRoot


# ------------------------------------------------------------
# Heartbeat log directory
# ------------------------------------------------------------

$logDirectory =
Join-Path $projectRoot "heartbeat-logs"

if (-not (Test-Path $logDirectory)) {

    New-Item `
        -ItemType Directory `
        -Path $logDirectory `
        -Force |
            Out-Null
}


# ------------------------------------------------------------
# Generate unique execution timestamp
# ------------------------------------------------------------

$timestamp =
Get-Date -Format "yyyyMMdd-HHmmss"

$logFile =
Join-Path `
        $logDirectory `
        "cdp-heartbeat-$timestamp.log"


# ------------------------------------------------------------
# Required runtime variables
#
# Secrets must be supplied by the execution environment.
# Later these can come from Harness / Kubernetes secrets.
# ------------------------------------------------------------

$requiredEnvironmentVariables = @(

    "CUSTOMER_API_CLIENT_ID",
    "CUSTOMER_API_CLIENT_SECRET",

    "CUSTOMER_API_PFX_PATH",
    "CUSTOMER_API_PFX_PASSWORD",

    "CUSTOMER_API_TRUSTSTORE_PATH",
    "CUSTOMER_API_TRUSTSTORE_PASSWORD",

    "CDP_API_CLIENT_ID",
    "CDP_API_CLIENT_SECRET",

    "CDP_API_KEYSTORE_PATH",
    "CDP_API_KEYSTORE_PASSWORD",

    "CDP_API_TRUSTSTORE_PATH",
    "CDP_API_TRUSTSTORE_PASSWORD",

    "CDP_API_ORG",
    "CDP_API_BRAND"
)


# ------------------------------------------------------------
# Validate environment variables
# ------------------------------------------------------------

foreach ($variableName in $requiredEnvironmentVariables) {

    $variableValue =
    Get-Item `
            -Path "Env:$variableName" `
            -ErrorAction SilentlyContinue

    if (-not $variableValue) {

        Write-Host `
            "ERROR: Required environment variable missing: $variableName"

        exit 2
    }

    if (-not $variableValue.Value) {

        Write-Host `
            "ERROR: Required environment variable is empty: $variableName"

        exit 2
    }
}


# ------------------------------------------------------------
# Validate certificate / truststore files
# ------------------------------------------------------------

$certificatePaths = @(

    $env:CUSTOMER_API_PFX_PATH,

    $env:CUSTOMER_API_TRUSTSTORE_PATH,

    $env:CDP_API_KEYSTORE_PATH,

    $env:CDP_API_TRUSTSTORE_PATH
)


foreach ($certificatePath in $certificatePaths) {

    if (-not (Test-Path $certificatePath)) {

        Write-Host `
            "ERROR: Required certificate/keystore file not found: $certificatePath"

        exit 3
    }
}


# ------------------------------------------------------------
# Heartbeat execution
# ------------------------------------------------------------

$startTime =
Get-Date

Write-Host "=============================================="

Write-Host "CDP E2E HEARTBEAT"

Write-Host "=============================================="

Write-Host "Start Time : $startTime"

Write-Host "Project    : $projectRoot"

Write-Host "Log File   : $logFile"

Write-Host "=============================================="


# ------------------------------------------------------------
# Run Maven
#
# Maven/TestNG may legitimately write WARN messages to stderr.
# Do not allow PowerShell to treat those messages as terminating
# PowerShell errors. Maven's process exit code determines whether
# the heartbeat execution passed or failed.
# ------------------------------------------------------------

$previousErrorActionPreference =
$ErrorActionPreference

$ErrorActionPreference =
"Continue"

& mvn test *>&1 |
        Tee-Object `
        -FilePath $logFile

$mavenExitCode =
$LASTEXITCODE

$ErrorActionPreference =
$previousErrorActionPreference


# ------------------------------------------------------------
# Final execution result
# ------------------------------------------------------------

$endTime =
Get-Date

$duration =
$endTime - $startTime


Write-Host ""
Write-Host "=============================================="

Write-Host "CDP E2E HEARTBEAT RESULT"

Write-Host "=============================================="

Write-Host "Start Time : $startTime"

Write-Host "End Time   : $endTime"

Write-Host (
"Duration   : {0:N1} seconds" `
        -f $duration.TotalSeconds
)

Write-Host "Log File   : $logFile"


if ($mavenExitCode -eq 0) {

    Write-Host "Result     : PASS"

    Write-Host "=============================================="

    exit 0
}

else {

    Write-Host "Result     : FAIL"

    Write-Host "Maven Code : $mavenExitCode"

    Write-Host "=============================================="

    exit $mavenExitCode
}