package app.carplayscreen;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import com.autochips.carplay.CarplayManager;
import java.util.List;

/** Full-screen surface the unit's CarPlay service renders the iPhone's video into. */
public class MainActivity extends Activity implements SurfaceHolder.Callback, View.OnTouchListener {
    private static final int URL_ID_EMPTY = 1; // CarplayCommon.URL_ID_EMPTY: bring up CarPlay's last screen

    private CarplayManager cp;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        startForegroundService(new Intent(this, Watcher.class));
        cp = CarplayManager.getDefaultManager();
        SurfaceView view = new SurfaceView(this);
        view.getHolder().addCallback(this);
        videoHolder = view.getHolder();
        view.setOnTouchListener(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(view);
        root.addView(noPhonePanel());
        setContentView(root);
    }

    private LinearLayout noPhone;
    private TextView status, log;
    private ScrollView logScroll;
    private final Handler handler = new Handler();

    /** Troubleshooting screen shown while no iPhone is connected: live checks, fixes and the log. */
    private View noPhonePanel() {
        noPhone = new LinearLayout(this);
        noPhone.setOrientation(LinearLayout.VERTICAL);
        noPhone.setBackgroundColor(Color.BLACK);
        noPhone.setPadding(40, 30, 40, 20);
        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(17);
        LinearLayout buttons = new LinearLayout(this);
        buttons.addView(button("Checks & history", new Runnable() {
            @Override public void run() { showLog = false; showDetails(); }
        }));
        buttons.addView(button("Show log", new Runnable() {
            @Override public void run() { showLog = true; showDetails(); }
        }));
        buttons.addView(button("Save report", new Runnable() {
            @Override public void run() { saveReport(); }
        }));
        buttons.addView(button("Restart unit", new Runnable() {
            @Override public void run() { confirmRestart(); }
        }));
        buttons.addView(button("Developer options", new Runnable() {
            @Override public void run() {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
            }
        }));
        log = new TextView(this);
        log.setTextColor(Color.LTGRAY);
        log.setTextSize(13);
        log.setTypeface(Typeface.MONOSPACE);
        logScroll = new ScrollView(this);
        logScroll.addView(log);
        noPhone.addView(status);
        noPhone.addView(buttons);
        noPhone.addView(logScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        noPhone.setVisibility(View.GONE);
        return noPhone;
    }

    private Button button(String text, final Runnable onClick) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onClick.run(); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(0, 8, 16, 8);
        b.setLayoutParams(lp);
        return b;
    }

    private boolean showLog;

    /** Below the buttons: the self-test and connection history, or the unit's CarPlay log. */
    private void showDetails() {
        log.setText(showLog ? readLog() : checks() + "\nConnection history:\n" + orNone(History.get(this)));
        if (showLog) logScroll.post(new Runnable() {
            @Override public void run() { logScroll.fullScroll(View.FOCUS_DOWN); }
        });
    }

    private static String orNone(String s) {
        return s.isEmpty() ? "  (none yet)\n" : s.replaceAll("(?m)^", "  ") + "\n";
    }

    /** One line per thing CarPlay needs, read straight from the unit. */
    private String checks() {
        StringBuilder s = new StringBuilder("Checks:\n");
        boolean enabled = false;
        try { enabled = cp != null && cp.isEnabled(); } catch (RuntimeException e) { /* service down */ }
        s.append(enabled ? "  [OK] CarPlay switched on\n" : "  [X]  CarPlay switched off (turn the car off and on)\n");
        String chip = sysprop("persist.carplay.i2c.slave_addr");
        s.append("16".equals(chip) ? "  [OK] Apple chip address 0x10\n"
                : "  [X]  Apple chip address is " + chip + ", expected 16\n");
        s.append("  [..] USB CarPlay link: ").append(read("/sys/carplay/carplaystatus")).append('\n');
        s.append("  [..] USB port role: ").append(read("/sys/class/dual_role_usb/dual-role-usb20/data_role")).append('\n');
        s.append(phoneOnUsb() ? "  [OK] iPhone on USB\n" : "  [..] No iPhone on USB\n");
        String info = read("/data/vendor/carplay/carplayaccessoryinfo.xml");
        s.append("  [..] Drive side: ").append(info.contains("right-hand-drive=\"1\"") ? "right-hand"
                : info.contains("right-hand-drive=\"0\"") ? "left-hand" : "unknown").append('\n');
        s.append("  [..] Night mode now: ").append(NightMode.isNight(this) ? "night (dark)" : "day").append('\n');
        boolean adb = Settings.Global.getInt(getContentResolver(), Settings.Global.ADB_ENABLED, 0) == 1;
        s.append(adb ? "  [!]  USB debugging is on: turn it off when not needed (security)\n"
                : "  [OK] USB debugging off\n");
        return s.toString();
    }

