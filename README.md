# SZABIST Digital Student Card (Student Portal)

An Android application built with **Java + XML** for **Mobile Application Development (Assignment 3)**, extending the SZABIST Islamabad Digital Student Card with **Adapters**, **SQLite Data Integration**, **Options/Context/Popup Menus**, **Tab Navigation**, and a **Navigation Drawer**.

## Implemented Features

- **Navigation Drawer (`DrawerLayout` + `NavigationView` + `ActionBarDrawerToggle`)**
  - Custom header (`nav_header.xml`) displaying student photo, name, registration number (`SZABIST-2412-AI`), and campus.
  - Drawer menu (`drawer_menu.xml`) to switch between **Digital ID Card**, **Academic Courses**, and **Campus Services**, or trigger quick actions (**Call Student**, **Share Digital ID**, **Verify Card Status**, **About**).
- **Tab Navigation (`TabLayout` + `ViewPager2` + `MainPagerAdapter`)**
  - Three swipeable tabs: **ID Card**, **Courses**, and **Services**, kept in sync with the navigation drawer.
- **Adapters (`RecyclerView.Adapter` & `FragmentStateAdapter`)**
  - `MainPagerAdapter` (`FragmentStateAdapter`) manages the three tab fragments.
  - `CourseAdapter` (`RecyclerView.Adapter`) renders enrolled BS AI courses with status, credit hours, schedule, and item actions.
  - `ServiceAdapter` (`RecyclerView.Adapter`) renders campus facilities and card privileges.
- **Data Source Integration (`StudentDbHelper` / SQLite)**
  - `StudentDbHelper` (`SQLiteOpenHelper`) stores and seeds `courses` and `services` tables locally, supporting live queries, status updates, and course deletion.
- **Menus (Options, Context, and Popup)**
  - **Options Menu (`main_options_menu.xml`)**: Toolbar actions to Share ID, Verify Card Status, Call Student, and Refresh.
  - **Context Menu (`course_context_menu.xml`)**: Long-press any course card to toggle Enrolled/Completed status, view details, or drop the course (persisted to SQLite).
  - **Popup Menu (`course_item_menu.xml`)**: Tap the overflow button on a course card to view syllabus/schedule or share course info.

## Navigation Flow

```
MainActivity (DrawerLayout + Toolbar + TabLayout + ViewPager2)
 ├── Tab 0: IdCardFragment       (Digital ID Card, Call, Share, Verify)
 ├── Tab 1: CoursesFragment      (SQLite -> CourseAdapter -> PopupMenu & ContextMenu)
 └── Tab 2: ServicesFragment     (SQLite -> ServiceAdapter -> Service Details Dialog)
```
