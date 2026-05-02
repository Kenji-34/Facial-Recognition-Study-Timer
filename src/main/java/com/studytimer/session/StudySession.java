package com.studytimer.session;

public class StudySession {
    private int id;
    private int userId;
    private int duration;
    private int interruptions;
    private double efficiency;
    private String timestamp;

    public StudySession(int userId, int duration, int interruptions, double efficiency){
        this.userId = userId;
        this.duration = duration;
        this.interruptions = interruptions;
        this.efficiency = efficiency;
    }
    public StudySession(int id, int userId, int duration, int interruptions, double efficiency, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.duration = duration;
        this.interruptions =interruptions;
        this.efficiency = efficiency;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public int getUserId() { return userId;}
    public int getDuration() {return duration;}
    public int getInterruptions() {return interruptions;}
    public double getEfficiency() {return efficiency;}
    public String getTimestamp() { return timestamp; }
}
