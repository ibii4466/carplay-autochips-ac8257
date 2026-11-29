# Turn on Apple CarPlay in your Android head unit

Some cheap Android car screens (head units) **already have Apple CarPlay inside**, switched off
at the factory. This guide turns it on. No dongle and no new hardware.

![CarPlay running on the head unit](docs/images/carplay-home.png)

**What you get:** CarPlay on the car screen, touch, sound through the car speakers, steering-wheel
next/previous, night mode, and a help screen that tells you what to do when something goes wrong.

**How long it takes:** about 20 minutes. **Difficulty:** easy with Claude. You copy, paste and say yes.

![The 4 steps](docs/images/steps.svg)

> **Before you start:** this only works on certain head units (check below). Everything can be
> undone. You do this at your own risk. Not made by or connected to Apple.

---

## Step 1: Check that your head unit can do it (1 minute)

On the head unit, open **Settings → System → About** and look at two things:

| Look at | You want to see | If you see this instead, stop |
|---|---|---|
| **Android version** | **9** | 10, 11, 12, 13 or higher |
| **Build number** (long text) | contains **8257** | contains QCM, SM, ums, sp or T3 |

Now tap **Build number 7 times**. You want the message **"You are now a developer!"**.
If nothing happens except a popup with the build text, your head unit is locked, so stop here.

All three good? Carry on. Claude does a full check in step 4, before changing anything.

> **Not eligible?** Buy a **"CarPlay adapter for Android head units"** (a USB dongle with an app
> such as AutoKit). It works on most other screens.

---

## Step 2: Turn on USB debugging (on the head unit, while parked)

1. Go to **Settings → System → Developer options**. On some units it's under **System → Advanced**.
2. Turn on **USB debugging**. Press **OK** if it asks.
3. Connect the head unit to your **home Wi-Fi**, the same one your computer uses.
4. Find the head unit's **IP address**: **Settings → Network & internet → Wi-Fi →** tap your network.
   It looks like `192.168.1.50`. **Write it down.**

There's no "Wireless debugging" switch on Android 9. That's normal, and you don't need it.

---

## Step 3: Get Claude and this guide on your computer

1. **Install Claude Code:** go to **https://claude.com/claude-code**, install the desktop app, and sign in.
2. **Download this guide:** at the top of this page click the green **Code** button →
   **Download ZIP**. Unzip it, for example into your **Documents** folder.
3. **Open it in Claude:** start a new session in the Claude desktop app (Code tab) and choose the
   unzipped folder **`carplay-autochips-ac8257`** as the project folder.

Opening this folder matters. It contains instructions (`CLAUDE.md`) that tell Claude exactly how to do this safely.

---

## Step 4: Ask Claude to do it

Type this into Claude. Use **your** IP address, and say **right** or **left**-hand drive:

```
Enable CarPlay on my head unit using this guide. Its IP is 192.168.1.50 and my car is right-hand drive.
```

What happens next:
1. Claude installs the small tool it needs (ADB) if your computer doesn't have it. Say **yes**.
2. Claude **checks your head unit** and tells you whether it's eligible. Nothing is changed yet.
3. Claude **backs up** your settings.
4. Claude **shows you the changes** and waits. Say **yes**.
5. Claude switches CarPlay on and installs the CarPlay app.

If the head unit shows **"Allow USB debugging?"**, tick **Always allow** and press **OK**.

Already did this before and CarPlay stopped working? Ask the same thing again. It's safe to repeat,
and Claude only changes what's missing.

---

## Step 5: Plug in your iPhone

1. Use a **data cable**. An original Apple cable is best, because some cheap cables only charge.
2. Plug the iPhone into the **right USB port**. Many units have two. On the tested unit it's the one
   labelled **"USB / fast charging"**. The other port **can't** run CarPlay. Claude can tell you which port is which.
3. **Unlock** the iPhone and tap **Allow** if it asks about CarPlay.
4. CarPlay opens by itself within about 20 seconds. If not, tap the **CarPlay** icon on the head unit.

**Done!** Now turn **USB debugging off** again (Settings → System → Developer options). CarPlay
doesn't need it, and leaving it on lets anyone on your Wi-Fi control the head unit.

