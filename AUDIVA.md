# Audiva — personal SimpMusic fork (Spotify-skinned)

Audiva is a personal reskin of [SimpMusic](https://github.com/maxrave-dev/SimpMusic)
(GPL-3.0). It keeps SimpMusic's ad-free YouTube-Music engine and adds:
a Spotify dark+green theme, Spotify bottom nav, a green play button, and the
**Audiva** name + logo. All custom work lives on the `spotify-ui` branch.

- **Package:** `com.maxrave.simpmusic.dev` (installs alongside real SimpMusic)
- **Build target:** `:androidApp:assembleDebug` (FOSS variant, no tracking)
- **Phone:** Realme 9 Pro+ (arm64) → use `androidApp-arm64-v8a-debug.apk`

## Build it
```powershell
.\build-local.ps1
```
Self-contained: downloads JDK 21 + Android SDK 37 into `.tools\` (ignored by git),
builds with the repo's Gradle wrapper. Output:
`androidApp\build\outputs\apk\debug\androidApp-arm64-v8a-debug.apk`

> Low-RAM note: this PC has ~8 GB. Heap is capped to 2.5 GB via
> `C:\Users\arpit\.gradle\gradle.properties`. Close browsers before building.

## Keep it updated (the maintenance-free part)

### Option A — local updater (set up, no GitHub needed)
```powershell
.\update-audiva.ps1
```
Merges SimpMusic's latest **release** into your skin, rebuilds, and installs to
the phone over USB. If you're already current it does nothing. If upstream
changed a file you customized, it **stops with a conflict message** instead of
breaking the app.

Make it weekly & hands-off (optional) — Windows Task Scheduler:
```powershell
schtasks /create /tn "Audiva update" /tr "powershell -ExecutionPolicy Bypass -File \"C:\Users\arpit\Downloads\Claude\SpotiTune\update-audiva.ps1\"" /sc weekly /d SUN /st 03:00
```

### Option B — fully cloud, hands-off (needs a GitHub account, ~30 min one-time)
1. Push this repo to a **private** GitHub fork.
2. Add a scheduled GitHub Action that merges upstream releases, builds the APK,
   and publishes a release (build it with a **fixed signing keystore** stored as
   a repo secret, so every APK shares one signature).
3. Install **Obtainium** on the phone, point it at your fork's releases → the
   phone auto-installs each update. No PC needed.

Not set up yet — ask and I'll wire it up.

## Files I added
- `build-local.ps1` — self-contained local build
- `update-audiva.ps1` — pull upstream release → merge → rebuild → install
- `.gitignore` — ignores `/.tools/` and JVM crash logs

## Conflict cheatsheet
```powershell
git status                 # see conflicted files
# edit them, keep your Spotify changes + upstream fixes
git add . ; git commit     # finish the merge
.\build-local.ps1          # rebuild
# cancel instead:  git merge --abort
```
