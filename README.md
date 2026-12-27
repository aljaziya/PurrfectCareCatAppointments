# Purrfect Care (Java + XML)

Native Android version of the cat appointment app. This project was built from scratch with Java activities, Android XML layouts, and Android's built-in SQLite database. It does not use Flutter or external app libraries.

## Open and run in Android Studio

1. Extract the ZIP file.
2. In Android Studio choose **Open** and select the extracted `PurrfectCareJava` folder (the folder with `settings.gradle`).
3. Let Android Studio sync Gradle. If asked for an SDK, install Android SDK Platform 35.
4. Select an Android emulator or connect a phone with USB debugging enabled.
5. Press the green **Run** button. Android Studio launches `SplashActivity`, which is the app entry point.

Android Studio and its Android SDK are needed to run from source. The included `ready_to_run/PurrfectCare-debug.apk` is a prebuilt debug build that can be installed directly on an Android device.

## Screens and source files

- `SplashActivity`, `LoginActivity`, and `RegisterActivity`: launch, sign-in, and account creation.
- `HomeActivity`: cat gallery, popular services, bookings report, profile, and log out.
- `BookingActivity`: create or update an appointment; choose a cat, service, date, and time; calculate the displayed price; reset fields.
- `DatabaseHelper`: SQLite schema and account/appointment insert, query, update, and delete operations.
- `app/src/main/res/layout`: XML layouts for the screens and reusable cat, service, and booking cards.

## Appointment services

Bath & brush: $25; Gentle grooming: $35; Wellness check: $20; Nail trim: $15.

Data is stored locally on the device. This prototype does not connect to a hosted web service.