---

## Using CarPlay every day

- **Start the car → plug in the iPhone → tap the CarPlay icon** if it doesn't open by itself.
  The head unit "sleeps" when the car is off and closes the app, so one tap is often needed.
  The head unit also switches CarPlay off while it sleeps and sometimes forgets to switch it back on.
  The CarPlay app (v1.1 and later) switches it back on by itself, so just give it a few seconds.
- **Steering wheel:** next/previous change the song, and volume works as normal.
- **Night mode:** CarPlay turns dark after sunset by itself.
- **"Home" icon in CarPlay:** takes you back to the head unit's own screens.
- **If CarPlay doesn't connect,** the CarPlay screen says what's wrong and what to do. It has buttons for:

| Button | What it does |
|---|---|
| **Checks & history** | A self-test, plus a list of recent connects and disconnects |
| **Show log** | Technical details, useful to photograph and send to whoever is helping you |
| **Save report** | Saves everything to a file in the **Download** folder and opens a "send" menu |
| **Restart unit** | Restarts the head unit (its menus have no restart option) |
| **Developer options** | Opens the screen where USB debugging is switched on or off |

---

## Problems and fixes

**The most useful fixes:**
1. **Use the latest CarPlay.apk** from [Releases](../../releases). It fixes the most common problem
   by itself (CarPlay left switched off after the car sleeps).
2. **iPhone charges but CarPlay never starts:** plug the iPhone into the **other** USB port for
   **5 seconds**, then back into the CarPlay port.
3. **Anything else stuck:** open the CarPlay app and tap **Restart unit**.

