package com.example.arquisola_appdevay2627;

public class Workstation {
    private final String id;
    private final String stationCode;
    private final String labRoom;
    private String status;
    private String issueNote;

    public Workstation(String id, String stationCode, String labRoom, String status, String issueNote) {
        this.id = id;
        this.stationCode = stationCode;
        this.labRoom = labRoom;
        this.status = status;
        this.issueNote = issueNote;
    }

    public String getId() { return id; }
    public String getStationCode() { return stationCode; }
    public String getLabRoom() { return labRoom; }
    public String getStatus() { return status; }
    public String getIssueNote() { return issueNote; }
    public void setStatus(String status) { this.status = status; }
    public void setIssueNote(String issueNote) { this.issueNote = issueNote; }
}
