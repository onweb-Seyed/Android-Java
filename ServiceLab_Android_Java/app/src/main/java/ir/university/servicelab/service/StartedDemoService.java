package ir.university.servicelab.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A Started Service that performs a short task on a worker thread. */
public class StartedDemoService extends Service {
    private static final String TAG = "ServiceLab";
    private ExecutorService executor;

    @Override
    public void onCreate() {
        super.onCreate();
        executor = Executors.newSingleThreadExecutor();
        Log.i(TAG, "StartedDemoService: onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "StartedDemoService: onStartCommand, startId=" + startId);
        executor.execute(() -> {
            for (int step = 1; step <= 5; step++) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Log.w(TAG, "Started task interrupted");
                    break;
                }
                Log.i(TAG, "Started task progress: " + step + "/5");
            }
            Log.i(TAG, "Started task finished; stopSelf(" + startId + ")");
            stopSelf(startId);
        });
        // The system should not recreate this short demonstration task automatically.
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null; // This service demonstrates the started-only pattern.
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "StartedDemoService: onDestroy");
        if (executor != null) executor.shutdownNow();
        super.onDestroy();
    }
}
