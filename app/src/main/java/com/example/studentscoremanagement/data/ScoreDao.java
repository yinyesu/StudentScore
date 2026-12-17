package com.example.studentscoremanagement.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.model.CourseStats;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.model.GradeSummary;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.model.StudentStats;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 数据访问层：封装三张表的增删改查、条件筛选、排序与 AVG/MAX/MIN 聚合查询。
 */
public class ScoreDao {
    private static volatile ScoreDao instance;
    private final DatabaseHelper helper;

    private ScoreDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public static ScoreDao getInstance(Context context) {
        if (instance == null) {
            synchronized (ScoreDao.class) {
                if (instance == null) {
                    instance = new ScoreDao(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // ==================== 学生 ====================

    /**
     * 学生列表关联 grade 表聚合：COUNT 成绩数、AVG 平均分。
     */
    public List<Student> getStudents(String keyword) {
        List<Student> result = new ArrayList<>();
        String key = keyword == null ? "" : keyword.trim();
        String like = "%" + key + "%";
        String sql = "SELECT s.id, s.student_no, s.name, s.major, "
                + "COUNT(g.id) AS grade_count, COALESCE(AVG(g.score), 0) AS avg_score "
                + "FROM student s LEFT JOIN grade g ON g.student_id = s.id "
                + "WHERE s.student_no LIKE ? OR s.name LIKE ? OR s.major LIKE ? "
                + "GROUP BY s.id "
                + "ORDER BY s.student_no ASC";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{like, like, like})) {
            while (c.moveToNext()) {
                result.add(new Student(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("student_no")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("major")),
                        c.getInt(c.getColumnIndexOrThrow("grade_count")),
                        c.getDouble(c.getColumnIndexOrThrow("avg_score"))
                ));
            }
        }
        return result;
    }

    public Student getStudentById(long id) {
        String sql = "SELECT s.id, s.student_no, s.name, s.major, "
                + "COUNT(g.id) AS grade_count, COALESCE(AVG(g.score), 0) AS avg_score "
                + "FROM student s LEFT JOIN grade g ON g.student_id = s.id "
                + "WHERE s.id = ? GROUP BY s.id";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (c.moveToFirst()) {
                return new Student(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("student_no")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("major")),
                        c.getInt(c.getColumnIndexOrThrow("grade_count")),
                        c.getDouble(c.getColumnIndexOrThrow("avg_score"))
                );
            }
        }
        return null;
    }

    public long insertStudent(String studentNo, String name, String major) {
        ContentValues values = new ContentValues();
        values.put("student_no", studentNo);
        values.put("name", name);
        values.put("major", major);
        return helper.getWritableDatabase().insert(DatabaseHelper.TABLE_STUDENT, null, values);
    }

