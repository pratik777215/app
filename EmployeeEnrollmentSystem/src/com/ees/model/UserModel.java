package com.ees.model;
 
import java.time.LocalDateTime;
 
// Roles: Admin (no salary), HR, Employee
public class UserModel {
 
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String password;
    private String role;         // Admin, HR, Employee
    private String department;
    private String position;
    private String status;       // Pending, Verified, Rejected, Inactive
    private double salary;       // Always 0 for Admin
    private String profileImage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
 
    public UserModel() {}
 
    public UserModel(String firstName, String lastName, String email, String phone,
                     String address, String password, String role,
                     String department, String position, double salary) {
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.phone      = phone;
        this.address    = address;
        this.password   = password;
        this.role       = role;
        this.department = department;
        this.position   = position;
        this.salary     = "Admin".equals(role) ? 0.0 : salary;
        this.status     = "Pending";
    }
 
    public int    getUserId()                        { return userId; }
    public void   setUserId(int v)                   { this.userId = v; }
 
    public String getFirstName()                     { return firstName; }
    public void   setFirstName(String v)             { this.firstName = v; }
 
    public String getLastName()                      { return lastName; }
    public void   setLastName(String v)              { this.lastName = v; }
 
    public String getFullName()                      { return firstName + " " + lastName; }
 
    public String getEmail()                         { return email; }
    public void   setEmail(String v)                 { this.email = v; }
 
    public String getPhone()                         { return phone; }
    public void   setPhone(String v)                 { this.phone = v; }
 
    public String getAddress()                       { return address; }
    public void   setAddress(String v)               { this.address = v; }
 
    public String getPassword()                      { return password; }
    public void   setPassword(String v)              { this.password = v; }
 
    public String getRole()                          { return role; }
    public void   setRole(String v)                  { this.role = v; }
 
    public String getDepartment()                    { return department; }
    public void   setDepartment(String v)            { this.department = v; }
 
    public String getPosition()                      { return position; }
    public void   setPosition(String v)              { this.position = v; }
 
    public String getStatus()                        { return status; }
    public void   setStatus(String v)                { this.status = v; }
 
    public double getSalary()  {
    	return "Admin".equals(role) ? 0.0 : salary; 
    	}
    
    public void   setSalary(double v) {
    	this.salary = "Admin".equals(role) ? 0.0 : v;
    	}
 
    public String getSalaryDisplay() {
        if ("Admin".equals(role)) return "N/A";
        return String.format("Rs. %,.2f", salary);
    }
 
    public String getProfileImage()                  { return profileImage; }
    public void   setProfileImage(String v)          { this.profileImage = v; }
 
    public LocalDateTime getCreatedAt()              { return createdAt; }
    public void          setCreatedAt(LocalDateTime v) { this.createdAt = v; }
 
    public LocalDateTime getUpdatedAt()              { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }
}