**Known head unit bug (firmware, can't be fixed by this guide):** sometimes the head unit
**restarts by itself right after you plug the iPhone in**. This is a crash in the head unit's own USB
software, which happens when the iPhone is switched into CarPlay mode while the USB port is still
setting the phone up. The same bug causes "iPhone charges but nothing happens". It's harmless: wait for
the restart, and CarPlay comes back. To make it rarer, use a **short, good cable** (original Apple or
MFi) and plug it in **firmly in one go**. If it happens often, ask the seller for a firmware update
and tell them: *kernel crash in `roleswicth_cmd_store` / `usb_control_msg` when an iPhone is plugged in*.

### While checking or setting up

| Problem | Why | Fix |
|---|---|---|
| Tapping Build number does nothing except a popup | The head unit is locked | Not eligible. Use a CarPlay adapter |
| Can't find Developer options | It's hidden | Tap Build number 7 times first. Look under System → Advanced |
| Claude: "connection refused" | USB debugging is off | Turn it on (step 2) |
| Claude: "connection timed out" | Wrong IP, different Wi-Fi, or the screen is asleep | Check the IP again, use the same Wi-Fi, and keep the car on |
| Claude: "unauthorized" | The prompt on the head unit wasn't accepted | Tick **Always allow**, press **OK** |
| Claude: root not allowed (`adb root` fails) | Locked head unit | Not eligible. Use a CarPlay adapter |
| Claude: no Apple chip found | Some units don't have one | Not eligible. Use a CarPlay adapter |
| Claude: `com.autochips.carplay` missing | Usually an Android 11 version of the unit | Not eligible for this method. See the [original project](https://github.com/riazosama/headunit-carplay#android-11-units-no-stock-receiver) |
| Windows: `adb` or `gh` "is not recognized" | The terminal was opened before installing | Close the terminal and open a new one |
| Windows: download/clone fails with "too long" | Folder path too long | Unzip into a short folder, like `C:\carplay` |
| App install fails: `INSTALL_FAILED_VERIFICATION_FAILURE` | Google Play Protect couldn't finish its scan (often a slow internet connection) | Just install again. It usually works the second time |
| Claude: "device offline" | The head unit went to sleep, restarted, or left the Wi-Fi | Keep the car on and the screen awake, then reconnect. Check the IP, it can change |

### When using CarPlay

| Problem | Why | Fix |
|---|---|---|
| iPhone charges but nothing happens | The head unit's USB bug (see above) left the iPhone stuck, or it's a charge-only cable | **Other USB port for 5 seconds, then back**. Try an original Apple cable. Unlock the iPhone |
| "iPhone detected. Starting CarPlay..." but nothing starts | The head unit switched CarPlay off while sleeping and didn't switch it back on | Update to the latest **CarPlay.apk**, which switches it back on by itself. Older app: ask Claude *"CarPlay is switched off, switch it back on"* |
| Head unit restarts by itself when you plug in the iPhone | Firmware bug in the head unit (see above) | Wait for it to start again. Short good cable, plugged in firmly. Ask the seller for a firmware update |
| CarPlay stopped working and the CarPlay app is gone from the head unit | The head unit was reset (by a firmware update or a factory reset) | Do step 4 again. The backup and all the steps are safe to repeat |
| Only music/iPod mode, no CarPlay | iPhone is in the wrong USB port | Use the CarPlay port (step 5) |
| CarPlay doesn't open after starting the car | The head unit's sleep closed the app | Tap the **CarPlay** icon |
| Black screen when CarPlay opens | The video wasn't ready yet | Wait 3 seconds. If it's still black, press Home and tap CarPlay again |
| CarPlay keeps disconnecting | Loose or long cable, or a worn USB socket | Short good cable, plugged in firmly. Or a wireless CarPlay adapter, which keeps the cable fixed |
| "CarPlay is not connected", stuck | The head unit's USB got stuck | **Restart unit** button, or turn the car off for 30 s |
| Dock (app bar) on the wrong side | Drive side setting | Ask Claude: *"Switch CarPlay to right-hand drive"* (or left) |
| Steering-wheel skip changes the radio instead | The CarPlay app hasn't started yet this trip | Open the CarPlay app once |
| Songs pause by themselves, or skip fast-forwards | Old version of the app | Install the latest **CarPlay.apk** from Releases |
| No sound | The head unit's source or volume | Turn the volume up. Restart the unit |
| Asks to "Trust" every time | iPhone setting | iPhone: **Settings → General → CarPlay** → choose the car |
| CarPlay doesn't appear at all on the iPhone | CarPlay is restricted | iPhone: **Settings → Screen Time → Content & Privacy → Allowed Apps → CarPlay** on |

**Still stuck?** Tap **Save report** and ask Claude, or open an **Issue** on this page with the report attached.
Remove anything personal (phone name, location) first.

---

## Undo everything

Ask Claude:
```
Undo all the CarPlay changes on my head unit (IP 192.168.1.50) and restore the backup.
```

<details>
<summary><b>Manual setup without Claude (for advanced users)</b></summary>

You need ADB: Windows `winget install Google.PlatformTools`, macOS `brew install android-platform-tools`, Linux `sudo apt install adb`.

**Connect:**
```bash
adb connect <IP>:5555
adb root
adb connect <IP>:5555
```

**Check (read-only). All must pass:**

| Check | Command | Must show |
|---|---|---|
| Root | `adb shell id -u` | `0` |
| Chip platform | `adb shell getprop ro.board.platform` | `ac8257` |
| Android | `adb shell getprop ro.build.version.release` | `9` |
| CarPlay receiver | `adb shell "pm list packages \| grep -i carplay"` | `package:com.autochips.carplay` |
| CarPlay manager | `adb shell "service list \| grep carplay_manager"` | a line |
| Apple chip | `adb shell "for i in 1 2 3 4 5; do i2cdetect -y -r 6 0x10 0x11 \| grep '^10:'; done"` | `10` (→ address 16) or `11` (→ 17) at least once |

**Back up:**
```bash
mkdir backup
adb shell getprop > backup/getprop.txt
adb shell settings list global > backup/settings-global.txt
adb shell settings list secure > backup/settings-secure.txt
```

**Enable** (use the chip address you found):
```bash
adb shell setprop persist.carplay.i2c.slave_addr 16
adb shell settings put global carplay_on 1
adb shell settings put secure carplay_on 1
adb shell service call carplay_manager 3 s16 com.android.shell
adb shell "dumpsys carplay_manager | head -6"     # enabled: true, state: ON
```

**Install the app** (download CarPlay.apk from Releases):
```bash
adb install -r CarPlay.apk      # INSTALL_FAILED_VERIFICATION_FAILURE: Play Protect, just run it again
adb shell pm grant app.carplayscreen android.permission.READ_LOGS
adb shell pm grant app.carplayscreen android.permission.ACCESS_FINE_LOCATION
adb shell pm grant app.carplayscreen android.permission.WRITE_EXTERNAL_STORAGE
```

**Right-hand drive.** Change it only while CarPlay is off, or it gets overwritten:
```bash
adb shell "service call carplay_manager 5 s16 com.android.shell; sleep 5; sed -i 's/right-hand-drive=\"0\"/right-hand-drive=\"1\"/' /data/vendor/carplay/carplayaccessoryinfo.xml; service call carplay_manager 3 s16 com.android.shell"
```

**Which USB port:** plug the iPhone in and run `adb shell lsusb`. The CarPlay port shows the iPhone
(`05ac:...`) on **Bus 001**. A port behind a hub (`1a40:0101`) can't do CarPlay.

**Troubleshooting (read-only):**

| Check | Command | What it means |
|---|---|---|
| CarPlay switched on? | `adb shell "dumpsys carplay_manager \| head -12"` | `enabled: false` with `Disabled due to QUICKBOOT` = switched off by the car's sleep. App v1.1 fixes it, or run the `service call carplay_manager 3` line above |
| iPhone authenticated? | `adb logcat -d \| grep Authentificate` | `Authentificate Success` = cable, port and Apple chip are fine |
| CarPlay screen started? | `adb logcat -d \| grep "Screen stream started"` | present = the CarPlay session came up |
| Why did it restart? | `adb shell getprop sys.boot.reason` | `kernel_panic` = the USB firmware bug. Details: `adb shell cat /sys/fs/pstore/console-ramoops` (look for `roleswicth_cmd_store`) |

The many `avc: denied ... p.carplayscreen` lines in the log are harmless (SELinux is permissive on these units).

**Undo:**
```bash
adb shell service call carplay_manager 5 s16 com.android.shell
adb shell settings put secure carplay_on 0
adb shell settings delete global carplay_on
adb shell setprop persist.carplay.i2c.slave_addr <original value from backup/getprop.txt>
adb uninstall app.carplayscreen
```

**Never** edit `/vendor` or `/system`. That can brick the head unit. Don't restart
`vendor.autochips.hardware.iap@1.0-service` by hand, because it stays broken until a reboot.
</details>

<details>
<summary><b>Build the app yourself (for developers)</b></summary>

Plain Java with Android SDK tools, no Gradle. Needs JDK 17 and an Android SDK with build-tools and one platform (API 28 is fine).

- macOS/Linux: `ANDROID_HOME=/path/to/sdk ./app/build.sh` → `app/CarPlay.apk`
- Windows (Git Bash): `bash app/build-windows.sh` → `app/CarPlay-media.apk`

`app/stubs/` are compile-only stand-ins for the head unit's `com.autochips.carplay` classes.
Sign with your own debug key, and never commit a keystore.
</details>

<details>
<summary><b>How it works</b></summary>

- The head unit's own CarPlay service and its genuine Apple chip do CarPlay and Apple's authentication.
  The factory left CarPlay switched off, the chip address set wrong, and the on-screen app missing.
- The **CarPlay app** (`app.carplayscreen`) shows the CarPlay video and sends your touches back.
  It also catches steering-wheel next/previous and passes them to the iPhone.
- Night mode uses the sun's position at the car's GPS location. **Restart unit** works because
  these head units allow apps to request a reboot.
- The head unit switches CarPlay off for every sleep (car off) and doesn't always switch it back on.
  The app calls `CarplayManager.enable()` when the car starts, after a reboot, and while its screen is
  open without a phone, so CarPlay is always on when you need it.
- Tested on a BWIC "A100" (Autochips AC8257, Android 9).
</details>

---

## Credits

- Original research and guide: [riazosama/headunit-carplay](https://github.com/riazosama/headunit-carplay) by Osama Riaz
- License: MIT (see [LICENSE](LICENSE))
- CarPlay is a trademark of Apple Inc. This project isn't affiliated with Apple.
