package com.example.studentscoremanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.example.studentscoremanagement.util.Validators;

import org.junit.Test;

public class ValidatorsTest {

    @Test
    public void studentNo_acceptedAndRejected() {
        assertNull(Validators.validateStudentNo("2023001"));
        assertNull(Validators.validateStudentNo("S2023001"));
        assertNotNull(Validators.validateStudentNo(""));
        assertNotNull(Validators.validateStudentNo("123"));
        assertNotNull(Validators.validateStudentNo("2023-001"));
        assertNotNull(Validators.validateStudentNo("123456789012345678901"));
    }

    @Test
    public void studentNameAndMajor() {
        assertNull(Validators.validateStudentName("张明"));
        assertNotNull(Validators.validateStudentName("张"));
        assertNotNull(Validators.validateStudentName(" "));
        assertNull(Validators.validateMajor("计算机科学与技术"));
        assertNotNull(Validators.validateMajor(""));
    }

    @Test
    public void courseNameAndTeacherAndCredit() {
        assertNull(Validators.validateCourseName("数据结构"));
        assertNotNull(Validators.validateCourseName(""));
        assertNull(Validators.validateTeacher("周志强"));
        assertNotNull(Validators.validateTeacher(""));
        assertNull(Validators.validateCredit("4"));
        assertNull(Validators.validateCredit("3.5"));
        assertNull(Validators.validateCredit("0.5"));
        assertNull(Validators.validateCredit("10"));
        assertNotNull(Validators.validateCredit("0.4"));
        assertNotNull(Validators.validateCredit("10.5"));
        assertNotNull(Validators.validateCredit("abc"));
        assertNotNull(Validators.validateCredit(""));
    }

    @Test
    public void score_bounds() {
        assertNull(Validators.validateScore("0"));
        assertNull(Validators.validateScore("100"));
        assertNull(Validators.validateScore("88.5"));
        assertNotNull(Validators.validateScore("-1"));
        assertNotNull(Validators.validateScore("100.5"));
        assertNotNull(Validators.validateScore("九十分"));
        assertNotNull(Validators.validateScore(""));
    }

    @Test
    public void passLine_bounds() {
        assertNull(Validators.validatePassLine("60"));
        assertNull(Validators.validatePassLine("0"));
        assertNull(Validators.validatePassLine("100"));
        assertNotNull(Validators.validatePassLine("101"));
        assertNotNull(Validators.validatePassLine("-5"));
        assertNotNull(Validators.validatePassLine("59.5"));
        assertNotNull(Validators.validatePassLine(""));
    }

    @Test
    public void scoreRange_optionalBounds() {
        assertNull(Validators.validateScoreRange("", ""));
        assertNull(Validators.validateScoreRange("60", ""));
        assertNull(Validators.validateScoreRange("", "90"));
        assertNull(Validators.validateScoreRange("60", "60"));
        assertNotNull(Validators.validateScoreRange("90", "60"));
        assertNotNull(Validators.validateScoreRange("-1", "60"));
        assertNotNull(Validators.validateScoreRange("60", "120"));
        assertNotNull(Validators.validateScoreRange("abc", "80"));
        assertNotNull(Validators.validateScoreRange("60", "xyz"));
    }

    @Test
    public void semester_format() {
        assertNull(Validators.validateSemester("2025-2026-2"));
        assertNull(Validators.validateSemester("2025-2026-1"));
        assertNotNull(Validators.validateSemester(""));
        assertNotNull(Validators.validateSemester("2025-2026-3"));
        assertNotNull(Validators.validateSemester("2025-2"));
    }

    @Test
    public void formatting() {
        assertEquals("88", Validators.formatScore(88.0));
        assertEquals("88.5", Validators.formatScore(88.5));
        assertEquals("77.6", Validators.formatAverage(77.62));
    }
}
