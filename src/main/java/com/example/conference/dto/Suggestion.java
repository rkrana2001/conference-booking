package com.example.conference.dto;

import java.time.LocalTime;

public class Suggestion {

    private String room;
    private LocalTime start;
    private LocalTime end;

    public Suggestion(String room, LocalTime start, LocalTime end) {
        this.room = room;
        this.start = start;
        this.end = end;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public LocalTime getStart() {
        return start;
    }

    public void setStart(LocalTime start) {
        this.start = start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public void setEnd(LocalTime end) {
        this.end = end;
    }
}
