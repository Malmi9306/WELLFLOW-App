# WellFlow - Daily Wellness Companion

An Android app for managing personal wellness and daily health routines, built with Kotlin and Android Studio.

## 📱 Features

### Core Features

1. **Daily Habit Tracker**
   - Add, edit, and delete daily wellness habits
   - Set custom targets for each habit
   - Track daily progress with visual indicators
   - View completion percentage for the day

2. **Mood Journal with Emoji Selector**
   - Log moods using emoji-based selection
   - Add optional notes to mood entries
   - View mood history with timestamps
   - Share mood entries via implicit intents

3. **Hydration Reminder**
   - Track daily water intake
   - Set customizable reminder intervals
   - Receive notifications using WorkManager
   - Visual progress tracking

### Advanced Features

4. **Home Screen Widget**
   - Displays today's habit completion percentage
   - Updates automatically throughout the day
   - Quick access to the app via widget tap

## 🛠️ Technical Implementation

### Architecture
- **Activities & Fragments**: Modular navigation with MainActivity hosting multiple fragments
- **Bottom Navigation**: Easy switching between Habits, Mood, Hydration, and Settings
- **Splash Screen**: App entry with onboarding flow for new users
- **Authentication**: Sign In/Sign Up functionality with user session management

### Data Persistence
- **SharedPreferences**: All user data stored locally without database
- Efficient data serialization for complex objects
- State management across app sessions
- Daily data reset functionality

### Key Android Components
- **WorkManager**: Periodic hydration reminders that survive app restarts
- **Notifications**: Custom notification channel with actionable alerts
- **Intents**: 
  - Explicit intents for navigation
  - Implicit intents for sharing mood entries
- **BroadcastReceiver**: Restore reminders after device reboot
- **AppWidget**: Home screen widget for habit progress

### UI/UX Features
- **Material Design 3**: Modern, clean interface
- **Responsive Layouts**: Adapts to phones, tablets, portrait & landscape
- **ViewPager2**: Smooth onboarding experience
- **RecyclerView**: Efficient list displays with DiffUtil
- **Custom Dialogs**: Material themed dialogs for user interactions
- **Progress Indicators**: Visual feedback for habit and hydration progress

## 📦 Dependencies

```gradle
- AndroidX Core KTX
- AppCompat & Material Components
- Fragment & Navigation
- ViewPager2 for onboarding
- WorkManager for background tasks
- MPAndroidChart (prepared for future mood trends)
- DotsIndicator for onboarding
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Minimum SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Kotlin 1.9.21+

### Installation
1. Clone this repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Run on an emulator or physical device

### First Launch
1. Complete the 2-screen onboarding tutorial
2. Create an account or sign in
3. Start adding your wellness habits
4. Enable hydration reminders
5. Add the home screen widget (optional)

## 📝 Project Structure

```
app/
├── src/main/
│   ├── java/com/wellflow/app/
│   │   ├── data/
│   │   │   ├── model/          # Data models (Habit, MoodEntry, User)
│   │   │   └── PreferencesManager.kt
│   │   ├── notification/        # WorkManager & BroadcastReceiver
│   │   ├── ui/
│   │   │   ├── adapters/       # RecyclerView adapters
│   │   │   ├── auth/           # Sign In/Up activities
│   │   │   ├── fragments/      # Main app fragments
│   │   │   ├── main/           # MainActivity
│   │   │   ├── onboarding/     # Onboarding screens
│   │   │   └── splash/         # Splash screen
│   │   └── widget/             # Home screen widget
│   └── res/
│       ├── drawable/           # Vector icons
│       ├── layout/             # XML layouts
│       ├── menu/               # Bottom navigation menu
│       ├── values/             # Strings, colors, themes, dimensions
│       ├── values-sw600dp/     # Tablet-specific resources
│       ├── values-land/        # Landscape-specific resources
│       └── xml/                # Widget & backup configs
```

## 📊 Data Models

### Habit
- ID, name, description, target per day, icon, creation timestamp
- Stored in SharedPreferences as pipe-delimited strings

### HabitLog
- Habit ID, date, completion count, timestamp
- Tracks daily progress for each habit

### MoodEntry
- ID, emoji, mood name, note, timestamp, date
- 10 predefined mood options available

### User
- Email, name, password (hashed in production)
- Simple authentication system

## 🎨 UI Highlights

- **Consistent Color Scheme**: Primary indigo with accent pink
- **Card-Based Design**: Material cards for all content sections
- **Emoji Icons**: User-friendly emoji representations
- **Progress Visualization**: Horizontal progress bars and percentage displays
- **Empty States**: Helpful messages when no data exists

## 📱 Permissions Required

- `POST_NOTIFICATIONS` - For hydration reminders (Android 13+)
- `SCHEDULE_EXACT_ALARM` - For precise reminder timing
- `VIBRATE` - For notification vibrations
- `RECEIVE_BOOT_COMPLETED` - To restore reminders after reboot

## 🔄 State Management

- User authentication state persisted across sessions
- Onboarding completion flag
- Daily water intake resets automatically at midnight
- Habit logs organized by date
- Widget updates automatically when habits change

## 🎯 Assignment Requirements Fulfilled

✅ Daily Habit Tracker with add/edit/delete  
✅ Mood Journal with emoji selector  
✅ Hydration Reminder with notifications  
✅ Home Screen Widget (Advanced Feature)  
✅ Activities & Fragments architecture  
✅ SharedPreferences for data persistence  
✅ Explicit & Implicit intents  
✅ State management across sessions  
✅ Responsive UI for phones & tablets, portrait & landscape  
✅ Material Design with clean UI  
✅ Well-documented code with comments  

## 👨‍💻 Development Notes

### Code Quality
- Follows Kotlin coding conventions
- Descriptive variable and function names
- Comprehensive inline comments
- Organized package structure
- No redundant code

### Best Practices
- ViewBinding for type-safe view access
- DiffUtil for efficient RecyclerView updates
- Proper lifecycle management in fragments
- Permission handling for Android 13+
- WorkManager for reliable background tasks

## 🐛 Known Limitations

- Simple password storage (use encryption in production)
- No cloud sync (local storage only)
- Widget updates every 30 minutes (Android limitation)
- No export/import functionality

## 📄 License

This project is developed as coursework for Android Development.

## 🙏 Acknowledgments

- Material Design Icons
- MPAndroidChart library
- DotsIndicator library
- Android Developer Documentation

---

**Version**: 1.0.0  
**Last Updated**: October 2025  
**Developed with**: Android Studio & Kotlin


