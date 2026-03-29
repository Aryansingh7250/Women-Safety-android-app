# 🛡️ Women Safety Shield

A comprehensive Android safety application designed to help women in emergency situations by providing quick SOS alerts, location sharing, and audio recording capabilities.

![Min SDK](https://img.shields.io/badge/Min%20SDK-26-brightgreen)
![Target SDK](https://img.shields.io/badge/Target%20SDK-34-blue)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-purple)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.02.00-orange)

## ✨ Features

### 🚨 Emergency SOS System
- **One-Tap SOS Button** - Large, animated button for quick emergency alerts
- **Countdown Timer** - 10-second countdown with cancel option before sending alerts
- **Multiple Trigger Methods**:
  - Manual button press
  - Triple press power button
  - Volume button (5 rapid presses)

### 📱 Alert Mechanisms
- **SMS Alerts** - Automatic SMS with location to all trusted contacts
- **WhatsApp Integration** - Opens WhatsApp with pre-filled emergency message
- **Real-time Location** - Shares Google Maps link with exact coordinates
- **Audio Recording** - Automatically records audio during emergencies

### 👥 Contact Management
- Add trusted contacts from phone contacts
- Mark primary contacts
- View and manage emergency contact list
- Delete contacts easily

### 📜 History Tracking
- Complete log of all SOS events
- Timestamp and location for each alert
- List of notified contacts
- Audio recording references
- View location on map with one tap

### ⚙️ Settings & Customization
- Enable/disable trigger methods
- Adjust countdown duration (5-30 seconds)
- Toggle auto-recording
- Privacy policy and terms access

### 🎨 Beautiful UI
- Modern Material 3 design
- Pink/purple gradient theme
- Smooth animations and transitions
- Intuitive navigation

## 🏗️ Architecture

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite)
- **Async**: Kotlin Coroutines & Flow
- **Navigation**: Jetpack Navigation Compose
- **Permissions**: Accompanist Permissions
- **Location**: Google Play Services Location

### Project Structure
```
app/src/main/java/com/womensafety/shield/
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── ContactDao.kt
│   │   └── HistoryDao.kt
│   └── model/
│       ├── TrustedContact.kt
│       └── SOSHistory.kt
├── service/
│   └── SOSService.kt
├── receiver/
│   ├── PowerButtonReceiver.kt
│   └── VolumeButtonReceiver.kt
├── viewmodel/
│   ├── SOSViewModel.kt
│   ├── ContactViewModel.kt
│   └── HistoryViewModel.kt
├── ui/
│   ├── screens/
│   │   ├── WelcomeScreen.kt
│   │   ├── PermissionsScreen.kt
│   │   ├── DashboardScreen.kt
│   │   ├── ContactsScreen.kt
│   │   ├── HistoryScreen.kt
│   │   └── SettingsScreen.kt
│   ├── components/
│   │   ├── SOSButton.kt
│   │   ├── ContactCard.kt
│   │   └── GradientBackground.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── MainActivity.kt
```

## 📋 Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34
- Minimum Android 8.0 (API 26)

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/Aryansingh7250/Women-Safety-android-app.git
cd Women-Safety-android-app
```

### 2. Open in Android Studio
- Open Android Studio
- Select "Open an Existing Project"
- Navigate to the cloned directory
- Wait for Gradle sync to complete

### 3. Build and Run
```bash
./gradlew assembleDebug
```
Or use Android Studio's Run button (Shift + F10)

### 4. Grant Permissions
On first launch, the app will request necessary permissions:
- Location (Fine & Coarse)
- SMS
- Phone
- Microphone
- Camera
- Notifications

## 📱 How to Use

### Setting Up
1. **Launch the app** - Welcome screen appears
2. **Grant permissions** - Allow all requested permissions
3. **Add contacts** - Navigate to Contacts and add trusted contacts
4. **Configure settings** - Adjust trigger methods and countdown duration

### In an Emergency
1. **Press the SOS button** on the dashboard
2. **Wait for countdown** or press "Send Now"
3. **Alerts sent automatically**:
   - SMS to all contacts with location
   - WhatsApp messages
   - Audio recording starts
4. **Cancel if needed** - Press cancel during countdown

### Alternative Triggers
- **Power Button**: Press power button 3 times rapidly
- **Volume Button**: Press volume up 5 times quickly

## 🔒 Permissions Explained

| Permission | Purpose |
|------------|---------|
| Location | Share your location in emergency alerts |
| SMS | Send emergency text messages |
| Phone | Make emergency calls if needed |
| Microphone | Record audio during emergencies |
| Camera | Capture photos/videos (future feature) |
| Notifications | Show SOS status notifications |
| Foreground Service | Keep SOS service running |

## 🛠️ Configuration

### Customizing Countdown Duration
Navigate to Settings → Countdown Duration and select:
- 5 seconds
- 10 seconds (default)
- 15 seconds
- 20 seconds
- 30 seconds

### Enabling/Disabling Triggers
Settings → Emergency Triggers:
- Toggle Power Button trigger
- Toggle Volume Button trigger

## 📦 Dependencies

```kotlin
// Compose
androidx.compose:compose-bom:2024.02.00
androidx.compose.material3:material3
androidx.compose.material:material-icons-extended

// Core
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.activity:activity-compose:1.8.2

// Navigation
androidx.navigation:navigation-compose:2.7.6

// Room Database
androidx.room:room-runtime:2.6.1
androidx.room:room-ktx:2.6.1

// Location Services
com.google.android.gms:play-services-location:21.1.0

// Permissions
com.google.accompanist:accompanist-permissions:0.34.0

// DataStore
androidx.datastore:datastore-preferences:1.0.0
```

## 🎨 Color Palette

```kotlin
BabyPink = #FFC1E3
HotPink = #FF4FA7
Lavender = #D9C2FF
SoftPurple = #B28CFF
DeepPink = #FF1493
RoseGold = #FFB6C1
```

## 🔮 Future Enhancements

- [ ] Camera integration for photo/video capture
- [ ] Background location tracking
- [ ] Shake to trigger SOS
- [ ] Live location sharing
- [ ] Emergency call integration
- [ ] Multi-language support
- [ ] Dark mode
- [ ] Widget for quick access
- [ ] Fake call feature
- [ ] Safe zone alerts

## 🐛 Known Issues

- WhatsApp integration requires WhatsApp to be installed
- Power button trigger may not work on all devices due to manufacturer restrictions
- Background location requires additional permission on Android 10+

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

Copyright (c) 2024 Chandrakant Singh. All rights reserved.

## 👥 Authors

- **Chandrakant Singh** - *Creator and Lead Developer*

## 🙏 Acknowledgments

- Material Design 3 guidelines
- Jetpack Compose documentation
- Android developer community
- All contributors and testers

## 📞 Support

For support, email support@womensafetyshield.com or open an issue in the repository.

## ⚠️ Disclaimer

This app is designed to assist in emergency situations but should not be relied upon as the sole means of emergency communication. Always call local emergency services (911, 112, etc.) when in immediate danger.

---

**Made with 💖 for women's safety by Chandrakant Singh**

*Stay Safe, Stay Strong* 🛡️

© 2024 Chandrakant Singh. All Rights Reserved.
