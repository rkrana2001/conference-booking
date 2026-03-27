package com.example.conference.service;

import java.time.LocalTime;
import java.util.List;
import com.example.conference.entity.ConferenceRoom;

public interface ConferenceRoomAvailableService {
    List<ConferenceRoom> available(LocalTime start, LocalTime end);
}
