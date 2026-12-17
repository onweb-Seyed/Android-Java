package ir.university.servicelab;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import ir.university.servicelab.service.BoundCounterService;
import ir.university.servicelab.service.ForegroundAudioService;
import ir.university.servicelab.service.LegacyQueueIntentService;
import ir.university.servicelab.service.RemoteMessengerService;
import ir.university.servicelab.service.StartedDemoService;

public class MainActivity extends Activity {
    private static final String TAG = "ServiceLab";
    private static final int REQUEST_POST_NOTIFICATIONS = 700;

    private TextView startedStatus;
    private TextView localStatus;
    private TextView foregroundStatus;
    private TextView legacyStatus;
    private TextView remoteStatus;

    private BoundCounterService localService;
    private boolean localBound;
    private boolean localBindRequested;

    private Messenger remoteService;
    private boolean remoteBound;
    private boolean remoteBindRequested;

    private final Messenger clientMessenger = new Messenger(new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            if (message.what == RemoteMessengerService.MSG_STATUS) {
                Bundle data = message.getData();
                long seconds = data.getLong(RemoteMessengerService.KEY_SECONDS);
                int pid = data.getInt(RemoteMessengerService.KEY_PID);
                remoteStatus.setText("پاسخ دریافت شد: عمر سرویس " + seconds
                        + " ثانیه | شناسه Process راه‌دور: " + pid);
                Log.i(TAG, "Remote status received; remote PID=" + pid);
            } else {
                super.handleMessage(message);
            }
        }
    });

    private final ServiceConnection localConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            BoundCounterService.LocalBinder localBinder =
                    (BoundCounterService.LocalBinder) binder;
            localService = localBinder.getService();
            localBound = true;
            localStatus.setText("متصل شد. شمارنده را بخوانید.");
            Log.i(TAG, "Activity connected to local Bound Service");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            localBound = false;
            localService = null;
            localStatus.setText("اتصال محلی قطع شد.");
        }
    };

    private final ServiceConnection remoteConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            remoteService = new Messenger(binder);
            remoteBound = true;
            remoteStatus.setText("به Process جداگانه متصل شدید. اکنون درخواست وضعیت را بزنید.");
            Log.i(TAG, "Activity connected to remote Messenger Service");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            remoteBound = false;
            remoteService = null;
            remoteStatus.setText("اتصال راه‌دور قطع شد.");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        startedStatus = findViewById(R.id.txtStartedStatus);
        localStatus = findViewById(R.id.txtLocalStatus);
        foregroundStatus = findViewById(R.id.txtForegroundStatus);
        legacyStatus = findViewById(R.id.txtLegacyStatus);
        remoteStatus = findViewById(R.id.txtRemoteStatus);

        setupStartedServiceButtons();
        setupBoundServiceButtons();
        setupForegroundServiceButtons();
        setupLegacyServiceButton();
        setupRemoteServiceButtons();
        requestNotificationPermissionIfNeeded();

        Log.i(TAG, "MainActivity ready");
    }

    private void setupStartedServiceButtons() {
        Button start = findViewById(R.id.btnStartStarted);
        Button stop = findViewById(R.id.btnStopStarted);
        start.setOnClickListener(v -> {
            Intent intent = new Intent(this, StartedDemoService.class);
            startService(intent);
            startedStatus.setText("درخواست ارسال شد؛ پیشرفت را در Logcat ببینید.");
        });
        stop.setOnClickListener(v -> {
            boolean stopped = stopService(new Intent(this, StartedDemoService.class));
            startedStatus.setText(stopped ? "درخواست توقف ارسال شد." : "سرویس فعالی برای توقف پیدا نشد.");
        });
    }

    private void setupBoundServiceButtons() {
        findViewById(R.id.btnBindLocal).setOnClickListener(v -> bindLocalService());
        findViewById(R.id.btnReadLocal).setOnClickListener(v -> {
            if (localBound && localService != null) {
                localStatus.setText("زمان سپری‌شده از ایجاد سرویس: "
                        + localService.getElapsedSeconds() + " ثانیه");
            } else {
                localStatus.setText("ابتدا به سرویس متصل شوید.");
            }
        });
        findViewById(R.id.btnUnbindLocal).setOnClickListener(v -> unbindLocalService());
    }

    private void bindLocalService() {
        if (localBindRequested) {
            localStatus.setText("اتصال قبلاً درخواست شده است.");
            return;
        }
        Intent intent = new Intent(this, BoundCounterService.class);
        localBindRequested = bindService(intent, localConnection, BIND_AUTO_CREATE);
        localStatus.setText(localBindRequested ? "درخواست اتصال ارسال شد..." : "اتصال ناموفق بود.");
    }

    private void unbindLocalService() {
        if (localBindRequested) {
            unbindService(localConnection);
            localBindRequested = false;
            localBound = false;
            localService = null;
            localStatus.setText("اتصال قطع شد؛ در صورت نبود Client، سرویس از بین می‌رود.");
        } else {
            localStatus.setText("اتصال فعالی وجود ندارد.");
        }
    }

    private void setupForegroundServiceButtons() {
        findViewById(R.id.btnStartForeground).setOnClickListener(v -> {
            startForegroundAction(ForegroundAudioService.ACTION_START);
            foregroundStatus.setText("درخواست پخش ارسال شد؛ اعلان سرویس باید ظاهر شود.");
        });
        findViewById(R.id.btnPauseForeground).setOnClickListener(v -> {
            startForegroundAction(ForegroundAudioService.ACTION_PAUSE);
            foregroundStatus.setText("درخواست مکث ارسال شد.");
        });
        findViewById(R.id.btnResumeForeground).setOnClickListener(v -> {
            startForegroundAction(ForegroundAudioService.ACTION_RESUME);
            foregroundStatus.setText("درخواست ادامه پخش ارسال شد.");
        });
        findViewById(R.id.btnStopForeground).setOnClickListener(v -> {
            startForegroundAction(ForegroundAudioService.ACTION_STOP);
            foregroundStatus.setText("درخواست توقف ارسال شد.");
        });
    }

    private void startForegroundAction(String action) {
        Intent intent = new Intent(this, ForegroundAudioService.class);
        intent.setAction(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !ForegroundAudioService.ACTION_STOP.equals(action)) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void setupLegacyServiceButton() {
        findViewById(R.id.btnRunLegacy).setOnClickListener(v -> {
            startService(new Intent(this, LegacyQueueIntentService.class));
            legacyStatus.setText("IntentService اجرا شد؛ مراحل را در Logcat ببینید.");
        });
    }

    private void setupRemoteServiceButtons() {
        findViewById(R.id.btnBindRemote).setOnClickListener(v -> bindRemoteService());
        findViewById(R.id.btnAskRemote).setOnClickListener(v -> askRemoteServiceForStatus());
        findViewById(R.id.btnUnbindRemote).setOnClickListener(v -> unbindRemoteService());
    }

    private void bindRemoteService() {
        if (remoteBindRequested) {
            remoteStatus.setText("اتصال راه‌دور قبلاً درخواست شده است.");
            return;
        }
        Intent intent = new Intent(this, RemoteMessengerService.class);
        remoteBindRequested = bindService(intent, remoteConnection, BIND_AUTO_CREATE);
        remoteStatus.setText(remoteBindRequested ? "درخواست اتصال راه‌دور ارسال شد..." : "اتصال راه‌دور ناموفق بود.");
    }

    private void askRemoteServiceForStatus() {
        if (!remoteBound || remoteService == null) {
            remoteStatus.setText("ابتدا به سرویس راه‌دور متصل شوید.");
            return;
        }
        Message message = Message.obtain(null, RemoteMessengerService.MSG_GET_STATUS);
        message.replyTo = clientMessenger;
        try {
            remoteService.send(message);
            remoteStatus.setText("درخواست وضعیت ارسال شد؛ منتظر پاسخ...");
        } catch (RemoteException e) {
            Log.e(TAG, "Could not send message to remote service", e);
            remoteStatus.setText("ارسال پیام با خطا مواجه شد.");
        }
    }

    private void unbindRemoteService() {
        if (remoteBindRequested) {
            unbindService(remoteConnection);
            remoteBindRequested = false;
            remoteBound = false;
            remoteService = null;
            remoteStatus.setText("اتصال راه‌دور قطع شد.");
        } else {
            remoteStatus.setText("اتصال راه‌دوری وجود ندارد.");
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onStop() {
        // A bound service is tied to the visible client in this demonstration.
        if (localBindRequested) unbindLocalService();
        if (remoteBindRequested) unbindRemoteService();
        super.onStop();
    }
}
