package com.example.conference.rules;

import org.springframework.stereotype.Component;
import com.example.conference.exception.BadRequestException;
import com.example.conference.model.TimeSlot;

@Component
public class TimeOrderRule implements BookingRule {

    @Override
    public void validate(TimeSlot slot, int people) {
        if (!slot.getEnd().isAfter(slot.getStart())) {
            throw new BadRequestException("End time must be after start time");
        }
    }
}
