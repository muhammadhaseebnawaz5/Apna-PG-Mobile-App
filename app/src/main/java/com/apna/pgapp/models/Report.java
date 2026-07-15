package com.apna.pgapp.models;

public class Report {
    private String reportId;
    private String reportedBy;
    private String reportedUser;
    private String reason;
    private String status; // "pending", "resolved"
    private long timestamp;

    public Report() {}

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
    public String getReportedUser() { return reportedUser; }
    public void setReportedUser(String reportedUser) { this.reportedUser = reportedUser; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
