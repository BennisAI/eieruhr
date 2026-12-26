package app.coldstart.eggtimer;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.os.PowerManager;

public class Bell extends BroadcastReceiver {
    static final String STOP = "app.coldstart.eggtimer.STOP";
    static final String CHANNEL = "timer_controls";

    static PendingIntent open(Context c) {
        return PendingIntent.getActivity(c, 0, new Intent(c, Timer.class), PendingIntent.FLAG_IMMUTABLE);
    }
    static PendingIntent intent(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, Bell.class), PendingIntent.FLAG_IMMUTABLE);
    }
    static void setup(Context c) {
        NotificationChannel channel = new NotificationChannel(CHANNEL, "Eieruhr", NotificationManager.IMPORTANCE_HIGH);
        // The service owns the sound. Opening the notification must not silence it.
        channel.setSound(null, null);
        channel.enableVibration(true);
        c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
    static Notification controls(Context c, long end) {
        Intent stop = new Intent(c, Bell.class).setAction(STOP).putExtra("end", end);
        stop.setData(android.net.Uri.parse("eieruhr:stop/" + end));
        PendingIntent off = PendingIntent.getBroadcast(c, 1, stop, PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = new Notification.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.egg).setContentTitle("Fertig!")
            .setContentText("Herd aus. Eier abschrecken.")
            .setCategory(Notification.CATEGORY_ALARM).setContentIntent(open(c))
            .setOnlyAlertOnce(true).setOngoing(true)
            .addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause, "Alarm aus", off).build());
        if (Build.VERSION.SDK_INT >= 31) builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        return builder.build();
    }
    static long end(Context c) {
        return c.getSharedPreferences("alarm", 0).getLong("end", 0);
    }
    static synchronized void stop(Context c, long expected) {
        if (end(c) != expected) return;
        c.getSharedPreferences("alarm", 0).edit().remove("end").putLong("stopped", expected).commit();
        c.getSystemService(AlarmManager.class).cancel(intent(c));
        started();
        c.stopService(new Intent(c, Ring.class));
        c.getSystemService(NotificationManager.class).cancel(1);
    }
    private static PowerManager.WakeLock startup;
    static synchronized void started() {
        if (startup != null && startup.isHeld()) startup.release();
        startup = null;
    }
    static synchronized void unavailable(Context c, long end) {
        started();
        postControls(c, end);
    }
    static synchronized Notification postControls(Context c, long end) {
        if (end != end(c)) return null;
        setup(c);
        Notification notification = controls(c, end);
        // Promotion may silently fail. Post the same notification independently.
        c.getSystemService(NotificationManager.class).notify(1, notification);
        return notification;
    }
    static synchronized void ring(Context c) {
        long end = end(c);
        if (end == 0 || System.currentTimeMillis() < end) return;
        try {
            if (startup == null) {
                startup = c.getApplicationContext().getSystemService(PowerManager.class)
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Eieruhr:Startup");
                startup.setReferenceCounted(false);
            }
            startup.acquire(15000);
            if (c.startForegroundService(new Intent(c, Ring.class)) == null) unavailable(c, end);
        } catch (IllegalStateException | SecurityException denied) {
            // A restricted background launch may fail. Keep the controls visible.
            unavailable(c, end);
        }
    }
    @Override public void onReceive(Context c, Intent i) {
        if (STOP.equals(i.getAction())) stop(c, i.getLongExtra("end", -1));
        else ring(c);
    }
}