    public int updateStudent(long id, String studentNo, String name, String major) {
        ContentValues values = new ContentValues();
        values.put("student_no", studentNo);
        values.put("name", name);
        values.put("major", major);
        return helper.getWritableDatabase().update(DatabaseHelper.TABLE_STUDENT, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteStudent(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_STUDENT, "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean studentNoExists(String studentNo, long excludeId) {
        String sql = "SELECT COUNT(*) FROM student WHERE student_no = ? AND id <> ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{studentNo, String.valueOf(excludeId)})) {
            return c.moveToFirst() && c.getInt(0) > 0;
        }
    }

    // ==================== 课程 ====================

    /**
     * 课程列表关联 grade 表聚合：COUNT 选课成绩数、AVG 课程平均分。
     */
    public List<Course> getCourses(String keyword) {
        List<Course> result = new ArrayList<>();
        String key = keyword == null ? "" : keyword.trim();
        String like = "%" + key + "%";
        String sql = "SELECT c.id, c.name, c.teacher, c.credit, "
                + "COUNT(g.id) AS grade_count, COALESCE(AVG(g.score), 0) AS avg_score "
                + "FROM course c LEFT JOIN grade g ON g.course_id = c.id "
                + "WHERE c.name LIKE ? OR c.teacher LIKE ? "
                + "GROUP BY c.id "
                + "ORDER BY c.id ASC";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{like, like})) {
            while (c.moveToNext()) {
                result.add(new Course(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("teacher")),
                        c.getDouble(c.getColumnIndexOrThrow("credit")),
                        c.getInt(c.getColumnIndexOrThrow("grade_count")),
                        c.getDouble(c.getColumnIndexOrThrow("avg_score"))
                ));
            }
        }
        return result;
    }

    public Course getCourseById(long id) {
        String sql = "SELECT c.id, c.name, c.teacher, c.credit, "
                + "COUNT(g.id) AS grade_count, COALESCE(AVG(g.score), 0) AS avg_score "
                + "FROM course c LEFT JOIN grade g ON g.course_id = c.id "
                + "WHERE c.id = ? GROUP BY c.id";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (c.moveToFirst()) {
                return new Course(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("teacher")),
                        c.getDouble(c.getColumnIndexOrThrow("credit")),
                        c.getInt(c.getColumnIndexOrThrow("grade_count")),
                        c.getDouble(c.getColumnIndexOrThrow("avg_score"))
                );
            }
        }
        return null;
    }

    public long insertCourse(String name, double credit, String teacher) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("credit", credit);
        values.put("teacher", teacher);
        return helper.getWritableDatabase().insert(DatabaseHelper.TABLE_COURSE, null, values);
    }

    public int updateCourse(long id, String name, double credit, String teacher) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("credit", credit);
        values.put("teacher", teacher);
        return helper.getWritableDatabase().update(DatabaseHelper.TABLE_COURSE, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteCourse(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_COURSE, "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean courseNameExists(String name, long excludeId) {
        String sql = "SELECT COUNT(*) FROM course WHERE name = ? AND id <> ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{name, String.valueOf(excludeId)})) {
            return c.moveToFirst() && c.getInt(0) > 0;
        }
    }

    // ==================== 成绩 ====================

    private static final String GRADE_SELECT = "SELECT g.id, g.student_id, g.course_id, g.score, g.semester, "
            + "s.student_no, s.name AS student_name, c.name AS course_name, c.teacher, c.credit "
            + "FROM grade g "
            + "JOIN student s ON s.id = g.student_id "
            + "JOIN course c ON c.id = g.course_id ";

    private static class Filter {
        String where;
        String[] args;
    }

    private Filter buildFilter(Long studentId, Long courseId, String semester,
                               Double minScore, Double maxScore) {
        StringBuilder sb = new StringBuilder(" WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (studentId != null) {
            sb.append(" AND g.student_id = ?");
            args.add(String.valueOf(studentId));
        }
        if (courseId != null) {
            sb.append(" AND g.course_id = ?");
            args.add(String.valueOf(courseId));
        }
        if (semester != null && !semester.trim().isEmpty()) {
            sb.append(" AND g.semester = ?");
            args.add(semester.trim());
        }
        if (minScore != null) {
            sb.append(" AND g.score >= ?");
            args.add(String.valueOf(minScore));
        }
        if (maxScore != null) {
            sb.append(" AND g.score <= ?");
            args.add(String.valueOf(maxScore));
        }
        Filter f = new Filter();
        f.where = sb.toString();
        f.args = args.toArray(new String[0]);
        return f;
    }

    private String buildOrderBy(String sort) {
        if ("score_asc".equals(sort)) {
            return " ORDER BY g.score ASC, s.student_no ASC";
        }
        if ("student_asc".equals(sort)) {
            return " ORDER BY s.student_no ASC, g.score DESC";
        }
        if ("semester_desc".equals(sort)) {
            return " ORDER BY g.semester DESC, s.student_no ASC";
        }
        if ("course_asc".equals(sort)) {
            return " ORDER BY g.semester DESC, c.id ASC, s.student_no ASC";
        }
        return " ORDER BY g.score DESC, s.student_no ASC";
    }

    /**
     * 成绩条件查询：支持按学生、课程、学期、分数区间筛选，支持多种排序。
     */
    public List<GradeRecord> queryGrades(Long studentId, Long courseId, String semester,
                                         Double minScore, Double maxScore, String sort) {
        Filter f = buildFilter(studentId, courseId, semester, minScore, maxScore);
        String sql = GRADE_SELECT + f.where + buildOrderBy(sort);
        List<GradeRecord> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, f.args)) {
            while (c.moveToNext()) {
                result.add(readGrade(c));
            }
        }
        return result;
    }

    /**
     * 对筛选结果做聚合统计：COUNT + AVG(score)。
     */
    public GradeSummary getFilteredSummary(Long studentId, Long courseId, String semester,
                                           Double minScore, Double maxScore) {
        Filter f = buildFilter(studentId, courseId, semester, minScore, maxScore);
        String sql = "SELECT COUNT(*) AS cnt, COALESCE(AVG(g.score), 0) AS avg_score FROM grade g" + f.where;
        GradeSummary summary = new GradeSummary();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, f.args)) {
            if (c.moveToFirst()) {
                summary.count = c.getInt(c.getColumnIndexOrThrow("cnt"));
                summary.avgScore = c.getDouble(c.getColumnIndexOrThrow("avg_score"));
            }
        }
        return summary;
    }

    public List<GradeRecord> getGradesByStudent(long studentId) {
        Filter f = buildFilter(studentId, null, null, null, null);
        String sql = GRADE_SELECT + f.where + " ORDER BY g.semester DESC, c.id ASC";
        List<GradeRecord> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, f.args)) {
            while (c.moveToNext()) {
                result.add(readGrade(c));
            }
        }
        return result;
    }

    public List<GradeRecord> getGradesByCourse(long courseId) {
        Filter f = buildFilter(null, courseId, null, null, null);
        String sql = GRADE_SELECT + f.where + " ORDER BY g.score DESC, s.student_no ASC";
        List<GradeRecord> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, f.args)) {
            while (c.moveToNext()) {
                result.add(readGrade(c));
            }
        }
        return result;
    }

    public List<GradeRecord> getAllGrades() {
        return queryGrades(null, null, null, null, null, "course_asc");
    }

    public GradeRecord getGradeById(long id) {
        String sql = GRADE_SELECT + " WHERE g.id = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (c.moveToFirst()) {
                return readGrade(c);
            }
        }
        return null;
    }

    private GradeRecord readGrade(Cursor c) {
        GradeRecord g = new GradeRecord();
        g.id = c.getLong(c.getColumnIndexOrThrow("id"));
        g.studentId = c.getLong(c.getColumnIndexOrThrow("student_id"));
        g.courseId = c.getLong(c.getColumnIndexOrThrow("course_id"));
        g.score = c.getDouble(c.getColumnIndexOrThrow("score"));
        g.semester = c.getString(c.getColumnIndexOrThrow("semester"));
        g.studentNo = c.getString(c.getColumnIndexOrThrow("student_no"));
        g.studentName = c.getString(c.getColumnIndexOrThrow("student_name"));
        g.courseName = c.getString(c.getColumnIndexOrThrow("course_name"));
        g.teacher = c.getString(c.getColumnIndexOrThrow("teacher"));
        g.credit = c.getDouble(c.getColumnIndexOrThrow("credit"));
        return g;
    }

    public long insertGrade(long studentId, long courseId, double score, String semester) {
        ContentValues values = new ContentValues();
        values.put("student_id", studentId);
        values.put("course_id", courseId);
        values.put("score", score);
        values.put("semester", semester);
        return helper.getWritableDatabase().insert(DatabaseHelper.TABLE_GRADE, null, values);
    }

    public int updateGrade(long id, long studentId, long courseId, double score, String semester) {
        ContentValues values = new ContentValues();
        values.put("student_id", studentId);
        values.put("course_id", courseId);
        values.put("score", score);
        values.put("semester", semester);
        return helper.getWritableDatabase().update(DatabaseHelper.TABLE_GRADE, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteGrade(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_GRADE, "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean gradeExists(long studentId, long courseId, String semester, long excludeId) {
        String sql = "SELECT COUNT(*) FROM grade WHERE student_id = ? AND course_id = ? AND semester = ? AND id <> ?";
        String[] args = {String.valueOf(studentId), String.valueOf(courseId), semester, String.valueOf(excludeId)};
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            return c.moveToFirst() && c.getInt(0) > 0;
        }
    }

    public List<String> getSemesters() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT semester FROM grade ORDER BY semester DESC";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                list.add(c.getString(0));
            }
        }
        return list;
    }

    // ==================== 聚合统计 ====================

    public int getStudentCount() {
        return queryInt("SELECT COUNT(*) FROM student");
    }

    public int getCourseCount() {
        return queryInt("SELECT COUNT(*) FROM course");
    }

    public int getGradeCount() {
        return queryInt("SELECT COUNT(*) FROM grade");
    }

    /**
     * 全校总平均分：SELECT AVG(score) FROM grade。
     */
    public double getOverallAverage() {
        String sql = "SELECT COALESCE(AVG(score), 0) FROM grade";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    /**
     * 单个学生统计：COUNT、AVG(score)、及格人次（按传入的及格线判定）。
     */
    public StudentStats getStudentStats(long studentId, int passLine) {
        StudentStats stats = new StudentStats();
        String sql = "SELECT COUNT(*) AS cnt, COALESCE(AVG(score), 0) AS avg_score, "
                + "COALESCE(SUM(CASE WHEN score >= ? THEN 1 ELSE 0 END), 0) AS passed "
                + "FROM grade WHERE student_id = ?";
        String[] args = {String.valueOf(passLine), String.valueOf(studentId)};
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            if (c.moveToFirst()) {
                stats.count = c.getInt(c.getColumnIndexOrThrow("cnt"));
                stats.avgScore = c.getDouble(c.getColumnIndexOrThrow("avg_score"));
                stats.passed = c.getInt(c.getColumnIndexOrThrow("passed"));
                stats.passRate = stats.count == 0 ? 0 : stats.passed * 100.0 / stats.count;
            }
        }
        return stats;
    }

    /**
     * 单门课程统计：COUNT、AVG(score)、MAX(score)、MIN(score)、及格人次。
     */
    public CourseStats getCourseStats(long courseId, int passLine) {
        CourseStats stats = new CourseStats();
        String sql = "SELECT COUNT(*) AS cnt, COALESCE(AVG(score), 0) AS avg_score, "
                + "COALESCE(MAX(score), 0) AS max_score, COALESCE(MIN(score), 0) AS min_score, "
                + "COALESCE(SUM(CASE WHEN score >= ? THEN 1 ELSE 0 END), 0) AS passed "
                + "FROM grade WHERE course_id = ?";
        String[] args = {String.valueOf(passLine), String.valueOf(courseId)};
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            if (c.moveToFirst()) {
                stats.count = c.getInt(c.getColumnIndexOrThrow("cnt"));
                stats.avgScore = c.getDouble(c.getColumnIndexOrThrow("avg_score"));
                stats.maxScore = c.getDouble(c.getColumnIndexOrThrow("max_score"));
                stats.minScore = c.getDouble(c.getColumnIndexOrThrow("min_score"));
                stats.passed = c.getInt(c.getColumnIndexOrThrow("passed"));
                stats.passRate = stats.count == 0 ? 0 : stats.passed * 100.0 / stats.count;
            }
        }
        return stats;
    }

    private int queryInt(String sql) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public static String scoreText(double score) {
        if (Math.abs(score - Math.rint(score)) < 0.005) {
            return String.format(Locale.CHINA, "%.0f", score);
        }
        return String.format(Locale.CHINA, "%.1f", score);
    }
}
