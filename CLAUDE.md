# CarPlay on Autochips AC8257 head units

This repo enables the wired Apple CarPlay that some Autochips AC8257 Android head units ship
with switched off, and installs an improved CarPlay screen app. The procedure is
[README.md](README.md): the user-facing steps at the top, and the exact commands under
"Manual setup without Claude". Follow it step by step when the user asks to check, enable,
troubleshoot or undo CarPlay on their head unit.

Rules:
- **Eligibility first.** Run the manual setup's "Check (read-only)" table and report the verdict
  before anything else. If the unit isn't eligible, stop and explain the alternatives.
- **Back up before changing anything**, into a `backup/` folder that is gitignored.
- **Ask before every change to the unit.** List the commands, then wait for a clear yes.
  Read-only checks need no approval. Don't clear the unit's logs (`logcat -c`, `dmesg -c`).
- **Never edit `/vendor` or `/system`.** It can brick the unit (a firmware reflash is the only fix).
- Ask whether the car is **right- or left-hand drive** before enabling (README step 4).
- The APK is on the Releases page (`CarPlay.apk`). Build it from `app/` only if that fails.
- Things that make it worse: killing `vendor.autochips.hardware.iap@1.0-service` by hand, or
  calling `usb_daemon` quickboot suspend/resume as a "USB reset".
- Don't put the unit's backups, MAC addresses, serials, keychain or the iPhone's name in commits,
  issues or chat. The iPhone's name appears in CarPlay log lines (`_carplay-ctrl._tcp`).
- On Windows Git Bash, set `MSYS_NO_PATHCONV=1` before `adb shell` commands with `/system/...` paths.

Troubleshooting (seen on the tested unit; the README's troubleshooting table has the commands):
- **Re-running the setup is safe.** A firmware update or reset can wipe it (settings back to
  defaults, the app gone). Check each setting and redo only what's missing.
- **"iPhone detected. Starting CarPlay..." but nothing starts**, with `Authentificate Success` in
  logcat: `dumpsys carplay_manager` shows `enabled: false` / `Disabled due to QUICKBOOT`. The unit
  switches CarPlay off at every quick boot and doesn't always switch it back on. App v1.1+ calls
  `CarplayManager.enable()` itself; with an older app, re-run `service call carplay_manager 3 s16 com.android.shell`
  (ask first) and suggest updating the app.
- **Unit restarts when the iPhone is plugged in:** `getprop sys.boot.reason` = `kernel_panic`, and
  `/sys/fs/pstore/console-ramoops` shows `roleswicth_cmd_store` → `usb_control_msg` → `usb_submit_urb`.
  usbdaemon writes `/sys/carplay/role` while the MUSB port is still resetting the new device. Firmware
  bug, not fixable here. When the race goes the other way the write fails instead
  (`write ROLE_SWITCH_PATH Fail`) and the iPhone charges without connecting: other port for 5 s, then back.
  Advise a short good cable and asking the seller for a firmware update.
- **`INSTALL_FAILED_VERIFICATION_FAILURE`** on install: Play Protect's scan failed (Finsky
  `ALLOW_LIST_DOWNLOAD_FILE_NOT_FOUND`). Retrying the install works.
- **"device offline"** mid-session: the unit slept, rebooted or left Wi-Fi. Ask the user to wake it
  and confirm the IP, then `adb disconnect` + `adb connect` + `adb root`.
