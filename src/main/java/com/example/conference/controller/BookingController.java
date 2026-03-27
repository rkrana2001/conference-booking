package com.example.conference.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.conference.dto.BookingFailureResponse;
import com.example.conference.dto.BookingRequest;
import com.example.conference.dto.Suggestion;
import com.example.conference.entity.ConferenceRoom;
import com.example.conference.exception.BadRequestException;
import com.example.conference.service.BookingService;
import com.example.conference.entity.Booking;
import com.example.conference.service.ConferenceRoomAvailableService;
import com.example.conference.service.SuggestSlotsService;
import java.time.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService service;
    private final SuggestSlotsService suggestSlotsService;
    private final ConferenceRoomAvailableService conferenceRoomAvailableService;
    ;

    public BookingController(BookingService service, SuggestSlotsService suggestSlotsService, ConferenceRoomAvailableService conferenceRoomAvailableService) {
        this.service = service;
        this.suggestSlotsService = suggestSlotsService;
        this.conferenceRoomAvailableService = conferenceRoomAvailableService;
    }

    @PostMapping("/book")
    public ResponseEntity<?> book(@RequestBody BookingRequest request) {
        try {
            Booking booking = service.book(request);
            return ResponseEntity.ok(booking);
        } catch (BadRequestException ex) {
            List<Suggestion> suggestions = suggestSlotsService.suggestSlots(request.getStart(), request.getEnd(),
                    request.getPeople());

            return ResponseEntity.ok(new BookingFailureResponse(ex.getMessage(), suggestions));
        }
    }

    @GetMapping("/available")
    public Page<ConferenceRoom> available(@RequestParam String start, @RequestParam String end,
            @RequestParam int people, Pageable pageable) {

        return conferenceRoomAvailableService.available(LocalTime.parse(start), LocalTime.parse(end), people, pageable);
    }
}