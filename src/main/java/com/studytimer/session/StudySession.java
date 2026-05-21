package com.studytimer.session;

public class StudySession {
    private int id;
    private int userId;
    private int duration;
    private String timestamp;
    private int interruptions;
    private double efficiency;

    public StudySession(int userId, int duration, int interruptions, double efficiency) {
        this.userId = userId;
        this.duration = duration;
        this.interruptions = interruptions;
        this.efficiency = efficiency;
    }

    public StudySession(int id, int userId, int duration, String timestamp, int interruptions, double efficiency) {
        this.id = id;
        this.userId = userId;
        this.duration = duration;
        this.timestamp = timestamp;
        this.interruptions = interruptions;
        this.efficiency = efficiency;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getDuration() { return duration; }
    public String getTimestamp() { return timestamp; }
    public int getInterruptions() { return interruptions; }
    public double getEfficiency() { return efficiency; }
}