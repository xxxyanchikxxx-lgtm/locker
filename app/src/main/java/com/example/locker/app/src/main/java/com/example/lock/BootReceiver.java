package com.example.lock; // Совпадает с твоим пакетом!

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class LockService extends Service {
    private Handler handler;
    private Runnable runnable;

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Создаем незаметное уведомление, чтобы Android не убил сервис
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("lock", "System", NotificationManager.IMPORTANCE_MIN);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);
            Notification notification = new Notification.Builder(this, "lock")
                    .setSmallIcon(android.R.drawable.ic_lock_lock)
                    .setContentTitle("System")
                    .build();
            startForeground(1, notification);
        }

        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                // Каждые 100 миллисекунд вытаскиваем экран наверх
                Intent intent = new Intent(LockService.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                handler.postDelayed(this, 100); // 100мс - это очень быстро
            }
        };
        handler.post(runnable);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY; // Если система убьет сервис, она его перезапустит
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
