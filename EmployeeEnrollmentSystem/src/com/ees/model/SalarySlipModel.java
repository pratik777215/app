package com.ees.model;
 
import java.time.LocalDateTime;
 
public class SalarySlipModel {
 
    private int slipId;
    private int userId;
    private String employeeName;
    private String employeePosition;
    private String employeeDepartment;
    private String slipMonth;        // e.g. "2025-04"
    private double baseSalary;
    private double totalDeduction;
    private double netSalary;
    private int workingDays;
    private int daysPresent;
    private int daysAbsent;
    private LocalDateTime generatedAt;
 
    public SalarySlipModel() {}
 
    public double getAttendancePercent() {
        if (workingDays == 0) return 0.0;
        return Math.round((daysPresent * 100.0 / workingDays) * 10.0) / 10.0;
    }
 
    public double getDailySalary() {
        if (workingDays == 0) return 0.0;
        return baseSalary / workingDays;
    }
 
    public int           getSlipId()                    { return slipId; }
    public void          setSlipId(int v)               { this.slipId = v; }
    public int           getUserId()                    { return userId; }
    public void          setUserId(int v)               { this.userId = v; }
    public String        getEmployeeName()              { return employeeName; }
    public void          setEmployeeName(String v)      { this.employeeName = v; }
    public String        getEmployeePosition()          { return employeePosition; }
    public void          setEmployeePosition(String v)  { this.employeePosition = v; }
    public String        getEmployeeDepartment()        { return employeeDepartment; }
    public void          setEmployeeDepartment(String v){ this.employeeDepartment = v; }
    public String        getSlipMonth()                 { return slipMonth; }
    public void          setSlipMonth(String v)         { this.slipMonth = v; }
    public double        getBaseSalary()                { return baseSalary; }
    public void          setBaseSalary(double v)        { this.baseSalary = v; }
    public double        getTotalDeduction()            { return totalDeduction; }
    public void          setTotalDeduction(double v)    { this.totalDeduction = v; }
    public double        getNetSalary()                 { return netSalary; }
    public void          setNetSalary(double v)         { this.netSalary = v; }
    public int           getWorkingDays()               { return workingDays; }
    public void          setWorkingDays(int v)          { this.workingDays = v; }
    public int           getDaysPresent()               { return daysPresent; }
    public void          setDaysPresent(int v)          { this.daysPresent = v; }
    public int           getDaysAbsent()                { return daysAbsent; }
    public void          setDaysAbsent(int v)           { this.daysAbsent = v; }
    public LocalDateTime getGeneratedAt()               { return generatedAt; }
    public void          setGeneratedAt(LocalDateTime v){ this.generatedAt = v; }
}