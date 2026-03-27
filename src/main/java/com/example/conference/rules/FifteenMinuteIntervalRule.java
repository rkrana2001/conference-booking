package com.example.conference.rules;

import org.springframework.stereotype.Component;
import com.example.conference.exception.BadRequestException;
import com.example.conference.model.TimeSlot;

@Component
public class FifteenMinuteIntervalRule implements BookingRule {

    @Override
    public void validate(TimeSlot slot, int people) {

        if (slot.getStart().getMinute() % 15 != 0 ||
                slot.getEnd().getMinute() % 15 != 0) {

            throw new BadRequestException("Time must be in 15-minute intervals");
        }
    }
}