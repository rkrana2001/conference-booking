package com.example.conference.service;

import java.time.LocalTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.conference.entity.ConferenceRoom;

public interface ConferenceRoomAvailableService {
    Page<ConferenceRoom> available(LocalTime start, LocalTime end, int people, Pageable pageable);
}
