# CarPlay on Autochips AC8257 head units

This repo enables the wired Apple CarPlay that some Autochips AC8257 Android head units ship
with switched off, and installs an improved CarPlay screen app. The full procedure is
[README.md](README.md). Follow it step by step when the user asks to check, enable, troubleshoot
or undo CarPlay on their head unit.

Rules:
- **Eligibility first.** Run the README's "Is my panel eligible?" stage 2 checks (read-only) and
  report the verdict before anything else. If the unit isn't eligible, stop and explain the alternatives.
- **Back up before changing anything** (step 4), into a `backup/` folder that is gitignored.
- **Ask before every change to the unit.** List the commands, then wait for a clear yes.
  Read-only checks need no approval.
- **Never edit `/vendor` or `/system`.** It can brick the unit (a firmware reflash is the only fix).
- Ask whether the car is **right- or left-hand drive** before step 7.
- The APK is on the Releases page (`CarPlay.apk`). Build it from `app/` only if that fails.
- Things that make it worse: killing `vendor.autochips.hardware.iap@1.0-service` by hand, or
  calling `usb_daemon` quickboot suspend/resume as a "USB reset".
- Don't put the unit's backups, MAC addresses, serials or keychain in commits, issues or chat.
- On Windows Git Bash, set `MSYS_NO_PATHCONV=1` before `adb shell` commands with `/system/...` paths.
