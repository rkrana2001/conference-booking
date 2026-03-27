package com.example.conference.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.conference.dto.BookingContext;
import com.example.conference.dto.Suggestion;
import com.example.conference.entity.ConferenceRoom;
import com.example.conference.model.TimeSlot;
import com.example.conference.repository.BookingRepository;
import com.example.conference.repository.ConferenceRoomRepository;
import com.example.conference.rules.BookingValidator;
import com.example.conference.service.SuggestSlotsService;
import com.example.conference.utility.TimeSlotUtil;

@Service
public class SuggestSlotsServiceImpl implements SuggestSlotsService {

    private static final Logger log = LoggerFactory.getLogger(SuggestSlotsServiceImpl.class);

    private final ConferenceRoomRepository roomRepo;
    private final BookingRepository bookingRepo;
    private final BookingValidator validator;
    private final TimeSlotUtil timeSlotUtil;
    private final Clock clock;

    public SuggestSlotsServiceImpl(ConferenceRoomRepository roomRepo,
            BookingRepository bookingRepo,
            BookingValidator validator,
            TimeSlotUtil timeSlotUtil,
            Clock clock) {
        this.roomRepo = roomRepo;
        this.bookingRepo = bookingRepo;
        this.validator = validator;
        this.timeSlotUtil = timeSlotUtil;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Suggestion> suggestSlots(LocalTime start, LocalTime end, int people) {

        log.info("Suggest slots request: start={}, end={}, people={}", start, end, people);

        TimeSlot requested = timeSlotUtil.normalize(start, end);
        LocalDate today = LocalDate.now(clock);
        BookingContext context = new BookingContext(today, requested, people);

        log.debug("Validating context for suggestions: {}", context);
        validator.validate(context);

        List<Suggestion> suggestions = new ArrayList<>();
        List<ConferenceRoom> rooms = roomRepo.findByCapacityGreaterThanEqualOrderByCapacityAsc(people);
        log.debug("Rooms available for capacity >= {}: {}", people, rooms.size());

        long duration = Duration.between(requested.getStart(), requested.getEnd()).toMinutes();

        for (ConferenceRoom room : rooms) {

            if (room.getCapacity() < people) {
                log.debug("Skipping room '{}' due to insufficient capacity", room.getName());
                continue;
            }

            LocalTime tempStart = requested.getStart();
            LocalTime endOfDay = LocalTime.of(23, 59);

            while (!tempStart.plusMinutes(duration).isAfter(endOfDay)) {

                LocalTime tempEnd = tempStart.plusMinutes(duration);
                TimeSlot candidate = new TimeSlot(tempStart, tempEnd);
                BookingContext candidateContext = new BookingContext(today, candidate, people);

                if (!isValidSlot(candidateContext)) {
                    log.debug("Invalid candidate slot for room '{}': {}-{}", room.getName(), tempStart, tempEnd);
                    tempStart = tempStart.plusMinutes(15);
                    continue;
                }

                boolean available = bookingRepo.conflicts(room.getId(), today, tempStart, tempEnd).isEmpty();
                log.debug("Room '{}' availability for {}-{}: {}", room.getName(), tempStart, tempEnd, available);

                if (available) {
                    suggestions.add(new Suggestion(room.getName(), tempStart, tempEnd));
                    log.info("Suggested slot added for room '{}': {}-{}", room.getName(), tempStart, tempEnd);
                    break;
                }

                tempStart = tempStart.plusMinutes(15);
            }
        }

        log.info("Total suggestions generated: {}", suggestions.size());
        return suggestions;
    }

    private boolean isValidSlot(BookingContext bookingContext) {
        try {
            validator.validate(bookingContext);
            return true;
        } catch (Exception ex) {
            log.debug("Slot validation failed: {}", bookingContext, ex);
            return false;
        }
    }
}