# CampusShare – Student Resource Sharing Application

A complete Android application for Diploma College students (K Scheme – Maharashtra MSBTE) to upload, browse, and download study materials.

---

## 📁 Project Structure

```
CampusShare/
├── app/
│   ├── build.gradle                    ← App-level dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/campusshare/
│       │   ├── activities/
│       │   │   ├── SplashActivity.java
│       │   │   ├── LoginActivity.java
│       │   │   ├── RegisterActivity.java
│       │   │   ├── HomeActivity.java
│       │   │   ├── BranchActivity.java
│       │   │   ├── SemesterActivity.java
│       │   │   ├── SubjectActivity.java
│       │   │   ├── MaterialListActivity.java
│       │   │   ├── UploadActivity.java
│       │   │   └── MyDownloadsActivity.java
│       │   ├── adapters/
│       │   │   ├── SimpleListAdapter.java
│       │   │   ├── MaterialAdapter.java
│       │   │   └── DownloadedFileAdapter.java
│       │   ├── models/
│       │   │   ├── Material.java
│       │   │   └── DownloadedFile.java
│       │   └── utils/
│       │       ├── AcademicData.java    ← All hardcoded branch/semester/subject data
│       │       ├── NetworkUtils.java
│       │       └── FileUtils.java
│       └── res/
│           ├── layout/                 ← All XML layouts
│           ├── drawable/               ← Vector icons and shapes
│           ├── values/                 ← colors, strings, themes, dimens
│           ├── menu/                   ← Toolbar menu
│           └── xml/                    ← FileProvider paths, backup rules
├── build.gradle                        ← Project-level build file
└── settings.gradle
```

---

## 🔥 Firebase Setup (REQUIRED – Step-by-Step)

### Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click **Add project** → Name it `CampusShare`
3. Disable Google Analytics (optional) → Click **Create project**

### Step 2: Register Android App
1. Click the **Android** icon (</>) in the Firebase console
2. **Package name:** `com.campusshare`
3. **App nickname:** CampusShare
4. Click **Register app**

### Step 3: Download google-services.json
1. Download `google-services.json`
2. Place it in: `CampusShare/app/google-services.json`
   ⚠️ This file is REQUIRED. The app will not build without it.

### Step 4: Enable Firebase Authentication
1. In Firebase Console → **Authentication** → **Get Started**
2. Click **Email/Password** → Enable → **Save**

### Step 5: Set Up Firestore Database
1. Firebase Console → **Firestore Database** → **Create database**
2. Choose **Start in test mode** (for development)
3. Select a region close to India (e.g., `asia-south1`)
4. Click **Enable**

#### Firestore Security Rules (Recommended for Production)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Users can read/write their own profile
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    // All authenticated users can read materials
    // Only authenticated users can upload
    match /materials/{docId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null
                             && request.auth.uid == resource.data.uploadedBy;
    }
  }
}
```

### Step 6: Set Up Firebase Storage
1. Firebase Console → **Storage** → **Get Started**
2. Choose **Start in test mode** → Select region → Click **Done**

#### Storage Security Rules (Recommended)
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /materials/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null
                   && request.resource.contentType == 'application/pdf'
                   && request.resource.size < 20 * 1024 * 1024; // Max 20MB
    }
  }
}
```

---

## 🚀 Opening in Android Studio

1. Open **Android Studio** (Hedgehog or newer recommended)
2. File → **Open** → Select the `CampusShare` folder
3. Wait for Gradle sync to complete
4. Add your `google-services.json` to `app/` folder
5. Click **Run** ▶ or press `Shift+F10`

---

## 📱 App Flow

```
SplashActivity
    ↓ (auto-check login)
LoginActivity ←→ RegisterActivity
    ↓ (on success)
HomeActivity
    ├── Learn → BranchActivity → SemesterActivity → SubjectActivity → MaterialListActivity
    ├── Upload → UploadActivity
    └── My Downloads → MyDownloadsActivity
```

---

## 🏗️ Academic Structure (Hardcoded – K Scheme MSBTE)

All branches, semesters, and subjects are defined in `AcademicData.java`:

| Branch | Semesters | Total Subjects |
|---|---|---|
| Computer Engineering | 1–6 | 34 |
| Mechanical Engineering | 1–6 | 29 |
| Electrical Engineering | 1–6 | 29 |
| Civil Engineering | 1–6 | 29 |

---

## 📂 File Categories

| Category | Color |
|---|---|
| Notes | Blue |
| Micro Project | Purple |
| Practical | Green |
| Question Paper | Deep Orange |
| Assignment | Orange |

---

## 📲 Features Checklist

- [x] Firebase Email/Password Authentication (Register + Login + Logout)
- [x] User profile stored in Firestore
- [x] Hardcoded branch → semester → subject navigation
- [x] Category filter chips on material list
- [x] PDF upload to Firebase Storage with progress bar
- [x] Metadata stored in Firestore (title, description, branch, semester, subject, category, uploader, timestamp, fileURL)
- [x] PDF download with progress indicator
- [x] Offline access via app-specific local storage
- [x] FileProvider integration to open PDFs
- [x] My Downloads screen (fully offline)
- [x] Delete downloaded files with confirmation
- [x] No internet detection and graceful error handling
- [x] "No files available" empty state messages
- [x] Material Design 3 Blue theme
- [x] Clean card-based UI

---

## 🔧 Dependencies Used

```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.cardview:cardview:1.0.0'
implementation platform('com.google.firebase:firebase-bom:32.7.2')
implementation 'com.google.firebase:firebase-auth'
implementation 'com.google.firebase:firebase-firestore'
implementation 'com.google.firebase:firebase-storage'
```

---

## ⚠️ Known Notes

1. **google-services.json** must be placed in the `app/` directory before building.
2. For Android 13+ (API 33+), READ_MEDIA_IMAGES permission is declared but not required for PDF picking via system file picker.
3. Downloaded PDFs are stored in app-internal storage (`/data/data/com.campusshare/files/downloads/`). They survive app updates but are deleted if the app is uninstalled.
4. The app targets PDF files only for upload. The file picker filters for `application/pdf` MIME type.

---

## 👨‍💻 Developer Notes

- All activity navigation uses `startActivity(intent)` with extras for branch/semester/subject
- The `FileUtils.generateFileName()` encodes category, subject, and title into the filename for offline tracking
- `AcademicData.java` is the single source of truth for all academic structure — no database calls needed for navigation
