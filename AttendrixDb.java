package com.attendrix.app.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.attendrix.app.core.AppException;
import com.attendrix.app.core.Constants;
import com.attendrix.app.core.ErrorCode;
import com.attendrix.app.data.model.Announcement;
import com.attendrix.app.data.model.AttendanceRecord;
import com.attendrix.app.data.model.AttendanceStatus;
import com.attendrix.app.data.model.BreakSpan;
import com.attendrix.app.data.model.Employee;
import com.attendrix.app.data.model.EmployeeStatus;
import com.attendrix.app.data.model.Holiday;
import com.attendrix.app.data.model.LeaveBalance;
import com.attendrix.app.data.model.LeaveRequest;
import com.attendrix.app.data.model.LeaveStatus;
import com.attendrix.app.data.model.LeaveType;
import com.attendrix.app.data.model.OfficeConfig;
import com.attendrix.app.data.model.Role;
import com.attendrix.app.data.model.Shift;
import com.attendrix.app.data.model.SuspiciousAttempt;
import com.attendrix.app.data.model.SyncJob;
import com.attendrix.app.data.model.SyncState;

import java.util.ArrayList;
import java.util.List;

public final class AttendrixDb extends SQLiteOpenHelper {
    public interface Work<T> {
        T run() throws AppException;
    }

    private static volatile AttendrixDb instance;

