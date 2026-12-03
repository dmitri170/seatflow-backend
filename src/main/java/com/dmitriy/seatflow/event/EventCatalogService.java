package com.dmitriy.seatflow.event;

import com.dmitriy.seatflow.event.dto.EventCatalogFilter;
import com.dmitriy.seatflow.event.dto.EventCatalogItemResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dmitriy.seatflow.common.error.RequestValidationException;
import com.dmitriy.seatflow.hall.Hall;
import com.dmitriy.seatflow.venue.Venue;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Pageable;

@Service
public class EventCatalogService {

    private final EventRepository eventRepository;

    public EventCatalogService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public Page<EventCatalogItemResponse> search(
            EventCatalogFilter filter,
            Pageable pageable
    ) {
        // Проверяем корректность временного диапазона.
        if (filter.startsFrom() != null
                && filter.startsTo() != null
                && filter.startsFrom().isAfter(filter.startsTo())) {
            throw new RequestValidationException(
                    "startsFrom must not be later than startsTo"
            );
        }

        // Собираем только те условия поиска, которые передал клиент.
        Specification<Event> specification =
                EventSpecification.fromFilter(filter);

        // Page.map преобразует сущности в DTO,
        // сохраняя информацию о пагинации.
        return eventRepository
                .findAll(specification, pageable)
                .map(this::toResponse);
    }

    private EventCatalogItemResponse toResponse(Event event) {
        // Заранее получаем связанные сущности, чтобы не повторять цепочку getter'ов.
        Hall hall = event.getHall();
        Venue venue = hall.getVenue();

        return new EventCatalogItemResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getStartsAt(),
                event.getEndsAt(),
                venue.getId(),
                venue.getName(),
                venue.getCity(),
                hall.getId(),
                hall.getName()
        );
    }
}
