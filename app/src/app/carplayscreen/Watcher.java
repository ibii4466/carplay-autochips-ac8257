package app.carplayscreen;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import com.autochips.carplay.CarplayAppState;
import com.autochips.carplay.CarplayAudioInfo;
import com.autochips.carplay.CarplayCall;
import com.autochips.carplay.CarplayDevice;
import com.autochips.carplay.CarplayManager;
import com.autochips.carplay.CarplayResourceState;
import java.util.List;

/**
 * Stays running so the CarPlay screen opens when the iPhone connects. The unit's service only
 * auto-starts system apps, so a normal app has to listen for itself.
 */
public class Watcher extends Service implements CarplayManager.CarplayCallback {
    private static final String TAG = "CarPlayScreen";
    private static final String EXTRA_POWER_ON = "power_on";
    private static final int CONNECTION_STATE_DISCONNECTED = 0, CONNECTION_STATE_CONNECTED = 2; // CarplayCommon
    /** Label of CarPlay's car icon (goes back to the unit's own screens); the firmware says "ATC Car". */
    private static final String OEM_ICON_LABEL = "Home";
    private static final int ENTITY_CONTROLLER = 1; // CarplayCommon: the iPhone owns the screen
    // CarplayCommon media buttons, sent to the iPhone with updateMedia()
    private static final int MEDIA_NONE = 0, MEDIA_NEXT = 4, MEDIA_PREV = 5;

