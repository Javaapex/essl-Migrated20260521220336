package com.example.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceReportLogTest {

    private AttendanceReportLog log;

    @BeforeEach
    void setUp() {
        log = new AttendanceReportLog();
    }

    // --- getId / setId ---

    @Test
    void testSetAndGetId_normalValue() {
        log.setId(42L);
        assertEquals(42L, log.getId());
    }

    @Test
    void testSetAndGetId_nullValue() {
        log.setId(null);
        assertNull(log.getId());
    }

    @Test
    void testSetAndGetId_zeroValue() {
        log.setId(0L);
        assertEquals(0L, log.getId());
    }

    @Test
    void testSetAndGetId_largeValue() {
        log.setId(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, log.getId());
    }

    // --- getReportDate / setReportDate ---

    @Test
    void testSetAndGetReportDate_specificDate() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        log.setReportDate(date);
        assertEquals(LocalDate.of(2024, 6, 15), log.getReportDate());
    }

    @Test
    void testSetAndGetReportDate_nullValue() {
        log.setReportDate(null);
        assertNull(log.getReportDate());
    }

    @Test
    void testSetAndGetReportDate_today() {
        LocalDate today = LocalDate.now();
        log.setReportDate(today);
        assertEquals(today, log.getReportDate());
    }

    @Test
    void testSetAndGetReportDate_pastDate() {
        LocalDate past = LocalDate.of(2000, 1, 1);
        log.setReportDate(past);
        assertEquals(past, log.getReportDate());
    }

    @Test
    void testSetAndGetReportDate_futureDate() {
        LocalDate future = LocalDate.of(2099, 12, 31);
        log.setReportDate(future);
        assertEquals(future, log.getReportDate());
    }

    // --- getType / setType ---

    @Test
    void testSetAndGetType_daily() {
        log.setType("Daily");
        assertEquals("Daily", log.getType());
    }

    @Test
    void testSetAndGetType_weekly() {
        log.setType("Weekly");
        assertEquals("Weekly", log.getType());
    }

    @Test
    void testSetAndGetType_nullValue() {
        log.setType(null);
        assertNull(log.getType());
    }

    @Test
    void testSetAndGetType_emptyString() {
        log.setType("");
        assertEquals("", log.getType());
    }

    @Test
    void testSetAndGetType_overwriteValue() {
        log.setType("Daily");
        log.setType("Weekly");
        assertEquals("Weekly", log.getType());
    }

    // --- getSummary / setSummary ---

    @Test
    void testSetAndGetSummary_normalText() {
        log.setSummary("18 employees, 2 weekend workers");
        assertEquals("18 employees, 2 weekend workers", log.getSummary());
    }

    @Test
    void testSetAndGetSummary_nullValue() {
        log.setSummary(null);
        assertNull(log.getSummary());
    }

    @Test
    void testSetAndGetSummary_emptyString() {
        log.setSummary("");
        assertEquals("", log.getSummary());
    }

    @Test
    void testSetAndGetSummary_longText() {
        String longSummary = "A".repeat(1024);
        log.setSummary(longSummary);
        assertEquals(longSummary, log.getSummary());
        assertEquals(1024, log.getSummary().length());
    }

    @Test
    void testSetAndGetSummary_overwriteValue() {
        log.setSummary("First summary");
        log.setSummary("Second summary");
        assertEquals("Second summary", log.getSummary());
    }

    // --- getStatus / setStatus ---

    @Test
    void testSetAndGetStatus_success() {
        log.setStatus("Success");
        assertEquals("Success", log.getStatus());
    }

    @Test
    void testSetAndGetStatus_failed() {
        log.setStatus("Failed");
        assertEquals("Failed", log.getStatus());
    }

    @Test
    void testSetAndGetStatus_errorMessage() {
        log.setStatus("Error: Connection timeout");
        assertEquals("Error: Connection timeout", log.getStatus());
    }

    @Test
    void testSetAndGetStatus_nullValue() {
        log.setStatus(null);
        assertNull(log.getStatus());
    }

    @Test
    void testSetAndGetStatus_emptyString() {
        log.setStatus("");
        assertEquals("", log.getStatus());
    }

    @Test
    void testSetAndGetStatus_overwriteValue() {
        log.setStatus("Success");
        log.setStatus("Failed");
        assertEquals("Failed", log.getStatus());
    }

    // --- Default state ---

    @Test
    void testDefaultState_allFieldsNull() {
        AttendanceReportLog freshLog = new AttendanceReportLog();
        assertNull(freshLog.getId());
        assertNull(freshLog.getReportDate());
        assertNull(freshLog.getType());
        assertNull(freshLog.getSummary());
        assertNull(freshLog.getStatus());
    }

    // --- Full object population ---