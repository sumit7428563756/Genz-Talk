$ErrorActionPreference = "SilentlyContinue"

Write-Host "Cleaning Gradle/OneDrive locked build artifacts..." -ForegroundColor Cyan

$paths = @(
    "app\build\intermediates\incremental\debug\mergeDebugResources\merged.dir\values",
    "app\build\generated\res\processDebugGoogleServices\values\values.xml",
    "app\build",
    "build"
)

foreach ($p in $paths) {
    if (Test-Path $p) {
        Remove-Item $p -Recurse -Force
        Write-Host "Removed: $p" -ForegroundColor Green
    } else {
        Write-Host "Not found: $p" -ForegroundColor DarkGray
    }
}

Write-Host ""
Write-Host "Done. Rebuild from Android Studio now." -ForegroundColor Yellow
