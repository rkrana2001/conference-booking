package com.example.conference.dto;

import java.time.LocalDate;
import com.example.conference.model.TimeSlot;

public record BookingContext(LocalDate date, TimeSlot slot, int people){}
