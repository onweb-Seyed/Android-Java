package ir.university.servicelab.service;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

/** A local bound service exposing a simple method through a Binder. */
public class BoundCounterService extends Service {
    private static final String TAG = "ServiceLab";
    private final IBinder binder = new LocalBinder();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long startedAt;

    private final Runnable heartbeat = new Runnable() {
        @Override public void run() {
            Log.d(TAG, "BoundCounterService alive; seconds=" + getElapsedSeconds());
            handler.postDelayed(this, 1000);
        }
    };

    public class LocalBinder extends Binder {
        public BoundCounterService getService() {
            return BoundCounterService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startedAt = SystemClock.elapsedRealtime();
        handler.post(heartbeat);
        Log.i(TAG, "BoundCounterService: onCreate");
    }

    public long getElapsedSeconds() {
        return (SystemClock.elapsedRealtime() - startedAt) / 1000L;
    }

    @Override
    public IBinder onBind(Intent intent) {
        Log.i(TAG, "BoundCounterService: onBind");
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.i(TAG, "BoundCounterService: onUnbind");
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(heartbeat);
        Log.i(TAG, "BoundCounterService: onDestroy");
        super.onDestroy();
    }
}
