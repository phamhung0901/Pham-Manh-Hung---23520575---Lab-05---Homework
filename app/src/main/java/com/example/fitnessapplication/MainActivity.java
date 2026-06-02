package com.example.fitnessapplication;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fitnessapplication.api.GeminiClient;
import com.example.fitnessapplication.database.AppDatabase;
import com.example.fitnessapplication.logic.CalculationTask;
import com.example.fitnessapplication.service.StepService;
import com.example.fitnessapplication.wear.WearSyncManager;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private StepService stepService;
    private boolean isBound = false;
    
    private ProgressBar pbSteps;
    private TextView tvSteps, tvCalories, tvPoints, tvAISuggestion, tvAIMotivation;
    private LinearLayout llBadges;
    
    private GeminiClient geminiClient;
    private WearSyncManager wearSyncManager;
    private final Set<Integer> achievedMilestones = new HashSet<>();

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            StepService.LocalBinder binder = (StepService.LocalBinder) service;
            stepService = binder.getService();
            isBound = true;
            updateUIFromService();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        geminiClient = new GeminiClient();
        wearSyncManager = new WearSyncManager(this);

        Intent intent = new Intent(this, StepService.class);
        startService(intent);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    private void initViews() {
        pbSteps = findViewById(R.id.pbSteps);
        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvPoints = findViewById(R.id.tvPoints);
        tvAISuggestion = findViewById(R.id.tvAISuggestion);
        tvAIMotivation = findViewById(R.id.tvAIMotivation);
        llBadges = findViewById(R.id.llBadges);
    }

    private void updateUIFromService() {
        if (isBound) {
            new Thread(() -> {
                AppDatabase db = AppDatabase.getInstance(this);
                int totalSteps = db.stepDao().getTotalSteps();
                
                runOnUiThread(() -> {
                    new CalculationTask(result -> {
                        tvCalories.setText(String.format("%.2f kcal", result.calories));
                        tvPoints.setText(result.points + " pts");
                        tvSteps.setText(totalSteps + " / 10,000");
                        pbSteps.setProgress(totalSteps);
                        
                        checkBadges(totalSteps);
                        wearSyncManager.syncStepData(totalSteps, result.points);
                        fetchAISuggestion(totalSteps, result.calories, result.points);
                    }).execute(totalSteps);
                });
            }).start();
        }
    }

    private void checkBadges(int steps) {
        if (steps >= 1000 && !achievedMilestones.contains(1000)) addBadge(1000);
        if (steps >= 5000 && !achievedMilestones.contains(5000)) addBadge(5000);
        if (steps >= 10000 && !achievedMilestones.contains(10000)) addBadge(10000);
    }

    private void addBadge(int milestone) {
        achievedMilestones.add(milestone);
        ImageView badge = new ImageView(this);
        badge.setImageResource(android.R.drawable.btn_star_big_on);
        badge.setLayoutParams(new LinearLayout.LayoutParams(100, 100));
        llBadges.addView(badge);
        
        // Animation
        ScaleAnimation scale = new ScaleAnimation(0, 1, 0, 1, 
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(1000);
        badge.startAnimation(scale);
    }

    private void fetchAISuggestion(int steps, double calories, int points) {
        geminiClient.getFitnessAdvice(steps, calories, points, new GeminiClient.GeminiCallback() {
            @Override
            public void onSuccess(String suggestion, String motivation) {
                runOnUiThread(() -> {
                    tvAISuggestion.setText(suggestion);
                    tvAIMotivation.setText(motivation);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> tvAISuggestion.setText("Lỗi: " + message));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }
}
