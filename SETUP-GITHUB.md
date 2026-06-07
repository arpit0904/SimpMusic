# Audiva — Cloud auto-update setup (GitHub Actions + Obtainium)

This makes Audiva update **itself**: GitHub builds a fresh **Audiva-skinned** APK
whenever SimpMusic releases a new version, and **Obtainium** on your phone installs it.
The reskin happens in the cloud, so what lands on your phone is always Audiva.

---

## A. One-time GitHub setup (~15 min)

### 1. Create a GitHub account
https://github.com/signup (free). Skip if you already have one.

### 2. Put Audiva on GitHub — easiest with **GitHub Desktop**
- Install GitHub Desktop: https://desktop.github.com
- **File → Add local repository →** choose:
  `C:\Users\arpit\Downloads\Claude\SpotiTune`
- Click **"Publish repository"**. Name it **Audiva**, keep **Private ✅**, Publish.
- Top bar: make sure the **`spotify-ui`** branch is the one published (it has all your work).

### 3. Add the signing secrets
On github.com → your **Audiva** repo → **Settings → Secrets and variables → Actions →
New repository secret**. Add these three:

| Secret name         | Value                                                        |
|---------------------|--------------------------------------------------------------|
| `KEYSTORE_BASE64`   | the **entire contents** of `signing\audiva.keystore.base64.txt` |
| `KEYSTORE_PASSWORD` | `audiva2026`                                                 |
| `KEY_PASSWORD`      | `audiva2026`                                                 |

### 4. Run the first build
Repo → **Actions** tab → **"Build Audiva"** → **Run workflow** → Run.
Wait ~20–30 min. When it's green, a build appears under the repo's **Releases** with an `.apk`.

---

## B. Phone: hands-off updates with Obtainium

1. Install **Obtainium** (from its GitHub releases or F-Droid).
2. Obtainium → **Add App** → paste your repo URL:
   `https://github.com/<your-username>/Audiva`
3. It finds the releases → tap **Install**. Turn on **background updates** in Obtainium
   settings, and from now on Audiva updates itself. 🎉

---

## Notes
- **First install:** uninstall the current Audiva first (its signature changes to the new
  fixed key). After that, every future update installs cleanly over the previous one.
- Private repo + GitHub Actions are **free** for personal use (the weekly build is well
  within free limits).
- **Merge conflict (rare):** the workflow stops with a clear error instead of shipping a
  broken build. Pull locally, resolve, push — or just keep using `update-audiva.ps1` on the PC.
- The keystore passwords above are defaults — fine for a personal app. To change them,
  regenerate the keystore and update the secrets.
