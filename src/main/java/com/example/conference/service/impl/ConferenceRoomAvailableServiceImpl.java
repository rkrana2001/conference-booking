package com.example.conference.service.impl;

import com.example.conference.entity.ConferenceRoom;
import com.example.conference.model.TimeSlot;
import com.example.conference.repository.BookingRepository;
import com.example.conference.repository.ConferenceRoomRepository;
import com.example.conference.rules.BookingValidator;
import com.example.conference.dto.BookingContext;
import com.example.conference.service.ConferenceRoomAvailableService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class ConferenceRoomAvailableServiceImpl implements ConferenceRoomAvailableService {

    private static final Logger log = LoggerFactory.getLogger(ConferenceRoomAvailableServiceImpl.class);

    private final ConferenceRoomRepository roomRepo;
    private final Clock clock;
    private final BookingValidator validator;

    public ConferenceRoomAvailableServiceImpl(ConferenceRoomRepository roomRepo,
            BookingRepository bookingRepo,
            Clock clock,
            BookingValidator validator) {
        this.roomRepo = roomRepo;
        this.clock = clock;
        this.validator = validator;
    }

    @Override
    public Page<ConferenceRoom> available(LocalTime start, LocalTime end, int people, Pageable pageable) {
        log.info("Checking available conference rooms for {} people from {} to {}", people, start, end);

        TimeSlot slot = new TimeSlot(start, end);
        log.debug("Created TimeSlot: {}", slot);

        LocalDate today = LocalDate.now(clock);
        log.debug("Current date according to clock: {}", today);

        BookingContext context = new BookingContext(today, slot, people);
        log.debug("BookingContext created: {}", context);

        try {
            validator.validate(context);
            log.info("BookingContext validated successfully");
        } catch (Exception e) {
            log.error("Booking validation failed for context {}: {}", context, e.getMessage());
            throw e;
        }

        Page<ConferenceRoom> availableRooms = roomRepo.findAvailableRooms(people, today, start, end, pageable);
        log.info("Found {} available conference rooms", availableRooms.getTotalElements());

        return availableRooms;
    }
}