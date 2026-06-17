package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "EduPortalDB";
    private static final int DB_VERSION = 6; // ✅ Bumped to trigger onUpgrade

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_STUDENT_ID = "student_id";
    public static final String COL_ROLE = "role";
    public static final String COL_STATUS = "status"; // "pending", "approved", "rejected"

    // Courses table
    public static final String TABLE_COURSES = "courses";
    public static final String COL_COURSE_ID = "course_id";
    public static final String COL_COURSE_NAME = "course_name";
    public static final String COL_COURSE_CODE = "course_code";
    public static final String COL_CREDITS = "credits";
    public static final String COL_INSTRUCTOR = "instructor";
    public static final String COL_SCHEDULE = "schedule";
    public static final String COL_PRICE = "price";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CAREER_PATHS = "career_paths";

    // Enrollments table
    public static final String TABLE_ENROLLMENTS = "enrollments";
    public static final String COL_ENROLL_ID = "enroll_id";
    public static final String COL_ENROLL_EMAIL = "student_email";
    public static final String COL_ENROLL_COURSE_ID = "course_id_fk";

    // Feedback table
    public static final String TABLE_FEEDBACK = "feedback";
    public static final String COL_FEEDBACK_ID = "feedback_id";
    public static final String COL_FB_EMAIL = "student_email";
    public static final String COL_FB_COURSE_ID = "course_id_fk";
    public static final String COL_FB_RATING = "rating";
    public static final String COL_FB_COMMENT = "comment";
    public static final String COL_FB_DATE = "date_posted";

    // Lecturers table
    public static final String TABLE_LECTURERS = "lecturers";
    public static final String COL_LEC_ID = "lec_id";
    public static final String COL_LEC_NAME = "lec_name";
    public static final String COL_LEC_EMAIL = "lec_email"; // ✅ No longer UNIQUE
    public static final String COL_LEC_DEPT = "lec_department";
    public static final String COL_LEC_PHONE = "lec_phone";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_EMAIL + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT, " +
                COL_STUDENT_ID + " TEXT, " +
                COL_ROLE + " TEXT DEFAULT 'student', " +
                COL_STATUS + " TEXT DEFAULT 'pending')");

        db.execSQL("CREATE TABLE " + TABLE_COURSES + " (" +
                COL_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_COURSE_NAME + " TEXT, " +
                COL_COURSE_CODE + " TEXT, " +
                COL_CREDITS + " TEXT, " +
                COL_INSTRUCTOR + " TEXT, " +
                COL_SCHEDULE + " TEXT, " +
                COL_PRICE + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_CAREER_PATHS + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_ENROLLMENTS + " (" +
                COL_ENROLL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ENROLL_EMAIL + " TEXT, " +
                COL_ENROLL_COURSE_ID + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_FEEDBACK + " (" +
                COL_FEEDBACK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FB_EMAIL + " TEXT, " +
                COL_FB_COURSE_ID + " INTEGER, " +
                COL_FB_RATING + " INTEGER, " +
                COL_FB_COMMENT + " TEXT, " +
                COL_FB_DATE + " TEXT)");

        // ✅ FIXED: Removed UNIQUE from lec_email so multiple lecturers can have blank email
        db.execSQL("CREATE TABLE " + TABLE_LECTURERS + " (" +
                COL_LEC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LEC_NAME + " TEXT, " +
                COL_LEC_EMAIL + " TEXT, " +
                COL_LEC_DEPT + " TEXT, " +
                COL_LEC_PHONE + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FEEDBACK);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENROLLMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LECTURERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        onCreate(db);
    }

    // ─── USER METHODS ───────────────────────────────────────────────

    public boolean adminExists() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS +
                " WHERE " + COL_ROLE + "='admin'", null);
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    public boolean registerUser(String name, String email, String password,
                                String studentId, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_NAME, name);
        v.put(COL_EMAIL, email);
        v.put(COL_PASSWORD, password);
        v.put(COL_STUDENT_ID, studentId);
        v.put(COL_ROLE, role);
        v.put(COL_STATUS, role.equals("admin") ? "approved" : "pending");
        return db.insert(TABLE_USERS, null, v) != -1;
    }

    public String loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_ROLE + ", " + COL_STATUS + " FROM " + TABLE_USERS +
                        " WHERE " + COL_EMAIL + "=? AND " + COL_PASSWORD + "=?",
                new String[]{email, password});
        if (c.moveToFirst()) {
            String role   = c.getString(0);
            String status = c.getString(1);
            c.close();
            if (role.equals("admin"))       return "admin";
            if ("approved".equals(status))  return role;
            if ("pending".equals(status))   return "pending";
            return "rejected";
        }
        c.close();
        return null;
    }

    public Cursor getUserByEmail(String email) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + "=?",
                new String[]{email});
    }

    public Cursor getPendingStudents() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_ROLE + "='student' AND " +
                        COL_STATUS + "='pending'", null);
    }

    public Cursor getAllStudents() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_ROLE + "='student' AND " +
                        COL_STATUS + "='approved'", null);
    }

    public boolean updateStudentStatus(int userId, String status) {
        ContentValues v = new ContentValues();
        v.put(COL_STATUS, status);
        return getWritableDatabase().update(TABLE_USERS, v,
                COL_ID + "=?", new String[]{String.valueOf(userId)}) > 0;
    }

    public int getPendingCount() {
        Cursor c = getPendingStudents();
        int count = c.getCount();
        c.close();
        return count;
    }

    // ─── COURSE METHODS ─────────────────────────────────────────────

    public boolean addCourse(String name, String code, String credits, String instructor,
                             String schedule, String price, String description, String careerPaths) {
        ContentValues v = new ContentValues();
        v.put(COL_COURSE_NAME, name);
        v.put(COL_COURSE_CODE, code);
        v.put(COL_CREDITS, credits);
        v.put(COL_INSTRUCTOR, instructor);
        v.put(COL_SCHEDULE, schedule);
        v.put(COL_PRICE, price);
        v.put(COL_DESCRIPTION, description);
        v.put(COL_CAREER_PATHS, careerPaths);
        return getWritableDatabase().insert(TABLE_COURSES, null, v) != -1;
    }

    public Cursor getAllCourses() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_COURSES, null);
    }

    public boolean deleteCourse(int courseId) {
        return getWritableDatabase().delete(TABLE_COURSES,
                COL_COURSE_ID + "=?", new String[]{String.valueOf(courseId)}) > 0;
    }

    public boolean updateCourse(int id, String name, String code, String credits,
                                String instructor, String schedule, String price,
                                String description, String careerPaths) {
        ContentValues v = new ContentValues();
        v.put(COL_COURSE_NAME, name);
        v.put(COL_COURSE_CODE, code);
        v.put(COL_CREDITS, credits);
        v.put(COL_INSTRUCTOR, instructor);
        v.put(COL_SCHEDULE, schedule);
        v.put(COL_PRICE, price);
        v.put(COL_DESCRIPTION, description);
        v.put(COL_CAREER_PATHS, careerPaths);
        return getWritableDatabase().update(TABLE_COURSES, v,
                COL_COURSE_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public int getTotalCourses() {
        Cursor c = getAllCourses();
        int count = c.getCount();
        c.close();
        return count;
    }

    // ─── ENROLLMENT METHODS ─────────────────────────────────────────

    public boolean enrollStudent(String email, int courseId) {
        if (isEnrolled(email, courseId)) return false;
        ContentValues v = new ContentValues();
        v.put(COL_ENROLL_EMAIL, email);
        v.put(COL_ENROLL_COURSE_ID, courseId);
        return getWritableDatabase().insert(TABLE_ENROLLMENTS, null, v) != -1;
    }

    public boolean isEnrolled(String email, int courseId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_ENROLLMENTS + " WHERE " + COL_ENROLL_EMAIL +
                        "=? AND " + COL_ENROLL_COURSE_ID + "=?",
                new String[]{email, String.valueOf(courseId)});
        boolean enrolled = c.getCount() > 0;
        c.close();
        return enrolled;
    }

    public Cursor getEnrolledCourses(String email) {
        return getReadableDatabase().rawQuery(
                "SELECT c.* FROM " + TABLE_COURSES + " c INNER JOIN " + TABLE_ENROLLMENTS +
                        " e ON c." + COL_COURSE_ID + " = e." + COL_ENROLL_COURSE_ID +
                        " WHERE e." + COL_ENROLL_EMAIL + "=?", new String[]{email});
    }

    public int getTotalEnrollments() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_ENROLLMENTS, null);
        int count = c.getCount();
        c.close();
        return count;
    }

    // ─── FEEDBACK METHODS ───────────────────────────────────────────

    public boolean addFeedback(String email, int courseId, int rating, String comment) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_FEEDBACK + " WHERE " + COL_FB_EMAIL + "=? AND " +
                        COL_FB_COURSE_ID + "=?", new String[]{email, String.valueOf(courseId)});
        boolean exists = c.moveToFirst();
        c.close();

        ContentValues v = new ContentValues();
        v.put(COL_FB_EMAIL, email);
        v.put(COL_FB_COURSE_ID, courseId);
        v.put(COL_FB_RATING, rating);
        v.put(COL_FB_COMMENT, comment);
        v.put(COL_FB_DATE,
                java.text.DateFormat.getDateInstance().format(new java.util.Date()));

        if (exists) {
            return getWritableDatabase().update(TABLE_FEEDBACK, v,
                    COL_FB_EMAIL + "=? AND " + COL_FB_COURSE_ID + "=?",
                    new String[]{email, String.valueOf(courseId)}) > 0;
        } else {
            return getWritableDatabase().insert(TABLE_FEEDBACK, null, v) != -1;
        }
    }

    public Cursor getFeedbackForCourse(int courseId) {
        return getReadableDatabase().rawQuery(
                "SELECT f.*, u." + COL_NAME + " as reviewer_name FROM " + TABLE_FEEDBACK +
                        " f LEFT JOIN " + TABLE_USERS + " u ON f." + COL_FB_EMAIL + " = u." + COL_EMAIL +
                        " WHERE f." + COL_FB_COURSE_ID + "=? ORDER BY f." + COL_FEEDBACK_ID + " DESC",
                new String[]{String.valueOf(courseId)});
    }

    public float getAverageRating(int courseId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT AVG(" + COL_FB_RATING + ") FROM " + TABLE_FEEDBACK +
                        " WHERE " + COL_FB_COURSE_ID + "=?", new String[]{String.valueOf(courseId)});
        float avg = 0f;
        if (c.moveToFirst()) avg = c.getFloat(0);
        c.close();
        return avg;
    }

    public Cursor getMyFeedback(String email, int courseId) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_FEEDBACK + " WHERE " + COL_FB_EMAIL + "=? AND " +
                        COL_FB_COURSE_ID + "=?", new String[]{email, String.valueOf(courseId)});
    }

    // ─── LECTURER METHODS ───────────────────────────────────────────

    public boolean addLecturer(String name, String email, String department, String phone) {
        ContentValues v = new ContentValues();
        v.put(COL_LEC_NAME, name);
        v.put(COL_LEC_EMAIL, email);
        v.put(COL_LEC_DEPT, department);
        v.put(COL_LEC_PHONE, phone);
        return getWritableDatabase().insert(TABLE_LECTURERS, null, v) != -1;
    }

    public Cursor getAllLecturers() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_LECTURERS, null);
    }

    public boolean deleteLecturer(int lecId) {
        return getWritableDatabase().delete(TABLE_LECTURERS,
                COL_LEC_ID + "=?", new String[]{String.valueOf(lecId)}) > 0;
    }

    public boolean updateLecturer(int id, String name, String email, String dept, String phone) {
        ContentValues v = new ContentValues();
        v.put(COL_LEC_NAME, name);
        v.put(COL_LEC_EMAIL, email);
        v.put(COL_LEC_DEPT, dept);
        v.put(COL_LEC_PHONE, phone);
        return getWritableDatabase().update(TABLE_LECTURERS, v,
                COL_LEC_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public int getTotalLecturers() {
        Cursor c = getAllLecturers();
        int count = c.getCount();
        c.close();
        return count;
    }
}