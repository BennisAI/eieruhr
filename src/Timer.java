package app.coldstart.eggtimer;

import android.app.*;
import android.os.*;
import android.webkit.*;
import android.view.*;
import android.graphics.Insets;
import android.media.AudioManager;

public class Timer extends Activity {
    private WebView web;
    private AlarmManager alarms;
    private NotificationManager notices;
    private volatile boolean scheduled;
    private static final String PAGE = "file:///android_asset/index.html";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        alarms = getSystemService(AlarmManager.class);
        notices = getSystemService(NotificationManager.class);
        Bell.setup(this);
        setVolumeControlStream(AudioManager.STREAM_ALARM);
        web = new WebView(this);
        android.widget.FrameLayout frame = new android.widget.FrameLayout(this);
        frame.addView(web);
        setContentView(frame);
        if (Build.VERSION.SDK_INT >= 35) {
            frame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                public WindowInsets onApplyWindowInsets(View v, WindowInsets w) {
                    Insets i = w.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    v.setPadding(i.left,i.top,i.right,i.bottom);
                    return w;
                }
            });
        }
        web.setKeepScreenOn(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
        });
        WebSettings settings = web.getSettings();
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setTextZoom(Math.round(100 * getResources().getConfiguration().fontScale));
        web.addJavascriptInterface(this,"Android");
        web.loadUrl(PAGE);
    }
    @JavascriptInterface public boolean muted() {
        return getSystemService(AudioManager.class).getStreamVolume(AudioManager.STREAM_ALARM) == 0;
    }
    @JavascriptInterface public boolean canAlert() {
        return scheduled && (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms());
    }
    @JavascriptInterface public boolean controlsVisible() {
        return notices.areNotificationsEnabled() &&
            notices.getNotificationChannel(Bell.CHANNEL).getImportance() != NotificationManager.IMPORTANCE_NONE;
    }
    @JavascriptInterface public boolean stopped(long end) {
        return getSharedPreferences("alarm", 0).getLong("stopped", 0) == end;
    }
    @JavascriptInterface public void schedule(long end, boolean restoring) {
        scheduled = false;
        getSharedPreferences("alarm",0).edit().putLong("end",end).commit();
        try {
            alarms.setAlarmClock(new AlarmManager.AlarmClockInfo(end,Bell.open(this)),Bell.intent(this));
            scheduled = true;
        } catch (SecurityException denied) { /* JS warns and plays a foreground tone. */ }
        if (!restoring && Build.VERSION.SDK_INT >= 33 && !notices.areNotificationsEnabled())
            runOnUiThread(new Runnable() {
                public void run() { requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1); }
            });
    }
    @JavascriptInterface public void awake(final boolean keep) {
        runOnUiThread(new Runnable() { public void run() { web.setKeepScreenOn(keep); } });
    }
    @JavascriptInterface public void beep() {
        Bell.ring(this);
    }
    @JavascriptInterface public void cancel() {
        Bell.stop(this, Bell.end(this));
    }
    @Override protected void onResume() {
        super.onResume();
        // Retry an expired, unacknowledged alarm if a background start was denied.
        Bell.ring(this);
    }
    @Override protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
