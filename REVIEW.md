# Review Instructions - FUSION Project

## Project Description
Android app for sensor fusion with GPS, with RL-based drift correction when GPS signal is lost.

تطبيق أندرويد لدمج المستشعرات مع GPS (فيوشن) مع تصحيح انجراف بالتعلم المعزز (RL) عند فقدان الإشارة.

## Key Areas for Review
- **SensorFusion.kt**: Orientation filter accuracy (Roll, Pitch, Yaw) and Dead Reckoning calculation.
- **RLDriftCorrector.kt**: State vector construction and correction inference (delta-lat, delta-lon).
- **MainActivity.kt**: Fused Location Provider usage and sensor-to-fusion binding.
- **Android Permissions**: ACCESS_FINE_LOCATION only, no WiFi or Bluetooth for location.

## Conventions
- Comments and documentation in Arabic and English.
- Kotlin, minSdk 24, compileSdk 35.

## Ignore in Review
- `build/`, `.gradle/`, build outputs.
- `rl_training/output/` (RL training outputs).
