package com.example.conference.rules;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import com.example.conference.dto.BookingContext;
import com.example.conference.exception.BadRequestException;

@Component
public class CurrentDateRule implements BookingRule {

    private final Clock clock;

    public CurrentDateRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void validate(BookingContext context) {
        LocalDate today = LocalDate.now(clock);

        if (!context.date().equals(today)) {
            throw new BadRequestException("Booking allowed only for current date");
        }
    }
}
