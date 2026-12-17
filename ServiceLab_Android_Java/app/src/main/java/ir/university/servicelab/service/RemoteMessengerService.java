package ir.university.servicelab.service;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

/** A bound Service running in a separate process and communicating via Messenger. */
public class RemoteMessengerService extends Service {
    public static final int MSG_GET_STATUS = 1;
    public static final int MSG_STATUS = 2;
    public static final String KEY_SECONDS = "elapsed_seconds";
    public static final String KEY_PID = "process_id";

    private static final String TAG = "ServiceLab";
    private long startedAt;
    private Messenger messenger;

    private final class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            if (message.what == MSG_GET_STATUS) {
                Message reply = Message.obtain(null, MSG_STATUS);
                Bundle data = new Bundle();
                data.putLong(KEY_SECONDS, (SystemClock.elapsedRealtime() - startedAt) / 1000L);
                data.putInt(KEY_PID, Process.myPid());
                reply.setData(data);
                try {
                    if (message.replyTo != null) message.replyTo.send(reply);
                } catch (RemoteException e) {
                    Log.e(TAG, "Could not send Messenger reply", e);
                }
            } else {
                super.handleMessage(message);
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startedAt = SystemClock.elapsedRealtime();
        messenger = new Messenger(new IncomingHandler());
        Log.i(TAG, "RemoteMessengerService created in process PID=" + Process.myPid());
    }

    @Override
    public IBinder onBind(Intent intent) {
        Log.i(TAG, "RemoteMessengerService: onBind; PID=" + Process.myPid());
        return messenger.getBinder();
    }
}
