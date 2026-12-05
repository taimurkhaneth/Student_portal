package com.szabist.studentcard;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite data source managing enrolled courses and campus services for the student card app.
 */
public class StudentDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "szabist_student.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_COURSES = "courses";
    private static final String COL_ID = "id";
    private static final String COL_CODE = "code";
    private static final String COL_TITLE = "title";
    private static final String COL_INSTRUCTOR = "instructor";
    private static final String COL_SCHEDULE = "schedule";
    private static final String COL_CREDITS = "credit_hours";
    private static final String COL_STATUS = "status";

    public static final String TABLE_SERVICES = "services";
    private static final String COL_SVC_TITLE = "title";
    private static final String COL_SVC_DESC = "description";
    private static final String COL_SVC_STATUS = "status";
    private static final String COL_SVC_LOCATION = "location";

    public StudentDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_COURSES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CODE + " TEXT NOT NULL, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_INSTRUCTOR + " TEXT NOT NULL, "
                + COL_SCHEDULE + " TEXT NOT NULL, "
                + COL_CREDITS + " INTEGER NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_SERVICES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SVC_TITLE + " TEXT NOT NULL, "
                + COL_SVC_DESC + " TEXT NOT NULL, "
                + COL_SVC_STATUS + " TEXT NOT NULL, "
                + COL_SVC_LOCATION + " TEXT NOT NULL)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SERVICES);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        insertCourse(db, "AI-301", "Machine Learning", "Dr. Ayesha Khan", "Mon / Wed • 10:00 AM • Room 204", 3, "Enrolled");
        insertCourse(db, "AI-305", "Deep Learning & Neural Nets", "Dr. Kamran Malik", "Tue / Thu • 11:30 AM • AI Lab 2", 3, "Enrolled");
        insertCourse(db, "CS-210", "Data Structures & Algorithms", "Prof. Bilal Ahmed", "Mon / Wed • 01:30 PM • Room 108", 4, "Enrolled");
        insertCourse(db, "AI-312", "Natural Language Processing", "Ms. Sana Tariq", "Fri • 09:00 AM • Room 302", 3, "Enrolled");
        insertCourse(db, "MT-204", "Linear Algebra & Probability", "Dr. Usman Raza", "Tue / Thu • 02:30 PM • Room 115", 3, "Completed");

        insertService(db, "Central Library Access", "Borrow up to 5 textbooks and access IEEE & ACM digital journals.", "ACTIVE", "Block A • Ground Floor");
        insertService(db, "AI & Robotics Lab", "24/7 smart-card entry to GPU workstations and robotics kits.", "ACTIVE", "Block B • 2nd Floor");
        insertService(db, "Campus Shuttle Pass", "Valid for Islamabad & Rawalpindi morning and evening routes.", "VALID", "Main Gate • Route 04");
        insertService(db, "Examination & ZABDESK Portal", "Admit card verification for midterms and final examinations.", "VERIFIED", "Online & Exam Cell");
        insertService(db, "Student Cafeteria & Print", "Cashless student ID tap-to-pay for meals and printing.", "ACTIVE", "Student Center");
    }

    private void insertCourse(SQLiteDatabase db, String code, String title, String instructor,
                              String schedule, int credits, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_CODE, code);
        values.put(COL_TITLE, title);
        values.put(COL_INSTRUCTOR, instructor);
        values.put(COL_SCHEDULE, schedule);
        values.put(COL_CREDITS, credits);
        values.put(COL_STATUS, status);
        db.insert(TABLE_COURSES, null, values);
    }

    private void insertService(SQLiteDatabase db, String title, String desc, String status, String location) {
        ContentValues values = new ContentValues();
        values.put(COL_SVC_TITLE, title);
        values.put(COL_SVC_DESC, desc);
        values.put(COL_SVC_STATUS, status);
        values.put(COL_SVC_LOCATION, location);
        db.insert(TABLE_SERVICES, null, values);
    }

    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_COURSES, null, null, null, null, null, COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                list.add(new Course(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_INSTRUCTOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SCHEDULE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_CREDITS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
                ));
            }
        }
        return list;
    }

    public void updateCourseStatus(long id, String newStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, newStatus);
        db.update(TABLE_COURSES, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteCourse(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_COURSES, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<CampusService> getAllServices() {
        List<CampusService> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_SERVICES, null, null, null, null, null, COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                list.add(new CampusService(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SVC_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SVC_DESC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SVC_STATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SVC_LOCATION))
                ));
            }
        }
        return list;
    }
}