    public static AttendrixDb get(Context context) {
        if (instance == null) {
            synchronized (AttendrixDb.class) {
                if (instance == null) {
                    instance = new AttendrixDb(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private AttendrixDb(Context context) {
        super(context, Constants.DB_NAME, null, Constants.DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE employees ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "employee_code TEXT NOT NULL UNIQUE,"
                + "firebase_uid TEXT,"
                + "full_name TEXT NOT NULL,"
                + "email TEXT NOT NULL UNIQUE,"
                + "phone TEXT,"
                + "department TEXT,"
                + "designation TEXT,"
                + "role TEXT NOT NULL,"
                + "status TEXT NOT NULL,"
                + "face_registered INTEGER NOT NULL DEFAULT 0,"
                + "shift_id INTEGER,"
                + "joining_date TEXT,"
                + "device_hash TEXT,"
                + "password_salt BLOB,"
                + "password_hash BLOB,"
                + "photo_local TEXT,"
                + "photo_url TEXT,"
                + "remote_id TEXT,"
                + "sync_state TEXT NOT NULL,"
                + "created_at INTEGER NOT NULL,"
                + "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE face_templates ("
                + "employee_code TEXT PRIMARY KEY,"
                + "template BLOB NOT NULL,"
                + "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE shifts ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "start_minute INTEGER NOT NULL,"
                + "end_minute INTEGER NOT NULL,"
                + "grace_minutes INTEGER NOT NULL,"
                + "weekly_off_mask INTEGER NOT NULL,"
                + "sync_state TEXT NOT NULL)");
        db.execSQL("CREATE TABLE office_config ("
                + "id INTEGER PRIMARY KEY CHECK (id = 1),"
                + "company_name TEXT,"
                + "address TEXT,"
                + "latitude REAL,"
                + "longitude REAL,"
                + "radius_meters REAL,"
                + "configured INTEGER NOT NULL,"
                + "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE attendance ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "remote_id TEXT,"
                + "employee_code TEXT NOT NULL,"
                + "work_date TEXT NOT NULL,"
                + "punch_in_at INTEGER,"
                + "punch_out_at INTEGER,"
                + "in_lat REAL,"
                + "in_lng REAL,"
                + "out_lat REAL,"
                + "out_lng REAL,"
                + "in_accuracy REAL,"
                + "out_accuracy REAL,"
                + "in_verified INTEGER,"
                + "out_verified INTEGER,"
                + "in_mock INTEGER,"
                + "out_mock INTEGER,"
                + "in_face_score REAL,"
                + "out_face_score REAL,"
                + "status TEXT NOT NULL,"
                + "late_minutes INTEGER NOT NULL DEFAULT 0,"
                + "early_minutes INTEGER NOT NULL DEFAULT 0,"
                + "break_minutes INTEGER NOT NULL DEFAULT 0,"
                + "work_minutes INTEGER NOT NULL DEFAULT 0,"
                + "overtime_minutes INTEGER NOT NULL DEFAULT 0,"
                + "zone_id TEXT,"
                + "sync_state TEXT NOT NULL,"
                + "created_at INTEGER NOT NULL,"
                + "updated_at INTEGER NOT NULL,"
                + "UNIQUE(employee_code, work_date))");
        db.execSQL("CREATE TABLE breaks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "attendance_id INTEGER NOT NULL,"
                + "start_at INTEGER NOT NULL,"
                + "end_at INTEGER,"
                + "sync_state TEXT NOT NULL)");
        db.execSQL("CREATE TABLE leave_balances ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "employee_code TEXT NOT NULL,"
                + "leave_type TEXT NOT NULL,"
                + "year INTEGER NOT NULL,"
                + "allocated REAL NOT NULL,"
                + "used REAL NOT NULL,"
                + "sync_state TEXT NOT NULL,"
                + "UNIQUE(employee_code, leave_type, year))");
        db.execSQL("CREATE TABLE leave_requests ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "remote_id TEXT,"
                + "employee_code TEXT NOT NULL,"
                + "leave_type TEXT NOT NULL,"
                + "start_date TEXT NOT NULL,"
                + "end_date TEXT NOT NULL,"
                + "days REAL NOT NULL,"
                + "half_day INTEGER NOT NULL,"
                + "reason TEXT NOT NULL,"
                + "status TEXT NOT NULL,"
                + "reviewer_code TEXT,"
                + "review_note TEXT,"
                + "sync_state TEXT NOT NULL,"
                + "created_at INTEGER NOT NULL,"
                + "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE holidays ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "holiday_date TEXT NOT NULL UNIQUE,"
                + "name TEXT NOT NULL,"
                + "sync_state TEXT NOT NULL)");
        db.execSQL("CREATE TABLE announcements ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "remote_id TEXT,"
                + "title TEXT NOT NULL,"
                + "body TEXT NOT NULL,"
                + "author_code TEXT,"
                + "created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE suspicious ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "remote_id TEXT,"
                + "employee_code TEXT NOT NULL,"
                + "attempted_at INTEGER NOT NULL,"
                + "latitude REAL,"
                + "longitude REAL,"
                + "reason TEXT NOT NULL,"
                + "sync_state TEXT NOT NULL)");
        db.execSQL("CREATE TABLE sync_queue ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "entity_type TEXT NOT NULL,"
                + "entity_id INTEGER NOT NULL,"
                + "operation TEXT NOT NULL,"
                + "attempts INTEGER NOT NULL,"
                + "last_error TEXT,"
                + "created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE session ("
                + "id INTEGER PRIMARY KEY CHECK (id = 1),"
                + "employee_code TEXT NOT NULL,"
                + "logged_in_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_attendance_employee_date ON attendance(employee_code, work_date)");
        db.execSQL("CREATE INDEX idx_leave_employee ON leave_requests(employee_code, status)");
        db.execSQL("CREATE INDEX idx_sync_queue ON sync_queue(entity_type, entity_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the current schema. Future migrations belong here.
    }

    public synchronized <T> T transaction(Work<T> work) throws AppException {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            T value = work.run();
            db.setTransactionSuccessful();
            return value;
        } finally {
            db.endTransaction();
        }
    }

    public synchronized void ensureDefaultShift() {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM shifts", null)) {
            if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                ContentValues values = new ContentValues();
                values.put("name", "General");
                values.put("start_minute", Constants.DEFAULT_SHIFT_START);
                values.put("end_minute", Constants.DEFAULT_SHIFT_END);
                values.put("grace_minutes", Constants.DEFAULT_GRACE_MINUTES);
                values.put("weekly_off_mask", Constants.DEFAULT_WEEKLY_OFF_MASK);
                values.put("sync_state", SyncState.PENDING.name());
                db.insert("shifts", null, values);
            }
        }
    }

    public synchronized int employeeCount() {
        return scalar("SELECT COUNT(*) FROM employees");
    }

    public synchronized void insertEmployee(Employee employee) {
        getWritableDatabase().insertOrThrow("employees", null, employeeValues(employee));
        employee.id = findEmployeeByCode(employee.employeeCode).id;
    }

    public synchronized void updateEmployee(Employee employee) {
        getWritableDatabase().update("employees", employeeValues(employee), "id=?", new String[]{String.valueOf(employee.id)});
    }

    public synchronized void deleteEmployee(long id) {
        Employee employee = findEmployeeById(id);
        getWritableDatabase().delete("employees", "id=?", new String[]{String.valueOf(id)});
        if (employee != null) {
            getWritableDatabase().delete("face_templates", "employee_code=?", new String[]{employee.employeeCode});
        }
    }

    public synchronized Employee findEmployeeByCode(String code) {
        return oneEmployee("SELECT * FROM employees WHERE employee_code=? LIMIT 1", new String[]{code});
    }

    public synchronized Employee findEmployeeByEmail(String email) {
        return oneEmployee("SELECT * FROM employees WHERE email=? LIMIT 1", new String[]{email});
    }

    public synchronized Employee findEmployeeByUid(String uid) {
        return oneEmployee("SELECT * FROM employees WHERE firebase_uid=? LIMIT 1", new String[]{uid});
    }

    public synchronized Employee findEmployeeById(long id) {
        return oneEmployee("SELECT * FROM employees WHERE id=? LIMIT 1", new String[]{String.valueOf(id)});
    }

    public synchronized Employee findByIdentifier(String identifier) {
        return oneEmployee("SELECT * FROM employees WHERE employee_code=? OR email=? LIMIT 1", new String[]{identifier, identifier});
    }

    public synchronized List<Employee> listEmployees() {
        List<Employee> people = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM employees ORDER BY full_name COLLATE NOCASE", null)) {
            while (cursor.moveToNext()) {
                people.add(mapEmployee(cursor));
            }
        }
        return people;
    }

    public synchronized void saveFaceTemplate(String code, byte[] template) {
        ContentValues values = new ContentValues();
        values.put("employee_code", code);
        values.put("template", template);
        values.put("updated_at", System.currentTimeMillis());
        getWritableDatabase().insertWithOnConflict("face_templates", null, values, SQLiteDatabase.CONFLICT_REPLACE);
        ContentValues flag = new ContentValues();
        flag.put("face_registered", 1);
        flag.put("updated_at", System.currentTimeMillis());
        getWritableDatabase().update("employees", flag, "employee_code=?", new String[]{code});
    }

    public synchronized byte[] faceTemplate(String code) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT template FROM face_templates WHERE employee_code=? LIMIT 1", new String[]{code})) {
            if (!cursor.moveToFirst() || cursor.isNull(0)) {
                return null;
            }
            return cursor.getBlob(0);
        }
    }

