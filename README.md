# SZABIST Digital Student Card (Student Portal)

An Android application built with **Java + XML** (`compileSdk 34`, `minSdk 26`) for **Mobile Application Development (Assignments 2, 3 & 4)**, extending the SZABIST Islamabad Digital Student Card with **Adapters**, **SharedPreferences**, **SQLite CRUD & Cloud Sync**, **REST APIs + Postman**, **WebView Mini Browser**, and optional **Google Maps**, **Local Notifications**, and **ML Kit OCR** modules.

## Assignment 3 Features (Preserved)
- **Navigation Drawer (`DrawerLayout` + `NavigationView` + `ActionBarDrawerToggle`)**
- **Tab Navigation (`TabLayout` + `ViewPager2` + `MainPagerAdapter`)**: `ID Card`, `Courses`, `Services`, and `Modules`
- **Adapters & Menus**: `CourseAdapter`, `ServiceAdapter`, Options Menu, Context Menu, and Popup Menu

## Assignment 4 Features

### Mandatory Modules
1. **Offline Storage, SQLite CRUD & Cloud Sync (`OfflineSyncActivity`, `PreferencesManager`, `StudentDbHelper`, `SyncManager`)**
   - **SharedPreferences:** Stores user display name, theme preference (`Light` / `Dark`), offline simulation toggle, sync metadata, and a hashed SHA-256 session token (no plain-text passwords).
   - **SQLite Database (`szabist_student.db` v2):** Adds `student_notes` table with full Create, Read, Update, Delete (CRUD) operations and `sync_status` tracking.
   - **Cloud Synchronization:** Queues local changes when offline (`PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_DELETE`), syncs with the REST API when online, and prevents duplicates using `remote_id`.
2. **REST API Services & Postman (`ApiService`, `RestApiActivity`, `postman/`)**
   - Separate `ApiService` class using `HttpURLConnection` and `org.json` for `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` requests to `https://jsonplaceholder.typicode.com/posts`.
   - Includes loading indicators, HTTP status reporting, and error handling.
   - Postman collection & environment exported in [`postman/StudentPortal_Assignment4.postman_collection.json`](postman/StudentPortal_Assignment4.postman_collection.json) and [`postman/StudentPortal_Environment.postman_environment.json`](postman/StudentPortal_Environment.postman_environment.json).
3. **WebView Mini Browser (`WebViewActivity`)**
   - Hosts the local web portal (`app/src/main/assets/portal/index.html`) securely via `WebViewAssetLoader` (`setAllowFileAccess(false)`), with URL bar, progress bar, quick links, Back/Forward/Refresh controls, and connectivity error handling.

### Optional & Advanced Modules
4. **Google Maps (`MapActivity`)**: Campus location markers, search, external Google Maps navigation, and `MAPS_API_KEY` placeholder in `local.properties`.
5. **Local Notifications (`NotificationHelper`, `NotificationsActivity`)**: Reusable notification helper with Android 8+ `NotificationChannel` and Android 13+ `POST_NOTIFICATIONS` permission handling (reused in `SyncManager`).
6. **AI / ML Kit Text Recognition (`OcrActivity`)**: On-device OCR using `com.google.mlkit:text-recognition:16.0.0` supporting gallery images and a sample student ID scan.
