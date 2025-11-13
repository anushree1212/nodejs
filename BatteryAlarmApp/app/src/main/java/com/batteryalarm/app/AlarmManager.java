package com.batteryalarm.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.util.Log;

import java.io.IOException;

public class AlarmManager {
    private static final String TAG = "AlarmManager";
    private static AlarmManager instance;
    
    private MediaPlayer mediaPlayer;
    private Vibrator vibrator;
    private Handler handler;
    private Runnable vibrateRunnable;
    private boolean isAlarmActive = false;
    
    private AlarmManager() {
        handler = new Handler(Looper.getMainLooper());
    }
    
    public static synchronized AlarmManager getInstance(Context context) {
        if (instance == null) {
            instance = new AlarmManager();
        }
        return instance;
    }
    
    public void startAlarm() {
        if (isAlarmActive) {
            Log.d(TAG, "Alarm already active");
            return;
        }
        
        isAlarmActive = true;
        Log.d(TAG, "Starting alarm");
        
        startSound();
        startVibration();
    }
    
    public void stopAlarm() {
        if (!isAlarmActive) {
            return;
        }
        
        isAlarmActive = false;
        Log.d(TAG, "Stopping alarm");
        
        stopSound();
        stopVibration();
    }
    
    public boolean isAlarmActive() {
        return isAlarmActive;
    }
    
    private void startSound() {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            
            mediaPlayer = new MediaPlayer();
            
            // Use default alarm sound
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }
            
            if (alarmUri != null) {
                mediaPlayer.setDataSource(AlarmActivity.getContext(), alarmUri);
                
                // Set audio attributes for alarm
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
                mediaPlayer.setAudioAttributes(audioAttributes);
                
                // Set to maximum volume
                AudioManager audioManager = (AudioManager) AlarmActivity.getContext()
                    .getSystemService(Context.AUDIO_SERVICE);
                if (audioManager != null) {
                    int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
                    audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0);
                }
                
                mediaPlayer.setLooping(true);
                mediaPlayer.prepare();
                mediaPlayer.start();
                
                Log.d(TAG, "Alarm sound started");
            }
        } catch (IOException e) {
            Log.e(TAG, "Error starting alarm sound", e);
        }
    }
    
    private void stopSound() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "Alarm sound stopped");
            } catch (Exception e) {
                Log.e(TAG, "Error stopping alarm sound", e);
            }
        }
    }
    
    private void startVibration() {
        if (AlarmActivity.getContext() != null) {
            vibrator = (Vibrator) AlarmActivity.getContext().getSystemService(Context.VIBRATOR_SERVICE);
            
            if (vibrator != null && vibrator.hasVibrator()) {
                // Vibration pattern: vibrate for 1000ms, pause for 500ms, repeat
                long[] pattern = {0, 1000, 500};
                
                vibrateRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (isAlarmActive && vibrator != null) {
                            vibrator.vibrate(pattern, 0); // Repeat indefinitely
                        }
                    }
                };
                
                handler.post(vibrateRunnable);
                Log.d(TAG, "Vibration started");
            }
        }
    }
    
    private void stopVibration() {
        if (vibrator != null) {
            vibrator.cancel();
            vibrator = null;
            Log.d(TAG, "Vibration stopped");
        }
        
        if (vibrateRunnable != null) {
            handler.removeCallbacks(vibrateRunnable);
            vibrateRunnable = null;
        }
    }
}
