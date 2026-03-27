package com.example.conference.dto;


import java.time.LocalTime;

public class BookingRequest {
    private LocalTime start;
    private LocalTime end;
    private int people;

    public BookingRequest(LocalTime start, LocalTime end, int people) {
        this.start = start;
        this.end = end;
        this.people = people;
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

    public int getPeople() {
        return people;
    }

    public void setPeople(int people) {
        this.people = people;
    }
}