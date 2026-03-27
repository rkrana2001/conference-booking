package com.example.conference.service;

import java.time.LocalTime;
import java.util.List;
import com.example.conference.dto.Suggestion;

public interface SuggestSlotsService {
    public List<Suggestion> suggestSlots(LocalTime start, LocalTime end, int people);
}
