package com.example.project.controller;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import com.example.project.model.AttendanceReportLog;
import com.example.project.service.AttendanceService;
import com.example.project.service.EmailService;
import com.example.project.service.WeeklyAttendanceReportService;
import com.example.project.service.AttendanceReportLogService;
import com.example.project.soap.SoapClient;
import com.example.project.soap.SoapParser;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SoapClient soapClient;

    @Mock
    private EmailService emailService;

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceReportLogService reportLogService;

    @InjectMocks
    private AttendanceController attendanceController;

    private SOAPMessage mockSoapMessage;

    @BeforeEach
    void setUp() {
        mockSoapMessage = mock(SOAPMessage.class);
    }

    // ===================== fetchAttendance tests =====================

    @Test
    void fetchAttendance_withDateParam_callsSoapWithGivenDate() throws Exception {
        String date = "2024-06-10";
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> records = new ArrayList<>();
        AttendanceRecord rec = new AttendanceRecord();
        records.add(rec);

        when(soapClient.callSoap(date, date)).thenReturn(mockSoapMessage);
        when(attendanceService.processSoapData(anyList())).thenReturn(records);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(mockSoapMessage)).thenReturn(soapData);

            List<AttendanceRecord> result = attendanceController.fetchAttendance(date);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(soapClient).callSoap(date, date);
        }
    }

    @Test
    void fetchAttendance_withNullDate_usesToday() throws Exception {
        String today = LocalDate.now().toString();
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> records = List.of(new AttendanceRecord(), new AttendanceRecord());

        when(soapClient.callSoap(today, today)).thenReturn(mockSoapMessage);
        when(attendanceService.processSoapData(anyList())).thenReturn(records);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(mockSoapMessage)).thenReturn(soapData);

            List<AttendanceRecord> result = attendanceController.fetchAttendance(null);

            assertNotNull(result);
            assertEquals(2, result.size());
            verify(soapClient).callSoap(today, today);
        }
    }

    @Test
    void fetchAttendance_whenSoapClientThrows_propagatesException() throws Exception {
        String date = "2024-06-10";
        when(soapClient.callSoap(date, date)).thenThrow(new RuntimeException("SOAP error"));

        assertThrows(RuntimeException.class, () -> attendanceController.fetchAttendance(date));
    }

    @Test
    void fetchAttendance_returnsEmptyListWhenNoRecords() throws Exception {
        String date = "2024-06-10";
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> emptyRecords = new ArrayList<>();

        when(soapClient.callSoap(date, date)).thenReturn(mockSoapMessage);
        when(attendanceService.processSoapData(anyList())).thenReturn(emptyRecords);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(mockSoapMessage)).thenReturn(soapData);

            List<AttendanceRecord> result = attendanceController.fetchAttendance(date);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ===================== getAttendance - daily tests =====================

    @Test
    void getAttendance_dailyType_returnsRecordsAndSummary() throws Exception {
        String date = "2024-06-10";
        List<AttendanceSoapData> soapData = new ArrayList<>();
        AttendanceRecord r1 = new AttendanceRecord();
        AttendanceRecord r2 = new AttendanceRecord();
        List<AttendanceRecord> records = List.of(r1, r2);

        when(soapClient.callSoap(date, date)).thenReturn(mock