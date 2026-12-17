package ir.university.servicelab.service;

import android.app.IntentService;
import android.content.Intent;
import android.util.Log;

/**
 * Educational legacy example only. IntentService was deprecated in API 30.
 * Prefer WorkManager for deferrable persistent work, or an appropriate modern
 * Service + executor/foreground service for other use cases.
 */
@SuppressWarnings("deprecation")
public class LegacyQueueIntentService extends IntentService {
    private static final String TAG = "ServiceLab";

    public LegacyQueueIntentService() {
        super("LegacyQueueIntentService");
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        Log.i(TAG, "Legacy IntentService: onHandleIntent started on "
                + Thread.currentThread().getName());
        for (int step = 1; step <= 4; step++) {
            try {
                Thread.sleep(700);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Log.w(TAG, "Legacy task interrupted");
                return;
            }
            Log.i(TAG, "Legacy IntentService task: " + step + "/4");
        }
        Log.i(TAG, "Legacy IntentService: task finished");
    }
}
