package com.example.studentscoremanagement.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * SQLite 数据库：student / course / grade 三张表，grade 通过外键关联学生与课程。
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "student_score.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_STUDENT = "student";
    public static final String TABLE_COURSE = "course";
    public static final String TABLE_GRADE = "grade";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_STUDENT + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_no TEXT NOT NULL UNIQUE, "
                + "name TEXT NOT NULL, "
                + "major TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_COURSE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE, "
                + "credit REAL NOT NULL CHECK(credit > 0), "
                + "teacher TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_GRADE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id INTEGER NOT NULL, "
                + "course_id INTEGER NOT NULL, "
                + "score REAL NOT NULL CHECK(score >= 0 AND score <= 100), "
                + "semester TEXT NOT NULL, "
                + "FOREIGN KEY(student_id) REFERENCES " + TABLE_STUDENT + "(id) ON DELETE CASCADE, "
                + "FOREIGN KEY(course_id) REFERENCES " + TABLE_COURSE + "(id) ON DELETE CASCADE, "
                + "UNIQUE(student_id, course_id, semester))");

        db.execSQL("CREATE INDEX idx_grade_student ON " + TABLE_GRADE + "(student_id)");
        db.execSQL("CREATE INDEX idx_grade_course ON " + TABLE_GRADE + "(course_id)");

        seedDemoData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GRADE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT);
        onCreate(db);
    }

    private void seedDemoData(SQLiteDatabase db) {
        // 学生
        db.execSQL("INSERT INTO student(student_no, name, major) VALUES(?,?,?)", new Object[]{"2023001", "张明", "计算机科学与技术"});
        db.execSQL("INSERT INTO student(student_no, name, major) VALUES(?,?,?)", new Object[]{"2023002", "李思雨", "软件工程"});
        db.execSQL("INSERT INTO student(student_no, name, major) VALUES(?,?,?)", new Object[]{"2023003", "王浩然", "数据科学与大数据技术"});
        db.execSQL("INSERT INTO student(student_no, name, major) VALUES(?,?,?)", new Object[]{"2023004", "陈可欣", "计算机科学与技术"});
        db.execSQL("INSERT INTO student(student_no, name, major) VALUES(?,?,?)", new Object[]{"2023005", "赵子轩", "人工智能"});
        db.execSQL("INSERT INTO student(student_no, name, major) VALUES(?,?,?)", new Object[]{"2023006", "林晓彤", "软件工程"});

        // 课程
        db.execSQL("INSERT INTO course(name, credit, teacher) VALUES(?,?,?)", new Object[]{"数据结构", 4.0, "周志强"});
        db.execSQL("INSERT INTO course(name, credit, teacher) VALUES(?,?,?)", new Object[]{"数据库原理", 3.5, "刘敏"});
        db.execSQL("INSERT INTO course(name, credit, teacher) VALUES(?,?,?)", new Object[]{"Java 程序设计", 4.0, "陈建国"});
        db.execSQL("INSERT INTO course(name, credit, teacher) VALUES(?,?,?)", new Object[]{"操作系统", 3.5, "孙丽华"});
        db.execSQL("INSERT INTO course(name, credit, teacher) VALUES(?,?,?)", new Object[]{"计算机网络", 3.0, "吴海涛"});

        // 成绩：覆盖 6 名学生、5 门课程，包含 2 条不及格记录，便于演示及格线与筛选
        String s2 = "2025-2026-2";
        String s1 = "2025-2026-1";

        addGrade(db, 1, 1, 88, s2);
        addGrade(db, 1, 2, 92, s2);
        addGrade(db, 1, 3, 85, s2);
        addGrade(db, 1, 4, 78, s2);
        addGrade(db, 1, 5, 84, s2);

        addGrade(db, 2, 1, 76, s2);
        addGrade(db, 2, 2, 81, s2);
        addGrade(db, 2, 3, 90, s2);
        addGrade(db, 2, 4, 68, s2);
        addGrade(db, 2, 5, 73, s1);

        addGrade(db, 3, 1, 58, s2);
        addGrade(db, 3, 2, 64, s2);
        addGrade(db, 3, 3, 72, s2);
        addGrade(db, 3, 4, 55, s2);
        addGrade(db, 3, 5, 61, s2);

        addGrade(db, 4, 1, 95, s2);
        addGrade(db, 4, 2, 89, s2);
        addGrade(db, 4, 3, 93, s2);
        addGrade(db, 4, 4, 87, s2);
        addGrade(db, 4, 5, 91, s1);

        addGrade(db, 5, 1, 82, s2);
        addGrade(db, 5, 2, 75, s2);
        addGrade(db, 5, 3, 67, s2);
        addGrade(db, 5, 4, 74, s2);
        addGrade(db, 5, 5, 79, s2);

        addGrade(db, 6, 1, 71, s2);
        addGrade(db, 6, 2, 86, s2);
        addGrade(db, 6, 3, 80, s2);
        addGrade(db, 6, 4, 83, s1);
    }

    private void addGrade(SQLiteDatabase db, long studentId, long courseId, double score, String semester) {
        db.execSQL("INSERT INTO grade(student_id, course_id, score, semester) VALUES(?,?,?,?)",
                new Object[]{studentId, courseId, score, semester});
    }
}
