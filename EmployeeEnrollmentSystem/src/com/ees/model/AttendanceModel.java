package com.ees.model;
 
import java.time.LocalDate;
import java.time.LocalDateTime;
 
public class AttendanceModel {
 
    private int attendanceId;
    private int userId;
    private String employeeName;
    private LocalDate attendanceDate;
    private String status;   // Present, Absent, Late, Half-Day
    private int markedBy;
    private LocalDateTime createdAt;
 
    public AttendanceModel() {}
 
    public AttendanceModel(int userId, LocalDate date, String status, int markedBy) {
        this.userId         = userId;
        this.attendanceDate = date;
        this.status         = status;
        this.markedBy       = markedBy;
    }
 
    public int           getAttendanceId()             { return attendanceId; }
    public void          setAttendanceId(int v)        { this.attendanceId = v; }
    public int           getUserId()                   { return userId; }
    public void          setUserId(int v)              { this.userId = v; }
    public String        getEmployeeName()             { return employeeName; }
    public void          setEmployeeName(String v)     { this.employeeName = v; }
    public LocalDate     getAttendanceDate()           { return attendanceDate; }
    public void          setAttendanceDate(LocalDate v){ this.attendanceDate = v; }
    public String        getStatus()                   { return status; }
    public void          setStatus(String v)           { this.status = v; }
    public int           getMarkedBy()                 { return markedBy; }
    public void          setMarkedBy(int v)            { this.markedBy = v; }
    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void          setCreatedAt(LocalDateTime v) { this.createdAt = v; }
}