    public synchronized void clearFaceTemplate(String code) {
        getWritableDatabase().delete("face_templates", "employee_code=?", new String[]{code});
        ContentValues flag = new ContentValues();
        flag.put("face_registered", 0);
        flag.put("updated_at", System.currentTimeMillis());
        getWritableDatabase().update("employees", flag, "employee_code=?", new String[]{code});
    }

    public synchronized void setSession(String employeeCode) {
        ContentValues values = new ContentValues();
        values.put("id", 1);
        values.put("employee_code", employeeCode);
        values.put("logged_in_at", System.currentTimeMillis());
        getWritableDatabase().insertWithOnConflict("session", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public synchronized void clearSession() {
        getWritableDatabase().delete("session", "id=1", null);
    }

    public synchronized String sessionCode() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT employee_code FROM session WHERE id=1", null)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return cursor.getString(0);
        }
    }

    public synchronized long insertShift(Shift shift) {
        return getWritableDatabase().insertOrThrow("shifts", null, shiftValues(shift));
    }

    public synchronized void updateShift(Shift shift) {
        getWritableDatabase().update("shifts", shiftValues(shift), "id=?", new String[]{String.valueOf(shift.id)});
    }

    public synchronized void deleteShift(long id) {
        int used = scalar("SELECT COUNT(*) FROM employees WHERE shift_id=" + id);
        if (used > 0) {
            return;
        }
        getWritableDatabase().delete("shifts", "id=?", new String[]{String.valueOf(id)});
    }

    public synchronized boolean shiftInUse(long id) {
        return scalar("SELECT COUNT(*) FROM employees WHERE shift_id=" + id) > 0;
    }

