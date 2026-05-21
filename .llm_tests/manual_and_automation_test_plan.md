# Test Plan: Migrated Java Spring Boot Attendance Project

---

## 1. Unit Test Inventory

### 1.1 `ProjectApplication`

| Class/Method | What to Assert |
|---|---|
| `main()` | Application context loads without errors; `@EnableScheduling` bean is registered |
| Spring context | All beans (`AttendanceController`, `AttendanceCronPM`, services) are wired correctly |

```java
@SpringBootTest
class ProjectApplicationTest {
    @Autowired ApplicationContext context;

    @Test void contextLoads() { assertNotNull(context); }

    @Test void schedulingEnabled() {
        assertNotNull(context.getBean(AttendanceCronPM.class));
    }
}
```

---

### 1.2 `AttendanceController`

| Method | Inputs | Assert |
|---|---|---|
| `buildSummary(int, String)` | `(1, "Manual")` | Returns `"1 Employee (Manual)"` |
| `buildSummary(int, String)` | `(5, "Manual")` | Returns `"5 Employees (Manual)"` |
| `buildSummary(int, String)` | `(1, "Auto")` | Returns `"1 Employee"` (non-manual label) |
| `buildSummary(int, String)` | `(0, "Manual")` | Returns `"0 Employees (Manual)"` |
| `sendAttendanceEmailHtml()` | Valid date range | Returns `HTTP 200` with non-null body |
| `sendAttendanceEmailHtml()` | Null params (Cron call) | Defaults to today's date; no `NullPointerException` |
| SOAP integration path | Mock `SoapClient` returns valid `SOAPMessage` | `SoapParser` parses without exception; records saved |
| SOAP integration path | `SoapClient` throws exception | Returns `HTTP 500` or error response; logs error |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @InjectMocks AttendanceController controller;
    @Mock AttendanceService attendanceService;
    @Mock SoapClient soapClient;
    @Mock EmailService emailService;
    @Mock WeeklyAttendanceReportService weeklyReportService;
    @Mock AttendanceReportLogService reportLogService;

    // Access private method via reflection or package-private for testing
    @Test void buildSummary_singular_manual() throws Exception {
        var method = AttendanceController.class
            .getDeclaredMethod("buildSummary", int.class, String.class);
        method.setAccessible(true);
        assertEquals("1 Employee (Manual)", method.invoke(controller, 1, "Manual"));
    }

    @Test void buildSummary_plural_manual() throws Exception {
        var method = AttendanceController.class
            .getDeclaredMethod("buildSummary", int.class, String.class);
        method.setAccessible(true);
        assertEquals("5 Employees (Manual)", method.invoke(controller, 5, "Manual"));
    }
}
```

---

### 1.3 `AttendanceCronPM`

| Method | Inputs | Assert |
|---|---|---|
| `sendDailyEmail()` | Normal execution | `attendanceController.sendAttendanceEmailHtml(null, null, null, "Cron")` called exactly once |
| `sendDailyEmail()` | Controller throws `RuntimeException` | Exception is caught; error is logged; no re-throw |
| Cron expression | `"0 0 21 * * *"` | Parses as valid cron; fires at 21:00 daily |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceCronPMTest {

    @Mock WeeklyAttendanceReportService weeklyReportService;
    @Mock AttendanceController attendanceController;
    @InjectMocks AttendanceCronPM cron;

    @Test void sendDailyEmail_callsController() {
        cron.sendDailyEmail();
        verify(attendanceController, times(1))
            .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test void sendDailyEmail_handlesException() {
        doThrow(new RuntimeException("SOAP failure"))
            .when(attendanceController)
            .sendAttendanceEmailHtml(any(), any(), any(), eq("Cron"));
        assertDoesNotThrow(() -> cron.sendDailyEmail());
    }
}
```

---

### 1.4 Supporting Classes

| Class | Key Assertions |
|---|---|
| `AttendanceRecord` | Field mapping, equals/hashCode, null safety |
| `AttendanceSoapData` | XML deserialization produces correct field values |
| `AttendanceReportLog` | Timestamps auto-populated; persists/retrieves correctly |
| `SoapClient` | Builds valid `SOAPMessage`; endpoint URL injected from config |
| `SoapParser` | Parses well-formed XML → correct `AttendanceSoapData`; throws on malformed XML |
| `AttendanceService` | CRUD operations; date-range queries return correct records |
| `WeeklyAttendanceReportService` | Weekly aggregation logic; boundary dates (Mon–Sun) correct |
| `EmailService` | MIME message constructed; `To`/`Subject`/`Body` fields populated |
| `AttendanceReportLogService` | Saves log entry; retrieves by date range |

---

## 2. Automated Test Plan

### 2.1 Integration Tests

```
Framework: Spring Boot Test + Testcontainers (DB) + WireMock (SOAP endpoint)
```

| Test ID | Scenario | Steps | Expected Result |
|---|---|---|---|
| INT-01 | Full attendance fetch & save | POST `/api/attendance/fetch` with valid date | Records saved to DB; `HTTP 200` |
| INT-02 | SOAP endpoint