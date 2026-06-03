# WellFlow - Android Wellness App
## Project Report

---

### Student Information
**Project Title:** WellFlow - Daily Wellness Companion  
**Course:** Android Development  
**Date:** October 2025  
**Version:** 1.0.0

---

## 1. Executive Summary

WellFlow is a comprehensive Android wellness application designed to help users manage their daily health routines through habit tracking, mood journaling, and hydration monitoring. The app implements modern Android development practices using Kotlin and Android Studio, featuring a clean Material Design interface that adapts to various device sizes and orientations.

---

## 2. App Description

### Purpose
WellFlow serves as a personal wellness companion that helps users:
- Build and maintain healthy daily habits
- Track emotional well-being through mood journaling
- Stay hydrated with customizable reminders
- Monitor progress through visual feedback

### Target Users
- Individuals looking to improve their daily wellness routines
- People interested in habit formation and tracking
- Users who want to monitor their emotional patterns
- Anyone seeking to maintain proper hydration

---

## 3. Features Implementation

### 3.1 Daily Habit Tracker ✅
**Functionality:**
- Create custom wellness habits (e.g., "Drink Water", "Meditate", "Exercise")
- Set daily target counts for each habit
- Mark habits as complete throughout the day
- View overall progress percentage
- Edit habit details (name, description, target)
- Delete habits with confirmation

**Technical Implementation:**
- RecyclerView with custom adapter for efficient list display
- Material Design cards for each habit item
- Progress bars showing individual habit completion
- SharedPreferences for data persistence
- DiffUtil for smooth list updates
- Real-time progress calculation

**User Experience:**
- Intuitive + button for adding habits
- Long-press or click to edit
- Visual feedback with progress bars and checkmarks
- Empty state message when no habits exist

### 3.2 Mood Journal with Emoji Selector ✅
**Functionality:**
- Log mood entries using 10 predefined emoji options
- Add optional notes to mood entries
- View chronological mood history
- Share mood entries via social media or messaging
- Delete mood entries

**Technical Implementation:**
- Grid layout for emoji selection (GridLayoutManager)
- Custom dialog for emoji picker
- Timestamp tracking for all entries
- Intent sharing functionality (implicit intent)
- Date grouping for mood history

**User Experience:**
- Beautiful emoji-based mood selection
- Two-step logging process (emoji selection → note addition)
- Clean timeline view of past moods
- Easy sharing with one tap
- Color-coded mood indicators

### 3.3 Hydration Reminder ✅
**Functionality:**
- Track daily water intake (glasses)
- Set customizable reminder intervals (30 min - 4 hours)
- Enable/disable reminders
- Visual progress toward daily goal
- Add or remove glasses of water

**Technical Implementation:**
- WorkManager for periodic notifications
- Custom notification channel
- BroadcastReceiver for post-reboot reminder restoration
- Slider for interval selection
- Automatic daily reset at midnight
- Permission handling for Android 13+

**User Experience:**
- Simple +/- buttons for water logging
- Circular progress visualization
- Clear goal tracking
- Settings integrated into the same screen
- Permission request with clear explanation

### 3.4 Home Screen Widget (Advanced Feature) ✅
**Functionality:**
- Displays today's habit completion percentage
- Shows completed vs. total tasks
- Updates automatically (every 30 minutes)
- Tapping widget opens the app
- Handles empty state gracefully

**Technical Implementation:**
- AppWidgetProvider implementation
- RemoteViews for widget UI
- PendingIntent for app launching
- Gradient background with Material colors
- Static update method for manual triggers

**User Experience:**
- At-a-glance progress view
- Beautiful gradient design
- Matches app's color scheme
- Resizable widget support

---

## 4. Technical Architecture

