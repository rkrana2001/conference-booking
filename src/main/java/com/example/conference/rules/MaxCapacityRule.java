package com.example.conference.rules;

import org.springframework.stereotype.Component;
import com.example.conference.config.ConferenceProperties;
import com.example.conference.dto.BookingContext;
import com.example.conference.exception.BadRequestException;
import com.example.conference.model.TimeSlot;
import com.example.conference.repository.ConferenceRoomRepository;

@Component
public class MaxCapacityRule implements BookingRule {

    private final int maxCapacity;

    public MaxCapacityRule(ConferenceProperties props) {
        this.maxCapacity = props.getMaxCapacity();
    }

    @Override
    public void validate(BookingContext bookingContext) {
        if (bookingContext.people() > maxCapacity) {
            throw new BadRequestException(
                    "Max allowed capacity is " + maxCapacity
            );
        }
    }
}
