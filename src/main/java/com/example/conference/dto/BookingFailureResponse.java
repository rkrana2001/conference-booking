package com.example.conference.dto;

import java.util.List;

public class BookingFailureResponse {
    String message;
    List<Suggestion> suggestions;

    public BookingFailureResponse(String message, List<Suggestion> suggestions) {
        this.message = message;
        this.suggestions = suggestions;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Suggestion> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<Suggestion> suggestions) {
        this.suggestions = suggestions;
    }
}