    public synchronized Shift findShift(long id) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM shifts WHERE id=? LIMIT 1", new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapShift(cursor);
        }
    }

    public synchronized Shift firstShift() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM shifts ORDER BY id LIMIT 1", null)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapShift(cursor);
        }
    }

    public synchronized List<Shift> listShifts() {
        List<Shift> shifts = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM shifts ORDER BY name", null)) {
            while (cursor.moveToNext()) {
                shifts.add(mapShift(cursor));
            }
        }
        return shifts;
    }

    public synchronized void saveOffice(OfficeConfig office) {
        ContentValues values = new ContentValues();
        values.put("id", 1);
        values.put("company_name", office.companyName);
        values.put("address", office.address);
        values.put("latitude", office.latitude);
        values.put("longitude", office.longitude);
        values.put("radius_meters", office.radiusMeters);
        values.put("configured", office.configured ? 1 : 0);
        values.put("updated_at", office.updatedAt);
        getWritableDatabase().insertWithOnConflict("office_config", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public synchronized OfficeConfig office() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM office_config WHERE id=1", null)) {
            if (!cursor.moveToFirst()) {
                return new OfficeConfig();
            }
            OfficeConfig office = new OfficeConfig();
            office.companyName = text(cursor, "company_name");
            office.address = text(cursor, "address");
            office.latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
            office.longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
            office.radiusMeters = cursor.getDouble(cursor.getColumnIndexOrThrow("radius_meters"));
            office.configured = cursor.getInt(cursor.getColumnIndexOrThrow("configured")) == 1;
            office.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"));
            return office;
        }
    }

    public synchronized long insertAttendance(AttendanceRecord record) {
        return getWritableDatabase().insertOrThrow("attendance", null, attendanceValues(record));
    }

    public synchronized void updateAttendance(AttendanceRecord record) {
        getWritableDatabase().update("attendance", attendanceValues(record), "id=?", new String[]{String.valueOf(record.id)});
    }

    public synchronized AttendanceRecord attendanceByDate(String code, String date) {
        return oneAttendance("SELECT * FROM attendance WHERE employee_code=? AND work_date=? LIMIT 1", new String[]{code, date});
    }

    public synchronized AttendanceRecord latestOpenAttendance(String code, long since) {
        return oneAttendance(
                "SELECT * FROM attendance WHERE employee_code=? AND punch_in_at>? AND (punch_out_at IS NULL OR punch_out_at=0) ORDER BY punch_in_at DESC LIMIT 1",
                new String[]{code, String.valueOf(since)});
    }

    public synchronized List<AttendanceRecord> attendanceBetween(String code, String from, String to) {
        String sql = code == null
                ? "SELECT a.*, e.full_name FROM attendance a LEFT JOIN employees e ON e.employee_code=a.employee_code WHERE a.work_date>=? AND a.work_date<=? ORDER BY a.work_date DESC, e.full_name"
                : "SELECT a.*, e.full_name FROM attendance a LEFT JOIN employees e ON e.employee_code=a.employee_code WHERE a.employee_code=? AND a.work_date>=? AND a.work_date<=? ORDER BY a.work_date DESC";
        String[] args = code == null ? new String[]{from, to} : new String[]{code, from, to};
        List<AttendanceRecord> records = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                records.add(mapAttendance(cursor, true));
            }
        }
        return records;
    }

    public synchronized List<AttendanceRecord> pendingAttendance() {
        List<AttendanceRecord> records = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM attendance WHERE sync_state IN ('PENDING','FAILED') ORDER BY updated_at", null)) {
            while (cursor.moveToNext()) {
                records.add(mapAttendance(cursor, false));
            }
        }
        return records;
    }

    public synchronized long insertBreak(BreakSpan span) {
        ContentValues values = new ContentValues();
        values.put("attendance_id", span.attendanceId);
        values.put("start_at", span.startAt);
        if (span.endAt > 0L) {
            values.put("end_at", span.endAt);
        }
        values.put("sync_state", span.syncState.name());
        return getWritableDatabase().insertOrThrow("breaks", null, values);
    }

    public synchronized void updateBreak(BreakSpan span) {
        ContentValues values = new ContentValues();
        values.put("end_at", span.endAt);
        values.put("sync_state", span.syncState.name());
        getWritableDatabase().update("breaks", values, "id=?", new String[]{String.valueOf(span.id)});
    }

    public synchronized BreakSpan openBreak(long attendanceId) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM breaks WHERE attendance_id=? AND (end_at IS NULL OR end_at=0) ORDER BY start_at DESC LIMIT 1",
                new String[]{String.valueOf(attendanceId)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapBreak(cursor);
        }
    }

    public synchronized int closedBreakMinutes(long attendanceId) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM((end_at-start_at)/60000),0) FROM breaks WHERE attendance_id=? AND end_at>start_at",
                new String[]{String.valueOf(attendanceId)})) {
            if (!cursor.moveToFirst()) {
                return 0;
            }
            return cursor.getInt(0);
        }
    }

    public synchronized void upsertBalance(LeaveBalance balance) {
        ContentValues values = new ContentValues();
        values.put("employee_code", balance.employeeCode);
        values.put("leave_type", balance.type.name());
        values.put("year", balance.year);
        values.put("allocated", balance.allocated);
        values.put("used", balance.used);
        values.put("sync_state", balance.syncState.name());
        getWritableDatabase().insertWithOnConflict("leave_balances", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public synchronized List<LeaveBalance> balances(String code, int year) {
        List<LeaveBalance> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM leave_balances WHERE employee_code=? AND year=? ORDER BY leave_type",
                new String[]{code, String.valueOf(year)})) {
            while (cursor.moveToNext()) {
                list.add(mapBalance(cursor));
            }
        }
        return list;
    }

    public synchronized LeaveBalance balance(String code, LeaveType type, int year) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM leave_balances WHERE employee_code=? AND leave_type=? AND year=? LIMIT 1",
                new String[]{code, type.name(), String.valueOf(year)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapBalance(cursor);
        }
    }

    public synchronized long insertLeave(LeaveRequest request) {
        long id = getWritableDatabase().insertOrThrow("leave_requests", null, leaveValues(request));
        request.id = id;
        return id;
    }

    public synchronized void updateLeave(LeaveRequest request) {
        getWritableDatabase().update("leave_requests", leaveValues(request), "id=?", new String[]{String.valueOf(request.id)});
    }

    public synchronized LeaveRequest findLeave(long id) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT r.*, e.full_name FROM leave_requests r LEFT JOIN employees e ON e.employee_code=r.employee_code WHERE r.id=? LIMIT 1",
                new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapLeave(cursor, true);
        }
    }

    public synchronized List<LeaveRequest> leavesForEmployee(String code) {
        return leaveQuery("SELECT r.*, e.full_name FROM leave_requests r LEFT JOIN employees e ON e.employee_code=r.employee_code WHERE r.employee_code=? ORDER BY r.created_at DESC", new String[]{code});
    }

    public synchronized List<LeaveRequest> leavesByStatus(LeaveStatus status) {
        return leaveQuery("SELECT r.*, e.full_name FROM leave_requests r LEFT JOIN employees e ON e.employee_code=r.employee_code WHERE r.status=? ORDER BY r.created_at", new String[]{status.name()});
    }

    public synchronized List<LeaveRequest> overlappingLeaves(String code, String start, String end) {
        return leaveQuery(
                "SELECT r.*, e.full_name FROM leave_requests r LEFT JOIN employees e ON e.employee_code=r.employee_code "
                        + "WHERE r.employee_code=? AND r.status IN ('PENDING','APPROVED') AND r.start_date<=? AND r.end_date>=?",
                new String[]{code, end, start});
    }

    public synchronized List<LeaveRequest> approvedLeavesBetween(String code, String start, String end) {
        return leaveQuery(
                "SELECT r.*, e.full_name FROM leave_requests r LEFT JOIN employees e ON e.employee_code=r.employee_code "
                        + "WHERE r.employee_code=? AND r.status='APPROVED' AND r.start_date<=? AND r.end_date>=?",
                new String[]{code, end, start});
    }

    public synchronized List<LeaveRequest> pendingLeavesSync() {
        return leaveQuery("SELECT * FROM leave_requests WHERE sync_state IN ('PENDING','FAILED') ORDER BY updated_at", null);
    }

    public synchronized long insertHoliday(Holiday holiday) {
        ContentValues values = new ContentValues();
        values.put("holiday_date", holiday.date);
        values.put("name", holiday.name);
        values.put("sync_state", holiday.syncState.name());
        return getWritableDatabase().insertOrThrow("holidays", null, values);
    }

    public synchronized void deleteHoliday(long id) {
        getWritableDatabase().delete("holidays", "id=?", new String[]{String.valueOf(id)});
    }

    public synchronized Holiday findHolidayByDate(String date) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM holidays WHERE holiday_date=? LIMIT 1", new String[]{date})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapHoliday(cursor);
        }
    }

    public synchronized List<Holiday> holidaysBetween(String start, String end) {
        List<Holiday> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM holidays WHERE holiday_date>=? AND holiday_date<=? ORDER BY holiday_date",
                new String[]{start, end})) {
            while (cursor.moveToNext()) {
                list.add(mapHoliday(cursor));
            }
        }
        return list;
    }

    public synchronized List<Holiday> allHolidays() {
        List<Holiday> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM holidays ORDER BY holiday_date", null)) {
            while (cursor.moveToNext()) {
                list.add(mapHoliday(cursor));
            }
        }
        return list;
    }

    public synchronized long insertAnnouncement(Announcement announcement) {
        ContentValues values = new ContentValues();
        values.put("remote_id", announcement.remoteId);
        values.put("title", announcement.title);
        values.put("body", announcement.body);
        values.put("author_code", announcement.authorCode);
        values.put("created_at", announcement.createdAt);
        return getWritableDatabase().insertOrThrow("announcements", null, values);
    }

    public synchronized List<Announcement> announcements() {
        List<Announcement> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM announcements ORDER BY created_at DESC", null)) {
            while (cursor.moveToNext()) {
                list.add(mapAnnouncement(cursor));
            }
        }
        return list;
    }

    public synchronized Announcement findAnnouncementByRemote(String remoteId) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM announcements WHERE remote_id=? LIMIT 1", new String[]{remoteId})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapAnnouncement(cursor);
        }
    }

    public synchronized long insertSuspicious(SuspiciousAttempt attempt) {
        ContentValues values = new ContentValues();
        values.put("remote_id", attempt.remoteId);
        values.put("employee_code", attempt.employeeCode);
        values.put("attempted_at", attempt.attemptedAt);
        values.put("latitude", attempt.latitude);
        values.put("longitude", attempt.longitude);
        values.put("reason", attempt.reason);
        values.put("sync_state", attempt.syncState.name());
        return getWritableDatabase().insertOrThrow("suspicious", null, values);
    }

    public synchronized List<SuspiciousAttempt> suspiciousSince(long since) {
        List<SuspiciousAttempt> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM suspicious WHERE attempted_at>=? ORDER BY attempted_at DESC",
                new String[]{String.valueOf(since)})) {
            while (cursor.moveToNext()) {
                list.add(mapSuspicious(cursor));
            }
        }
        return list;
    }

    public synchronized List<SuspiciousAttempt> pendingSuspicious() {
        List<SuspiciousAttempt> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM suspicious WHERE sync_state IN ('PENDING','FAILED') ORDER BY attempted_at", null)) {
            while (cursor.moveToNext()) {
                list.add(mapSuspicious(cursor));
            }
        }
        return list;
    }

    public synchronized void updateSuspiciousSync(SuspiciousAttempt attempt) {
        ContentValues values = new ContentValues();
        values.put("remote_id", attempt.remoteId);
        values.put("sync_state", attempt.syncState.name());
        getWritableDatabase().update("suspicious", values, "id=?", new String[]{String.valueOf(attempt.id)});
    }

    public synchronized void enqueue(String entityType, long entityId, String operation) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id FROM sync_queue WHERE entity_type=? AND entity_id=? AND operation=? LIMIT 1",
                new String[]{entityType, String.valueOf(entityId), operation})) {
            if (cursor.moveToFirst()) {
                return;
            }
        }
        ContentValues values = new ContentValues();
        values.put("entity_type", entityType);
        values.put("entity_id", entityId);
        values.put("operation", operation);
        values.put("attempts", 0);
        values.put("created_at", System.currentTimeMillis());
        getWritableDatabase().insert("sync_queue", null, values);
    }

    public synchronized List<SyncJob> pendingJobs() {
        List<SyncJob> jobs = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM sync_queue ORDER BY created_at LIMIT 100", null)) {
            while (cursor.moveToNext()) {
                SyncJob job = new SyncJob();
                job.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                job.entityType = text(cursor, "entity_type");
                job.entityId = cursor.getLong(cursor.getColumnIndexOrThrow("entity_id"));
                job.operation = text(cursor, "operation");
                job.attempts = cursor.getInt(cursor.getColumnIndexOrThrow("attempts"));
                job.lastError = text(cursor, "last_error");
                job.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"));
                jobs.add(job);
            }
        }
        return jobs;
    }

    public synchronized void deleteJob(long id) {
        getWritableDatabase().delete("sync_queue", "id=?", new String[]{String.valueOf(id)});
    }

    public synchronized void failJob(long id, String error) {
        ContentValues values = new ContentValues();
        values.put("attempts", scalar("SELECT attempts FROM sync_queue WHERE id=" + id) + 1);
        values.put("last_error", error);
        getWritableDatabase().update("sync_queue", values, "id=?", new String[]{String.valueOf(id)});
    }

    public synchronized int attendanceCountFor(String code) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM attendance WHERE employee_code=?", new String[]{code})) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private int scalar(String sql) {
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private Employee oneEmployee(String sql, String[] args) {
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapEmployee(cursor);
        }
    }

    private AttendanceRecord oneAttendance(String sql, String[] args) {
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return mapAttendance(cursor, false);
        }
    }

    private List<LeaveRequest> leaveQuery(String sql, String[] args) {
        List<LeaveRequest> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            boolean joined = cursor.getColumnIndex("full_name") >= 0;
            while (cursor.moveToNext()) {
                list.add(mapLeave(cursor, joined));
            }
        }
        return list;
    }

    private static ContentValues employeeValues(Employee employee) {
        ContentValues values = new ContentValues();
        values.put("employee_code", employee.employeeCode);
        values.put("firebase_uid", employee.firebaseUid);
        values.put("full_name", employee.fullName);
        values.put("email", employee.email);
        values.put("phone", employee.phone);
        values.put("department", employee.department);
        values.put("designation", employee.designation);
        values.put("role", employee.role.name());
        values.put("status", employee.status.name());
        values.put("face_registered", employee.faceRegistered ? 1 : 0);
        values.put("shift_id", employee.shiftId);
        values.put("joining_date", employee.joiningDate);
        values.put("device_hash", employee.deviceHash);
        values.put("password_salt", employee.passwordSalt);
        values.put("password_hash", employee.passwordHash);
        values.put("photo_local", employee.photoLocal);
        values.put("photo_url", employee.photoUrl);
        values.put("remote_id", employee.remoteId);
        values.put("sync_state", employee.syncState.name());
        values.put("created_at", employee.createdAt);
        values.put("updated_at", employee.updatedAt);
        return values;
    }

    private static ContentValues shiftValues(Shift shift) {
        ContentValues values = new ContentValues();
        values.put("name", shift.name);
        values.put("start_minute", shift.startMinute);
        values.put("end_minute", shift.endMinute);
        values.put("grace_minutes", shift.graceMinutes);
        values.put("weekly_off_mask", shift.weeklyOffMask);
        values.put("sync_state", shift.syncState.name());
        return values;
    }

    private static ContentValues attendanceValues(AttendanceRecord record) {
        ContentValues values = new ContentValues();
        values.put("remote_id", record.remoteId);
        values.put("employee_code", record.employeeCode);
        values.put("work_date", record.workDate);
        values.put("punch_in_at", record.punchInAt);
        values.put("punch_out_at", record.punchOutAt);
        values.put("in_lat", record.inLatitude);
        values.put("in_lng", record.inLongitude);
        values.put("out_lat", record.outLatitude);
        values.put("out_lng", record.outLongitude);
        values.put("in_accuracy", record.inAccuracy);
        values.put("out_accuracy", record.outAccuracy);
        values.put("in_verified", record.inVerified ? 1 : 0);
        values.put("out_verified", record.outVerified ? 1 : 0);
        values.put("in_mock", record.inMock ? 1 : 0);
        values.put("out_mock", record.outMock ? 1 : 0);
        values.put("in_face_score", record.inFaceScore);
        values.put("out_face_score", record.outFaceScore);
        values.put("status", record.status.name());
        values.put("late_minutes", record.lateMinutes);
        values.put("early_minutes", record.earlyMinutes);
        values.put("break_minutes", record.breakMinutes);
        values.put("work_minutes", record.workMinutes);
        values.put("overtime_minutes", record.overtimeMinutes);
        values.put("zone_id", record.zoneId);
        values.put("sync_state", record.syncState.name());
        values.put("created_at", record.createdAt);
        values.put("updated_at", record.updatedAt);
        return values;
    }

    private static ContentValues leaveValues(LeaveRequest request) {
        ContentValues values = new ContentValues();
        values.put("remote_id", request.remoteId);
        values.put("employee_code", request.employeeCode);
        values.put("leave_type", request.type.name());
        values.put("start_date", request.startDate);
        values.put("end_date", request.endDate);
        values.put("days", request.days);
        values.put("half_day", request.halfDay ? 1 : 0);
        values.put("reason", request.reason);
        values.put("status", request.status.name());
        values.put("reviewer_code", request.reviewerCode);
        values.put("review_note", request.reviewNote);
        values.put("sync_state", request.syncState.name());
        values.put("created_at", request.createdAt);
        values.put("updated_at", request.updatedAt);
        return values;
    }

    private static Employee mapEmployee(Cursor cursor) {
        Employee employee = new Employee();
        employee.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        employee.employeeCode = text(cursor, "employee_code");
        employee.firebaseUid = text(cursor, "firebase_uid");
        employee.fullName = text(cursor, "full_name");
        employee.email = text(cursor, "email");
        employee.phone = text(cursor, "phone");
        employee.department = text(cursor, "department");
        employee.designation = text(cursor, "designation");
        employee.role = Role.from(text(cursor, "role"));
        employee.status = EmployeeStatus.from(text(cursor, "status"));
        employee.faceRegistered = cursor.getInt(cursor.getColumnIndexOrThrow("face_registered")) == 1;
        employee.shiftId = cursor.getLong(cursor.getColumnIndexOrThrow("shift_id"));
        employee.joiningDate = text(cursor, "joining_date");
        employee.deviceHash = text(cursor, "device_hash");
        employee.passwordSalt = cursor.isNull(cursor.getColumnIndexOrThrow("password_salt")) ? null : cursor.getBlob(cursor.getColumnIndexOrThrow("password_salt"));
        employee.passwordHash = cursor.isNull(cursor.getColumnIndexOrThrow("password_hash")) ? null : cursor.getBlob(cursor.getColumnIndexOrThrow("password_hash"));
        employee.photoLocal = text(cursor, "photo_local");
        employee.photoUrl = text(cursor, "photo_url");
        employee.remoteId = text(cursor, "remote_id");
        employee.syncState = SyncState.from(text(cursor, "sync_state"));
        employee.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"));
        employee.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"));
        return employee;
    }

    private static Shift mapShift(Cursor cursor) {
        Shift shift = new Shift();
        shift.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        shift.name = text(cursor, "name");
        shift.startMinute = cursor.getInt(cursor.getColumnIndexOrThrow("start_minute"));
        shift.endMinute = cursor.getInt(cursor.getColumnIndexOrThrow("end_minute"));
        shift.graceMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("grace_minutes"));
        shift.weeklyOffMask = cursor.getInt(cursor.getColumnIndexOrThrow("weekly_off_mask"));
        shift.syncState = SyncState.from(text(cursor, "sync_state"));
        return shift;
    }

    private static AttendanceRecord mapAttendance(Cursor cursor, boolean joined) {
        AttendanceRecord record = new AttendanceRecord();
        record.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        record.remoteId = text(cursor, "remote_id");
        record.employeeCode = text(cursor, "employee_code");
        record.workDate = text(cursor, "work_date");
        record.punchInAt = cursor.getLong(cursor.getColumnIndexOrThrow("punch_in_at"));
        record.punchOutAt = cursor.getLong(cursor.getColumnIndexOrThrow("punch_out_at"));
        record.inLatitude = cursor.getDouble(cursor.getColumnIndexOrThrow("in_lat"));
        record.inLongitude = cursor.getDouble(cursor.getColumnIndexOrThrow("in_lng"));
        record.outLatitude = cursor.getDouble(cursor.getColumnIndexOrThrow("out_lat"));
        record.outLongitude = cursor.getDouble(cursor.getColumnIndexOrThrow("out_lng"));
        record.inAccuracy = cursor.getFloat(cursor.getColumnIndexOrThrow("in_accuracy"));
        record.outAccuracy = cursor.getFloat(cursor.getColumnIndexOrThrow("out_accuracy"));
        record.inVerified = cursor.getInt(cursor.getColumnIndexOrThrow("in_verified")) == 1;
        record.outVerified = cursor.getInt(cursor.getColumnIndexOrThrow("out_verified")) == 1;
        record.inMock = cursor.getInt(cursor.getColumnIndexOrThrow("in_mock")) == 1;
        record.outMock = cursor.getInt(cursor.getColumnIndexOrThrow("out_mock")) == 1;
        record.inFaceScore = cursor.getFloat(cursor.getColumnIndexOrThrow("in_face_score"));
        record.outFaceScore = cursor.getFloat(cursor.getColumnIndexOrThrow("out_face_score"));
        record.status = AttendanceStatus.from(text(cursor, "status"));
        record.lateMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("late_minutes"));
        record.earlyMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("early_minutes"));
        record.breakMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("break_minutes"));
        record.workMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("work_minutes"));
        record.overtimeMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("overtime_minutes"));
        record.zoneId = text(cursor, "zone_id");
        record.syncState = SyncState.from(text(cursor, "sync_state"));
        record.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"));
        record.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"));
        if (joined && cursor.getColumnIndex("full_name") >= 0) {
            record.employeeName = text(cursor, "full_name");
        }
        return record;
    }

    private static BreakSpan mapBreak(Cursor cursor) {
        BreakSpan span = new BreakSpan();
        span.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        span.attendanceId = cursor.getLong(cursor.getColumnIndexOrThrow("attendance_id"));
        span.startAt = cursor.getLong(cursor.getColumnIndexOrThrow("start_at"));
        span.endAt = cursor.getLong(cursor.getColumnIndexOrThrow("end_at"));
        span.syncState = SyncState.from(text(cursor, "sync_state"));
        return span;
    }

    private static LeaveBalance mapBalance(Cursor cursor) {
        LeaveBalance balance = new LeaveBalance();
        balance.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        balance.employeeCode = text(cursor, "employee_code");
        balance.type = LeaveType.from(text(cursor, "leave_type"));
        balance.year = cursor.getInt(cursor.getColumnIndexOrThrow("year"));
        balance.allocated = cursor.getDouble(cursor.getColumnIndexOrThrow("allocated"));
        balance.used = cursor.getDouble(cursor.getColumnIndexOrThrow("used"));
        balance.syncState = SyncState.from(text(cursor, "sync_state"));
        return balance;
    }

    private static LeaveRequest mapLeave(Cursor cursor, boolean joined) {
        LeaveRequest request = new LeaveRequest();
        request.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        request.remoteId = text(cursor, "remote_id");
        request.employeeCode = text(cursor, "employee_code");
        request.type = LeaveType.from(text(cursor, "leave_type"));
        request.startDate = text(cursor, "start_date");
        request.endDate = text(cursor, "end_date");
        request.days = cursor.getDouble(cursor.getColumnIndexOrThrow("days"));
        request.halfDay = cursor.getInt(cursor.getColumnIndexOrThrow("half_day")) == 1;
        request.reason = text(cursor, "reason");
        request.status = LeaveStatus.from(text(cursor, "status"));
        request.reviewerCode = text(cursor, "reviewer_code");
        request.reviewNote = text(cursor, "review_note");
        request.syncState = SyncState.from(text(cursor, "sync_state"));
        request.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"));
        request.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"));
        if (joined && cursor.getColumnIndex("full_name") >= 0) {
            request.employeeName = text(cursor, "full_name");
        }
        return request;
    }

    private static Holiday mapHoliday(Cursor cursor) {
        Holiday holiday = new Holiday();
        holiday.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        holiday.date = text(cursor, "holiday_date");
        holiday.name = text(cursor, "name");
        holiday.syncState = SyncState.from(text(cursor, "sync_state"));
        return holiday;
    }

    private static Announcement mapAnnouncement(Cursor cursor) {
        Announcement announcement = new Announcement();
        announcement.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        announcement.remoteId = text(cursor, "remote_id");
        announcement.title = text(cursor, "title");
        announcement.body = text(cursor, "body");
        announcement.authorCode = text(cursor, "author_code");
        announcement.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"));
        return announcement;
    }

    private static SuspiciousAttempt mapSuspicious(Cursor cursor) {
        SuspiciousAttempt attempt = new SuspiciousAttempt();
        attempt.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        attempt.remoteId = text(cursor, "remote_id");
        attempt.employeeCode = text(cursor, "employee_code");
        attempt.attemptedAt = cursor.getLong(cursor.getColumnIndexOrThrow("attempted_at"));
        attempt.latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
        attempt.longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
        attempt.reason = text(cursor, "reason");
        attempt.syncState = SyncState.from(text(cursor, "sync_state"));
        return attempt;
    }

    private static String text(Cursor cursor, String column) {
        int index = cursor.getColumnIndexOrThrow(column);
        return cursor.isNull(index) ? "" : cursor.getString(index);
    }
}
