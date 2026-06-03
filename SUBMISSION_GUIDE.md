# WellFlow - Submission Guide

## 📦 How to Package for Submission

### Step 1: Clean the Project
Before creating the zip file, clean the project to remove build artifacts:

1. In Android Studio: **Build → Clean Project**
2. In Android Studio: **Build → Rebuild Project** (to ensure everything compiles)
3. Close Android Studio

### Step 2: Create Submission Package

#### Files to INCLUDE in Zip:
```
WellFlow/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       ├── res/
│   │       └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
├── PROJECT_REPORT.md
└── SUBMISSION_GUIDE.md (this file)
```

#### Files to EXCLUDE from Zip:
- `.gradle/` folder
- `.idea/` folder  
- `build/` folders (all)
- `app/build/` folder
- `.git/` folder (if exists)
- `local.properties`
- Any `.iml` files
- `.DS_Store` files (Mac)

### Step 3: Create the Zip File

**Windows:**
1. Select the project root folder `WellFlow`
2. Right-click → Send to → Compressed (zipped) folder
3. Rename to: `WellFlow_YourName_StudentID.zip`

**Mac:**
1. Right-click the `WellFlow` folder
2. Select "Compress WellFlow"
3. Rename to: `WellFlow_YourName_StudentID.zip`

**Linux:**
```bash
cd /path/to/parent/directory
zip -r WellFlow_YourName_StudentID.zip WellFlow/ -x "*/build/*" "*/.gradle/*" "*/.idea/*" "*.iml" "*/local.properties"
```

---

## 📄 Required Submission Components

### 1. Source Code (in ZIP)
- Complete Android Studio project
- All Java/Kotlin source files
- All XML resource files
- Gradle build files
- README.md

### 2. PDF Report
Convert `PROJECT_REPORT.md` to PDF:

**Method 1 - Using Markdown Preview (Recommended):**
1. Open PROJECT_REPORT.md in VS Code or similar
2. Use "Markdown PDF" extension or preview
3. Export/Print to PDF
4. Name it: `WellFlow_Report_YourName_StudentID.pdf`

**Method 2 - Using Google Docs:**
1. Copy content from PROJECT_REPORT.md
2. Paste into Google Docs
3. Apply formatting
4. Download as PDF

**Method 3 - Using Pandoc (Command Line):**
```bash
pandoc PROJECT_REPORT.md -o WellFlow_Report.pdf
```

### 3. Screenshots
Take screenshots of:
1. Splash Screen
2. Onboarding Screens (both)
3. Sign In Screen
4. Sign Up Screen
5. Habits Screen (with data)
6. Add/Edit Habit Dialog
7. Mood Journal Screen (with entries)
8. Mood Selector Dialog
9. Hydration Tracker Screen
10. Settings Screen
11. Home Screen with Widget
12. Notification example

**How to take screenshots:**
- **Android Studio Emulator**: Camera icon or Ctrl+S (Windows) / Cmd+S (Mac)
- **Physical Device**: Volume Down + Power button
- Save all in a folder named `Screenshots`

---

## ✅ Pre-Submission Checklist

### Build Verification
- [ ] Project builds without errors
- [ ] No linter warnings in critical files
- [ ] All resources referenced correctly
- [ ] Manifest file complete and valid
- [ ] Gradle files sync successfully

### Functionality Testing
- [ ] Splash screen appears on launch
- [ ] Onboarding shows for first launch only
- [ ] Sign up creates new user successfully
- [ ] Sign in validates credentials
- [ ] All four bottom navigation tabs work
- [ ] Habits can be added, edited, deleted
- [ ] Habit progress updates correctly
- [ ] Mood entries can be logged
- [ ] Mood sharing works
- [ ] Hydration tracker increments/decrements
- [ ] Hydration reminders can be enabled
- [ ] Widget can be added to home screen
- [ ] Widget shows correct percentage
- [ ] Settings displays user info
- [ ] Logout works and returns to sign in
- [ ] Data persists after app restart

### Code Quality
- [ ] All files have proper comments
- [ ] Function names are descriptive
- [ ] No unused imports or variables
- [ ] No hardcoded strings (all in strings.xml)
- [ ] Consistent code formatting
- [ ] No debug code or TODOs left

### Documentation
- [ ] README.md is complete
- [ ] PROJECT_REPORT.md is filled out
- [ ] Screenshots are taken and organized
- [ ] Code comments are comprehensive

---

## 🎯 Submission Format

### Final Submission Should Include:

1. **WellFlow_YourName_StudentID.zip**
   - Contains complete Android Studio project
   - Excludes build artifacts

2. **WellFlow_Report_YourName_StudentID.pdf**
   - Converted from PROJECT_REPORT.md
   - Includes screenshots embedded or attached

3. **Optional: Screenshots folder** (if not embedded in PDF)

### Submission Size
Expected size: 5-15 MB (depending on screenshots)

If larger than 50 MB, you likely included build folders - please exclude them.

---

## 🚀 How to Test After Unzipping

To verify your submission is complete:

1. Extract the ZIP to a new location
2. Open Android Studio
3. Open the extracted project
4. Wait for Gradle sync to complete
5. Run on emulator or device
6. Test all features

If everything works, your submission is ready!

---

## 📧 Submission Method

Submit via [your course web platform] with:
- Subject: "Android Assignment - WellFlow - YourName"
- Attach the ZIP file and PDF report
- Include any additional notes

---

## 🆘 Troubleshooting

### "Gradle sync failed"
- Ensure internet connection is available
- Check that all Gradle files are included
- Verify settings.gradle.kts is present

### "Missing resources"
- Check that entire `res/` folder is included
- Verify all drawable, layout, values folders exist

### "Cannot resolve symbol"
- Ensure `app/src/main/java/` directory structure is intact
- Check package names match directory structure

### "Module not specified"
- Verify `settings.gradle.kts` includes app module
- Check `app/build.gradle.kts` exists

---

## 📝 Important Notes

1. **Test Before Submitting**: Always test the zipped project in a fresh location
2. **File Size**: Exclude build folders to keep size reasonable
3. **Screenshots**: Take clear, high-quality screenshots
4. **Report**: Ensure PDF is readable and properly formatted
5. **Deadline**: Submit well before deadline to avoid technical issues

---

## 🎓 Viva Preparation

Be prepared to explain:

### Technical Aspects
- How SharedPreferences stores complex objects
- Why WorkManager was chosen for reminders
- How the widget updates mechanism works
- Fragment vs Activity usage decisions
- Data flow through the app

### Design Decisions
- Bottom navigation choice
- Material Design implementation
- Color scheme selection
- Emoji-based mood tracking rationale

### Code Walkthrough
- PreferencesManager implementation
- HabitsFragment logic
- Widget update mechanism
- Notification system

### Challenges Faced
- Data serialization approach
- Widget update triggering
- Permission handling for Android 13+

---

## ✨ Final Tips

1. **Start Submission Early**: Don't wait until the last minute
2. **Keep a Backup**: Save the project in multiple locations
3. **Test on Clean Install**: Verify everything works after extraction
4. **Document Issues**: Note any known limitations in the report
5. **Be Thorough**: Complete all sections of the report

---

**Good Luck with Your Submission! 🎉**

If you encounter any issues, reach out to your instructor or TA promptly.

---

*This guide is part of the WellFlow Android project submission package.*


