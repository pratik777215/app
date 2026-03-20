package com.ees.model;
 
import java.time.LocalDateTime;
 
public class NotificationModel {
 
    private int notifId;
    private int userId;
    private String title;
    private String message;
    private boolean isRead;
    private LocalDateTime createdAt;
 
    public NotificationModel() {}
 
    public NotificationModel(int userId, String title, String message) {
        this.userId  = userId;
        this.title   = title;
        this.message = message;
        this.isRead  = false;
    }
 
    public int           getNotifId()              { return notifId; }
    public void          setNotifId(int v)         { this.notifId = v; }
    public int           getUserId()               { return userId; }
    public void          setUserId(int v)          { this.userId = v; }
    public String        getTitle()                { return title; }
    public void          setTitle(String v)        { this.title = v; }
    public String        getMessage()              { return message; }
    public void          setMessage(String v)      { this.message = v; }
    public boolean       isRead()                  { return isRead; }
    public void          setRead(boolean v)        { this.isRead = v; }
    public LocalDateTime getCreatedAt()            { return createdAt; }
    public void          setCreatedAt(LocalDateTime v) { this.createdAt = v; }
}