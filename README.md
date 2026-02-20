# FUSION - Sensor Fusion with GPS on Mobile

> فيوشن — دمج المستشعرات مع GPS على الجوال

Android app that fuses phone sensors (accelerometer, gyroscope, compass) with GPS to display a unified position and orientation.

تطبيق أندرويد يدمج مستشعرات الهاتف (تسارع، جيروسكوب، بوصلة) مع GPS لعرض موقع واتجاه موحّد.

## Components / المكونات

| Component | Description |
|-----------|-------------|
| **Fused Location Provider** | Uses Google Play Services FLP as primary location source (highest accuracy). Falls back to raw GPS if unavailable. |
| **SensorFusion** | Custom complementary filter for orientation (Roll, Pitch, Yaw) and Dead Reckoning when GPS is lost. |
| **RLDriftCorrector** | RL-based drift corrector that activates when GPS signal is lost. |
| **MainActivity** | Reads sensors and location (FLP or GPS), displays position, accuracy, and orientation. |

## Requirements

- Android Studio (Arctic Fox or later)
- JDK 17 (bundled with Android Studio as JBR)
- Android SDK with minSdk 24, compileSdk 35
- Physical device recommended (sensors + GPS work better than emulator)

## Getting Started / التشغيل

1. Open the project in Android Studio.
2. Grant **Location** permission to the app.
3. Run on a physical device for best sensor/GPS results.

## Command-Line Build (Windows) / البناء من سطر الأوامر

**Simplest way:** Double-click **`build.bat`** and wait for BUILD SUCCESSFUL.

**Manual CMD:**
```cmd
cd /d <YOUR_PROJECT_PATH>
gradlew.bat assembleDebug
```

APK output: `app\build\outputs\apk\debug\app-debug.apk`

See `docs/how_to_build.txt` for detailed steps.

## Testing Fusion Accuracy / اختبار الفيوجن

- The app displays "Fused Google (GPS+Sensors)" when using FLP, and accuracy in meters (lower is better, e.g. 3m = excellent).
- Compare with **GPSTest** app from Google Play to compare satellite signals and Fused vs GNSS accuracy.

## RL Drift Correction / التصحيح بالذكاء الاصطناعي

When **GPS is lost**, the RL drift corrector activates: a small neural network takes sensor features and time since GPS loss, outputting a correction (delta-lat, delta-lon) to improve Dead Reckoning position.

### Training the Model (Python)

1. Install dependencies:
   ```bash
   cd rl_training && pip install -r requirements.txt
   ```
2. Run training (generates synthetic data if no real data provided):
   ```bash
   python train_rl.py --steps 50000 --out-dir output
   ```
3. Copy weights to the app:
   - Copy `rl_training/output/rl_weights.json` to `app/src/main/assets/rl_weights.json`
   - The app will automatically load weights and enable the RL corrector when GPS is lost.

### Model Architecture

- **State**: 12 features (time since GPS loss, speed, heading, accel/gyro stats, angles, pre-loss speed)
- **Action**: Continuous correction (delta-lat, delta-lon) bounded to +/-0.0001 degrees
- **Reward**: Negative distance error between corrected position and ground truth (GPS)

For real-data training: record trajectories (GPS + sensors), create `data_segments`, and pass them to `FusionDriftEnv` in `train_rl.py`.

---

## Future Use (Drone) / الاستخدام لاحقاً

The same `SensorFusion`, `FusionState`, and `RLDriftCorrector` modules can be used in a mobile-based drone control system: call `getFusionState()` and use the result in the control loop.

## Build Scripts

| Script | Purpose |
|--------|---------|
| `build.bat` | Quick debug build with auto-detected JAVA_HOME |
| `build_short_path.ps1` | Build using short Gradle cache path (avoids Windows long path errors) |
| `clean_and_build.bat` / `.ps1` | Clean Gradle transform cache then build |
| `clean_gradle_cache.ps1` | Full cache clean + build with dependency refresh |
| `scripts/set_gradle_cache.bat` | Set GRADLE_USER_HOME to C:\g (one-time setup) |
