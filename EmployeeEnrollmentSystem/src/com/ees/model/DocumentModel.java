package com.ees.model;
 
import java.time.LocalDate;
 
public class DocumentModel {
 
    private int docId;
    private int userId;
    private String docType;
    private String fileName;
    private String filePath;
    private LocalDate uploadDate;
    private boolean verified;
 
    public DocumentModel() {}
 
    public DocumentModel(int userId, String docType, String fileName,
                         String filePath, LocalDate uploadDate) {
        this.userId     = userId;
        this.docType    = docType;
        this.fileName   = fileName;
        this.filePath   = filePath;
        this.uploadDate = uploadDate;
        this.verified   = false;
    }
 
    public int       getDocId()                   { return docId; }
    public void      setDocId(int v)              { this.docId = v; }
    public int       getUserId()                  { return userId; }
    public void      setUserId(int v)             { this.userId = v; }
    public String    getDocType()                 { return docType; }
    public void      setDocType(String v)         { this.docType = v; }
    public String    getFileName()                { return fileName; }
    public void      setFileName(String v)        { this.fileName = v; }
    public String    getFilePath()                { return filePath; }
    public void      setFilePath(String v)        { this.filePath = v; }
    public LocalDate getUploadDate()              { return uploadDate; }
    public void      setUploadDate(LocalDate v)   { this.uploadDate = v; }
    public boolean   isVerified()                 { return verified; }
    public void      setVerified(boolean v)       { this.verified = v; }
 
    @Override
    public String toString() {
        return docId + " | " + docType + " | " + fileName + " | " + uploadDate
               + " | " + (verified ? "Verified" : "Pending");
    }
}