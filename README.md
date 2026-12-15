# PetCare

PetCare is an Android app for looking after your pets in one place. You can keep a profile for each pet, schedule feeding and care routines, get a reminder when something is due, and record what you spend.

Sign-in uses Firebase (email and password). Pets, routines, expenses, photos, and your profile stay on the phone in a local database.

| | |
| --- | --- |
| Package | `com.example.petcare` |
| Version | 1.0 |
| Minimum Android | 7.0 (API 24) |

## What you can do

**Home** opens after you sign in. It shows a greeting, today’s date, how many pets and routines you have, how many routines are done, anything overdue, a progress bar, this month’s spending, a daily care tip, your pets, and today’s routines. From here you can jump to add a pet, add a routine, or open the other sections.

**Pets.** Add a dog, cat, or bird. Each pet can have a photo, breed, age, gender, weight, favorite food, allergies, and notes. Tap a pet to open its profile. Long-press or use the delete action on the list to remove one.

**Routines.** Add a task with a title, description, date, and time. Repeat can be none, daily, or weekly. Mark a routine done, edit it, or delete it. When the time arrives, PetCare shows a notification. Daily and weekly routines are scheduled again after the reminder fires. Reminders are restored after the phone reboots.

**Delegate by SMS.** From the routines screen you can text a routine to someone else. The phone asks for SMS permission only when you do this. A SIM is not required to use the rest of the app.

**Expenses.** Log a cost as Food, Vet, Grooming, Toys, Medication, or Other. Attach it to a pet, or leave it as a general expense. The screen shows the full total and this month’s total. You can also open expenses for a single pet. Tap an expense to edit it; long-press to delete it.

**Profile.** Change your name, email, phone, and photo. Change your password, see counts for pets, routines, completed routines, and spending, and sign out.

**Account.** Create an account with name, email, and password. PetCare sends a verification email. Sign in with that email and password. If you forget the password, the app emails a Firebase reset link. After five wrong passwords, sign-in pauses for 30 seconds.

## Screens

1. Splash, then Welcome if you are signed out
2. Register, Login, and Forgot password
3. Home
4. My Pets and Pet profile
5. Tasks and routines
6. Expenses
7. Profile

The bottom bar moves between Home, Pets, Routines, Expenses, and Profile.

## Run the project

You need Android Studio with Android SDK 36, JDK 11 or newer, and a Firebase project.

1. Clone this repo and open it in Android Studio.
2. In the [Firebase console](https://console.firebase.google.com/), add an Android app with package name `com.example.petcare`.
3. Turn on **Authentication → Sign-in method → Email/Password**.
4. Download `google-services.json` and put it in `app/google-services.json`.
5. Sync Gradle and run the `app` configuration on a phone or emulator with Android 7.0 or newer.

On Android 13 and newer, allow notifications so routine reminders can show. Some phones also ask you to allow alarms.

## How it is built

| Piece | Used for |
| --- | --- |
| Java 11 | App code |
| XML layouts, Material, AppCompat | Screens |
| Firebase Authentication | Email sign-in, verification, and password reset |
| SQLite (`petcare.db`) | Users, pets, tasks, and expenses on the device |
| SharedPreferences | Who is signed in |
| AlarmManager | Routine reminders |

The database tables are `users`, `pets`, `tasks`, and `expenses`. App updates add new columns without deleting existing rows. Uninstalling the app deletes the local database. The Firebase account stays in the Firebase project.

Local password copies are hashed with PBKDF2. Firebase stores the password used to sign in.

| Permission | Used for |
| --- | --- |
| Internet | Signing in |
| Notifications | Routine reminders |
| Boot completed | Putting reminders back after a restart |
| Send SMS | Texting a routine to someone else |
