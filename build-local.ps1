# ---------------------------------------------------------------------------
# One-shot local builder for SpotiTune (SimpMusic fork, Spotify-skinned).
# Downloads a private copy of JDK 21 + Android SDK (platform 37) into .tools\
# (so it doesn't touch the rest of your system), then builds an installable
# debug APK using the repo's bundled Gradle 9.3.1 wrapper.
# Re-running is safe - it skips anything already downloaded.
#
# Output: androidApp\build\outputs\apk\debug\androidApp-debug.apk
#         (FOSS variant - no Sentry/tracking; package id com.maxrave.simpmusic.dev)
# ---------------------------------------------------------------------------
$ErrorActionPreference = "Stop"
$root   = $PSScriptRoot
$tools  = Join-Path $root ".tools"
$sdk    = Join-Path $tools "android-sdk"
New-Item -ItemType Directory -Force -Path $tools | Out-Null
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

function Get-File($url, $out) {
    if (Test-Path $out) { Write-Host "  (have) $([IO.Path]::GetFileName($out))"; return }
    Write-Host "  downloading $([IO.Path]::GetFileName($out)) ..."
    Invoke-WebRequest -Uri $url -OutFile $out -UseBasicParsing
}

# 1) JDK 21 (Temurin) - SimpMusic's androidApp pins JavaVersion.VERSION_21 ------
$jdkHome = Join-Path $tools "jdk21"
if (-not (Test-Path (Join-Path $jdkHome "bin\java.exe"))) {
    Write-Host "[1/4] Java 21"
    $jdkZip = Join-Path $tools "jdk21.zip"
    Get-File "https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk" $jdkZip
    Expand-Archive -Path $jdkZip -DestinationPath (Join-Path $tools "jdk21-extract") -Force
    $inner = Get-ChildItem (Join-Path $tools "jdk21-extract") -Directory | Select-Object -First 1
    if (Test-Path $jdkHome) { Remove-Item $jdkHome -Recurse -Force }
    Move-Item $inner.FullName $jdkHome
} else { Write-Host "[1/4] Java 21 (already installed)" }
$env:JAVA_HOME = $jdkHome
$env:PATH = "$jdkHome\bin;$env:PATH"

# 2) Android command-line tools ----------------------------------------------
$cltLatest = Join-Path $sdk "cmdline-tools\latest"
if (-not (Test-Path (Join-Path $cltLatest "bin\sdkmanager.bat"))) {
    Write-Host "[2/4] Android command-line tools"
    $cltZip = Join-Path $tools "cmdline-tools.zip"
    Get-File "https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip" $cltZip
    $cltTmp = Join-Path $tools "clt-extract"
    if (Test-Path $cltTmp) { Remove-Item $cltTmp -Recurse -Force }
    Expand-Archive -Path $cltZip -DestinationPath $cltTmp -Force
    New-Item -ItemType Directory -Force -Path $cltLatest | Out-Null
    Get-ChildItem (Join-Path $cltTmp "cmdline-tools") | ForEach-Object {
        Move-Item $_.FullName (Join-Path $cltLatest $_.Name) -Force
    }
} else { Write-Host "[2/4] Android command-line tools (already installed)" }
$sdkmanager = Join-Path $cltLatest "bin\sdkmanager.bat"

# 3) SDK packages + licenses (platform 37 for compileSdk 37) -------------------
Write-Host "[3/4] Android SDK packages (platform 37, build-tools 37.0.0)"
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
# Pre-accept SDK licenses headlessly by writing the license-hash files.
$licDir = Join-Path $sdk "licenses"
New-Item -ItemType Directory -Force -Path $licDir | Out-Null
Set-Content -Path (Join-Path $licDir "android-sdk-license") -Encoding ASCII -Value @(
    "8933bad161af4178b1185d1a37fbf41ea5269c55",
    "d56f5187479451eabf01fb78af6dfcb131a6481e",
    "24333f8a63b6825ea9c5514f83c2829b004d1fee"
)
Set-Content -Path (Join-Path $licDir "android-sdk-preview-license") -Encoding ASCII -Value "84831b9409646a918e30573bab4c9c91346d8abd"
Write-Host "  installing packages (downloads ~150-300 MB)..."
& $sdkmanager --sdk_root="$sdk" "platform-tools" "platforms;android-37" "build-tools;37.0.0"
Write-Host "  sdk packages done."

# point Gradle at this SDK
$sdkForward = $sdk -replace '\\','/'
Set-Content -Path (Join-Path $root "local.properties") -Value "sdk.dir=$sdkForward" -Encoding ASCII

# 4) Build via the repo's Gradle wrapper (Gradle 9.3.1, pinned by repo) --------
# No product flavors: assembleDebug + isFullBuild unset => FOSS (no Sentry) build.
Write-Host "[4/4] Building APK (first run downloads ~1-2 GB of dependencies, please wait)..."
Push-Location $root
& "$root\gradlew.bat" ":androidApp:assembleDebug" --stacktrace
$buildExit = $LASTEXITCODE
Pop-Location

$apk = Get-ChildItem (Join-Path $root "androidApp\build\outputs\apk\debug") -Filter "*.apk" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($buildExit -eq 0 -and $apk) {
    Write-Host ""
    Write-Host "==================================================================="
    Write-Host " BUILD OK"
    Write-Host " APK: $($apk.FullName)"
    Write-Host " Copy that file to your phone and tap it to install."
    Write-Host "==================================================================="
} else {
    Write-Host "Build failed or APK not found (exit=$buildExit) - check output above."
    exit 1
}
