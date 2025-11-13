package com.batteryalarm.app;

import android.app.KeyguardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AlarmActivity extends AppCompatActivity {
    private static Context context;
    private TextView batteryLevelText;
    private TextView messageText;
    private Button stopAlarmButton;
    
    public static Context getContext() {
        return context;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = this;
        
        setupFullScreenActivity();
        setContentView(R.layout.activity_alarm);
        
        initializeViews();
        setupClickListeners();
        displayBatteryInfo();
    }
    
    private void setupFullScreenActivity() {
        // Show activity on lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        
        // Dismiss keyguard
        KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        if (keyguardManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                keyguardManager.requestDismissKeyguard(this, null);
            } else {
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
            }
        }
        
        // Keep screen on
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        
        // Full screen flags
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN |
                       View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                       View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(uiOptions);
    }
    
    private void initializeViews() {
        batteryLevelText = findViewById(R.id.batteryLevelText);
        messageText = findViewById(R.id.messageText);
        stopAlarmButton = findViewById(R.id.stopAlarmButton);
    }
    
    private void setupClickListeners() {
        stopAlarmButton.setOnClickListener(v -> stopAlarmAndFinish());
        
        // Allow tapping anywhere on screen to stop alarm
        findViewById(R.id.alarmLayout).setOnClickListener(v -> stopAlarmAndFinish());
    }
    
    private void displayBatteryInfo() {
        int batteryPercentage = getIntent().getIntExtra("battery_percentage", 90);
        
        batteryLevelText.setText(batteryPercentage + "%");
        messageText.setText("Battery charged to " + batteryPercentage + "%!\nUnplug charger to preserve battery health.");
    }
    
    private void stopAlarmAndFinish() {
        // Stop the alarm
        AlarmManager.getInstance(this).stopAlarm();
        
        // Reset alarm state
        BatteryReceiver.resetAlarmState();
        
        // Finish activity
        finish();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        context = null;
    }
    
    @Override
    public void onBackPressed() {
        // Prevent back button from closing alarm
        // User must tap stop button or screen to dismiss
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Keep alarm running even if activity goes to background
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Ensure full screen mode is maintained
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN |
                       View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                       View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(uiOptions);
    }
}
