package com.studytimer.session;

public class StudySession {
    private int id;
    private int userId;
    private int duration;
    private String timestamp;

    public StudySession(int userId, int duration){
        this.userId = userId;
        this.duration = duration;
    }
    public StudySession(int id, int userId, int duration, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.duration = duration;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public int getUserId() { return userId;}
    public int getDuration() {return duration;}
    public String getTimestamp() { return timestamp; }
}
