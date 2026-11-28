package app.carplayscreen;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** The last 20 CarPlay connects and disconnects, newest first, for the troubleshooting screen. */
final class History {
    private static final int MAX = 20;

    static void add(Context context, String event) {
        SharedPreferences p = context.getSharedPreferences("history", Context.MODE_PRIVATE);
        String line = new SimpleDateFormat("dd MMM HH:mm:ss", Locale.US).format(new Date()) + "  " + event;
        String old = p.getString("lines", "");
        StringBuilder all = new StringBuilder(line);
        String[] lines = old.isEmpty() ? new String[0] : old.split("\n");
        for (int i = 0; i < lines.length && i < MAX - 1; i++) all.append('\n').append(lines[i]);
        p.edit().putString("lines", all.toString()).apply();
    }

    static String get(Context context) {
        return context.getSharedPreferences("history", Context.MODE_PRIVATE).getString("lines", "");
    }
}
