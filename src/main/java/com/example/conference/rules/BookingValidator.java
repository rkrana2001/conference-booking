package com.example.conference.rules;

import java.util.List;
import org.springframework.stereotype.Component;
import com.example.conference.model.TimeSlot;

@Component
public class BookingValidator {

    private final List<BookingRule> rules;

    public BookingValidator(List<BookingRule> rules) {
        this.rules = rules;
    }

    public void validate(TimeSlot slot, int people) {
        for (BookingRule rule : rules) {
            rule.validate(slot, people);
        }
    }
}
