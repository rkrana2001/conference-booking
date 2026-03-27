package com.example.conference.rules;

import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Component;
import com.example.conference.exception.BadRequestException;
import com.example.conference.model.TimeSlot;

@Component
public class MaintenanceRule implements BookingRule {

    private static final List<TimeSlot> MAINTENANCE = List.of(
            new TimeSlot(LocalTime.of(9,0), LocalTime.of(9,15)),
            new TimeSlot(LocalTime.of(13,0), LocalTime.of(13,15)),
            new TimeSlot(LocalTime.of(17,0), LocalTime.of(17,15))
    );

    @Override
    public void validate(TimeSlot slot, int people) {
        for (TimeSlot m : MAINTENANCE) {
            if (slot.getStart().isBefore(m.getEnd()) &&
                    slot.getEnd().isAfter(m.getStart())) {
                throw new BadRequestException("Maintenance clash");
            }
        }
    }
}
