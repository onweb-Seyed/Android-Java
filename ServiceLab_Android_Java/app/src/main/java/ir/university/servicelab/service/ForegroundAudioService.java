package ir.university.servicelab.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import ir.university.servicelab.MainActivity;
import ir.university.servicelab.R;

/** Foreground media playback demo with notification actions. */
public class ForegroundAudioService extends Service {
    public static final String ACTION_START = "ir.university.servicelab.action.START";
    public static final String ACTION_PAUSE = "ir.university.servicelab.action.PAUSE";
    public static final String ACTION_RESUME = "ir.university.servicelab.action.RESUME";
    public static final String ACTION_STOP = "ir.university.servicelab.action.STOP";

    private static final String TAG = "ServiceLab";
    private static final String CHANNEL_ID = "service_lab_media";
    private static final int NOTIFICATION_ID = 4101;

    private MediaPlayer player;
    private boolean foregroundStarted;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        Log.i(TAG, "ForegroundAudioService: onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (action == null) action = ACTION_START;

        if (ACTION_STOP.equals(action)) {
            stopPlaybackAndService();
            return START_NOT_STICKY;
        }

        ensureForeground();

        if (ACTION_START.equals(action)) {
            startPlayback();
        } else if (ACTION_PAUSE.equals(action)) {
            if (player != null && player.isPlaying()) player.pause();
            updateNotification();
            Log.i(TAG, "Playback paused");
        } else if (ACTION_RESUME.equals(action)) {
            if (player == null) {
                startPlayback();
            } else if (!player.isPlaying()) {
                player.start();
            }
            updateNotification();
            Log.i(TAG, "Playback resumed");
        }
        return START_NOT_STICKY;
    }

    private void ensureForeground() {
        if (foregroundStarted) return;
        Notification notification = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
        foregroundStarted = true;
    }

    private void startPlayback() {
        if (player != null) {
            if (!player.isPlaying()) player.start();
            updateNotification();
            return;
        }

        player = MediaPlayer.create(this, R.raw.demo_tone);
        if (player == null) {
            Log.e(TAG, "MediaPlayer could not load demo_tone.wav");
            stopPlaybackAndService();
            return;
        }
        player.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
        player.setLooping(true);
        player.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "MediaPlayer error: what=" + what + ", extra=" + extra);
            stopPlaybackAndService();
            return true;
        });
        player.start();
        updateNotification();
        Log.i(TAG, "Playback started");
    }

    private void stopPlaybackAndService() {
        releasePlayer();
        if (foregroundStarted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } else {
                //noinspection deprecation
                stopForeground(true);
            }
            foregroundStarted = false;
        }
        stopSelf();
        Log.i(TAG, "Foreground playback service stopped");
    }

    private void releasePlayer() {
        if (player != null) {
            try {
                if (player.isPlaying()) player.stop();
            } catch (IllegalStateException ignored) {
                // Player may already have entered an invalid state.
            }
            player.release();
            player = null;
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "پخش رسانه ServiceLab", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("اعلان کنترل پخش نمونه آموزشی سرویس پیش‌زمینه");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private PendingIntent servicePendingIntent(String action, int requestCode) {
        Intent intent = new Intent(this, ForegroundAudioService.class);
        intent.setAction(action);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getService(this, requestCode, intent, flags);
    }

    private Notification buildNotification() {
        Intent openApp = new Intent(this, MainActivity.class);
        int openFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) openFlags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent contentIntent = PendingIntent.getActivity(this, 100,
                openApp, openFlags);

        boolean playing = player != null && player.isPlaying();
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("ServiceLab - پخش آزمایشی")
                .setContentText(playing ? "در حال پخش صدای نمونه" : "پخش در حالت مکث")
                .setContentIntent(contentIntent)
                .setOngoing(true)
                .setOnlyAlertOnce(true);

        if (playing) {
            builder.addAction(android.R.drawable.ic_media_pause, "مکث",
                    servicePendingIntent(ACTION_PAUSE, 101));
        } else {
            builder.addAction(android.R.drawable.ic_media_play, "ادامه",
                    servicePendingIntent(ACTION_RESUME, 102));
        }
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "توقف",
                servicePendingIntent(ACTION_STOP, 103));
        return builder.build();
    }

    private void updateNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null && foregroundStarted) manager.notify(NOTIFICATION_ID, buildNotification());
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        releasePlayer();
        Log.i(TAG, "ForegroundAudioService: onDestroy");
        super.onDestroy();
    }
}
