# Apple CarPlay on Autochips AC8257 Android head units

Turn on the wired Apple CarPlay that some aftermarket Android head units already have inside,
switched off at the factory, and make it pleasant to use every day.

This builds on [riazosama/headunit-carplay](https://github.com/riazosama/headunit-carplay) by
Osama Riaz (MIT). It adds an improved CarPlay screen app and a tested step-by-step guide.

**No dongle and no new hardware.** The unit's own genuine Apple authentication chip does the
authentication. Nothing is forged or bypassed.

## Features

- Wired CarPlay on the head unit's screen, with touch and sound through the car speakers
- **Steering-wheel next/previous** control the iPhone's music
- **Right-hand-drive layout** (the dock on the driver's side), if your car needs it
- **Night mode**: CarPlay turns dark after sunset, from the car's GPS position
- CarPlay's car icon renamed to **"Home"** (it takes you back to the unit's own screens)
- Opens by itself when the iPhone connects, and reconnects without a black screen
- **Troubleshooting screen** when no iPhone is connected:
  - a plain-language diagnosis and the steps to fix it
  - **Checks & history**: a self-test and the last 20 connects/disconnects
  - **Show log**: the unit's CarPlay log lines
  - **Save report**: everything in a text file, plus a share menu
  - **Restart unit**: the panel has no restart option in its menus
  - **Developer options** shortcut

## Is my panel eligible?

CarPlay can only be unlocked if the panel **already has** Apple's CarPlay software and a genuine
Apple authentication chip inside. No software can add the chip. Check eligibility in two stages
**before changing anything**.

### Stage 1: quick look at the panel (no computer needed)

| Check | Where | Good sign | Bad sign |
|---|---|---|---|
| Android version | Settings → System → About | **Android 9** | Android 10 or newer (Android 11 builds of the same model lack the CarPlay receiver) |
| Build number | Same screen, the long text | Contains **`ac8257`** or **`8257`**, or mentions **test-keys** / **userdebug** | Contains **`QCM`**, **`SM`**, **`ums`**, **`sp`**, **`T3`**, etc. (Qualcomm, Unisoc and other chips) |
| Developer options | Tap **Build number** 7 times | "You are now a developer!", and Developer options appears | Only a popup with the build text and nothing else. That means a custom or locked settings app, so this method won't work |
| Brand or model | About screen or box | BWIC "A100" (the tested unit) or another **Autochips AC8257** unit | Factory-fitted car-brand panels (usually locked) |

All good signs → go to stage 2. Any bad sign → **not eligible**. Use a CarPlay adapter (see below).

### Stage 2: confirm with ADB (read-only, changes nothing)

Do steps 1 and 2 of the guide below (turn on USB debugging and connect), then run:

| Check | Command | Must show |
|---|---|---|
| Root access | `adb root` then `adb shell id -u` | `0` |
| Chip platform | `adb shell getprop ro.board.platform` | `ac8257` |
| Android version | `adb shell getprop ro.build.version.release` | `9` |
| CarPlay receiver installed | `adb shell "pm list packages \| grep -i carplay"` | `package:com.autochips.carplay` |
| CarPlay manager running | `adb shell "service list \| grep carplay_manager"` | a `carplay_manager` line |
| Apple MFi chip present | `adb shell "for i in 1 2 3 4 5; do i2cdetect -y -r 6 0x10 0x11 \| grep '^10:'; done"` | `10` or `11` in at least one row (the chip sleeps, so one answer is enough) |

### Verdict

| Result | Meaning | What to do |
|---|---|---|
| **All six pass** | **Eligible.** The CarPlay hardware and software are inside, switched off | Follow the guide below |
| `adb root` fails, or there's no Developer options | Locked panel | Not eligible. Use a CarPlay adapter |
| Not `ac8257`, or not Android 9 | Different platform | Not eligible. Use a CarPlay adapter |
| No `com.autochips.carplay` | The CarPlay receiver is missing (common on Android 11 builds) | Not eligible for this method. A third-party receiver app may work: see the [original repo](https://github.com/riazosama/headunit-carplay#android-11-units-no-stock-receiver) |
| Everything passes except the chip (no `10` or `11`) | No Apple chip | Not eligible. Use a CarPlay adapter |

**CarPlay adapter (dongle) for Android head units:** a USB dongle that carries its own Apple chip,
plus an app on the panel (often "AutoKit"). It works on most panels that can install apps,
including locked ones. Check that the seller lists your Android version, and buy with returns.

Tested on a BWIC "A100" (AC8257, Android 9). Other units with the same board may differ, so
always run both stages.

> **Use at your own risk.** Back up first (step 4). Every change here can be undone, and nothing
> touches `/vendor` or `/system`. Not affiliated with Apple. CarPlay is a trademark of Apple Inc.

## What you need

- The head unit and a Windows, macOS or Linux computer **on the same Wi-Fi**
- **ADB** (Android platform-tools)
  - Windows: `winget install Google.PlatformTools`
  - macOS: `brew install android-platform-tools`
  - Linux: `sudo apt install adb`
- The app: download **CarPlay.apk** from this repo's **Releases** page, or build it (see "Build the app")
- An iPhone and a **data** USB cable. Some cables only charge, and those won't work.

## Easiest way: let Claude do it

[Claude Code](https://claude.com/claude-code) can run this whole guide for you: it checks
eligibility, backs up, makes each change after asking you, and troubleshoots if something goes wrong.
This repo includes a `CLAUDE.md` that tells Claude how to do it safely.

### 1. Install Claude Code

Get it from **https://claude.com/claude-code**. Use the desktop app (Code tab) or the terminal
version, then sign in with your Claude account.

### 2. Get this repo onto your computer

- **Without Git:** on this page click **Code → Download ZIP**, then unzip it (for example to `Documents\carplay-autochips-ac8257`).
- **With Git:**
  ```bash
  git clone https://github.com/ibii4466/carplay-autochips-ac8257.git
  ```

### 3. Open the folder in Claude Code

- **Desktop app:** start a new session and choose the unzipped/cloned folder as the project folder.
- **Terminal:** `cd carplay-autochips-ac8257`, then run `claude`.

Opening this folder is what makes Claude read `CLAUDE.md` and follow the guide.

### 4. Prepare the head unit

Do step 1 of the guide below (Developer options → USB debugging on, same Wi-Fi as your computer)
and note the unit's IP address.

### 5. What to ask Claude

Copy one of these and replace the IP with yours:

| You want to | Ask Claude |
|---|---|
| Check if your panel can be unlocked | *Check if my head unit is eligible for CarPlay. Its IP is 192.168.1.50.* |
| Set everything up | *Enable CarPlay on my head unit using this repo's guide. Its IP is 192.168.1.50 and my car is right-hand drive.* |
| Fix a problem | *CarPlay isn't connecting on my head unit (IP 192.168.1.50). Please troubleshoot using the guide.* |
| Undo everything | *Undo all the CarPlay changes on my head unit (IP 192.168.1.50) and restore the backup.* |

Claude will install ADB if it's missing, show you each change before making it, and wait for your OK.
When it's finished, turn **USB debugging** off again.

## Step-by-step

### 1. Turn on USB debugging (on the unit, while parked)

1. Settings → System → About → tap **Build number** 7 times.
2. Settings → System → (Advanced) → **Developer options** → turn on **USB debugging**.
   Android 9 has no "Wireless debugging" switch. That's normal: ADB still listens on Wi-Fi port 5555.
3. Join the same Wi-Fi as your computer. Note the unit's **IP address** (Settings → Network & internet → Wi-Fi → your network).

### 2. Connect

```bash
adb connect <UNIT-IP>:5555
adb root
adb connect <UNIT-IP>:5555
```
Accept the "Allow USB debugging?" prompt on the unit if one appears.

### 3. Check that your unit is eligible (read-only, same as "Is my panel eligible?" stage 2)

```bash
adb shell id -u                                  # must print 0 (root)
adb shell getprop ro.board.platform              # ac8257
adb shell getprop ro.build.version.release       # 9
adb shell "pm list packages | grep -i carplay"   # must list com.autochips.carplay
adb shell "service list | grep carplay_manager"  # must exist
```
Find the Apple chip. It sleeps and ignores the first probe, so the command probes 5 times, and **one answer counts**:
```bash
adb shell "for i in 1 2 3 4 5; do i2cdetect -y -r 6 0x10 0x11 | grep '^10:'; done"
```
- The chip answers at `10` (0x10) → its decimal address is **16** (the usual case)
- It answers at `11` (0x11) → its decimal address is **17**
- No answer at either address → no Apple chip. This method can't work on this unit.

### 4. Back up

```bash
mkdir backup
adb shell getprop > backup/getprop.txt
adb shell settings list global > backup/settings-global.txt
adb shell settings list secure > backup/settings-secure.txt
adb shell pm list packages > backup/packages.txt
```
Write down the current `persist.carplay.i2c.slave_addr` value from `getprop.txt`. You'll need it to undo.
**Don't share the backup files.** They identify your unit.

### 5. Enable CarPlay

```bash
adb shell setprop persist.carplay.i2c.slave_addr 16             # the address you found in step 3
adb shell settings put global carplay_on 1
adb shell settings put secure carplay_on 1                       # the manager reads this one at boot
adb shell service call carplay_manager 3 s16 com.android.shell   # actually enables it
```
Check it worked:
```bash
adb shell "dumpsys carplay_manager | head -6"                    # enabled: true, state: ON
```
`carplay_on=1` alone is **not** enough. Without the `service call`, the manager says "Carplay never enabled".

### 6. Install the CarPlay screen app

```bash
adb install CarPlay.apk
adb shell pm grant app.carplayscreen android.permission.READ_LOGS               # "Show log" on the troubleshooting screen
adb shell pm grant app.carplayscreen android.permission.ACCESS_FINE_LOCATION    # night mode
adb shell pm grant app.carplayscreen android.permission.WRITE_EXTERNAL_STORAGE  # "Save report"
```

### 7. Right-hand-drive cars only

The unit defaults to left-hand drive. Switch it **while CarPlay is disabled**, or the service saves
its old value over your change when it stops:
```bash
adb shell "service call carplay_manager 5 s16 com.android.shell; sleep 5; sed -i 's/right-hand-drive=\"0\"/right-hand-drive=\"1\"/' /data/vendor/carplay/carplayaccessoryinfo.xml; service call carplay_manager 3 s16 com.android.shell; sleep 8; grep -o 'right-hand-drive=\"[01]\"' /data/vendor/carplay/carplayaccessoryinfo.xml"
```
It should print `right-hand-drive="1"`.

### 8. Plug in the iPhone

1. **Find the right USB port.** Only the port wired straight to the board's OTG controller can do
   the USB "role switch" that CarPlay needs. On the tested unit it's the one labelled **USB/fast charging**.
   A port behind a USB hub can't run CarPlay.
   To check: plug the iPhone in and run `adb shell lsusb`. The iPhone (`05ac:...`) should be on **Bus 001**.
2. Unlock the iPhone and tap **Allow** if it asks.
3. CarPlay opens within about 20 seconds. If it doesn't, tap the **CarPlay** app icon.

### 9. Finish

Turn **USB debugging off** (Developer options). It doesn't affect CarPlay, but while it's on,
anyone on the same Wi-Fi can get a root shell on the unit.

## Everyday use

- Start the car, plug in the iPhone, and tap **CarPlay** if it doesn't open by itself.
  Turning the car off puts the unit into a "quick boot" sleep that stops the app, so one tap is often needed after starting.
- If CarPlay doesn't connect, the CarPlay screen tells you what's wrong and what to do.

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| iPhone charges but is never detected | After a cable glitch mid-session, the iPhone stays stuck in CarPlay's swapped USB role | **Plug the iPhone into the other USB port for 5 seconds, then back into the CarPlay port** |
| iPhone detected, but only music/iPod mode | Wrong USB port (behind a hub) | Use the OTG port (step 8) |
| "Carplay never enabled" | `carplay_on` alone doesn't enable it | Step 5's `service call` |
| Doesn't open after starting the car | Quick boot stops the app | Tap the CarPlay icon |
| Anything else stuck | | **Restart unit** on the troubleshooting screen |
| Phone charges with one cable but not another | Charge-only cable | Use a data cable |

Things that make it **worse**, so don't do them: restarting the unit's iAP service by hand
(`vendor.autochips.hardware.iap@1.0-service`), or "resetting" USB through `usb_daemon`.

## Undo

```bash
adb shell service call carplay_manager 5 s16 com.android.shell
adb shell settings put secure carplay_on 0
adb shell settings delete global carplay_on
adb shell setprop persist.carplay.i2c.slave_addr <your original value>
adb uninstall app.carplayscreen
```

## Build the app

The app is plain Java built with Android SDK tools, with no Gradle. You need JDK 17 and an Android SDK
with build-tools and one platform (Android 9 / API 28 is fine).

- macOS/Linux: `ANDROID_HOME=/path/to/sdk ./app/build.sh` → `app/CarPlay.apk`
- Windows (Git Bash): `bash app/build-windows.sh` → `app/CarPlay-media.apk`

`app/stubs/` are compile-only stand-ins for the unit's `com.autochips.carplay` classes. The real ones
are on the head unit. Sign with your own debug key. Never commit a keystore.

## How it works

- The unit's CarPlay service (`com.autochips.carplay`) and Apple chip do the CarPlay protocol and authentication.
  The firmware just ships with it off, the chip address set wrong, and the on-screen app missing.
- `app.carplayscreen` draws the CarPlay video on a full-screen surface and sends touches back.
  It also takes the Android media session while connected, so steering-wheel next/previous go to
  the iPhone (`CarplayManager.updateMedia`, with a release after each press).
- Night mode uses `CarplayManager.setNightMode` with the sun's position at the last GPS fix.
- The **Restart unit** button sets `sys.powerctl=reboot`. This works because these units run SELinux in permissive mode.

## Credits and license

- Original research and guide: [riazosama/headunit-carplay](https://github.com/riazosama/headunit-carplay) by Osama Riaz
- MIT License: see [LICENSE](LICENSE). It keeps the original copyright notice.
