package com.dmitriy.seatflow.event;

import com.dmitriy.seatflow.event.dto.EventCatalogFilter;
import com.dmitriy.seatflow.hall.Hall;
import com.dmitriy.seatflow.venue.Venue;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.Locale;

public final class EventSpecification {

    private EventSpecification() {
        // Utility class: экземпляры создавать не нужно.
    }

    public static Specification<Event> fromFilter(
            EventCatalogFilter filter
    ) {
        return Specification.allOf(
                titleContains(filter.title()),
                cityEquals(filter.city()),
                startsAtFrom(filter.startsFrom()),
                startsAtTo(filter.startsTo())
        );
    }

    private static Specification<Event> titleContains(String title) {
        if (title == null || title.isBlank()) {
            return Specification.unrestricted();
        }

        // Ввод пользователя — буквальная подстрока, а не шаблон LIKE.
        String escapedTitle = title
                .trim()
                .toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + escapedTitle + "%",
                        '!'
                );
    }

    private static Specification<Event> cityEquals(String city) {
        if (city == null || city.isBlank()) {
            return Specification.unrestricted();
        }

        String normalizedCity = city
                .trim()
                .toLowerCase(Locale.ROOT);

        return (root, query, criteriaBuilder) -> {
            // Город находится не в Event, поэтому выполняем:
            // Event -> Hall -> Venue -> city.
            Join<Event, Hall> hall = root.join("hall");
            Join<Hall, Venue> venue = hall.join("venue");

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(venue.get("city")),
                    normalizedCity
            );
        };
    }

    private static Specification<Event> startsAtFrom(Instant startsFrom) {
        if (startsFrom == null) {
            return Specification.unrestricted();
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("startsAt"),
                        startsFrom
                );
    }

    private static Specification<Event> startsAtTo(Instant startsTo) {
        if (startsTo == null) {
            return Specification.unrestricted();
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("startsAt"),
                        startsTo
                );
    }
}