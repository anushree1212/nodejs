package com.batteryalarm.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;
import android.util.Log;

public class BatteryReceiver extends BroadcastReceiver {
    private static final String TAG = "BatteryReceiver";
    private static final int BATTERY_THRESHOLD = 90; // 90% battery level
    
    private static boolean alarmTriggered = false;
    private static boolean wasCharging = false;
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        
        if (action == null) return;
        
        switch (action) {
            case Intent.ACTION_BATTERY_CHANGED:
                handleBatteryChanged(context, intent);
                break;
                
            case Intent.ACTION_POWER_CONNECTED:
                handlePowerConnected(context);
                break;
                
            case Intent.ACTION_POWER_DISCONNECTED:
                handlePowerDisconnected(context);
                break;
        }
    }
    
    private void handleBatteryChanged(Context context, Intent intent) {
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        
        if (level == -1 || scale == -1) return;
        
        int batteryPercentage = (int) ((level / (float) scale) * 100);
        boolean isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING) ||
                           (status == BatteryManager.BATTERY_STATUS_FULL);
        
        Log.d(TAG, "Battery: " + batteryPercentage + "%, Charging: " + isCharging + 
              ", Alarm triggered: " + alarmTriggered);
        
        // Check if we should trigger the alarm
        if (isCharging && batteryPercentage >= BATTERY_THRESHOLD && !alarmTriggered) {
            triggerAlarm(context, batteryPercentage);
        }
        
        // Reset alarm state if battery drops below threshold while charging
        if (isCharging && batteryPercentage < BATTERY_THRESHOLD && alarmTriggered) {
            alarmTriggered = false;
            AlarmManager.getInstance(context).stopAlarm();
            Log.d(TAG, "Battery dropped below threshold, alarm reset");
        }
        
        wasCharging = isCharging;
    }
    
    private void handlePowerConnected(Context context) {
        Log.d(TAG, "Power connected");
        wasCharging = true;
        // Reset alarm state when charger is connected
        alarmTriggered = false;
    }
    
    private void handlePowerDisconnected(Context context) {
        Log.d(TAG, "Power disconnected");
        wasCharging = false;
        
        // Stop alarm when charger is unplugged
        if (alarmTriggered) {
            AlarmManager.getInstance(context).stopAlarm();
            alarmTriggered = false;
            Log.d(TAG, "Charger unplugged, alarm stopped");
        }
    }
    
    private void triggerAlarm(Context context, int batteryPercentage) {
        Log.d(TAG, "Triggering alarm for " + batteryPercentage + "% battery");
        alarmTriggered = true;
        
        // Start the alarm
        AlarmManager.getInstance(context).startAlarm();
        
        // Show full-screen alarm activity
        Intent alarmIntent = new Intent(context, AlarmActivity.class);
        alarmIntent.putExtra("battery_percentage", batteryPercentage);
        alarmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | 
                           Intent.FLAG_ACTIVITY_CLEAR_TOP |
                           Intent.FLAG_ACTIVITY_SINGLE_TOP);
        context.startActivity(alarmIntent);
    }
    
    public static boolean isAlarmTriggered() {
        return alarmTriggered;
    }
    
    public static void resetAlarmState() {
        alarmTriggered = false;
    }
}
