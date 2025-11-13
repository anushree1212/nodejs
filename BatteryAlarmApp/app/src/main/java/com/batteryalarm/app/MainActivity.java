package com.batteryalarm.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final int OVERLAY_PERMISSION_REQUEST_CODE = 1002;
    
    private Switch serviceSwitch;
    private TextView statusText;
    private Button permissionsButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupClickListeners();
        updateUI();
    }
    
    private void initializeViews() {
        serviceSwitch = findViewById(R.id.serviceSwitch);
        statusText = findViewById(R.id.statusText);
        permissionsButton = findViewById(R.id.permissionsButton);
    }
    
    private void setupClickListeners() {
        serviceSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (hasAllPermissions()) {
                    startBatteryMonitoringService();
                } else {
                    serviceSwitch.setChecked(false);
                    requestPermissions();
                }
            } else {
                stopBatteryMonitoringService();
            }
        });
        
        permissionsButton.setOnClickListener(v -> requestPermissions());
    }
    
    private void startBatteryMonitoringService() {
        Intent serviceIntent = new Intent(this, BatteryMonitorService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
        updateUI();
        Toast.makeText(this, "Battery monitoring started", Toast.LENGTH_SHORT).show();
    }
    
    private void stopBatteryMonitoringService() {
        Intent serviceIntent = new Intent(this, BatteryMonitorService.class);
        stopService(serviceIntent);
        updateUI();
        Toast.makeText(this, "Battery monitoring stopped", Toast.LENGTH_SHORT).show();
    }
    
    private boolean hasAllPermissions() {
        boolean hasNotificationPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasNotificationPermission = ContextCompat.checkSelfPermission(this, 
                Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        
        boolean hasOverlayPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            hasOverlayPermission = Settings.canDrawOverlays(this);
        }
        
        return hasNotificationPermission && hasOverlayPermission;
    }
    
    private void requestPermissions() {
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 
                    PERMISSION_REQUEST_CODE);
                return;
            }
        }
        
        // Request overlay permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST_CODE);
                return;
            }
        }
        
        updateUI();
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Continue with overlay permission if needed
                requestPermissions();
            } else {
                Toast.makeText(this, "Notification permission is required", Toast.LENGTH_LONG).show();
            }
        }
        updateUI();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == OVERLAY_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (Settings.canDrawOverlays(this)) {
                    Toast.makeText(this, "Overlay permission granted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Overlay permission is required for lock screen alerts", 
                        Toast.LENGTH_LONG).show();
                }
            }
        }
        updateUI();
    }
    
    private void updateUI() {
        boolean hasPermissions = hasAllPermissions();
        boolean serviceRunning = BatteryMonitorService.isServiceRunning();
        
        serviceSwitch.setChecked(serviceRunning);
        serviceSwitch.setEnabled(hasPermissions);
        
        if (!hasPermissions) {
            statusText.setText("Permissions required");
            permissionsButton.setEnabled(true);
        } else if (serviceRunning) {
            statusText.setText("Battery monitoring active");
            permissionsButton.setEnabled(false);
        } else {
            statusText.setText("Ready to monitor battery");
            permissionsButton.setEnabled(false);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