    private CarplayManager cp;
    private MediaSession session;
    private final Handler handler = new Handler();

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("carplay", "CarPlay", NotificationManager.IMPORTANCE_MIN));
        startForeground(1, new Notification.Builder(this, "carplay")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("CarPlay ready")
                .build());
        cp = CarplayManager.getDefaultManager();
        // the manager re-registers this by itself whenever the CarPlay service restarts
        int result = cp == null ? -1 : cp.registerCallback(this, null);
        Log.i(TAG, "registerCallback -> " + result);
        // takes effect from the next CarPlay session
        if (cp != null) Log.i(TAG, "setOemIconLabel -> " + cp.setOemIconLabel(OEM_ICON_LABEL));

        // Steering-wheel keys arrive as MEDIA_NEXT/PREVIOUS key events and Android hands them to
        // the media session of whoever played audio last. Hold a session while CarPlay is
        // connected and pass the buttons on to the iPhone.
        session = new MediaSession(this, "CarPlay");
        session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS | MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
        session.setCallback(new MediaSession.Callback() {
            @Override public void onSkipToNext() { media(MEDIA_NEXT); }
            @Override public void onSkipToPrevious() { media(MEDIA_PREV); }
            // play/pause are not forwarded: the unit sends pause to the media session when it
            // switches audio sources, and passing that on would pause the iPhone
        });
        session.setPlaybackState(new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS)
                .setState(PlaybackState.STATE_PLAYING, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f)
                .build());
        ensureEnabled(cp);
        // The boot broadcast reaches this app ~45 s after boot, often after the iPhone has already
        // connected, so the connected callback was missed: open CarPlay now if a phone is there.
        List<?> devices = cp == null ? null : cp.getConnectedDevices();
        if (devices != null && !devices.isEmpty()) {
            show();
            claimMediaButtons();
        }
    }

    /** A short press: updateMedia() reports the button as held until MEDIA_NONE releases it. */
    private void media(int button) {
        if (cp == null) return;
        Log.i(TAG, "updateMedia(" + button + ") -> " + cp.updateMedia(button));
        handler.postDelayed(new Runnable() {
            @Override public void run() { cp.updateMedia(MEDIA_NONE); }
        }, 100);
    }

    /**
     * Makes this app the media-button target. Since Android 8 that is the session of the app that
     * most recently started audio; CarPlay's own audio plays from the system CarPlay service, so
     * play half a second of silence to put this app first.
     */
    private void claimMediaButtons() {
        session.setActive(true);
        int rate = 44100;
        final AudioTrack silence = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(rate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(rate) // 0.5 s of 16-bit mono
                .build();
        silence.write(new byte[rate], 0, rate);
        silence.play();
        handler.postDelayed(new Runnable() {
            @Override public void run() { silence.stop(); silence.release(); }
        }, 600);
        Log.i(TAG, "claimed media buttons");
        // every path that finds a connected phone comes through here
        lastNight = null;
        handler.removeCallbacks(nightUpdater);
        handler.postDelayed(nightUpdater, 3000); // the session isn't ready for it straight away
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getBooleanExtra(EXTRA_POWER_ON, false)) {
            // the iPhone reconnects a few seconds after the unit wakes; catch it if the
            // connected callback came before this service was listening
            opened = false;
            for (long delay : new long[] {2000, 6000, 12000, 20000}) {
                handler.postDelayed(new Runnable() {
                    @Override public void run() {
                        ensureEnabled(cp);
                        openIfConnected();
                    }
                }, delay);
            }
        }
        return START_STICKY;
    }

    private boolean opened;

    private void openIfConnected() {
        List<?> devices = cp == null ? null : cp.getConnectedDevices();
        if (opened || devices == null || devices.isEmpty()) return;
        opened = true;
        show();
        claimMediaButtons();
    }

    /**
     * Switches CarPlay back on if it's off. The unit switches it off for every quick boot (car off)
     * and doesn't always switch it back on at power-on; the iPhone then authenticates but only
     * gets music mode (seen 2026-11-29). Only called while the unit is awake, so it doesn't fight
     * the quick-boot switch-off.
     */
    static void ensureEnabled(CarplayManager cp) {
        try {
            if (cp != null && !cp.isEnabled()) Log.i(TAG, "CarPlay was off, enable -> " + cp.enable());
        } catch (RuntimeException e) {
            Log.w(TAG, "enable failed", e); // CarPlay service restarting
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void show() {
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP));
    }

    @Override
    public void onConnectionStateChanged(CarplayDevice device, int state) {
        Log.i(TAG, "connection state " + state);
        if (state == CONNECTION_STATE_CONNECTED) {
            History.add(this, "Connected: " + name(device));
            show();
            claimMediaButtons();
        } else {
            session.setActive(false); // the radio and other sources get the buttons back
            if (state == CONNECTION_STATE_DISCONNECTED) {
                History.add(this, "Disconnected: " + name(device));
                handler.removeCallbacks(nightUpdater);
            }
        }
    }

    private static String name(CarplayDevice device) {
        try {
            String n = device == null ? null : device.getName();
            return n == null || n.trim().isEmpty() ? "iPhone" : n.trim();
        } catch (RuntimeException e) {
            return "iPhone";
        }
    }

    private Boolean lastNight;

    /** Dark CarPlay after sunset; re-checked every 5 minutes while connected. */
    private final Runnable nightUpdater = new Runnable() {
        @Override public void run() {
            boolean night = NightMode.isNight(Watcher.this);
            if (cp != null && !Boolean.valueOf(night).equals(lastNight)) {
                int r = cp.setNightMode(night);
                Log.i(TAG, "setNightMode(" + night + ") -> " + r);
                if (r == 0) lastNight = night;
            }
            handler.postDelayed(this, lastNight == null ? 5000 : 5 * 60 * 1000);
        }
    };

    @Override
    public void onResourceStateChanged(CarplayResourceState state) {
        Log.i(TAG, "main screen owner " + state.getMainScreen());
        if (state.getMainScreen() == ENTITY_CONTROLLER) show();
    }

    @Override
    public void onRequestAccessoryUI(int url) {
        Log.i(TAG, "iPhone asked for the car's own UI");
        // the user tapped the car icon inside CarPlay: go back to the unit's home screen
        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @Override public void onAppStateChanged(CarplayAppState state) {}
    @Override public void onAudioInfo(int streamId, int audioType, CarplayAudioInfo info) {}
    @Override public void onCallStateChanged(CarplayCall call) {}
    @Override public void onEnableStateChanged(int prevState, int newState) {}
    // Don't claim the buttons again when iPhone audio starts: the silent track makes the unit's
    // CarPlay service take the audio back from the iPhone, which pauses the song.
    @Override public void onStreamStateChanged(int streamId, int audioType, int streamState) {}

    public static class Boot extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            context.startForegroundService(new Intent(context, Watcher.class).putExtra(EXTRA_POWER_ON, true));
        }
    }
}