### 4.1 Project Structure
```
WellFlow/
├── Activities
│   ├── SplashActivity (entry point)
│   ├── OnboardingActivity (first-time user flow)
│   ├── SignInActivity (authentication)
│   ├── SignUpActivity (user registration)
│   └── MainActivity (main app container)
├── Fragments
│   ├── HabitsFragment
│   ├── MoodFragment
│   ├── HydrationFragment
│   └── SettingsFragment
├── Data Layer
│   ├── PreferencesManager (centralized data handling)
│   └── Models (Habit, HabitLog, MoodEntry, User)
├── Adapters
│   ├── HabitsAdapter
│   ├── MoodEntriesAdapter
│   ├── MoodSelectorAdapter
│   └── OnboardingAdapter
├── Notification
│   ├── HydrationWorker (WorkManager)
│   └── BootReceiver (BroadcastReceiver)
└── Widget
    └── HabitWidgetProvider
```

### 4.2 Data Persistence Strategy

**SharedPreferences Implementation:**
All app data is stored in SharedPreferences without using a database, as per assignment requirements.

**Data Models:**
1. **Habit**: Serialized as pipe-delimited strings
   - Format: `id|name|description|target|icon|timestamp`
   
2. **HabitLog**: Daily completion tracking
   - Format: `habitId|date|count|timestamp`
   
3. **MoodEntry**: Mood journal entries
   - Format: `id|emoji|moodName|note|timestamp|date`
   
4. **User**: Authentication data
   - Format: `email|name|password`

**Key Features:**
- Companion object methods for serialization/deserialization
- Validation on data retrieval
- Null safety with Kotlin
- Automatic daily reset for water intake

### 4.3 Navigation Flow

```
Splash Screen
    ↓
[First Launch?] → Yes → Onboarding (2 screens)
    ↓                           ↓
    No                     Sign Up/Sign In
    ↓                           ↓
[Logged In?] → No → Sign In
    ↓
   Yes
    ↓
Main Activity (Bottom Navigation)
    ├── Habits Tab
    ├── Mood Tab
    ├── Hydration Tab
    └── Settings Tab
```

### 4.4 Android Components Used

**Activities (5):**
- SplashActivity
- OnboardingActivity
- SignInActivity
- SignUpActivity
- MainActivity

**Fragments (4):**
- HabitsFragment
- MoodFragment
- HydrationFragment
- SettingsFragment

**Intents:**
- Explicit: Navigation between activities
- Implicit: Sharing mood entries (ACTION_SEND)

**Services:**
- WorkManager: Periodic hydration reminders
- BroadcastReceiver: Boot completion handling

**UI Components:**
- RecyclerView: Lists with efficient scrolling
- ViewPager2: Onboarding screens
- Bottom Navigation: Main app navigation
- Material Dialogs: User interactions
- FloatingActionButton: Quick actions
- CardView: Content containers
- ProgressBar: Visual progress indicators
- Slider: Interval selection

---

## 5. User Interface Design

