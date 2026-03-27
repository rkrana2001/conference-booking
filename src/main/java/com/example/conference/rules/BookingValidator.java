package com.example.conference.rules;

import java.util.List;
import org.springframework.stereotype.Component;
import com.example.conference.dto.BookingContext;
import com.example.conference.model.TimeSlot;

@Component
public class BookingValidator {

    private final List<BookingRule> rules;

    public BookingValidator(List<BookingRule> rules) {
        this.rules = rules;
    }

    public void validate(BookingContext bookingContext) {
        for (BookingRule rule : rules) {
            rule.validate(bookingContext);
        }
    }
}
