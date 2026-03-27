package com.example.conference.rules;

import com.example.conference.model.TimeSlot;

public interface BookingRule {
    void validate(TimeSlot slot, int people);
}