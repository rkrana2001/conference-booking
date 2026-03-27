package com.example.conference.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import com.example.conference.dto.BookingContext;
import com.example.conference.dto.BookingRequest;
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

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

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

        log.info("Booking request received: start={}, end={}, people={}",
                request.getStart(), request.getEnd(), request.getPeople());

        TimeSlot rawSlot = new TimeSlot(request.getStart(), request.getEnd());
        LocalDate today = LocalDate.now(clock);

        BookingContext context = new BookingContext(today, rawSlot, request.getPeople());

        log.debug("Validating booking context: {}", context);
        validator.validate(context);

        TimeSlot slot = timeSlotUtil.normalize(request.getStart(), request.getEnd());
        log.debug("Normalized time slot: start={}, end={}", slot.getStart(), slot.getEnd());

        List<ConferenceRoom> rooms = roomRepo.findAllByOrderByCapacityAsc();
        log.debug("Found {} rooms to check for availability", rooms.size());

        for (ConferenceRoom room : rooms) {

            if (room.getCapacity() < request.getPeople()) {
                log.debug("Skipping room '{}' due to insufficient capacity: {}", room.getName(), room.getCapacity());
                continue;
            }

            boolean conflict = !bookingRepo.conflicts(room.getId(), today, slot.getStart(), slot.getEnd()).isEmpty();
            log.debug("Checking room '{}' for conflicts: {}", room.getName(), conflict);

            if (!conflict) {
                Booking b = new Booking();
                b.setRoom(room);
                b.setBookingDate(today);
                b.setStartTime(slot.getStart());
                b.setEndTime(slot.getEnd());
                b.setNumberOfPeople(request.getPeople());

                try {
                    Booking saved = bookingRepo.save(b);
                    log.info("Booking successful: room='{}', date={}, start={}, end={}",
                            room.getName(), today, slot.getStart(), slot.getEnd());
                    return saved;
                } catch (DataIntegrityViolationException ex) {
                    log.warn("Concurrent booking conflict detected for room '{}' at {}-{}",
                            room.getName(), slot.getStart(), slot.getEnd(), ex);
                    throw new BadRequestException("Slot just got booked, please try again");
                }
            }
        }

        log.error("No available rooms for {} people on {} between {}-{}",
                request.getPeople(), today, slot.getStart(), slot.getEnd());
        throw new BadRequestException("No room available");
    }
}