
package com.example.conference.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.conference.dto.BookingRequest;
import com.example.conference.dto.Suggestion;
import com.example.conference.entity.ConferenceRoom;
import com.example.conference.exception.BadRequestException;
import com.example.conference.service.BookingService;
import com.example.conference.entity.Booking;
import com.example.conference.service.ConferenceRoomAvailableService;
import java.time.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService service;
    private final ConferenceRoomAvailableService conferenceRoomAvailableService;;

    public BookingController(BookingService service, ConferenceRoomAvailableService conferenceRoomAvailableService) {
        this.service = service;
        this.conferenceRoomAvailableService = conferenceRoomAvailableService;
    }

    @PostMapping("/book")
    public ResponseEntity<?> book(@RequestBody BookingRequest request) {
        try {
            Booking booking = service.book(request);
            return ResponseEntity.ok(booking);
        } catch (BadRequestException ex) {
            List<Suggestion> suggestions = service.suggestSlots(
                    request.getStart(),
                    request.getEnd(),
                    request.getPeople()
            );

            return ResponseEntity.ok(
                    Map.of(
                            "message", ex.getMessage(),
                            "suggestions", suggestions
                    )
            );
        }
    }

    @GetMapping("/available")
    public List<ConferenceRoom> available(
            @RequestParam String start,
            @RequestParam String end) {

        return conferenceRoomAvailableService.available(
                LocalTime.parse(start),
                LocalTime.parse(end)
        );
    }
}