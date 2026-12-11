$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    New-Item -ItemType Directory -Path "out/main", "out/test" -Force | Out-Null
    $mainFiles = Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
    & javac -encoding UTF-8 -d "out/main" $mainFiles
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    $testFiles = Get-ChildItem -Path "src/test/java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
    & javac -encoding UTF-8 -cp "out/main" -d "out/test" $testFiles
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    & java -cp "out/main;out/test" com.skillswap.SkillSwapTestSuite
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
