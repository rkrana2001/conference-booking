package com.example.conference.service.impl;

import com.example.conference.entity.Booking;
import com.example.conference.entity.ConferenceRoom;
import com.example.conference.repository.BookingRepository;
import com.example.conference.repository.ConferenceRoomRepository;
import com.example.conference.service.ConferenceRoomAvailableService;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConferenceRoomAvailableServiceImpl implements ConferenceRoomAvailableService {

    private ConferenceRoomRepository roomRepo;
    private BookingRepository bookingRepo;

    public void ConferenceRoomServiceImpl(ConferenceRoomRepository roomRepo, BookingRepository bookingRepo) {
        this.roomRepo = roomRepo;
        this.bookingRepo = bookingRepo;
    }

    public ConferenceRoomAvailableServiceImpl(ConferenceRoomRepository roomRepo, BookingRepository bookingRepo) {
        this.roomRepo = roomRepo;
        this.bookingRepo = bookingRepo;
    }


    @Override
    public List<ConferenceRoom> available(LocalTime start, LocalTime end) {
        LocalDate today = LocalDate.now(); // or pass as a parameter if needed

        List<ConferenceRoom> allRooms = roomRepo.findAll();

        return allRooms.stream()
                .filter(room -> isRoomAvailable(room.getId(), today, start, end))
                .collect(Collectors.toList());
    }

    private boolean isRoomAvailable(Long roomId, LocalDate date, LocalTime start, LocalTime end) {
        List<Booking> conflictingBookings = bookingRepo.conflicts(roomId, date, start, end);
        return conflictingBookings.isEmpty();
    }

}
