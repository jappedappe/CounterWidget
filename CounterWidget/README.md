# Counter Widget (Android)

A home-screen counter widget: a name, a number from 0 to 1000, and − / + buttons right on the widget.

- Place it → you're asked for a name.
- Tap **+** / **−** to count. It stops at 0 and 1000 (the button dims at the limit).
- Tap the **name** (or long-press the widget → Settings) to rename, set a value, or reset.
- Add as many as you like; each keeps its own name and count.
- Colours follow your wallpaper (One UI / Material You) and dark mode. Resizable.

## Get the APK — option A: GitHub (no install needed)

1. Create a new **private** repo on github.com and upload the contents of this folder (keep the `.github` folder).
2. Open the repo's **Actions** tab. The "Build APK" run starts on its own (or press *Run workflow*).
3. When it's green (~3–4 min), open the run and download **CounterWidget-apk** under *Artifacts*. Unzip it.

## Option B: Android Studio

Open this folder in Android Studio → *Build → Build APK(s)*.

## Install on the S26

1. Send the `.apk` to the phone (Drive, email, USB) and tap it.
2. Allow "Install unknown apps" for the app you opened it from when asked.
3. Long-press the home screen → **Widgets** → search **Counter** → drag it out and name it.

Samsung may show a Play Protect / Auto Blocker warning since the app isn't from the Play Store — choose to install anyway (or turn Auto Blocker off briefly under Settings → Security and privacy).
