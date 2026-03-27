package com.example.conference.service.impl;

import com.example.conference.entity.ConferenceRoom;
import com.example.conference.model.TimeSlot;
import com.example.conference.repository.BookingRepository;
import com.example.conference.repository.ConferenceRoomRepository;
import com.example.conference.rules.BookingValidator;
import com.example.conference.dto.BookingContext;
import com.example.conference.service.ConferenceRoomAvailableService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;


@Service
public class ConferenceRoomAvailableServiceImpl implements ConferenceRoomAvailableService {

    private final ConferenceRoomRepository roomRepo;
    private final BookingRepository bookingRepo;
    private final Clock clock;
    private final BookingValidator validator;

    public ConferenceRoomAvailableServiceImpl(ConferenceRoomRepository roomRepo,
            BookingRepository bookingRepo,
            Clock clock,
            BookingValidator validator) {
        this.roomRepo = roomRepo;
        this.bookingRepo = bookingRepo;
        this.clock = clock;
        this.validator = validator;
    }

    @Override
    public Page<ConferenceRoom> available(LocalTime start, LocalTime end, int people, Pageable pageable) {

        TimeSlot slot = new TimeSlot(start, end);
        LocalDate today = LocalDate.now(clock);

        BookingContext context = new BookingContext(today, slot, people);

        validator.validate(context);

        return roomRepo.findAvailableRooms(
                people, today, start, end, pageable);
    }
}