package app.carplayscreen;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Day or night from the sun's position at the car's last GPS fix. The unit exposes no headlight
 * signal, so this stands in for it. Without a fix, night is 18:30 to 06:00 local time.
 */
final class NightMode {
    static boolean isNight(Context context) {
        Location loc = lastLocation(context);
        if (loc == null) {
            Calendar c = Calendar.getInstance();
            int minutes = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
            return minutes >= 18 * 60 + 30 || minutes < 6 * 60;
        }
        return sunElevation(loc.getLatitude(), loc.getLongitude(), System.currentTimeMillis()) < -2;
    }

    private static Location lastLocation(Context context) {
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        Location best = null;
        try {
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (SecurityException e) {
            return null;
        }
        return best;
    }

    /** Solar elevation in degrees (NOAA approximation, accurate to well under a degree). */
    static double sunElevation(double lat, double lon, long millis) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(millis);
        double hour = c.get(Calendar.HOUR_OF_DAY) + c.get(Calendar.MINUTE) / 60.0;
        double g = 2 * Math.PI / 365 * (c.get(Calendar.DAY_OF_YEAR) - 1 + (hour - 12) / 24);
        double decl = 0.006918 - 0.399912 * Math.cos(g) + 0.070257 * Math.sin(g)
                - 0.006758 * Math.cos(2 * g) + 0.000907 * Math.sin(2 * g)
                - 0.002697 * Math.cos(3 * g) + 0.00148 * Math.sin(3 * g);
        double eqTime = 229.18 * (0.000075 + 0.001868 * Math.cos(g) - 0.032077 * Math.sin(g)
                - 0.014615 * Math.cos(2 * g) - 0.040849 * Math.sin(2 * g));
        double solarMinutes = hour * 60 + eqTime + 4 * lon;
        double hourAngle = Math.toRadians(solarMinutes / 4 - 180);
        double la = Math.toRadians(lat);
        double cosZenith = Math.sin(la) * Math.sin(decl) + Math.cos(la) * Math.cos(decl) * Math.cos(hourAngle);
        return 90 - Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, cosZenith))));
    }
}
