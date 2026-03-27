package com.example.conference.rules;

import org.springframework.stereotype.Component;
import com.example.conference.exception.BadRequestException;
import com.example.conference.model.TimeSlot;

@Component
public class CapacityRule implements BookingRule {

    @Override
    public void validate(TimeSlot slot, int people) {
        if (people <= 1) {
            throw new BadRequestException("Minimum 2 people required");
        }
    }
}
