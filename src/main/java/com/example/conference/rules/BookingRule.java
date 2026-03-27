package com.example.conference.rules;

import com.example.conference.dto.BookingContext;
import com.example.conference.model.TimeSlot;

public interface BookingRule {
    void validate(BookingContext context);
}