# Run Maven tests without relying on Cursor inheriting an outdated PATH.
$ErrorActionPreference = "Stop"
$mvnCandidates = @(
    "mvn",
    "$env:MAVEN_HOME\bin\mvn.cmd",
    "C:\Tools\apache-maven-3.9.15\bin\mvn.cmd"
)

$env:Path =
    [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" +
    [System.Environment]::GetEnvironmentVariable("Path", "User")

$mvnExe = $null
foreach ($c in $mvnCandidates) {
    if (-not $c) { continue }
    if ($c -eq "mvn") {
        $cmd = Get-Command mvn -ErrorAction SilentlyContinue
        if ($cmd) { $mvnExe = $cmd.Source; break }
        continue
    }
    if (Test-Path $c) {
        $mvnExe = $c
        break
    }
}

if (-not $mvnExe) {
    Write-Error "Maven not found. Install Apache Maven or set MAVEN_HOME, then reopen your terminal."
    exit 1
}

Write-Host "Using: $mvnExe"
& $mvnExe @args
