package com.example.conference.utility;

import java.time.LocalTime;
import org.springframework.stereotype.Component;
import com.example.conference.model.TimeSlot;

@Component
public class TimeSlotUtil {

    public TimeSlot normalize(LocalTime start, LocalTime end) {
        return new TimeSlot(roundStart(start), roundEnd(end));
    }

    private LocalTime roundStart(LocalTime time) {
        int minute = (time.getMinute() / 15) * 15;
        return time.withMinute(minute).withSecond(0).withNano(0);
    }

    private LocalTime roundEnd(LocalTime time) {
        int minute = ((time.getMinute() + 14) / 15) * 15;

        if (minute == 60) {
            return time.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        }

        return time.withMinute(minute).withSecond(0).withNano(0);
    }
}
