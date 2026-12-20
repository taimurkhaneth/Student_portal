package com.szabist.studentcard;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite data source managing enrolled courses, campus services, and offline-syncable student notes.
 */
public class StudentDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "szabist_student.db";
    private static final int DATABASE_VERSION = 2;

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

    public static final String TABLE_NOTES = "student_notes";
    private static final String COL_NOTE_REMOTE_ID = "remote_id";
    private static final String COL_NOTE_TITLE = "title";
    private static final String COL_NOTE_CONTENT = "content";
    private static final String COL_NOTE_SYNC_STATUS = "sync_status";
    private static final String COL_NOTE_UPDATED_AT = "updated_at";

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

        createNotesTable(db);
        seedInitialData(db);
    }

    private void createNotesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NOTES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOTE_REMOTE_ID + " INTEGER DEFAULT 0, "
                + COL_NOTE_TITLE + " TEXT NOT NULL, "
                + COL_NOTE_CONTENT + " TEXT NOT NULL, "
                + COL_NOTE_SYNC_STATUS + " TEXT NOT NULL, "
                + COL_NOTE_UPDATED_AT + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createNotesTable(db);
            seedInitialNotes(db);
        }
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

        seedInitialNotes(db);
    }

    private void seedInitialNotes(SQLiteDatabase db) {
        String now = currentTimestamp();
        insertNoteRow(db, 1, "AI-301 Lab Submission", "Prepare dataset preprocessing script before Friday.", StudentNote.STATUS_SYNCED, now);
        insertNoteRow(db, 2, "Library Book Return", "Return Pattern Recognition textbook to Block A desk.", StudentNote.STATUS_SYNCED, now);
    }

    private void insertNoteRow(SQLiteDatabase db, long remoteId, String title, String content, String syncStatus, String updatedAt) {
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_REMOTE_ID, remoteId);
        values.put(COL_NOTE_TITLE, title);
        values.put(COL_NOTE_CONTENT, content);
        values.put(COL_NOTE_SYNC_STATUS, syncStatus);
        values.put(COL_NOTE_UPDATED_AT, updatedAt);
        db.insert(TABLE_NOTES, null, values);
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

    private String currentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
    }

    public long insertNote(String title, String content, String syncStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_REMOTE_ID, 0);
        values.put(COL_NOTE_TITLE, title);
        values.put(COL_NOTE_CONTENT, content);
        values.put(COL_NOTE_SYNC_STATUS, syncStatus);
        values.put(COL_NOTE_UPDATED_AT, currentTimestamp());
        return db.insert(TABLE_NOTES, null, values);
    }

    public List<StudentNote> getAllVisibleNotes() {
        List<StudentNote> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = COL_NOTE_SYNC_STATUS + " != ?";
        String[] args = new String[]{StudentNote.STATUS_PENDING_DELETE};
        try (Cursor cursor = db.query(TABLE_NOTES, null, selection, args, null, null, COL_ID + " DESC")) {
            while (cursor.moveToNext()) {
                list.add(readNoteCursor(cursor));
            }
        }
        return list;
    }

    public List<StudentNote> getPendingSyncNotes() {
        List<StudentNote> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = COL_NOTE_SYNC_STATUS + " != ?";
        String[] args = new String[]{StudentNote.STATUS_SYNCED};
        try (Cursor cursor = db.query(TABLE_NOTES, null, selection, args, null, null, COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                list.add(readNoteCursor(cursor));
            }
        }
        return list;
    }

    public void updateNote(long id, String title, String content, String syncStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_TITLE, title);
        values.put(COL_NOTE_CONTENT, content);
        values.put(COL_NOTE_SYNC_STATUS, syncStatus);
        values.put(COL_NOTE_UPDATED_AT, currentTimestamp());
        db.update(TABLE_NOTES, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void markNoteSynced(long id, long remoteId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_REMOTE_ID, remoteId);
        values.put(COL_NOTE_SYNC_STATUS, StudentNote.STATUS_SYNCED);
        values.put(COL_NOTE_UPDATED_AT, currentTimestamp());
        db.update(TABLE_NOTES, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void markNotePendingDelete(long id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_SYNC_STATUS, StudentNote.STATUS_PENDING_DELETE);
        values.put(COL_NOTE_UPDATED_AT, currentTimestamp());
        db.update(TABLE_NOTES, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteNotePermanently(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NOTES, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Inserts or updates a cloud-fetched record without creating duplicates (matched by remote_id).
     */
    public void upsertCloudNote(long remoteId, String title, String content) {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor c = db.query(TABLE_NOTES, new String[]{COL_ID, COL_NOTE_SYNC_STATUS},
                COL_NOTE_REMOTE_ID + " = ?", new String[]{String.valueOf(remoteId)}, null, null, null)) {
            if (c.moveToFirst()) {
                String currentStatus = c.getString(c.getColumnIndexOrThrow(COL_NOTE_SYNC_STATUS));
                if (StudentNote.STATUS_SYNCED.equals(currentStatus)) {
                    long localId = c.getLong(c.getColumnIndexOrThrow(COL_ID));
                    ContentValues values = new ContentValues();
                    values.put(COL_NOTE_TITLE, title);
                    values.put(COL_NOTE_CONTENT, content);
                    values.put(COL_NOTE_UPDATED_AT, currentTimestamp());
                    db.update(TABLE_NOTES, values, COL_ID + " = ?", new String[]{String.valueOf(localId)});
                }
                return;
            }
        }
        insertNoteRow(db, remoteId, title, content, StudentNote.STATUS_SYNCED, currentTimestamp());
    }

    private StudentNote readNoteCursor(Cursor cursor) {
        return new StudentNote(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_REMOTE_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_CONTENT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_SYNC_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_UPDATED_AT))
        );
    }
}
