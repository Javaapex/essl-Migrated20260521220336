package com.example.project.service;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceServiceTest {

    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceService();
    }

    private AttendanceSoapData createSoapData(String userId, String userName, String timestamp, String direction) {
        AttendanceSoapData data = new AttendanceSoapData();
        data.setUserId(userId);
        data.setUserName(userName);
        data.setTimeStamp(timestamp);
        data.setDirection(direction);
        return data;
    }

    // -------------------------------------------------------------------------
    // processSoapData: empty / null list
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_emptyList_returnsEmptyList() {
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_listWithSingleNullElement_returnsEmptyList() {
        List<AttendanceSoapData> input = new ArrayList<>();
        input.add(null);
        List<AttendanceRecord> result = attendanceService.processSoapData(input);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_allElementsNull_returnsEmptyList() {
        List<AttendanceSoapData> input = Arrays.asList(null, null, null);
        List<AttendanceRecord> result = attendanceService.processSoapData(input);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // -------------------------------------------------------------------------
    // processSoapData: null userId or null timestamp skipped
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_nullUserId_skipsEntry() {
        AttendanceSoapData data = createSoapData(null, "Alice", "2025-11-25T10:00:00", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_nullTimestamp_skipsEntry() {
        AttendanceSoapData data = createSoapData("1", "Alice", null, "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_invalidTimestampFormat_skipsEntry() {
        AttendanceSoapData data = createSoapData("1", "Alice", "not-a-date", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_timestampTooShort_skipsEntry() {
        AttendanceSoapData data = createSoapData("1", "Alice", "2025", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    // -------------------------------------------------------------------------
    // processSoapData: single valid IN record
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_singleInRecord_setsUserIdAndDate() {
        AttendanceSoapData data = createSoapData("42", "Bob", "2025-11-25T10:00:00", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));

        assertEquals(1, result.size());
        AttendanceRecord rec = result.get(0);
        assertEquals("42", rec.getUserId());
        assertEquals(LocalDate.of(2025, 11, 25), rec.getDate());
    }

    @Test
    void processSoapData_singleInRecord_setsInTimeAndNullOutTime() {
        AttendanceSoapData data = createSoapData("42", "Bob", "2025-11-25T10:00:00", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));

        AttendanceRecord rec = result.get(0);
        assertEquals(LocalDateTime.of(2025, 11, 25, 10, 0, 0), rec.getInTime());
        assertNull(rec.getOutTime());
    }

    @Test
    void processSoapData_singleInRecord_setsUserName() {
        AttendanceSoapData data = createSoapData("42", "Bob", "2025-11-25T10:00:00", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));

        assertEquals("Bob", result.get(0).getUserName());
    }

    // -------------------------------------------------------------------------
    // processSoapData: single valid OUT record
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_singleOutRecord_setsOutTimeAndNullInTime() {
        AttendanceSoapData data = createSoapData("10", "Carol", "2025-11-25T18:00:00", "OUT");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));

        assertEquals