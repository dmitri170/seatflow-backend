package com.dmitriy.seatflow.event.dto;

import java.time.Instant;
import java.util.UUID;

public record EventCatalogItemResponse(
        UUID id,
        String title,
        String description,
        Instant startsAt,
        Instant endsAt,
        UUID venueId,
        String venueName,
        String city,
        UUID hallId,
        String hallName
) {
}
