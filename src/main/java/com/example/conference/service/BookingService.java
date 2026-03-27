package com.example.conference.service;

import org.springframework.stereotype.Service;
import com.example.conference.dto.BookingRequest;
import com.example.conference.dto.Suggestion;
import com.example.conference.exception.BadRequestException;
import com.example.conference.model.TimeSlot;
import com.example.conference.repository.BookingRepository;
import com.example.conference.entity.Booking;
import com.example.conference.entity.ConferenceRoom;
import com.example.conference.repository.ConferenceRoomRepository;
import com.example.conference.rules.BookingValidator;
import com.example.conference.utility.TimeSlotUtil;
import java.time.*;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;


@Service
public class BookingService {

    private final ConferenceRoomRepository roomRepo;
    private final BookingRepository bookingRepo;
    private final BookingValidator validator;
    private final TimeSlotUtil timeSlotUtil;
    private final Clock clock;

    public BookingService(ConferenceRoomRepository roomRepo,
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

    @Transactional
    public Booking book(BookingRequest request) {

        TimeSlot rawSlot = new TimeSlot(request.getStart(), request.getEnd());

        validator.validate(rawSlot, request.getPeople());

        TimeSlot slot = timeSlotUtil.normalize(
                request.getStart(), request.getEnd());

        LocalDate today = LocalDate.now(clock);

        List<ConferenceRoom> rooms = roomRepo.findAllByOrderByCapacityAsc();

        for (ConferenceRoom room : rooms) {

            if (room.getCapacity() < request.getPeople()) continue;

            boolean conflict = !bookingRepo.conflicts(
                    room.getId(), today,
                    slot.getStart(), slot.getEnd()).isEmpty();

            if (!conflict) {
                Booking b = new Booking();
                b.setRoom(room);
                b.setBookingDate(today);
                b.setStartTime(slot.getStart());
                b.setEndTime(slot.getEnd());
                b.setNumberOfPeople(request.getPeople());

                return bookingRepo.save(b);
            }
        }

        throw new BadRequestException("No room available");
    }

    @Transactional(readOnly = true)
    public List<Suggestion> suggestSlots(LocalTime start, LocalTime end, int people) {

        TimeSlot requested = timeSlotUtil.normalize(start, end);

        validator.validate(requested, people);

        LocalDate today = LocalDate.now(clock);

        List<Suggestion> suggestions = new ArrayList<>();

        List<ConferenceRoom> rooms = roomRepo.findAllByOrderByCapacityAsc();

        long duration = Duration.between(requested.getStart(), requested.getEnd()).toMinutes();

        for (ConferenceRoom room : rooms) {

            if (room.getCapacity() < people) continue;

            LocalTime tempStart = requested.getStart();
            LocalTime endOfDay = LocalTime.of(23, 59);

            while (!tempStart.plusMinutes(duration).isAfter(endOfDay)) {

                LocalTime tempEnd = tempStart.plusMinutes(duration);
                TimeSlot candidate = new TimeSlot(tempStart, tempEnd);

                if (!isValidSlot(candidate, people)) {
                    tempStart = tempStart.plusMinutes(15);
                    continue;
                }

                boolean available = bookingRepo.conflicts(
                        room.getId(), today,
                        tempStart, tempEnd).isEmpty();

                if (available) {
                    suggestions.add(new Suggestion(
                            room.getName(),
                            tempStart,
                            tempEnd
                    ));
                    break; // stop after finding first slot for this room
                }

                tempStart = tempStart.plusMinutes(15);
            }
        }

        return suggestions;
    }

    private boolean isValidSlot(TimeSlot slot, int people) {
        try {
            validator.validate(slot, people);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}

