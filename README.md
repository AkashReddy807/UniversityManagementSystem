# University Management System

An Android app built to help universities manage timetables, faculty assignments, student records, and attendance — both the old-fashioned way (manual roll call) and using face recognition.

## What This Project Is

This app was built as a college project to solve a real problem most universities face — keeping track of classes, teachers, students, and attendance on paper (or scattered spreadsheets) is slow and error-prone. Instead of juggling multiple registers, this app brings everything into one place on your phone.

The app supports three types of users: **Admin (HOD)**, **Faculty**, and **Student**. Each gets their own dashboard with the tools they need. The admin sets up timetables and assigns teachers. Faculty can mark attendance and view their schedule. Students can check their timetable and see how many classes they've attended.

On top of the normal way of marking attendance, the app also lets faculty take a group photo and mark attendance automatically using face detection. So if a teacher wants to save time, they just snap a picture and the app figures out who's present.

## Features

- **Role-based login** — Separate sign-up and login for Admin, Faculty, and Students
- **Timetable management** — Admins can create and edit timetables using a web-based editor inside the app
- **Faculty assignment** — Admins can assign teachers to specific subjects, semesters, and rooms
- **Manual attendance** — Faculty can mark students present or absent for a class
- **Face recognition attendance** — Take a group photo and let the app detect and mark attendance automatically
- **Student dashboard** — Students can view their personal timetable and attendance history
- **Offline support** — Data is saved on your phone using Room database, so it works even without internet
- **Cloud sync** — Data gets synced to Firebase Firestore when online

## Technologies Used

- **Kotlin** — Main programming language
- **Jetpack Compose** — For building the user interface (Material 3 design)
- **Room Database** — Local storage on the phone
- **Firebase Firestore** — Cloud database for syncing data
- **Firebase Authentication** — Login/signup using email and password
- **ML Kit Face Detection** — Detects faces in group photos
- **TensorFlow Lite (FaceNet)** — Generates face embeddings for recognizing students
- **CameraX** — Camera functionality for taking attendance photos
- **Android KeyStore + AES-256** — Encrypts face data for privacy
- **Gradle** — Build system
- **Navigation Compose** — For moving between screens

## Project Structure

```
app/
├── src/main/java/com/example/universitymanagementsystem/
│   ├── MainActivity.kt          — App entry point and navigation setup
│   ├── Screen.kt                — Defines all screen routes
│   ├── MyApp.kt                 — Application class (Firebase init)
│   ├── AppColors.kt             — Color theme for the app
│   ├── CommonUI.kt              — Shared UI components
│   ├── data/                    — Database, DAOs, repositories
│   ├── face/                    — Face registration screens
│   ├── ml/                      — ML face detection & recognition models
│   ├── ui/                      — UI screens (organized by feature)
│   ├── viewmodel/               — ViewModels for each screen
│   ├── *Screen.kt               — All screen composables (login, dashboard, etc.)
│   └── *ViewModel.kt            — Logic for each screen
├── src/main/res/                — Images, colors, string resources
├── src/main/assets/             — TFLite model (facenet.tflite), HTML assets
└── build.gradle.kts             — Dependencies and build config
```

## Installation

Since this is an Android project, you'll need Android Studio to run it.

1. **Download the code**  
   Clone or download this repository to your computer.

2. **Open in Android Studio**  
   Launch Android Studio, click "Open", and select the project folder.

3. **Set up Firebase**  
   - Go to the [Firebase Console](https://console.firebase.google.com) and create a project
   - Enable **Email/Password authentication** under Authentication
   - Create a **Firestore Database**
   - Download the `google-services.json` file and place it in the `app/` folder
   - (The `google-services.json` is already referenced in build.gradle.kts, so you just need to replace it with your own)

4. **Build and run**  
   Connect an Android phone (or start an emulator) and click the Run button in Android Studio.

> **Note:** The app targets Android 14+ but supports devices running Android 7.0 and above (minSdk = 24).

## How to Use

1. Open the app. You'll see a home screen with **Sign Up** and **Login** buttons.
2. **New user?** Tap Sign Up and choose your role — Admin, Faculty, or Student. Fill in the details.
3. **Admin (HOD):** After logging in, you can create timetables, assign faculty to subjects, and view student lists.
4. **Faculty:** After logging in, you can view your timetable, mark attendance (manually or by taking a group photo), and see the students in your class.
5. **Student:** After logging in, you can view your class timetable and check your attendance record.
6. **Face registration:** Students need to register their face through the app (by taking a selfie) before the faculty can use face recognition to mark their attendance.

## User Roles

**Admin / HOD**
- Creates and edits timetables for each department and semester
- Assigns faculty members to specific subjects and class slots
- Views the list of students in each class

**Faculty**
- Views their personal weekly timetable
- Marks attendance for their class — either manually (checking names) or by taking a group photo (face recognition)
- Can see the list of students in their assigned classes

**Student**
- Registers their account and face (selfie) for biometric attendance
- Views their class timetable
- Checks their attendance percentage

## Screenshots

*(Add screenshots here once they are available. You can insert images using the following format:)*

```
![Home Screen](screenshots/home.png)
![Login Screen](screenshots/login.png)
![Timetable View](screenshots/timetable.png)
![Attendance Marking](screenshots/attendance.png)
```

## Future Improvements

- Push notifications to remind faculty and students about upcoming classes
- Export attendance reports as PDF or Excel files
- Add an admin dashboard with analytics (total students, attendance trends, etc.)
- Support for multiple departments with cross-department timetable sharing
- Improve the face recognition accuracy in low-light conditions
- Let students mark their own attendance using face recognition at the start of class

## Author

**Vaishnavi Dasyam**  
dasyam.vaishnavi12@gmail.com






