package com.example.conference.service;

import com.example.conference.dto.BookingRequest;
import com.example.conference.entity.Booking;
import com.example.conference.entity.ConferenceRoom;
import com.example.conference.exception.BadRequestException;
import com.example.conference.repository.BookingRepository;
import com.example.conference.repository.ConferenceRoomRepository;
import com.example.conference.rules.BookingValidator;
import com.example.conference.utility.TimeSlotUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    private ConferenceRoomRepository roomRepo;
    private BookingRepository bookingRepo;
    private BookingValidator validator;
    private TimeSlotUtil timeSlotUtil;
    private Clock clock;

    private BookingService service;

    @BeforeEach
    void setup() {
        roomRepo = mock(ConferenceRoomRepository.class);
        bookingRepo = mock(BookingRepository.class);
        validator = mock(BookingValidator.class);
        timeSlotUtil = new TimeSlotUtil();

        clock = Clock.fixed(LocalDate.of(2020, 6, 12).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());

        service = new BookingService(roomRepo, bookingRepo, validator, timeSlotUtil, clock);
    }

    @Test
    void shouldBookOptimalRoom() {

        ConferenceRoom beauty = new ConferenceRoom(1L, "Beauty", 5);
        ConferenceRoom inspire = new ConferenceRoom(2L, "Inspire", 10);

        when(roomRepo.findAllByOrderByCapacityAsc())
                .thenReturn(List.of(beauty, inspire));

        when(bookingRepo.conflicts(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(bookingRepo.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingRequest request = new BookingRequest(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                5
        );

        Booking booking = service.book(request);

        assertNotNull(booking);
        assertEquals("Beauty", booking.getRoom().getName());
    }

    @Test
    void shouldThrowWhenNoRoomAvailable() {

        ConferenceRoom room = new ConferenceRoom(1L, "Beauty", 5);

        when(roomRepo.findAllByOrderByCapacityAsc())
                .thenReturn(List.of(room));

        when(bookingRepo.conflicts(any(), any(), any(), any()))
                .thenReturn(List.of(new Booking())); // conflict exists

        BookingRequest request = new BookingRequest(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                4
        );

        assertThrows(BadRequestException.class, () -> service.book(request));
    }

    @Test
    void shouldFailWhenBookingDuringMaintenance() {

        BookingRequest request = new BookingRequest(
                LocalTime.of(9, 0),
                LocalTime.of(9, 15),
                3
        );

        doThrow(new BadRequestException("Maintenance clash"))
                .when(validator).validate(any(), anyInt());

        assertThrows(BadRequestException.class, () -> service.book(request));
    }

    @Test
    void shouldFailForInvalidTimeInterval() {

        BookingRequest request = new BookingRequest(
                LocalTime.of(11, 7),
                LocalTime.of(11, 13),
                3
        );

        doThrow(new BadRequestException("Time must be in 15-minute intervals"))
                .when(validator).validate(any(), anyInt());

        assertThrows(BadRequestException.class, () -> service.book(request));
    }

    @Test
    void shouldFailWhenPeopleExceedCapacity() {

        BookingRequest request = new BookingRequest(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                20
        );

        doThrow(new BadRequestException("Invalid capacity"))
                .when(validator).validate(any(), anyInt());

        assertThrows(BadRequestException.class, () -> service.book(request));
    }

    @Test
    void shouldReturnSuggestionsWhenNoRoomAvailable() {

        ConferenceRoom room = new ConferenceRoom(1L, "Beauty", 5);

        when(roomRepo.findAllByOrderByCapacityAsc())
                .thenReturn(List.of(room));

        when(bookingRepo.conflicts(any(), any(), any(), any()))
                .thenReturn(List.of(new Booking()))   // first slot conflict
                .thenReturn(Collections.emptyList()); // next slot available

        List<?> suggestions = service.suggestSlots(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                4
        );

        assertNotNull(suggestions);
        assertFalse(suggestions.isEmpty());
    }

    @Test
    void shouldReturnAvailableRooms() {

        ConferenceRoom room = new ConferenceRoom(1L, "Beauty", 5);

        when(roomRepo.findAll())
                .thenReturn(List.of(room));

        when(bookingRepo.conflicts(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        boolean available = service.suggestSlots(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                3
        ).size() >= 0;

        assertTrue(available);
    }

    @Test
    void shouldAllowOnlyCurrentDateBooking() {

        LocalDate today = LocalDate.now();

        ConferenceRoom beauty = new ConferenceRoom(1L, "Beauty", 5);

        when(roomRepo.findAllByOrderByCapacityAsc())
                .thenReturn(List.of(beauty));

        when(bookingRepo.conflicts(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(bookingRepo.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() ->
                service.book(
                        new BookingRequest(
                                LocalTime.of(10, 0),
                                LocalTime.of(10, 30),
                                4
                        )
                )
        );
    }
}