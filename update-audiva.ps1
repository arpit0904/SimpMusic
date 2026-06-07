# ---------------------------------------------------------------------------
# update-audiva.ps1
# Pull the latest SimpMusic *release* into your Audiva reskin, rebuild, install.
#
#   - Merges the newest upstream STABLE release tag into your `spotify-ui` branch
#     (so you get SimpMusic's fixes + keep your Spotify skin + Audiva branding).
#   - If upstream changed a file you customized => stops with a clear conflict
#     message instead of breaking the app.
#   - Rebuilds and installs to your phone over USB if it's connected.
#
# Run it whenever (or schedule it weekly via Windows Task Scheduler).
# ---------------------------------------------------------------------------
$ErrorActionPreference = "Stop"
$repo = $PSScriptRoot
$adb  = Join-Path $repo ".tools\android-sdk\platform-tools\adb.exe"
function G { git -C $repo @args }

Write-Host "=== Audiva auto-update ===" -ForegroundColor Cyan

# 0) must be on the reskin branch with a clean tree
G checkout spotify-ui *> $null
if (G status --porcelain) {
    Write-Host "You have uncommitted changes. Commit or stash them first, then re-run." -ForegroundColor Yellow
    exit 1
}

# 1) make sure we have full history + tags (first run un-shallows the clone)
if ((G rev-parse --is-shallow-repository) -eq "true") {
    Write-Host "[1/5] Fetching full history (first run, one-time)..."
    G fetch --unshallow origin
} else {
    Write-Host "[1/5] Fetching upstream..."
    G fetch origin
}
G fetch origin --tags *> $null

# 2) find the latest STABLE release tag from GitHub
Write-Host "[2/5] Checking latest SimpMusic release..."
$h = @{ "User-Agent" = "audiva-update"; "Accept" = "application/vnd.github+json" }
$rel = Invoke-RestMethod -Uri "https://api.github.com/repos/maxrave-dev/SimpMusic/releases/latest" -Headers $h
$tag = $rel.tag_name
Write-Host "      Latest release: $tag (published $($rel.published_at))"

# 3) already included?
G merge-base --is-ancestor $tag HEAD
if ($LASTEXITCODE -eq 0) {
    Write-Host "Audiva already includes $tag - nothing to update." -ForegroundColor Green
    exit 0
}

# 4) merge it into the reskin
Write-Host "[3/5] Merging $tag into your Audiva reskin..."
G merge --no-edit $tag
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "!! MERGE CONFLICT - upstream changed a file you customized." -ForegroundColor Yellow
    Write-Host "   This is the rare case that needs a human touch. To inspect:"
    Write-Host "     git -C `"$repo`" status"
    Write-Host "   Resolve the conflicted files, then:  git -C `"$repo`" commit"
    Write-Host "   ...and run build-local.ps1.   To cancel:  git -C `"$repo`" merge --abort"
    exit 1
}

# 5) sync submodule (a merge can move the `core` pointer) then rebuild + install
G submodule update --init --recursive *> $null
Write-Host "[4/5] Rebuilding Audiva (this takes a while)..."
& (Join-Path $repo "build-local.ps1")
if ($LASTEXITCODE -ne 0) { Write-Host "Build failed after merge - see output above." -ForegroundColor Red; exit 1 }

Write-Host "[5/5] Installing..."
$apk = Join-Path $repo "androidApp\build\outputs\apk\debug\androidApp-arm64-v8a-debug.apk"
$devices = & $adb devices
if ($devices -match "device(\r|\n|$)" -and $devices -notmatch "no devices") {
    & $adb install -r "$apk"
    Write-Host "Done - Audiva updated to include $tag and installed on your phone." -ForegroundColor Green
} else {
    Write-Host "No phone connected. Updated APK is ready at:" -ForegroundColor Green
    Write-Host "  $apk"
    Write-Host "Copy it to your phone to install."
}
