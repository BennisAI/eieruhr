package app.coldstart.eggtimer;

import android.app.Notification;
import android.app.Service;
import android.content.Intent;
import android.media.*;
import android.os.*;
import android.provider.Settings;

public class Ring extends Service {
    private MediaPlayer player;
    private ToneGenerator backup;
    private PowerManager.WakeLock fallbackLock;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable repeat = new Runnable() {
        public void run() {
            if (backup == null) return;
            // Renew only while the fallback is actively ringing.
            fallbackLock.acquire(10000);
            backup.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1000);
            handler.postDelayed(this, 2000);
        }
    };

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        try {
            return startAlarm(id);
        } finally {
            Bell.started();
        }
    }
    private int startAlarm(int id) {
        long end = Bell.end(this);
        if (end == 0 || System.currentTimeMillis() < end) {
            stopSelf(id);
            return START_NOT_STICKY;
        }
        Notification controls = Bell.postControls(this, end);
        if (controls == null) {
            stopSelf(id);
            return START_NOT_STICKY;
        }
        try {
            startForeground(1, controls);
        } catch (IllegalStateException | SecurityException denied) {
            stopSelf(id);
            Bell.unavailable(this, end);
            return START_NOT_STICKY;
        }
        if (player == null && backup == null) {
            try {
                AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
                player = MediaPlayer.create(this, Settings.System.DEFAULT_ALARM_ALERT_URI, null, attributes, 0);
                if (player == null) fallback();
                else {
                    player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                        public boolean onError(MediaPlayer mp, int what, int extra) {
                            if (mp == player) fallback();
                            return true;
                        }
                    });
                    player.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
                    player.setLooping(true);
                    player.start();
                }
            } catch (RuntimeException unavailable) {
                fallback();
            }
        }
        return START_STICKY;
    }
    private void fallback() {
        if (player != null) {
            player.release();
            player = null;
        }
        if (backup == null) {
            try {
                fallbackLock = getSystemService(PowerManager.class)
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Eieruhr:Fallback");
                fallbackLock.setReferenceCounted(false);
                fallbackLock.acquire(10000);
                backup = new ToneGenerator(AudioManager.STREAM_ALARM, 90);
                handler.post(repeat);
            } catch (RuntimeException unavailable) { /* Notification controls remain available. */ }
        }
    }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onDestroy() {
        handler.removeCallbacks(repeat);
        if (fallbackLock != null && fallbackLock.isHeld()) fallbackLock.release();
        if (backup != null) backup.release();
        if (player != null) player.release();
        super.onDestroy();
    }
}
