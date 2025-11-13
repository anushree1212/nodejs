# Battery Alarm App

An Android application that monitors your phone's battery level and triggers an alarm when it reaches 90% charge. The alarm continues until manually stopped or the charger is unplugged, helping preserve battery health by preventing overcharging.

## Features

- 🔋 **Smart Battery Monitoring**: Automatically detects when battery reaches 90% while charging
- 🔒 **Lock Screen Support**: Works even when the phone is locked using foreground service
- 🚨 **Persistent Alarm**: Alarm repeats until manually stopped or charger is unplugged
- 🔊 **Audio & Vibration**: Uses system alarm sound and vibration patterns
- 📱 **Full Screen Alert**: Shows full-screen alarm activity that bypasses lock screen
- ⚡ **Automatic Management**: Starts monitoring when charger is connected, stops when disconnected

## Technical Implementation

### Core Components

1. **MainActivity.java**: Main UI for enabling/disabling battery monitoring and managing permissions
2. **BatteryMonitorService.java**: Foreground service that runs continuously to monitor battery
3. **BatteryReceiver.java**: BroadcastReceiver that listens for battery level changes and power events
4. **AlarmActivity.java**: Full-screen activity that displays the alarm when 90% is reached
5. **AlarmManager.java**: Manages alarm sound and vibration functionality

### Key Features

- **Foreground Service**: Ensures monitoring continues even when app is closed
- **BroadcastReceiver**: Efficiently monitors battery changes without polling
- **Wake Lock**: Keeps device awake during alarm to ensure user notification
- **Full Screen Intent**: Shows alarm even on locked devices
- **Permission Management**: Handles notification and overlay permissions properly

### Permissions Required

- `BATTERY_STATS`: Monitor battery level
- `WAKE_LOCK`: Keep device awake during alarm
- `FOREGROUND_SERVICE`: Run background monitoring service
- `POST_NOTIFICATIONS`: Show notifications (Android 13+)
- `SYSTEM_ALERT_WINDOW`: Display alarm over lock screen
- `VIBRATE`: Vibrate device during alarm

## Setup Instructions

### Prerequisites

- Android Studio Arctic Fox or later
- Android SDK API 21+ (Android 5.0+)
- Target SDK 34 (Android 14)

### Installation

1. **Clone/Download the Project**
   ```bash
   git clone <repository-url>
   cd BatteryAlarmApp
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the `BatteryAlarmApp` folder
   - Click "OK"

3. **Sync Project**
   - Android Studio will automatically sync Gradle files
   - Wait for the sync to complete

4. **Build and Run**
   - Connect an Android device or start an emulator
   - Click the "Run" button or press Shift+F10
   - The app will install and launch on your device

### First Time Setup

1. **Grant Permissions**
   - Open the app
   - Tap "Grant Permissions" if prompted
   - Allow notification permissions (Android 13+)
   - Allow "Display over other apps" permission

2. **Enable Monitoring**
   - Toggle the "Enable Battery Monitoring" switch
   - The service will start and show a persistent notification

3. **Test the Alarm**
   - Connect your charger
   - The app will monitor battery level
   - When it reaches 90%, the alarm will trigger

## Usage

### Normal Operation

1. **Start Monitoring**: Toggle the switch in the main app to enable battery monitoring
2. **Charge Your Phone**: Connect the charger - monitoring begins automatically
3. **Alarm Triggers**: When battery reaches 90%, a full-screen alarm appears with sound and vibration
4. **Stop Alarm**: Tap the "STOP ALARM" button or tap anywhere on the screen
5. **Auto-Stop**: Alarm automatically stops when charger is unplugged

### Background Operation

- The app runs a foreground service that continues monitoring even when the app is closed
- A persistent notification shows that monitoring is active
- The service automatically starts when the charger is connected
- The service stops when monitoring is disabled or charger is unplugged

## Customization

### Changing Battery Threshold

To modify the 90% threshold, edit the `BATTERY_THRESHOLD` constant in `BatteryReceiver.java`:

```java
private static final int BATTERY_THRESHOLD = 90; // Change this value
```

### Customizing Alarm Sound

The app uses the system default alarm sound. To use a custom sound, modify the `startSound()` method in `AlarmManager.java`.

### UI Customization

- Colors: Edit `res/values/colors.xml`
- Strings: Edit `res/values/strings.xml`
- Layouts: Modify `res/layout/activity_main.xml` and `res/layout/activity_alarm.xml`

## Troubleshooting

### Common Issues

1. **Alarm Not Triggering**
   - Ensure all permissions are granted
   - Check that the service is running (notification should be visible)
   - Verify battery optimization is disabled for the app

2. **Service Stops Unexpectedly**
   - Disable battery optimization for the app in system settings
   - Add the app to the "Never sleeping apps" list (Samsung devices)
   - Ensure "Auto-start" is enabled (some manufacturers)

3. **Alarm Not Showing on Lock Screen**
   - Grant "Display over other apps" permission
   - Ensure notification permissions are granted
   - Check that "Show on lock screen" is enabled for notifications

### Device-Specific Settings

**Samsung Devices:**
- Settings > Apps > Battery Alarm > Battery > Optimize battery usage > Turn off
- Settings > Device care > Battery > More battery settings > Never sleeping apps > Add app

**Xiaomi/MIUI:**
- Settings > Apps > Manage apps > Battery Alarm > Battery saver > No restrictions
- Settings > Apps > Manage apps > Battery Alarm > Autostart > Enable

**Huawei/EMUI:**
- Settings > Apps > Apps > Battery Alarm > Battery > Ignore battery optimizations
- Settings > Apps > Apps > Battery Alarm > Permissions > Allow all

## Architecture

### Service Lifecycle

1. User enables monitoring → `BatteryMonitorService` starts
2. Service registers `BatteryReceiver` for battery events
3. When charging and 90% reached → Alarm triggers
4. User stops alarm or unplugs charger → Alarm stops
5. User disables monitoring → Service stops

### Data Flow

```
Battery Change → BroadcastReceiver → Check Level → Trigger Alarm → AlarmActivity
                                                 ↓
Power Events → BroadcastReceiver → Update State → Stop/Start Alarm
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly on different devices
5. Submit a pull request

## License

This project is open source and available under the MIT License.

## Support

For issues, questions, or contributions, please create an issue in the repository or contact the development team.
