$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    if (-not (Test-Path "out/main")) {
        New-Item -ItemType Directory -Path "out/main" -Force | Out-Null
    }
    $mainFiles = Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
    & javac -encoding UTF-8 -d "out/main" $mainFiles
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    & java -cp "out/main" com.skillswap.SkillSwapApp
} finally {
    Pop-Location
}
