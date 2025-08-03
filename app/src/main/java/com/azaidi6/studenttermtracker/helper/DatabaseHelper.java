package com.azaidi6.studenttermtracker.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.AssessmentType;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.CourseStatus;
import com.azaidi6.studenttermtracker.model.Instructor;
import com.azaidi6.studenttermtracker.model.Term;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studentTracker.db";
    private static final int DATABASE_VERSION = 4;

    // Table names
    public static final String TABLE_TERMS = "Terms";
    public static final String TABLE_COURSES = "Courses";
    public static final String TABLE_ASSESSMENTS = "Assessments";
    public static final String TABLE_INSTRUCTORS = "Instructors";

    // Common column
    public static final String COLUMN_ID = "_id";

    // Terms table columns
    public static final String COLUMN_TERM_TITLE = "termTitle";
    public static final String COLUMN_TERM_START = "startDate";
    public static final String COLUMN_TERM_END = "endDate";

    // Courses table columns
    public static final String COLUMN_COURSE_TITLE = "courseTitle";
    public static final String COLUMN_COURSE_START = "courseStart";
    public static final String COLUMN_COURSE_END = "courseEnd";
    public static final String COLUMN_COURSE_STATUS = "courseStatus";
    public static final String COLUMN_COURSE_NOTES = "courseNotes";
    public static final String COLUMN_TERM_ID = "termId"; // Foreign key

    // Assessments table columns
    public static final String COLUMN_ASSESSMENT_TITLE = "assessmentTitle";
    public static final String COLUMN_ASSESSMENT_START_DATE = "startDate";
    public static final String COLUMN_ASSESSMENT_END_DATE = "endDate";
    public static final String COLUMN_ASSESSMENT_TYPE = "assessmentType";
    public static final String COLUMN_COURSE_ID = "courseId"; // Foreign key

    // Instructors table columns
    public static final String COLUMN_INSTRUCTOR_NAME = "instructorName";
    public static final String COLUMN_INSTRUCTOR_PHONE_NUMBER = "instructorPhoneNumber";
    public static final String COLUMN_INSTRUCTOR_EMAIL = "instructorEmail";
    public static final String COLUMN_INSTRUCTOR_COURSE_ID = "courseId"; // Foreign key

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Terms table
        String CREATE_TERMS_TABLE = "CREATE TABLE " + TABLE_TERMS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TERM_TITLE + " TEXT,"
                + COLUMN_TERM_START + " TEXT,"
                + COLUMN_TERM_END + " TEXT" + ")";
        db.execSQL(CREATE_TERMS_TABLE);

        // Create Courses table
        String CREATE_COURSES_TABLE = "CREATE TABLE " + TABLE_COURSES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_COURSE_TITLE + " TEXT,"
                + COLUMN_COURSE_START + " TEXT,"
                + COLUMN_COURSE_END + " TEXT,"
                + COLUMN_COURSE_STATUS + " TEXT,"
                + COLUMN_COURSE_NOTES + " TEXT,"
                + COLUMN_TERM_ID + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_TERM_ID + ") REFERENCES " + TABLE_TERMS + "(" + COLUMN_ID + ")" + ")";
        db.execSQL(CREATE_COURSES_TABLE);

        // Create Assessments table
        String CREATE_ASSESSMENTS_TABLE = "CREATE TABLE " + TABLE_ASSESSMENTS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ASSESSMENT_TITLE + " TEXT,"
                + COLUMN_ASSESSMENT_START_DATE + " TEXT,"
                + COLUMN_ASSESSMENT_END_DATE + " TEXT,"
                + COLUMN_ASSESSMENT_TYPE + " TEXT,"
                + COLUMN_COURSE_ID + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_COURSE_ID + ") REFERENCES " + TABLE_COURSES + "(" + COLUMN_ID + ")" + ")";
        db.execSQL(CREATE_ASSESSMENTS_TABLE);

        //Create Instructors table
        String CREATE_INSTRUCTORS_TABLE = "CREATE TABLE " + TABLE_INSTRUCTORS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_INSTRUCTOR_NAME + " TEXT,"
                + COLUMN_INSTRUCTOR_PHONE_NUMBER + " TEXT,"
                + COLUMN_INSTRUCTOR_EMAIL + " TEXT,"
                + COLUMN_INSTRUCTOR_COURSE_ID + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_INSTRUCTOR_COURSE_ID + ") REFERENCES " + TABLE_COURSES + "(" + COLUMN_ID + ")" + ")";
        db.execSQL(CREATE_INSTRUCTORS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TERMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ASSESSMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSTRUCTORS);
        onCreate(db);
    }

    // Method to get all terms
    public List<Term> getAllTerms() {
        List<Term> termList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_TERMS;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TERM_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TERM_START));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TERM_END));

                // Create a new Term object and add it to the list
                Term term = new Term(id, title, startDate, endDate);
                termList.add(term);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return termList;
    }

    public long addTerm(String title, String startDate, String endDate) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TERM_TITLE, title);
        values.put(COLUMN_TERM_START, startDate);
        values.put(COLUMN_TERM_END, endDate);

        long result = db.insert(TABLE_TERMS, null, values);
        db.close();
        return result;
    }

    public Term getTerm(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TERMS, new String[] { COLUMN_ID, COLUMN_TERM_TITLE, COLUMN_TERM_START, COLUMN_TERM_END },
                COLUMN_ID + "=?", new String[] { String.valueOf(id) }, null, null, null, null);

        if (cursor != null) {
            cursor.moveToFirst();
            Term term = new Term(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TERM_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TERM_START)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TERM_END))
            );
            cursor.close();
            return term;
        }

        return null;
    }

    public boolean updateTerm(int id, String title, String startDate, String endDate) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TERM_TITLE, title);
        values.put(COLUMN_TERM_START, startDate);
        values.put(COLUMN_TERM_END, endDate);

        int rowsAffected = db.update(TABLE_TERMS, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteTerm(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_TERMS, COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) });
        return rowsDeleted > 0;
    }

    // Method to get all courses
    public List<Course> getAllCourses() {
        List<Course> courseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_COURSES;
        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_START));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_END));
                CourseStatus status = CourseStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_STATUS)));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_NOTES));

                // Create a new Term object and add it to the list
                Course course = new Course(id, title, startDate, endDate, status, notes);
                courseList.add(course);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return courseList;
    }

    // Method to get all courses in a term
    public List<Course> getAllCourses(int termId) {
        List<Course> courseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_COURSES
                + " WHERE " + COLUMN_TERM_ID + " = " + termId;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_START));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_END));
                CourseStatus status = CourseStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_STATUS)));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_NOTES));

                // Create a new Term object and add it to the list
                Course course = new Course(id, title, startDate, endDate, status, notes);
                courseList.add(course);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return courseList;
    }

    // Method to get all courses in a term
    public List<Course> getAllAvailableCourses() {
        List<Course> courseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_COURSES
                + " WHERE " + COLUMN_TERM_ID + " IS NULL OR " + COLUMN_TERM_ID + " = " + 0;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_START));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_END));
                CourseStatus status = CourseStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_STATUS)));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_NOTES));

                // Create a new Term object and add it to the list
                Course course = new Course(id, title, startDate, endDate, status, notes);
                Log.d("DB_COURSE", "Course ID: " + course.getId() + ", Course Term ID: " + course.getTermId() + ", Course Title: " + course.getTitle());
                courseList.add(course);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return courseList;
    }

    // Method to get all courses in a term
    public Course getCourse(int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_COURSES
                + " WHERE " + COLUMN_ID + " = " + courseId;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor != null) {
            cursor.moveToFirst();
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE));
            String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_START));
            String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_END));
            CourseStatus status = CourseStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_STATUS)));
            String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_NOTES));
            int termId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TERM_ID));
            Course course;
            if(cursor.isNull(termId)) {
                // Create a new Term object and add it to the list
                course = new Course(id, title, startDate, endDate, status, notes);
                cursor.close();
            } else {
                // Create a new Term object and add it to the list
                course = new Course(id, title, startDate, endDate, status, notes, termId);
                cursor.close();
            }
            return course;
        }

        return null;
    }

    public long addCourse(String title, String startDate, String endDate, CourseStatus status, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_TITLE, title);
        values.put(COLUMN_COURSE_START, startDate);
        values.put(COLUMN_COURSE_END, endDate);
        values.put(COLUMN_COURSE_STATUS, status.getValue());
        values.put(COLUMN_COURSE_NOTES, notes);


        long result = db.insert(TABLE_COURSES, null, values);
        db.close();
        return result;
    }

    public long addCourse(String title, String startDate, String endDate, CourseStatus status, String notes, int termId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_TITLE, title);
        values.put(COLUMN_COURSE_START, startDate);
        values.put(COLUMN_COURSE_END, endDate);
        values.put(COLUMN_COURSE_STATUS, status.getValue());
        values.put(COLUMN_COURSE_NOTES, notes);
        values.put(COLUMN_TERM_ID, termId);


        long result = db.insert(TABLE_COURSES, null, values);
        db.close();
        return result;
    }

    public boolean updateCourse(int id, String title, String startDate, String endDate, CourseStatus status, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_TITLE, title);
        values.put(COLUMN_COURSE_START, startDate);
        values.put(COLUMN_COURSE_END, endDate);
        values.put(COLUMN_COURSE_STATUS, status.getValue());
        values.put(COLUMN_COURSE_NOTES, notes);

        int rowsAffected = db.update(TABLE_COURSES, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    public boolean updateCourse(int id, String title, String startDate, String endDate, CourseStatus status, String notes, int termId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_TITLE, title);
        values.put(COLUMN_COURSE_START, startDate);
        values.put(COLUMN_COURSE_END, endDate);
        values.put(COLUMN_COURSE_STATUS, status.getValue());
        values.put(COLUMN_COURSE_NOTES, notes);
        values.put(COLUMN_TERM_ID, termId);

        int rowsAffected = db.update(TABLE_COURSES, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    // delete course from course table
    public boolean deleteCourse(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_COURSES, COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) });
        return rowsDeleted > 0;
    }

    public Assessment getAssessment(int assessmentId) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_ASSESSMENTS
                + " WHERE " + COLUMN_ID + " = " + assessmentId;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor != null) {
            cursor.moveToFirst();
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TITLE));
            String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_START_DATE));
            String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_END_DATE));
            AssessmentType type = AssessmentType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TYPE)));
            int courseId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID));
            Assessment assessment;
            if(cursor.isNull(courseId)) {
                // Create a new Term object and add it to the list
                assessment = new Assessment(id, title, type, startDate, endDate);
                cursor.close();
            } else {
                // Create a new Term object and add it to the list
                assessment = new Assessment(id, title, type, startDate, endDate, courseId);
                cursor.close();
            }
            return assessment;
        }

        return null;
    }

    // Method to get all assessments
    public List<Assessment> getAllAssessments() {
        List<Assessment> assessmentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_ASSESSMENTS;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_START_DATE));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_END_DATE));
                AssessmentType type = AssessmentType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TYPE)));

                // Create a new Term object and add it to the list
                Assessment assessment = new Assessment(id, title, type, startDate, endDate);
                assessmentList.add(assessment);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return assessmentList;
    }

    public long addAssessment(String title, String startDate, String endDate, AssessmentType type) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ASSESSMENT_TITLE, title);
        values.put(COLUMN_ASSESSMENT_START_DATE, startDate);
        values.put(COLUMN_ASSESSMENT_END_DATE, endDate);
        values.put(COLUMN_ASSESSMENT_TYPE, type.getType());

        long result = db.insert(TABLE_ASSESSMENTS, null, values);
        db.close();
        return result;
    }

    public long addAssessment(String title, String startDate, String endDate, AssessmentType type, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ASSESSMENT_TITLE, title);
        values.put(COLUMN_ASSESSMENT_START_DATE, startDate);
        values.put(COLUMN_ASSESSMENT_END_DATE, endDate);
        values.put(COLUMN_ASSESSMENT_TYPE, type.getType());
        values.put(COLUMN_COURSE_ID, courseId);

        long result = db.insert(TABLE_ASSESSMENTS, null, values);
        db.close();
        return result;
    }

    public boolean updateAssessment(int id, String title, String startDate, String endDate, AssessmentType type) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ASSESSMENT_TITLE, title);
        values.put(COLUMN_ASSESSMENT_START_DATE, startDate);
        values.put(COLUMN_ASSESSMENT_END_DATE, endDate);
        values.put(COLUMN_ASSESSMENT_TYPE, type.getType());

        int rowsAffected = db.update(TABLE_ASSESSMENTS, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    public boolean updateAssessment(int id, String title, String startDate, String endDate, AssessmentType type, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ASSESSMENT_TITLE, title);
        values.put(COLUMN_ASSESSMENT_START_DATE, startDate);
        values.put(COLUMN_ASSESSMENT_END_DATE, endDate);
        values.put(COLUMN_ASSESSMENT_TYPE, type.getType());
        values.put(COLUMN_COURSE_ID, courseId);

        int rowsAffected = db.update(TABLE_ASSESSMENTS, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    // delete course from course table
    public boolean deleteAssessment(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_ASSESSMENTS, COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) });
        return rowsDeleted > 0;
    }

    // Method to get all assessments in a course
    public List<Assessment> getAllAssessments(int courseId) {
        List<Assessment> assessmentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_ASSESSMENTS
                + " WHERE " + COLUMN_COURSE_ID + " = " + courseId;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_START_DATE));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_END_DATE));
                AssessmentType type = AssessmentType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TYPE)));

                // Create a new Term object and add it to the list
                Assessment assessment = new Assessment(id, title, type, startDate, endDate);
                assessmentList.add(assessment);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return assessmentList;
    }

    // Method to get all courses in a term
    public List<Assessment> getAllAvailableAssessments() {
        List<Assessment> assessmentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_ASSESSMENTS
                + " WHERE " + COLUMN_COURSE_ID + " IS NULL OR " + COLUMN_COURSE_ID + " = " + 0;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TITLE));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_START_DATE));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_END_DATE));
                AssessmentType type = AssessmentType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSESSMENT_TYPE)));

                // Create a new Term object and add it to the list
                Assessment assessment = new Assessment(id, title, type, startDate, endDate);
                assessmentList.add(assessment);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return assessmentList;
    }

    public Instructor getInstructor(int instructorId) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_INSTRUCTORS
                + " WHERE " + COLUMN_ID + " = " + instructorId;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each term to the list
        if (cursor != null) {
            cursor.moveToFirst();
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_NAME));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_EMAIL));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_PHONE_NUMBER));
            int courseId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID));
            Instructor instructor;
            if(cursor.isNull(courseId)) {
                // Create a new Term object and add it to the list
                instructor = new Instructor(id, name, email, phone);
                cursor.close();
            } else {
                // Create a new Term object and add it to the list
                instructor = new Instructor(id, name, email, phone, courseId);
                cursor.close();
            }
            return instructor;
        }

        return null;
    }

    // Method to get all assessments
    public List<Instructor> getAllInstructors() {
        List<Instructor> instructorList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_INSTRUCTORS;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each instructor to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_EMAIL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_PHONE_NUMBER));

                // Create a new Instructor object and add it to the list
                Instructor instructor = new Instructor(id, name, email, phone);
                instructorList.add(instructor);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return instructorList;
    }

    public List<Instructor> getAllInstructors(int courseId) {
        List<Instructor> instructorList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_INSTRUCTORS
                + " WHERE " + COLUMN_COURSE_ID + " = " + courseId;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each instructor to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_EMAIL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_PHONE_NUMBER));

                // Create a new Instructor object and add it to the list
                Instructor instructor = new Instructor(id, name, email, phone);
                instructorList.add(instructor);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return instructorList;
    }

    // Method to get all courses in a term
    public List<Instructor> getAllAvailableInstructors() {
        List<Instructor> instructorList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all terms
        String selectQuery = "SELECT * FROM " + TABLE_INSTRUCTORS
                + " WHERE " + COLUMN_COURSE_ID + " IS NULL OR " + COLUMN_COURSE_ID + " = " + 0;

        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through the rows and add each instructor to the list
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_EMAIL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTOR_PHONE_NUMBER));

                // Create a new Instructor object and add it to the list
                Instructor instructor = new Instructor(id, name, email, phone);
                instructorList.add(instructor);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return instructorList;
    }

    public long addInstructor(String name, String email, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_INSTRUCTOR_NAME, name);
        values.put(COLUMN_INSTRUCTOR_EMAIL, email);
        values.put(COLUMN_INSTRUCTOR_PHONE_NUMBER, phone);

        long result = db.insert(TABLE_INSTRUCTORS, null, values);
        db.close();
        return result;
    }

    public long addInstructor(String name, String email, String phone, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_INSTRUCTOR_NAME, name);
        values.put(COLUMN_INSTRUCTOR_EMAIL, email);
        values.put(COLUMN_INSTRUCTOR_PHONE_NUMBER, phone);
        values.put(COLUMN_COURSE_ID, courseId);

        long result = db.insert(TABLE_INSTRUCTORS, null, values);
        db.close();
        return result;
    }

    public boolean updateInstructor(int id, String name, String email, String phone, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_INSTRUCTOR_NAME, name);
        values.put(COLUMN_INSTRUCTOR_EMAIL, email);
        values.put(COLUMN_INSTRUCTOR_PHONE_NUMBER, phone);
        values.put(COLUMN_COURSE_ID, courseId);

        int rowsAffected = db.update(TABLE_INSTRUCTORS, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    public boolean updateInstructor(int id, String name, String email, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_INSTRUCTOR_NAME, name);
        values.put(COLUMN_INSTRUCTOR_EMAIL, email);
        values.put(COLUMN_INSTRUCTOR_PHONE_NUMBER, phone);

        int rowsAffected = db.update(TABLE_INSTRUCTORS, values, COLUMN_ID + "=?", new String[] { String.valueOf(id) });
        db.close();
        return rowsAffected > 0;
    }

    // delete course from course table
    public boolean deleteInstructor(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_INSTRUCTORS, COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) });
        return rowsDeleted > 0;
    }

}