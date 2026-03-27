package com.example.conference.rules;

import org.springframework.stereotype.Component;
import com.example.conference.dto.BookingContext;
import com.example.conference.exception.BadRequestException;

@Component
public class CapacityRule implements BookingRule {

    @Override
    public void validate(BookingContext bookingContext) {
        if (bookingContext.people() <= 1) {
            throw new BadRequestException("Minimum 2 people required");
        }
    }
}
