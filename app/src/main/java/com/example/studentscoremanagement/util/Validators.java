package com.example.studentscoremanagement.util;

import java.util.Locale;

/**
 * 表单输入合法性校验，返回 null 表示合法，否则返回提示文案。
 */
public final class Validators {
    private Validators() {
    }

    public static String validateStudentNo(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入学号";
        }
        String v = value.trim();
        if (!v.matches("[A-Za-z0-9]{4,20}")) {
            return "学号应为 4-20 位字母或数字";
        }
        return null;
    }

    public static String validateStudentName(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入姓名";
        }
        int len = value.trim().length();
        if (len < 2 || len > 20) {
            return "姓名长度应为 2-20 个字符";
        }
        return null;
    }

    public static String validateMajor(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入专业";
        }
        if (value.trim().length() > 30) {
            return "专业名称不能超过 30 个字符";
        }
        return null;
    }

    public static String validateCourseName(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入课程名";
        }
        if (value.trim().length() > 30) {
            return "课程名不能超过 30 个字符";
        }
        return null;
    }

    public static String validateTeacher(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入教师姓名";
        }
        if (value.trim().length() > 20) {
            return "教师姓名不能超过 20 个字符";
        }
        return null;
    }

    public static String validateCredit(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入学分";
        }
        try {
            double credit = Double.parseDouble(value.trim());
            if (Double.isNaN(credit) || Double.isInfinite(credit)) {
                return "学分格式不正确";
            }
            if (credit < 0.5 || credit > 10) {
                return "学分应在 0.5-10 之间";
            }
            return null;
        } catch (NumberFormatException e) {
            return "学分格式不正确";
        }
    }

    public static String validateScore(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入分数";
        }
        try {
            double score = Double.parseDouble(value.trim());
            if (Double.isNaN(score) || Double.isInfinite(score)) {
                return "分数格式不正确";
            }
            if (score < 0 || score > 100) {
                return "分数应在 0-100 之间";
            }
            return null;
        } catch (NumberFormatException e) {
            return "分数格式不正确";
        }
    }

    public static String validatePassLine(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入及格线";
        }
        try {
            int line = Integer.parseInt(value.trim());
            if (line < 0 || line > 100) {
                return "及格线应在 0-100 之间";
            }
            return null;
        } catch (NumberFormatException e) {
            return "及格线应为整数";
        }
    }

    /**
     * 分数区间校验：两个边界可以为空，分别代表不限；否则需在 0-100 且 min <= max。
     */
    public static String validateScoreRange(String minValue, String maxValue) {
        Double min = parseOptionalScore(minValue);
        Double max = parseOptionalScore(maxValue);
        if (min == null && minValue != null && !minValue.trim().isEmpty()) {
            return "最低分格式不正确";
        }
        if (max == null && maxValue != null && !maxValue.trim().isEmpty()) {
            return "最高分格式不正确";
        }
        if (min != null && (min < 0 || min > 100)) {
            return "最低分应在 0-100 之间";
        }
        if (max != null && (max < 0 || max > 100)) {
            return "最高分应在 0-100 之间";
        }
        if (min != null && max != null && min > max) {
            return "最低分不能大于最高分";
        }
        return null;
    }

    private static Double parseOptionalScore(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            double v = Double.parseDouble(value.trim());
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String validateSemester(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "请输入学期";
        }
        if (!value.trim().matches("\\d{4}-\\d{4}-[12]")) {
            return "学期格式应为 2025-2026-2";
        }
        return null;
    }

    public static String formatScore(double score) {
        if (Math.abs(score - Math.rint(score)) < 0.005) {
            return String.format(Locale.CHINA, "%.0f", score);
        }
        return String.format(Locale.CHINA, "%.1f", score);
    }

    public static String formatAverage(double score) {
        return String.format(Locale.CHINA, "%.1f", score);
    }
}