    private static String read(String path) {
        try (BufferedReader r = new BufferedReader(new java.io.FileReader(path))) {
            StringBuilder s = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) s.append(line);
            return s.toString().trim();
        } catch (Exception e) {
            return "unreadable";
        }
    }

    private static String sysprop(String name) {
        try {
            return (String) Class.forName("android.os.SystemProperties")
                    .getMethod("get", String.class).invoke(null, name);
        } catch (Exception e) {
            return "?";
        }
    }

    /** Diagnosis, checks, history and log in one text file, to send to whoever is helping. */
    private void saveReport() {
        String text = "CarPlay report " + new java.util.Date() + "\n\n" + status.getText() + "\n\n"
                + checks() + "\nConnection history:\n" + orNone(History.get(this)) + "\nLog:\n" + readLog();
        java.io.File dir = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS);
        java.io.File f = new java.io.File(dir, "carplay-report-"
                + new java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(new java.util.Date()) + ".txt");
        dir.mkdirs();
        try (java.io.FileWriter w = new java.io.FileWriter(f)) {
            w.write(text);
            log.setText("Report saved:\n  " + f.getPath() + "\n\nOpen it from the Files app, or send it with the Share button that opened.");
            try {
                startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_SUBJECT, "CarPlay report").putExtra(Intent.EXTRA_TEXT, text), "Send report"));
            } catch (Exception e) { /* no app to share with: the file is enough */ }
        } catch (Exception e) {
            log.setText("Couldn't save the report: " + e);
        }
    }

    private void confirmRestart() {
        new android.app.AlertDialog.Builder(this)
                .setMessage("Restart the head unit now? It takes about a minute.")
                .setPositiveButton("Restart", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) { restartUnit(); }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * There's no restart option in the unit's menus. init reboots when sys.powerctl is set, and
     * this unit's SELinux is permissive, so an app's request goes through.
     */
    private void restartUnit() {
        try {
            Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class)
                    .invoke(null, "sys.powerctl", "reboot");
            log.setText("Restarting...");
        } catch (Exception e) {
            log.setText("This unit doesn't let the app restart it (" + e + ").\n"
                    + "Turn the car off for 30 seconds instead.");
        }
    }

    /** The unit's own CarPlay, iAP and USB lines (READ_LOGS is granted over adb). */
    private String readLog() {
        StringBuilder out = new StringBuilder();
        try {
            Process p = Runtime.getRuntime().exec(new String[] {"logcat", "-d", "-v", "time", "-t", "3000"});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            ArrayDeque<String> last = new ArrayDeque<>();
            String line, prev = "";
            while ((line = r.readLine()) != null) {
                if (!line.matches("(?i).*(carplay|iap2|iapadmin|usbevent|usbdevicetransport|ncm|role_switch|authentificate).*")) continue;
                if (line.contains("coprocessor") || line.contains("USBDeviceModeTransport")) continue;
                String body = line.length() > 19 ? line.substring(19) : line;
                if (body.equals(prev)) continue; // the iAP service repeats the same error every 0.5 s
                prev = body;
                last.addLast(line.length() > 160 ? line.substring(0, 160) : line);
                if (last.size() > 60) last.removeFirst();
            }
            for (String l : last) out.append(l).append('\n');
        } catch (Exception e) {
            out.append("Can't read the log: ").append(e);
        }
        return out.length() == 0 ? "No CarPlay lines in the log (READ_LOGS not granted?)\n" : out.toString();
    }

    private boolean phoneOnUsb() {
        UsbManager usb = (UsbManager) getSystemService(USB_SERVICE);
        for (UsbDevice d : usb.getDeviceList().values()) if (d.getVendorId() == 0x05ac) return true;
        return false;
    }

    private final Runnable refresher = new Runnable() {
        @Override public void run() {
            // keeps running while connected too, to catch a disconnect and the reconnect after it
            if (!checkPhone() && !showLog) showDetails(); // the log stays put so it can be read or photographed
            handler.postDelayed(this, 2000);
        }
    };

    private void refresh() {
        handler.removeCallbacks(refresher);
        refresher.run();
    }

    private long phoneSeenSince;
    private SurfaceHolder videoHolder;
    private boolean wasDisconnected;

    /** Returns true when an iPhone is connected; otherwise diagnoses why not and says what to do. */
    private boolean checkPhone() {
        List<?> devices = cp == null ? null : cp.getConnectedDevices();
        boolean connected = devices != null && !devices.isEmpty();
        noPhone.setVisibility(connected ? View.GONE : View.VISIBLE);
        if (connected) {
            if (wasDisconnected) reconnected();
            wasDisconnected = false;
            return true;
        }
        wasDisconnected = true;
        Watcher.ensureEnabled(cp);
        boolean onUsb = phoneOnUsb();
        long now = System.currentTimeMillis();
        if (!onUsb) phoneSeenSince = 0;
        else if (phoneSeenSince == 0) phoneSeenSince = now;
        StringBuilder s = new StringBuilder("CarPlay is not connected\n\n");
        if (cp == null) {
            s.append("Problem: the unit's CarPlay service isn't running.\n\n")
             .append("Fix: turn the car off, wait 30 seconds, turn it on.");
        } else if (!onUsb) {
            // charging but no data: the iPhone is usually stuck in CarPlay's swapped USB role after
            // a cable glitch; a normal USB port resets it (seen 2026-11-12)
            s.append("Problem: no iPhone detected on USB.\n\n")
             .append("Fix:\n")
             .append("1. Unlock the iPhone.\n")
             .append("2. Plug it into the OTHER USB port for 5 seconds,\n")
             .append("    then back into the CarPlay port.\n")
             .append("3. Still nothing? Try a different cable (some only charge).");
        } else if (now - phoneSeenSince < 30000) {
            s.append("iPhone detected. Starting CarPlay...\n\n")
             .append("Unlock the iPhone and tap Allow if it asks.");
        } else {
            s.append("Problem: iPhone detected, but CarPlay didn't start.\n\n")
             .append("Fix:\n")
             .append("1. On the iPhone: Settings > General > CarPlay, check the car isn't blocked.\n")
             .append("2. Unplug, wait 5 seconds, plug back in.\n")
             .append("3. Still nothing? Turn the car off, wait 30 seconds, turn it on.");
        }
        status.setText(s);
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        refresh();
        if (noPhone.getVisibility() == View.VISIBLE) return;
        cp.requestDeviceUI(URL_ID_EMPTY, ""); // ask the iPhone to take the screen
        // right after connecting the iPhone isn't sending video yet and the first request leaves
        // a black screen; ask again once it is
        handler.postDelayed(requestUi, 2500);
    }

    /**
     * A phone connected while this screen stayed open. The video surface already exists, so
     * surfaceCreated won't run and the new session has nowhere to draw (black screen). Hand it
     * the surface again and ask the iPhone for the screen.
     */
    private void reconnected() {
        if (cp == null) return;
        Surface surface = videoHolder == null ? null : videoHolder.getSurface();
        if (surface != null && surface.isValid()) cp.startVideo(surface);
        cp.requestDeviceUI(URL_ID_EMPTY, "");
        handler.removeCallbacks(requestUi);
        handler.postDelayed(requestUi, 2500);
    }

    private final Runnable requestUi = new Runnable() {
        @Override public void run() { if (cp != null) cp.requestDeviceUI(URL_ID_EMPTY, ""); }
    };

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(refresher);
        handler.removeCallbacks(requestUi);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        if (cp != null) cp.startVideo(holder.getSurface());
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        if (cp != null) cp.stopVideo(true); // true = user left CarPlay, screen goes back to the unit
    }

    // ponytail: single finger only; the service API takes one point, add pinch if Maps needs it
    @Override
    public boolean onTouch(View v, MotionEvent e) {
        int action = e.getActionMasked();
        if (cp == null || action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) return true;
        boolean pressed = action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL;
        cp.updateTouchScreen(pressed, (int) e.getX(), (int) e.getY());
        return true;
    }
}
