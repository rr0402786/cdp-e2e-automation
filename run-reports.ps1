# Clean accidental root-level Allure report folder (keep only target\allure-report)
if (Test-Path .\allure-report) {
    Remove-Item -Recurse -Force .\allure-report
}

mvn clean test
if ($LASTEXITCODE -ne 0) {
    Write-Warning "Tests failed. Continuing to generate reports from available results..."
}

allure generate target\allure-results --clean -o target\allure-report
if ($LASTEXITCODE -ne 0) {
    Write-Error "Allure generation failed."
    exit 1
}

# Open Allure report without starting server
if (Test-Path .\target\allure-report\index.html) {
    Start-Process .\target\allure-report\index.html
} else {
    Write-Warning "Allure index not found: .\target\allure-report\index.html"
}

# Open Spark report
if (Test-Path .\test-output\cucumber-spark.html) {
    Start-Process .\test-output\cucumber-spark.html
} else {
    Write-Warning "Spark report not found: .\test-output\cucumber-spark.html"
}
