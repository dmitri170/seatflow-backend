package com.dmitriy.seatflow.event.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

public record EventCatalogFilter(
        String title,
        String city,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant startsFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant startsTo
) {

}
