# Check discovery only. No downloads, SDK changes or license acceptance.
$missing = @()
foreach ($name in 'git', 'java', 'javac', 'android', 'adb') {
    $command = Get-Command $name -CommandType Application -ErrorAction SilentlyContinue |
        Select-Object -First 1
    if ($command) {
        Write-Output "$name found at $($command.Source)"
    } else {
        $missing += $name
    }
}

foreach ($file in 'gradlew.bat', 'gradle/wrapper/gradle-wrapper.jar', 'gradle/wrapper/gradle-wrapper.properties') {
    if (-not (Test-Path -LiteralPath (Join-Path "$PSScriptRoot/.." $file) -PathType Leaf)) {
        $missing += $file
    }
}

if ($missing.Count) {
    Write-Output "Missing from PATH or repository root - $($missing -join ', ')"
    exit 1
}
Write-Output 'Tools and wrapper files found. Verify versions, SDK packages and build separately.'
exit 0
