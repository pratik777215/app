package com.ees.util;
 
import com.ees.model.UserModel;
 
public class SessionManager {
 
    private static SessionManager instance;
    private UserModel currentUser;
 
    private SessionManager() {}
 
    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }
 
    public UserModel getCurrentUser()          { return currentUser; }
    public void setCurrentUser(UserModel u)    { this.currentUser = u; }
    public boolean isLoggedIn()                { return currentUser != null; }
 
    public String getRole() {
        return currentUser != null ? currentUser.getRole() : "";
    }
 
    public boolean isAdmin() {
        return "Admin".equals(getRole());
    }
 
    public boolean isHR() {
        return "HR".equals(getRole());
    }
 
    public boolean canManage() {
        return isAdmin() || isHR();
    }
 
    public void logout() {
        currentUser = null;
    }
}