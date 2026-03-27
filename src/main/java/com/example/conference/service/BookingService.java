package com.example.conference.service;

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

        LocalDate today = LocalDate.now(clock);
        BookingContext context = new BookingContext(today, rawSlot, request.getPeople());
        validator.validate(context);

        TimeSlot slot = timeSlotUtil.normalize(
                request.getStart(), request.getEnd());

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

                try {
                    return bookingRepo.save(b);
                } catch (DataIntegrityViolationException ex) {
                    throw new BadRequestException("Slot just got booked, please try again");
                }
            }
        }

        throw new BadRequestException("No room available");
    }


}