### 5.1 Design Principles
- **Material Design 3**: Latest design guidelines
- **Consistent Color Scheme**: Primary indigo (#6366F1) with accent pink
- **Card-Based Layout**: All content in material cards
- **Emoji-First**: Visual, friendly representations
- **Clear Hierarchy**: Proper text sizing and spacing

### 5.2 Responsive Design

**Phone Support (Portrait & Landscape):**
- Layouts adapt to portrait orientation
- Landscape dimensions adjusted in `values-land/`
- ScrollViews for content that may overflow

**Tablet Support (7"+ screens):**
- Larger text sizes in `values-sw600dp/`
- Increased padding and margins
- Better use of screen real estate
- Multi-column grid layouts where appropriate

**Screen Size Handling:**
- Constraint layouts for flexibility
- Weight-based layouts for proportional sizing
- `wrap_content` and `match_parent` used appropriately
- No hard-coded pixel values (all in dp/sp)

### 5.3 Theme & Colors

**Primary Colors:**
- Primary: #6366F1 (Indigo)
- Primary Dark: #4F46E5
- Primary Light: #A5B4FC

**Accent Colors:**
- Accent: #EC4899 (Pink)
- Water Blue: #3B82F6

**Status Colors:**
- Success: #10B981 (Green)
- Error: #EF4444 (Red)
- Warning: #F59E0B (Orange)

---

## 6. Code Quality & Organization

### 6.1 Code Structure
- **Package Organization**: Logical grouping by feature
- **Naming Conventions**: Descriptive, following Kotlin standards
- **No Redundancy**: DRY principle applied
- **Function Size**: Small, focused functions
- **Class Responsibilities**: Single Responsibility Principle

### 6.2 Documentation
- **File Headers**: Description of each class/file
- **Function Comments**: Purpose and parameters explained
- **Inline Comments**: Complex logic explained
- **KDoc Format**: Professional documentation style

### 6.3 Best Practices Implemented
- ViewBinding instead of findViewById
- Null safety with Kotlin's type system
- Proper resource management (close cursors, clean up listeners)
- Lifecycle awareness in Fragments
- Coroutines ready architecture (though not required)
- Extension functions for reusability
- Companion objects for static utilities

---

## 7. Testing & Quality Assurance

### 7.1 Manual Testing Completed
- ✅ Splash screen displays correctly
- ✅ Onboarding flows smoothly
- ✅ Sign up creates new user
- ✅ Sign in validates credentials
- ✅ Habits can be added/edited/deleted
- ✅ Habit completion tracking works
- ✅ Mood logging with emojis functional
- ✅ Mood sharing via intents works
- ✅ Hydration tracking accurate
- ✅ Reminders fire at correct intervals
- ✅ Widget displays correct data
- ✅ Widget updates on data change
- ✅ Settings displays user info
- ✅ Logout works correctly
- ✅ Data persists across app restarts
- ✅ Portrait and landscape modes work
- ✅ Tablet layouts render correctly

### 7.2 Edge Cases Handled
- Empty states for all lists
- Permission denial handling
- Invalid input validation
- Duplicate email prevention
- Password mismatch detection
- Minimum password length enforcement
- Zero-division prevention in progress calculations
- Null safety throughout

---

## 8. Screenshots

### 8.1 Splash & Onboarding
[Screenshot Placeholder: Splash Screen]
- Shows app logo, name, and tagline on primary color background

[Screenshot Placeholder: Onboarding Screen 1]
- "Track Your Habits" with emoji icon and description

[Screenshot Placeholder: Onboarding Screen 2]
- "Monitor Your Mood" with emoji icon and description

### 8.2 Authentication
[Screenshot Placeholder: Sign In Screen]
- Email and password fields, sign in button, link to sign up

[Screenshot Placeholder: Sign Up Screen]
- Name, email, password, confirm password fields

### 8.3 Main Features
[Screenshot Placeholder: Habits Screen]
- Today's progress card, list of habits with progress bars

[Screenshot Placeholder: Add Habit Dialog]
- Name, description, target input fields

[Screenshot Placeholder: Mood Journal]
- Mood history timeline with emoji, name, timestamp, and notes

[Screenshot Placeholder: Mood Selector]
- Grid of 10 emoji mood options

[Screenshot Placeholder: Hydration Tracker]
- Water intake count, progress bar, reminder settings

[Screenshot Placeholder: Settings]
- User profile, account settings, notifications, about, logout

### 8.4 Advanced Features
[Screenshot Placeholder: Home Screen Widget]
- Widget showing habit completion percentage on home screen

[Screenshot Placeholder: Notification]
- Hydration reminder notification

---

## 9. Challenges & Solutions

### Challenge 1: Data Persistence Without Database
**Problem**: Store complex, relational data using only SharedPreferences
**Solution**: Implemented custom serialization using pipe-delimited strings with validation and helper methods in companion objects

### Challenge 2: Widget Updates
**Problem**: Widget not updating when data changes inside the app
**Solution**: Created static update method in widget provider, called from HabitsFragment when data changes

### Challenge 3: Notification Permissions (Android 13+)
**Problem**: Runtime permission required for notifications on newer Android versions
**Solution**: Implemented permission request with ActivityResultContracts, graceful handling of denial

### Challenge 4: Daily Reset Logic
**Problem**: Water intake should reset at midnight automatically
**Solution**: Store last reset date, check and reset on each access to waterIntakeToday property

### Challenge 5: Fragment State Management
**Problem**: Fragment data not persisting on configuration changes
**Solution**: Load fresh data in onViewCreated, use _binding pattern to prevent memory leaks

---

## 10. Future Enhancements

### Potential Improvements
1. **Cloud Sync**: Firebase integration for cross-device sync
2. **Charts**: MPAndroidChart integration for mood trends (library already added)
3. **Streaks**: Track consecutive days of habit completion
4. **Reminders Per Habit**: Individual reminders for specific habits
5. **Export Data**: Export habits/moods to CSV/JSON
6. **Dark Mode**: Night-friendly theme
7. **Biometric Auth**: Fingerprint/face unlock
8. **Widget Customization**: Multiple widget sizes and styles
9. **Social Features**: Share progress with friends
10. **Gamification**: Achievements and rewards system

---

## 11. Assignment Requirements Checklist

### Core Requirements
- ✅ **Daily Habit Tracker**: Add/edit/delete habits, display progress ✓
- ✅ **Mood Journal**: Emoji selector, date/time tracking, list view ✓
- ✅ **Hydration Reminder**: Notifications with WorkManager ✓
- ✅ **Advanced Feature**: Home screen widget showing completion % ✓

### Technical Requirements
- ✅ **Architecture**: Fragments and Activities for screens ✓
- ✅ **Data Persistence**: SharedPreferences (no database) ✓
- ✅ **Intents**: Explicit for navigation, implicit for sharing ✓
- ✅ **State Management**: User settings retained across sessions ✓
- ✅ **Responsive UI**: Adapts to phones, tablets, portrait, landscape ✓

### Code Quality
- ✅ **Organization**: Clean package structure ✓
- ✅ **Naming**: Descriptive variable and function names ✓
- ✅ **Comments**: Comprehensive documentation ✓
- ✅ **No Redundancy**: DRY principle applied ✓

### Functionality
- ✅ **No Critical Bugs**: App runs smoothly ✓
- ✅ **Meets Requirements**: All features implemented ✓
- ✅ **User-Friendly**: Intuitive interface ✓

### Creativity & UI
- ✅ **Clean Design**: Material Design 3 ✓
- ✅ **Intuitive**: Easy navigation ✓
- ✅ **Adaptive**: Works on different screens ✓

---

## 12. Lessons Learned

### Technical Skills Acquired
- WorkManager for reliable background tasks
- AppWidget development and lifecycle
- SharedPreferences optimization techniques
- Material Design implementation
- Fragment communication patterns
- Intent system (explicit and implicit)
- Permission handling strategies
- Responsive layout techniques

### Android Development Insights
- Importance of lifecycle management
- Benefits of ViewBinding over findViewById
- Power of Kotlin null safety
- Material Design consistency
- User experience considerations
- State preservation techniques

---

## 13. Conclusion

WellFlow successfully demonstrates comprehensive Android development skills through the implementation of a fully-functional wellness application. The app meets all assignment requirements while maintaining high code quality, user experience, and technical standards.

Key achievements include:
- Complete implementation of all required features
- Advanced widget functionality for enhanced user engagement
- Robust data persistence without database dependency
- Responsive design for various devices and orientations
- Clean, well-documented, and maintainable codebase
- Intuitive Material Design interface

The project showcases practical application of Android development principles including Activities, Fragments, Intents, SharedPreferences, WorkManager, BroadcastReceivers, and AppWidgets—all integrated into a cohesive, useful application.

---

## 14. References

- Android Developer Documentation: https://developer.android.com/
- Material Design Guidelines: https://m3.material.io/
- Kotlin Documentation: https://kotlinlang.org/docs/
- MPAndroidChart Library: https://github.com/PhilJay/MPAndroidChart
- WorkManager Guide: https://developer.android.com/topic/libraries/architecture/workmanager
- App Widgets Overview: https://developer.android.com/guide/topics/appwidgets

---

**End of Report**

*This project was developed as coursework for Android Development. All code is original and properly documented.*


