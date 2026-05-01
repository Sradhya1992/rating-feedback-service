$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $projectRoot 'build\libs\rating-feedback-service-0.0.1-SNAPSHOT.jar'

if (-not (Test-Path $jar)) {
    throw "JAR not found at $jar. Run: gradle bootJar"
}

if (-not $env:TRIP_SERVICE_MOCK_COMPLETED) {
    $env:TRIP_SERVICE_MOCK_COMPLETED = 'true'
}
Set-Location $projectRoot
java -jar $jar
