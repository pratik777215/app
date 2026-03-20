package com.ees.model;
 
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
 
public class LeaveRequestModel {
 
    private int leaveId;
    private int userId;
    private String employeeName;
    private String employeePosition;
    private String employeeDepartment;
    private String leaveType;          // Annual, Sick, Casual, Maternity, Emergency
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;             // Pending, Approved, Rejected
    private int reviewedBy;
    private String leaveLetterContent;
    private LocalDateTime createdAt;
 
    public LeaveRequestModel() {}
 
    public LeaveRequestModel(int userId, String leaveType,
                              LocalDate startDate, LocalDate endDate, String reason) {
        this.userId    = userId;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate   = endDate;
        this.reason    = reason;
        this.status    = "Pending";
    }
 
    public long getTotalDays() {
        if (startDate != null && endDate != null)
            return ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return 0;
    }
 
    public int       getLeaveId()                          { return leaveId; }
    public void      setLeaveId(int v)                     { this.leaveId = v; }
    public int       getUserId()                           { return userId; }
    public void      setUserId(int v)                      { this.userId = v; }
    public String    getEmployeeName()                     { return employeeName; }
    public void      setEmployeeName(String v)             { this.employeeName = v; }
    public String    getEmployeePosition()                 { return employeePosition; }
    public void      setEmployeePosition(String v)         { this.employeePosition = v; }
    public String    getEmployeeDepartment()               { return employeeDepartment; }
    public void      setEmployeeDepartment(String v)       { this.employeeDepartment = v; }
    public String    getLeaveType()                        { return leaveType; }
    public void      setLeaveType(String v)                { this.leaveType = v; }
    public LocalDate getStartDate()                        { return startDate; }
    public void      setStartDate(LocalDate v)             { this.startDate = v; }
    public LocalDate getEndDate()                          { return endDate; }
    public void      setEndDate(LocalDate v)               { this.endDate = v; }
    public String    getReason()                           { return reason; }
    public void      setReason(String v)                   { this.reason = v; }
    public String    getStatus()                           { return status; }
    public void      setStatus(String v)                   { this.status = v; }
    public int       getReviewedBy()                       { return reviewedBy; }
    public void      setReviewedBy(int v)                  { this.reviewedBy = v; }
    public String    getLeaveLetterContent()               { return leaveLetterContent; }
    public void      setLeaveLetterContent(String v)       { this.leaveLetterContent = v; }
    public LocalDateTime getCreatedAt()                    { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)     { this.createdAt = v; }
}