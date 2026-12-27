# Purrfect Care (Java + XML)

Native Android version of the cat appointment app. This project was built with Java activities, Android XML layouts, and Android's built-in SQLite database.


## Screens and source files

- `SplashActivity`, `LoginActivity`, and `RegisterActivity`: launch, sign-in, and account creation.
- `HomeActivity`: cat gallery, popular services, bookings report, profile, and log out.
- `BookingActivity`: create or update an appointment; choose a cat, service, date, and time; calculate the displayed price; reset fields.
- `DatabaseHelper`: SQLite schema and account/appointment insert, query, update, and delete operations.
- `app/src/main/res/layout`: XML layouts for the screens and reusable cat, service, and booking cards.

## Appointment services

Bath & brush: $25; Gentle grooming: $35; Wellness check: $20; Nail trim: $15.

Data is stored locally on the device.
