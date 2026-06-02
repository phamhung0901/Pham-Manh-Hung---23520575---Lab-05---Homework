package com.example.fitnessapplication.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import com.example.fitnessapplication.database.AppDatabase;
import com.example.fitnessapplication.database.StepEntry;
import java.util.Random;

public class StepService extends Service {
    private static final String CHANNEL_ID = "FitnessTrackerChannel";
    private final IBinder binder = new LocalBinder();
    private final Handler handler = new Handler();
    private final Random random = new Random();
    private int currentSteps = 0;
    
    private final String[] quotes = {
        "Đừng dừng lại khi mệt mỏi, hãy dừng lại khi đã xong.",
        "Sức khỏe là vàng.",
        "Mỗi bước đi là một nỗ lực.",
        "Hãy vượt qua giới hạn của chính mình."
    };

    public class LocalBinder extends Binder {
        public StepService getService() {
            return StepService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, getNotification());
        startStepSimulation();
    }

    private void startStepSimulation() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                int increment = random.nextInt(10) + 1;
                currentSteps += increment;
                saveStepsToDb(increment);
                updateNotification();
                handler.postDelayed(this, 10000); // Every 10 seconds
            }
        }, 10000);
    }

    private void saveStepsToDb(int steps) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            db.stepDao().insert(new StepEntry(System.currentTimeMillis(), steps, steps * 0.04, steps / 100));
        }).start();
    }

    private void updateNotification() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(1, getNotification());
    }

    private Notification getNotification() {
        String quote = quotes[random.nextInt(quotes.length)];
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Fitness Tracker")
                .setContentText("Số bước: " + currentSteps + " - " + quote)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setOnlyAlertOnce(true)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID, "Fitness Tracker Channel",
                    NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public int getCurrentSteps() {
        return currentSteps;
    }
}
