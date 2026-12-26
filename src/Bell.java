package app.coldstart.eggtimer;

import android.app.*;
import android.content.*;
import android.media.*;
import android.provider.Settings;

public class Bell extends BroadcastReceiver {
    static final String CHANNEL = "eggs";
    static PendingIntent open(Context c) {
        return PendingIntent.getActivity(c, 0, new Intent(c, Timer.class), PendingIntent.FLAG_IMMUTABLE);
    }
    static PendingIntent intent(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, Bell.class), PendingIntent.FLAG_IMMUTABLE);
    }
    static void setup(Context c) {
        NotificationChannel channel = new NotificationChannel(CHANNEL, "Eieruhr", NotificationManager.IMPORTANCE_HIGH);
        channel.setSound(Settings.System.DEFAULT_ALARM_ALERT_URI,
            new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        channel.enableVibration(true);
        c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
    @Override public void onReceive(Context c, Intent i) {
        long end = c.getSharedPreferences("alarm", 0).getLong("end", 0);
        if (end == 0 || System.currentTimeMillis() < end) return;
        Notification n = new Notification.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.egg).setContentTitle("Fertig!")
            .setContentText("Herd aus. Eier abschrecken.")
            .setCategory(Notification.CATEGORY_ALARM).setContentIntent(open(c))
            .setTimeoutAfter(60000).setAutoCancel(true).build();
        n.flags |= Notification.FLAG_INSISTENT;
        c.getSystemService(NotificationManager.class).notify(1,n);
    }
}
